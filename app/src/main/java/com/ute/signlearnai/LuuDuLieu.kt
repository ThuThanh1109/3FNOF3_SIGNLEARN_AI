package com.ute.signlearnai

import android.R
import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import org.json.JSONArray
import org.json.JSONObject

/** Lưu dữ liệu học riêng theo UID của tài khoản đã đăng nhập. */
object AppProgress {
    private fun uid() = requireNotNull(FirebaseAuth.getInstance().currentUser?.takeUnless { it.isAnonymous }?.uid)
    private fun prefs(c:Context) = c.getSharedPreferences("signlearn_44_${uid()}", Context.MODE_PRIVATE)
    fun role(c:Context):String = prefs(c).getString("role","LEARNER") ?: "LEARNER"
    fun saveRole(c:Context,value:String){
        val role=if(value=="DEAF")"DEAF" else "LEARNER"
        prefs(c).edit().putString("role",role).apply()
    }
    fun boolean(c:Context,key:String,default:Boolean=false):Boolean =
        prefs(c).getBoolean(key,default)
    fun saveBoolean(c:Context,key:String,value:Boolean){
        prefs(c).edit().putBoolean(key,value).apply()
    }
    fun scores(c:Context):Map<String,Int> = try {
        val json=JSONObject(prefs(c).getString("scores","{}")?:"{}")
        json.keys().asSequence().associateWith { json.optInt(it) }
    } catch(_:Exception){emptyMap()}
    fun saveScore(c:Context,id:String,value:Int){
        val obj=JSONObject(prefs(c).getString("scores","{}")?:"{}")
        obj.put(id,maxOf(obj.optInt(id,0),value.coerceIn(0,100)))
        prefs(c).edit().putString("scores",obj.toString()).apply()
    }
    fun passedCount(c:Context) = scores(c).count{(id,score)->V8Catalog.passed(id,score)}
    fun quizBest(c:Context)=prefs(c).getInt("quiz_best",0)
    fun saveQuiz(c:Context,n:Int) = prefs(c).edit().putInt("quiz_best",maxOf(quizBest(c),n)).apply()
    fun xp(c:Context)=scores(c).values.sum()/2+quizBest(c)*5
    private fun today():Long {
        val now=java.util.Calendar.getInstance()
        val utc=java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        utc.clear();utc.set(now.get(java.util.Calendar.YEAR),now.get(java.util.Calendar.MONTH),now.get(java.util.Calendar.DAY_OF_MONTH))
        return utc.timeInMillis/86400000L
    }
    private fun lastDay(c:Context)=prefs(c).getLong("last_study",0L)
    fun studiedToday(c:Context)=lastDay(c)==today()
    fun streak(c:Context)=if(lastDay(c) in (today()-1)..today())prefs(c).getInt("streak",0) else 0
    fun markStudy(c:Context){
        val day=today();val previous=lastDay(c)
        if(day!=previous) prefs(c).edit().putInt("streak",if(previous==day-1)streak(c)+1 else 1)
            .putLong("last_study",day).apply()
    }
    fun completed(c:Context):Set<String> = prefs(c).getStringSet("completed_lessons",emptySet())!!.toSet()
    fun viewed(c:Context,id:String):Boolean {
        return id in completed(c) ||
                (!boolean(c, "chua_hoc_$id") &&V8Catalog.passed(id, scores(c)[id] ?:0))
    }
    fun uncomplete(c:Context,id:String){
        prefs(c).edit()
            .putStringSet("completed_lessons", completed(c) - id)
            .putBoolean("chua_hoc_$id", true)
            .apply()
    }
    fun complete(c:Context,id:String){
        prefs(c).edit().putStringSet("completed_lessons",completed(c)+id).apply();markStudy(c)
    }
    fun favorites(c:Context):Set<String> = prefs(c).getStringSet("favorite_lessons",emptySet())!!.toSet()
    fun toggleFavorite(c:Context,id:String):Boolean {
        val old=favorites(c);val add=id !in old
        prefs(c).edit().putStringSet("favorite_lessons",if(add)old+id else old-id).apply()
        return add
    }
    fun dictionary(c:Context)=try {JSONArray(prefs(c).getString("dictionary","[]")?:"[]")} catch(_:Exception){JSONArray()}
    fun saveWord(c:Context,name:String,desc:String,path:String="",region:String="Chưa xác định"){
        val words=dictionary(c);words.put(JSONObject().put("name",name).put("description",desc).put("video",path).put("region",region))
        prefs(c).edit().putString("dictionary",words.toString()).apply()
    }
    fun removeWord(c:Context,index:Int){ val words=dictionary(c);if(index in 0 until words.length()) {
            val path=words.optJSONObject(index)?.optString("video").orEmpty();words.remove(index)
            if(path.isNotBlank() && (0 until words.length()).none{words.optJSONObject(it)?.optString("video")==path}) {
                runCatching { val file=java.io.File(path).canonicalFile;val base=java.io.File(c.filesDir,"video_${uid()}").canonicalFile
                    if(file.parentFile==base)file.delete() }
            }
        }
        prefs(c).edit().putString("dictionary",words.toString()).apply() }
}
