package com.ute.signlearnai

/** Data adapted from listed references; geometry checkpoints are experimental, not trained VSL models. */
object V8Catalog {
    data class Entry(val id:String,val topic:String,val title:String,val source:String,val region:String,val stages:List<RuleStage>)
    val entries = listOf(
        Entry("family_bo", "FAMILY", "Bố", "https://www.eenet.org.uk/resources/docs/ilfe/vietnam/ilfe3-vietnam.pdf#page=57", "Tài liệu giáo dục hòa nhập, tr. 44", listOf(RuleStage("FLAT","CHIN","ONE","NONE","Duỗi và khép các ngón; đưa đầu ngón chạm cằm."))),
        Entry("family_me", "FAMILY", "Mẹ", "https://www.eenet.org.uk/resources/docs/ilfe/vietnam/ilfe3-vietnam.pdf#page=57", "Tài liệu giáo dục hòa nhập, tr. 44", listOf(RuleStage("FLAT","CHEEK","ONE","NONE","Áp lòng bàn tay duỗi vào má."), RuleStage("FLAT","LOW_CHEEK","ONE","DOWN","Vuốt nhẹ xuống dọc má."))),
        Entry("family_anh", "FAMILY", "Anh", "https://www.eenet.org.uk/resources/docs/ilfe/vietnam/ilfe3-vietnam.pdf#page=58", "Tài liệu giáo dục hòa nhập, tr. 45", listOf(RuleStage("TWO","CHIN","ONE","NONE","Duỗi ngón trỏ, giữa; đặt hai đầu ngón ở cằm."), RuleStage("TWO","TEMPLE","ONE","UP","Đưa hai ngón vòng lên bên đầu."), RuleStage("TWO","TOP","ONE","UP","Kết thúc ở phía trên đầu."))),
        Entry("family_chi", "FAMILY", "Chị gái", "https://www.ngonngukyhieuedu.com/tu-ngu/ho-hang-676", "VSDIC, mục từ cùng chủ đề", listOf(RuleStage("FLAT","TOP","ONE","NONE","Khép bàn tay, úp ở cao hơn đầu."), RuleStage("PINCH","EAR","ONE","DOWN","Hạ tay, dùng ngón cái và trỏ giữ dái tai."))),
        Entry("family_hang", "FAMILY", "Họ hàng", "https://www.ngonngukyhieuedu.com/tu-ngu/ho-hang-676", "Bình Dương, 2006", listOf(RuleStage("FLAT","CHEST","STACK","NONE","Hai tay khép, úp; một tay ở cao hơn tay kia."), RuleStage("FLAT","CHEST","STACK","DOWN","Giữ tay trên, hạ tay dưới một bậc."), RuleStage("FLAT","CHEST","STACK","DOWN","Hạ tiếp tay dưới."), RuleStage("FLAT","LOW","STACK","DOWN","Hạ bậc cuối."))),
        Entry("greet_hello", "GREETINGS", "Xin chào", "https://www.ngonngukyhieuedu.com/tu-ngu/chao-2471", "Bình Dương, 2006", listOf(RuleStage("FLAT","TEMPLE","ONE","NONE","Khép tay, đầu ngón trỏ chạm thái dương, lòng bàn tay ra trước."), RuleStage("FLAT","OUT","ONE","OUT","Phất tay chếch ra ngoài."))),
        Entry("greet_thanks", "GREETINGS", "Cảm ơn", "https://www.ngonngukyhieuedu.com/tu-ngu/cam-on-2424", "Lâm Đồng, 2006", listOf(RuleStage("PINCH","MOUTH","ONE","NONE","Chụm các đầu ngón trước miệng."), RuleStage("FLAT","MOUTH","ONE","NONE","Mở các ngón ra trước mặt, lật lòng bàn tay lên."))),
        Entry("greet_sorry", "GREETINGS", "Xin lỗi", "https://www.ngonngukyhieuedu.com/tu-ngu/xin-loi-4249", "Bình Dương, 2006", listOf(RuleStage("FLAT","CHEST","CLOSE","NONE","Chắp hai bàn tay trước ngực, nhích nhẹ."), RuleStage("FLAT","CHEST","STACK","NONE","Đặt tay trái ngửa, tay phải úp trên tay trái."), RuleStage("FLAT","CHEST","APART","OUT","Vuốt tay phải ra ngoài lòng tay trái."))),
        Entry("greet_bye", "GREETINGS", "Tạm biệt", "https://www.ngonngukyhieuedu.com/tu-ngu/tam-biet-3235", "Bình Dương, 2006", listOf(RuleStage("OPEN","OUT","ONE","NONE","Giơ tay, lòng bàn tay hướng ra ngoài."), RuleStage("OPEN","OUT","ONE","SIDE","Vẫy tay sang một bên."), RuleStage("OPEN","OUT","ONE","REVERSE","Vẫy ngược lại."))),
        Entry("greet_yes", "GREETINGS", "Đồng ý", "https://www.ngonngukyhieuedu.com/tu-ngu/dong-y-2598", "Bình Dương, 2006", listOf(RuleStage("ONE","FOREHEAD","ONE","NONE","Dùng ngón trỏ chạm giữa trán, gật nhẹ."), RuleStage("Y","CHEST","ONE","NONE","Chuyển sang hình chữ Y (ngón cái và út mở)."))),
        Entry("emotion_vui", "EMOTIONS", "Vui", "https://www.ngonngukyhieuedu.com/tu-ngu/vui-4495", "TP. Hồ Chí Minh, 2014", listOf(RuleStage("OPEN","TEMPLE","SIDES","NONE","Xòe hai tay hai bên đầu, lòng bàn tay đối nhau."), RuleStage("OPEN","TEMPLE","SIDES","SIDE","Lắc hai tay và cười tươi."), RuleStage("OPEN","TEMPLE","SIDES","REVERSE","Lắc trở lại."))),
        Entry("emotion_buon", "EMOTIONS", "Buồn", "https://www.ngonngukyhieuedu.com/tu-ngu/buon-3818", "Lâm Đồng, 2006", listOf(RuleStage("THUMB","CHEST","ONE","NONE","Nắm tay, dựng ngón cái, đặt giữa ngực."), RuleStage("THUMB","CHEST","ONE","CIRCLE","Xoa vòng trên ngực, nét mặt buồn."), RuleStage("THUMB","CHEST","ONE","CIRCLE","Xoa thêm một vòng."))),
        Entry("emotion_gian", "EMOTIONS", "Tức giận", "https://www.ngonngukyhieuedu.com/tu-ngu/tuc-gian-4213", "Cần Thơ, 2006", listOf(RuleStage("FLAT","LOW","ONE","NONE","Khép bàn tay, ngửa ở ngang bụng."), RuleStage("FLAT","CHEST","ONE","UP","Nâng tay lên ngực."), RuleStage("PINKY","CHEEK","ONE","NONE","Nắm tay, mở ngón út, chạm ngón út lên má."), RuleStage("PINKY","OUT","ONE","OUT","Quẹt tay mạnh ra bên, mặt diễn cảm."))),
        Entry("emotion_camxuc", "EMOTIONS", "Cảm xúc", "https://www.ngonngukyhieuedu.com/tu-ngu/cam-xuc-3821", "TP. Hồ Chí Minh, 2006", listOf(RuleStage("CURVE","CHEEK","ONE","NONE","Hơi cong các ngón, đặt đầu ngón trên má."), RuleStage("FIST","LOW_CHEEK","ONE","DOWN","Chúi nhẹ xuống và nắm tay."))),
        Entry("emotion_so", "EMOTIONS", "Ghê sợ", "https://www.ngonngukyhieuedu.com/tu-ngu/ghe-so-3948", "Bình Dương, 2006", listOf(RuleStage("OPEN","CHEST","STACK","NONE","Xòe hai tay cùng bên ngực, tay phải cao hơn; né người sang trái, nét mặt sợ."))),
        Entry("work_bacsi", "WORK", "Bác sĩ", "https://www.ngonngukyhieuedu.com/tu-ngu/bac-si-1585", "Bình Dương, 2006", listOf(RuleStage("ONE","FOREHEAD","CROSS","NONE","Nắm hai tay, duỗi hai ngón trỏ, bắt chéo hình thập trước trán."))),
        Entry("work_bodoi", "WORK", "Bộ đội", "https://www.ngonngukyhieuedu.com/tu-ngu/bo-doi-724", "Bình Dương, 2006", listOf(RuleStage("TWO","TEMPLE","ONE","NONE","Hai ngón trỏ và giữa duỗi khép, đặt bên thái dương."), RuleStage("TWO","CHEST","ONE","DOWN","Đưa tay xuống bên ngực."))),
        Entry("work_hocsinh", "WORK", "Học sinh", "https://www.ngonngukyhieuedu.com/tu-ngu/hoc-sinh-3168", "Cần Thơ, 2006", listOf(RuleStage("PINCH","FOREHEAD","ONE","NONE","Chụm đầu ngón tay đặt giữa trán."), RuleStage("TWO","ANY","ONE","NONE","Đánh hình chữ H."), RuleStage("FIST","ANY","ONE","NONE","Tiếp tục hình chữ S; tham khảo video nguồn để chỉnh đúng ngón cái."))),
        Entry("work_viet", "WORK", "Viết", "https://www.ngonngukyhieuedu.com/tu-ngu/viet-2997", "Bình Dương, 2006", listOf(RuleStage("PINCH","CHEST","WRITE","NONE","Một tay khép ngửa; tay còn lại chạm ngón cái với trỏ như cầm bút."), RuleStage("PINCH","CHEST","WRITE","SIDE","Di chuyển tay cầm bút hờ trên lòng bàn tay kia."))),
        Entry("work_day", "WORK", "Giảng dạy", "https://www.ngonngukyhieuedu.com/tu-ngu/hoc-sinh-3168", "VSDIC, mục từ cùng chủ đề", listOf(RuleStage("ONE","OUT","ONE","NONE","Nắm tay, dựng ngón trỏ cao hơn vai."), RuleStage("ONE","OUT","ONE","SIDE","Đưa ngón trỏ qua trước mặt."), RuleStage("ONE","OUT","ONE","REVERSE","Đưa ngược lại."))),
        Entry("daily_sleep", "DAILY", "Ngủ", "https://www.eenet.org.uk/resources/docs/ilfe/vietnam/ilfe3-vietnam.pdf#page=58", "Tài liệu giáo dục hòa nhập, tr. 45", listOf(RuleStage("FLAT","CHEEK","CLOSE","NONE","Áp hai lòng bàn tay duỗi vào nhau, đặt bên má, nghiêng đầu."))),
        Entry("daily_drink", "DAILY", "Uống", "https://www.ngonngukyhieuedu.com/tu-ngu/uong-2984", "Bình Dương, 2006", listOf(RuleStage("FIST","MOUTH","ONE","NONE","Nắm bàn tay trước miệng."), RuleStage("FIST","MOUTH","ONE","UP","Hất nhẹ tay lên, đầu hơi ngả ra sau."))),
        Entry("daily_restaurant", "DAILY", "Nhà hàng", "https://www.ngonngukyhieuedu.com/tu-ngu/nha-hang-3638", "VSDIC", listOf(RuleStage("FLAT","CHEST","ROOF","NONE","Hai tay khép, đầu ngón chạm nhau thành mái nhà."), RuleStage("FLAT","CHEST","APART","NONE","Kéo hai tay về hai bên."), RuleStage("FLAT","CHEST","APART","UP","Ngửa hai tay, nâng và đẩy ra trước."))),
        Entry("daily_clean", "DAILY", "Lau nhà", "https://www.ngonngukyhieuedu.com/tu-ngu/lau-nha-2775", "VSDIC", listOf(RuleStage("FIST","CHEST","CLOSE","NONE","Hai tay nắm ngửa, một tay trước tay kia; đẩy ra trước, người hơi khom."), RuleStage("FLAT","CHEST","ROOF","NONE","Khép hai bàn tay, chạm đầu ngón thành mái nhà."), RuleStage("FLAT","CHEST","APART","NONE","Tách tay sang hai bên."))),
        Entry("daily_snack", "DAILY", "Thuốc uống", "https://www.ngonngukyhieuedu.com/tu-ngu/thuoc-uong-4478", "VSDIC", listOf(RuleStage("PINCH","MOUTH","ONE","NONE","Ngón cái chạm đầu ngón trỏ, các ngón khác cong tự nhiên, đặt mép miệng."), RuleStage("PINCH","MOUTH","ONE","SIDE","Lắc tay qua lại."), RuleStage("PINCH","MOUTH","ONE","REVERSE","Lắc trở lại."))),
    )
    val staticRules = mapOf(
        "alpha_e" to listOf(RuleStage("E","ANY","ONE","NONE","Co bốn ngón, ngón cái khép phía dưới.")),
        "alpha_g" to listOf(RuleStage("G","ANY","ONE","NONE","Ngón trỏ và cái hướng ngang; ba ngón gập.")),
        "alpha_h" to listOf(RuleStage("H","ANY","ONE","NONE","Hai ngón trỏ và giữa khép, hướng ngang.")),
        "alpha_i" to listOf(RuleStage("PINKY","ANY","ONE","NONE","Chỉ dựng ngón út.")),
        "alpha_l" to listOf(RuleStage("L","ANY","ONE","NONE","Ngón trỏ và cái tạo góc vuông.")),
        "alpha_o" to listOf(RuleStage("O","ANY","ONE","NONE","Chụm đầu các ngón với ngón cái thành vòng.")),
        "alpha_v" to listOf(RuleStage("V","ANY","ONE","NONE","Duỗi và tách hai ngón trỏ, giữa.")),
        "alpha_y" to listOf(RuleStage("Y","ANY","ONE","NONE","Duỗi ngón cái và ngón út.")),
        "num_1" to listOf(RuleStage("ONE","ANY","ONE","NONE","Duỗi ngón trỏ.")),
        "num_2" to listOf(RuleStage("V","ANY","ONE","NONE","Duỗi và tách hai ngón.")),
        "num_3" to listOf(RuleStage("THREE","ANY","ONE","NONE","Duỗi ngón cái, trỏ và giữa.")),
        "num_4" to listOf(RuleStage("FOUR","ANY","ONE","NONE","Duỗi bốn ngón, khép ngón cái.")),
        "num_5" to listOf(RuleStage("OPEN","ANY","ONE","NONE","Xòe cả năm ngón.")),
    )
    private val legacy = setOf("alpha_a","alpha_b","alpha_c","alpha_d")
    fun entry(id:String)=entries.find { it.id==id }
    fun rules(id:String):List<RuleStage>?=entry(id)?.stages ?: staticRules[id]
    fun supported(id:String)=id in legacy || rules(id)!=null
    fun legacy(id:String)=id in legacy
    fun passed(id:String,score:Int)=supported(id)&&score>=if(legacy(id))75 else 100
    fun lessons():List<SignLesson> = entries.map { e ->
        SignLesson(e.id,e.topic,e.title,e.title,SignDataRepository.getTopicTitle(e.topic),"Cấp 1: Cơ bản","", "", e.stages.mapIndexed { i,s -> SignStep("Động tác ${i+1}",s.hint) })
    }
}
