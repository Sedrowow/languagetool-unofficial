package cz.lastaapps.languagetool.service

import android.service.textservice.SpellCheckerService
import android.util.Log
import android.view.textservice.SentenceSuggestionsInfo
import android.view.textservice.SuggestionsInfo
import android.view.textservice.TextInfo
import arrow.core.Either
import cz.lastaapps.languagetool.data.LangToolRepository
import cz.lastaapps.languagetool.domain.model.ErrorType
import cz.lastaapps.languagetool.domain.model.MatchedError
import cz.lastaapps.languagetool.domain.model.MatchedText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.koin.core.component.KoinComponent
import org.koin.core.component.get

class LanguageToolSpellCheckerService :
    SpellCheckerService(),
    KoinComponent {
    override fun createSession(): Session = LanguageToolSpellCheckerSession(get())
}

private class LanguageToolSpellCheckerSession(
    private val repository: LangToolRepository,
) : SpellCheckerService.Session() {
    override fun onCreate() = Unit

    override fun getSuggestions(
        textInfo: TextInfo,
        suggestionsLimit: Int,
    ): SuggestionsInfo =
        runBlocking(Dispatchers.IO) {
            val matchedText = check(textInfo.text)
            if (matchedText == null) {
                SuggestionsInfo(0, emptyArray(), textInfo.cookie, textInfo.sequence)
            } else {
                matchedText.toSuggestionsInfo(
                    textInfo = textInfo,
                    suggestionsLimit = suggestionsLimit,
                )
            }
        }

    override fun onGetSuggestionsMultiple(
        textInfos: Array<out TextInfo>,
        suggestionsLimit: Int,
        sequentialWords: Boolean,
    ): Array<SuggestionsInfo> {
        if (textInfos.isEmpty()) return emptyArray()

        return runBlocking(Dispatchers.IO) {
            val separator = if (sequentialWords) " " else "\n"
            val spans = textInfos.toSpans(separator)
            val matchedText = check(spans.joinToString(separator) { it.text })

            textInfos.mapIndexed { index, textInfo ->
                val span = spans[index]
                matchedText?.let { result ->
                    result.toSuggestionsInfo(
                        textInfo = textInfo,
                        suggestionsLimit = suggestionsLimit,
                        errors =
                            result.spellingErrorsIn(
                                start = span.start,
                                endExclusive = span.start + span.text.length,
                            ),
                    )
                } ?: SuggestionsInfo(0, emptyArray(), textInfo.cookie, textInfo.sequence)
            }.toTypedArray()
        }
    }

    override fun onGetSentenceSuggestionsMultiple(
        textInfos: Array<out TextInfo>,
        suggestionsLimit: Int,
    ): Array<SentenceSuggestionsInfo> {
        if (textInfos.isEmpty()) return emptyArray()

        return runBlocking(Dispatchers.IO) {
            val separator = "\n"
            val spans = textInfos.toSpans(separator)
            val matchedText = check(spans.joinToString(separator) { it.text })

            textInfos.mapIndexed { index, _ ->
                val span = spans[index]
                val errors =
                    matchedText?.spellingErrorsIn(
                        start = span.start,
                        endExclusive = span.start + span.text.length,
                    ).orEmpty()
                SentenceSuggestionsInfo(
                    errors
                        .map { error ->
                            error.toSuggestionsInfo(
                                cookie = textInfos[index].cookie,
                                sequence = textInfos[index].sequence,
                                suggestionsLimit = suggestionsLimit,
                            )
                        }.toTypedArray(),
                    errors.map { it.range.first - span.start }.toIntArray(),
                    errors.map { it.original.length }.toIntArray(),
                )
            }.toTypedArray()
        }
    }

    private suspend fun check(text: String): MatchedText? {
        if (text.isBlank()) return null

        return when (val result = repository.correctText(text)) {
            is Either.Left -> {
                Log.e(TAG, "System spell check failed", result.value.throwable)
                null
            }

            is Either.Right -> result.value
        }
    }

    private fun MatchedText.toSuggestionsInfo(
        textInfo: TextInfo,
        suggestionsLimit: Int,
        errors: List<MatchedError> = spellingErrors,
    ): SuggestionsInfo =
        SuggestionsInfo(
            if (errors.isEmpty()) {
                SuggestionsInfo.RESULT_ATTR_IN_THE_DICTIONARY
            } else {
                SuggestionsInfo.RESULT_ATTR_LOOKS_LIKE_TYPO
            },
            errors
                .flatMap { it.replacements }
                .distinct()
                .take(suggestionsLimit.coerceAtLeast(0))
                .toTypedArray(),
            textInfo.cookie,
            textInfo.sequence,
        )

    private fun MatchedError.toSuggestionsInfo(
        cookie: Int,
        sequence: Int,
        suggestionsLimit: Int,
    ) = SuggestionsInfo(
        SuggestionsInfo.RESULT_ATTR_LOOKS_LIKE_TYPO,
        replacements.take(suggestionsLimit.coerceAtLeast(0)).toTypedArray(),
        cookie,
        sequence,
    )

    private val MatchedText.spellingErrors: List<MatchedError>
        get() = errors.filter { it.errorType == ErrorType.SPELLING }

    private fun MatchedText.spellingErrorsIn(
        start: Int,
        endExclusive: Int,
    ): List<MatchedError> =
        spellingErrors.filter {
            it.range.first >= start && it.range.last < endExclusive
        }

    private fun Array<out TextInfo>.toSpans(separator: String): List<TextSpan> {
        var offset = 0
        return mapIndexed { index, textInfo ->
            if (index > 0) offset += separator.length
            TextSpan(start = offset, text = textInfo.text).also {
                offset += textInfo.text.length
            }
        }
    }

    private data class TextSpan(
        val start: Int,
        val text: String,
    )

    private companion object {
        const val TAG = "LTSpellChecker"
    }
}
