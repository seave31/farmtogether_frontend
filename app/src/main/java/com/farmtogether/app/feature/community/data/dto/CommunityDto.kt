package com.farmtogether.app.feature.community.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class QuestionStatusDto
{
    @SerialName("open") OPEN,
    @SerialName("closed") CLOSED,
}

@Serializable
data class AuthorDto(val id: String? = null, val fullName: String)

@Serializable
data class QuestionSummaryDto(
    val id: String,
    val title: String,
    val excerpt: String,
    val status: QuestionStatusDto,
    val author: AuthorDto,
    val tags: List<String>,
    val answerCount: Int,
    val hasAcceptedAnswer: Boolean,
    val score: Int,
    val createdAt: String,
)

@Serializable
data class QuestionDto(
    val id: String,
    val title: String,
    val body: String,
    val status: QuestionStatusDto,
    val author: AuthorDto,
    val tags: List<String>,
    val score: Int,
    val myVote: Int,
    val answers: List<AnswerDto>,
    val createdAt: String,
)

@Serializable
data class AnswerDto(
    val id: String,
    val body: String,
    val isAccepted: Boolean,
    val author: AuthorDto,
    val score: Int,
    val myVote: Int,
    val comments: List<CommentDto>,
    val createdAt: String,
)

@Serializable
data class CommentDto(val id: String, val body: String, val author: AuthorDto, val createdAt: String)

@Serializable
data class VoteDto(val score: Int, val myVote: Int)

@Serializable
data class TagDto(val name: String)
