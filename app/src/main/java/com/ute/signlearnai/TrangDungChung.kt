package com.ute.signlearnai

import com.ute.signlearnai.chung.*
import com.ute.signlearnai.nguoihoc.*

/** Chọn màn hình cho nhóm tài khoản và thông báo theo mã trang. */
object TrangDungChung {
    fun render(a: ManHinhChinh, route: String) =
        when (route) {
            "CHUNG_HO_SO" -> ChungHoSo.hienThi(a)
            "CHUNG_CHUYEN_VAI" -> ChungDoiVaiTro.hienThi(a)
            "CHUNG_CAI_DAT" -> ChungCaiDat.hienThi(a)
            "CHUNG_FAQ" -> ChungTroGiup.hienThi(a)
            "POP_CAMERA" -> ChungXinQuyenCamera.hienThi(a)
            "POP_OFFLINE" -> ChungNgoaiTuyen.hienThi(a)
            "POP_STREAK" -> NguoiHocChuoiNgay.hienThi(a)
            "POP_THOAT_KIEM_TRA" -> NguoiHocThoatKiemTra.hienThi(a)
            else -> a.heading("SignLearn AI")
        }
}
