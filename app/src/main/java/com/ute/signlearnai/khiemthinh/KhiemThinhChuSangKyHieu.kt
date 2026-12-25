package com.ute.signlearnai.khiemthinh

// Giao diện trong res/layout
// khiemthinh_chusangkyhieu.xml  —  Nhập văn bản hoặc giọng nói để tra ký hiệu
// khiemthinh_mau_khongcovideo.xml  —  Thông báo tra cứu không có video phù hợp

import android.widget.EditText
import android.widget.LinearLayout
import com.ute.signlearnai.*

internal object KhiemThinhChuSangKyHieu {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.khiemthinh_chusangkyhieu)
        val input = v.bind<EditText>(R.id.input)
        val out = v.bind<LinearLayout>(R.id.results)
        fun lookup() {
            out.removeAllViews()
            val q = input.text.toString().trim()
            if (q.isEmpty()) {
                out.message("Hãy nhập nội dung cần tra cứu.")
                return
            }
            val matches =
                SignDataRepository.getAllLessons()
                    .filter {
                        it.title.contains(q, true) ||
                            it.cardLabel.equals(q, true) ||
                            (q.length < 10 &&
                                q.any { ch -> ch.isLetter() } &&
                                it.cardLabel.length == 1 &&
                                q.uppercase().contains(it.cardLabel))
                    }
                    .take(12)
            if (matches.isEmpty()) out.inflateItem(R.layout.khiemthinh_mau_khongcovideo)
            matches.forEach { lesson ->
                out.feature(lesson.cardLabel, lesson.title, "▶", bottom = 9) {
                    a.lessonId = lesson.id
                    a.go("HOC_CHI_TIET")
                }
            }
        }
        v.onTap(R.id.translate) { lookup() }
        v.onTap(R.id.voice) {
            a.openSpeech { text ->
                input.setText(text)
                lookup()
            }
        }
        lookup()
    }
}
