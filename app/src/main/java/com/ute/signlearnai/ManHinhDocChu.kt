package com.ute.signlearnai

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.media.AudioAttributes
import android.media.AudioManager
import android.speech.tts.UtteranceProgressListener
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

/** Người dùng nhập chữ và cho điện thoại đọc ra tiếng, không dùng hội thoại hai chiều. */
class ManHinhDocChu:ManHinhCanTaiKhoan(), TextToSpeech.OnInitListener {
    private val d=GiaoDien
    private var speaker:TextToSpeech?=null
    private var ready=false
    private lateinit var textInput:android.widget.EditText
    private lateinit var preview:TextView
    override fun onCreate(savedInstanceState:Bundle?){
        super.onCreate(savedInstanceState)
        if (!requireAccount()) return
        window.statusBarColor=d.bg
        window.navigationBarColor=d.white
        // Các nút tăng/giảm âm lượng trong màn này điều chỉnh MEDIA, không phải chuông.
        volumeControlStream=AudioManager.STREAM_MUSIC
        val (root,content,foot)=d.screenRoot(this)
        val top=d.row(this)
        top.addView(d.button(this,"‹",false){finish()},LinearLayout.LayoutParams(d.dp(this,48),d.dp(this,48)).apply{marginEnd=d.dp(this@ManHinhDocChu,10)})
        top.addView(d.text(this,"Văn bản → Giọng nói",20f,d.navy,true))
        d.add(content,top,4,17)
        val hero=d.card(this,d.navy,20,null,22)
        d.add(hero,d.pill(this,"◖  ĐỌC THÀNH TIẾNG",0xFF385697.toInt(),d.white))
        d.add(hero,d.text(this,"Không cần nói, vẫn được lắng nghe",23f,d.white,true),15)
        d.add(hero,d.text(this,"Gõ nội dung muốn nói rồi nhấn nút phát giọng đọc. Bạn cũng có thể hiện chữ thật lớn cho người đối diện xem.",13f,0xFFE0E9FF.toInt()),10)
        d.add(content,hero)
        d.add(content,d.text(this,"Nội dung muốn nói",17f,d.ink,true),20,9)
        textInput=d.input(this,"Ví dụ: Tôi muốn mua một vé xe.",true).apply{setText("Tôi cần được hỗ trợ.")}
        d.add(content,textInput)
        d.add(content,d.text(this,"Câu gợi ý",15f,d.ink,true),20,9)
        listOf("Tôi là người khiếm thính.","Bạn vui lòng viết ra giúp tôi.","Cảm ơn bạn rất nhiều.","Tôi cần giúp đỡ.").forEach{phrase->
            d.add(content,d.feature(this,phrase,"Chạm để đưa vào ô nhập","✎",d.white){textInput.setText(phrase);textInput.setSelection(textInput.length())},0,7)
        }
        val card=d.card(this,d.mint,17,null,18)
        d.add(card,d.text(this,"CHỮ SẼ HIỂN THỊ",11f,d.teal,true))
        preview=d.text(this,textInput.text.toString(),20f,d.ink,true)
        d.add(card,preview,10)
        d.add(content,card,17)
        textInput.addTextChangedListener(object:android.text.TextWatcher{
            override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){}
            override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){preview.text=s?.toString().orEmpty()}
            override fun afterTextChanged(s:android.text.Editable?){}
        })
        d.add(content,d.text(this,"Giọng đọc sử dụng dịch vụ Text-to-Speech của điện thoại và có thể yêu cầu cài thêm tiếng Việt.",12f,d.muted),13)
        d.add(content,d.outline(this,"⚙  Thiết lập giọng đọc trên điện thoại") { moCaiDatGiongDoc() },10)
        d.add(foot,d.button(this,"◖  Phát giọng nói"){
            val s=textInput.text.toString().trim()
            if(s.isBlank()){textInput.error="Hãy nhập câu muốn nói";return@button}
            if(!AppProgress.boolean(this,"sound",true)){
                Toast.makeText(this,"Giọng đọc đang tắt trong Cài đặt",Toast.LENGTH_SHORT).show();return@button
            }
            if(!ready){Toast.makeText(this,"Giọng đọc chưa sẵn sàng. Hãy mở Thiết lập giọng đọc để tải tiếng Việt.",Toast.LENGTH_LONG).show();return@button}
            val audio=getSystemService(AUDIO_SERVICE) as AudioManager
            if(audio.getStreamVolume(AudioManager.STREAM_MUSIC)==0) {
                Toast.makeText(this,"Âm lượng Media đang bằng 0. Hãy bấm nút tăng âm lượng.",Toast.LENGTH_LONG).show()
                return@button
            }
            val result=speaker?.speak(s,TextToSpeech.QUEUE_FLUSH,null,"say_vietnamese") ?: TextToSpeech.ERROR
            if(result==TextToSpeech.ERROR) {
                Toast.makeText(this,"Không thể phát giọng nói. Kiểm tra bộ máy TTS trong Cài đặt.",Toast.LENGTH_LONG).show()
            }
        },5,9)
        val actions=d.row(this)
        d.weighted(actions,d.outline(this,"Hiện chữ lớn"){
            val text=textInput.text.toString().trim()
            if(text.isBlank()){textInput.error="Nhập chữ trước";return@outline}
            startActivity(Intent(this,ManHinhHienChuLon::class.java).putExtra(ManHinhHienChuLon.EXTRA_TEXT,text))
        },8)
        d.weighted(actions,d.outline(this,"Sao chép"){
            val text=textInput.text.toString().trim()
            if(text.isBlank()){Toast.makeText(this,"Chưa có chữ",Toast.LENGTH_SHORT).show();return@outline}
            (getSystemService(CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("SignLearn AI",text))
            Toast.makeText(this,"Đã sao chép",Toast.LENGTH_SHORT).show()
        })
        d.add(foot,actions,0,10)
        setContentView(root)
        speaker=TextToSpeech(this, this)
    }

    override fun onInit(status:Int) {
        if(status!=TextToSpeech.SUCCESS) {
            ready=false
            runOnUiThread { if(!isFinishing) Toast.makeText(this,"Không khởi tạo được bộ máy đọc. Kiểm tra Text-to-Speech trong Cài đặt.",Toast.LENGTH_LONG).show() }
            return
        }
        // Một số bộ máy TTS gọi callback rất sớm, khi biến speaker chưa được gán.
        if(speaker==null) window.decorView.post { if(!isFinishing) cauHinhGiongDoc() }
        else cauHinhGiongDoc()
    }

    private fun cauHinhGiongDoc() {
        val engine=speaker ?: return
        val vietnamese=Locale.forLanguageTag("vi-VN")
        val availability=engine.isLanguageAvailable(vietnamese)
        val selected=if(availability>=TextToSpeech.LANG_AVAILABLE) engine.setLanguage(vietnamese)
            else TextToSpeech.LANG_NOT_SUPPORTED
        ready=selected>=TextToSpeech.LANG_AVAILABLE
        if(!ready) {
            Toast.makeText(this,"Máy chưa có giọng tiếng Việt. Bấm 'Thiết lập giọng đọc' để cài.",Toast.LENGTH_LONG).show()
            return
        }
        engine.setAudioAttributes(AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build())
        engine.setSpeechRate(0.95f)
        engine.setOnUtteranceProgressListener(object:UtteranceProgressListener(){
            override fun onStart(utteranceId:String?) {}
            override fun onDone(utteranceId:String?) {}
            override fun onError(utteranceId:String?) {
                runOnUiThread { if(!isFinishing) Toast.makeText(this@ManHinhDocChu,"Bộ máy TTS báo lỗi khi phát. Vui lòng thử giọng đọc tiếng Việt khác.",Toast.LENGTH_LONG).show() }
            }
        })
    }

    private fun moCaiDatGiongDoc() {
        val candidates=listOf("com.android.settings.TTS_SETTINGS",TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA,Settings.ACTION_SETTINGS)
        for(action in candidates) {
            try {
                val i=Intent(action)
                if(i.resolveActivity(packageManager)!=null) {startActivity(i);return}
            } catch(_:Exception) { }
        }
        Toast.makeText(this,"Vào Cài đặt → Quản lý chung → Văn bản thành giọng nói.",Toast.LENGTH_LONG).show()
    }
    override fun onDestroy(){speaker?.stop();speaker?.shutdown();super.onDestroy()}
}
