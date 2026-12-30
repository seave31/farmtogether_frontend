package com.farmtogether.app.feature.community.data.dto

import kotlinx.serialization.Serializable

/** Body of POST and PATCH questions. Pictures are left out, so that PATCH keeps them. */
@Serializable
data class SaveQuestionRequest(val title: String, val body: String, val tags: List<String>)

@Serializable
data class QuestionStatusRequest(val status: QuestionStatusDto)

/** Body of POST and PATCH answers and comments. */
@Serializable
data class SaveReplyRequest(val body: String)

@Serializable
data class VoteRequest(val value: Int)
