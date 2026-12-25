package com.ute.signlearnai.admin

// Giao diện trong res/layout
// admin_duyet.xml  —  Duyệt hoặc từ chối đóng góp
// admin_mau_dexuat.xml  —  Thẻ đề xuất với nút phê duyệt và từ chối

import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.ute.signlearnai.*

internal object AdminDuyet {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.admin_duyet)
        val result = v.bind<LinearLayout>(R.id.proposals)
        a.db
            .collection("contributions")
            .whereEqualTo("status", "PENDING")
            .limit(100)
            .get()
            .addOnSuccessListener { snap ->
                result.removeAllViews()
                if (snap.isEmpty) result.message("Chưa có đóng góp đang chờ duyệt.")
                snap.documents.forEach { doc ->
                    val card = result.inflateItem(R.layout.admin_mau_dexuat)
                    card.label(R.id.proposal_title, doc.getString("title") ?: "Ký hiệu mới")
                    card.label(
                        R.id.proposal_desc,
                        "${doc.getString("description")?:"Chưa có mô tả"}\nPhương ngữ: ${doc.getString("region")?:"Chưa rõ"}",
                    )
                    card.onTap(R.id.reject) { moderate(a, doc, false) }
                    card.onTap(R.id.approve) { moderate(a, doc, true) }
                }
            }
            .addOnFailureListener { e ->
                result.removeAllViews()
                result.message("Không tải được: ${e.localizedMessage}", error = true)
            }
    }

    private fun moderate(a: ManHinhChinh, doc: DocumentSnapshot, approve: Boolean) {
        AlertDialog.Builder(a)
            .setTitle(if (approve) "Phê duyệt nội dung?" else "Từ chối đề xuất?")
            .setMessage("Hành động ghi thay đổi vào Firestore.")
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Xác nhận") { _, _ ->
                val batch = a.db.batch()
                batch.update(doc.reference, "status", if (approve) "APPROVED" else "REJECTED")
                if (approve) {
                    val newDoc = a.db.collection("custom_signs").document()
                    batch.set(
                        newDoc,
                        mapOf(
                            "title" to (doc.getString("title") ?: "Ký hiệu"),
                            "description" to doc.getString("description").orEmpty(),
                            "videoUrl" to doc.getString("videoUrl").orEmpty(),
                            "region" to doc.getString("region").orEmpty(),
                            "status" to "PUBLISHED",
                            "createdBy" to doc.getString("submittedBy").orEmpty(),
                            "createdAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
                batch
                    .commit()
                    .addOnSuccessListener {
                        Toast.makeText(a, "Đã cập nhật", Toast.LENGTH_SHORT).show()
                        a.draw()
                    }
                    .addOnFailureListener {
                        Toast.makeText(a, "Lỗi: ${it.localizedMessage}", Toast.LENGTH_LONG).show()
                    }
            }
            .show()
    }
}
