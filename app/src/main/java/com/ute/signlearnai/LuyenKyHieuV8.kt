package com.ute.signlearnai

import kotlin.math.*

/** A checkpoint-based practice tool, not a trained sign-language recognizer. */
data class RuleStage(val shape:String,val zone:String,val pair:String,val motion:String,val hint:String)
data class RulePoint(val x:Float,val y:Float,val z:Float=0f) {
    operator fun minus(o:RulePoint)=RulePoint(x-o.x,y-o.y,z-o.z)
    fun distance(o:RulePoint):Float {val p=this-o;return sqrt(p.x*p.x+p.y*p.y+p.z*p.z)}
    fun len()=sqrt(x*x+y*y+z*z)
}
data class FaceAnchor(val x:Float,val y:Float,val eyes:Float)
data class RuleHand(val pts:List<RulePoint>) {
    val palm get()=pts[0].distance(pts[9]).coerceAtLeast(0.001f)
    val center get()=mean(listOf(pts[0],pts[5],pts[9],pts[13],pts[17]))
    val tips get()=mean(listOf(pts[8],pts[12],pts[16],pts[20]))
    fun mean(v:List<RulePoint>)=RulePoint(v.map{it.x}.average().toFloat(),v.map{it.y}.average().toFloat(),v.map{it.z}.average().toFloat())
    private fun cos(a:RulePoint,b:RulePoint):Float = (a.x*b.x+a.y*b.y+a.z*b.z)/(a.len()*b.len()).coerceAtLeast(.001f)
    fun straight(i:Int):Boolean {
        val a=pts[i+1]-pts[i];val b=pts[i+3]-pts[i+1]
        return cos(a,b)>.64f && pts[i+3].distance(pts[0]) > pts[i+1].distance(pts[0])*1.10f
    }
    private fun curled(i:Int)=!straight(i) && pts[i+3].distance(pts[0])<pts[i+1].distance(pts[0])*1.18f
    private val thumbOut get()=pts[4].distance(pts[5])/palm>.60f && pts[4].distance(pts[17])/palm>.95f
    private val pinch get()=pts[4].distance(pts[8])/palm<.43f
    private val spread get()=pts[8].distance(pts[12])/palm
    private val up get()=pts[9]-pts[0]
    fun shape(s:String):Boolean {
        if(pts.size!=21 || pts.any{!it.x.isFinite()||!it.y.isFinite()||!it.z.isFinite()} || palm<10f)return false
        val e=listOf(5,9,13,17).map{straight(it)}
        val c=listOf(5,9,13,17).map{curled(it)}
        val four=e.all{it};val two=e[0]&&e[1]&&c[2]&&c[3];val one=e[0]&&c[1]&&c[2]&&c[3]
        return when(s){
            "FLAT" -> four && spread<.55f
            "FOUR" -> four && !thumbOut
            "OPEN" -> four && thumbOut
            "FIST" -> c.all{it}
            "THUMB" -> c.all{it}&&thumbOut && pts[4].y<pts[2].y
            "ONE" -> one&&!thumbOut
            "TWO" -> two&&spread<.55f
            "V" -> two&&spread>.35f&&!thumbOut
            "THREE" -> two&&thumbOut
            "PINKY" -> c[0]&&c[1]&&c[2]&&e[3]&&!thumbOut
            "Y" -> c[0]&&c[1]&&c[2]&&e[3]&&thumbOut
            "L" -> one&&thumbOut && abs(cos(pts[4]-pts[2],pts[8]-pts[5]))<.62f
            "G" -> one&&thumbOut && cos(pts[4]-pts[2],pts[8]-pts[5])>.50f && abs(up.x)>abs(up.y)*.8f
            "H" -> two&&spread<.55f&&abs(up.x)>abs(up.y)*.8f
            "PINCH" -> pinch
            "O" -> pinch && listOf(12,16,20).all{pts[it].distance(pts[4])/palm<.68f}
            "CURVE" -> e.count{it}<=2 && c.count{it}<=3 && pts[4].distance(pts[8])/palm>.35f
            "E" -> c.all{it} && !thumbOut && listOf(8,12,16,20).count{pts[it].distance(pts[4])/palm<.85f}>=3
            else -> false
        }
    }
}

