package com.ute.signlearnai.admin

// Giao diện trong res/layout
// admin_nguoidung.xml  —  Danh sách và tìm kiếm người dùng

import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.LinearLayout
import com.google.firebase.firestore.DocumentSnapshot
import com.ute.signlearnai.*

internal object AdminNguoiDung {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.admin_nguoidung)
        val search = v.bind<EditText>(R.id.search)
        val list = v.bind<LinearLayout>(R.id.list)
        var docs: List<DocumentSnapshot> = emptyList()
        fun rebuild(q: String) {
            list.removeAllViews()
            if (docs.isEmpty()) {
                list.message("Đang tải hoặc chưa có dữ liệu tài khoản.")
                return
            }
            docs
                .filter { doc ->
                    doc.id.contains(q, true) ||
                        doc.getString("fullName")?.contains(q, true) == true ||
                        doc.getString("email")?.contains(q, true) == true
                }
                .forEach { doc ->
                    val role =
                        when (doc.getString("userRole")) {
                            "ADMIN" -> "Quản trị viên"
                            else ->
                                if (doc.getString("experienceRole") == "DEAF") "Người khiếm thính"
                                else "Người học"
                        }
                    list.feature(
                        doc.getString("fullName") ?: "Chưa có họ tên",
                        "${doc.getString("email")?:"-"}\n$role",
                        "♙",
                        bottom = 9,
                    ) {
                        a.selectedAdminUserId = doc.id
                        a.go("QTR_CHI_TIET_NGUOI_DUNG")
                    }
                }
        }
        rebuild("")
        search.addTextChangedListener(
            object : TextWatcher {
                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int,
                ) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    rebuild(s?.toString()?.trim().orEmpty())
                }

                override fun afterTextChanged(s: Editable?) {}
            }
        )
        a.db
            .collection("users")
            .limit(100)
            .get()
            .addOnSuccessListener {
                docs = it.documents
                rebuild(search.text.toString())
            }
            .addOnFailureListener { e ->
                list.message("Không thể tải Firebase: ${e.localizedMessage}", 12f, true)
            }
    }
}
