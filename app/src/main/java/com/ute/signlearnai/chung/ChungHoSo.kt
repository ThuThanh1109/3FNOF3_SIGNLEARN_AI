package com.ute.signlearnai.chung

// Giao diện trong res/layout
// chung_hoso.xml  —  Hồ sơ cá nhân và đăng xuất

import androidx.appcompat.app.AlertDialog
import com.ute.signlearnai.*

internal object ChungHoSo {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.chung_hoso)
        v.label(R.id.profile_email, a.auth.currentUser?.email ?: "Tài khoản đã đăng nhập")
        v.label(R.id.profile_role, if (a.role == "DEAF") "Người khiếm thính" else "Người học")
        v.label(R.id.xp, AppProgress.xp(a).toString())
        v.label(R.id.passed, AppProgress.passedCount(a).toString())
        v.label(R.id.streak, AppProgress.streak(a).toString())
        v.show(R.id.tools, a.role == "DEAF")
        v.onTap(R.id.change_role) { a.go("CHUNG_CHUYEN_VAI") }
        v.onTap(R.id.dictionary) { a.go("KT_TU_DIEN") }
        v.onTap(R.id.tools) { a.go("KT_CONG_CU") }
        v.onTap(R.id.settings) { a.go("CHUNG_CAI_DAT") }
        v.onTap(R.id.faq) { a.go("CHUNG_FAQ") }
        v.onTap(R.id.logout) {
            AlertDialog.Builder(a)
                .setTitle("Đăng xuất?")
                .setMessage("Dữ liệu luyện tập trên máy được giữ theo tài khoản.")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Đăng xuất") { _, _ -> a.logout() }
                .show()
        }
    }
}
