package com.ute.signlearnai.admin

// Giao diện trong res/layout
// admin_baocao.xml  —  Báo cáo hệ thống và xuất thống kê

import android.content.Intent
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.ute.signlearnai.*

internal object AdminBaoCao {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.admin_baocao)
        val users = v.bind<TextView>(R.id.users)
        val terms = v.bind<TextView>(R.id.terms)
        val reviews = v.bind<TextView>(R.id.reviews)
        a.db
            .collection("users")
            .limit(100)
            .get()
            .addOnSuccessListener { users.text = "${it.size()} (≤100)" }
            .addOnFailureListener { users.text = "Lỗi tải" }
        a.db
            .collection("custom_signs")
            .limit(100)
            .get()
            .addOnSuccessListener { terms.text = "${it.size()} (≤100)" }
            .addOnFailureListener { terms.text = "Lỗi tải" }
        a.db
            .collection("contributions")
            .whereEqualTo("status", "PENDING")
            .limit(100)
            .get()
            .addOnSuccessListener { reviews.text = "${it.size()} (≤100)" }
            .addOnFailureListener { reviews.text = "Lỗi tải" }
        v.onTap(R.id.export_report) {
            val txt =
                "SignLearn AI – Báo cáo\nTài khoản: ${users.text}\nTừ điển: ${terms.text}\nChờ duyệt: ${reviews.text}\nDữ liệu giới hạn 100 bản ghi/nhóm."
            a.startActivity(
                Intent.createChooser(
                    Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, txt)
                    },
                    "Chia sẻ báo cáo",
                )
            )
        }
        v.onTap(R.id.logout) {
            AlertDialog.Builder(a)
                .setTitle("Đăng xuất quản trị?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Đăng xuất") { _, _ -> a.logout() }
                .show()
        }
    }
}
