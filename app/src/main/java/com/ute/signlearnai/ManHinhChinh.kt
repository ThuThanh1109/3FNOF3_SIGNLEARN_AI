package com.ute.signlearnai

// Giao diện trong res/layout
// admin_xacminhquyen.xml  —  Đang xác minh quyền quản trị
// chung_khungchinh.xml  —  Khung chính sau đăng nhập, tiêu đề và vùng chứa trang
// chung_thongbao.xml  —  Thông báo khi không tìm thấy trang

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.io.File
import java.util.Locale

class ManHinhChinh : ManHinhCanTaiKhoan(), TextToSpeech.OnInitListener {
    val d = GiaoDien
    val auth by lazy { FirebaseAuth.getInstance() }
    val db by lazy { FirebaseFirestore.getInstance() }
    private lateinit var backButton: android.widget.TextView
    lateinit var content: LinearLayout
        private set

    private lateinit var footer: LinearLayout
    private lateinit var scroller: ScrollView
    var page: String = "HOC_TRANG_CHU"
        private set

    var topicId: String = SignDataRepository.TOPIC_GREETINGS
    var lessonId: String = "alpha_a"
    var quizIndex = 0
    var quizScore = 0
    var selectedQuizAnswer = ""
    var quizFinished = false
    var quizLetters = List(10) { "ABCD"[it % 4].toString() }.shuffled()
    var exploreFilter = 0
    var exploreQuery = ""

    fun startQuiz() {
        quizIndex = 0
        quizScore = 0
        selectedQuizAnswer = ""
        quizFinished = false
        quizLetters = List(10) { "ABCD"[it % 4].toString() }.shuffled()
        if (page == "HOC_KIEM_TRA") draw() else go("HOC_KIEM_TRA")
    }

    fun finishLesson() {
        if (!requireAccount()) return
        quizFinished = false
        AppProgress.complete(this, lessonId)
        go("HOC_HOAN_THANH")
    }

    fun consumeVideo() {
        recordedVideo = ""
    }

    private fun discardVideo() {
        if (recordedVideo.isNotBlank()) runCatching { File(recordedVideo).delete() }
        recordedVideo = ""
    }

    var videoStatus: android.widget.TextView? = null
    var historyIndex = 0
    var selectedAdminUserId = ""
    var cameraText = ""
    var cameraScore = 0
    var cameraFeedback = ""
    var role: String = "LEARNER"
        private set

    var adminVerified = false
        private set

