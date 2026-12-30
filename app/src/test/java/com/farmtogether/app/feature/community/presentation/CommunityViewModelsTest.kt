package com.farmtogether.app.feature.community.presentation

import androidx.compose.runtime.getValue
import androidx.lifecycle.SavedStateHandle
import com.farmtogether.app.core.util.UiState
import com.farmtogether.app.core.util.isoToMillis
import com.farmtogether.app.core.util.timeAgo
import com.farmtogether.app.feature.community.domain.model.QuestionInput
import com.farmtogether.app.feature.community.domain.model.QuestionPage
import com.farmtogether.app.feature.community.domain.model.QuestionQuery
import com.farmtogether.app.feature.community.presentation.form.QuestionFormViewModel
import com.farmtogether.app.feature.community.presentation.question.QuestionViewModel
import com.farmtogether.app.feature.community.presentation.reply.ReplyFormViewModel
import com.farmtogether.app.feature.livestock.presentation.components.summary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CommunityViewModelsTest
{
    private val community = FakeCommunityRepository()
    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun arguments(vararg values: Pair<String, Any?>) = SavedStateHandle(mapOf(*values))

    // ---------- List ----------

    @Test
    fun `filters by tag, open and own questions`()
    {
        val viewModel = CommunityViewModel(community, FakeUser()).apply { load() }
        viewModel.onTagClick("rice")
        viewModel.onFilterChange(QuestionFilter.OPEN)
        viewModel.onTagClick("rice")
        viewModel.onFilterChange(QuestionFilter.MINE)
        assertEquals(
            listOf(
                QuestionQuery(), QuestionQuery(tag = "rice"), QuestionQuery(tag = "rice", onlyOpen = true),
                QuestionQuery(onlyOpen = true), QuestionQuery(authorId = "me"),
            ),
            community.lists.map { it.first },
        )
        assertEquals(listOf("rice", "chicken"), viewModel.state.value.tags)
    }

    @Test
    fun `searches once the user stops typing`()
    {
        val viewModel = CommunityViewModel(community, FakeUser())
        "leaf".indices.forEach { viewModel.onSearchChange("leaf".take(it + 1)) }
        assertTrue(community.lists.isEmpty())
        dispatcher.scheduler.advanceTimeBy(500)
        assertEquals(listOf("leaf"), community.lists.map { it.first.text })
    }

    @Test
    fun `coming back loads as many questions as were shown`()
    {
        community.pages = mapOf(
            null to QuestionPage(List(20) { summary("a$it") }, "next"), "next" to QuestionPage(List(5) { summary("b$it") }, null)
        )
        val viewModel = CommunityViewModel(community, FakeUser()).apply { load() }
        viewModel.loadMore()
        assertEquals(25, (viewModel.state.value.content as UiState.Success).data.questions.size)
        viewModel.load()
        assertEquals(listOf(null to 20, "next" to 20, null to 25), community.lists.map { it.second to it.third })
    }

    // ---------- Question ----------

    private fun questionViewModel() =
        QuestionViewModel(arguments("questionId" to "q1"), community, FakeUser()).apply { load() }

    private val QuestionViewModel.question get() = (state.value.content as UiState.Success).data

    @Test
    fun `votes change only the post they are for`()
    {
        val viewModel = questionViewModel()
        assertEquals("me", viewModel.state.value.userId)
        viewModel.voteQuestion(1)
        viewModel.voteAnswer("a1", -1)
        assertEquals(5 to 1, viewModel.question.let { it.score to it.myVote })
        assertEquals(listOf(2 to -1, 3 to 0), viewModel.question.answers.map { it.score to it.myVote })
    }

    @Test
    fun `picks the best answer, closes and deletes`()
    {
        val viewModel = questionViewModel()
        viewModel.setAccepted("a2", true)
        assertEquals(listOf("a2"), viewModel.question.answers.filter { it.isAccepted }.map { it.id })
        viewModel.setClosed(true)
        assertTrue(viewModel.question.isClosed)
        viewModel.delete()
        assertTrue(viewModel.state.value.isDeleted)
    }

    @Test
    fun `a failed action keeps the question and says why`()
    {
        val viewModel = questionViewModel()
        community.isOffline = true
        viewModel.voteQuestion(1)
        assertEquals(0, viewModel.question.myVote)
        with(viewModel.state.value) { assertTrue(actionError != null && ! isBusy) }
        viewModel.onActionErrorShown()
        assertNull(viewModel.state.value.actionError)
    }

    // ---------- Forms ----------

    @Test
    fun `asks a question with clean tags`()
    {
        val viewModel = QuestionFormViewModel(arguments(), community)
        viewModel.onTitleChange("Why")
        viewModel.onTagsChange("a,b,c,d,e,f")
        viewModel.save()
        with(viewModel.state.value) { assertTrue(titleError != null && bodyError != null && tagsError != null) }

        viewModel.onTitleChange(" Yellow leaves? ")
        viewModel.onBodyChange("Since last week")
        viewModel.onTagsChange("Rice, #pests, rice,")
        viewModel.onSuggestionClick("chicken")
        viewModel.onSuggestionClick("rice")
        viewModel.save()
        assertTrue(viewModel.state.value.isSaved)
        assertEquals("ask" to QuestionInput("Yellow leaves?", "Since last week", listOf("pests", "chicken")), community.changes.single())
    }

    @Test
    fun `editing a question starts from its values`()
    {
        val viewModel = QuestionFormViewModel(arguments("questionId" to "q1"), community)
        viewModel.save()
        assertEquals("edit q1" to QuestionInput("Yellow leaves", "Why are they yellow?", listOf("rice", "pests")), community.changes.single())
    }

    private fun reply(vararg values: Pair<String, Any?>) =
        ReplyFormViewModel(arguments("questionId" to "q1", *values), community)

    @Test
    fun `answers and comments go to the right place`()
    {
        reply().apply { save(); assertTrue(state.value.bodyError != null); onBodyChange(" Hi "); save() }
        reply("answerId" to "a2").apply { assertEquals("Answer a2", state.value.body); save() }
        reply("answerId" to "a1", "isComment" to true).apply { assertEquals("", state.value.body); onBodyChange("Hi"); save() }
        reply("answerId" to "a1", "commentId" to "c-a1", "isComment" to true).apply { save() }
        reply("answerId" to "a1", "commentId" to "c-a1", "isComment" to true).delete()
        reply("answerId" to "a2").delete()
        assertEquals(
            listOf<Pair<String, Any?>>(
                "answer q1" to "Hi", "edit answer a2" to "Answer a2", "comment a1" to "Hi",
                "edit comment c-a1" to "Thanks", "delete comment c-a1" to null, "delete answer a2" to null,
            ),
            community.changes,
        )
    }

    @Test
    fun `a comment has to be shorter than an answer`()
    {
        val long = "x".repeat(1001)
        val comment = reply("answerId" to "a1", "isComment" to true).apply { onBodyChange(long); save() }
        assertTrue(comment.state.value.bodyError != null)
        assertTrue(reply().apply { onBodyChange(long); save() }.state.value.isFinished)
    }

    // ---------- Times ----------

    @Test
    fun `says how long ago something was posted`()
    {
        val now = isoToMillis("2026-12-25T03:00:00.000Z")
        fun ago(time: String) = timeAgo(time, now).en
        assertEquals("Just now", ago("2026-12-25T03:00:20.000Z"))
        assertEquals("5 min ago", ago("2026-12-25T02:55:00.000Z"))
        assertEquals("1 hour ago", ago("2026-12-25T01:30:00.000Z"))
        assertEquals("3 days ago", ago("2026-12-22T01:00:00.000Z"))
        assertEquals("1 October 2026", ago("2026-10-01T03:00:00.000Z"))
    }
}
