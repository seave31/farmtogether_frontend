package com.farmtogether.app.feature.community.data

import com.farmtogether.app.feature.community.data.dto.AnswerDto
import com.farmtogether.app.feature.community.data.dto.AuthorDto
import com.farmtogether.app.feature.community.data.dto.CommentDto
import com.farmtogether.app.feature.community.data.dto.QuestionDto
import com.farmtogether.app.feature.community.data.dto.QuestionStatusDto
import com.farmtogether.app.feature.community.data.dto.QuestionSummaryDto
import com.farmtogether.app.feature.community.data.dto.SaveQuestionRequest
import com.farmtogether.app.feature.community.data.dto.VoteDto
import com.farmtogether.app.feature.community.domain.model.Answer
import com.farmtogether.app.feature.community.domain.model.Author
import com.farmtogether.app.feature.community.domain.model.Comment
import com.farmtogether.app.feature.community.domain.model.Question
import com.farmtogether.app.feature.community.domain.model.QuestionInput
import com.farmtogether.app.feature.community.domain.model.QuestionSummary
import com.farmtogether.app.feature.community.domain.model.VoteResult

fun AuthorDto.toDomain(): Author = Author(id, fullName)

fun QuestionSummaryDto.toDomain(): QuestionSummary = QuestionSummary(
    id = id,
    title = title,
    excerpt = excerpt,
    isClosed = status == QuestionStatusDto.CLOSED,
    author = author.toDomain(),
    tags = tags,
    answerCount = answerCount,
    hasAcceptedAnswer = hasAcceptedAnswer,
    score = score,
    createdAt = createdAt,
)

fun QuestionDto.toDomain(): Question = Question(
    id = id,
    title = title,
    body = body,
    isClosed = status == QuestionStatusDto.CLOSED,
    author = author.toDomain(),
    tags = tags,
    score = score,
    myVote = myVote,
    answers = answers.map { it.toDomain() },
    createdAt = createdAt,
)

fun AnswerDto.toDomain(): Answer = Answer(
    id = id,
    body = body,
    isAccepted = isAccepted,
    author = author.toDomain(),
    score = score,
    myVote = myVote,
    comments = comments.map { it.toDomain() },
    createdAt = createdAt,
)

fun CommentDto.toDomain(): Comment = Comment(id, body, author.toDomain(), createdAt)

fun VoteDto.toDomain(): VoteResult = VoteResult(score, myVote)

fun QuestionInput.toRequest(): SaveQuestionRequest = SaveQuestionRequest(title, body, tags)
