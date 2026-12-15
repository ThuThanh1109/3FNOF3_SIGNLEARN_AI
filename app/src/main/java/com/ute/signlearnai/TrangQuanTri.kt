package com.ute.signlearnai

import android.content.Intent
import android.content.ClipData
import android.content.ClipboardManager
import android.net.Uri
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.SetOptions

/** 5 admin tabs + user detail; Firestore is source, no fake KPI. */
object TrangQuanTri {
    fun render(a:ManHinhFigma,page:String)=when(page){
        "QTR_TONG_QUAN"->overview(a)
        "QTR_NGUOI_DUNG"->users(a)
        "QTR_NOI_DUNG"->content(a)
        "QTR_DUYET"->reviews(a)
        "QTR_BAO_CAO"->reports(a)
        "QTR_CHI_TIET_NGUOI_DUNG"->userDetail(a)
        else->a.heading("Quản trị")
    }
    private fun overview(a:ManHinhFigma){
        val d=a.d;a.heading("Tổng quan","Dữ liệu trực tiếp từ Firestore")
        val hero=d.card(a,d.navy,19,null)
        d.add(hero,d.pill(a,"●  ĐÃ XÁC MINH ADMIN",0xFF385694.toInt(),d.white))
        d.add(hero,d.text(a,"Quản lý SignLearn AI",24f,d.white,true),14)
        d.add(hero,d.text(a,"Người dùng, bài học, ký hiệu cộng đồng và đề xuất chờ duyệt.",13f,d.white),8)
        d.add(a.content,hero)
        val boxes=d.row(a)
        val users=d.stat(a,"…","Tài khoản (≤100)")
        val pending=d.stat(a,"…","Chờ duyệt (≤100)")
        d.weighted(boxes,users,10);d.weighted(boxes,pending)
        d.add(a.content,boxes,15)
        val countUsers=users.getChildAt(0) as android.widget.TextView
        val countPending=pending.getChildAt(0) as android.widget.TextView
        a.db.collection("users").limit(100).get().addOnSuccessListener{countUsers.text=it.size().toString()}
            .addOnFailureListener{countUsers.text="Lỗi tải"}
        a.db.collection("contributions").whereEqualTo("status","PENDING").limit(100).get().addOnSuccessListener{countPending.text=it.size().toString()}
            .addOnFailureListener{countPending.text="Lỗi tải"}
        a.section("Quản lý nhanh")
        a.feature("Người dùng","Tìm tài khoản và xem thông tin","♙") {a.go("QTR_NGUOI_DUNG")}
        a.feature("Nội dung","Bài học, từ vựng và kho video","▤",d.mint) {a.go("QTR_NOI_DUNG")}
        a.feature("Duyệt đóng góp","Chấp nhận hoặc từ chối đề xuất","✓") {a.go("QTR_DUYET")}
        a.feature("Báo cáo","Xuất thống kê xác minh được","▥",d.mint) {a.go("QTR_BAO_CAO")}
    }
    private fun users(a:ManHinhFigma){
        val d=a.d;a.heading("Người dùng","Tài khoản từ Firestore · Hiển thị tối đa 100")
        val search=d.input(a,"⌕  Tìm tên, email hoặc mã tài khoản")
        d.add(a.content,search,0,10)
        val tabs=d.row(a)
        listOf("Tất cả","Người học","Khiếm thính").forEachIndexed{i,title->
            d.weighted(tabs,d.pill(a,title,if(i==0)d.navy else d.pale,if(i==0)d.white else d.navy),if(i<2)6 else 0)
        }
        d.add(a.content,tabs)
        val list=d.col(a)
        d.add(a.content,list,14)
        var docs:List<DocumentSnapshot> = emptyList()
        fun rebuild(q:String){
            list.removeAllViews()
            if(docs.isEmpty()){d.add(list,d.text(a,"Đang tải hoặc chưa có dữ liệu tài khoản.",13f,d.muted));return}
            docs.filter{ doc->
                doc.id.contains(q,true) || doc.getString("fullName")?.contains(q,true)==true || doc.getString("email")?.contains(q,true)==true
            }.forEach{doc->
                val role=when(doc.getString("userRole")){"ADMIN"->"Quản trị viên";else->if(doc.getString("experienceRole")=="DEAF")"Người khiếm thính" else "Người học"}
                d.add(list,d.feature(a,doc.getString("fullName")?:"Chưa có họ tên","${doc.getString("email")?:"-"}\n$role","♙"){
                    a.selectedAdminUserId=doc.id;a.go("QTR_CHI_TIET_NGUOI_DUNG")
                },0,9)
            }
        }
        rebuild("")
        search.addTextChangedListener(object:TextWatcher {
            override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){}
            override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){rebuild(s?.toString()?.trim().orEmpty())}
            override fun afterTextChanged(s:Editable?){}
        })
        a.db.collection("users").limit(100).get().addOnSuccessListener{docs=it.documents;rebuild(search.text.toString())}
            .addOnFailureListener{e->d.add(list,d.text(a,"Không thể tải Firebase: ${e.localizedMessage}",12f,d.red))}
    }
    private fun userDetail(a:ManHinhFigma){
        val d=a.d;a.heading("Chi tiết người dùng","Quản lý tài khoản Firebase")
        val card=d.card(a);d.add(card,d.text(a,"Đang tải hồ sơ...",14f,d.muted));d.add(a.content,card)
        a.db.collection("users").document(a.selectedAdminUserId).get().addOnSuccessListener{doc->
            card.removeAllViews()
            if(!doc.exists()){d.add(card,d.text(a,"Hồ sơ không tồn tại",15f,d.red));return@addOnSuccessListener}
            val name=doc.getString("fullName")?:"Chưa có tên"
            d.add(card,d.text(a,name,20f,d.navy,true))
            listOf("Email" to (doc.getString("email")?:"-"),"UID" to doc.id,
                "Quyền hệ thống" to (doc.getString("userRole")?:"USER"),
                "Trải nghiệm" to (doc.getString("experienceRole")?:"LEARNER")
            ).forEach{(label,value)->
                d.add(card,d.text(a,label,11f,d.muted,true),15)
                d.add(card,d.text(a,value,14f,d.ink),4)
            }
            a.primary("Sao chép UID"){
                (a.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as ClipboardManager)
                    .setPrimaryClip(ClipData.newPlainText("UID",doc.id))
                Toast.makeText(a,"Đã sao chép UID",Toast.LENGTH_SHORT).show()
            }
            a.secondary("Chỉnh loại trải nghiệm (không thay quyền Admin)"){
                if(doc.getString("userRole")=="ADMIN"){
                    Toast.makeText(a,"Không chỉnh vai trò Admin từ ứng dụng khách.",Toast.LENGTH_SHORT).show();return@secondary
                }
                AlertDialog.Builder(a).setTitle("Chọn trải nghiệm")
                    .setItems(arrayOf("Người học","Người khiếm thính")){_,index->
                        doc.reference.update("experienceRole",if(index==1)"DEAF" else "LEARNER")
                            .addOnSuccessListener{Toast.makeText(a,"Đã lưu",Toast.LENGTH_SHORT).show();a.draw()}
                            .addOnFailureListener{Toast.makeText(a,"Chưa lưu được: ${it.localizedMessage}",Toast.LENGTH_LONG).show()}
                    }.show()
            }
        }.addOnFailureListener{card.removeAllViews();d.add(card,d.text(a,"Không đọc được hồ sơ",13f,d.red))}
        a.note("Không thể khóa tài khoản Firebase Auth chỉ từ app. Cần backend Firebase Admin SDK để thực hiện an toàn.",d.pale)
    }
    private fun content(a:ManHinhFigma){
        val d=a.d;a.heading("Khóa học & từ vựng","Nội dung bài học và ký hiệu cộng đồng")
        a.section("Chủ đề có sẵn")
        listOf("Giao tiếp cơ bản" to SignDataRepository.TOPIC_GREETINGS,
            "Bảng chữ cái" to SignDataRepository.TOPIC_ALPHABET,
            "Số đếm" to SignDataRepository.TOPIC_NUMBERS,
            "Gia đình" to SignDataRepository.TOPIC_FAMILY,
            "Cảm xúc" to SignDataRepository.TOPIC_EMOTIONS,
            "Công việc" to SignDataRepository.TOPIC_WORK
        ).forEach{(label,topic)->
            a.feature(label,"${SignDataRepository.getLessonsByTopic(topic).size} bài học có sẵn · đóng gói", "▤"){
                a.topicId=topic;a.go("HOC_CHU_DE")
            }
        }
        a.section("Kho ký hiệu được xuất bản")
        val result=d.col(a);d.add(a.content,result)
        a.db.collection("custom_signs").limit(50).get().addOnSuccessListener{docs->
            result.removeAllViews()
            if(docs.isEmpty)d.add(result,d.text(a,"Chưa có từ vựng cộng đồng.",12f,d.muted))
            docs.documents.forEach{doc->
                d.add(result,d.feature(a,doc.getString("title")?:"Ký hiệu",doc.getString("region")?:"Chưa xác định","▶"){
                    val url=doc.getString("videoUrl").orEmpty()
                    if(url.startsWith("https://"))a.startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(url)))
                    else AlertDialog.Builder(a).setTitle(doc.getString("title")).setMessage(doc.getString("description")).setPositiveButton("Đóng",null).show()
                },0,7)
            }
        }.addOnFailureListener{e->d.add(result,d.text(a,"Không đọc được dữ liệu: ${e.localizedMessage}",12f,d.red))}
        a.primary("+ Thêm từ vựng bằng URL video") {createContent(a)}
    }
    private fun createContent(a:ManHinhFigma){
        val d=a.d;val form=d.col(a,16)
        val title=d.input(a,"Tên từ / cụm từ")
        val detail=d.input(a,"Hướng dẫn ký hiệu",true)
        val link=d.input(a,"Đường dẫn video HTTPS (có thể trống)")
        d.add(form,title);d.add(form,detail,9);d.add(form,link,9)
        AlertDialog.Builder(a).setTitle("Thêm từ vựng cộng đồng").setView(form)
            .setNegativeButton("Hủy",null).setPositiveButton("Đăng nội dung"){_,_->
                val t=title.text.toString().trim();val u=link.text.toString().trim()
                if(t.isBlank() || (u.isNotBlank()&&!u.startsWith("https://"))){
                    Toast.makeText(a,"Nhập tên và URL HTTPS hợp lệ",Toast.LENGTH_LONG).show();return@setPositiveButton
                }
                a.db.collection("custom_signs").add(mapOf(
                    "title" to t,"description" to detail.text.toString(),"videoUrl" to u,
                    "region" to "Chưa gắn phương ngữ","status" to "PUBLISHED",
                    "createdBy" to (a.auth.currentUser?.uid?:""),"createdAt" to FieldValue.serverTimestamp()
                )).addOnSuccessListener {a.draw();Toast.makeText(a,"Đã đăng nội dung",Toast.LENGTH_SHORT).show()}
                    .addOnFailureListener {Toast.makeText(a,"Lỗi: ${it.localizedMessage}",Toast.LENGTH_LONG).show()}
            }.show()
    }
    private fun reviews(a:ManHinhFigma){
        val d=a.d;a.heading("Duyệt đóng góp","Cùng cộng đồng hoàn thiện từ điển ký hiệu")
        d.add(a.content,d.pill(a,"Tất cả · Chờ duyệt",d.pale,d.navy))
        val result=d.col(a);d.add(a.content,result,15)
        d.add(result,d.text(a,"Đang tải đề xuất...",13f,d.muted))
        a.db.collection("contributions").whereEqualTo("status","PENDING").limit(100).get().addOnSuccessListener{snap->
            result.removeAllViews()
            if(snap.isEmpty)d.add(result,d.text(a,"Chưa có đóng góp đang chờ duyệt.",13f,d.muted))
            snap.documents.forEach{doc->
                val card=d.card(a)
                d.add(card,d.pill(a,"CHỜ DUYỆT",d.amber,d.navy))
                d.add(card,d.text(a,doc.getString("title")?:"Ký hiệu mới",18f,d.ink,true),12)
                d.add(card,d.text(a,"${doc.getString("description")?:"Chưa có mô tả"}\nPhương ngữ: ${doc.getString("region")?:"Chưa rõ"}",13f,d.muted),8)
                val actions=d.row(a)
                d.weighted(actions,d.outline(a,"✕  Từ chối") {moderate(a,doc,false)},8)
                d.weighted(actions,d.button(a,"✓  Phê duyệt") {moderate(a,doc,true)})
                d.add(card,actions,14)
                d.add(result,card,0,12)
            }
        }.addOnFailureListener{e->result.removeAllViews();d.add(result,d.text(a,"Không tải được: ${e.localizedMessage}",13f,d.red))}
    }
    private fun moderate(a:ManHinhFigma,doc:DocumentSnapshot,approve:Boolean){
        AlertDialog.Builder(a).setTitle(if(approve)"Phê duyệt nội dung?" else "Từ chối đề xuất?")
            .setMessage("Hành động ghi thay đổi vào Firestore.")
            .setNegativeButton("Hủy",null).setPositiveButton("Xác nhận"){_,_->
                val batch=a.db.batch()
                batch.update(doc.reference,"status",if(approve)"APPROVED" else "REJECTED")
                if(approve){
                    val newDoc=a.db.collection("custom_signs").document()
                    batch.set(newDoc,mapOf(
                        "title" to (doc.getString("title")?:"Ký hiệu"),
                        "description" to doc.getString("description").orEmpty(),
                        "videoUrl" to doc.getString("videoUrl").orEmpty(),
                        "region" to doc.getString("region").orEmpty(),
                        "status" to "PUBLISHED","createdBy" to doc.getString("submittedBy").orEmpty(),
                        "createdAt" to FieldValue.serverTimestamp()
                    ))
                }
                batch.commit().addOnSuccessListener{Toast.makeText(a,"Đã cập nhật",Toast.LENGTH_SHORT).show();a.draw()}
                    .addOnFailureListener{Toast.makeText(a,"Lỗi: ${it.localizedMessage}",Toast.LENGTH_LONG).show()}
            }.show()
    }
    private fun reports(a:ManHinhFigma){
        val d=a.d;a.heading("Báo cáo hệ thống","Chỉ hiển thị dữ liệu từ Firestore, giới hạn 100 mẫu")
        val card=d.card(a,d.white,18)
        d.add(card,d.text(a,"Lượt tài khoản",14f,d.ink,true))
        val users=d.text(a,"Đang tải...",28f,d.navy,true);d.add(card,users,7,15)
        d.add(card,d.text(a,"Từ điển cộng đồng",14f,d.ink,true))
        val terms=d.text(a,"Đang tải...",27f,d.teal,true);d.add(card,terms,7,15)
        d.add(card,d.text(a,"Đóng góp chờ duyệt",14f,d.ink,true))
        val reviews=d.text(a,"Đang tải...",27f,d.navy,true);d.add(card,reviews,7)
        d.add(a.content,card)
        a.db.collection("users").limit(100).get().addOnSuccessListener{users.text="${it.size()} (≤100)"}.addOnFailureListener{users.text="Lỗi tải"}
        a.db.collection("custom_signs").limit(100).get().addOnSuccessListener{terms.text="${it.size()} (≤100)"}.addOnFailureListener{terms.text="Lỗi tải"}
        a.db.collection("contributions").whereEqualTo("status","PENDING").limit(100).get().addOnSuccessListener{reviews.text="${it.size()} (≤100)"}.addOnFailureListener{reviews.text="Lỗi tải"}
        a.section("Hiệu suất AI")
        a.note("Chưa có hệ thống telemetry nên không thể báo cáo độ trễ, độ chính xác mô hình, uptime hoặc lượt sử dụng thực tế.",d.amber)
        a.primary("Xuất tóm tắt báo cáo"){
            val txt="SignLearn AI – Báo cáo\nTài khoản: ${users.text}\nTừ điển: ${terms.text}\nChờ duyệt: ${reviews.text}\nDữ liệu giới hạn 100 bản ghi/nhóm."
            a.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply{type="text/plain";putExtra(Intent.EXTRA_TEXT,txt)},"Chia sẻ báo cáo"))
        }
        a.secondary("Đăng xuất quản trị") {AlertDialog.Builder(a).setTitle("Đăng xuất quản trị?").setNegativeButton("Hủy",null).setPositiveButton("Đăng xuất"){_,_->a.logout()}.show()}
    }
}
