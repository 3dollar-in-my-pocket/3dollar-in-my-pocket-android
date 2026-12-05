package com.zion830.threedollars.ui.community.poll

import com.threedollar.domain.community.data.PollComment
import com.zion830.threedollars.ui.like.toggledLike

fun PollComment.withToggledLike(): PollComment = copy(current = current.copy(stickers = current.stickers.toggledLike()))

fun List<PollComment>.replaceComment(comment: PollComment): List<PollComment> {
    val commentId = comment.current.comment.commentId
    return map { if (it.current.comment.commentId == commentId) comment else it }
}
