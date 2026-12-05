package com.threedollar.domain.community.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class PollItem(
    val meta: Meta,
    val poll: Poll,
    val pollWriter: PollWriter
) : Parcelable {

    @Parcelize
    data class Meta(
        val totalCommentsCount: Int,
        val totalParticipantsCount: Int
    ) : Parcelable

    @Parcelize
    data class Poll(
        val category: Category,
        val content: Content,
        val createdAt: String,
        val isOwner: Boolean,
        val options: List<Option>,
        val period: Period,
        val pollId: String,
        val updatedAt: String
    ) : Parcelable {
        @Parcelize
        data class Category(
            val categoryId: String,
            val content: String,
            val title: String
        ) : Parcelable

        @Parcelize
        data class Content(
            val title: String
        ) : Parcelable

        @Parcelize
        data class Option(
            val choice: Choice,
            val name: String,
            val optionId: String
        ) : Parcelable {
            @Parcelize
            data class Choice(
                val count: Int,
                val ratio: Double,
                val selectedByMe: Boolean
            ) : Parcelable
        }

        @Parcelize
        data class Period(
            val endDateTime: String,
            val startDateTime: String
        ) : Parcelable
    }

    @Parcelize
    data class PollWriter(
        val createdAt: String,
        val medal: Medal,
        val medalsCount: Int,
        val name: String,
        val socialType: String,
        val updatedAt: String,
        val userId: Int
    ) : Parcelable {
        @Parcelize
        data class Medal(
            val acquisition: Acquisition,
            val createdAt: String,
            val disableIconUrl: String,
            val iconUrl: String,
            val introduction: String,
            val medalId: Int,
            val name: String,
            val updatedAt: String
        ) : Parcelable {
            @Parcelize
            data class Acquisition(
                val description: String
            ) : Parcelable
        }
    }
}