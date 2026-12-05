package com.kaleedtc.privacium.ui.theme.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.kaleedtc.privacium.BuildConfig
import com.kaleedtc.privacium.R
import com.kaleedtc.privacium.data.LAST_WHATS_NEW_VERSION_KEY
import com.kaleedtc.privacium.data.SHOW_WHATS_NEW_KEY

@Composable
fun WhatsNewOnLaunch(dataStore: DataStore<Preferences>) {
    var visible by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(dataStore) {
        var shouldShow = false
        dataStore.edit { settings ->
            if (BuildConfig.VERSION_CODE > (settings[LAST_WHATS_NEW_VERSION_KEY] ?: 0)) {
                shouldShow = settings[SHOW_WHATS_NEW_KEY] ?: true
                settings[LAST_WHATS_NEW_VERSION_KEY] = BuildConfig.VERSION_CODE
            }
        }
        if (shouldShow) visible = true
    }
    if (!visible) return

    val supportLabel = stringResource(R.string.whats_new_support_link)
    val supportLink = LinkAnnotation.Url(
        url = stringResource(R.string.donate_url),
        styles = TextLinkStyles(SpanStyle(
            color = MaterialTheme.colorScheme.primary,
            textDecoration = TextDecoration.Underline
        ))
    )
    AlertDialog(
        onDismissRequest = { visible = false },
        title = { Text(stringResource(R.string.whats_new_title, BuildConfig.VERSION_NAME)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(BuildConfig.RELEASE_NOTES.ifBlank { stringResource(R.string.app_description) })
                Text(stringResource(R.string.whats_new_support_message))
                Text(buildAnnotatedString { withLink(supportLink) { append(supportLabel) } })
            }
        },
        confirmButton = {
            TextButton(onClick = { visible = false }) { Text(stringResource(R.string.whats_new_got_it)) }
        }
    )
}
