package com.farmtogether.app.feature.community.presentation

import androidx.compose.runtime.getValue
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.feature.auth.domain.model.User
import com.farmtogether.app.feature.auth.domain.repository.AuthRepository
import com.farmtogether.app.feature.community.domain.model.Answer
import com.farmtogether.app.feature.community.domain.model.Author
import com.farmtogether.app.feature.community.domain.model.Comment
import com.farmtogether.app.feature.community.domain.model.Question
import com.farmtogether.app.feature.community.domain.model.QuestionInput
import com.farmtogether.app.feature.community.domain.model.QuestionPage
import com.farmtogether.app.feature.community.domain.model.QuestionQuery
import com.farmtogether.app.feature.community.domain.model.QuestionSummary
import com.farmtogether.app.feature.community.domain.model.VoteResult
import com.farmtogether.app.feature.community.domain.repository.CommunityRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow

val ME = Author("me", "Sok Dara")
val SOKHA = Author("u2", "Sokha")

fun summary(id: String) =
    QuestionSummary(id, "Question $id", "Text", false, SOKHA, listOf("rice"), 0, false, 0, "2026-12-20T03:00:00.000Z")

fun answer(id: String, author: Author = SOKHA) =
    Answer(id, "Answer $id", false, author, 3, 0, listOf(Comment("c-$id", "Thanks", ME, "2026-12-21T04:00:00.000Z")), "2026-12-21T03:00:00.000Z")

fun question(author: Author = SOKHA) = Question(
    "q1", "Yellow leaves", "Why are they yellow?", false, author, listOf("rice", "pests"), 4, 0,
    listOf(answer("a1"), answer("a2", ME)), "2026-12-20T03:00:00.000Z",
)

class FakeCommunityRepository: CommunityRepository
{
    var isOffline = false
    var question = question()

    /** Pages by cursor; null is the first page. */
    var pages = mapOf<String?, QuestionPage>(null to QuestionPage(emptyList(), null))

    /** Every request for a list, and every change, in order. */
    val lists = mutableListOf<Triple<QuestionQuery, String?, Int>>()
    val changes = mutableListOf<Pair<String, Any?>>()

    private fun <T> answer(value: () -> T): ApiResult<T> =
        if(isOffline) ApiResult.NetworkError(IOException()) else ApiResult.Success(value())

    private fun <T> change(name: String, input: Any?, value: () -> T): ApiResult<T> = answer { changes += name to input; value() }

    override suspend fun getQuestions(query: QuestionQuery, cursor: String?, limit: Int): ApiResult<QuestionPage>
    {
        lists += Triple(query, cursor, limit)
        return answer { pages.getValue(cursor) }
    }

    override suspend fun getQuestion(questionId: String) = answer { question }
    override suspend fun createQuestion(input: QuestionInput) = change("ask", input) { question }
    override suspend fun updateQuestion(questionId: String, input: QuestionInput) = change("edit $questionId", input) { question }
    override suspend fun setClosed(questionId: String, isClosed: Boolean) =
        change("close $questionId", isClosed) { question.copy(isClosed = isClosed).also { question = it } }

    override suspend fun deleteQuestion(questionId: String) = change("delete $questionId", null) { }
    override suspend fun createAnswer(questionId: String, body: String) = change("answer $questionId", body) { }
    override suspend fun updateAnswer(answerId: String, body: String) = change("edit answer $answerId", body) { }
    override suspend fun deleteAnswer(answerId: String) = change("delete answer $answerId", null) { }
    override suspend fun setAccepted(answerId: String, isAccepted: Boolean) = change("accept $answerId", isAccepted) {
        question = question.copy(answers = question.answers.map { it.copy(isAccepted = isAccepted && it.id == answerId) })
    }

    override suspend fun createComment(answerId: String, body: String) = change("comment $answerId", body) { }
    override suspend fun updateComment(commentId: String, body: String) = change("edit comment $commentId", body) { }
    override suspend fun deleteComment(commentId: String) = change("delete comment $commentId", null) { }
    override suspend fun voteQuestion(questionId: String, value: Int) = change("vote $questionId", value) { VoteResult(4 + value, value) }
    override suspend fun voteAnswer(answerId: String, value: Int) = change("vote $answerId", value) { VoteResult(3 + value, value) }
    override suspend fun getTags() = answer { listOf("rice", "chicken") }
}

/** Somebody who is signed in, but whose profile is only known after it was loaded. */
class FakeUser: AuthRepository
{
    override val currentUser = MutableStateFlow<User?>(null)

    override suspend fun refreshUser(): ApiResult<User>
    {
        val user = User("me", "Sok Dara", "+85512345678")
        currentUser.value = user
        return ApiResult.Success(user)
    }

    override suspend fun login(phone: String, password: String) = error("Not used")
    override suspend fun register(fullName: String, phone: String, password: String, email: String?, language: String) = error("Not used")
    override suspend fun logout() = error("Not used")
}
