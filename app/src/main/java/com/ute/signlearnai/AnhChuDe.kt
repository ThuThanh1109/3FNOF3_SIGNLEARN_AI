package com.ute.signlearnai

import android.content.Context
import android.graphics.Color
import android.widget.ImageView

/** Local topic artwork. Illustrations convey the theme, not the actual hand signs. */
object AnhChuDe {
    private data class Art(val resource: Int, val background: String)

    private fun art(id: String): Art = when (id) {
        SignDataRepository.TOPIC_ALPHABET -> Art(R.drawable.topic_alphabet, "#E9EFFF")
        SignDataRepository.TOPIC_NUMBERS -> Art(R.drawable.topic_numbers, "#E1F6EF")
        SignDataRepository.TOPIC_GREETINGS -> Art(R.drawable.topic_greetings, "#FFF0DE")
        SignDataRepository.TOPIC_FAMILY -> Art(R.drawable.topic_family, "#FCEAF1")
        SignDataRepository.TOPIC_EMOTIONS -> Art(R.drawable.topic_emotions, "#FFF3D5")
        SignDataRepository.TOPIC_WORK -> Art(R.drawable.topic_work, "#E5F1FB")
        SignDataRepository.TOPIC_DAILY -> Art(R.drawable.topic_daily, "#E3F7F4")
        SignDataRepository.TOPIC_SENTENCES -> Art(R.drawable.topic_sentences, "#EDE9FC")
        else -> Art(R.drawable.topic_alphabet, "#E9EFFF")
    }

    fun image(context: Context, topicId: String, heightDp: Int = 160): ImageView {
        val selected = art(topicId)
        return GiaoDien.image(context, selected.resource, heightDp).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            background = GiaoDien.shape(context, Color.parseColor(selected.background), 13)
            contentDescription = "Minh họa chủ đề ${SignDataRepository.getTopicTitle(topicId)}"
        }
    }
}
