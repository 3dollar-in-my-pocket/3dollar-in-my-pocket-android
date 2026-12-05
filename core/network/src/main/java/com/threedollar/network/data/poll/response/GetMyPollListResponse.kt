package com.threedollar.network.data.poll.response


import com.google.gson.annotations.SerializedName

data class GetMyPollListResponse(
    @SerializedName("meta")
    var meta: Meta? = null,
    @SerializedName("polls")
    var polls: Polls? = null
) {
    data class Meta(
        @SerializedName("totalParticipantsCount")
        var totalParticipantsCount: Int? = null
    )

    data class Polls(
        @SerializedName("contents")
        var contents: List<Content>? = null,
        @SerializedName("cursor")
        var cursor: Cursor? = null
    ) {
        data class Content(
            @SerializedName("poll")
            var poll: Poll = Poll()
        ) {
            data class Poll(
                @SerializedName("category")
                var category: Category? = null,
                @SerializedName("content")
                var content: ContentDetail? = null,
                @SerializedName("createdAt")
                var createdAt: String? = null,
                @SerializedName("updatedAt")
                var updatedAt: String? = null,
                @SerializedName("period")
                var period: Period? = null,
                @SerializedName("options")
                var options: List<Option>? = null,
                @SerializedName("isOwner")
                var isOwner: Boolean? = null,
                @SerializedName("pollId")
                var pollId: String? = null
            ) {
                data class Category(
                    @SerializedName("categoryId")
                    var categoryId: String? = null,
                    @SerializedName("title")
                    var title: String? = null,
                    @SerializedName("content")
                    var content: String? = null
                )

                data class ContentDetail(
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
        }

        data class Cursor(
            @SerializedName("hasMore")
            var hasMore: Boolean? = null,
            @SerializedName("nextCursor")
            var nextCursor: String? = null
        )
    }
}