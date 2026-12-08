package com.sdds.plasma.homeds.sandbox.strories.editable

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import com.sdds.compose.sandbox.ComposeBaseStory
import com.sdds.compose.uikit.Editable
import com.sdds.compose.uikit.EditableIconPlacement
import com.sdds.compose.uikit.EditableStyle
import com.sdds.compose.uikit.Icon
import com.sdds.icons.R
import com.sdds.plasma.homeds.compose.sandbox.stories.EditableUiStatePropertiesProducer
import com.sdds.plasma.homeds.compose.sandbox.stories.EditableUiStateTransformer
import com.sdds.sandbox.ComponentKey
import com.sdds.sandbox.Story
import com.sdds.sandbox.StoryUiState
import com.sdds.sandbox.UiState

/**
 * Состояние Editable
 * @property enabled разрешено ли взаимоддействие с компоннетом
 * @property singleLine если false, поле может быть многострочным
 * @property readonly если false - доступно только для чтения, запись отключена
 * @property placeHolder заглушка, отображаемая когда значение в поле ввода пустое
 * @property iconPlacement режим расположения иконки [EditableIconPlacement]
 * @property textAlign выранивание текста
 */
@StoryUiState
data class EditableUiState(
    override val variant: String = "",
    override val appearance: String = "",
    val enabled: Boolean = true,
    val singleLine: Boolean = true,
    val readonly: Boolean = false,
    val placeHolder: String = "Placeholder",
    val iconPlacement: EditableIconPlacement = EditableIconPlacement.Relative,
    val textAlign: EditableTextAlign = EditableTextAlign.Start,
) : UiState {

    override fun updateVariant(appearance: String, variant: String): UiState {
        return copy(appearance = appearance, variant = variant)
    }
}

/**
 * Выравнивание текста в Editabl
 * @param align выравнивание
 */
enum class EditableTextAlign(val align: TextAlign) {

    /**
     * По центру
     */
    Center(TextAlign.Center),

    /**
     * По краю в начале
     */
    Start(TextAlign.Start),

    /**
     * По краю в конце
     */
    End(TextAlign.End),
}

@Story(componentId = "Editable")
internal object EditableStory : ComposeBaseStory<EditableUiState, EditableStyle>(
    ComponentKey.Editable,
    EditableUiState(),
    EditableUiStatePropertiesProducer,
    EditableUiStateTransformer,
) {
    @Composable
    override fun BoxScope.Content(
        style: EditableStyle,
        state: EditableUiState,
    ) {
        var text by remember { mutableStateOf(TextFieldValue("Value")) }
        val focusRequester = remember { FocusRequester() }
        Editable(
            modifier = Modifier
                .focusRequester(focusRequester),
            style = style,
            value = text,
            onValueChange = { text = it },
            icon = {
                Icon(
                    modifier = Modifier
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() },
                        ) {
                            focusRequester.requestFocus()
                            text = text.copy(selection = TextRange(text.text.length))
                        },
                    painter = painterResource(R.drawable.ic_edit_fill_36),
                    contentDescription = null,
                )
            },
            placeholderText = state.placeHolder,
            iconPlacement = state.iconPlacement,
            textAlign = state.textAlign.align,
            singleLine = state.singleLine,
            enabled = state.enabled,
            readOnly = state.readonly,
        )
    }

    @Composable
    override fun Preview(
        style: EditableStyle,
        key: ComponentKey,
    ) {
        Editable(
            style = style,
            value = TextFieldValue("Value"),
            onValueChange = {},
            singleLine = true,
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_edit_fill_36),
                    contentDescription = null,
                )
            },
        )
    }
}
