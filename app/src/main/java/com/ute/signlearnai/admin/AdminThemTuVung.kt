package com.ute.signlearnai.admin

// Giao diện trong res/layout
// admin_themtuvung.xml  —  Hộp thoại thêm từ vựng bằng đường dẫn video

import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.google.firebase.firestore.FieldValue
import com.ute.signlearnai.*

internal object AdminThemTuVung {
    fun moHopThoai(a: ManHinhChinh) {
        val form = a.layoutInflater.inflate(R.layout.admin_themtuvung, null)
        val title = form.bind<EditText>(R.id.word)
        val detail = form.bind<EditText>(R.id.description)
        val link = form.bind<EditText>(R.id.link)
        AlertDialog.Builder(a)
            .setTitle("Thêm từ vựng cộng đồng")
            .setView(form)
            .setNegativeButton("Hủy", null)
            .setPositiveButton("Đăng nội dung") { _, _ ->
                val t = title.text.toString().trim()
                val u = link.text.toString().trim()
                if (t.isBlank() || (u.isNotBlank() && !u.startsWith("https://"))) {
                    Toast.makeText(a, "Nhập tên và URL HTTPS hợp lệ", Toast.LENGTH_LONG).show()
                    return@setPositiveButton
                }
                a.db
                    .collection("custom_signs")
                    .add(
                        mapOf(
                            "title" to t,
                            "description" to detail.text.toString(),
                            "videoUrl" to u,
                            "region" to "Chưa gắn phương ngữ",
                            "status" to "PUBLISHED",
                            "createdBy" to (a.auth.currentUser?.uid ?: ""),
                            "createdAt" to FieldValue.serverTimestamp(),
                        )
                    )
                    .addOnSuccessListener {
                        a.draw()
                        Toast.makeText(a, "Đã đăng nội dung", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(a, "Lỗi: ${it.localizedMessage}", Toast.LENGTH_LONG).show()
                    }
            }
            .show()
    }
}
