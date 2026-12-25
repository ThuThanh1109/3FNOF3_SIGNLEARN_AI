package com.ute.signlearnai.nguoihoc

// Giao diện trong res/layout
// nghoc_trangchu.xml  —  Trang chủ người học, mục tiêu và bài học gợi ý

import com.ute.signlearnai.*

internal object NguoiHocTrangChu {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.nghoc_trangchu)
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        v.label(
            R.id.greeting,
            when (hour) {
                in 5..10 -> "Chào buổi sáng,"
                in 11..17 -> "Chào buổi chiều,"
                else -> "Chào buổi tối,"
            },
        )
        v.label(
            R.id.display_name,
            a.auth.currentUser?.displayName?.takeIf { it.isNotBlank() } ?: "Bạn 👋",
        )
        v.label(R.id.days, "🔥  ${AppProgress.streak(a)} ngày luyện tập liên tiếp")
        val studied = AppProgress.studiedToday(a)
        v.label(R.id.goal_label, if (studied) "Đã đạt" else "0/1")
        v.setProgressValue(R.id.goal_progress, if (studied) 1 else 0, 1)
        v.label(R.id.feature_desc, "${AppProgress.favorites(a).size} bài yêu thích")
        AnhChuDe.bind(v.bind(R.id.topic_image), SignDataRepository.TOPIC_GREETINGS)
        fun openGreetings() {
            a.topicId = SignDataRepository.TOPIC_GREETINGS
            a.go("HOC_CHU_DE")
        }
        v.onTap(R.id.explore) { a.go("HOC_KHAM_PHA") }
        v.onTap(R.id.streak) { a.go("POP_STREAK") }
        v.onTap(R.id.practice) { a.go("HOC_NHAN_DIEN") }
        v.onTap(R.id.section_action) { openGreetings() }
        v.onTap(R.id.lesson) { openGreetings() }
        v.onTap(R.id.favorites) { a.go("HOC_YEU_THICH") }
        v.onTap(R.id.quiz) { a.startQuiz() }
    }
}
