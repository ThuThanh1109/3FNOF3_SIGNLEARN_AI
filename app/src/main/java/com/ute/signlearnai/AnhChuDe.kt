package com.ute.signlearnai

import android.widget.ImageView

/** Local topic artwork. Illustrations convey the theme, not the actual hand signs. */
object AnhChuDe {
    private data class Art(val resource: Int, val background: Int)

    private fun art(id: String): Art =
        when (id) {
            SignDataRepository.TOPIC_ALPHABET ->
                Art(R.drawable.topic_alphabet, R.drawable.bg_e9efff_13)
            SignDataRepository.TOPIC_NUMBERS ->
                Art(R.drawable.topic_numbers, R.drawable.bg_e1f6ef_13)
            SignDataRepository.TOPIC_GREETINGS ->
                Art(R.drawable.topic_greetings, R.drawable.bg_fff0de_13)
            SignDataRepository.TOPIC_FAMILY -> Art(R.drawable.topic_family, R.drawable.bg_fceaf1_13)
            SignDataRepository.TOPIC_EMOTIONS ->
                Art(R.drawable.topic_emotions, R.drawable.bg_fff3d5_13)
            SignDataRepository.TOPIC_WORK -> Art(R.drawable.topic_work, R.drawable.bg_e5f1fb_13)
            SignDataRepository.TOPIC_DAILY -> Art(R.drawable.topic_daily, R.drawable.bg_e3f7f4_13)
            SignDataRepository.TOPIC_SENTENCES ->
                Art(R.drawable.topic_sentences, R.drawable.bg_ede9fc_13)
            else -> Art(R.drawable.topic_alphabet, R.drawable.bg_e9efff_13)
        }

    fun bind(image: ImageView, topicId: String) {
        val selected = art(topicId)
        image.apply {
            setImageResource(selected.resource)
            scaleType = ImageView.ScaleType.FIT_CENTER
            setBackgroundResource(selected.background)
            clipToOutline = true
            contentDescription = "Minh họa chủ đề ${SignDataRepository.getTopicTitle(topicId)}"
        }
    }
}
