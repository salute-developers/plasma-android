package com.sdds.api.info.ksp.internal

import com.google.devtools.ksp.symbol.KSFile
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * API компонента для генерации стилей.
 *
 * @property stateEnum единственный набор состояний компонента. Устаревшее поле формы меты
 *  `stateEnums`; пишется равным первому набору из [stateEnums], чтобы мету читали и плагины,
 *  которые про список ещё не знают.
 * @property stateEnums все наборы состояний компонента, объявленные через `@ApiStateSet`.
 *  Пусто — состояний нет. Ключ пишется всегда (значения по умолчанию у поля нет), пустым — как
 *  `[]`; мета до появления поля остаётся читаемой: новый плагин считает отсутствие набора пустым
 *  списком, а старый плагин незнакомый ключ игнорирует и работает по [stateEnum].
 */
@Serializable
internal data class ComposeComponentMeta(
    val componentName: String,
    val qualifiedName: String,
    val resolvedTypes: List<String>,
    val params: List<ComposeParameterMeta>,
    val stateEnum: ComposeStateEnum?,
    val stateEnums: List<ComposeStateEnum>?,
    val packageName: String = "",
    val styleQualifiedName: String = "",
    val builderFunName: String = "",
    @Transient
    val sourceFile: KSFile? = null,
)

@Serializable
internal data class ComposeParameterMeta(
    val type: String,
    val id: String,
    val methodName: String,
    val paramName: String,
    val paramQualifiedType: String,
    val paramSimpleType: String,
    val valueQualifiedType: String,
    val group: String,
    val values: List<ComposeEnumValueInfo> = emptyList(),
    val deprecated: ComposeDeprecatedMeta? = null,
)

/**
 * Пометка свойства устаревшим (`@ApiDeprecated`).
 * Поле `deprecated` пишется в JSON только у помеченных свойств: `null` совпадает с дефолтом
 * и опускается при сериализации (`encodeDefaults = false`).
 */
@Serializable
internal data class ComposeDeprecatedMeta(
    val message: String,
)

@Serializable
internal data class ComposeStateEnum(
    val qualifiedName: String,
    val simpleName: String,
    val values: List<ComposeEnumValueInfo>,
)

@Serializable
internal data class ComposeEnumValueInfo(
    val name: String,
    val configName: String = name,
)
