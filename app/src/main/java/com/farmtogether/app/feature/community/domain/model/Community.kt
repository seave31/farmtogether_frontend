package com.farmtogether.app.feature.community.domain.model

/** Who wrote a post. [id] is null when the account was deleted. */
data class Author(val id: String?, val name: String)

/** A question in a list, with only the beginning of its text. Times are ISO, in UTC. */
data class QuestionSummary(
    val id: String,
    val title: String,
    val excerpt: String,
    val isClosed: Boolean,
    val author: Author,
    val tags: List<String>,
    val answerCount: Int,
    val hasAcceptedAnswer: Boolean,
    val score: Int,
    val createdAt: String,
)

/** [nextCursor] is null on the last page. */
data class QuestionPage(val questions: List<QuestionSummary>, val nextCursor: String?)

/** Which questions to list; everything when nothing is set. */
data class QuestionQuery(
    val text: String = "",
    val tag: String? = null,
    val authorId: String? = null,
    val onlyOpen: Boolean = false,
)

data class Question(
    val id: String,
    val title: String,
    val body: String,
    /** A closed question gets no new answers. */
    val isClosed: Boolean,
    val author: Author,
    val tags: List<String>,
    val score: Int,
    /** The user's own vote: 1, -1, or 0 for none. */
    val myVote: Int,
    /** The accepted one first, then by score. */
    val answers: List<Answer>,
    val createdAt: String,
)

data class Answer(
    val id: String,
    val body: String,
    /** Picked by the person who asked. */
    val isAccepted: Boolean,
    val author: Author,
    val score: Int,
    val myVote: Int,
    val comments: List<Comment>,
    val createdAt: String,
)

data class Comment(val id: String, val body: String, val author: Author, val createdAt: String)

/** What a post's votes add up to after voting on it. */
data class VoteResult(val score: Int, val myVote: Int)

data class QuestionInput(val title: String, val body: String, val tags: List<String>)
