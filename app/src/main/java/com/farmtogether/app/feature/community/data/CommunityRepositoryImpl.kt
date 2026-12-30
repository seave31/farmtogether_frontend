package com.farmtogether.app.feature.community.data

import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.core.network.map
import com.farmtogether.app.core.network.safeApiCall
import com.farmtogether.app.feature.community.data.dto.QuestionStatusDto
import com.farmtogether.app.feature.community.data.dto.QuestionStatusRequest
import com.farmtogether.app.feature.community.data.dto.SaveReplyRequest
import com.farmtogether.app.feature.community.data.dto.VoteRequest
import com.farmtogether.app.feature.community.domain.model.Question
import com.farmtogether.app.feature.community.domain.model.QuestionInput
import com.farmtogether.app.feature.community.domain.model.QuestionPage
import com.farmtogether.app.feature.community.domain.model.QuestionQuery
import com.farmtogether.app.feature.community.domain.model.VoteResult
import com.farmtogether.app.feature.community.domain.repository.CommunityRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommunityRepositoryImpl @Inject constructor(
    private val api: CommunityApi,
): CommunityRepository
{
    override suspend fun getQuestions(query: QuestionQuery, cursor: String?, limit: Int): ApiResult<QuestionPage> =
        safeApiCall {
            api.getQuestions(
                text = query.text.trim().ifEmpty { null },
                tag = query.tag,
                authorId = query.authorId,
                status = if(query.onlyOpen) "open" else null,
                cursor = cursor,
                limit = limit,
            )
        }.map { page -> QuestionPage(page.data.map { it.toDomain() }, page.nextCursor) }

    override suspend fun getQuestion(questionId: String): ApiResult<Question> =
        safeApiCall { api.getQuestion(questionId) }.map { it.data.toDomain() }

    override suspend fun createQuestion(input: QuestionInput): ApiResult<Question> =
        safeApiCall { api.createQuestion(input.toRequest()) }.map { it.data.toDomain() }

    override suspend fun updateQuestion(questionId: String, input: QuestionInput): ApiResult<Question> =
        safeApiCall { api.updateQuestion(questionId, input.toRequest()) }.map { it.data.toDomain() }

    override suspend fun setClosed(questionId: String, isClosed: Boolean): ApiResult<Question>
    {
        val status = if(isClosed) QuestionStatusDto.CLOSED else QuestionStatusDto.OPEN
        return safeApiCall { api.updateStatus(questionId, QuestionStatusRequest(status)) }.map { it.data.toDomain() }
    }

    override suspend fun deleteQuestion(questionId: String): ApiResult<Unit> =
        safeApiCall { api.deleteQuestion(questionId) }

    override suspend fun createAnswer(questionId: String, body: String): ApiResult<Unit> =
        safeApiCall { api.createAnswer(questionId, SaveReplyRequest(body)) }.map { }

    override suspend fun updateAnswer(answerId: String, body: String): ApiResult<Unit> =
        safeApiCall { api.updateAnswer(answerId, SaveReplyRequest(body)) }.map { }

    override suspend fun deleteAnswer(answerId: String): ApiResult<Unit> = safeApiCall { api.deleteAnswer(answerId) }

    override suspend fun setAccepted(answerId: String, isAccepted: Boolean): ApiResult<Unit> =
        safeApiCall { if(isAccepted) api.acceptAnswer(answerId) else api.unacceptAnswer(answerId) }.map { }

    override suspend fun createComment(answerId: String, body: String): ApiResult<Unit> =
        safeApiCall { api.createComment(answerId, SaveReplyRequest(body)) }.map { }

    override suspend fun updateComment(commentId: String, body: String): ApiResult<Unit> =
        safeApiCall { api.updateComment(commentId, SaveReplyRequest(body)) }.map { }

    override suspend fun deleteComment(commentId: String): ApiResult<Unit> =
        safeApiCall { api.deleteComment(commentId) }

    override suspend fun voteQuestion(questionId: String, value: Int): ApiResult<VoteResult> =
        safeApiCall { api.voteQuestion(questionId, VoteRequest(value)) }.map { it.data.toDomain() }

    override suspend fun voteAnswer(answerId: String, value: Int): ApiResult<VoteResult> =
        safeApiCall { api.voteAnswer(answerId, VoteRequest(value)) }.map { it.data.toDomain() }

    override suspend fun getTags(): ApiResult<List<String>> =
        safeApiCall { api.getTags() }.map { body -> body.data.map { it.name } }
}
