package com.ute.signlearnai.chung

// Giao diện trong res/layout
// chung_trogiup.xml  —  Trợ giúp và câu hỏi thường gặp

import android.content.Intent
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import com.ute.signlearnai.*

internal object ChungTroGiup {
    fun hienThi(a: ManHinhChinh) {
        val v = a.showPage(R.layout.chung_trogiup)
        val list = v.bind<LinearLayout>(R.id.questions)
        val qa =
            listOf(
                "Làm sao để dịch ký hiệu?" to
                    "Mở Camera → Ký hiệu → Văn bản. Bản thử nghiệm tự nhận A–D, chưa hỗ trợ toàn bộ VSL.",
                "Ứng dụng có dùng khi mất mạng?" to
                    "Sau khi đăng nhập, video đóng gói, camera và dữ liệu cá nhân có thể dùng ngoại tuyến khi phiên đăng nhập còn lưu. Đăng nhập và từ điển cộng đồng cần mạng.",
                "Làm sao thêm ký hiệu địa phương?" to
                    "Mở Từ điển cá nhân → Thêm ký hiệu, quay video và lưu. Có thể gửi đề xuất để Admin duyệt khi đăng nhập.",
                "Video camera có được lưu không?" to
                    "Camera nhận diện không tự lưu video. Video bạn chủ động quay để tạo từ điển mới được lưu riêng.",
                "Admin có phải vai trò người dùng tự chọn?" to
                    "Không. Quyền ADMIN chỉ được cấp và bảo vệ trong Firebase Firestore.",
            )
        qa.forEach { (question, answer) ->
            list.feature(question, "Nhấn để mở câu trả lời", "?") {
                AlertDialog.Builder(a)
                    .setTitle(question)
                    .setMessage(answer)
                    .setPositiveButton("Đã hiểu", null)
                    .show()
            }
        }
        v.onTap(R.id.contact) {
            a.startActivity(
                Intent(
                    Intent.ACTION_SENDTO,
                    android.net.Uri.parse(
                        "mailto:support@signlearn.ai?subject=Ho%20tro%20SignLearn"
                    ),
                )
            )
        }
    }
}
