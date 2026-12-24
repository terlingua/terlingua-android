package io.github.terlingua.books.feedback

enum class FeedbackEvent { Tap, Toggle, Copy, Reveal, Correct, Incorrect, SectionComplete, Success }

/** One sense a cue is delivered through. */
fun interface FeedbackChannel {
    fun perform(event: FeedbackEvent)
}
