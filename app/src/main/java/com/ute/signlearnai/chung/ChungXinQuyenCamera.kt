package com.ute.signlearnai.chung

// Giao diện trong res/layout
// chung_xinquyencamera.xml  —  Thông báo trước khi mở camera nhận diện

import com.ute.signlearnai.*

internal object ChungXinQuyenCamera {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.chung_xinquyencamera)
        v.onTap(R.id.positive) { a.openCamera(false) }
        v.onTap(R.id.negative) { a.back() }
    }
}
