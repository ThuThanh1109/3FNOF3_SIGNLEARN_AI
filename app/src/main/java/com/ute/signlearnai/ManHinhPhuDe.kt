package com.ute.signlearnai

// Giao diện trong res/layout
// khiemthinh_phude.xml  —  Lời nói thành phụ đề trực tiếp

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
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

/**
 * Lời nói -> phụ đề. Chỉ nhận tiếng Việt bằng dịch vụ nhận dạng giọng nói của thiết bị. Không lưu
 * bản ghi âm / không gửi dữ liệu lên máy chủ của SignLearnAI.
 */
class ManHinhPhuDe : ManHinhCanTaiKhoan() {
    private val d = GiaoDien
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var status: TextView
    private lateinit var live: TextView
    private lateinit var subtitle: TextView
    private lateinit var toggle: TextView
    private var recognizer: SpeechRecognizer? = null
    private var running = false
    private var session = 0
    private var failures = 0
    private val saved = StringBuilder()
    private val askMic =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!requireAccount()) return@registerForActivityResult
            if (granted) startListening()
            else status.text = "Chưa cấp quyền Micro. Bạn có thể bật trong Cài đặt ứng dụng."
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!requireAccount()) return
        window.statusBarColor = d.bg
        window.navigationBarColor = d.white
        setContentView(R.layout.khiemthinh_phude)
        live = bind(R.id.live)
        status = bind(R.id.status)
        subtitle = bind(R.id.subtitle)
        toggle = bind(R.id.toggle)
        onTap(R.id.back) { finish() }
        onTap(R.id.toggle) { if (running) stopListening() else requestMicrophone() }
        onTap(R.id.copy) { copyText() }
        onTap(R.id.clear) {
            saved.clear()
            subtitle.text = "Chưa có nội dung"
            live.text = "Đã xóa"
        }
    }

    private fun requestMicrophone() {
        if (
            ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
            startListening()
        else askMic.launch(Manifest.permission.RECORD_AUDIO)
    }

    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text =
                "Điện thoại chưa có dịch vụ nhận dạng giọng nói. Hãy kiểm tra ứng dụng nhận giọng nói trong Cài đặt."
            return
        }
        running = true
        failures = 0
        session++
        toggle.text = "■  Dừng nghe"
        live.text = "Đang khởi động micro…"
        status.text = "Đang nghe. Nói rõ ràng bằng tiếng Việt."
        recognizer?.destroy()
        recognizer = null
        recognizer =
            SpeechRecognizer.createSpeechRecognizer(this).apply {
                setRecognitionListener(
                    object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            if (running) {
                                live.text = "Đang nghe…"
                                status.text = "Micro đã sẵn sàng"
                            }
                        }

                        override fun onBeginningOfSpeech() {
                            if (running) status.text = "Đã phát hiện giọng nói"
                        }

                        override fun onRmsChanged(rmsdB: Float) {}

                        override fun onBufferReceived(buffer: ByteArray?) {}

                        override fun onEndOfSpeech() {
                            if (running) status.text = "Đang xử lý lời nói…"
                        }

                        override fun onError(error: Int) {
                            if (!running) return
                            if (error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
                                stopListening()
                                status.text = "Không có quyền dùng Micro."
                                return
                            }
                            if (
                                error == SpeechRecognizer.ERROR_NO_MATCH ||
                                    error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT
                            ) {
                                failures = 0
                                retryAfter(350L)
                                return
                            }
                            failures++
                            if (failures >= 3) {
                                stopListening()
                                status.text =
                                    "Dịch vụ giọng nói đang lỗi (mã $error). Kiểm tra Internet hoặc thử lại."
                            } else retryAfter(1000L)
                        }

                        override fun onResults(results: Bundle?) {
                            if (!running) return
                            val text =
                                results
                                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                                    ?.firstOrNull()
                                    .orEmpty()
                                    .trim()
                            if (text.isNotEmpty()) {
                                if (saved.isNotEmpty()) saved.append("\n")
                                saved.append(text)
                                subtitle.text = saved.toString()
                                live.text = text
                            }
                            failures = 0
                            retryAfter(300L)
                        }

                        override fun onPartialResults(partialResults: Bundle?) {
                            if (!running) return
                            val text =
                                partialResults
                                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                                    ?.firstOrNull()
                            if (!text.isNullOrBlank()) live.text = text
                        }

                        override fun onEvent(eventType: Int, params: Bundle?) {}
                    }
                )
            }
        listenOnce()
    }

    private fun listenOnce() {
        if (!running) return
        try {
            recognizer?.startListening(
                Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN")
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "vi-VN")
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                }
            )
        } catch (e: Exception) {
            stopListening()
            status.text = "Không thể bật micro: ${e.localizedMessage}"
        }
    }

    private fun retryAfter(ms: Long) {
        val generation = session
        handler.postDelayed({ if (running && generation == session) listenOnce() }, ms)
    }

    private fun stopListening() {
        running = false
        session++
        if (::toggle.isInitialized) toggle.text = "🎤  Bắt đầu nghe"
        recognizer?.cancel()
        recognizer?.destroy()
        recognizer = null
        if (::status.isInitialized)
            status.text = "Đã dừng nghe. Bạn có thể sao chép nội dung đã nhận."
    }

    private fun copyText() {
        if (saved.isEmpty()) {
            Toast.makeText(this, "Chưa có phụ đề để sao chép", Toast.LENGTH_SHORT).show()
            return
        }
        (getSystemService(CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(
            ClipData.newPlainText("Phụ đề SignLearn AI", saved.toString())
        )
        Toast.makeText(this, "Đã sao chép phụ đề", Toast.LENGTH_SHORT).show()
    }

    override fun onStop() {
        stopListening()
        super.onStop()
    }

    override fun onDestroy() {
        stopListening()
        super.onDestroy()
    }
}
