package com.ute.signlearnai

import com.ute.signlearnai.nguoihoc.*

/** Chọn màn hình cho nhóm người học theo mã trang. */
object TrangNguoiHoc {
    fun render(a: ManHinhChinh, page: String) =
        when (page) {
            "HOC_TRANG_CHU" -> NguoiHocTrangChu.hienThi(a)
            "HOC_KHAM_PHA" -> NguoiHocKhamPha.hienThi(a)
            "HOC_YEU_THICH" -> NguoiHocYeuThich.hienThi(a)
            "HOC_CHU_DE" -> NguoiHocChuDe.hienThi(a)
            "HOC_CHI_TIET" -> NguoiHocChiTietBaiHoc.hienThi(a)
            "HOC_SAN_SANG" -> NguoiHocSanSang.hienThi(a)
            "HOC_NHAN_DIEN" -> NguoiHocLuyenCamera.hienThi(a)
            "HOC_KET_QUA_TOT" -> NguoiHocKetQuaLuyenTap.hienThi(a, true)
            "HOC_KET_QUA_SUA" -> NguoiHocKetQuaLuyenTap.hienThi(a, false)
            "HOC_HOAN_THANH" -> NguoiHocHoanThanh.hienThi(a)
            "HOC_TIEN_DO" -> NguoiHocTienDo.hienThi(a)
            "HOC_KIEM_TRA" -> NguoiHocKiemTra.hienThi(a)
            else -> a.heading("Bài học chưa có")
        }
}
