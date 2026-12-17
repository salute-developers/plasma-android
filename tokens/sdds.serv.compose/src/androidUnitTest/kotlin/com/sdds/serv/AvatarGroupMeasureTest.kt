package com.sdds.serv

import android.app.Application
import android.content.pm.ActivityInfo
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.sdds.compose.uikit.AvatarGroup
import com.sdds.compose.uikit.fixtures.SDK_NUMBER
import com.sdds.compose.uikit.style.style
import com.sdds.serv.styles.avatargroup.S
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import com.sdds.serv.styles.avatargroup.AvatarGroup as ThemeAvatarGroup

/**
 * Измерение [AvatarGroup] ограничениями по ширине.
 *
 * Шаг стиля S равен `itemOffset + itemSpacing = 16.dp + 2.dp = 18.dp`, поэтому шаг двух первых
 * аватаров (`36.dp`) больше ширины группы `24.dp`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [SDK_NUMBER], qualifiers = "w411dp-h891dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AvatarGroupMeasureTest {

    @get:Rule(order = 0)
    val activityRule = object : TestWatcher() {
        override fun starting(description: Description?) {
            val application = ApplicationProvider.getApplicationContext<Application>()
            shadowOf(application.packageManager).addOrUpdateActivity(
                ActivityInfo().apply {
                    name = ComponentActivity::class.java.name
                    packageName = application.packageName
                },
            )
        }
    }

    @get:Rule(order = 1)
    val compose = createAndroidComposeRule<ComponentActivity>()

    /**
     * Третьему аватару остаётся `24.dp - 2 * 18.dp = -12.dp`: остаток должен быть ограничен `0`,
     * иначе `Constraints.copy` бросает исключение при измерении. Первый аватар обрезке не подлежит,
     * а группа не выходит за ограничение родителя.
     */
    @Test
    fun negativeRemainingWidthIsClampedToZero() {
        compose.setContent {
            AvatarGroup(
                modifier = Modifier
                    .widthIn(max = 24.dp)
                    .testTag(GROUP_TAG),
                style = ThemeAvatarGroup.S.style(),
                threshold = AVATARS,
            ) {
                avatars(AVATARS) { index ->
                    Box(Modifier.size(avatarSize).testTag(avatarTag(index)))
                }
            }
        }

        assertEquals(0.dp, widthOf(avatarTag(2)))
        assertEquals(avatarSize, widthOf(avatarTag(0)))
        assertEquals(24.dp, widthOf(GROUP_TAG))
    }

    /**
     * Когда ширины хватает на все аватары, остаток не должен их обрезать.
     */
    @Test
    fun avatarsKeepTheirWidthWhenThereIsEnoughSpace() {
        compose.setContent {
            AvatarGroup(
                modifier = Modifier
                    .widthIn(max = 100.dp)
                    .testTag(GROUP_TAG),
                style = ThemeAvatarGroup.S.style(),
                threshold = AVATARS,
            ) {
                avatars(AVATARS) { index ->
                    Box(Modifier.size(avatarSize).testTag(avatarTag(index)))
                }
            }
        }

        assertEquals(avatarSize, widthOf(avatarTag(0)))
        assertEquals(avatarSize, widthOf(avatarTag(AVATARS - 1)))
        assertTrue(widthOf(GROUP_TAG) < 100.dp)
    }

    private fun widthOf(tag: String): Dp =
        compose.onNodeWithTag(tag).getUnclippedBoundsInRoot().let { it.right - it.left }

    private companion object {
        const val AVATARS = 3
        const val GROUP_TAG = "avatarGroup"
        val avatarSize = 16.dp
        fun avatarTag(index: Int) = "avatar$index"
    }
}
