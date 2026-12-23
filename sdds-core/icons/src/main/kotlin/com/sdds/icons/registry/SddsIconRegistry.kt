package com.sdds.icons.registry

import androidx.annotation.DrawableRes
import com.sdds.icons.registry.internal.resolve16
import com.sdds.icons.registry.internal.resolve24
import com.sdds.icons.registry.internal.resolve36

@JvmSynthetic
internal const val ICON_REGISTRY_DEPRECATION =
    "Временный API для одного существующего клиента. В новых интеграциях используйте R.drawable напрямую."

/** Поиск SDDS-иконок по строковым именам, совместимым с iOS IconName. */
@Suppress("DEPRECATION")
@Deprecated(ICON_REGISTRY_DEPRECATION)
public object SddsIconRegistry {

    /** Возвращает ID drawable или null, если имя или размер отсутствует. Регистр имени не важен. */
    @Deprecated(ICON_REGISTRY_DEPRECATION)
    @JvmStatic
    @DrawableRes
    public fun resolve(name: String, size: IconSize): Int? {
        val key = name.lowercase()
        return when (size) {
            IconSize.SIZE_16 -> resolve16(key)
            IconSize.SIZE_24 -> resolve24(key)
            IconSize.SIZE_36 -> resolve36(key)
        }
    }
}
