package com.threedollar.network.data.poll.response


import com.google.gson.annotations.SerializedName

data class GetPollCommentListResponse(
    @SerializedName("contents")
    var contents: List<Content>? = null,
    @SerializedName("cursor")
    var cursor: Cursor? = null
) {
    data class Content(
        @SerializedName("current")
        var current: Current? = null
    ) {
        data class Current(
            @SerializedName("comment")
            var comment: Comment? = null,
            @SerializedName("commentReport")
            var commentReport: CommentReport? = null,
            @SerializedName("commentWriter")
            var commentWriter: CommentWriter? = null,
            @SerializedName("poll")
            var poll: Poll? = null,
            @SerializedName("stickers")
            var stickers: List<Sticker?>? = null
        ) {
            data class Sticker(
                @SerializedName("stickerId")
                var stickerId: String? = null,
                @SerializedName("emoji")
                var emoji: String? = null,
                @SerializedName("count")
                var count: Int? = null,
                @SerializedName("reactedByMe")
                var reactedByMe: Boolean? = null
            )

            data class Comment(
                @SerializedName("commentId")
                var commentId: String? = null,
                @SerializedName("content")
                var content: String? = null,
                @SerializedName("createdAt")
                var createdAt: String? = null,
                @SerializedName("isOwner")
                var isOwner: Boolean? = null,
                @SerializedName("status")
                var status: String? = null,
                @SerializedName("updatedAt")
                var updatedAt: String? = null
            )

            data class CommentReport(
                @SerializedName("reportedByMe")
                var reportedByMe: Boolean? = null
            )

            data class CommentWriter(
                @SerializedName("medal")
                var medal: Medal? = null,
                @SerializedName("name")
                var name: String? = null,
                @SerializedName("socialType")
                var socialType: String? = null,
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

            data class Poll(
                @SerializedName("isWriter")
                var isWriter: Boolean? = null,
                @SerializedName("selectedOptions")
                var selectedOptions: List<SelectedOption?>? = null
            ) {
                data class SelectedOption(
                    @SerializedName("name")
                    var name: String? = null,
                    @SerializedName("optionId")
                    var optionId: String? = null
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