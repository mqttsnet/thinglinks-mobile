package com.mqttsnet.thinglinks.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.mqttsnet.thinglinks.designsystem.generated.TLSize
import com.mqttsnet.thinglinks.designsystem.theme.TLTheme

enum class TLTextFieldKeyboard { Text, Number }

/** @param error 错误提示，传入后显示为错误状态 */
@Composable
fun TLTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    error: String? = null,
    keyboard: TLTextFieldKeyboard = TLTextFieldKeyboard.Text,
    maxLength: Int = Int.MAX_VALUE,
    multiline: Boolean = false,
) {
    val number = keyboard == TLTextFieldKeyboard.Number
    OutlinedTextField(
        value = value,
        onValueChange = { text -> onValueChange((if (number) text.digits() else text).limit(maxLength)) },
        modifier = modifier.fillMaxWidth().semantics { if (error != null) error(error) },
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        supportingText = error?.let { { Text(it) } },
        isError = error != null,
        keyboardOptions = KeyboardOptions(keyboardType = if (number) KeyboardType.Number else KeyboardType.Text),
        singleLine = !multiline,
        minLines = if (multiline) 3 else 1,
        shape = RoundedCornerShape(TLSize.radiusM),
        colors = textFieldColors(),
    )
}

@Composable
internal fun textFieldColors() = TLTheme.colors.run {
    OutlinedTextFieldDefaults.colors(
        focusedContainerColor = surfaceCard,
        unfocusedContainerColor = surfaceCard,
        errorContainerColor = surfaceCard,
        cursorColor = brand,
        focusedBorderColor = brand,
        focusedLabelColor = brand,
    )
}

internal fun String.digits() = filter { it in '0'..'9' }

/** 截断时不留下半个表情 */
private fun String.limit(length: Int) = take(length).let { if (it.lastOrNull()?.isHighSurrogate() == true) it.dropLast(1) else it }

@Preview
@Composable
private fun TLTextFieldPreview() = TLTheme {
    Column(verticalArrangement = Arrangement.spacedBy(TLSize.space3)) {
        TLTextField("空间名称", "示范园", {})
        TLTextField("手机号", "138", {}, error = "请输入正确的手机号", keyboard = TLTextFieldKeyboard.Number)
        TLTextField("备注（选填）", "", {}, multiline = true)
    }
}
