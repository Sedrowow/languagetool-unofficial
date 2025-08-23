package cz.lastaapps.languagetool.ui.features.home.components

import android.content.ClipData
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.stringResource
import cz.lastaapps.languagetool.R
import cz.lastaapps.languagetool.core.error.CommonErrors
import cz.lastaapps.languagetool.core.error.DomainError
import cz.lastaapps.languagetool.domain.model.MatchedText
import cz.lastaapps.languagetool.ui.components.IconWithTitle
import cz.lastaapps.languagetool.ui.theme.PaddingTokens
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ActionChips(
    matched: MatchedText,
    onPasteText: (String) -> Unit,
    onClear: () -> Unit,
    onError: (DomainError) -> Unit,
    isPicky: Boolean,
    onPickyClick: () -> Unit,
    selectedLanguage: String?,
    onLanguageClick: () -> Unit,
    hasPremium: Boolean,
    onPremiumClick: () -> Unit,
    modifier: Modifier = Modifier,
    clipboard: Clipboard = LocalClipboard.current,
) {
    val scope = rememberCoroutineScope()

    Row(
        horizontalArrangement = Arrangement.spacedBy(PaddingTokens.Small, Alignment.End),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier =
                Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
        ) {
//            if (!hasPremium) {
//                TextButton(
//                    onClick = onPremiumClick,
//                ) {
//                    Text(
//                        "Premium",
//                        softWrap = false,
//                        maxLines = 1,
//                        modifier = Modifier.basicMarquee(),
//                    )
//                }
//            }

            IconWithTitle(
                onClick = {
                    scope.launch {
                        clipboard.setText("", matched.text)
                    }
                },
                icon = Icons.Default.ContentCopy,
                title = stringResource(id = R.string.button_copy),
            )
            IconWithTitle(
                onClick = {
                    scope.launch {
                        clipboard.getText()?.let(onPasteText)
                            ?: onError(CommonErrors.ClipboardEmpty)
                    }
                },
                icon = Icons.Default.ContentPaste,
                title = stringResource(id = R.string.button_paste),
            )
            IconWithTitle(
                onClick = onClear,
                icon = Icons.Outlined.Delete,
                title = stringResource(id = R.string.button_clear),
            )
        }

        FilterChip(
            selected = isPicky,
            onClick = onPickyClick,
            label = { Text(text = stringResource(id = R.string.label_picky)) },
        )

        FilterChip(
            selected = selectedLanguage != null,
            onClick = onLanguageClick,
            label = {
                Icon(Icons.Default.ArrowDropDown, null)
                Text(text = selectedLanguage ?: stringResource(id = R.string.label_language_auto))
            },
        )
    }
}

private suspend fun Clipboard.setText(
    label: String,
    text: String,
) = this.setClipEntry(ClipEntry(ClipData.newPlainText(label, text)))

private suspend fun Clipboard.getText(): String? =
    getClipEntry()
        ?.clipData
        ?.let { data ->
            (0 until data.itemCount)
                .map { data.getItemAt(it) }
                .firstNotNullOfOrNull { it.text }
        }?.toString()
