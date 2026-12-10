package com.sdds.uikit.fixtures.stories.avatar

import android.content.Context
import com.sdds.sandbox.ComponentKey
import com.sdds.sandbox.Story
import com.sdds.sandbox.ViewBaseStory
import com.sdds.uikit.AvatarGroup
import com.sdds.uikit.fixtures.stories.AvatarGroupUiStatePropertiesProducer
import com.sdds.uikit.fixtures.stories.AvatarGroupUiStateTransformer

/**
 * История компонента AvatarGroup для сторибука.
 *
 * Демонстрирует все возможные состояния и конфигурации AvatarGroup.
 *
 * @see Story
 * @see ViewBaseStory
 * @see ComponentKey.AvatarGroup
 */
@Story
object AvatarGroupStory : ViewBaseStory<AvatarGroupUiState, AvatarGroup>(
    ComponentKey.AvatarGroup,
    AvatarGroupUiState(),
    AvatarGroupUiStatePropertiesProducer,
    AvatarGroupUiStateTransformer,
) {
    override fun getComponent(context: Context): AvatarGroup {
        return avatarGroup(context)
    }

    override fun onComponentUpdate(component: AvatarGroup, state: AvatarGroupUiState) {
        component.applyState(state)
    }
}
