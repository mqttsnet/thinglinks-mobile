package com.mqttsnet.thinglinks.feature.me.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.component.TLCard
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme
import com.mqttsnet.thinglinks.feature.me.R
import com.mqttsnet.thinglinks.feature.me.Totals

/** 我加入的空间和里面的设备一共有多少 */
@Composable
internal fun TotalsCard(totals: Totals) = TLCard {
    Row(Modifier.padding(vertical = TLSize.space4)) {
        Total(totals.spaces, stringResource(R.string.me_spaces), Modifier.weight(1f))
        Total(totals.devices, stringResource(R.string.me_devices), Modifier.weight(1f))
    }
}

@Composable
private fun Total(value: Int, label: String, modifier: Modifier) = Column(modifier.semantics(mergeDescendants = true) {}, horizontalAlignment = Alignment.CenterHorizontally) {
    Text("$value", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall)
    Text(label, color = TLTheme.colors.textSecondary, style = MaterialTheme.typography.bodySmall)
}

@Preview
@Composable
private fun TotalsCardPreview() = TLTheme { TotalsCard(Totals(spaces = 3, devices = 26)) }
