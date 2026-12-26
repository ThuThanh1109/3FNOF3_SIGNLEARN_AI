package com.ute.signlearnai.khiemthinh

// Giao diện trong res/layout
// khiemthinh_themkyhieu.xml  —  Thêm ký hiệu, quay video và gửi duyệt

import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.firestore.FieldValue
import com.ute.signlearnai.*

internal object KhiemThinhThemKyHieu {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.khiemthinh_themkyhieu)
        val name = v.bind<EditText>(R.id.name)
        val region = v.bind<EditText>(R.id.region)
        val description = v.bind<EditText>(R.id.description)
        val url = v.bind<EditText>(R.id.url)
        val recording = v.bind<TextView>(R.id.recording)
        v.bind<ImageView>(R.id.photo).clipToOutline = true
        if (a.recordedVideo.isNotBlank()) recording.text = "✓ Đã quay video"
        a.videoStatus = recording
        v.onTap(R.id.record) { a.recordVideo() }
        fun kiemTra() : Boolean {
            if (name.text.toString().isBlank()) {
                name.error = "Không được để trống từ vựng"
                name.requestFocus()
                return false
            }
            if (description.text.toString().isBlank()) {
                description.error = "Không được để trống nghĩa"
                description.requestFocus()
                return false
            }
            return true
        }
        v.onTap(R.id.save) {
            val title = name.text.toString().trim()
            if (!kiemTra()) return@onTap
            if (title.isBlank()) {
                name.error = "Nhập tên ký hiệu"
                return@onTap
            }
            AppProgress.saveWord(
                a,
                title,
                description.text.toString(),
                a.recordedVideo,
                region.text.toString().ifBlank { "Chưa xác định" },
            )
            a.consumeVideo()
            Toast.makeText(a, "Đã lưu ký hiệu cá nhân", Toast.LENGTH_SHORT).show()
            a.go("KT_TU_DIEN")
        }
        v.onTap(R.id.submit) {
            if (!kiemTra()) return@onTap
            if (a.auth.currentUser == null) {
                Toast.makeText(a, "Bạn cần đăng nhập Firebase để gửi đề xuất", Toast.LENGTH_LONG)
                    .show()
                return@onTap
            }
            val title = name.text.toString().trim()
            val desc = description.text.toString().trim()
            val link = url.text.toString().trim()
            if (
                title.isEmpty() ||
                    desc.isEmpty() ||
                    (link.isNotEmpty() && !link.startsWith("https://"))
            ) {
                Toast.makeText(a, "Nhập tên, mô tả và URL HTTPS hợp lệ", Toast.LENGTH_LONG).show()
                return@onTap
            }
            a.db
                .collection("contributions")
                .add(
                    mapOf(
                        "title" to title,
                        "description" to desc,
                        "region" to region.text.toString().ifBlank { "Chưa xác định" },
                        "videoUrl" to link,
                        "status" to "PENDING",
                        "submittedBy" to a.auth.currentUser!!.uid,
                        "submittedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .addOnSuccessListener {
                    Toast.makeText(a, "Đã gửi đề xuất, chờ Admin duyệt", Toast.LENGTH_LONG).show()
                    a.go("KT_TU_DIEN")
                }
                .addOnFailureListener {
                    Toast.makeText(a, "Gửi lỗi: ${it.localizedMessage}", Toast.LENGTH_LONG).show()
                }
        }
    }
}
