package com.sdds.icons.registry

/** Размер исходной иконки SDDS. */
@Suppress("DEPRECATION")
@Deprecated(ICON_REGISTRY_DEPRECATION)
public enum class IconSize(
    /** Числовое значение размера в контракте иконок. */
    @Deprecated(ICON_REGISTRY_DEPRECATION)
    @get:Deprecated(ICON_REGISTRY_DEPRECATION)
    public val value: Int,
) {
    @Deprecated(ICON_REGISTRY_DEPRECATION)
    SIZE_16(16),

    @Deprecated(ICON_REGISTRY_DEPRECATION)
    SIZE_24(24),

    @Deprecated(ICON_REGISTRY_DEPRECATION)
    SIZE_36(36),
    ;

    @Deprecated(ICON_REGISTRY_DEPRECATION)
    public companion object {
        /** Возвращает размер для значения с сервера или null, если размер не поддерживается. */
        @Deprecated(ICON_REGISTRY_DEPRECATION)
        @JvmStatic
        public fun fromValue(value: Int): IconSize? = entries.firstOrNull { it.value == value }
    }
}
