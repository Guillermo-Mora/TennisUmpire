package com.guimor.tennisumpire.ui.designsystem

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.guimor.tennisumpire.R
import com.guimor.tennisumpire.domain.uimessage.asString
import com.guimor.tennisumpire.ui.icons.errorIcon
import com.guimor.tennisumpire.ui.message.toUiText
import com.guimor.tennisumpire.ui.form.FormFieldData

@Composable
fun FormTextField(
    @SuppressLint("ModifierParameter") modifier: Modifier? = null,
    icon: ImageVector? = null,
    iconSpace: Boolean? = false,
    formFieldData: FormFieldData,
    onValueChange: (newValue: String) -> Unit,
    label: String? = null,
    placeholder: String? = null,
    keyboardType: KeyboardType = KeyboardOptions.Default.keyboardType,
    visualTransformation: VisualTransformation? = null,
    required: Boolean = false,
    selectAllOnLoad: Boolean = false,
) {
    // The form contract stays String-based, but the field keeps its own value so it can hold a
    // selection. The local text only follows the form value when they differ, so typing is never
    // overwritten by a stale state emission.
    var textFieldValue by remember {
        mutableStateOf(TextFieldValue(text = formFieldData.value))
    }
    var selectedOnLoad by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(formFieldData.value, selectAllOnLoad) {
        if (textFieldValue.text != formFieldData.value) {
            textFieldValue = TextFieldValue(
                text = formFieldData.value,
                selection = TextRange(formFieldData.value.length),
            )
        }
        if (selectAllOnLoad && !selectedOnLoad && formFieldData.value.isNotEmpty()) {
            textFieldValue = textFieldValue.copy(
                text = formFieldData.value,
                selection = TextRange(0, formFieldData.value.length),
            )
            selectedOnLoad = true
        }
    }
    Row(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(
            space = 16.dp,
            alignment = Alignment.CenterHorizontally
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon?.let {
            Icon(
                modifier = Modifier
                    .padding(bottom = 20.dp),
                imageVector = it,
                contentDescription = null,
            )
        }
        if (iconSpace == true) Spacer(
            modifier = Modifier
                .size(24.dp)
        )
        TextField(
            value = textFieldValue,
            onValueChange = { newValue ->
                textFieldValue = newValue
                if (newValue.text != formFieldData.value) onValueChange(newValue.text)
            },
            label = {
                label?.let { label ->
                    Row {
                        Text(label)
                        if (required) Text(stringResource(R.string.form_required_indicator))
                    }
                }
            },
            placeholder = { placeholder?.let { Text(placeholder) } },
            supportingText = {
                Text(
                    if (required && formFieldData.error == null) stringResource(R.string.required)
                    else if (formFieldData.error != null) formFieldData.error.toUiText().asString()
                    else ""
                )
            },
            isError = formFieldData.error != null,
            trailingIcon = {
                formFieldData.error?.let {
                    Icon(
                        imageVector = errorIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardOptions.Default.capitalization,
                autoCorrectEnabled = KeyboardOptions.Default.autoCorrectEnabled,
                keyboardType = keyboardType,
                imeAction = KeyboardOptions.Default.imeAction,
                platformImeOptions = KeyboardOptions.Default.platformImeOptions,
                showKeyboardOnFocus = KeyboardOptions.Default.showKeyboardOnFocus,
                hintLocales = KeyboardOptions.Default.hintLocales
            ),
            visualTransformation = visualTransformation ?: VisualTransformation.None,
            modifier = modifier
                ?.fillMaxWidth()
                ?: Modifier
                    .fillMaxWidth()
        )
    }
}