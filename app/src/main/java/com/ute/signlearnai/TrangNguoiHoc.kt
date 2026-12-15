package com.ute.signlearnai

import android.net.Uri
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.VideoView
import android.widget.FrameLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import android.text.Editable
import android.text.TextWatcher

/** 11 thiết kế Người học; mỗi nhánh có layout và hành động chuyên biệt. */
object TrangNguoiHoc {
    fun render(a:ManHinhFigma,page:String) = when(page){
        "HOC_TRANG_CHU"->home(a)
        "HOC_KHAM_PHA"->explore(a)
        "HOC_YEU_THICH"->favorites(a)
        "HOC_CHU_DE"->topic(a)
        "HOC_CHI_TIET"->detail(a)
        "HOC_SAN_SANG"->ready(a)
        "HOC_NHAN_DIEN"->cameraEntry(a)
        "HOC_KET_QUA_TOT"->result(a,true)
        "HOC_KET_QUA_SUA"->result(a,false)
        "HOC_HOAN_THANH"->complete(a)
        "HOC_TIEN_DO"->progress(a)
        "HOC_KIEM_TRA"->quiz(a)
        else -> a.heading("Bài học chưa có")
    }
    private fun home(a:ManHinhFigma){
        val d=a.d;val hour=java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        c(a,d.text(a,when(hour){in 5..10->"Chào buổi sáng,";in 11..17->"Chào buổi chiều,";else->"Chào buổi tối,"},14f,d.muted),7)
        c(a,d.text(a,a.auth.currentUser?.displayName?.takeIf{it.isNotBlank()}?:"Bạn 👋",26f,d.ink,true),5,14)
        c(a,d.blueHero(a,"Mỗi ngày một ký hiệu,\ngần nhau thêm một chút.","Học theo nhịp của bạn · Luyện tập và kết nối","Khám phá bài học  →"){a.go("HOC_KHAM_PHA")},0,16)
        val streak=d.card(a,d.mint,14,null)
        d.add(streak,d.text(a,"🔥  ${AppProgress.streak(a)} ngày luyện tập liên tiếp",15f,d.ink,true))
        d.add(streak,d.text(a,"Chạm để xem động lực học tập của bạn",12f,d.muted),6)
        streak.setOnClickListener{a.go("POP_STREAK")};c(a,streak)
        a.section("Mục tiêu hôm nay")
        val goal=d.card(a)
        val rr=d.row(a)
        d.weighted(rr,d.text(a,"Học ít nhất 1 ký hiệu hoặc làm quiz",14f,d.ink,true))
        rr.addView(d.pill(a,if(AppProgress.studiedToday(a))"Đã đạt" else "0/1"))
        d.add(goal,rr);d.add(goal,d.progress(a,if(AppProgress.studiedToday(a))1 else 0,1),13)
        d.add(goal,d.text(a,"Hoàn thành một bài, luyện camera hoặc làm quiz để duy trì chuỗi ngày.",12f,d.muted),10)
        c(a,goal)
        a.primary("Vào luyện tập ngay  →"){a.go("HOC_NHAN_DIEN")}
        a.section("Tiếp tục hành trình","Xem bài học"){a.topicId=SignDataRepository.TOPIC_GREETINGS;a.go("HOC_CHU_DE")}
        val lesson=d.card(a)
        val row=d.row(a)
        row.addView(AnhChuDe.image(a,SignDataRepository.TOPIC_GREETINGS,94),LinearLayout.LayoutParams(d.dp(a,92),d.dp(a,96)).apply{marginEnd=d.dp(a,12)})
        val text=d.col(a)
        d.add(text,d.pill(a,"GIAO TIẾP CƠ BẢN",d.pale,d.navy))
        d.add(text,d.text(a,"Lời chào hằng ngày",16f,d.ink,true),8)
        d.add(text,d.text(a,"Hướng dẫn từng bước · Cơ bản",12f,d.muted),5)
        row.addView(text,LinearLayout.LayoutParams(0,-2,1f));d.add(lesson,row)
        lesson.setOnClickListener{a.topicId=SignDataRepository.TOPIC_GREETINGS;a.go("HOC_CHU_DE")}
        c(a,lesson)
        a.section("Góc học của bạn")
        a.feature("Ký hiệu đã lưu","${AppProgress.favorites(a).size} bài yêu thích","★",d.pale){a.go("HOC_YEU_THICH")}
        a.section("Luyện tập nhanh")
        a.feature("Kiểm tra 10 câu","Chọn đáp án đúng và lưu kết quả","✓"){a.startQuiz()}
    }
    private val topics=listOf(
        "Bảng chữ cái" to SignDataRepository.TOPIC_ALPHABET,
        "Số đếm" to SignDataRepository.TOPIC_NUMBERS,
        "Giao tiếp cơ bản" to SignDataRepository.TOPIC_GREETINGS,
        "Gia đình" to SignDataRepository.TOPIC_FAMILY,
        "Cảm xúc" to SignDataRepository.TOPIC_EMOTIONS,
        "Công việc" to SignDataRepository.TOPIC_WORK,
        "Đời sống" to SignDataRepository.TOPIC_DAILY,
        "Luyện câu" to SignDataRepository.TOPIC_SENTENCES
    )
    private fun explore(a:ManHinhFigma){
        val d=a.d;a.heading("Khám phá","Bắt đầu từ những điều gần gũi nhất.")
        val search=d.input(a,"⌕  Tìm chủ đề, từ vựng...");c(a,search,0,13)
        val tabs=d.row(a);c(a,tabs)
        fun matches(id:String):Boolean {
            val lessons=SignDataRepository.getLessonsByTopic(id);val done=lessons.count{AppProgress.viewed(a,it.id)}
            return when(a.exploreFilter){1->done in 1 until lessons.size;2->lessons.isNotEmpty()&&done==lessons.size;else->true}
        }
        val list=d.col(a);c(a,list)
        fun rebuild(q:String){
            list.removeAllViews()
            for(group in topics.filter { (name,id)->
                matches(id) && (name.contains(q,true) || SignDataRepository.getLessonsByTopic(id).any{it.title.contains(q,true)||it.cardLabel.equals(q,true)})
            }.chunked(2)){
                val row=d.row(a).apply{gravity=Gravity.TOP}
                group.forEachIndexed{idx,(name,id)->
                    val card=d.card(a,d.white,10)
                    d.add(card,AnhChuDe.image(a,id,104),0,10)
                    d.add(card,d.text(a,name,15f,d.ink,true).apply{minLines=2})
                    val count=SignDataRepository.getLessonsByTopic(id).size
                    val done=SignDataRepository.getLessonsByTopic(id).count{AppProgress.viewed(a,it.id)}
                    d.add(card,d.text(a,if(count==0)"Chưa có bài học" else "$done/$count đã học",12f,d.muted),4,10)
                    d.add(card,d.progress(a,done,count.coerceAtLeast(1)).apply{if(count==0) visibility=View.INVISIBLE})
                    card.background=d.ripple(a,d.white,17,d.border)
                    card.isFocusable=true
                    card.setOnClickListener{a.topicId=id;a.go("HOC_CHU_DE")}
                    d.weighted(row,card,if(idx==0)10 else 0)
                }
                if(group.size==1)row.addView(View(a),LinearLayout.LayoutParams(0,1,1f))
                d.add(list,row,14)
            }
            if(list.childCount==0)d.add(list,d.text(a,"Chưa có chủ đề phù hợp với tìm kiếm.",14f,d.muted),20)
            val exact=SignDataRepository.getAllLessons().filter{q.isNotBlank()&&matches(it.topicId)&&(it.title.contains(q,true)||it.cardLabel.equals(q,true))}.take(6)
            exact.forEach{lesson->d.add(list,d.feature(a,lesson.title,lesson.topicTitle,"✋"){
                a.topicId=lesson.topicId;a.lessonId=lesson.id;a.go("HOC_CHI_TIET")
            },8)}
        }
        fun renderTabs(){
            tabs.removeAllViews()
            listOf("Tất cả","Đang học","Đã xong").forEachIndexed{i,txt->
                d.weighted(tabs,d.button(a,txt,a.exploreFilter==i){a.exploreFilter=i;renderTabs();rebuild(a.exploreQuery)},if(i<2)6 else 0)
            }
        }
        renderTabs();search.setText(a.exploreQuery);rebuild(a.exploreQuery)
        search.addTextChangedListener(object:TextWatcher{
            override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){}
            override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){a.exploreQuery=s?.toString()?.trim().orEmpty();rebuild(a.exploreQuery)}
            override fun afterTextChanged(s:Editable?){}
        })
    }
    private fun topic(a:ManHinhFigma){
        val d=a.d
        val name=SignDataRepository.getTopicTitle(a.topicId)
        a.heading(name,"${SignDataRepository.getLessonsByTopic(a.topicId).size} ký hiệu · Dành cho người mới bắt đầu")
        val hero=d.card(a,d.white,12)
        d.add(hero,AnhChuDe.image(a,a.topicId,180))
        d.add(hero,d.text(a,"Từng bước nhỏ, kết nối lớn.",20f,d.navy,true),12)
        d.add(hero,d.text(a,"Luyện mỗi ngày một chút, nắm rõ từng động tác và luyện camera khi có bộ chấm điểm.",13f,d.muted),6)
        c(a,hero)
        a.section("Từ vựng trong bài")
        val lessons=SignDataRepository.getLessonsByTopic(a.topicId)
        lessons.forEachIndexed{idx,l->
            val score=AppProgress.scores(a)[l.id]?:0
            a.feature(l.cardLabel,"${l.title} · ${if(V8Catalog.passed(l.id,score))"Đạt mốc luyện" else if(AppProgress.viewed(a,l.id))"Đã học" else "Chưa học"}","${idx+1}",if(idx%2==0)d.white else d.mint){a.lessonId=l.id;a.go("HOC_CHI_TIET")}
        }
        if(lessons.isEmpty())a.note("Chủ đề này chưa có dữ liệu bài học. Không hiển thị bài mẫu giả.")
        if(lessons.size>=4)a.primary("Ôn nhanh chủ đề · 5 câu") {topicQuiz(a,lessons)}
    }
    private fun topicQuiz(a:ManHinhFigma,lessons:List<SignLesson>){
        val questions=lessons.shuffled().take(5)
        var score=0
        fun ask(i:Int){
            if(i>=questions.size){
                AppProgress.markStudy(a)
                AlertDialog.Builder(a).setTitle("Hoàn thành ôn nhanh")
                    .setMessage("Bạn trả lời đúng $score/${questions.size} câu. Đây là điểm ôn chữ, không phải điểm camera.")
                    .setPositiveButton("Đóng"){_,_->a.draw()}.show();return
            }
            val question=questions[i]
            val options=(lessons.filter{it.id!=question.id}.shuffled().take(3)+question).shuffled()
            AlertDialog.Builder(a).setTitle("Câu ${i+1}/${questions.size} · ${question.steps.joinToString(" · "){it.description}}")
                .setItems(options.map{it.title}.toTypedArray()){_,choice->
                    val correct=options[choice].id==question.id
                    if(correct)score++
                    AlertDialog.Builder(a).setTitle(if(correct)"✓ Chính xác" else "Đáp án: ${question.title}")
                        .setMessage(question.steps.joinToString("\n"){it.description})
                        .setPositiveButton("Tiếp tục"){_,_->ask(i+1)}.show()
                }.setNegativeButton("Dừng",null).show()
        }
        ask(0)
    }
    private fun detail(a:ManHinhFigma){
        val d=a.d;val l=SignDataRepository.getLessonById(a.lessonId)
        a.heading(l.title, "${l.topicTitle} · ${l.levelLabel}")
        val save=d.outline(a,if(l.id in AppProgress.favorites(a))"★  Đã lưu · Bỏ lưu" else "☆  Lưu ký hiệu yêu thích"){}
        save.setOnClickListener{val added=AppProgress.toggleFavorite(a,l.id);save.text=if(added)"★  Đã lưu · Bỏ lưu" else "☆  Lưu ký hiệu yêu thích"}
        c(a,save,0,12)
        val video=d.card(a)
        
        val raw=a.resources.getIdentifier(l.videoResName,"raw",a.packageName)
        val id=if(raw!=0)raw else if(l.id=="alpha_a") R.raw.sign_sample else 0
        d.add(video,d.pill(a,if(id!=0)"VIDEO MẪU · ${l.durationText}" else if(V8Catalog.rules(l.id)!=null)"SƠ ĐỒ TỪNG ĐỘNG TÁC" else "HƯỚNG DẪN BẰNG CHỮ",d.mint,d.teal),0,12)
        if(id!=0){
            val vv=VideoView(a)
            vv.setVideoURI(Uri.parse("android.resource://${a.packageName}/$id"))
            val controller=android.widget.MediaController(a);controller.setAnchorView(vv);vv.setMediaController(controller)
            vv.setOnPreparedListener{player->player.isLooping=true;vv.seekTo(1)}
            vv.setOnErrorListener{_,_,_->Toast.makeText(a,"Không phát được video mẫu",Toast.LENGTH_SHORT).show();true}
            video.addView(vv, LinearLayout.LayoutParams(-1,d.dp(a,225)))
            d.add(video,d.outline(a,"▶  Phát / tạm dừng video"){if(vv.isPlaying)vv.pause() else vv.start()},8)
            d.add(video,d.text(a,"Video minh họa · Ký hiệu có thể khác theo vùng.",12f,d.muted),8)
        }else{
            val entry=V8Catalog.entry(l.id)
            if(V8Catalog.rules(l.id)!=null){
                d.add(video,d.text(a,"Sơ đồ động tác · Hình vẽ hướng dẫn các mốc",13f,d.navy,true),0,7)
                V8Catalog.rules(l.id)!!.forEachIndexed { i,stage ->
                    val art=a.resources.getIdentifier("pose_${l.id}_${i+1}","drawable",a.packageName)
                    if(art!=0)d.add(video,d.image(a,art,190).apply{scaleType=ImageView.ScaleType.FIT_CENTER;contentDescription=stage.hint},8)
                    d.add(video,d.text(a,"${i+1}. ${stage.hint}",13f,d.ink),6,10)
                }
                d.add(video,d.text(a,"Sơ đồ được vẽ theo mô tả, không thay thế video người hướng dẫn. Camera chỉ kiểm tra các mốc hình học.",12f,d.muted),6)
                if(entry!=null){
                    d.add(video,d.text(a,"Tham khảo: ${entry.region}",12f,d.muted),8)
                    d.add(video,d.outline(a,"↗  Xem nguồn / video hướng dẫn"){
                        try{a.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW,Uri.parse(entry.source)))}catch(_:Exception){Toast.makeText(a,"Không có ứng dụng mở liên kết",Toast.LENGTH_SHORT).show()}
                    },8)
                }else d.add(video,d.text(a,"Theo mô tả bài gốc; chưa xác minh biến thể vùng miền.",12f,d.muted),6)
            }else{
                d.add(video,AnhChuDe.image(a,l.topicId,180))
                d.add(video,d.text(a,"Ảnh chủ đề. Bài câu chưa có mẫu động tác xác thực hoặc bộ nhận diện cả câu.",12f,d.muted),9)
            }
        }
        c(a,video)
        a.section("Vị trí & chuyển động")
        l.steps.forEachIndexed{i,step->
            val stepCard=d.card(a)
            d.add(stepCard,d.text(a,"${(i+1).toString().padStart(2,'0')}  ${step.title}",16f,d.navy,true))
            d.add(stepCard,d.text(a,step.description,13.5f,d.muted),9)
            c(a,stepCard,0,9)
        }
        if(!V8Catalog.supported(l.id))a.note("Bài này chưa có bộ kiểm tra camera riêng.") else if(!V8Catalog.legacy(l.id))a.note("Thực hành camera thử nghiệm: kiểm tra hình tay, vị trí và một số mốc chuyển động. Chưa đánh giá đầy đủ hướng lòng bàn tay, nét mặt hoặc độ chính xác ngôn ngữ.")
        if(V8Catalog.supported(l.id))a.primary("Luyện ký hiệu này   →") {a.go("HOC_SAN_SANG")}
        a.secondary(if(AppProgress.viewed(a,l.id))"✓  Đã học · Xem tiếp" else "Đánh dấu đã học") {a.finishLesson()}
    }
    private fun ready(a:ManHinhFigma){
        val d=a.d;val l=SignDataRepository.getLessonById(a.lessonId)
        a.heading("Sẵn sàng luyện tập","${l.title} · Camera AI")
        val camera=d.card(a,d.navy,14,null)
        d.add(camera,d.text(a,"◎",58f,d.white,true).apply{gravity=Gravity.CENTER},24)
        d.add(camera,d.text(a,"CAMERA SẼ BẬT KHI BẮT ĐẦU",16f,d.white,true).apply{gravity=Gravity.CENTER},8)
        d.add(camera,d.text(a,"Đặt máy ngang tầm mắt, giữ bàn tay trong khung hình.",13f,d.white).apply{gravity=Gravity.CENTER},9,24)
        c(a,camera)
        a.section("Trước khi bắt đầu")
        listOf("Đặt điện thoại ngang tầm mắt","Giữ bàn tay trong khung và đủ ánh sáng","Không che bàn tay khi thực hiện").forEachIndexed{i,s->
            a.feature(s,"Bước ${i+1}","✓"){
                AlertDialog.Builder(a).setTitle("Mẹo trước khi luyện").setMessage(s).setPositiveButton("Đã hiểu",null).show()
            }
        }
        a.note(if(V8Catalog.legacy(l.id))"MediaPipe phát hiện 21 khớp bàn tay, chấm theo công thức A–D gốc." else "Camera đối chiếu từng mốc hình học. Giữ rõ mặt và thân trên nếu luyện từ vựng; thực hiện từ từ theo hướng dẫn.")
        if(V8Catalog.supported(l.id)) {
            a.primary("Bắt đầu   →"){a.cameraPermissions(true)}
        } else {
            a.note("Chưa có AI chấm riêng cho ký hiệu này. Không tạo kết quả giả.")
            a.primary("Chọn bài khác để luyện camera") {a.go("HOC_NHAN_DIEN")}
        }
    }
    private fun cameraEntry(a:ManHinhFigma){
        val d=a.d;a.heading("Thực hành với camera","Luyện chữ đã chọn hoặc nhận diện tự do")
        val frame=d.card(a,d.navy,0,null,21)
        val img=d.image(a,R.drawable.anh_nguoi_ky_hieu_nam,215);d.add(frame,img)
        val inside=d.col(a,17)
        d.add(inside,d.pill(a,"●  CAMERA AI · MEDIAPIPE",d.mint,d.teal))
        d.add(inside,d.text(a,"Thử thực hiện ký hiệu",23f,d.white,true),12)
        d.add(inside,d.text(a,"Luyện từng bài với kiểm tra mốc tay; chế độ tự dịch vẫn giới hạn A–D.",13f,d.white),8)
        d.add(frame,inside);c(a,frame)
        if(a.cameraText.isNotBlank()){
            a.note("Chuỗi ký tự nhận gần nhất: ${a.cameraText}")
        }
        a.section("Bạn muốn luyện thế nào?")
        a.feature("Luyện theo chủ đề","Chọn bài có bộ kiểm tra camera","✋"){
            val available=topics.filter{(_,id)->SignDataRepository.getLessonsByTopic(id).any{V8Catalog.supported(it.id)}}
            AlertDialog.Builder(a).setTitle("Chọn chủ đề").setItems(available.map{it.first}.toTypedArray()){_,i->
                val lessons=SignDataRepository.getLessonsByTopic(available[i].second).filter{V8Catalog.supported(it.id)}
                AlertDialog.Builder(a).setTitle(available[i].first).setItems(lessons.map{it.title}.toTypedArray()){_,j->
                    a.lessonId=lessons[j].id;a.topicId=lessons[j].topicId;a.go("HOC_SAN_SANG")
                }.show()
            }.show()
        }
        a.feature("Kiểm tra / dịch thử","Tự nhận A–D rồi ghép thành chuỗi","◎",d.mint){a.cameraPermissions(false)}
    }
    private fun result(a:ManHinhFigma,good:Boolean){
        val d=a.d
        a.heading(if(good)"Kết quả luyện tập" else "Cùng thử lại nhé","${SignDataRepository.getLessonById(a.lessonId).title}")
        val card=d.card(a,if(good)d.mint else d.amber,20,null)
        d.add(card,d.text(a,if(good)if(V8Catalog.legacy(a.lessonId))"✓  HOÀN THÀNH XUẤT SẮC" else "✓  ĐÃ QUA CÁC MỐC" else "Bạn đang tiến bộ!",16f,if(good)d.teal else d.navy,true).apply{gravity=Gravity.CENTER})
        d.add(card,d.text(a,"${a.cameraScore.coerceAtLeast(0)}%",55f,if(good)d.teal else d.navy,true).apply{gravity=Gravity.CENTER},15)
        d.add(card,d.text(a,if(V8Catalog.legacy(a.lessonId))"ĐIỂM PHÙ HỢP THEO QUY TẮC" else "TỶ LỆ MỐC HOÀN THÀNH · THỬ NGHIỆM",11f,d.muted,true).apply{gravity=Gravity.CENTER},4)
        d.add(card,d.text(a,a.cameraFeedback.ifBlank{if(good)"Giữ tư thế tốt." else "Hãy xem lại tư thế ngón tay."},14f,d.ink).apply{gravity=Gravity.CENTER},17)
        c(a,card)
        a.section("Phản hồi sau luyện tập")
        a.feature("Vị trí bàn tay","Mỗi ngón tay cần nằm rõ trong khung hình.","✋"){
            AlertDialog.Builder(a).setTitle("Vị trí bàn tay").setMessage("Giữ cổ tay và đầu ngón tay nằm trọn trong camera. Nhận xét chi tiết: ${a.cameraFeedback}").setPositiveButton("Đóng",null).show()
        }
        a.feature("Ánh sáng","Giữ nền phía sau đơn giản, tránh thiếu sáng.","☀",d.mint){
            AlertDialog.Builder(a).setTitle("Điều kiện ánh sáng").setMessage("Đặt tay trước nền tương phản, tránh sáng từ phía sau và tránh che khớp ngón tay.").setPositiveButton("Đóng",null).show()
        }
        a.primary(if(good)"Tiếp tục   →" else "Thử lại   →"){if(good)a.finishLesson() else a.go("HOC_SAN_SANG")}
        a.secondary("Xem lại hướng dẫn"){a.go("HOC_CHI_TIET")}
    }
    private fun complete(a:ManHinhFigma){
        val d=a.d
        if(a.quizFinished){
            a.heading("Hoàn thành bài kiểm tra","Kết quả từ 10 câu trả lời thực tế")
            val box=d.card(a,d.mint,22,null)
            d.add(box,d.text(a,"${a.quizScore} / 10",50f,d.teal,true).apply{gravity=Gravity.CENTER})
            d.add(box,d.text(a,if(a.quizScore>=8)"Bạn đã nắm khá tốt A–D." else "Hãy xem lại các ký hiệu và thử tiếp.",14f,d.ink).apply{gravity=Gravity.CENTER},11)
            d.add(a.content,box)
            a.primary("Làm lại bài kiểm tra") {a.startQuiz()}
            a.secondary("Xem Tiến độ") {a.go("HOC_TIEN_DO")}
            return
        }
        a.heading("Hoàn thành bài học")
        val card=d.card(a,d.mint,20,null)
        d.add(card,d.text(a,"🏅",63f,d.teal).apply{gravity=Gravity.CENTER},15)
        d.add(card,d.text(a,"Thêm một bước gần nhau hơn!",22f,d.navy,true).apply{gravity=Gravity.CENTER},13)
        d.add(card,d.text(a,"Bạn đã xem xong ${SignDataRepository.getLessonById(a.lessonId).title}. Điểm luyện chỉ được tính khi thực sự dùng camera.",13f,d.muted).apply{gravity=Gravity.CENTER},10)
        d.add(card,d.pill(a,"+ ${if(AppProgress.scores(a).containsKey(a.lessonId))AppProgress.scores(a)[a.lessonId] else 0} điểm luyện",d.white,d.teal),15)
        c(a,card)
        a.section("Chặng tiếp theo")
        a.primary("Bài tiếp theo  →"){
            a.topicId=SignDataRepository.getLessonById(a.lessonId).topicId
            val lessons=SignDataRepository.getLessonsByTopic(a.topicId);val idx=lessons.indexOfFirst{it.id==a.lessonId}
            if(idx>=0 && idx<lessons.lastIndex){a.lessonId=lessons[idx+1].id;a.go("HOC_CHI_TIET")}
            else a.go("HOC_KHAM_PHA")
        }
        a.secondary("Trở về Khám phá") {a.go("HOC_KHAM_PHA")}
    }
    private fun progress(a:ManHinhFigma){
        val d=a.d;a.heading("Tiến độ học tập","Mỗi nỗ lực nhỏ đều được ghi nhận.")
        val stats=d.row(a)
        d.weighted(stats,d.stat(a,"${AppProgress.xp(a)} XP","Điểm tích lũy"),10)
        d.weighted(stats,d.stat(a,"${AppProgress.streak(a)} ngày","Chuỗi luyện học"))
        c(a,stats)
        val all=SignDataRepository.getAllLessons();val done=all.count{AppProgress.viewed(a,it.id)}
        val viewed=d.card(a,d.mint);d.add(viewed,d.text(a,"$done / ${all.size} bài đã học",20f,d.ink,true));d.add(viewed,d.progress(a,done,all.size),10);c(a,viewed,12)
        a.section("Thống kê luyện camera")
        val card=d.card(a)
        val supported=all.filter{V8Catalog.supported(it.id)}
        val saved=AppProgress.scores(a)
        val r=d.row(a);d.weighted(r,d.text(a,"Bài đạt mốc luyện",15f,d.ink,true));r.addView(d.pill(a,"${AppProgress.passedCount(a)} / ${supported.size}"))
        d.add(card,r);d.add(card,d.progress(a,AppProgress.passedCount(a),supported.size),15)
        supported.groupBy{it.topicId}.forEach{(topic,lessons)->
            val passed=lessons.count{V8Catalog.passed(it.id,saved[it.id]?:0)}
            d.add(card,d.text(a,"${SignDataRepository.getTopicTitle(topic)}   $passed/${lessons.size}",13f,d.muted),14,5)
            d.add(card,d.progress(a,passed,lessons.size))
        }
        d.add(card,d.text(a,"Điểm bài mới là tỷ lệ mốc hình học đạt; không phải độ chính xác ngôn ngữ.",12f,d.muted),10)
        c(a,card)
        a.section("Bộ sưu tập huy hiệu")
        a.feature("Khởi đầu","Hoàn thành lần luyện đầu tiên","★"){
            AlertDialog.Builder(a).setTitle("Huy hiệu Khởi đầu").setMessage(if(AppProgress.scores(a).isNotEmpty())"Bạn đã có kết quả luyện camera." else "Luyện camera và chốt kết quả đầu tiên để bắt đầu hành trình.").setPositiveButton("Đóng",null).show()
        }
        a.feature("Kiểm tra nhanh","Điểm cao nhất: ${AppProgress.quizBest(a)}/10","✓",d.mint){a.startQuiz()}
        a.primary("Luyện tập thêm  →"){a.go("HOC_NHAN_DIEN")}
    }
    private fun quiz(a:ManHinhFigma){
        val d=a.d
        val names=listOf("A","B","C","D")
        if(a.quizIndex !in 0..9){a.startQuiz();return}
        val letter=a.quizLetters[a.quizIndex]
        val l=SignDataRepository.getLessonById("alpha_${letter.lowercase()}")
        val step=l.steps[a.quizIndex%l.steps.size]
        a.heading("Kiểm tra nhanh","Câu ${a.quizIndex+1} / 10    •    Bảng chữ cái A–D")
        c(a,d.progress(a,a.quizIndex+1,10),0,15)
        val card=d.card(a,d.navy,19,null)
        d.add(card,d.text(a,"Ký hiệu này thuộc chữ nào?",21f,d.white,true))
        d.add(card,d.text(a,step.description,17f,d.white),15)
        c(a,card)
        a.section("Chọn một đáp án")
        names.forEach{choice->
            val selected=a.selectedQuizAnswer==choice
            val opt=d.card(a,if(selected)d.pale else d.white,14,if(selected)d.navy else d.border)
            val row=d.row(a)
            row.addView(d.text(a,if(selected)"◉" else "○",20f,d.navy,true),LinearLayout.LayoutParams(d.dp(a,38),-2))
            d.weighted(row,d.text(a,"Chữ $choice",15f,d.ink,true))
            d.add(opt,row)
            opt.setOnClickListener{a.selectedQuizAnswer=choice;a.draw()}
            c(a,opt,0,9)
        }
        a.primary("Kiểm tra đáp án   →"){
            if(a.selectedQuizAnswer.isBlank())Toast.makeText(a,"Chọn một đáp án trước khi tiếp tục",Toast.LENGTH_SHORT).show()
            else{
                val correct=a.selectedQuizAnswer==letter
                if(correct)a.quizScore++
                AlertDialog.Builder(a).setTitle(if(correct)"✓ Chính xác" else "Chưa chính xác")
                    .setMessage("Đáp án đúng là chữ $letter.\n\n${step.description}")
                    .setPositiveButton(if(a.quizIndex==9)"Xem điểm" else "Câu tiếp theo"){_,_->
                        a.quizIndex++;a.selectedQuizAnswer=""
                        if(a.quizIndex==10){AppProgress.saveQuiz(a,a.quizScore);AppProgress.markStudy(a);a.quizFinished=true;a.go("HOC_HOAN_THANH")}
                        else a.draw()
                    }.setCancelable(false).show()
            }
        }
        a.secondary("Thoát bài kiểm tra") {a.go("POP_THOAT_KIEM_TRA")}
    }
    private fun favorites(a:ManHinhFigma){
        a.heading("Ký hiệu đã lưu","Bộ sưu tập riêng để ôn lại bất cứ lúc nào")
        val saved=SignDataRepository.getAllLessons().filter{it.id in AppProgress.favorites(a)}
        if(saved.isEmpty())a.note("Chưa có bài yêu thích. Mở chi tiết ký hiệu và nhấn Lưu để thêm vào đây.")
        saved.forEach{l->a.feature(l.title,l.topicTitle,"★"){a.lessonId=l.id;a.topicId=l.topicId;a.go("HOC_CHI_TIET")}}
        a.primary("Khám phá ký hiệu"){a.go("HOC_KHAM_PHA")}
    }
    private fun c(a:ManHinhFigma,v:View,top:Int=0,bottom:Int=0){a.d.add(a.content,v,top,bottom)}
}
