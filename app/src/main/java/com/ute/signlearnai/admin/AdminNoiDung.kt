package com.ute.signlearnai.admin

// Giao diện trong res/layout
// admin_noidung.xml  —  Quản lý nội dung, chủ đề và kho ký hiệu

import android.content.Intent
import android.net.Uri
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import com.ute.signlearnai.*

internal object AdminNoiDung {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.admin_noidung)
        val topics = v.bind<LinearLayout>(R.id.topics)
        val result = v.bind<LinearLayout>(R.id.published)
        listOf(
                "Giao tiếp cơ bản" to SignDataRepository.TOPIC_GREETINGS,
                "Bảng chữ cái" to SignDataRepository.TOPIC_ALPHABET,
                "Số đếm" to SignDataRepository.TOPIC_NUMBERS,
                "Gia đình" to SignDataRepository.TOPIC_FAMILY,
                "Cảm xúc" to SignDataRepository.TOPIC_EMOTIONS,
                "Công việc" to SignDataRepository.TOPIC_WORK,
            )
            .forEach { (label, topic) ->
                topics.feature(
                    label,
                    "${SignDataRepository.getLessonsByTopic(topic).size} bài học có sẵn · đóng gói",
                    "▤",
                ) {
                    a.topicId = topic
                    a.go("HOC_CHU_DE")
                }
            }

        a.db
            .collection("custom_signs")
            .limit(50)
            .get()
            .addOnSuccessListener { docs ->
                result.removeAllViews()
                if (docs.isEmpty) result.message("Chưa có từ vựng cộng đồng.", 12f)
                docs.documents.forEach { doc ->
                    result.feature(
                        doc.getString("title") ?: "Ký hiệu",
                        doc.getString("region") ?: "Chưa xác định",
                        "▶",
                        bottom = 7,
                    ) {
                        val url = doc.getString("videoUrl").orEmpty()
                        if (url.startsWith("https://"))
                            a.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        else
                            AlertDialog.Builder(a)
                                .setTitle(doc.getString("title"))
                                .setMessage(doc.getString("description"))
                                .setPositiveButton("Đóng", null)
                                .show()
                    }
                }
            }
            .addOnFailureListener { e ->
                result.message("Không đọc được dữ liệu: ${e.localizedMessage}", 12f, true)
            }
        v.onTap(R.id.new_word) { AdminThemTuVung.moHopThoai(a) }
    }
}
