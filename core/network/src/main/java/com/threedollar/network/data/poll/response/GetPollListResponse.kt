package com.threedollar.network.data.poll.response


import com.google.gson.annotations.SerializedName

data class GetPollListResponse(
    @SerializedName("contents")
    var contents: List<Content>? = null,
    @SerializedName("cursor")
    var cursor: Cursor? = null
) {
    data class Content(
        @SerializedName("meta")
        var meta: Meta? = null,
        @SerializedName("poll")
        var poll: Poll? = null,
        @SerializedName("pollWriter")
        var pollWriter: PollWriter? = null
    ) {
        data class Meta(
            @SerializedName("totalCommentsCount")
            var totalCommentsCount: Int? = null,
            @SerializedName("totalParticipantsCount")
            var totalParticipantsCount: Int? = null
        )

        data class Poll(
            @SerializedName("category")
            var category: Category? = null,
            @SerializedName("content")
            var content: Content? = null,
            @SerializedName("createdAt")
            var createdAt: String? = null,
            @SerializedName("isOwner")
            var isOwner: Boolean? = null,
            @SerializedName("options")
            var options: List<Option?>? = null,
            @SerializedName("period")
            var period: Period? = null,
            @SerializedName("pollId")
            var pollId: String? = null,
            @SerializedName("updatedAt")
            var updatedAt: String? = null
        ) {
            data class Category(
                @SerializedName("categoryId")
                var categoryId: String? = null,
                @SerializedName("content")
                var content: String? = null,
                @SerializedName("title")
                var title: String? = null
            )

            data class Content(
                @SerializedName("title")
                var title: String? = null
            )

            data class Option(
                @SerializedName("choice")
                var choice: Choice? = null,
                @SerializedName("name")
                var name: String? = null,
                @SerializedName("optionId")
                var optionId: String? = null
            ) {
                data class Choice(
                    @SerializedName("count")
                    var count: Int? = null,
                    @SerializedName("ratio")
                    var ratio: Double? = null,
                    @SerializedName("selectedByMe")
                    var selectedByMe: Boolean? = null
                )
            }

            data class Period(
                @SerializedName("endDateTime")
                var endDateTime: String? = null,
                @SerializedName("startDateTime")
                var startDateTime: String? = null
            )
        }

        data class PollWriter(
            @SerializedName("createdAt")
            var createdAt: String? = null,
            @SerializedName("marketingConsent")
            var marketingConsent: String? = null,
            @SerializedName("medal")
            var medal: Medal? = null,
            @SerializedName("medalsCount")
            var medalsCount: Int? = null,
            @SerializedName("name")
            var name: String? = null,
            @SerializedName("socialType")
            var socialType: String? = null,
            @SerializedName("updatedAt")
            var updatedAt: String? = null,
            @SerializedName("userId")
            var userId: Int? = null
        ) {
            data class Medal(
                @SerializedName("acquisition")
                var acquisition: Acquisition? = null,
                @SerializedName("createdAt")
                var createdAt: String? = null,
                @SerializedName("disableIconUrl")
                var disableIconUrl: String? = null,
                @SerializedName("iconUrl")
                var iconUrl: String? = null,
                @SerializedName("introduction")
                var introduction: String? = null,
                @SerializedName("medalId")
                var medalId: Int? = null,
                @SerializedName("name")
                var name: String? = null,
                @SerializedName("updatedAt")
                var updatedAt: String? = null
            ) {
                data class Acquisition(
                    @SerializedName("description")
                    var description: String? = null
                )
            }
        }
    }

    data class Cursor(
        @SerializedName("hasMore")
        var hasMore: Boolean? = null,
        @SerializedName("nextCursor")
        var nextCursor: String? = null
    )
}
