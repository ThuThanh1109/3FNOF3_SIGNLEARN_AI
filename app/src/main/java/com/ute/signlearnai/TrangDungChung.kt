package com.ute.signlearnai

import android.content.Intent
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AlertDialog

/** Profile, role switching, settings, FAQ, onboarding 2 and 4 Figma popup states. */
object TrangDungChung {
    fun render(a:ManHinhFigma,route:String)=when(route){
        "CHUNG_HO_SO"->profile(a)
        "CHUNG_CHUYEN_VAI"->roles(a)
        "CHUNG_CAI_DAT"->settings(a)
        "CHUNG_FAQ"->faq(a)
        "POP_CAMERA"->cameraPopup(a)
        "POP_OFFLINE"->offlinePopup(a)
        "POP_STREAK"->streakPopup(a)
        "POP_THOAT_KIEM_TRA"->quitPopup(a)
        else->a.heading("SignLearn AI")
    }
    private fun profile(a:ManHinhFigma){
        val d=a.d;a.heading("Hồ sơ cá nhân","Cá nhân hóa cách bạn học và giao tiếp")
        val card=d.card(a,d.navy,18,null,20)
        d.add(card,d.text(a,a.auth.currentUser?.email?:"Tài khoản đã đăng nhập",15f,d.white,true))
        d.add(card,d.pill(a,if(a.role=="DEAF")"Người khiếm thính" else "Người học",0xFF385697.toInt(),d.white),13)
        d.add(a.content,card)
        val row=d.row(a)
        d.weighted(row,d.stat(a,"${AppProgress.xp(a)}","Điểm XP"),8)
        d.weighted(row,d.stat(a,"${AppProgress.passedCount(a)}","Ký hiệu đạt"),8)
        d.weighted(row,d.stat(a,"${AppProgress.streak(a)}","Chuỗi ngày"))
        d.add(a.content,row,12)
        a.section("Cài đặt tài khoản")
        a.feature("Chuyển vai trò","Người học ↔ Người khiếm thính","⇄",d.mint){a.go("CHUNG_CHUYEN_VAI")}
        a.feature("Từ điển cá nhân","Lưu video và ghi chú ký hiệu","▤"){a.go("KT_TU_DIEN")}
        if(a.role=="DEAF") a.feature("Công cụ hỗ trợ","Phụ đề, giọng đọc, chữ lớn và SOS","▦"){a.go("KT_CONG_CU")}
        a.feature("Cài đặt","Âm thanh, rung, độ nhạy nhận diện","⚙",d.mint){a.go("CHUNG_CAI_DAT")}
        a.feature("Trợ giúp & FAQ","Câu hỏi thường gặp và giới hạn AI","?"){a.go("CHUNG_FAQ")}
        a.secondary("Đăng xuất"){
            AlertDialog.Builder(a).setTitle("Đăng xuất?")
                .setMessage("Dữ liệu luyện tập trên máy được giữ theo tài khoản.")
                .setNegativeButton("Hủy",null).setPositiveButton("Đăng xuất"){_,_->a.logout()}.show()
        }
    }
    private fun roles(a:ManHinhFigma){
        val d=a.d;a.heading("Chuyển vai trò","Bạn muốn sử dụng SignLearn AI thế nào?")
        val roles=listOf(
            Triple("LEARNER","Học ký hiệu","Học từ vựng, luyện tập với AI và theo dõi tiến độ mỗi ngày."),
            Triple("DEAF","Người khiếm thính","Phụ đề lời nói, phát giọng đọc, nhận diện camera và SOS.")
        )
        roles.forEach{(code,title,subtitle)->
            val active=a.role==code
            val card=d.card(a,if(active)d.mint else d.white,18,if(active)d.teal else d.border,19)
            d.add(card,d.text(a,if(code=="LEARNER")"♧  $title" else "✋  $title",18f,d.navy,true))
            d.add(card,d.text(a,subtitle,13f,d.muted),10)
            d.add(card,d.pill(a,if(active)"ĐANG SỬ DỤNG" else "Chạm để chọn",if(active)d.white else d.pale,if(active)d.teal else d.navy),12)
            card.setOnClickListener{a.setRole(code)}
            d.add(a.content,card,0,13)
        }
        a.note("Bạn có thể đổi trải nghiệm; đây không phải cấp quyền Admin. Điểm học và từ điển của tài khoản không mất khi đổi.")
        a.secondary("Quay lại hồ sơ") {a.go("CHUNG_HO_SO")}
    }
    @Suppress("DEPRECATION") private fun settings(a:ManHinhFigma){
        val d=a.d;a.heading("Cài đặt","Các thay đổi được lưu tự động trên thiết bị")
        a.section("ÂM THANH & PHẢN HỒI")
        listOf(Triple("sound","Âm thanh ứng dụng","Đọc chữ bằng giọng tiếng Việt"),
            Triple("vibration","Rung phản hồi","Rung nhẹ khi tương tác")
        ).forEach{(key,title,desc)->
            val card=d.card(a)
            val row=d.row(a)
            val txt=d.col(a)
            d.add(txt,d.text(a,title,15f,d.ink,true))
            d.add(txt,d.text(a,desc,12f,d.muted),5)
            d.weighted(row,txt)
            row.addView(Switch(a).apply{
                isChecked=AppProgress.boolean(a,key,true)
                setOnCheckedChangeListener{_,b->AppProgress.saveBoolean(a,key,b)}
            })
            d.add(card,row);d.add(a.content,card,0,9)
        }
        a.section("CAMERA AI")
        val sliderCard=d.card(a)
        d.add(sliderCard,d.text(a,"Ngưỡng nhận dạng thử A–D",15f,d.ink,true))
        val label=d.text(a,"Mức hiện tại: ${NguongNhanDien.get(a)} / 100",12f,d.muted)
        d.add(sliderCard,label,9)
        d.add(sliderCard,SeekBar(a).apply{
            this.max=30;this.progress=NguongNhanDien.get(a)-65
            setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
                override fun onProgressChanged(s:SeekBar?,p:Int,fromUser:Boolean){if(fromUser){NguongNhanDien.set(a,p+65);label.text="Mức hiện tại: ${p+65} / 100"}}
                override fun onStartTrackingTouch(s:SeekBar?){}
                override fun onStopTrackingTouch(s:SeekBar?){}
            })
        },10)
        d.add(sliderCard,d.text(a,"Chỉ thay ngưỡng điểm so khớp; không phải điều chỉnh mô hình AI huấn luyện.",12f,d.muted),9)
        d.add(a.content,sliderCard)
        a.section("THÔNG TIN")
        a.feature("Trợ giúp & FAQ","Hướng dẫn nhận diện, sử dụng offline, dữ liệu camera","?"){a.go("CHUNG_FAQ")}
        a.feature("Trạng thái ngoại tuyến","Xem thông báo khi không có Internet","⌁",d.pale){a.go("POP_OFFLINE")}
    }
    private fun faq(a:ManHinhFigma){
        val d=a.d;a.heading("Trợ giúp & FAQ","Tôi có thể giúp gì cho bạn?")
        val search=d.input(a,"⌕  Tìm câu hỏi hoặc hướng dẫn...")
        d.add(a.content,search,0,13)
        d.add(a.content,d.card(a,d.navy).apply{
            d.add(this,d.text(a,"Bắt đầu trong 2 phút",18f,d.white,true))
            d.add(this,d.text(a,"Xem bài học, chọn Thực hành AI, cấp quyền Camera, đưa bàn tay rõ vào khung.",13f,d.white),8)
        })
        a.section("Câu hỏi thường gặp")
        val qa=listOf(
            "Làm sao để dịch ký hiệu?" to "Mở Camera → Ký hiệu → Văn bản. Bản thử nghiệm tự nhận A–D, chưa hỗ trợ toàn bộ VSL.",
            "Ứng dụng có dùng khi mất mạng?" to "Sau khi đăng nhập, video đóng gói, camera và dữ liệu cá nhân có thể dùng ngoại tuyến khi phiên đăng nhập còn lưu. Đăng nhập và từ điển cộng đồng cần mạng.",
            "Làm sao thêm ký hiệu địa phương?" to "Mở Từ điển cá nhân → Thêm ký hiệu, quay video và lưu. Có thể gửi đề xuất để Admin duyệt khi đăng nhập.",
            "Video camera có được lưu không?" to "Camera nhận diện không tự lưu video. Video bạn chủ động quay để tạo từ điển mới được lưu riêng.",
            "Admin có phải vai trò người dùng tự chọn?" to "Không. Quyền ADMIN chỉ được cấp và bảo vệ trong Firebase Firestore."
        )
        qa.forEach{(question,answer)->
            a.feature(question,"Nhấn để mở câu trả lời","?"){
                AlertDialog.Builder(a).setTitle(question).setMessage(answer).setPositiveButton("Đã hiểu",null).show()
            }
        }
        a.primary("Liên hệ hỗ trợ"){
            a.startActivity(Intent(Intent.ACTION_SENDTO,android.net.Uri.parse("mailto:support@signlearn.ai?subject=Ho%20tro%20SignLearn")))
        }
    }
    private fun cameraPopup(a:ManHinhFigma){
        val d=a.d;a.heading("Cho phép camera và micro?","Để nhận dạng ký hiệu trực tiếp trên điện thoại")
        val card=d.card(a)
        d.add(card,d.text(a,"◎",58f,d.teal,true).apply{gravity=Gravity.CENTER})
        d.add(card,d.text(a,"Camera nhận diện cử chỉ tay",18f,d.ink,true).apply{gravity=Gravity.CENTER},13)
        d.add(card,d.text(a,"Micro chỉ dùng khi bạn chủ động nhập giọng nói. Camera không tự ghi video.",13f,d.muted),10)
        d.add(a.content,card)
        a.primary("Cho phép truy cập") {a.openCamera(false)}
        a.secondary("Để sau") {a.back()}
    }
    private fun offlinePopup(a:ManHinhFigma){
        val d=a.d;a.heading("Bạn đang ngoại tuyến","Kiểm tra Wi-Fi hoặc dữ liệu di động")
        val card=d.card(a)
        d.add(card,d.text(a,"⌁",57f,d.navy).apply{gravity=Gravity.CENTER})
        d.add(card,d.text(a,"Camera phát hiện khớp tay vẫn hoạt động trên máy",17f,d.ink,true).apply{gravity=Gravity.CENTER},14)
        d.add(card,d.text(a,"Từ điển cộng đồng, đăng nhập và nội dung Firebase cần kết nối Internet.",13f,d.muted),9)
        d.add(a.content,card)
        a.primary("Thử kết nối lại") {a.back()}
        a.secondary("Xem ký hiệu đã lưu") {a.go("KT_TU_DIEN")}
    }
    private fun streakPopup(a:ManHinhFigma){
        val d=a.d;a.heading("Đừng để chuỗi bị ngắt!")
        val card=d.card(a)
        d.add(card,d.text(a,"🔥",61f,d.navy).apply{gravity=Gravity.CENTER})
        d.add(card,d.text(a,"${AppProgress.streak(a)} ngày luyện học",25f,d.navy,true).apply{gravity=Gravity.CENTER},11)
        d.add(card,d.text(a,"Mục tiêu hôm nay: ít nhất 1 bài luyện camera.",13f,d.muted).apply{gravity=Gravity.CENTER},9)
        d.add(a.content,card)
        a.primary("Luyện tập 5 phút") {a.go("HOC_NHAN_DIEN")}
        a.secondary("Nhắc tôi sau") {a.back()}
    }
    private fun quitPopup(a:ManHinhFigma){
        val d=a.d;a.heading("Thoát bài kiểm tra?")
        val card=d.card(a)
        d.add(card,d.text(a,"Bạn đang ở câu ${a.quizIndex+1}/10. Các câu trả lời của lượt này chưa được lưu nếu thoát.",16f,d.ink,true))
        d.add(card,d.text(a,"Tiến độ các lần luyện trước vẫn được giữ.",13f,d.muted),11)
        d.add(a.content,card)
        a.primary("Tiếp tục làm bài") {a.go("HOC_KIEM_TRA")}
        a.secondary("Thoát bài kiểm tra") {a.quizIndex=0;a.quizScore=0;a.selectedQuizAnswer="";a.quizFinished=false;a.go("HOC_TRANG_CHU")}
    }
}
/** Thực sự ảnh hưởng ngưỡng nhận dạng camera, lưu theo tài khoản. */
object NguongNhanDien{
    private fun prefs(c:android.content.Context):android.content.SharedPreferences {
        val uid=requireNotNull(com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid)
        return c.getSharedPreferences("dieu_khien_camera_44_$uid",0)
    }
    fun get(c:android.content.Context)=prefs(c).getInt("nguong",80).coerceIn(65,95)
    fun set(c:android.content.Context,value:Int){prefs(c).edit().putInt("nguong",value.coerceIn(65,95)).apply()}
}
