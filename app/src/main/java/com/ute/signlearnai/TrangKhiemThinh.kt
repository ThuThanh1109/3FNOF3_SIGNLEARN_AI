package com.ute.signlearnai

import android.content.Intent
import android.content.ClipData
import android.content.ClipboardManager
import android.net.Uri
import android.location.LocationManager
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import android.Manifest
import android.text.TextWatcher
import android.text.Editable
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ImageView
import android.widget.EditText
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.google.firebase.firestore.FieldValue
import org.json.JSONObject
import java.io.File

/** 7 Deaf/DHH main screens + detailed sign screen. */
object TrangKhiemThinh {
    fun render(a:ManHinhFigma,route:String) = when(route){
        "KT_TRANG_CHU"->home(a)
        "KT_CONG_CU"->tools(a)
        "KT_CAMERA"->camera(a)
        "KT_VAN_BAN_SANG_KY_HIEU"->textToSign(a)
        "KT_CAU_NOI_NHANH"->phrases(a)
        "KT_SOS"->sos(a)
        "KT_TU_DIEN"->dictionary(a)
        "KT_THEM_KY_HIEU"->addSign(a)
        "KT_XEM_KY_HIEU"->signDetail(a)
        else->a.heading("Giao tiếp")
    }
    /** Trang chủ dành riêng cho người khiếm thính: công cụ độc lập, không có hội thoại 2 chiều. */
    private fun home(a:ManHinhFigma){
        val d=a.d
        a.heading("Bạn muốn làm gì hôm nay?", "Trợ giúp giao tiếp khi bạn không nghe rõ lời nói")

        val hero=d.card(a,d.navy,20,null,22).apply{background=d.gradient(a)}
        d.add(hero,d.pill(a,"●  PHỤ ĐỀ TIẾNG VIỆT",0xFF385697.toInt(),d.white))
        d.add(hero,d.text(a,"Nhìn thấy lời nói\nngay trên màn hình",23f,d.white,true),16)
        d.add(hero,d.text(a,"Bật micro khi người đối diện đang nói, theo dõi nội dung qua phụ đề chữ lớn.",13.5f,0xFFDEE9FA.toInt()),10,18)
        d.add(hero,d.button(a,"🎤  Mở phụ đề trực tiếp",false) {
            a.startActivity(Intent(a,ManHinhPhuDe::class.java))
        }.apply{background=d.shape(a,d.white,13)})
        d.add(a.content,hero)

        a.section("Giao tiếp theo cách của bạn")
        a.feature("Gõ chữ để máy đọc","Nhập văn bản, điện thoại phát lời nói", "◖",d.white){
            a.startActivity(Intent(a,ManHinhDocChu::class.java))
        }
        a.feature("Dịch ký hiệu bằng camera","Tự nhận A–D (thử nghiệm); không cần chọn chữ", "◎",d.mint){a.go("KT_CAMERA")}
        a.feature("Câu nói nhanh","Phát câu có sẵn hoặc sao chép", "▤",d.white){a.go("KT_CAU_NOI_NHANH")}
        a.feature("SOS khẩn cấp","Hiển thị thông điệp, mở số khẩn cấp", "!",d.rose){a.go("KT_SOS")}
        a.section("Tiện ích khác")
        a.feature("Hiện chữ thật lớn","Đưa điện thoại cho người đối diện đọc", "Aa",d.pale){
            a.startActivity(Intent(a,ManHinhHienChuLon::class.java))
        }
        a.feature("Từ điển ký hiệu cá nhân","Xem và quay video ký hiệu đã lưu", "✋",d.white){a.go("KT_TU_DIEN")}
        a.note("Phụ đề và giọng đọc hoạt động độc lập. Dữ liệu âm thanh không được lưu thành hội thoại trong SignLearnAI.")
    }

