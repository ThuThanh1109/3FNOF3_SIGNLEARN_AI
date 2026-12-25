package com.ute.signlearnai

// Giao diện trong res/layout
// chung_chaomung.xml  —  Chào mừng và nút Bỏ qua

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

/** Màn giới thiệu có ảnh tự điều chỉnh theo chiều cao điện thoại, không tràn chữ. */
class ManHinhChaoMung : AppCompatActivity() {
    private val bg by lazy { getColor(R.color.intro_bg) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseAuth.getInstance().currentUser != null) {
            DieuHuongVaiTro.moSauXacThuc(this, "")
            return
        }
        window.statusBarColor = bg
        window.navigationBarColor = bg
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        buildScreen()
    }

    private fun openRoleChoice() {
        startActivity(Intent(this, ManHinhChonVaiTro::class.java))
        finish()
    }

    private fun buildScreen() {
        setContentView(R.layout.chung_chaomung)
        val metrics = resources.displayMetrics
        val heightDp = (metrics.heightPixels / metrics.density * 0.47f).toInt().coerceIn(235, 390)
        bind<View>(R.id.photo_card).apply {
            layoutParams.height = GiaoDien.dp(context, heightDp)
            clipToOutline = true
        }
        onTap(R.id.skip) { openRoleChoice() }
        onTap(R.id.next_intro) {
            startActivity(Intent(this, ManHinhGioiThieuGiaoTiep::class.java))
            finish()
        }
    }
}
