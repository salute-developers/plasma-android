package com.sdds.uikit.fixtures.stories.avatar

import android.os.Parcelable
import com.sdds.sandbox.StoryUiState
import com.sdds.uikit.fixtures.UiState
import kotlinx.parcelize.Parcelize

/**
 * Состояние [AvatarGroup]
 *
 * @property variant вариация
 * @property fullName имя пользователя
 * @property threshold сколько Avatar еще не поместилось в отображаемой группе
 */
@Parcelize
@StoryUiState
data class AvatarGroupUiState(
    override val variant: String = "",
    override val appearance: String = "",
    val fullName: String? = "Michael Scott",
    val threshold: Int = 3,
) : Parcelable, UiState {
    override fun updateVariant(appearance: String, variant: String): UiState {
        return copy(appearance = appearance, variant = variant)
    }
}
