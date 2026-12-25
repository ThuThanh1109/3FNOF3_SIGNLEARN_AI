package com.ute.signlearnai

// Giao diện trong res/layout
// chung_gioithieugiaotiep.xml  —  Giới thiệu các công cụ giao tiếp

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity

class ManHinhGioiThieuGiaoTiep : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.chung_gioithieugiaotiep)
        bind<View>(R.id.intro_photo).clipToOutline = true
        onTap(R.id.start) {
            startActivity(Intent(this, ManHinhChonVaiTro::class.java))
            finish()
        }
    }
}
