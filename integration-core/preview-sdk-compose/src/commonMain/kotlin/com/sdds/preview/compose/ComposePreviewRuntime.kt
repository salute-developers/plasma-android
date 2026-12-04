package com.sdds.preview.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.sdds.compose.sandbox.ComposeBaseStory
import com.sdds.compose.uikit.style.Style
import com.sdds.preview.contract.PreviewComponentDescription
import com.sdds.preview.contract.PreviewComponentDescriptionResult
import com.sdds.preview.contract.PreviewContractJson
import com.sdds.preview.contract.PreviewExamplePropertyDescription
import com.sdds.preview.contract.PreviewPayload
import com.sdds.preview.contract.PreviewWarning
import com.sdds.preview.contract.validate
import com.sdds.preview.contract.validateVersion
import com.sdds.sandbox.Property
import com.sdds.sandbox.StoryEntry
import com.sdds.sandbox.UiState
import kotlinx.serialization.decodeFromString
import kotlin.coroutines.cancellation.CancellationException

/** Подготовленный preview, скрывающий конкретные типы story state и style. */
public interface PreparedComposePreview {
    /** Идентификатор исходного render request. */
    public val requestId: String

    /** Предупреждения, которые нужно вернуть вместе с успешным результатом. */
    public val warnings: List<PreviewWarning>
        get() = emptyList()

    /** Фон viewport из `PreviewPayload.surface`, если он задан корректным цветом. */
    public val surfaceBackground: Color?
        get() = null

    /** Отображает подготовленные style и state через существующую story. */
    @Composable
    public fun Content()
}

/** Type-erased binding существующей story и соответствующей style factory. */
public interface ComposePreviewComponent {
    /** Идентификатор компонента из Preview Protocol. */
    public val componentId: String

    /** Описание example properties зарегистрированной story. */
    public val description: PreviewComponentDescription

    /** Проверяет payload, специфичный для компонента (например, типы вложенных стилей), до подготовки темы. */
    public fun validate(payload: PreviewPayload) {}

    /** Подготавливает component-specific state после подготовки общей темы. */
    public fun prepare(payload: PreviewPayload, theme: PreparedComposeTheme): PreparedComposePreview
}

/**
 * Создаёт preview binding без отдельного renderer-класса для компонента.
 * Типы state и style остаются связанными внутри SDK generic implementation.
 */
public fun <State : UiState, S : Style> previewComponent(
    story: ComposeBaseStory<State, S>,
    styleFactory: ComposePreviewStyleFactory<S>,
): ComposePreviewComponent = TypedComposePreviewComponent(story, styleFactory)

/**
 * Создаёт preview binding из type-erased истории и фабрики (записи реестра). Совместимость классов стиля
 * истории и фабрики
 * должна быть проверена вызывающим (реестр знает `styleQualifiedName`).
 */
@Suppress("UNCHECKED_CAST")
public fun previewComponentOf(
    componentId: String,
    story: ComposeBaseStory<*, *>,
    styleFactory: ComposePreviewStyleFactory<*>,
): ComposePreviewComponent = TypedComposePreviewComponent(
    story as ComposeBaseStory<UiState, Style>,
    styleFactory as ComposePreviewStyleFactory<Style>,
    componentId,
)

/**
 * Собирает компоненты preview из записей реестра историй и сгенерированных фабрик по `componentId`.
 *
 * Запись без фабрики пропускается: такой компонент не регистрируется, а payload для него получит `component_not_found`.
 * Если класс стиля истории не совпал с классом стиля фабрики или не определён, бросается [IllegalStateException]:
 * это ошибка сборки плагина, а не пользовательского payload.
 */
public fun previewComponentsFrom(
    entries: List<StoryEntry>,
    factories: Map<String, GeneratedStyleFactory<*>>,
): List<ComposePreviewComponent> = entries.mapNotNull { entry ->
    val factory = factories[entry.componentId] ?: return@mapNotNull null
    check(entry.styleQualifiedName == factory.styleQualifiedName) {
        "История ${entry.componentId} строит стиль ${entry.styleQualifiedName}, а фабрика ${factory.styleQualifiedName}"
    }
    val story = checkNotNull(entry.story as? ComposeBaseStory<*, *>) {
        "История ${entry.componentId} не является ComposeBaseStory"
    }
    previewComponentOf(entry.componentId, story, factory)
}

