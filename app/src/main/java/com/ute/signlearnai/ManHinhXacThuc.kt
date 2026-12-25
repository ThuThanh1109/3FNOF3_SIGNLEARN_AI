package com.ute.signlearnai

// Giao diện trong res/layout
// chung_dangky.xml  —  Đăng ký tài khoản
// chung_quenmatkhau.xml  —  Quên mật khẩu và gửi email khôi phục
// admin_dangnhap.xml  —  Đăng nhập quản trị viên
// chung_dangnhap.xml  —  Đăng nhập của người học và người khiếm thính

import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class ManHinhXacThuc : AppCompatActivity() {
    private val d = GiaoDien
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }
    private var role = "LEARNER"
    private var mode = "DANG_NHAP"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        role = intent.getStringExtra("vai_tro_da_chon") ?: "LEARNER"
        mode = intent.getStringExtra("che_do") ?: "DANG_NHAP"
        ve()
    }

    private fun ve() {
        window.statusBarColor = d.bg
        window.navigationBarColor = d.bg
        val isAdmin = role == "ADMIN"
        val register = mode == "DANG_KY"
        val reset = mode == "QUEN_MAT_KHAU"
        val layout =
            when {
                register -> R.layout.chung_dangky
                reset -> R.layout.chung_quenmatkhau
                isAdmin -> R.layout.admin_dangnhap
                else -> R.layout.chung_dangnhap
            }
        setContentView(layout)
        onTap(R.id.back) { finish() }
        if (register || reset) {
            if (isAdmin) bind<android.widget.TextView>(R.id.role_badge).text = "QUẢN TRỊ VIÊN"
            onTap(R.id.login_again) { switch("DANG_NHAP") }
        } else {
            onTap(R.id.forgot) { switch("QUEN_MAT_KHAU") }
            if (!isAdmin) onTap(R.id.register) { switch("DANG_KY") }
        }
        val email = bind<EditText>(R.id.email)
        val fullName = if (register) bind<EditText>(R.id.full_name) else null
        val password = if (reset) null else bind<EditText>(R.id.password)
        val confirm = if (register) bind<EditText>(R.id.confirm) else null
        onTap(if (register || reset) R.id.submit else R.id.btn_login) {
            val e = email.text.toString().trim()
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
                email.error = "Email chưa hợp lệ"
                return@onTap
            }
            if (mode == "QUEN_MAT_KHAU") {
                auth
                    .sendPasswordResetEmail(e)
                    .addOnSuccessListener {
                        Toast.makeText(
                                this,
                                "Hãy kiểm tra email để đặt lại mật khẩu.",
                                Toast.LENGTH_LONG,
                            )
                            .show()
                        switch("DANG_NHAP")
                    }
                    .addOnFailureListener {
                        Toast.makeText(
                                this,
                                "Không gửi được: ${it.localizedMessage}",
                                Toast.LENGTH_LONG,
                            )
                            .show()
                    }
                return@onTap
            }
            val pwd = password?.text?.toString().orEmpty()
            if (pwd.isEmpty()) {
                password?.error = "Nhập mật khẩu"
                return@onTap
            }
            if (mode == "DANG_KY") {
                val name = fullName?.text?.toString()?.trim().orEmpty()
                if (name.isEmpty()) {
                    fullName?.error = "Nhập họ tên"
                    return@onTap
                }
                if (pwd.length < 8 || pwd.all { it.isLetter() } || pwd.all { it.isDigit() }) {
                    password?.error = "Tối thiểu 8 ký tự gồm cả chữ và số"
                    return@onTap
                }
                if (pwd != confirm?.text?.toString()) {
                    confirm?.error = "Mật khẩu không khớp"
                    return@onTap
                }
                auth
                    .createUserWithEmailAndPassword(e, pwd)
                    .addOnSuccessListener { result ->
                        val uid = result.user?.uid ?: return@addOnSuccessListener
                        db.collection("users")
                            .document(uid)
                            .set(
                                mapOf(
                                    "uid" to uid,
                                    "fullName" to name,
                                    "email" to e,
                                    "experienceRole" to (if (role == "DEAF") "DEAF" else "LEARNER"),
                                    "createdAt" to FieldValue.serverTimestamp(),
                                )
                            )
                            .addOnSuccessListener {
                                DieuHuongVaiTro.moSauXacThuc(this, role) { auth.signOut() }
                            }
                            .addOnFailureListener {
                                auth.signOut()
                                Toast.makeText(
                                        this,
                                        "Chưa tạo được hồ sơ: ${it.localizedMessage}",
                                        Toast.LENGTH_LONG,
                                    )
                                    .show()
                            }
                    }
                    .addOnFailureListener {
                        Toast.makeText(
                                this,
                                "Đăng ký lỗi: ${it.localizedMessage}",
                                Toast.LENGTH_LONG,
                            )
                            .show()
                    }
            } else {
                auth
                    .signInWithEmailAndPassword(e, pwd)
                    .addOnSuccessListener {
                        DieuHuongVaiTro.moSauXacThuc(this, role) { auth.signOut() }
                    }
                    .addOnFailureListener {
                        Toast.makeText(
                                this,
                                "Đăng nhập thất bại: ${it.localizedMessage}",
                                Toast.LENGTH_LONG,
                            )
                            .show()
                    }
            }
        }
    }

    private fun switch(to: String) {
        mode = to
        ve()
    }
}
