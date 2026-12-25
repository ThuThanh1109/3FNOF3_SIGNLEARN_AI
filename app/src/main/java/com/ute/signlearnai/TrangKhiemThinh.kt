package com.ute.signlearnai

import com.ute.signlearnai.khiemthinh.*

/** Chọn màn hình cho nhóm người khiếm thính theo mã trang. */
object TrangKhiemThinh {
    fun render(a: ManHinhChinh, route: String) =
        when (route) {
            "KT_TRANG_CHU" -> KhiemThinhTrangChu.hienThi(a)
            "KT_CONG_CU" -> KhiemThinhCongCu.hienThi(a)
            "KT_CAMERA" -> KhiemThinhKyHieuSangChu.hienThi(a)
            "KT_VAN_BAN_SANG_KY_HIEU" -> KhiemThinhChuSangKyHieu.hienThi(a)
            "KT_CAU_NOI_NHANH" -> KhiemThinhCauNoiNhanh.hienThi(a)
            "KT_SOS" -> KhiemThinhSOS.hienThi(a)
            "KT_TU_DIEN" -> KhiemThinhTuDien.hienThi(a)
            "KT_THEM_KY_HIEU" -> KhiemThinhThemKyHieu.hienThi(a)
            "KT_XEM_KY_HIEU" -> KhiemThinhXemKyHieu.hienThi(a)
            else -> a.heading("Giao tiếp")
        }

}
