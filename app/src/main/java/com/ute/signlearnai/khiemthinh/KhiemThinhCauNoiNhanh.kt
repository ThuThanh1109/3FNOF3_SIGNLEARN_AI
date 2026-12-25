package com.ute.signlearnai.khiemthinh

// Giao diện trong res/layout
// khiemthinh_caunoinhanh.xml  —  Phát và sao chép câu nói nhanh
// khiemthinh_mau_nhomcau.xml  —  Tiêu đề nhóm câu nói nhanh
// khiemthinh_mau_caunoi.xml  —  Một câu nói nhanh và nút phát, sao chép

import android.widget.LinearLayout
import com.ute.signlearnai.*

internal object KhiemThinhCauNoiNhanh {
    private val phraseGroups =
        listOf(
            "Khẩn cấp" to listOf("Tôi cần giúp đỡ", "Vui lòng gọi bác sĩ", "Tôi cần cấp cứu"),
            "Y tế" to listOf("Tôi cần bác sĩ", "Tôi bị đau", "Nhà thuốc ở đâu?"),
            "Hỏi đường" to listOf("Nhà vệ sinh ở đâu?", "Tôi cần đến bệnh viện", "Bến xe ở đâu?"),
            "Giao tiếp" to
                listOf("Tôi là người khiếm thính", "Bạn vui lòng viết ra giúp tôi", "Cảm ơn bạn!"),
            "Mua sắm" to listOf("Giá bao nhiêu?", "Tôi muốn mua một vé", "Cho tôi một chai nước"),
        )

    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.khiemthinh_caunoinhanh)
        val list = v.bind<LinearLayout>(R.id.groups)
        phraseGroups.forEach { (group, phrases) ->
            list.inflateItem(R.layout.khiemthinh_mau_nhomcau).label(R.id.section_name, group)
            phrases.forEach { phrase ->
                val item = list.inflateItem(R.layout.khiemthinh_mau_caunoi)
                item.label(R.id.phrase, phrase)
                item.onTap(R.id.speak) { a.speak(phrase) }
                item.onTap(R.id.copy) { SaoChepVanBan.saoChep(a, phrase) }
            }
        }
    }
}
