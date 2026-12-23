package com.mqttsnet.thinglinks.feature.space.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

@Composable
internal fun SectionTitle(text: String) =
    Text(text, Modifier.semantics { heading() }, color = TLTheme.colors.textSecondary, style = MaterialTheme.typography.titleSmall)
