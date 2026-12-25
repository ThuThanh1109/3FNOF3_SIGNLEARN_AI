package com.ute.signlearnai.nguoihoc

// Giao diện trong res/layout
// nghoc_chuoingay.xml  —  Thông báo nhắc duy trì chuỗi ngày học

import com.ute.signlearnai.*

internal object NguoiHocChuoiNgay {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.nghoc_chuoingay)
        v.label(R.id.days, "${AppProgress.streak(a)} ngày luyện học")
        v.onTap(R.id.positive) { a.go("HOC_NHAN_DIEN") }
        v.onTap(R.id.negative) { a.back() }
    }
}
