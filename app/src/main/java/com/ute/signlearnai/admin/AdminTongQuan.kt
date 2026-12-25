package com.ute.signlearnai.admin

// Giao diện trong res/layout
// admin_tongquan.xml  —  Tổng quan quản trị và số liệu nhanh

import android.widget.TextView
import com.ute.signlearnai.*

internal object AdminTongQuan {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.admin_tongquan)
        val countUsers = v.bind<TextView>(R.id.user_count)
        val countPending = v.bind<TextView>(R.id.pending_count)
        a.db
            .collection("users")
            .limit(100)
            .get()
            .addOnSuccessListener { countUsers.text = it.size().toString() }
            .addOnFailureListener { countUsers.text = "Lỗi tải" }
        a.db
            .collection("contributions")
            .whereEqualTo("status", "PENDING")
            .limit(100)
            .get()
            .addOnSuccessListener { countPending.text = it.size().toString() }
            .addOnFailureListener { countPending.text = "Lỗi tải" }
        v.onTap(R.id.users) { a.go("QTR_NGUOI_DUNG") }
        v.onTap(R.id.content) { a.go("QTR_NOI_DUNG") }
        v.onTap(R.id.reviews) { a.go("QTR_DUYET") }
        v.onTap(R.id.reports) { a.go("QTR_BAO_CAO") }
    }
}