class RuleSession(private val stages:List<RuleStage>) {
    init { require(stages.isNotEmpty()) }
    data class Feedback(val completed:Int,val total:Int,val hint:String,val hasSample:Boolean) {
        val done get()=completed==total
        // Percentage of checkpoints passed; never a prediction probability.
        val score get()=(completed*100)/total
    }
    private var step=0;private var stable=0;private var since=0L;private var lastValid=0L;private var sampled=false
    private var anchor:RulePoint?=null;private var lastDirection=0f
    private val path=mutableListOf<RulePoint>()
    fun reset(){step=0;stable=0;since=0;lastValid=0;sampled=false;anchor=null;lastDirection=0f;path.clear()}
    fun result()=Feedback(step,stages.size,if(step==stages.size)"Đã qua tất cả mốc hình học. Đối chiếu video/hướng dẫn để kiểm tra sắc thái." else "Đã qua $step/${stages.size} mốc; cần luyện tiếp.",sampled)
    private fun feedback(s:String)=Feedback(step,stages.size,s,sampled)
    private fun rel(p:RulePoint,f:FaceAnchor?)=if(f!=null) RulePoint((p.x-f.x)/f.eyes,(p.y-f.y)/f.eyes) else p
    private fun zone(h:RuleHand,z:String,f:FaceAnchor?):Boolean {
        if(z=="ANY")return true
        if(f==null)return false
        fun near(p:RulePoint,x:Float,y:Float,rx:Float,ry:Float):Boolean {val r=rel(p,f);return abs(abs(r.x)-x)<rx && abs(r.y-y)<ry}
        val p=h.center;val t=h.tips;val idx=h.pts[8];val pin=h.pts[4]
        return when(z){
            "CHIN" -> near(idx,0f,1.05f,.62f,.57f)&&near(h.pts[12],0f,1.05f,.72f,.6f)
            "MOUTH" -> near(p,0f,.85f,.95f,.75f)||near(t,0f,.85f,.85f,.6f)||near(pin,0f,.85f,.85f,.6f)
            "CHEEK" -> near(p,.85f,.48f,.65f,.80f)||near(t,.85f,.48f,.65f,.8f)||near(h.pts[20],.85f,.48f,.65f,.65f)
            "LOW_CHEEK" -> near(p,.85f,1.12f,.85f,.85f)||near(t,.85f,1.12f,.85f,.7f)
            "TEMPLE" -> near(t,1.10f,-.22f,.75f,.85f)||near(idx,1.1f,-.22f,.75f,.8f)||near(p,1.25f,-.15f,.9f,.85f)
            "EAR" -> near(pin,1.23f,.38f,.6f,.7f)||near(idx,1.23f,.38f,.6f,.7f)
            "FOREHEAD" -> near(idx,0f,-.68f,.65f,.55f)||near(t,0f,-.68f,.65f,.55f)
            "TOP" -> near(t,.65f,-1.35f,1.25f,.95f)||near(p,.65f,-1.35f,1.25f,.95f)
            "OUT" -> near(p,2.0f,.55f,1.45f,1.65f)||near(t,2.0f,.55f,1.45f,1.65f)
            "CHEST" -> near(p,0f,2.8f,2.1f,1.15f)
            "LOW" -> near(p,0f,4.3f,2.1f,1.35f)
            else -> false
        }
    }
    private fun match(s:RuleStage,hands:List<RuleHand>,f:FaceAnchor?):RulePoint? {
        val good=hands.filter{it.shape(s.shape)&&zone(it,s.zone,f)}
        if(s.pair=="ONE"){
            if(good.isEmpty())return null
            val h=good.minByOrNull{ if(anchor==null)0f else rel(it.center,f).distance(anchor!!) }!!
            return rel(h.center,f)
        }
        if(hands.size!=2 || f==null)return null
        if(s.pair=="WRITE"){
            val h=good.firstOrNull()?:return null
            val other=hands.firstOrNull{it!==h&&it.shape("FLAT")&&zone(it,s.zone,f)}?:return null
            return if(h.pts[4].distance(other.center)<f.eyes*1.0f)rel(h.center,f) else null
        }
        if(good.size!=2)return null
        val a=good[0];val b=good[1];val gap=rel(a.center,f).distance(rel(b.center,f));val tipgap=a.tips.distance(b.tips)/f.eyes
        val low=if(a.center.y>b.center.y)a else b
        val chosen=when(s.pair){
            "STACK" -> if(abs(a.center.y-b.center.y)>f.eyes*.18f && abs(a.center.x-b.center.x)<f.eyes*1.6f)low else null
            "SIDES" -> if((a.center.x-f.x)*(b.center.x-f.x)<0 && gap>1.4f)good.minByOrNull{it.center.x} else null
            "CLOSE" -> if(gap<1.05f)low else null
            "APART" -> if(gap>1.15f)good.minByOrNull{it.center.x} else null
            "ROOF" -> if(tipgap<.65f && gap>.35f && a.tips.y<a.center.y && b.tips.y<b.center.y)low else null
            "CROSS" -> {val x=a.pts[8]-a.pts[5];val y=b.pts[8]-b.pts[5];val dot=abs((x.x*y.x+x.y*y.y)/(hypot(x.x,x.y)*hypot(y.x,y.y)).coerceAtLeast(.001f));val contact=listOf(5,6,7,8).minOf{i->listOf(5,6,7,8).minOf{j->hypot(a.pts[i].x-b.pts[j].x,a.pts[i].y-b.pts[j].y)}};if(dot<.65f && contact<f.eyes*.32f)low else null}
            else -> null
        }
        return chosen?.let{rel(it.center,f)}
    }
    private fun circle(p:RulePoint):Boolean {
        if(path.isEmpty() || path.last().distance(p)>.045f)path.add(p)
        if(path.size>80)path.removeAt(0)
        if(path.size<10)return false
        val minX=path.minOf{it.x};val maxX=path.maxOf{it.x};val minY=path.minOf{it.y};val maxY=path.maxOf{it.y}
        if(maxX-minX<.25f||maxY-minY<.25f)return false
        val cx=(minX+maxX)/2;val cy=(minY+maxY)/2
        var angle=0f
        for(i in 1 until path.size){var d=atan2(path[i].y-cy,path[i].x-cx)-atan2(path[i-1].y-cy,path[i-1].x-cx);while(d>PI)d-=(2*PI).toFloat();while(d< -PI)d+=(2*PI).toFloat();angle+=d}
        return abs(angle)>4.7f && path.first().distance(path.last())<.45f
    }
    fun update(hands:List<RuleHand>,f:FaceAnchor?,now:Long):Feedback {
        if(step==stages.size)return result()
        if(step>0 && now-since>18000L){reset();return feedback("Đã quá thời gian giữa các mốc. Bắt đầu lại từ động tác 1.")}
        val s=stages[step]
        if(s.zone!="ANY" && f==null){stable=0;return feedback("Đưa rõ mặt và hai tay vào khung; cần mốc khuôn mặt.")}
        if(hands.isEmpty()){stable=0;if(lastValid>0&&now-lastValid>1800)path.clear();return feedback("Chưa thấy bàn tay. ${s.hint}")}
        sampled=true
        val p=match(s,hands,f)
        if(p==null){stable=0;if(lastValid>0&&now-lastValid>1800)path.clear();return feedback("Mốc ${step+1}/${stages.size}: ${s.hint}")}
        lastValid=now
        val a=anchor;val dx=if(a==null)0f else p.x-a.x;val dy=if(a==null)0f else p.y-a.y
        val moved=when(s.motion){
            "NONE"->true
            "DOWN"->dy>.22f
            "UP"->dy<-.22f
            "OUT"->a!=null&&abs(p.x)>abs(a.x)+.22f
            "SIDE"->abs(dx)>.20f
            "REVERSE"->abs(dx)>.20f&&dx*lastDirection<0
            "CIRCLE"->circle(p)
            else->false
        }
        if(!moved){stable=0;return feedback("Mốc ${step+1}/${stages.size}: ${s.hint}")}
        stable++
        if(stable>=if(s.motion=="CIRCLE")1 else if(s.zone=="ANY")4 else 2){
            if(abs(dx)>.1f)lastDirection=dx
            anchor=p;step++;stable=0;since=now;path.clear()
            if(step==stages.size)return result()
            return feedback("✓ Qua mốc $step. Tiếp theo: ${stages[step].hint}")
        }
        return feedback("Giữ rõ động tác ${step+1}/${stages.size}: ${s.hint}")
    }
}
