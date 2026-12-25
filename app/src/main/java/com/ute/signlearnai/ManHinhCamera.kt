package com.ute.signlearnai

// Giao diện trong res/layout
// chung_camera.xml  —  Camera trực tiếp, nhận diện bàn tay và chấm điểm

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.AspectRatio
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import java.util.ArrayDeque
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class ManHinhCamera : ManHinhCanTaiKhoan() {
    companion object {
        const val LA_HOC = "la_hoc"
        const val CHU_MUC_TIEU = "chu_muc_tieu"
        const val BAI_MUC_TIEU = "bai_muc_tieu"
        const val KET_QUA_DIEM = "ket_qua_diem"
        const val KET_QUA_NHAN_XET = "ket_qua_nhan_xet"
        const val KET_QUA_CHU = "ket_qua_chu"
    }

    private val d = GiaoDien
    private lateinit var preview: PreviewView
    private lateinit var overlay: HandOverlayView
    private lateinit var status: TextView
    private lateinit var resultText: TextView
    private lateinit var toggle: TextView
    private lateinit var openCameraButton: TextView
    private lateinit var changeCameraButton: TextView
    private lateinit var executor: ExecutorService
    private lateinit var analyzer: PhanTichCamera
    private var provider: ProcessCameraProvider? = null
    private var facing = CameraSelector.LENS_FACING_FRONT
    private val letter by lazy {
        intent.getStringExtra(CHU_MUC_TIEU)?.uppercase(Locale.ROOT) ?: "A"
    }
    private val practice by lazy { intent.getBooleanExtra(LA_HOC, false) }
    private val lessonId by lazy { intent.getStringExtra(BAI_MUC_TIEU).orEmpty() }
    private val rules by lazy { if (practice) V8Catalog.rules(lessonId) else null }
    private val ruleSession by lazy { rules?.let { RuleSession(it) } }
    private val needsFace by lazy { rules?.any { it.zone != "ANY" } == true }
    private val targetTitle by lazy {
        if (lessonId.isNotBlank()) SignDataRepository.getLessonById(lessonId).cardLabel else letter
    }
    @Volatile private var cameraOpen = false
    @Volatile private var detecting = false
    private var lastFrame = 0L
    private val scores = ArrayDeque<SignScoreResult>()
    private val votes = ArrayDeque<String>()
    private val letters = StringBuilder()
    private var lastAccepted = ""
    private var missingStart = 0L
    private var mayRepeat = true
    private var lastScore = 0
    private var lastComment = ""
    private var openRequest = 0
    @Volatile private var detectionSession = 0
    private lateinit var cameraTag: TextView
    private var stagePreview: ImageView? = null
    private var shownStage = -1

    private val permission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!requireAccount()) return@registerForActivityResult
            if (granted) openCamera()
            else status.text = "Chưa cấp quyền Camera. Hãy cấp quyền để nhận diện tay."
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!requireAccount()) return
        window.statusBarColor = d.bg
        window.navigationBarColor = d.white
        executor = Executors.newSingleThreadExecutor()
        analyzer = PhanTichCamera(applicationContext)
        buildScreen()
        requestCamera()
    }

    private fun buildScreen() {
        setContentView(R.layout.chung_camera)
        onTap(R.id.back) { closeResult() }
        bind<TextView>(R.id.camera_title).text =
            if (practice) "  Luyện: $targetTitle" else "  Ký hiệu → Văn bản"
        if (rules != null) bind<TextView>(R.id.camera_type).text = "● MỐC TAY"
        bind<TextView>(R.id.instructions).text =
            if (practice && rules != null)
                "${if(needsFace)"Đưa mặt và thân trên vào khung." else "Đưa tay vào khung."} Làm theo từng mốc. Điểm là tỷ lệ mốc đạt, không phải độ chính xác AI."
            else if (practice) "Giữ tư thế chữ $letter trước camera để nhận điểm phù hợp."
            else "Giơ tay để thử tự nhận A–D. Điểm phù hợp không phải xác suất AI."
        bind<View>(R.id.camera_box).clipToOutline = true
        preview =
            bind<PreviewView>(R.id.camera_preview).apply {
                scaleType = PreviewView.ScaleType.FIT_CENTER
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            }
        overlay = bind(R.id.hand_overlay)
        cameraTag = bind(R.id.camera_tag)
        if (rules != null) {
            stagePreview = bind<ImageView>(R.id.stage_preview).apply { visibility = View.VISIBLE }
            showStage(0)
        }
        status = bind(R.id.status)
        resultText = bind(R.id.result)
        openCameraButton = bind(R.id.open_camera)
        toggle = bind(R.id.detect)
        changeCameraButton = bind(R.id.switch_camera)
        openCameraButton.setOnClickListener { if (cameraOpen) stopCamera() else requestCamera() }
        toggle.setOnClickListener { if (detecting) stopDetecting() else startDetecting() }
        changeCameraButton.setOnClickListener { switchCamera() }
        if (practice) {
            resultText.text = "Chưa chấm điểm"
            bind<View>(R.id.edit_actions).visibility = View.GONE
            bind<TextView>(R.id.finish_camera).text = "Chốt kết quả"
        } else {
            onTap(R.id.insert_space) {
                if (letters.isNotEmpty() && letters.last() != ' ') letters.append(' ')
                updateResult()
            }
            onTap(R.id.delete_last) {
                if (letters.isNotEmpty()) letters.deleteCharAt(letters.lastIndex)
                lastAccepted = ""
                votes.clear()
                mayRepeat = true
                updateResult()
            }
            onTap(R.id.clear) {
                letters.clear()
                lastAccepted = ""
                votes.clear()
                mayRepeat = true
                updateResult()
            }
        }
        onTap(R.id.finish_camera) { closeResult() }
    }

    private fun showStage(index: Int) {
        val list = rules ?: return
        val actual = index.coerceIn(0, list.lastIndex)
        if (shownStage == actual) return
        shownStage = actual
        val id = resources.getIdentifier("pose_${lessonId}_${actual+1}", "drawable", packageName)
        if (id != 0) stagePreview?.setImageResource(id)
        stagePreview?.contentDescription = list[actual].hint
    }

    private fun requestCamera() {
        if (
            ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
            openCamera()
        else permission.launch(Manifest.permission.CAMERA)
    }

    private fun openCamera() {
        val serial = ++openRequest
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener(
            {
                if (serial != openRequest || isFinishing || isDestroyed || !requireAccount())
                    return@addListener
                try {
                    provider = future.get()
                    bindCamera(provider!!)
                } catch (e: Exception) {
                    status.text = "Không mở được camera: ${e.localizedMessage}"
                }
            },
            ContextCompat.getMainExecutor(this),
        )
    }

    private fun bindCamera(p: ProcessCameraProvider) {
        val front = CameraSelector.Builder().requireLensFacing(facing).build()
        val selector =
            if (p.hasCamera(front)) front
            else
                CameraSelector.DEFAULT_BACK_CAMERA.also { facing = CameraSelector.LENS_FACING_BACK }
        val previewUse = Preview.Builder().setTargetAspectRatio(AspectRatio.RATIO_4_3).build()
        previewUse.setSurfaceProvider(preview.surfaceProvider)
        val image =
            ImageAnalysis.Builder()
                .setTargetResolution(android.util.Size(640, 480))
                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
        image.setAnalyzer(executor) { frame -> analyzeFrame(frame) }
        p.unbindAll()
        p.bindToLifecycle(this, selector, previewUse, image)
        detectionSession++
        cameraOpen = true
        detecting = false
        scores.clear()
        votes.clear()
        ruleSession?.reset()
        lastScore = 0
        lastComment = ""
        overlay.clear()
        cameraTag.text =
            if (facing == CameraSelector.LENS_FACING_FRONT) "● CAMERA TRƯỚC" else "● CAMERA SAU"
        status.text = "Camera đã bật. Giơ tay rồi nhấn Bắt đầu nhận diện."
        toggle.text = "Bắt đầu nhận diện"
        openCameraButton.text = "Tắt camera"
    }

    private fun startDetecting() {
        if (!cameraOpen) {
            status.text = "Bạn cần bật camera trước"
            return
        }
        detectionSession++
        detecting = true
        scores.clear()
        votes.clear()
        ruleSession?.reset()
        missingStart = 0L
        mayRepeat = true
        lastScore = 0
        lastComment = ""
        if (practice) resultText.text = "Đang chấm điểm…"
        showStage(0)
        status.text =
            rules?.firstOrNull()?.hint ?: "Đang nhận diện. Giữ bàn tay rõ trong khung hình."
        toggle.text = "Dừng nhận diện"
    }

    private fun stopDetecting() {
        detectionSession++
        detecting = false
        toggle.text = "Bắt đầu nhận diện"
        overlay.clear()
        if (practice) {
            val actual = ruleSession?.result()
            if (actual != null) {
                lastScore = actual.score
                lastComment = actual.hint
                resultText.text = "${actual.completed}/${actual.total} mốc · ${actual.score}/100"
                status.text =
                    if (actual.hasSample) actual.hint else "Chưa có dữ liệu camera để đánh giá."
            } else if (scores.isNotEmpty()) {
                val sorted = scores.sortedBy { it.score }
                val median = sorted[sorted.size / 2]
                lastScore = median.score
                lastComment = median.feedback
                resultText.text =
                    "Điểm chữ $letter: $lastScore/100 ${if(lastScore>=75)"· Đạt" else "· Chưa đạt"}"
                status.text = lastComment
            } else status.text = "Chưa phát hiện được bàn tay để chấm điểm."
        } else status.text = "Đã dừng. Lưu nội dung để quay lại hoặc tiếp tục nhận diện."
    }

    private fun analyzeFrame(frame: ImageProxy) {
        try {
            if (!cameraOpen || !detecting) return
            val session = detectionSession
            val now = SystemClock.elapsedRealtime()
            if (now - lastFrame < 130L) return
            lastFrame = now
            val result = analyzer.analyze(frame, now, needsFace)
            val hand = result.result.landmarks().firstOrNull()
            runOnUiThread {
                if (
                    isFinishing ||
                        isDestroyed ||
                        !cameraOpen ||
                        !detecting ||
                        session != detectionSession ||
                        !requireAccount()
                )
                    return@runOnUiThread
                overlay.setResults(
                    result.result,
                    result.width,
                    result.height,
                    facing == CameraSelector.LENS_FACING_FRONT,
                )
                if (practice && ruleSession != null) {
                    val tracked =
                        result.result
                            .landmarks()
                            .filter { it.size == 21 }
                            .map { points ->
                                RuleHand(
                                    points.map { p ->
                                        RulePoint(
                                            p.x() * result.width,
                                            p.y() * result.height,
                                            p.z() * result.width,
                                        )
                                    }
                                )
                            }
                    val evaluation = ruleSession!!.update(tracked, result.face, now)
                    lastScore = evaluation.score
                    lastComment = evaluation.hint
                    resultText.text =
                        "${evaluation.completed}/${evaluation.total} mốc · ${evaluation.score}/100"
                    status.text = evaluation.hint
                    showStage(evaluation.completed)
                    if (evaluation.done) {
                        detecting = false
                        toggle.text = "Luyện lại"
                        status.text = "✓ ${evaluation.hint}"
                    }
                } else if (hand == null || hand.size < 21) {
                    if (missingStart == 0L) missingStart = now
                    if (now - missingStart > 650L) mayRepeat = true
                    votes.clear()
                    status.text = "Chưa thấy đủ 21 khớp tay. Đưa cả bàn tay vào khung hình."
                } else {
                    missingStart = 0L
                    if (practice) {
                        val score =
                            SignEvaluator.evaluateLetter(letter, hand, result.width, result.height)
                        scores.addLast(score)
                        while (scores.size > 60) scores.removeFirst()
                        status.text = "$letter · ${score.score}/100 — ${score.feedback}"
                    } else processFree(hand, result.width, result.height)
                }
            }
        } catch (e: Exception) {
            runOnUiThread {
                if (!isFinishing && !isDestroyed) {
                    detecting = false
                    toggle.text = "Bắt đầu nhận diện"
                    status.text = "Lỗi camera/AI: ${e.localizedMessage}"
                }
            }
        } finally {
            frame.close()
        }
    }

    private fun processFree(hand: List<NormalizedLandmark>, width: Int, height: Int) {
        val sorted =
            listOf("A", "B", "C", "D")
                .map { it to SignEvaluator.evaluateLetter(it, hand, width, height).score }
                .sortedByDescending { it.second }
        val best = sorted[0]
        val second = sorted[1]
        val threshold = NguongNhanDien.get(this)
        val candidate =
            if (best.second >= threshold && best.second - second.second >= 10) best.first else ""
        votes.addLast(candidate)
        while (votes.size > 8) votes.removeFirst()
        if (candidate.isNotBlank() && votes.size >= 6 && votes.count { it == candidate } >= 6) {
            if (lastAccepted != candidate || mayRepeat) {
                letters.append(candidate)
                lastAccepted = candidate
                mayRepeat = false
                updateResult()
            }
            status.text =
                "Đang thấy $candidate (điểm phù hợp ${best.second}/100). Đưa tay ra khỏi khung trước khi nhập lại cùng chữ."
        } else
            status.text =
                if (candidate.isBlank())
                    "Chưa chắc là A–D. Chữ gần nhất: ${best.first} ${best.second}/100; ${second.first} ${second.second}/100."
                else "Có thể là chữ $candidate. Giữ tư thế ổn định..."
    }

    private fun updateResult() {
        resultText.text = "Ký tự nhận được: ${if(letters.isEmpty())"(trống)" else letters}"
    }

    private fun switchCamera() {
        if (!cameraOpen) return
        val p = provider ?: return
        val other =
            if (facing == CameraSelector.LENS_FACING_FRONT) CameraSelector.LENS_FACING_BACK
            else CameraSelector.LENS_FACING_FRONT
        val sel = CameraSelector.Builder().requireLensFacing(other).build()
        try {
            if (p.hasCamera(sel)) {
                facing = other
                bindCamera(p)
            } else status.text = "Thiết bị không có camera còn lại."
        } catch (e: Exception) {
            status.text = "Không chuyển được camera: ${e.localizedMessage}"
        }
    }

    private fun stopCamera() {
        if (detecting) stopDetecting()
        detectionSession++
        openRequest++
        cameraOpen = false
        detecting = false
        provider?.unbindAll()
        overlay.clear()
        status.text = "Đã tắt camera"
        toggle.text = "Bắt đầu nhận diện"
        openCameraButton.text = "Bật camera"
    }

    private fun closeResult() {
        if (detecting) stopDetecting()
        setResult(
            Activity.RESULT_OK,
            Intent().apply {
                putExtra(LA_HOC, practice)
                putExtra(
                    KET_QUA_DIEM,
                    if (
                        practice &&
                            (ruleSession?.result()?.hasSample == true ||
                                (ruleSession == null && scores.isNotEmpty()))
                    )
                        lastScore
                    else -1,
                )
                putExtra(KET_QUA_NHAN_XET, lastComment)
                putExtra(KET_QUA_CHU, letters.toString())
            },
        )
        finish()
    }

    @Deprecated("Use custom close")
    override fun onBackPressed() {
        closeResult()
    }

    override fun onDestroy() {
        if (::overlay.isInitialized) stopCamera()
        if (::executor.isInitialized) {
            if (::analyzer.isInitialized) executor.execute { analyzer.close() }
            executor.shutdown()
        }
        super.onDestroy()
    }
}
