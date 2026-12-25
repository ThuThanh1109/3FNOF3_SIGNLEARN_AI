package com.ute.signlearnai

// Giao diện trong res/layout
// chung_kiemtrataikhoan.xml  —  Kiểm tra phiên đăng nhập lúc mở ứng dụng
// chung_loiketnoi.xml  —  Lỗi kết nối khi kiểm tra tài khoản
// chung_logo.xml  —  Logo khi mở ứng dụng

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class ManHinhLogo : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseAuth.getInstance().currentUser?.isAnonymous == true)
            FirebaseAuth.getInstance().signOut()
        if (FirebaseAuth.getInstance().currentUser != null) {
            setContentView(R.layout.chung_kiemtrataikhoan)
            DieuHuongVaiTro.moSauXacThuc(this, "") {
                if (!isFinishing && !isDestroyed) {
                    setContentView(R.layout.chung_loiketnoi)
                    onTap(R.id.retry) { recreate() }
                    onTap(R.id.choose_role) {
                        FirebaseAuth.getInstance().signOut()
                        startActivity(Intent(this, ManHinhChonVaiTro::class.java))
                        finish()
                    }
                }
            }
            return
        }
        window.statusBarColor = GiaoDien.bg
        window.navigationBarColor = GiaoDien.bg
        setContentView(R.layout.chung_logo)
        onTap(R.id.btn_explore) {
            startActivity(Intent(this, ManHinhChaoMung::class.java))
            finish()
        }
    }
}
