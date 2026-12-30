package com.farmtogether.app.feature.community.domain.repository

import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.feature.community.domain.model.Question
import com.farmtogether.app.feature.community.domain.model.QuestionInput
import com.farmtogether.app.feature.community.domain.model.QuestionPage
import com.farmtogether.app.feature.community.domain.model.QuestionQuery
import com.farmtogether.app.feature.community.domain.model.VoteResult

/** Questions from all farmers, with their answers, comments and votes. Only the author can change a post. */
interface CommunityRepository
{
    /** Newest first. [cursor] is the one of the page before. */
    suspend fun getQuestions(query: QuestionQuery, cursor: String? = null, limit: Int = 20): ApiResult<QuestionPage>
    suspend fun getQuestion(questionId: String): ApiResult<Question>
    suspend fun createQuestion(input: QuestionInput): ApiResult<Question>

    /** Leaves pictures that were added elsewhere as they are. */
    suspend fun updateQuestion(questionId: String, input: QuestionInput): ApiResult<Question>
    suspend fun setClosed(questionId: String, isClosed: Boolean): ApiResult<Question>

    /** Also deletes its answers and comments. */
    suspend fun deleteQuestion(questionId: String): ApiResult<Unit>

    suspend fun createAnswer(questionId: String, body: String): ApiResult<Unit>
    suspend fun updateAnswer(answerId: String, body: String): ApiResult<Unit>
    suspend fun deleteAnswer(answerId: String): ApiResult<Unit>

    /** Only for the person who asked. A question has at most one accepted answer. */
    suspend fun setAccepted(answerId: String, isAccepted: Boolean): ApiResult<Unit>

    suspend fun createComment(answerId: String, body: String): ApiResult<Unit>
    suspend fun updateComment(commentId: String, body: String): ApiResult<Unit>
    suspend fun deleteComment(commentId: String): ApiResult<Unit>

    /** [value] is 1, -1, or 0 to take the vote back. Nobody can vote on their own posts. */
    suspend fun voteQuestion(questionId: String, value: Int): ApiResult<VoteResult>
    suspend fun voteAnswer(answerId: String, value: Int): ApiResult<VoteResult>

    /** The names of tags, most used first. */
    suspend fun getTags(): ApiResult<List<String>>
}
