package com.threedollar.domain.community.data

import com.threedollar.domain.home.data.store.StickerModel

data class PollComment(
    val current: Current
) {
    data class Current(
        val comment: Comment,
        val commentReport: CommentReport,
        val commentWriter: CommentWriter,
        val poll: Poll,
        val stickers: List<StickerModel> = emptyList(),
    ) {
        data class Comment(
            val commentId: String,
            val content: String,
            val createdAt: String,
            val isOwner: Boolean,
            val status: String,
            val updatedAt: String
        )

        data class CommentReport(
            val reportedByMe: Boolean
        )

        data class CommentWriter(
            val medal: Medal,
            val name: String,
            val socialType: String,
            val userId: Int
        ) {
            data class Medal(
                val acquisition: Acquisition,
                val createdAt: String,
                val disableIconUrl: String,
                val iconUrl: String,
                val introduction: String,
                val medalId: Int,
                val name: String,
                val updatedAt: String
            ) {
                data class Acquisition(
                    val description: String
                )
            }
        }

        data class Poll(
            val isWriter: Boolean,
            val selectedOptions: List<SelectedOption>
        ) {
            data class SelectedOption(
                val name: String,
                val optionId: String
            )
        }
    }
}