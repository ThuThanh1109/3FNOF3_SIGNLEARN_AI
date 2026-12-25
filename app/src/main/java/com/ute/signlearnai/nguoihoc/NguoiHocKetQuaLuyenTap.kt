package com.ute.signlearnai.nguoihoc

// Giao diện trong res/layout
// nghoc_ketqua_dat.xml  —  Kết quả luyện camera đạt yêu cầu
// nghoc_ketqua_thulai.xml  —  Kết quả luyện camera cần thử lại

import androidx.appcompat.app.AlertDialog
import com.ute.signlearnai.*

internal object NguoiHocKetQuaLuyenTap {
    fun hienThi(a: ManHinhChinh, good: Boolean) {
        val v =
            a.showPage(if (good) R.layout.nghoc_ketqua_dat else R.layout.nghoc_ketqua_thulai)
        v.label(R.id.page_desc, SignDataRepository.getLessonById(a.lessonId).title)
        val legacy = V8Catalog.legacy(a.lessonId)
        if (good && legacy) v.label(R.id.score_title, "✓  HOÀN THÀNH XUẤT SẮC")
        v.label(R.id.score, "${a.cameraScore.coerceAtLeast(0)}%")
        v.label(
            R.id.score_type,
            if (legacy) "ĐIỂM PHÙ HỢP THEO QUY TẮC" else "TỶ LỆ MỐC HOÀN THÀNH · THỬ NGHIỆM",
        )
        v.label(
            R.id.feedback,
            a.cameraFeedback.ifBlank {
                if (good) "Giữ tư thế tốt." else "Hãy xem lại tư thế ngón tay."
            },
        )
        v.onTap(R.id.hand) {
            AlertDialog.Builder(a)
                .setTitle("Vị trí bàn tay")
                .setMessage(
                    "Giữ cổ tay và đầu ngón tay nằm trọn trong camera. Nhận xét chi tiết: ${a.cameraFeedback}"
                )
                .setPositiveButton("Đóng", null)
                .show()
        }
        v.onTap(R.id.light) {
            AlertDialog.Builder(a)
                .setTitle("Điều kiện ánh sáng")
                .setMessage(
                    "Đặt tay trước nền tương phản, tránh sáng từ phía sau và tránh che khớp ngón tay."
                )
                .setPositiveButton("Đóng", null)
                .show()
        }
        v.onTap(R.id.next_lesson) { if (good) a.finishLesson() else a.go("HOC_SAN_SANG") }
        v.onTap(R.id.review) { a.go("HOC_CHI_TIET") }
    }
}
