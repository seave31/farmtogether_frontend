package com.farmtogether.app.feature.community.data

import com.farmtogether.app.core.di.ApiModule
import com.farmtogether.app.core.di.NetworkModule
import com.farmtogether.app.core.network.ApiResult
import com.farmtogether.app.feature.community.domain.model.Author
import com.farmtogether.app.feature.community.domain.model.Comment
import com.farmtogether.app.feature.community.domain.model.QuestionInput
import com.farmtogether.app.feature.community.domain.model.QuestionQuery
import com.farmtogether.app.feature.community.domain.model.QuestionSummary
import com.farmtogether.app.feature.community.domain.model.VoteResult
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Checks requests and parsing against JSON in the backend's format. */
class CommunityRepositoryImplTest
{
    private val server = MockWebServer()
    private lateinit var repository: CommunityRepositoryImpl

    @Before
    fun setUp()
    {
        server.start()
        val retrofit = NetworkModule.provideRetrofit(
            server.url("/api/v1/").toString(), OkHttpClient(), NetworkModule.provideJson()
        )
        repository = CommunityRepositoryImpl(ApiModule.provideCommunityApi(retrofit))
    }

    @After
    fun tearDown() = server.close()

    @Test
    fun `lists questions, also of a deleted account`() = runBlocking {
        reply("""{"data":[{"id":"q1","title":"Yellow leaves","excerpt":"My rice…","status":"closed","author":{"id":null,"fullName":"Deleted user","avatarUrl":null},"tags":["rice"],"answerCount":2,"hasAcceptedAnswer":true,"score":-1,"createdAt":"2026-12-20T03:00:00.000Z"}],"nextCursor":"q1"}""")
        val page = (repository.getQuestions(QuestionQuery()) as ApiResult.Success).data
        assertEquals(
            QuestionSummary("q1", "Yellow leaves", "My rice…", true, Author(null, "Deleted user"), listOf("rice"), 2, true, -1, "2026-12-20T03:00:00.000Z"),
            page.questions.single(),
        )
        assertEquals("q1", page.nextCursor)
        assertEquals("/api/v1/questions?limit=20", server.takeRequest().target)
    }

    @Test
    fun `sends every filter`() = runBlocking {
        reply("""{"data":[],"nextCursor":null}""")
        repository.getQuestions(QuestionQuery(" leaf ", "rice", "u1", onlyOpen = true), cursor = "q9", limit = 40)
        assertEquals(
            "/api/v1/questions?q=leaf&tag=rice&authorId=u1&status=open&cursor=q9&limit=40", server.takeRequest().target
        )
    }

    @Test
    fun `reads a question with answers and comments`() = runBlocking {
        reply("""{"data":$QUESTION}""")
        val question = (repository.getQuestion("q1") as ApiResult.Success).data
        assertEquals(1, question.myVote)
        val answer = question.answers.single()
        assertTrue(answer.isAccepted)
        assertEquals(Comment("c1", "Thanks", Author("u1", "Dara"), "2026-12-21T04:00:00.000Z"), answer.comments.single())
    }

    @Test
    fun `saves a question without touching its pictures, and its status on its own`() = runBlocking {
        repeat(3) { reply("""{"data":$QUESTION}""") }
        val input = QuestionInput("Yellow leaves", "Why?", emptyList())
        repository.createQuestion(input)
        repository.updateQuestion("q1", input)
        repository.setClosed("q1", true)

        expect("POST /api/v1/questions", """{"title":"Yellow leaves","body":"Why?","tags":[]}""")
        expect("PATCH /api/v1/questions/q1", """{"title":"Yellow leaves","body":"Why?","tags":[]}""")
        expect("PATCH /api/v1/questions/q1", """{"status":"closed"}""")
    }

    @Test
    fun `saves answers and comments`() = runBlocking {
        repeat(2) { reply("""{"data":$ANSWER}""") }
        repeat(2) { reply("""{"data":$COMMENT}""") }
        assertTrue(repository.createAnswer("q1", "Hi") is ApiResult.Success)
        repository.updateAnswer("a1", "Hi")
        assertTrue(repository.createComment("a1", "Hi") is ApiResult.Success)
        repository.updateComment("c1", "Hi")

        val body = """{"body":"Hi"}"""
        expect("POST /api/v1/questions/q1/answers", body)
        expect("PATCH /api/v1/answers/a1", body)
        expect("POST /api/v1/answers/a1/comments", body)
        expect("PATCH /api/v1/comments/c1", body)
    }

    @Test
    fun `votes and picks the best answer`() = runBlocking {
        reply("""{"data":{"score":5,"myVote":-1}}""")
        reply("""{"data":{"score":6,"myVote":0}}""")
        repeat(2) { reply("""{"data":$ANSWER}""") }
        assertEquals(VoteResult(5, -1), (repository.voteQuestion("q1", -1) as ApiResult.Success).data)
        repository.voteAnswer("a1", 0)
        repository.setAccepted("a1", true)
        repository.setAccepted("a1", false)

        expect("PUT /api/v1/questions/q1/vote", """{"value":-1}""")
        expect("PUT /api/v1/answers/a1/vote", """{"value":0}""")
        assertEquals("POST /api/v1/answers/a1/accept", server.takeRequest().let { "${it.method} ${it.target}" })
        assertEquals("DELETE /api/v1/answers/a1/accept", server.takeRequest().let { "${it.method} ${it.target}" })
    }

    @Test
    fun `deletes, and lists tags`() = runBlocking {
        repeat(3) { server.enqueue(MockResponse(code = 204)) }
        reply("""{"data":[{"name":"rice","questionCount":3}]}""")
        assertTrue(repository.deleteQuestion("q1") is ApiResult.Success)
        assertTrue(repository.deleteAnswer("a1") is ApiResult.Success)
        assertTrue(repository.deleteComment("c1") is ApiResult.Success)
        assertEquals(listOf("rice"), (repository.getTags() as ApiResult.Success).data)
        assertEquals(
            listOf("questions/q1", "answers/a1", "comments/c1", "tags"),
            List(4) { server.takeRequest().target.removePrefix("/api/v1/") },
        )
    }

    private fun reply(body: String) = server.enqueue(MockResponse(code = 200, body = body))

    private fun expect(request: String, body: String) = server.takeRequest().let {
        assertEquals(request, "${it.method} ${it.target}")
        assertEquals(body, it.body?.utf8())
    }

    private companion object
    {
        const val COMMENT = """{"id":"c1","answerId":"a1","body":"Thanks","author":{"id":"u1","fullName":"Dara","avatarUrl":null},"createdAt":"2026-12-21T04:00:00.000Z","updatedAt":"2026-12-21T04:00:00.000Z"}"""
        const val ANSWER = """{"id":"a1","questionId":"q1","body":"Add nitrogen","isAccepted":true,"author":{"id":"u2","fullName":"Sokha","avatarUrl":null},"images":[],"score":3,"myVote":0,"comments":[$COMMENT],"createdAt":"2026-12-21T03:00:00.000Z","updatedAt":"2026-12-21T03:00:00.000Z"}"""
        const val QUESTION = """{"id":"q1","title":"Yellow leaves","body":"Why?","status":"open","author":{"id":"u1","fullName":"Dara","avatarUrl":null},"tags":["rice"],"images":["https://example.com/a.jpg"],"score":4,"myVote":1,"answers":[$ANSWER],"createdAt":"2026-12-20T03:00:00.000Z","updatedAt":"2026-12-20T03:00:00.000Z"}"""
    }
}
