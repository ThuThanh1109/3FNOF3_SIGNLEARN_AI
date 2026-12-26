package com.ute.signlearnai.nguoihoc

// Giao diện trong res/layout
// nghoc_khampha.xml  —  Khám phá, tìm kiếm và lọc chủ đề
// nghoc_mau_hangchude.xml  —  Hàng gồm hai thẻ chủ đề trong trang Khám phá
// nghoc_mau_thechude.xml  —  Thẻ chủ đề trong trang Khám phá
// nghoc_mau_otrong.xml  —  Ô trống khi hàng chủ đề chỉ có một thẻ

import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import com.ute.signlearnai.*

internal object NguoiHocKhamPha {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.nghoc_khampha)
        val search = v.bind<EditText>(R.id.search)
        val list = v.bind<LinearLayout>(R.id.results)
        fun matches(id: String): Boolean {
            val lessons = SignDataRepository.getLessonsByTopic(id)
            val done = lessons.count { AppProgress.viewed(a, it.id) }
            return when (a.exploreFilter) {
                1 -> done in 1 until lessons.size
                2 -> lessons.isNotEmpty() && done == lessons.size
                else -> true
            }
        }

        fun rebuild(q: String) {
            list.removeAllViews()
            val nghia = mapOf(
                "Bác sĩ" to "Người khám chữa bệnh",
                "Vui" to "Hạnh phúc",
                "Bộ đội" to "Quân nhân"
            )

            if (q.isNotBlank()) {
                for (bai in SignDataRepository.getAllLessons()) {
                    if (bai.cardLabel.equals(q, true) ||
                        nghia[bai.title]?.contains(q, true) == true) {

                        list.feature(bai.title, bai.topicTitle, "✋") {
                            a.topicId = bai.topicId
                            a.lessonId = bai.id
                            a.go("HOC_CHI_TIET")
                        }
                    }
                }
                if (list.childCount > 0) return
            }
            for (group in
                DanhSachChuDe.tatCa
                    .filter { (name, id) ->
                        matches(id) &&
                            (name.contains(q, true) ||
                                SignDataRepository.getLessonsByTopic(id).any {
                                    it.title.contains(q, true) || it.cardLabel.equals(q, true)
                                })
                    }
                    .chunked(2)) {
                val row = list.inflateItem(R.layout.nghoc_mau_hangchude) as LinearLayout
                group.forEachIndexed { idx, (name, id) ->
                    val card = row.inflateItem(R.layout.nghoc_mau_thechude)
                    if (idx == 0)
                        (card.layoutParams as LinearLayout.LayoutParams).marginEnd =
                            GiaoDien.dp(a, 10)
                    AnhChuDe.bind(card.bind(R.id.topic_image), id)
                    card.label(R.id.topic_name, name)
                    val count = SignDataRepository.getLessonsByTopic(id).size
                    val done =
                        SignDataRepository.getLessonsByTopic(id).count {
                            AppProgress.viewed(a, it.id)
                        }
                    card.label(
                        R.id.topic_count,
                        if (count == 0) "Chưa có bài học" else "$done/$count đã học",
                    )
                    card.setProgressValue(R.id.topic_progress, done, count)
                    if (count == 0) card.bind<View>(R.id.topic_progress).visibility = View.INVISIBLE
                    card.setOnClickListener {
                        a.topicId = id
                        a.go("HOC_CHU_DE")
                    }
                }
                if (group.size == 1) row.inflateItem(R.layout.nghoc_mau_otrong)
            }
            if (list.childCount == 0)
                list.message("Chưa có chủ đề phù hợp với tìm kiếm.", 14f, top = 20)
            val exact =
                SignDataRepository.getAllLessons()
                    .filter {
                        q.isNotBlank() &&
                            matches(it.topicId) &&
                            (it.title.contains(q, true) || it.cardLabel.equals(q, true))
                    }
                    .take(6)
            exact.forEach { lesson ->
                list.feature(lesson.title, lesson.topicTitle, "✋", top = 8, bottom = 0) {
                    a.topicId = lesson.topicId
                    a.lessonId = lesson.id
                    a.go("HOC_CHI_TIET")
                }
            }
        }
        fun renderTabs() {
            listOf(R.id.filter_all, R.id.filter_active, R.id.filter_done).forEachIndexed { i, id ->
                val button = v.bind<TextView>(id)
                val selected = a.exploreFilter == i
                button.setBackgroundResource(
                    if (selected) R.drawable.bg_navy_15_press else R.drawable.bg_pale_15_press
                )
                button.setTextColor(a.getColor(if (selected) R.color.white else R.color.navy))
                button.setOnClickListener {
                    a.exploreFilter = i
                    renderTabs()
                    rebuild(a.exploreQuery)
                }
            }
        }
        renderTabs()
        search.setText(a.exploreQuery)
        rebuild(a.exploreQuery)
        search.addTextChangedListener(
            object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int,
                ) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    a.exploreQuery = s?.toString()?.trim().orEmpty()
                    rebuild(a.exploreQuery)
                }

                override fun afterTextChanged(s: Editable?) {}
            }
        )
    }
}
