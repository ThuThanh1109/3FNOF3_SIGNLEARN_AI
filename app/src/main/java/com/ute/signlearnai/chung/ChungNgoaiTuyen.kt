package com.ute.signlearnai.chung

// Giao diện trong res/layout
// chung_ngoaituyen.xml  —  Thông báo khi mất kết nối mạng

import com.ute.signlearnai.*

internal object ChungNgoaiTuyen {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.chung_ngoaituyen)
        v.onTap(R.id.positive) { a.back() }
        v.onTap(R.id.negative) { a.go("KT_TU_DIEN") }
    }
}
