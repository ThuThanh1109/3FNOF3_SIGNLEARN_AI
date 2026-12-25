package com.ute.signlearnai.khiemthinh

// Giao diện trong res/layout
// khiemthinh_trangchu.xml  —  Trang chủ người khiếm thính

import android.content.Intent
import com.ute.signlearnai.*

internal object KhiemThinhTrangChu {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.khiemthinh_trangchu)
        v.onTap(R.id.captions) { a.startActivity(Intent(a, ManHinhPhuDe::class.java)) }
        v.onTap(R.id.read_text) { a.startActivity(Intent(a, ManHinhDocChu::class.java)) }
        v.onTap(R.id.camera) { a.go("KT_CAMERA") }
        v.onTap(R.id.phrases) { a.go("KT_CAU_NOI_NHANH") }
        v.onTap(R.id.sos) { a.go("KT_SOS") }
        v.onTap(R.id.large_text) { a.startActivity(Intent(a, ManHinhHienChuLon::class.java)) }
        v.onTap(R.id.dictionary) { a.go("KT_TU_DIEN") }
    }
}
