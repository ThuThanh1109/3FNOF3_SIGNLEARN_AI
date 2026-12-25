package com.ute.signlearnai.nguoihoc

// Giao diện trong res/layout
// nghoc_chude.xml  —  Chi tiết chủ đề, danh sách ký hiệu và ôn nhanh
// chung_mau_thetrang.xml  —  Thẻ chức năng nền trắng
// chung_mau_thexanh.xml  —  Thẻ chức năng nền xanh nhạt

import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import com.ute.signlearnai.*

internal object NguoiHocChuDe {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.nghoc_chude)
        val list = v.bind<LinearLayout>(R.id.lessons)
        v.label(R.id.page_title, SignDataRepository.getTopicTitle(a.topicId))
        v.label(
            R.id.page_desc,
            "${SignDataRepository.getLessonsByTopic(a.topicId).size} ký hiệu · Dành cho người mới bắt đầu",
        )
        AnhChuDe.bind(v.bind(R.id.topic_image), a.topicId)
        val lessons = SignDataRepository.getLessonsByTopic(a.topicId)
        lessons.forEachIndexed { idx, l ->
            val score = AppProgress.scores(a)[l.id] ?: 0
            val state =
                when {
                    V8Catalog.passed(l.id, score) -> "Đạt mốc luyện"
                    AppProgress.viewed(a, l.id) -> "Đã học"
                    else -> "Chưa học"
                }
            val layout =
                if (idx % 2 == 0) R.layout.chung_mau_thetrang else R.layout.chung_mau_thexanh
            list.feature(l.cardLabel, "${l.title} · $state", "${idx + 1}", layout) {
                a.lessonId = l.id
                a.go("HOC_CHI_TIET")
            }
        }
        v.show(R.id.empty, lessons.isEmpty())
        v.show(R.id.quick_quiz, lessons.size >= 4)
        v.onTap(R.id.quick_quiz) { topicQuiz(a, lessons) }
    }

    private fun topicQuiz(a: ManHinhChinh, lessons: List<SignLesson>) {
        val questions = lessons.shuffled().take(5)
        var score = 0
        fun ask(i: Int) {
            if (i >= questions.size) {
                AppProgress.markStudy(a)
                AlertDialog.Builder(a)
                    .setTitle("Hoàn thành ôn nhanh")
                    .setMessage(
                        "Bạn trả lời đúng $score/${questions.size} câu. Đây là điểm ôn chữ, không phải điểm camera."
                    )
                    .setPositiveButton("Đóng") { _, _ -> a.draw() }
                    .show()
                return
            }
            val question = questions[i]
            val options =
                (lessons.filter { it.id != question.id }.shuffled().take(3) + question).shuffled()
            AlertDialog.Builder(a)
                .setTitle(
                    "Câu ${i+1}/${questions.size} · ${question.steps.joinToString(" · "){it.description}}"
                )
                .setItems(options.map { it.title }.toTypedArray()) { _, choice ->
                    val correct = options[choice].id == question.id
                    if (correct) score++
                    AlertDialog.Builder(a)
                        .setTitle(if (correct) "✓ Chính xác" else "Đáp án: ${question.title}")
                        .setMessage(question.steps.joinToString("\n") { it.description })
                        .setPositiveButton("Tiếp tục") { _, _ -> ask(i + 1) }
                        .show()
                }
                .setNegativeButton("Dừng", null)
                .show()
        }
        ask(0)
    }
}
