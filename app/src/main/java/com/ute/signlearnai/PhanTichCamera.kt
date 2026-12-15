package com.ute.signlearnai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.PointF
import android.media.FaceDetector
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult

/** Uses existing hand_landmarker.task shipped with the original project (not a VSL classifier). */
class PhanTichCamera(private val context:Context):AutoCloseable {
    data class FrameResult(val result:HandLandmarkerResult,val width:Int,val height:Int,val face:FaceAnchor?=null)
    private var detector:HandLandmarker?=null
    private var cachedFace:FaceAnchor?=null
    private var faceAt=0L
    private var faceAttempt=0L
    private var faceWidth=0
    private var faceHeight=0
    fun analyze(frame:ImageProxy,timestampMs:Long,withFace:Boolean=false):FrameResult{
        val hand=detector?:create().also{detector=it}
        val bitmap=rgbaUpright(frame)
        try{
            val output=hand.detectForVideo(BitmapImageBuilder(bitmap).build(),timestampMs)
            return FrameResult(output,bitmap.width,bitmap.height,if(withFace)faceAnchor(bitmap,timestampMs) else null)
        }finally{bitmap.recycle()}
    }
    // Built-in Android face locator. Eye midpoint/spacing is an approximate face anchor,
    // not a face-expression model. Fail closed when no face is available.
    private fun faceAnchor(bitmap:Bitmap,now:Long):FaceAnchor? {
        if(faceWidth!=bitmap.width||faceHeight!=bitmap.height){cachedFace=null;faceAt=0;faceAttempt=0;faceWidth=bitmap.width;faceHeight=bitmap.height}
        if(now-faceAttempt>=350L){
            faceAttempt=now
            val w=(minOf(320,bitmap.width)/2)*2
            val h=(bitmap.height.toFloat()*w/bitmap.width).toInt().coerceAtLeast(1)
            if(w>=2){
                val scaled=Bitmap.createScaledBitmap(bitmap,w,h,true)
                val rgb=scaled.copy(Bitmap.Config.RGB_565,false)
                try {
                    if(rgb!=null){
                        val faces=arrayOfNulls<FaceDetector.Face>(1)
                        if(FaceDetector(w,h,1).findFaces(rgb,faces)>0){
                            val face=faces[0]
                            if(face!=null&&face.confidence()>=0.45f&&face.eyesDistance()>8f){
                                val mid=PointF();face.getMidPoint(mid)
                                cachedFace=FaceAnchor(mid.x*bitmap.width/w,mid.y*bitmap.height/h,face.eyesDistance()*bitmap.width/w)
                                faceAt=now
                            }
                        }
                    }
                }catch(_:Exception){ /* Missing face: do not invent a location. */ }
                finally {rgb?.recycle();if(scaled!==bitmap)scaled.recycle()}
            }
        }
        return cachedFace?.takeIf{now-faceAt<=900L}
    }
    private fun create():HandLandmarker{
        val base=BaseOptions.builder().setModelAssetPath("hand_landmarker.task").build()
        val options=HandLandmarker.HandLandmarkerOptions.builder()
            .setBaseOptions(base).setRunningMode(RunningMode.VIDEO).setNumHands(2).build()
        return HandLandmarker.createFromOptions(context,options)
    }
    private fun rgbaUpright(frame:ImageProxy):Bitmap{
        val plane=frame.planes.first()
        val buffer=plane.buffer;buffer.rewind()
        val rgba=ByteArray(buffer.remaining());buffer.get(rgba)
        val pixels=IntArray(frame.width*frame.height)
        for(y in 0 until frame.height){
            for(x in 0 until frame.width){
                val i=y*plane.rowStride+x*plane.pixelStride
                val r=rgba[i].toInt() and 0xff
                val g=rgba[i+1].toInt() and 0xff
                val b=rgba[i+2].toInt() and 0xff
                val a=rgba[i+3].toInt() and 0xff
                pixels[y*frame.width+x]=(a shl 24) or (r shl 16) or (g shl 8) or b
            }
        }
        val bitmap=Bitmap.createBitmap(pixels,frame.width,frame.height,Bitmap.Config.ARGB_8888)
        val rotate=frame.imageInfo.rotationDegrees
        if(rotate==0)return bitmap
        val matrix=Matrix().apply{postRotate(rotate.toFloat())}
        val rotated=Bitmap.createBitmap(bitmap,0,0,bitmap.width,bitmap.height,matrix,true)
        bitmap.recycle()
        return rotated
    }
    override fun close(){detector?.close();detector=null}
}
