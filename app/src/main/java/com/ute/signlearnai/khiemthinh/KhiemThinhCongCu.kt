package com.ute.signlearnai.khiemthinh

// Giao diện trong res/layout
// khiemthinh_congcu.xml  —  Danh sách công cụ hỗ trợ giao tiếp

import android.content.Intent
import com.ute.signlearnai.*

internal object KhiemThinhCongCu {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.khiemthinh_congcu)
        v.onTap(R.id.captions) { a.startActivity(Intent(a, ManHinhPhuDe::class.java)) }
        v.onTap(R.id.read_text) { a.startActivity(Intent(a, ManHinhDocChu::class.java)) }
        v.onTap(R.id.camera) { a.go("KT_CAMERA") }
        v.onTap(R.id.phrases) { a.go("KT_CAU_NOI_NHANH") }
        v.onTap(R.id.sos) { a.go("KT_SOS") }
        v.onTap(R.id.large_text) { a.startActivity(Intent(a, ManHinhHienChuLon::class.java)) }
        v.onTap(R.id.text_to_sign) { a.go("KT_VAN_BAN_SANG_KY_HIEU") }
    }
}