    private val previous = ArrayDeque<String>()
    private var voiceCallback: ((String) -> Unit)? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private val cameraResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
            if (!requireAccount()) return@registerForActivityResult
            if (res.resultCode == Activity.RESULT_OK) {
                val data = res.data
                cameraText = data?.getStringExtra(ManHinhCamera.KET_QUA_CHU).orEmpty()
                cameraScore = data?.getIntExtra(ManHinhCamera.KET_QUA_DIEM, -1) ?: -1
                cameraFeedback = data?.getStringExtra(ManHinhCamera.KET_QUA_NHAN_XET).orEmpty()
                if (data?.getBooleanExtra(ManHinhCamera.LA_HOC, false) == true) {
                    if (cameraScore < 0) {
                        Toast.makeText(
                                this,
                                "Chưa có khung hình đủ điều kiện chấm điểm.",
                                Toast.LENGTH_LONG,
                            )
                            .show()
                        go("HOC_SAN_SANG")
                        return@registerForActivityResult
                    }
                    if (cameraScore >= 0) {
                        AppProgress.saveScore(this, lessonId, cameraScore)
                        AppProgress.markStudy(this)
                        auth.currentUser?.uid?.let { uid ->
                            db.collection("users")
                                .document(uid)
                                .set(
                                    mapOf(
                                        "lessonScores" to
                                            mapOf(
                                                lessonId to
                                                    (AppProgress.scores(this)[lessonId]
                                                        ?: cameraScore)
                                            )
                                    ),
                                    com.google.firebase.firestore.SetOptions.merge(),
                                )
                        }
                    }
                    go(
                        if (V8Catalog.passed(lessonId, cameraScore)) "HOC_KET_QUA_TOT"
                        else "HOC_KET_QUA_SUA"
                    )
                } else {
                    if (page == "KT_CAMERA" || page == "HOC_NHAN_DIEN") draw()
                }
            }
        }
    private val voiceResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (!requireAccount()) return@registerForActivityResult
            if (result.resultCode == Activity.RESULT_OK) {
                val text =
                    result.data
                        ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                        ?.firstOrNull()
                if (!text.isNullOrBlank()) {
                    voiceCallback?.invoke(text)
                }
            }
        }
    var recordedVideo: String = ""
        private set

    private val videoResult =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
            if (!requireAccount()) return@registerForActivityResult
            if (res.resultCode == Activity.RESULT_OK) {
                val uri = res.data?.data
                if (uri != null)
                    try {
                        val folder =
                            File(filesDir, "video_${requireNotNull(auth.currentUser?.uid)}").apply {
                                mkdirs()
                            }
                        val out = File(folder, "sign_${System.currentTimeMillis()}.mp4")
                        contentResolver.openInputStream(uri).use { input ->
                            if (input == null)
                                throw IllegalStateException("Không truy cập được video")
                            out.outputStream().use { output -> input.copyTo(output) }
                        }
                        discardVideo()
                        recordedVideo = out.absolutePath
                        videoStatus?.text = "✓ Đã quay video · ${out.length()/1024} KB"
                        Toast.makeText(this, "Đã chuẩn bị video ${out.name}", Toast.LENGTH_SHORT)
                            .show()
                    } catch (e: Exception) {
                        Toast.makeText(
                                this,
                                "Lưu video lỗi: ${e.localizedMessage}",
                                Toast.LENGTH_LONG,
                            )
                            .show()
                    }
            }
        }

    companion object {
        const val EXTRA_PAGE = "man_hinh"

        fun open(c: Context, page: String) {
            c.startActivity(
                Intent(c, ManHinhChinh::class.java).putExtra(EXTRA_PAGE, page).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!requireAccount()) return
        role = AppProgress.role(this)
        page =
            intent.getStringExtra(EXTRA_PAGE)
                ?: if (role == "DEAF") "KT_TRANG_CHU" else "HOC_TRANG_CHU"
        savedInstanceState?.let { state ->
            page = state.getString("page") ?: page
            topicId = state.getString("topic") ?: topicId
            lessonId = state.getString("lesson") ?: lessonId
            quizIndex = state.getInt("quizIndex")
            quizScore = state.getInt("quizScore")
            quizFinished = state.getBoolean("quizFinished")
            selectedQuizAnswer = state.getString("selectedAnswer").orEmpty()
            quizLetters = state.getStringArrayList("quizLetters") ?: quizLetters
            cameraText = state.getString("cameraText").orEmpty()
            cameraScore = state.getInt("cameraScore")
            cameraFeedback = state.getString("cameraFeedback").orEmpty()
            historyIndex = state.getInt("historyIndex")
            selectedAdminUserId = state.getString("adminUser").orEmpty()
            recordedVideo = state.getString("video").orEmpty()
            state.getStringArrayList("previous")?.let { previous.addAll(it) }
        }
        if (page.startsWith("QTR_")) {
            val user = auth.currentUser
            if (user == null) {
                denyAdmin()
                return
            }
            setContentView(R.layout.admin_xacminhquyen)
            db.collection("users")
                .document(user.uid)
                .get()
                .addOnSuccessListener { doc ->
                    if (!requireAccount()) return@addOnSuccessListener
                    if (doc.getString("userRole") == "ADMIN") {
                        adminVerified = true
                        buildContainer()
                    } else denyAdmin()
                }
                .addOnFailureListener { denyAdmin() }
        } else buildContainer()
    }

    private fun denyAdmin() {
        if (isFinishing || isDestroyed) return
        Toast.makeText(
                this,
                "Không có quyền quản trị hoặc chưa kết nối Firebase.",
                Toast.LENGTH_LONG,
            )
            .show()
        auth.signOut()
        ManHinhCanTaiKhoan.veDangNhap(this)
    }

    private fun buildContainer() {
        window.statusBarColor = d.bg
        window.navigationBarColor = d.white
        volumeControlStream = AudioManager.STREAM_MUSIC
        setContentView(R.layout.chung_khungchinh)
        scroller = bind(R.id.scroller)
        content = bind(R.id.page_container)
        footer = bind(R.id.bottom_nav)
        backButton = bind(R.id.back)
        backButton.setOnClickListener { onBackPressed() }
        bind<android.widget.TextView>(R.id.role_badge).text =
            when {
                page.startsWith("QTR_") -> "QUẢN TRỊ"
                role == "DEAF" -> "GIAO TIẾP"
                else -> "NGƯỜI HỌC"
            }
        if (tts == null) tts = TextToSpeech(this, this)
        draw()
    }

    fun go(dest: String) {
        if (!requireAccount()) return
        if (dest == page) return
        if (dest.startsWith("GT_")) {
            go("KT_CONG_CU")
            return
        }
        if (dest.startsWith("QTR_") && !adminVerified) {
            denyAdmin()
            return
        }
        if (page == "KT_THEM_KY_HIEU" && dest != "KT_THEM_KY_HIEU") {
            discardVideo()
            videoStatus = null
        }
        if (dest == "HOC_KIEM_TRA" && page == "POP_THOAT_KIEM_TRA") {
            back()
            return
        }
        if (isTop(dest)) previous.clear()
        else if (previous.lastOrNull() != page) previous.addLast(page)
        if (dest == "HOC_HOAN_THANH" && quizFinished) {
            previous.clear()
            previous.addLast("HOC_TRANG_CHU")
        }
        page = dest
        draw()
    }

    private fun isTop(p: String) =
        p in
            setOf(
                "HOC_TRANG_CHU",
                "HOC_KHAM_PHA",
                "HOC_NHAN_DIEN",
                "HOC_TIEN_DO",
                "KT_TRANG_CHU",
                "KT_CONG_CU",
                "KT_CAMERA",
                "KT_TU_DIEN",
                "CHUNG_HO_SO",
                "QTR_TONG_QUAN",
                "QTR_NGUOI_DUNG",
                "QTR_NOI_DUNG",
                "QTR_DUYET",
                "QTR_BAO_CAO",
            )

    fun back() {
        if (page == "KT_THEM_KY_HIEU") {
            discardVideo()
            videoStatus = null
        }
        val home =
            if (adminVerified) "QTR_TONG_QUAN"
            else if (role == "DEAF") "KT_TRANG_CHU" else "HOC_TRANG_CHU"
        if (previous.isNotEmpty()) {
            page = previous.removeLast()
            draw()
        } else if (page != home) {
            page = home
            draw()
        } else finish()
    }

    fun draw() {
        if (!requireAccount()) return
        if (!::content.isInitialized) return
        content.removeAllViews()
        footer.removeAllViews()
        backButton.visibility = if (isTop(page)) View.GONE else View.VISIBLE
        when {
            page.startsWith("HOC_") -> TrangNguoiHoc.render(this, page)
            page.startsWith("KT_") -> TrangKhiemThinh.render(this, page)
            page.startsWith("QTR_") -> TrangQuanTri.render(this, page)
            page.startsWith("POP_") -> TrangDungChung.render(this, page)
            else -> TrangDungChung.render(this, page)
        }
        val items =
            when {
                adminVerified ->
                    listOf(
                        Triple("QTR_TONG_QUAN", "⌂", "Tổng quan"),
                        Triple("QTR_NGUOI_DUNG", "♙", "Người dùng"),
                        Triple("QTR_NOI_DUNG", "▤", "Nội dung"),
                        Triple("QTR_DUYET", "✓", "Duyệt"),
                        Triple("QTR_BAO_CAO", "▥", "Báo cáo"),
                    )
                role == "DEAF" ->
                    listOf(
                        Triple("KT_TRANG_CHU", "⌂", "Trang chủ"),
                        Triple("KT_CONG_CU", "▦", "Công cụ"),
                        Triple("KT_CAMERA", "◎", "Camera"),
                        Triple("KT_TU_DIEN", "▤", "Từ điển"),
                        Triple("CHUNG_HO_SO", "♙", "Tài khoản"),
                    )
                else ->
                    listOf(
                        Triple("HOC_TRANG_CHU", "⌂", "Trang chủ"),
                        Triple("HOC_KHAM_PHA", "⌕", "Khám phá"),
                        Triple("HOC_NHAN_DIEN", "◎", "Camera"),
                        Triple("HOC_TIEN_DO", "▥", "Tiến độ"),
                        Triple("CHUNG_HO_SO", "♙", "Tài khoản"),
                    )
            }
        footer.visibility = if (isTop(page)) View.VISIBLE else View.GONE
        if (isTop(page)) d.bindNavigation(footer, items, page) { go(it) }
        scroller.scrollTo(0, 0)
    }

    // Mỗi trang con có một XML riêng bên trong vùng cuộn của chung_khungchinh.xml.
    fun showPage(@androidx.annotation.LayoutRes layout: Int): View = content.inflateItem(layout)

    fun heading(title: String) {
        showPage(R.layout.chung_thongbao).label(R.id.page_title, title)
    }

    fun openCamera(practice: Boolean = false) {
        if (!requireAccount()) return
        cameraResult.launch(
            Intent(this, ManHinhCamera::class.java).apply {
                putExtra(ManHinhCamera.LA_HOC, practice)
                putExtra(ManHinhCamera.BAI_MUC_TIEU, if (practice) lessonId else "")
                putExtra(
                    ManHinhCamera.CHU_MUC_TIEU,
                    if (practice) SignDataRepository.getLessonById(lessonId).cardLabel.uppercase()
                    else "",
                )
            }
        )
    }

    fun cameraPermissions(practice: Boolean = false) {
        AlertDialog.Builder(this)
            .setTitle("Cho phép camera và micro?")
            .setMessage(
                "Camera được dùng để phát hiện khớp tay trực tiếp trên máy. Bản này chưa ghi video luyện tập vào máy. Micro chỉ dùng khi bạn chọn nhập giọng nói."
            )
            .setNegativeButton("Để sau", null)
            .setPositiveButton("Cho phép truy cập") { _, _ -> openCamera(practice) }
            .show()
    }

    fun openSpeech(callback: (String) -> Unit) {
        voiceCallback = callback
        try {
            voiceResult.launch(
                Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN")
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Hãy nói nội dung bằng tiếng Việt")
                }
            )
        } catch (_: Exception) {
            Toast.makeText(this, "Chưa có dịch vụ nhận dạng giọng nói.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            ttsReady = false
            runOnUiThread {
                if (!isFinishing)
                    Toast.makeText(
                            this,
                            "Không khởi tạo được bộ máy giọng đọc trên thiết bị.",
                            Toast.LENGTH_LONG,
                        )
                        .show()
            }
            return
        }
        if (tts == null) window.decorView.post { if (!isFinishing) cauHinhGiongDoc() }
        else cauHinhGiongDoc()
    }

    private fun cauHinhGiongDoc() {
        val engine = tts ?: return
        val locale = Locale.forLanguageTag("vi-VN")
        val result =
            if (engine.isLanguageAvailable(locale) >= TextToSpeech.LANG_AVAILABLE)
                engine.setLanguage(locale)
            else TextToSpeech.LANG_NOT_SUPPORTED
        ttsReady = result >= TextToSpeech.LANG_AVAILABLE
        if (!ttsReady) return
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
                                    this@ManHinhChinh,
                                    "Phát giọng nói thất bại. Kiểm tra giọng tiếng Việt trong Cài đặt điện thoại.",
                                    Toast.LENGTH_LONG,
                                )
                                .show()
                    }
                }
            }
        )
    }

    fun speak(t: String) {
        if (!requireAccount()) return
        if (!AppProgress.boolean(this, "sound", true)) {
            Toast.makeText(this, "Giọng đọc đang tắt trong Cài đặt.", Toast.LENGTH_SHORT).show()
            return
        }
        if (!ttsReady) {
            Toast.makeText(
                    this,
                    "Chưa có giọng đọc tiếng Việt. Vào Cài đặt điện thoại → Văn bản thành giọng nói để cài.",
                    Toast.LENGTH_LONG,
                )
                .show()
            return
        }
        val manager = getSystemService(AUDIO_SERVICE) as AudioManager
        if (manager.getStreamVolume(AudioManager.STREAM_MUSIC) == 0) {
            Toast.makeText(this, "Âm lượng Media đang bằng 0.", Toast.LENGTH_LONG).show()
            return
        }
        val result =
            tts?.speak(t, TextToSpeech.QUEUE_FLUSH, null, "signlearn44") ?: TextToSpeech.ERROR
        if (result == TextToSpeech.ERROR)
            Toast.makeText(this, "Không thể đưa văn bản vào hàng đợi giọng đọc.", Toast.LENGTH_LONG)
                .show()
    }

    fun recordVideo() {
        try {
            videoResult.launch(
                Intent(android.provider.MediaStore.ACTION_VIDEO_CAPTURE)
                    .putExtra(android.provider.MediaStore.EXTRA_DURATION_LIMIT, 12)
            )
        } catch (_: Exception) {
            Toast.makeText(this, "Thiết bị không có ứng dụng quay video.", Toast.LENGTH_LONG).show()
        }
    }

    fun setRole(r: String) {
        if (!requireAccount()) return
        role = if (r == "DEAF") "DEAF" else "LEARNER"
        AppProgress.saveRole(this, role)
        auth.currentUser?.uid?.let {
            db.collection("users")
                .document(it)
                .set(
                    mapOf("experienceRole" to role),
                    com.google.firebase.firestore.SetOptions.merge(),
                )
        }
        page = if (role == "DEAF") "KT_TRANG_CHU" else "HOC_TRANG_CHU"
        previous.clear()
        buildContainer()
    }

    fun logout() {
        discardVideo()
        auth.signOut()
        ManHinhCanTaiKhoan.veDangNhap(this)
    }

    @Deprecated("Use app navigation")
    override fun onBackPressed() {
        when (page) {
            "HOC_KIEM_TRA" -> go("POP_THOAT_KIEM_TRA")
            else -> back()
        }
    }

    override fun onSaveInstanceState(out: Bundle) {
        out.putString("page", page)
        out.putString("topic", topicId)
        out.putString("lesson", lessonId)
        out.putInt("quizIndex", quizIndex)
        out.putInt("quizScore", quizScore)
        out.putBoolean("quizFinished", quizFinished)
        out.putString("selectedAnswer", selectedQuizAnswer)
        out.putStringArrayList("quizLetters", ArrayList(quizLetters))
        out.putString("cameraText", cameraText)
        out.putInt("cameraScore", cameraScore)
        out.putString("cameraFeedback", cameraFeedback)
        out.putInt("historyIndex", historyIndex)
        out.putString("adminUser", selectedAdminUserId)
        out.putString("video", recordedVideo)
        out.putStringArrayList("previous", ArrayList(previous))
        super.onSaveInstanceState(out)
    }

    override fun onDestroy() {
        if (isFinishing) discardVideo()
        tts?.shutdown()
        super.onDestroy()
    }
}