/** Общий runtime: JSON decode, theme preparation и выбор binding по component ID. */
public class ComposePreviewRuntime(
    private val assetResolver: PreviewAssetResolver,
    private val fontFamilyFactory: LoadedFontFamilyFactory,
    components: List<ComposePreviewComponent>,
    private val svgIcons: SvgIconFactory? = null,
) {
    private val componentsById = components.associateBy { it.componentId }

    /** Полностью подготавливает очередной payload для Compose rendering. */
    public suspend fun prepare(json: String): PreparedComposePreview {
        val payload = PreviewContractJson.decodeFromString<PreviewPayload>(json)
        payload.validateVersion()?.let { failure -> error(failure.message) }
        val component = requireNotNull(componentsById[payload.component.id]) {
            "Preview component ${payload.component.id} не зарегистрирован"
        }
        payload.validateReferences()
        component.validate(payload)
        val theme = payload.prepareComposeTheme(assetResolver, fontFamilyFactory)
            .withIcons(PreviewIconRegistry().withSources(loadSvgIcons(payload)))
        return component.prepare(payload, theme)
    }

    /**
     * SVG-иконки из `assets` payload (`icon:<имя>`). Иконка, которую не удалось загрузить или разобрать, пропускается:
     * дальше она даёт обычное предупреждение `unknown_icon`.
     */
    @Suppress("TooGenericExceptionCaught") // Любая ошибка одной иконки (кроме отмены) не должна прерывать render.
    private suspend fun loadSvgIcons(payload: PreviewPayload): Map<String, com.sdds.compose.uikit.ImageSource> {
        val factory = svgIcons ?: return emptyMap()
        val result = HashMap<String, com.sdds.compose.uikit.ImageSource>()
        payload.assets
            .filter { it.type == com.sdds.preview.contract.PreviewAssetType.SVG && it.id.startsWith(ICON_ASSET_PREFIX) }
            .forEach { asset ->
                try {
                    result[asset.id.removePrefix(ICON_ASSET_PREFIX)] = factory.create(assetResolver.resolve(asset))
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (_: Throwable) {
                    // Иконка останется неизвестной. Ошибка JS-промиса в Kotlin/Wasm — `Throwable`, а не `Exception`.
                }
            }
        return result
    }

    /** Возвращает описание зарегистрированного component без изменения render state. */
    public fun describe(componentId: String, requestId: String): PreviewComponentDescriptionResult {
        if (requestId.isBlank()) {
            return PreviewComponentDescriptionResult.Failure(
                requestId = requestId,
                code = "invalid_request",
                message = "requestId не должен быть пустым",
            )
        }
        val component = componentsById[componentId] ?: return PreviewComponentDescriptionResult.Failure(
            requestId = requestId,
            code = "unknown_component",
            message = "Preview component $componentId не зарегистрирован",
        )
        return runCatching { component.description }
            .fold(
                onSuccess = { PreviewComponentDescriptionResult.Success(requestId, it) },
                onFailure = {
                    PreviewComponentDescriptionResult.Failure(
                        requestId = requestId,
                        code = "invalid_description",
                        message = it.message ?: "Component description не прошло validation",
                    )
                },
            )
    }
}

private class TypedComposePreviewComponent<State : UiState, S : Style>(
    private val story: ComposeBaseStory<State, S>,
    private val styleFactory: ComposePreviewStyleFactory<S>,
    override val componentId: String = story.component.value,
) : ComposePreviewComponent {
    override val description: PreviewComponentDescription by lazy {
        PreviewComponentDescription(
            componentId = componentId,
            storyId = componentId,
            properties = story.propertiesProducer.getProperties(story.defaultState)
                .filter { it.enabled && it.name != "variant" && it.name != "appearance" }
                .map(Property<*>::toPreviewDescription),
        ).also { description ->
            val errors = description.validate()
            require(errors.isEmpty()) { errors.joinToString() }
        }
    }

    override fun validate(payload: PreviewPayload) {
        (styleFactory as? GeneratedStyleFactory<*>)
            ?.validateNestedStyles(payload, payload.component.properties, "$.component.properties")
    }

    override fun prepare(payload: PreviewPayload, theme: PreparedComposeTheme): PreparedComposePreview {
        val state = payload.example.applyToState(
            defaultState = story.defaultState,
            propertiesProducer = story.propertiesProducer,
            stateTransformer = story.stateTransformer,
        )
        return TypedPreparedComposePreview(payload, theme, story, styleFactory, state)
    }
}

internal fun Property<*>.toPreviewDescription(): PreviewExamplePropertyDescription = when (this) {
    is Property.StringProperty -> PreviewExamplePropertyDescription.StringProperty(name, value)
    is Property.BooleanProperty -> PreviewExamplePropertyDescription.BooleanProperty(name, value)
    is Property.IntProperty -> PreviewExamplePropertyDescription.IntProperty(name, value)
    is Property.FloatProperty -> PreviewExamplePropertyDescription.FloatProperty(name, value)
    is Property.SingleChoiceProperty ->
        PreviewExamplePropertyDescription.SingleChoiceProperty(name, value, variants)
}

private class TypedPreparedComposePreview<State : UiState, S : Style>(
    private val payload: PreviewPayload,
    private val theme: PreparedComposeTheme,
    private val story: ComposeBaseStory<State, S>,
    private val styleFactory: ComposePreviewStyleFactory<S>,
    private val state: State,
) : PreparedComposePreview {
    override val requestId: String = payload.requestId
    override val warnings: List<PreviewWarning> = (styleFactory as? GeneratedStyleFactory<*>)
        ?.let { factory ->
            payload.collectWarnings(factory.warningRules, hasIcon = theme::hasIcon) { id ->
                factory.registry[id]?.warningRules
            }
        }
        ?: payload.collectWarnings(PreviewWarningRules(styleFactory::supportsState))
    override val surfaceBackground: Color? = payload.surface?.background?.toComposeColorOrNull()

    @Composable
    override fun Content() {
        val style = styleFactory.create(payload, theme)
        // Story меняют состояние на нажатиях через StateOwner; в preview его даёт локальный владелец.
        val onExampleChange = LocalPreviewExampleChange.current
        val owner = remember(payload.requestId) {
            PreviewStateOwner(state) { changed ->
                onExampleChange(story.propertiesProducer.getProperties(changed).exampleValues())
            }
        }
        DisposableEffect(owner) {
            story.attachStateOwner(owner)
            onDispose { story.detachStateOwner(owner) }
        }
        val current by owner.uiState.collectAsState()
        val factories = (styleFactory as? GeneratedStyleFactory<*>)?.registry.orEmpty()
        // Стили и текст по умолчанию вспомогательных элементов истории (как тема песочницы), если клиент их передал.
        ProvideHostDefaults(payload, theme, factories) {
            Box {
                with(story) { Content(style, current) }
            }
        }
    }
}
