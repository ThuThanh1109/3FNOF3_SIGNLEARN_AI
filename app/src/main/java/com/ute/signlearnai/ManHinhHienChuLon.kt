package com.ute.signlearnai

// Giao diện trong res/layout
// khiemthinh_chulon.xml  —  Hiển thị chữ lớn cho người đối diện

import android.os.Bundle

/** Chữ khổ lớn, hỗ trợ giao tiếp bằng cách đưa điện thoại cho người đối diện đọc. */
class ManHinhHienChuLon : ManHinhCanTaiKhoan() {
    companion object {
        const val EXTRA_TEXT = "noi_dung_hien_chu_lon"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!requireAccount()) return
        val d = GiaoDien
        window.statusBarColor = d.navy
        window.navigationBarColor = d.navy
        setContentView(R.layout.khiemthinh_chulon)
        val content = bind<android.widget.TextView>(R.id.large_text)
        content.text =
            intent.getStringExtra(EXTRA_TEXT).orEmpty().ifBlank { "Vui lòng viết ra giúp tôi." }
        androidx.core.widget.TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
            content,
            23,
            46,
            2,
            android.util.TypedValue.COMPLEX_UNIT_SP,
        )
        onTap(R.id.back) { finish() }
    }
}
