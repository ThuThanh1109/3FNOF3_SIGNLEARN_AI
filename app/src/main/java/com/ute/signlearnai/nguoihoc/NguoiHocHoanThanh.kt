package com.ute.signlearnai.nguoihoc

// Giao diện trong res/layout
// nghoc_ketquakiemtra.xml  —  Kết quả bài kiểm tra 10 câu
// nghoc_hoanthanhbaihoc.xml  —  Hoàn thành bài học và mở bài tiếp theo

import com.ute.signlearnai.*

internal object NguoiHocHoanThanh {
    fun hienThi(a: ManHinhChinh) {
        if (a.quizFinished) {
            val v = a.showPage(R.layout.nghoc_ketquakiemtra)
            v.label(R.id.score, "${a.quizScore} / 10")
            v.label(
                R.id.feedback,
                if (a.quizScore >= 8) "Bạn đã nắm khá tốt A–D."
                else "Hãy xem lại các ký hiệu và thử tiếp.",
            )
            v.onTap(R.id.restart) { a.startQuiz() }
            v.onTap(R.id.progress) { a.go("HOC_TIEN_DO") }
            return
        }
        val v = a.showPage(R.layout.nghoc_hoanthanhbaihoc)
        v.label(
            R.id.feedback,
            "Bạn đã xem xong ${SignDataRepository.getLessonById(a.lessonId).title}. Điểm luyện chỉ được tính khi thực sự dùng camera.",
        )
        v.label(R.id.score, "+ ${AppProgress.scores(a)[a.lessonId] ?: 0} điểm luyện")
        v.onTap(R.id.next_lesson) {
            a.topicId = SignDataRepository.getLessonById(a.lessonId).topicId
            val lessons = SignDataRepository.getLessonsByTopic(a.topicId)
            val idx = lessons.indexOfFirst { it.id == a.lessonId }
            if (idx >= 0 && idx < lessons.lastIndex) {
                a.lessonId = lessons[idx + 1].id
                a.go("HOC_CHI_TIET")
            } else a.go("HOC_KHAM_PHA")
        }
        v.onTap(R.id.explore) { a.go("HOC_KHAM_PHA") }
    }
}
