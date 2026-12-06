package com.threedollar.domain.community.data

data class UserPollItem(
    val polls: List<Poll>,
    val cursor: Cursor
) {
    data class Poll(
        val category: Category,
        val content: Content,
        val createdAt: String,
        val options: List<Option>,
        val period: Period,
        val pollId: String,
        val updatedAt: String
    ) {
        data class Category(
            val categoryId: String,
            val title: String
        )

        data class Content(
            val title: String
        )

        data class Option(
            val choice: Choice,
            val name: String,
            val optionId: String
        ) {
            data class Choice(
                val count: Int,
                val ratio: Int,
                val selectedByMe: Boolean
            )
        }

        data class Period(
            val endDateTime: String,
            val startDateTime: String
        )
    }
}