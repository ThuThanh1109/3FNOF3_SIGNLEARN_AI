package com.ute.signlearnai.admin

// Giao diện trong res/layout
// admin_chitietnguoidung.xml  —  Xem tài khoản và đổi vai trò trải nghiệm
// admin_mau_tennguoidung.xml  —  Tên hiển thị trên hồ sơ người dùng
// admin_mau_thongtinnguoidung.xml  —  Một dòng thông tin chi tiết người dùng

import android.content.ClipData
import android.content.ClipboardManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.ute.signlearnai.*

internal object AdminChiTietNguoiDung {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.admin_chitietnguoidung)
        val card = v.bind<LinearLayout>(R.id.profile)
        a.db
            .collection("users")
            .document(a.selectedAdminUserId)
            .get()
            .addOnSuccessListener { doc ->
                card.removeAllViews()
                if (!doc.exists()) {
                    card.message("Hồ sơ không tồn tại", 15f, true)
                    return@addOnSuccessListener
                }
                val name = doc.getString("fullName") ?: "Chưa có tên"
                (card.inflateItem(R.layout.admin_mau_tennguoidung) as TextView).text = name
                listOf(
                        "Email" to (doc.getString("email") ?: "-"),
                        "UID" to doc.id,
                        "Quyền hệ thống" to (doc.getString("userRole") ?: "USER"),
                        "Trải nghiệm" to (doc.getString("experienceRole") ?: "LEARNER"),
                    )
                    .forEach { (label, value) ->
                        val field = card.inflateItem(R.layout.admin_mau_thongtinnguoidung)
                        field.label(R.id.field_name, label)
                        field.label(R.id.field_value, value)
                    }
                v.show(R.id.profile_actions, true)
                v.onTap(R.id.copy_uid) {
                    (a.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                            as ClipboardManager)
                        .setPrimaryClip(ClipData.newPlainText("UID", doc.id))
                    Toast.makeText(a, "Đã sao chép UID", Toast.LENGTH_SHORT).show()
                }
                v.onTap(R.id.edit_role) {
                    if (doc.getString("userRole") == "ADMIN") {
                        Toast.makeText(
                                a,
                                "Không chỉnh vai trò Admin từ ứng dụng khách.",
                                Toast.LENGTH_SHORT,
                            )
                            .show()
                        return@onTap
                    }
                    AlertDialog.Builder(a)
                        .setTitle("Chọn trải nghiệm")
                        .setItems(arrayOf("Người học", "Người khiếm thính")) { _, index ->
                            doc.reference
                                .update("experienceRole", if (index == 1) "DEAF" else "LEARNER")
                                .addOnSuccessListener {
                                    Toast.makeText(a, "Đã lưu", Toast.LENGTH_SHORT).show()
                                    a.draw()
                                }
                                .addOnFailureListener {
                                    Toast.makeText(
                                            a,
                                            "Chưa lưu được: ${it.localizedMessage}",
                                            Toast.LENGTH_LONG,
                                        )
                                        .show()
                                }
                        }
                        .show()
                }
            }
            .addOnFailureListener {
                card.removeAllViews()
                card.message("Không đọc được hồ sơ", error = true)
            }
    }
}
