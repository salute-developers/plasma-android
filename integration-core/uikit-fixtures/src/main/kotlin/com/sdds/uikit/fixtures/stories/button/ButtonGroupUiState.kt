package com.sdds.uikit.fixtures.stories.button

import android.os.Parcelable
import android.widget.LinearLayout.HORIZONTAL
import android.widget.LinearLayout.VERTICAL
import com.sdds.sandbox.StoryUiState
import com.sdds.uikit.Button
import com.sdds.uikit.fixtures.UiState
import kotlinx.parcelize.Parcelize

/**
 * Состояние группы кнопок
 * @property variant вариация кнопки
 * @property icon положение и ресурс иконки кнопки [ButtonIcon]
 * @property buttonLabel подпись кнопки
 * @property buttonValue значение кнопки
 * @property spacing способ группировки контента в кнопке [Button.Spacing]
 * @property enabled включена ли кнопка
 * @property loading индикация загрузки
 * @property fixedSize режим фиксированного размера кнопки
 * @property orientation ориентация группы кнопок
 * @property amount количество кнопок в группе
 */
@Parcelize
@StoryUiState
data class ButtonGroupUiState(
    override val variant: String = "",
    override val appearance: String = "",
    val enabled: Boolean = true,
    val orientation: GroupOrientation = GroupOrientation.Horizontal,
    val amount: Int = 3,
) : Parcelable, UiState {
    override fun updateVariant(appearance: String, variant: String): UiState {
        return this.copy(appearance = appearance, variant = variant)
    }
}

/**
 * Ориентация компонента ButtonGroup
 * @property orientationState значение ориентации
 */
@Parcelize
enum class GroupOrientation(val orientationState: Int) : Parcelable {
    Horizontal(HORIZONTAL),
    Vertical(VERTICAL),
}
