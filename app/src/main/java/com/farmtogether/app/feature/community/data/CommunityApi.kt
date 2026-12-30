package com.farmtogether.app.feature.community.data

import com.farmtogether.app.core.network.ApiResponse
import com.farmtogether.app.core.network.PagedResponse
import com.farmtogether.app.feature.community.data.dto.AnswerDto
import com.farmtogether.app.feature.community.data.dto.CommentDto
import com.farmtogether.app.feature.community.data.dto.QuestionDto
import com.farmtogether.app.feature.community.data.dto.QuestionStatusRequest
import com.farmtogether.app.feature.community.data.dto.QuestionSummaryDto
import com.farmtogether.app.feature.community.data.dto.SaveQuestionRequest
import com.farmtogether.app.feature.community.data.dto.SaveReplyRequest
import com.farmtogether.app.feature.community.data.dto.TagDto
import com.farmtogether.app.feature.community.data.dto.VoteDto
import com.farmtogether.app.feature.community.data.dto.VoteRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Question, answer, comment, vote and tag endpoints. Paths are relative to the base URL in NetworkModule (…/api/v1/). */
interface CommunityApi
{
    @GET("questions")
    suspend fun getQuestions(
        @Query("q") text: String?,
        @Query("tag") tag: String?,
        @Query("authorId") authorId: String?,
        @Query("status") status: String?,
        @Query("cursor") cursor: String?,
        @Query("limit") limit: Int,
    ): Response<PagedResponse<QuestionSummaryDto>>

    @GET("questions/{questionId}")
    suspend fun getQuestion(@Path("questionId") questionId: String): Response<ApiResponse<QuestionDto>>

    @POST("questions")
    suspend fun createQuestion(@Body body: SaveQuestionRequest): Response<ApiResponse<QuestionDto>>

    @PATCH("questions/{questionId}")
    suspend fun updateQuestion(
        @Path("questionId") questionId: String, @Body body: SaveQuestionRequest,
    ): Response<ApiResponse<QuestionDto>>

    @PATCH("questions/{questionId}")
    suspend fun updateStatus(
        @Path("questionId") questionId: String, @Body body: QuestionStatusRequest,
    ): Response<ApiResponse<QuestionDto>>

    @DELETE("questions/{questionId}")
    suspend fun deleteQuestion(@Path("questionId") questionId: String): Response<Unit>

    @PUT("questions/{questionId}/vote")
    suspend fun voteQuestion(
        @Path("questionId") questionId: String, @Body body: VoteRequest,
    ): Response<ApiResponse<VoteDto>>

    @POST("questions/{questionId}/answers")
    suspend fun createAnswer(
        @Path("questionId") questionId: String, @Body body: SaveReplyRequest,
    ): Response<ApiResponse<AnswerDto>>

    @PATCH("answers/{answerId}")
    suspend fun updateAnswer(
        @Path("answerId") answerId: String, @Body body: SaveReplyRequest,
    ): Response<ApiResponse<AnswerDto>>

    @DELETE("answers/{answerId}")
    suspend fun deleteAnswer(@Path("answerId") answerId: String): Response<Unit>

    @POST("answers/{answerId}/accept")
    suspend fun acceptAnswer(@Path("answerId") answerId: String): Response<ApiResponse<AnswerDto>>

    @DELETE("answers/{answerId}/accept")
    suspend fun unacceptAnswer(@Path("answerId") answerId: String): Response<ApiResponse<AnswerDto>>

    @PUT("answers/{answerId}/vote")
    suspend fun voteAnswer(
        @Path("answerId") answerId: String, @Body body: VoteRequest,
    ): Response<ApiResponse<VoteDto>>

    @POST("answers/{answerId}/comments")
    suspend fun createComment(
        @Path("answerId") answerId: String, @Body body: SaveReplyRequest,
    ): Response<ApiResponse<CommentDto>>

    @PATCH("comments/{commentId}")
    suspend fun updateComment(
        @Path("commentId") commentId: String, @Body body: SaveReplyRequest,
    ): Response<ApiResponse<CommentDto>>

    @DELETE("comments/{commentId}")
    suspend fun deleteComment(@Path("commentId") commentId: String): Response<Unit>

    @GET("tags")
    suspend fun getTags(): Response<ApiResponse<List<TagDto>>>
}
