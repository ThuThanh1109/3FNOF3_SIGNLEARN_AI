package com.ute.signlearnai

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

/** Màn chức năng chỉ dùng với tài khoản Firebase không ẩn danh. */
abstract class ManHinhCanTaiKhoan : AppCompatActivity() {
    private val sessionAuth by lazy { FirebaseAuth.getInstance() }
    private var sessionUid: String? = null
    private var redirecting = false
    private val accountListener = FirebaseAuth.AuthStateListener { requireAccount() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionUid = if (savedInstanceState == null) sessionAuth.currentUser?.takeUnless { it.isAnonymous }?.uid
            else savedInstanceState.getString("session_uid")
    }

    protected fun requireAccount(): Boolean {
        if (isFinishing || isDestroyed || redirecting) return false
        val user = sessionAuth.currentUser
        if (user != null && !user.isAnonymous && user.uid == sessionUid) return true
        redirecting = true
        setResult(RESULT_CANCELED)
        if (user?.isAnonymous == true) sessionAuth.signOut()
        veDangNhap(this)
        return false
    }

    override fun onStart() {
        super.onStart()
        if (requireAccount()) sessionAuth.addAuthStateListener(accountListener)
    }

    override fun onResume() {
        super.onResume()
        requireAccount()
    }

    override fun onStop() {
        sessionAuth.removeAuthStateListener(accountListener)
        super.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("session_uid", sessionUid)
        super.onSaveInstanceState(outState)
    }

    companion object {
        fun veDangNhap(activity: AppCompatActivity) {
            activity.startActivity(Intent(activity, ManHinhChonVaiTro::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
            activity.finish()
        }
    }
}
