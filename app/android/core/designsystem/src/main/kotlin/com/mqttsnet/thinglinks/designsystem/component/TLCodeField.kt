package com.mqttsnet.thinglinks.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

/**
 * 验证码。整体是一个输入框，系统才能把短信里的验证码一次填进来。
 *
 * @param error 错误提示，传入后显示为错误状态
 */
@Composable
fun TLCodeField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = 6,
    error: String? = null,
) = OutlinedTextField(
    value = value,
    onValueChange = { onValueChange(it.digits().take(length)) },
    modifier = modifier.fillMaxWidth().semantics {
        contentType = ContentType.SmsOtpCode
        if (error != null) error(error)
    },
    textStyle = MaterialTheme.typography.headlineSmall.copy(textAlign = TextAlign.Center, letterSpacing = 8.sp, fontFeatureSettings = "tnum"),
    label = { Text(label) },
    supportingText = error?.let { { Text(it) } },
    isError = error != null,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    singleLine = true,
    shape = RoundedCornerShape(TLSize.radiusM),
    colors = textFieldColors(),
)

@Preview
@Composable
private fun TLCodeFieldPreview() = TLTheme {
    Column(verticalArrangement = Arrangement.spacedBy(TLSize.space3)) {
        TLCodeField("验证码", "1234", {})
        TLCodeField("验证码", "", {}, error = "验证码不正确")
    }
}