    /** Trang Công cụ thay cho tab Giao tiếp hai chiều của bản cũ. */
    private fun tools(a:ManHinhFigma){
        val d=a.d
        a.heading("Công cụ hỗ trợ", "Chọn đúng chức năng bạn cần, không phải mở một cuộc hội thoại")
        val banner=d.card(a,d.mint,18,null,20)
        d.add(banner,d.text(a,"Giao tiếp linh hoạt hơn",20f,d.navy,true))
        d.add(banner,d.text(a,"Lời nói → chữ; chữ → giọng đọc; ký hiệu → chữ. Các chức năng tách riêng để thao tác nhanh hơn.",13f,d.ink),9)
        d.add(a.content,banner)
        a.section("Nghe – đọc – hiển thị")
        a.feature("Lời nói → Phụ đề","Dịch lời nói tiếng Việt thành chữ", "🎤",d.white){a.startActivity(Intent(a,ManHinhPhuDe::class.java))}
        a.feature("Văn bản → Giọng đọc","Đọc thành tiếng điều bạn muốn nói", "◖",d.pale){a.startActivity(Intent(a,ManHinhDocChu::class.java))}
        a.feature("Hiển thị chữ lớn","Để người đối diện nhìn đọc rõ ràng", "Aa",d.white){a.startActivity(Intent(a,ManHinhHienChuLon::class.java))}
        a.section("Nhận diện & an toàn")
        a.feature("Camera nhận diện ký hiệu","Tự thử nhận A, B, C, D", "◎",d.mint){a.go("KT_CAMERA")}
        a.feature("Văn bản → Ký hiệu","Tra cứu các ký hiệu đã có video mẫu", "✋",d.white){a.go("KT_VAN_BAN_SANG_KY_HIEU")}
        a.feature("Câu nói nhanh","Phát câu nói trong sinh hoạt", "▤",d.pale){a.go("KT_CAU_NOI_NHANH")}
        a.feature("SOS khẩn cấp","Hiển thị tín hiệu và chọn hỗ trợ", "!",d.rose){a.go("KT_SOS")}
    }
    private fun camera(a:ManHinhFigma){
        val d=a.d;a.heading("Ký hiệu → Văn bản","Camera AI hỗ trợ giao tiếp trực tiếp")
        val box=d.card(a,d.midnight,0,null)
        d.add(box,d.image(a,R.drawable.anh_nguoi_ky_hieu_nam,260))
        val desc=d.col(a,16)
        d.add(desc,d.pill(a,"●  CAMERA TRƯỚC",d.mint,d.teal))
        d.add(desc,d.text(a,"Giơ tay để camera nhận dạng",21f,d.white,true),11)
        d.add(desc,d.text(a,"Hệ thống chỉ thử phân biệt A–D từ khớp tay. Không thể phiên dịch mọi từ hoặc câu VSL.",13f,d.white),8)
        d.add(box,desc)
        d.add(a.content,box)
        if(a.cameraText.isNotBlank()){
            a.note("Chuỗi gần đây: ${a.cameraText}")
            a.secondary("Sao chép kết quả"){copy(a,a.cameraText)}
            a.secondary("Đọc kết quả thành tiếng"){a.speak(a.cameraText)}
        }
        a.section("Dịch ký hiệu")
        a.feature("Bắt đầu nhận diện","Tự dò ký tự A–D; không chọn trước","◎",d.mint){a.go("POP_CAMERA")}
        a.feature("Hiện kết quả bằng chữ lớn","Đưa cho người đối diện xem", "Aa",d.pale){
            a.startActivity(Intent(a,ManHinhHienChuLon::class.java).putExtra(ManHinhHienChuLon.EXTRA_TEXT,a.cameraText.ifBlank{"Chưa nhận được ký hiệu"}))
        }
        a.secondary("Tra cứu văn bản → ký hiệu"){a.go("KT_VAN_BAN_SANG_KY_HIEU")}
    }
    private fun textToSign(a:ManHinhFigma){
        val d=a.d;a.heading("Văn bản → Ký hiệu","Tôi có thể giúp gì cho bạn?")
        val input=d.input(a,"Nhập từ, cụm từ hoặc chữ A–D...",true)
        d.add(a.content,input)
        val status=d.text(a,"Bạn có thể thử: A, B, C, D, Xin chào...",12f,d.muted)
        d.add(a.content,status,7)
        val out=d.col(a)
        fun lookup(){
            out.removeAllViews()
            val q=input.text.toString().trim()
            if(q.isEmpty()){d.add(out,d.text(a,"Hãy nhập nội dung cần tra cứu.",13f,d.muted));return}
            val matches=SignDataRepository.getAllLessons().filter {
                it.title.contains(q,true)||it.cardLabel.equals(q,true)||
                    (q.length<10 && q.any{ch->ch.isLetter()} && it.cardLabel.length==1 && q.uppercase().contains(it.cardLabel))
            }.take(12)
            if(matches.isEmpty())d.add(out,d.card(a,d.mint).apply{
                d.add(this,d.text(a,"Chưa có video ký hiệu phù hợp",16f,d.navy,true))
                d.add(this,d.text(a,"Ứng dụng không tự tạo video cho những ký hiệu chưa có dữ liệu.",13f,d.muted),6)
            },8)
            matches.forEach { lesson->
                d.add(out,d.feature(a,lesson.cardLabel,lesson.title,"▶"){
                    a.lessonId=lesson.id;a.go("HOC_CHI_TIET")
                },0,9)
            }
        }
        a.primary("Dịch sang ký hiệu  →"){lookup()}
        a.secondary("🎤  Giữ để nói / nhập giọng nói"){
            a.openSpeech{text->input.setText(text);lookup()}
        }
        d.add(a.content,out,14)
        lookup()
    }
    private val phraseGroups=listOf(
        "Khẩn cấp" to listOf("Tôi cần giúp đỡ","Vui lòng gọi bác sĩ","Tôi cần cấp cứu"),
        "Y tế" to listOf("Tôi cần bác sĩ","Tôi bị đau","Nhà thuốc ở đâu?"),
        "Hỏi đường" to listOf("Nhà vệ sinh ở đâu?","Tôi cần đến bệnh viện","Bến xe ở đâu?"),
        "Giao tiếp" to listOf("Tôi là người khiếm thính","Bạn vui lòng viết ra giúp tôi","Cảm ơn bạn!"),
        "Mua sắm" to listOf("Giá bao nhiêu?","Tôi muốn mua một vé","Cho tôi một chai nước")
    )
    private fun phrases(a:ManHinhFigma){
        val d=a.d;a.heading("Câu nói nhanh","Chạm để lên tiếng hoặc sao chép câu")
        val intro=d.card(a,d.mint)
        d.add(intro,d.text(a,"HIỂN THỊ CHỮ LỚN · TIẾNG VIỆT",12f,d.teal,true))
        d.add(intro,d.text(a,"Dùng khi người nghe cần thấy hoặc nghe câu trả lời.",14f,d.ink),7)
        d.add(a.content,intro)
        phraseGroups.forEach{(group,phrases)->
            a.section(group)
            phrases.forEach{phrase->
                val card=d.card(a)
                d.add(card,d.text(a,phrase,17f,d.ink,true))
                val actions=d.row(a)
                d.weighted(actions,d.outline(a,"◖  Phát câu nói") {a.speak(phrase)},8)
                d.weighted(actions,d.outline(a,"Sao chép") {copy(a,phrase)})
                d.add(card,actions,12)
                d.add(a.content,card,0,9)
            }
        }
    }
    private fun sos(a:ManHinhFigma){
        val d=a.d
        a.heading("SOS Khẩn cấp","Chỉ gửi yêu cầu trợ giúp khi bạn chủ động chọn")
        val panel=d.card(a,d.red,21,null,20)
        d.add(panel,d.pill(a,"●  CẢNH BÁO KHẨN CẤP",d.rose,d.red))
        d.add(panel,d.text(a,"SOS",62f,d.white,true).apply{gravity=Gravity.CENTER},22)
        d.add(panel,d.text(a,"TÔI CẦN GIÚP ĐỠ",25f,d.white,true).apply{gravity=Gravity.CENTER},5)
        d.add(panel,d.text(a,"Tôi là người khiếm thính. Vui lòng hỗ trợ tôi.",15f,d.white).apply{gravity=Gravity.CENTER},16)
        d.add(a.content,panel)
        a.primary("◖  Phát lời kêu cứu") {a.speak("Tôi là người khiếm thính. Tôi cần giúp đỡ. Vui lòng hỗ trợ tôi.")}
        a.section("Gọi đường dây khẩn cấp")
        listOf("113 · Công an" to "113","114 · Cứu hỏa" to "114","115 · Cấp cứu" to "115").forEach{(label,num)->
            a.feature(label,"Mở trình quay số · không tự gọi điện","☎",d.rose){a.startActivity(Intent(Intent.ACTION_DIAL,Uri.parse("tel:$num")))}
        }
        a.section("Chia sẻ vị trí")
        val text=d.text(a,"Không thu thập vị trí nếu bạn chưa cấp quyền.",13f,d.muted)
        d.add(a.content,text)
        var coords=""
        a.secondary("⌖  Lấy vị trí gần nhất"){
            val fine=ContextCompat.checkSelfPermission(a,Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED
            val coarse=ContextCompat.checkSelfPermission(a,Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED
            if(!fine && !coarse){
                androidx.core.app.ActivityCompat.requestPermissions(a,arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION),115)
                Toast.makeText(a,"Đã hỏi quyền. Nhấn lại để đọc vị trí khi được cấp.",Toast.LENGTH_LONG).show()
            }else try{
                val manager=a.getSystemService(android.content.Context.LOCATION_SERVICE) as LocationManager
                @Suppress("MissingPermission")
                val pos=manager.getLastKnownLocation(LocationManager.GPS_PROVIDER)?:manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                if(pos!=null){coords="${pos.latitude},${pos.longitude}";text.text="Vị trí gần nhất: $coords (có thể không chính xác)"}
                else text.text="Chưa có vị trí. Bật GPS và thử lại."
            }catch(e:Exception){text.text="Không đọc được vị trí: ${e.localizedMessage}"}
        }
        a.primary("Chia sẻ tin nhắn SOS"){
            val msg="Tôi là người khiếm thính. Tôi cần giúp đỡ."+
                if(coords.isNotEmpty())"\nVị trí gần nhất: https://maps.google.com/?q=$coords" else ""
            a.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply{type="text/plain";putExtra(Intent.EXTRA_TEXT,msg)},"Chọn ứng dụng gửi SOS"))
        }
        a.secondary("Kết thúc SOS") {a.back()}
    }
    private fun dictionary(a:ManHinhFigma){
        val d=a.d;a.heading("Từ điển cá nhân","Ký hiệu của riêng bạn")
        val search=d.input(a,"⌕  Tìm từ hoặc cụm từ...")
        d.add(a.content,search,0,9)
        a.primary("+ Thêm ký hiệu mới") {a.go("KT_THEM_KY_HIEU")}
        a.section("Các ký hiệu đã lưu")
        val list=d.col(a)
        d.add(a.content,list)
        fun show(q:String){
            list.removeAllViews()
            val arr=AppProgress.dictionary(a)
            var count=0
            for(i in 0 until arr.length()){
                val item=arr.optJSONObject(i)?:continue
                val title=item.optString("name")
                if(!title.contains(q,true))continue
                count++
                val index=i
                d.add(list,d.feature(a,title,"${item.optString("region")} · ${if(item.optString("video").isNotEmpty())"Có video" else "Ghi chú"}","▤") {
                    a.historyIndex=index;a.go("KT_XEM_KY_HIEU")
                },0,9)
            }
            if(count==0)d.add(list,d.text(a,"Chưa có ký hiệu nào phù hợp. Hãy thêm một mục mới.",13f,d.muted))
        }
        show("")
        search.addTextChangedListener(object:TextWatcher{
            override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){}
            override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){show(s?.toString()?.trim().orEmpty())}
            override fun afterTextChanged(s:Editable?){}
        })
        a.section("Cộng đồng ký hiệu")
        a.feature("Từ điển đã duyệt","Tải dữ liệu từ Firebase nếu đăng nhập","♡",d.mint){
            val temp=d.card(a,d.mint)
            d.add(temp,d.text(a,"Đang tải ký hiệu cộng đồng...",13f,d.muted))
            d.add(list,temp,9)
            a.db.collection("custom_signs").whereEqualTo("status","PUBLISHED").limit(30).get()
                .addOnSuccessListener {snapshot->
                    temp.removeAllViews()
                    if(snapshot.isEmpty)d.add(temp,d.text(a,"Chưa có ký hiệu cộng đồng được xuất bản.",13f,d.muted))
                    for(doc in snapshot.documents)d.add(temp,d.feature(a,doc.getString("title")?:"Ký hiệu",doc.getString("region")?:"Chưa xác định","▶"){
                        val url=doc.getString("videoUrl").orEmpty()
                        if(url.startsWith("https://"))a.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url)))
                        else AlertDialog.Builder(a).setTitle(doc.getString("title")).setMessage(doc.getString("description")).setPositiveButton("Đóng",null).show()
                    },0,7)
                }.addOnFailureListener{e->temp.removeAllViews();d.add(temp,d.text(a,"Không tải được Firestore: ${e.localizedMessage}",12f,d.red))}
        }
    }
    private fun addSign(a:ManHinhFigma){
        val d=a.d;a.heading("Thêm ký hiệu mới","Tạo nội dung từ điển của riêng bạn")
        val name=d.input(a,"Tên từ / cụm từ")
        val region=d.input(a,"Phương ngữ (ví dụ: Miền Trung)")
        val description=d.input(a,"Mô tả động tác của ký hiệu",true)
        val url=d.input(a,"URL video cộng đồng (HTTPS, tùy chọn)")
        listOf("Tên ký hiệu" to name,"Phương ngữ" to region,"Mô tả động tác" to description,"Đường dẫn video nếu gửi duyệt" to url).forEach{(label,input)->
            d.add(a.content,d.text(a,label,13f,d.ink,true),9,7)
            d.add(a.content,input)
        }
        val sample=d.card(a,d.pale,17,null)
        d.add(sample,d.image(a,R.drawable.anh_nguoi_ky_hieu_nam,175))
        d.add(sample,d.text(a,"Quay rõ động tác, tối đa 12 giây. Video cá nhân chỉ lưu trên thiết bị.",12f,d.muted),10)
        d.add(a.content,sample,14)
        val recording=d.text(a,if(a.recordedVideo.isBlank())"Chưa có video" else "✓ Đã quay video",13f,d.teal,true)
        a.videoStatus=recording;d.add(a.content,recording,8)
        a.secondary("●  Quay video ký hiệu") {a.recordVideo()}
        a.primary("Lưu vào từ điển cá nhân"){
            val title=name.text.toString().trim()
            if(title.isBlank()){name.error="Nhập tên ký hiệu";return@primary}
            AppProgress.saveWord(a,title,description.text.toString(),a.recordedVideo,region.text.toString().ifBlank{"Chưa xác định"})
            a.consumeVideo()
            Toast.makeText(a,"Đã lưu ký hiệu cá nhân",Toast.LENGTH_SHORT).show()
            a.go("KT_TU_DIEN")
        }
        a.secondary("Gửi đề xuất để Admin duyệt"){
            if(a.auth.currentUser==null){Toast.makeText(a,"Bạn cần đăng nhập Firebase để gửi đề xuất",Toast.LENGTH_LONG).show();return@secondary}
            val title=name.text.toString().trim();val desc=description.text.toString().trim();val link=url.text.toString().trim()
            if(title.isEmpty()||desc.isEmpty()||(link.isNotEmpty()&&!link.startsWith("https://"))){
                Toast.makeText(a,"Nhập tên, mô tả và URL HTTPS hợp lệ",Toast.LENGTH_LONG).show();return@secondary
            }
            a.db.collection("contributions").add(mapOf(
                "title" to title,"description" to desc,"region" to region.text.toString().ifBlank{"Chưa xác định"},
                "videoUrl" to link,"status" to "PENDING","submittedBy" to a.auth.currentUser!!.uid,
                "submittedAt" to FieldValue.serverTimestamp()
            )).addOnSuccessListener {Toast.makeText(a,"Đã gửi đề xuất, chờ Admin duyệt",Toast.LENGTH_LONG).show();a.go("KT_TU_DIEN")}
                .addOnFailureListener{Toast.makeText(a,"Gửi lỗi: ${it.localizedMessage}",Toast.LENGTH_LONG).show()}
        }
    }
    private fun signDetail(a:ManHinhFigma){
        val d=a.d;val arr=AppProgress.dictionary(a)
        val item=arr.optJSONObject(a.historyIndex)
        if(item==null){a.heading("Không tìm thấy ký hiệu");a.secondary("Quay lại") {a.go("KT_TU_DIEN")};return}
        a.heading(item.optString("name"),"Ký hiệu cá nhân · ${item.optString("region")}")
        d.add(a.content,d.card(a,d.mint).apply{d.add(this,d.text(a,item.optString("description").ifBlank{"Chưa có ghi chú"},16f,d.ink))})
        val path=item.optString("video")
        if(path.isNotBlank()&&File(path).exists()){
            val vv=android.widget.VideoView(a).apply{
                setVideoPath(path);setOnPreparedListener{player->player.isLooping=true;start()}
            }
            a.content.addView(vv,LinearLayout.LayoutParams(-1,d.dp(a,260)).apply{topMargin=d.dp(a,15)})
        }else a.note("Không có video kèm theo ký hiệu này.")
        a.primary("Sao chép tên ký hiệu") {copy(a,item.optString("name"))}
        a.secondary("Xóa khỏi từ điển"){
            AlertDialog.Builder(a).setTitle("Xóa ký hiệu?").setNegativeButton("Hủy",null).setPositiveButton("Xóa"){_,_->
                AppProgress.removeWord(a,a.historyIndex);a.go("KT_TU_DIEN")
            }.show()
        }
    }
    private fun copy(a:ManHinhFigma,s:String){
        (a.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("SignLearn AI",s))
        Toast.makeText(a,"Đã sao chép",Toast.LENGTH_SHORT).show()
    }
}
