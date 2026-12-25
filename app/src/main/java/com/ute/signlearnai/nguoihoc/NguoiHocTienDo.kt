package com.ute.signlearnai.nguoihoc

// Giao diện trong res/layout
// nghoc_tiendo.xml  —  Tiến độ học tập, điểm và huy hiệu
// nghoc_mau_tiendo.xml  —  Thanh tiến độ của từng chủ đề

import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import com.ute.signlearnai.*

internal object NguoiHocTienDo {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.nghoc_tiendo)
        val list = v.bind<LinearLayout>(R.id.topic_stats)
        v.label(R.id.xp, "${AppProgress.xp(a)} XP")
        v.label(R.id.streak, "${AppProgress.streak(a)} ngày")
        val all = SignDataRepository.getAllLessons()
        val done = all.count { AppProgress.viewed(a, it.id) }
        v.label(R.id.viewed_count, "$done / ${all.size} bài đã học")
        v.setProgressValue(R.id.viewed_progress, done, all.size)
        val supported = all.filter { V8Catalog.supported(it.id) }
        val saved = AppProgress.scores(a)
        v.label(R.id.passed, "${AppProgress.passedCount(a)} / ${supported.size}")
        v.setProgressValue(R.id.passed_progress, AppProgress.passedCount(a), supported.size)
        supported
            .groupBy { it.topicId }
            .forEach { (topic, lessons) ->
                val passed = lessons.count { V8Catalog.passed(it.id, saved[it.id] ?: 0) }
                val item = list.inflateItem(R.layout.nghoc_mau_tiendo)
                item.label(
                    R.id.topic_label,
                    "${SignDataRepository.getTopicTitle(topic)}   $passed/${lessons.size}",
                )
                item.setProgressValue(R.id.progress, passed, lessons.size)
            }
        v.onTap(R.id.badge) {
            AlertDialog.Builder(a)
                .setTitle("Huy hiệu Khởi đầu")
                .setMessage(
                    if (AppProgress.scores(a).isNotEmpty()) "Bạn đã có kết quả luyện camera."
                    else "Luyện camera và chốt kết quả đầu tiên để bắt đầu hành trình."
                )
                .setPositiveButton("Đóng", null)
                .show()
        }
        v.label(R.id.feature_desc, "Điểm cao nhất: ${AppProgress.quizBest(a)}/10")
        v.onTap(R.id.quiz) { a.startQuiz() }
        v.onTap(R.id.practice) { a.go("HOC_NHAN_DIEN") }
    }
}
