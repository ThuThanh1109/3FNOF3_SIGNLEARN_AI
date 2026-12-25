package com.ute.signlearnai.nguoihoc

// Giao diện trong res/layout
// nghoc_thoatkiemtra.xml  —  Xác nhận thoát bài kiểm tra

import com.ute.signlearnai.*

internal object NguoiHocThoatKiemTra {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.nghoc_thoatkiemtra)
        v.label(
            R.id.question_number,
            "Bạn đang ở câu ${a.quizIndex+1}/10. Các câu trả lời của lượt này chưa được lưu nếu thoát.",
        )
        v.onTap(R.id.positive) { a.go("HOC_KIEM_TRA") }
        v.onTap(R.id.negative) {
            a.quizIndex = 0
            a.quizScore = 0
            a.selectedQuizAnswer = ""
            a.quizFinished = false
            a.go("HOC_TRANG_CHU")
        }
    }
}
