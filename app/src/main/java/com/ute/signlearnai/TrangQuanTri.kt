package com.ute.signlearnai

import com.ute.signlearnai.admin.*

/** Chọn màn hình cho nhóm quản trị viên theo mã trang. */
object TrangQuanTri {
    fun render(a: ManHinhChinh, page: String) =
        when (page) {
            "QTR_TONG_QUAN" -> AdminTongQuan.hienThi(a)
            "QTR_NGUOI_DUNG" -> AdminNguoiDung.hienThi(a)
            "QTR_NOI_DUNG" -> AdminNoiDung.hienThi(a)
            "QTR_DUYET" -> AdminDuyet.hienThi(a)
            "QTR_BAO_CAO" -> AdminBaoCao.hienThi(a)
            "QTR_CHI_TIET_NGUOI_DUNG" -> AdminChiTietNguoiDung.hienThi(a)
            else -> a.heading("Quản trị")
        }
}
