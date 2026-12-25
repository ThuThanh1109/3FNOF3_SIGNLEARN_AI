package com.ute.signlearnai

// Giao diện trong res/layout
// khiemthinh_docchu.xml  —  Văn bản thành giọng nói

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.os.Bundle
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

/** Người dùng nhập chữ và cho điện thoại đọc ra tiếng, không dùng hội thoại hai chiều. */
class ManHinhDocChu : ManHinhCanTaiKhoan(), TextToSpeech.OnInitListener {
    private val d = GiaoDien
    private var speaker: TextToSpeech? = null
    private var ready = false
    private lateinit var textInput: android.widget.EditText
    private lateinit var preview: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!requireAccount()) return
        window.statusBarColor = d.bg
        window.navigationBarColor = d.white
        // Các nút tăng/giảm âm lượng trong màn này điều chỉnh MEDIA, không phải chuông.
        volumeControlStream = AudioManager.STREAM_MUSIC
        setContentView(R.layout.khiemthinh_docchu)
        onTap(R.id.back) { finish() }
        textInput = bind(R.id.text_input)
        preview = bind(R.id.preview_text)
        preview.text = textInput.text.toString()
        val suggestions = bind<LinearLayout>(R.id.suggestions)
        listOf(
                "Tôi là người khiếm thính.",
                "Bạn vui lòng viết ra giúp tôi.",
                "Cảm ơn bạn rất nhiều.",
                "Tôi cần giúp đỡ.",
            )
            .forEach { phrase ->
                suggestions.feature(phrase, "Chạm để đưa vào ô nhập", "✎", bottom = 7) {
                    textInput.setText(phrase)
                    textInput.setSelection(textInput.length())
                }
            }
        textInput.addTextChangedListener(
            object : android.text.TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int,
                ) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    preview.text = s?.toString().orEmpty()
                }

                override fun afterTextChanged(s: android.text.Editable?) {}
            }
        )
        onTap(R.id.settings) { moCaiDatGiongDoc() }
        onTap(R.id.play) {
            val s = textInput.text.toString().trim()
            if (s.isBlank()) {
                textInput.error = "Hãy nhập câu muốn nói"
                return@onTap
            }
            if (!AppProgress.boolean(this, "sound", true)) {
                Toast.makeText(this, "Giọng đọc đang tắt trong Cài đặt", Toast.LENGTH_SHORT).show()
                return@onTap
            }
            if (!ready) {
                Toast.makeText(
                        this,
                        "Giọng đọc chưa sẵn sàng. Hãy mở Thiết lập giọng đọc để tải tiếng Việt.",
                        Toast.LENGTH_LONG,
                    )
                    .show()
                return@onTap
            }
            val audio = getSystemService(AUDIO_SERVICE) as AudioManager
            if (audio.getStreamVolume(AudioManager.STREAM_MUSIC) == 0) {
                Toast.makeText(
                        this,
                        "Âm lượng Media đang bằng 0. Hãy bấm nút tăng âm lượng.",
                        Toast.LENGTH_LONG,
                    )
                    .show()
                return@onTap
            }
            val result =
                speaker?.speak(s, TextToSpeech.QUEUE_FLUSH, null, "say_vietnamese")
                    ?: TextToSpeech.ERROR
            if (result == TextToSpeech.ERROR) {
                Toast.makeText(
                        this,
                        "Không thể phát giọng nói. Kiểm tra bộ máy TTS trong Cài đặt.",
                        Toast.LENGTH_LONG,
                    )
                    .show()
            }
        }
        onTap(R.id.enlarge) {
            val text = textInput.text.toString().trim()
            if (text.isBlank()) {
                textInput.error = "Nhập chữ trước"
                return@onTap
            }
            startActivity(
                Intent(this, ManHinhHienChuLon::class.java)
                    .putExtra(ManHinhHienChuLon.EXTRA_TEXT, text)
            )
        }
        onTap(R.id.copy) {
            val text = textInput.text.toString().trim()
            if (text.isBlank()) {
                Toast.makeText(this, "Chưa có chữ", Toast.LENGTH_SHORT).show()
                return@onTap
            }
            (getSystemService(CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(
                ClipData.newPlainText("SignLearn AI", text)
            )
            Toast.makeText(this, "Đã sao chép", Toast.LENGTH_SHORT).show()
        }
        speaker = TextToSpeech(this, this)
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            ready = false
            runOnUiThread {
                if (!isFinishing)
                    Toast.makeText(
                            this,
                            "Không khởi tạo được bộ máy đọc. Kiểm tra Text-to-Speech trong Cài đặt.",
                            Toast.LENGTH_LONG,
                        )
                        .show()
            }
            return
        }
        // Một số bộ máy TTS gọi callback rất sớm, khi biến speaker chưa được gán.
        if (speaker == null) window.decorView.post { if (!isFinishing) cauHinhGiongDoc() }
        else cauHinhGiongDoc()
    }

    private fun cauHinhGiongDoc() {
        val engine = speaker ?: return
        val vietnamese = Locale.forLanguageTag("vi-VN")
        val availability = engine.isLanguageAvailable(vietnamese)
        val selected =
            if (availability >= TextToSpeech.LANG_AVAILABLE) engine.setLanguage(vietnamese)
            else TextToSpeech.LANG_NOT_SUPPORTED
        ready = selected >= TextToSpeech.LANG_AVAILABLE
        if (!ready) {
            Toast.makeText(
                    this,
                    "Máy chưa có giọng tiếng Việt. Bấm 'Thiết lập giọng đọc' để cài.",
                    Toast.LENGTH_LONG,
                )
                .show()
            return
        }
        engine.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        engine.setSpeechRate(0.95f)
        engine.setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}

                override fun onDone(utteranceId: String?) {}

                override fun onError(utteranceId: String?) {
                    runOnUiThread {
                        if (!isFinishing)
                            Toast.makeText(
                                    this@ManHinhDocChu,
                                    "Bộ máy TTS báo lỗi khi phát. Vui lòng thử giọng đọc tiếng Việt khác.",
                                    Toast.LENGTH_LONG,
                                )
                                .show()
                    }
                }
            }
        )
    }

    private fun moCaiDatGiongDoc() {
        val candidates =
            listOf(
                "com.android.settings.TTS_SETTINGS",
                TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA,
                Settings.ACTION_SETTINGS,
            )
        for (action in candidates) {
            try {
                val i = Intent(action)
                if (i.resolveActivity(packageManager) != null) {
                    startActivity(i)
                    return
                }
            } catch (_: Exception) {}
        }
        Toast.makeText(
                this,
                "Vào Cài đặt → Quản lý chung → Văn bản thành giọng nói.",
                Toast.LENGTH_LONG,
            )
            .show()
    }

    override fun onDestroy() {
        speaker?.stop()
        speaker?.shutdown()
        super.onDestroy()
    }
}
