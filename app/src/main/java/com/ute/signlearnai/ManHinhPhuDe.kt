package com.ute.signlearnai

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import java.util.Locale

/** Lời nói -> phụ đề. Chỉ nhận tiếng Việt bằng dịch vụ nhận dạng giọng nói của thiết bị.
 *  Không lưu bản ghi âm / không gửi dữ liệu lên máy chủ của SignLearnAI.
 */
class ManHinhPhuDe : ManHinhCanTaiKhoan() {
    private val d = GiaoDien
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var status:TextView
    private lateinit var live:TextView
    private lateinit var subtitle:TextView
    private lateinit var toggle:TextView
    private var recognizer:SpeechRecognizer?=null
    private var running=false
    private var session=0
    private var failures=0
    private val saved=StringBuilder()
    private val askMic=registerForActivityResult(ActivityResultContracts.RequestPermission()){granted->
        if(!requireAccount())return@registerForActivityResult
        if(granted) startListening() else status.text="Chưa cấp quyền Micro. Bạn có thể bật trong Cài đặt ứng dụng."
    }

    override fun onCreate(savedInstanceState:Bundle?){
        super.onCreate(savedInstanceState)
        if (!requireAccount()) return
        window.statusBarColor=d.bg
        window.navigationBarColor=d.white
        val (root,content,foot)=d.screenRoot(this)
        val top=d.row(this)
        val back=d.button(this,"‹",false){finish()}
        top.addView(back,LinearLayout.LayoutParams(d.dp(this,48),d.dp(this,48)).apply{marginEnd=d.dp(this@ManHinhPhuDe,9)})
        top.addView(d.text(this,"Lời nói → Phụ đề",20f,d.navy,true),LinearLayout.LayoutParams(0,-2,1f))
        d.add(content,top,4,16)
        val head=d.card(this,d.navy,22,null,22)
        d.add(head,d.pill(this,"●  PHỤ ĐỀ TIẾNG VIỆT",0xFF385697.toInt(),d.white))
        d.add(head,d.text(this,"Đọc lời người đối diện",23f,d.white,true),17)
        d.add(head,d.text(this,"Đặt điện thoại gần người đang nói. Chữ sẽ xuất hiện dưới đây khi thiết bị nghe được.",13f,0xFFE0E9FF.toInt()),10)
        d.add(content,head)
        val card=d.card(this,d.white,20,d.border,20)
        d.add(card,d.text(this,"PHỤ ĐỀ ĐANG NGHE",11f,d.teal,true))
        live=d.text(this,"Chưa bật micro",27f,d.ink,true).apply{minHeight=d.dp(this@ManHinhPhuDe,126);gravity=Gravity.CENTER_VERTICAL}
        d.add(card,live,14)
        status=d.text(this,"Nhấn Bắt đầu nghe để chuyển giọng nói thành chữ.",12f,d.muted)
        d.add(card,status,8)
        d.add(content,card,14)
        val history=d.card(this,d.mint,16,null)
        d.add(history,d.text(this,"NỘI DUNG ĐÃ NHẬN",12f,d.teal,true))
        subtitle=d.text(this,"Nội dung sẽ xuất hiện ở đây sau mỗi lượt nghe.",17f,d.ink)
        d.add(history,subtitle,10)
        d.add(content,history,13)
        d.add(content,d.text(this,"Tính năng cần quyền Micro và dịch vụ nhận giọng nói tiếng Việt trên điện thoại. Dịch vụ này có thể cần Internet. Kết quả có thể sai trong môi trường ồn.",12f,d.muted),13)
        toggle=d.button(this,"🎤  Bắt đầu nghe") { if(running) stopListening() else requestMicrophone() }
        d.add(foot,toggle,6,9)
        val action=d.row(this)
        d.weighted(action,d.outline(this,"Sao chép chữ") {copyText()},8)
        d.weighted(action,d.outline(this,"Xóa nội dung") {saved.clear();subtitle.text="Chưa có nội dung";live.text="Đã xóa"})
        d.add(foot,action,0,10)
        setContentView(root)
    }
    private fun requestMicrophone(){
        if(ContextCompat.checkSelfPermission(this,Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED)
            startListening()
        else askMic.launch(Manifest.permission.RECORD_AUDIO)
    }
    private fun startListening(){
        if(!SpeechRecognizer.isRecognitionAvailable(this)){
            status.text="Điện thoại chưa có dịch vụ nhận dạng giọng nói. Hãy kiểm tra ứng dụng nhận giọng nói trong Cài đặt."
            return
        }
        running=true; failures=0; session++
        toggle.text="■  Dừng nghe"
        live.text="Đang khởi động micro…"
        status.text="Đang nghe. Nói rõ ràng bằng tiếng Việt."
        recognizer?.destroy(); recognizer=null
        recognizer=SpeechRecognizer.createSpeechRecognizer(this).apply{
            setRecognitionListener(object:RecognitionListener{
                override fun onReadyForSpeech(params:Bundle?){ if(running) {live.text="Đang nghe…";status.text="Micro đã sẵn sàng"} }
                override fun onBeginningOfSpeech(){if(running)status.text="Đã phát hiện giọng nói"}
                override fun onRmsChanged(rmsdB:Float){}
                override fun onBufferReceived(buffer:ByteArray?){}
                override fun onEndOfSpeech(){if(running)status.text="Đang xử lý lời nói…"}
                override fun onError(error:Int){
                    if(!running)return
                    if(error==SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS){stopListening();status.text="Không có quyền dùng Micro.";return}
                    if(error==SpeechRecognizer.ERROR_NO_MATCH || error==SpeechRecognizer.ERROR_SPEECH_TIMEOUT){
                        failures=0;retryAfter(350L);return
                    }
                    failures++
                    if(failures>=3){
                        stopListening();status.text="Dịch vụ giọng nói đang lỗi (mã $error). Kiểm tra Internet hoặc thử lại."
                    }else retryAfter(1000L)
                }
                override fun onResults(results:Bundle?){
                    if(!running)return
                    val text=results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty().trim()
                    if(text.isNotEmpty()){
                        if(saved.isNotEmpty()) saved.append("\n")
                        saved.append(text)
                        subtitle.text=saved.toString()
                        live.text=text
                    }
                    failures=0
                    retryAfter(300L)
                }
                override fun onPartialResults(partialResults:Bundle?){
                    if(!running)return
                    val text=partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                    if(!text.isNullOrBlank())live.text=text
                }
                override fun onEvent(eventType:Int,params:Bundle?){}
            })
        }
        listenOnce()
    }
    private fun listenOnce(){
        if(!running)return
        try{
            recognizer?.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply{
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE,"vi-VN")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE,"vi-VN")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,1)
            })
        }catch(e:Exception){stopListening();status.text="Không thể bật micro: ${e.localizedMessage}"}
    }
    private fun retryAfter(ms:Long){
        val generation=session
        handler.postDelayed({if(running && generation==session)listenOnce()},ms)
    }
    private fun stopListening(){
        running=false;session++
        if(::toggle.isInitialized)toggle.text="🎤  Bắt đầu nghe"
        recognizer?.cancel()
        recognizer?.destroy();recognizer=null
        if(::status.isInitialized)status.text="Đã dừng nghe. Bạn có thể sao chép nội dung đã nhận."
    }
    private fun copyText(){
        if(saved.isEmpty()){Toast.makeText(this,"Chưa có phụ đề để sao chép",Toast.LENGTH_SHORT).show();return}
        (getSystemService(CLIPBOARD_SERVICE) as ClipboardManager)
            .setPrimaryClip(ClipData.newPlainText("Phụ đề SignLearn AI",saved.toString()))
        Toast.makeText(this,"Đã sao chép phụ đề",Toast.LENGTH_SHORT).show()
    }
    override fun onStop(){stopListening();super.onStop()}
    override fun onDestroy(){stopListening();super.onDestroy()}
}
