package com.ute.signlearnai.chung

// Giao diện trong res/layout
// chung_doivaitro.xml  —  Đổi vai trò sau khi đăng nhập
// chung_mau_vaitrodangdung.xml  —  Thẻ vai trò đang sử dụng
// chung_mau_vaitrokhac.xml  —  Thẻ vai trò có thể chuyển sang

import android.widget.LinearLayout
import com.ute.signlearnai.*

internal object ChungDoiVaiTro {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.chung_doivaitro)
        val list = v.bind<LinearLayout>(R.id.roles)
        v.onTap(R.id.profile) { a.go("CHUNG_HO_SO") }
        val roles =
            listOf(
                Triple(
                    "LEARNER",
                    "Học ký hiệu",
                    "Học từ vựng, luyện tập với AI và theo dõi tiến độ mỗi ngày.",
                ),
                Triple(
                    "DEAF",
                    "Người khiếm thính",
                    "Phụ đề lời nói, phát giọng đọc, nhận diện camera và SOS.",
                ),
            )
        roles.forEach { (code, title, subtitle) ->
            val active = a.role == code
            val card =
                list.inflateItem(
                    if (active) R.layout.chung_mau_vaitrodangdung else R.layout.chung_mau_vaitrokhac
                )
            card.label(R.id.role_title, if (code == "LEARNER") "♧  $title" else "✋  $title")
            card.label(R.id.role_desc, subtitle)
            card.setOnClickListener { a.setRole(code) }
        }
    }
}
