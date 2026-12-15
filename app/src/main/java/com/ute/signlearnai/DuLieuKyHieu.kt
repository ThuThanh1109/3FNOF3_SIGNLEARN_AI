package com.ute.signlearnai

data class SignStep(
    val title: String,
    val description: String
)

data class SignLesson(
    val id: String,
    val topicId: String,
    val title: String,
    val cardLabel: String,
    val topicTitle: String,
    val levelLabel: String,
    val videoResName: String,
    val durationText: String,
    val steps: List<SignStep>
)

object SignDataRepository {

    const val TOPIC_ALPHABET = "ALPHABET"
    const val TOPIC_NUMBERS = "NUMBERS"
    const val TOPIC_GREETINGS = "GREETINGS"
    const val TOPIC_FAMILY = "FAMILY"
    const val TOPIC_EMOTIONS = "EMOTIONS"
    const val TOPIC_WORK = "WORK"
    const val TOPIC_SENTENCES = "SENTENCES"
    const val TOPIC_DAILY = "DAILY"

    private val baseLessons = listOf(
        // === 1. BẢNG CHỮ CÁI ===
        SignLesson(
            id = "alpha_a",
            topicId = TOPIC_ALPHABET,
            title = "Ký hiệu chữ A",
            cardLabel = "A",
            topicTitle = "Bảng chữ cái",
            levelLabel = "Cấp 1: Cơ bản",
            videoResName = "sign_a",
            durationText = "00:06",
            steps = listOf(
                SignStep("Nắm bàn tay", "Gập bốn ngón tay vào lòng bàn tay."),
                SignStep("Đặt ngón cái", "Để ngón cái thẳng, sát cạnh ngón trỏ.")
            )
        ),
        SignLesson(
            id = "alpha_b",
            topicId = TOPIC_ALPHABET,
            title = "Ký hiệu chữ B",
            cardLabel = "B",
            topicTitle = "Bảng chữ cái",
            levelLabel = "Cấp 1: Cơ bản",
            videoResName = "sign_b",
            durationText = "00:05",
            steps = listOf(
                SignStep("Duỗi bốn ngón tay", "Mở thẳng và khép sát bốn ngón trỏ, giữa, áp út, út hướng lên trên."),
                SignStep("Gập ngón cái", "Đặt ngón cái khép ngang qua lòng bàn tay.")
            )
        ),
        SignLesson(
            id = "alpha_c",
            topicId = TOPIC_ALPHABET,
            title = "Ký hiệu chữ C",
            cardLabel = "C",
            topicTitle = "Bảng chữ cái",
            levelLabel = "Cấp 1: Cơ bản",
            videoResName = "sign_c",
            durationText = "00:05",
            steps = listOf(
                SignStep("Cong bàn tay", "Khép bốn ngón tay và uốn cong nhẹ tạo thành hình vòng cung."),
                SignStep("Tạo hình chữ C", "Cong ngón cái đối diện để mở khoảng hở giống chữ C.")
            )
        ),
        SignLesson(
            id = "alpha_d",
            topicId = TOPIC_ALPHABET,
            title = "Ký hiệu chữ D",
            cardLabel = "D",
            topicTitle = "Bảng chữ cái",
            levelLabel = "Cấp 1: Cơ bản",
            videoResName = "sign_d",
            durationText = "00:05",
            steps = listOf(
                SignStep("Dựng ngón trỏ", "Giơ thẳng ngón trỏ hướng thẳng lên trên."),
                SignStep("Chạm đầu ngón", "Chụm ba ngón còn lại chạm vào đầu ngón cái tạo vòng tròn nhỏ.")
            )
        ),
        SignLesson(
            id = "alpha_e",
            topicId = TOPIC_ALPHABET,
            title = "Ký hiệu chữ E",
            cardLabel = "E",
            topicTitle = "Bảng chữ cái",
            levelLabel = "Cấp 1: Cơ bản",
            videoResName = "sign_e",
            durationText = "00:05",
            steps = listOf(
                SignStep("Co bốn ngón tay", "Co cong bốn đầu ngón tay xuống chạm nhẹ phần trên lòng bàn tay."),
                SignStep("Khép ngón cái", "Đặt ngón cái nằm ngang phía dưới bốn đầu ngón tay.")
            )
        ),
        SignLesson(
            id = "alpha_g",
            topicId = TOPIC_ALPHABET,
            title = "Ký hiệu chữ G",
            cardLabel = "G",
            topicTitle = "Bảng chữ cái",
            levelLabel = "Cấp 1: Cơ bản",
            videoResName = "sign_g",
            durationText = "00:06",
            steps = listOf(
                SignStep("Hướng ngón trỏ ngang", "Duỗi ngón trỏ chỉ sang ngang, hướng lòng bàn tay vào trong."),
                SignStep("Đặt ngón cái song song", "Giơ ngón cái song song phía trên ngón trỏ, ba ngón còn lại gập vào.")
            )
        ),
        SignLesson(
            id = "alpha_h",
            topicId = TOPIC_ALPHABET,
            title = "Ký hiệu chữ H",
            cardLabel = "H",
            topicTitle = "Bảng chữ cái",
            levelLabel = "Cấp 1: Cơ bản",
            videoResName = "sign_h",
            durationText = "00:06",
            steps = listOf(
                SignStep("Duỗi hai ngón tay", "Khép sát ngón trỏ và ngón giữa duỗi thẳng chỉ sang ngang."),
                SignStep("Gập các ngón còn lại", "Gập ngón áp út, ngón út và áp ngón cái giữ cố định.")
            )
        ),
        SignLesson(
            id = "alpha_i",
            topicId = TOPIC_ALPHABET,
            title = "Ký hiệu chữ I",
            cardLabel = "I",
            topicTitle = "Bảng chữ cái",
            levelLabel = "Cấp 1: Cơ bản",
            videoResName = "sign_i",
            durationText = "00:05",
            steps = listOf(
                SignStep("Giơ ngón út", "Dựng thẳng ngón út hướng lên trên."),
                SignStep("Nắm các ngón còn lại", "Gập ba ngón giữa vào lòng bàn tay, ngón cái giữ ngang bên ngoài.")
            )
        ),
        SignLesson(
            id = "alpha_l",
            topicId = TOPIC_ALPHABET,
            title = "Ký hiệu chữ L",
            cardLabel = "L",
            topicTitle = "Bảng chữ cái",
            levelLabel = "Cấp 1: Cơ bản",
            videoResName = "sign_l",
            durationText = "00:05",
            steps = listOf(
                SignStep("Tạo góc vuông", "Dựng thẳng ngón trỏ lên và mở ngang ngón cái tạo thành hình chữ L."),
                SignStep("Gập ba ngón", "Gập gọn ba ngón còn lại vào lòng bàn tay.")
            )
        ),
        SignLesson(
            id = "alpha_o",
            topicId = TOPIC_ALPHABET,
            title = "Ký hiệu chữ O",
            cardLabel = "O",
            topicTitle = "Bảng chữ cái",
            levelLabel = "Cấp 1: Cơ bản",
            videoResName = "sign_o",
            durationText = "00:05",
            steps = listOf(
                SignStep("Chụm các đầu ngón", "Uốn cong cả bốn ngón tay lại với nhau."),
                SignStep("Khép vòng tròn", "Chạm đầu ngón cái vào đầu bốn ngón tạo hình chữ O khép kín.")
            )
        ),
        SignLesson(
            id = "alpha_v",
            topicId = TOPIC_ALPHABET,
            title = "Ký hiệu chữ V",
            cardLabel = "V",
            topicTitle = "Bảng chữ cái",
            levelLabel = "Cấp 1: Cơ bản",
            videoResName = "sign_v",
            durationText = "00:05",
            steps = listOf(
                SignStep("Tách hai ngón", "Giơ ngón trỏ và ngón giữa mở rộng thành chữ V."),
                SignStep("Gập phần còn lại", "Gập hai ngón cuối vào lòng bàn tay, ngón cái đặt giữ bên trên.")
            )
        ),
        SignLesson(
            id = "alpha_y",
            topicId = TOPIC_ALPHABET,
            title = "Ký hiệu chữ Y",
            cardLabel = "Y",
            topicTitle = "Bảng chữ cái",
            levelLabel = "Cấp 1: Cơ bản",
            videoResName = "sign_y",
            durationText = "00:05",
            steps = listOf(
                SignStep("Mở ngón cái và út", "Duỗi đồng thời ngón cái và ngón út hướng ra hai phía."),
                SignStep("Gập ba ngón giữa", "Gập ba ngón trỏ, giữa, áp út vào sát lòng bàn tay.")
            )
        ),

        // === 2. SỐ ĐẾM ===
        SignLesson(
            id = "num_1",
            topicId = TOPIC_NUMBERS,
            title = "Số 1",
            cardLabel = "1",
            topicTitle = "Số đếm",
            levelLabel = "Cấp 1: Cơ bản",
            videoResName = "sign_num_1",
            durationText = "00:04",
            steps = listOf(
                SignStep("Dựng ngón trỏ", "Giơ thẳng ngón trỏ lên trên, hướng lòng bàn tay về phía trước."),
                SignStep("Giữ cố định", "Gập các ngón còn lại và đặt ngón cái giữ gọn phía trước.")
            )
        ),
        SignLesson(
            id = "num_2",
            topicId = TOPIC_NUMBERS,
            title = "Số 2",
            cardLabel = "2",
            topicTitle = "Số đếm",
            levelLabel = "Cấp 1: Cơ bản",
            videoResName = "sign_num_2",
            durationText = "00:04",
            steps = listOf(
                SignStep("Mở hai ngón", "Giơ ngón trỏ và ngón giữa tách nhẹ hình chữ V."),
                SignStep("Gập các ngón khác", "Gập hai ngón cuối cùng ngón cái vào lòng bàn tay.")
            )
        ),
        SignLesson(
            id = "num_3",
            topicId = TOPIC_NUMBERS,
            title = "Số 3",
            cardLabel = "3",
            topicTitle = "Số đếm",
            levelLabel = "Cấp 1: Cơ bản",
            videoResName = "sign_num_3",
            durationText = "00:04",
            steps = listOf(
                SignStep("Giơ ba ngón", "Mở thẳng ngón cái, ngón trỏ và ngón giữa."),
                SignStep("Gập hai ngón cuối", "Gập ngón áp út và ngón út sát vào lòng bàn tay.")
            )
        ),
        SignLesson(
            id = "num_4",
            topicId = TOPIC_NUMBERS,
            title = "Số 4",
            cardLabel = "4",
            topicTitle = "Số đếm",
            levelLabel = "Cấp 1: Cơ bản",
            videoResName = "sign_num_4",
            durationText = "00:04",
            steps = listOf(
                SignStep("Giơ bốn ngón", "Mở thẳng và tách nhẹ bốn ngón trỏ, giữa, áp út, út."),
                SignStep("Gập ngón cái", "Đặt ngón cái khép vào giữa lòng bàn tay.")
            )
        ),
        SignLesson(
            id = "num_5",
            topicId = TOPIC_NUMBERS,
            title = "Số 5",
            cardLabel = "5",
            topicTitle = "Số đếm",
            levelLabel = "Cấp 1: Cơ bản",
            videoResName = "sign_num_5",
            durationText = "00:04",
            steps = listOf(
                SignStep("Xòe cả bàn tay", "Duỗi thẳng và mở đều cả năm ngón tay."),
                SignStep("Hướng lòng bàn tay", "Giữ tay ổn định ngang tầm vai, lòng bàn tay hướng ra ngoài.")
            )
        ),

        // === 3. CHÀO HỎI & GIAO TIẾP ===
        SignLesson(
            id = "greet_hello",
            topicId = TOPIC_GREETINGS,
            title = "Xin chào",
            cardLabel = "Xin chào",
            topicTitle = "Chào hỏi cơ bản",
            levelLabel = "Cấp 1: Cơ bản",
            videoResName = "sign_hello",
            durationText = "00:05",
            steps = listOf(
                SignStep("Đặt tay ngang trán", "Khép bốn ngón tay thẳng, đưa cạnh ngón trỏ chạm nhẹ vùng thái dương."),
                SignStep("Đưa tay ra ngoài", "Vẫy dứt khoát bàn tay hướng ra phía trước kèm nụ cười.")
            )
        ),
        SignLesson(
            id = "greet_thanks",
            topicId = TOPIC_GREETINGS,
            title = "Cảm ơn",
            cardLabel = "Cảm ơn",
            topicTitle = "Chào hỏi cơ bản",
            levelLabel = "Cấp 1: Cơ bản",
            videoResName = "sign_thanks",
            durationText = "00:05",
            steps = listOf(
                SignStep("Chạm cằm", "Khép các ngón tay thẳng, chạm nhẹ đầu ngón tay vào cằm."),
                SignStep("Hạ tay về trước", "Di chuyển bàn tay nhẹ nhàng hướng ra phía trước và hơi xuống dưới.")
            )
        ),
        SignLesson(
            id = "greet_sorry",
            topicId = TOPIC_GREETINGS,
            title = "Xin lỗi",
            cardLabel = "Xin lỗi",
            topicTitle = "Chào hỏi cơ bản",
            levelLabel = "Cấp 1: Cơ bản",
            videoResName = "sign_sorry",
            durationText = "00:05",
            steps = listOf(
                SignStep("Nắm bàn tay", "Nắm tay giống chữ A và đặt lên trước ngực."),
                SignStep("Xoay vòng tròn", "Xoay nhẹ nắm tay theo vòng tròn trên ngực kết hợp biểu cảm chân thành.")
            )
        ),

        // === 4. CÂU GIAO TIẾP (TAB LUYỆN CÂU) ===
        SignLesson(
            id = "sent_intro",
            topicId = TOPIC_SENTENCES,
            title = "Xin chào, tôi tên là...",
            cardLabel = "Giới thiệu tên",
            topicTitle = "Luyện câu giao tiếp",
            levelLabel = "Cấp 1: Cơ bản",
            videoResName = "sign_sent_intro",
            durationText = "00:08",
            steps = listOf(
                SignStep("Ký hiệu Xin chào", "Thực hiện động tác chào đưa tay từ thái dương ra trước."),
                SignStep("Chỉ bản thân + Tên", "Đặt ngón trỏ chạm ngực (Tôi) rồi ghép ký hiệu chỉ tên và đánh vần tên bạn.")
            )
        ),
        SignLesson(
            id = "sent_thanks",
            topicId = TOPIC_SENTENCES,
            title = "Cảm ơn bạn rất nhiều",
            cardLabel = "Cảm ơn bạn",
            topicTitle = "Luyện câu giao tiếp",
            levelLabel = "Cấp 1: Cơ bản",
            videoResName = "sign_sent_thanks",
            durationText = "00:07",
            steps = listOf(
                SignStep("Ký hiệu Cảm ơn", "Đưa đầu ngón tay từ cằm hướng thẳng về phía người đối diện."),
                SignStep("Chỉ người đối diện", "Hướng ngón trỏ nhẹ về người nghe và gật đầu thân thiện.")
            )
        )
    )

    private val catalogLessons by lazy {
        val additions = V8Catalog.lessons()
        baseLessons.filterNot { old -> additions.any { it.id == old.id } } + additions
    }

    fun getTopicTitle(topicId: String): String = when (topicId) {
        TOPIC_ALPHABET -> "Bảng chữ cái"
        TOPIC_NUMBERS -> "Số đếm"
        TOPIC_GREETINGS -> "Chào hỏi cơ bản"
        TOPIC_FAMILY -> "Gia đình & Bạn bè"
        TOPIC_EMOTIONS -> "Cảm xúc & Hoạt động"
        TOPIC_WORK -> "Công việc & Học tập"
        TOPIC_SENTENCES -> "Luyện câu giao tiếp"
        TOPIC_DAILY -> "Đời sống"
        else -> "Danh sách bài học"
    }

    fun getLessonsByTopic(topicId: String): List<SignLesson> {
        val list = catalogLessons.filter { it.topicId == topicId }
        return list
    }

    fun getAllLessons(): List<SignLesson> = catalogLessons

    fun getLessonById(lessonId: String): SignLesson {
        return catalogLessons.find { it.id == lessonId } ?: catalogLessons.first()
    }
}