## Why

В вертикальном режиме `Tabs` (`sdds-core/uikit-compose`) сторона, к которой прижаты разделитель и индикатор выбранного таба, зашита в код как «начало» и нигде не настраивается:

- индикатор: `internal/tabs/TabIndicator.kt:74` — `Offset(0f, indicatorMainAxisOffset)`, ширина = `dimensions.indicatorThickness`;
- разделитель: `internal/tabs/measure/VerticalMeasurePolicy.kt:75` — `dividerPlaceable?.placeRelative(0, startButtonHeight)`;
- вызовов отрисовки индикатора для вертикали три: `internal/tabs/container/VerticalTabsContainer.kt:135` (`RegularColumn`), `:221` (`AutoStretchScrollableColumn`), `:306` (`ShowMoreColumn`).

Публичной ручки нет ни в `Tabs(...)`, ни в `TabsStyle`: стиль знает `orientation`, `dividerEnabled`, `indicatorEnabled`, `dividerStyle`, `indicatorShape`, `colors.indicatorColor`, но не сторону. макеты боковой навигации требуют обратное расположение — линия и выступ у правой границы контейнера (сверялось по Figma: hairline идёт по всей высоте области табов, исключая кнопки перемотки; правые края линии и индикатора совпадают, индикатор перекрывает линию).

Дополнительно вскрыты два дефекта, которые мешают просто перенести отрисовку:

1. **Порядок отрисовки.** В `VerticalMeasurePolicy.layout {}` контейнер размещается раньше разделителя (`:66-75`), значит divider рисуется поверх индикатора и при совместной стороне режет его на свою толщину.
2. **Разное поведение в RTL.** Разделитель ставится через `placeRelative` и зеркалится, а индикатор рисуется абсолютным `drawOutline` (`TabIndicator.kt:89-96`) — в RTL divider уходит вправо, а индикатор остаётся слева.
3. Попутно: при `indicatorThickness == Dp.Unspecified` вертикальный индикатор получает ширину, равную **высоте** контейнера (`TabIndicator.kt:62-67` + `:85-88`); с выравниванием по правому краю координата становится отрицательной.

## What Changes

- Вводится `enum class TabsIndicatorAlignment { Start, End }` в `Tabs.kt` рядом с `TabsClip`/`TabsOrientation` (конвенция компонента: enum-ы живут в `Tabs.kt`).
- `TabsStyle` получает `val indicatorAlignment: TabsIndicatorAlignment` со **значением по умолчанию `Start` прямо в геттере интерфейса**; `TabsStyleBuilder` — метод `indicatorAlignment(indicatorAlignment)`, `DefaultTabsStyle.Builder.style()` — дефолт `?: TabsIndicatorAlignment.Start`. Геттер с дефолтом выбирается вместо абстрактного свойства, чтобы не ломать source-совместимость внешних реализаторов `TabsStyle` (прецедент — `disclosureIconSource get() = null`).
- Свойство управляет **обоими** элементами: и индикатором, и разделителем. KDoc обязан это фиксировать явно.
- Область действия — только `TabsOrientation.Vertical`; в `Horizontal` значение игнорируется (фиксируется в KDoc и в спеке).
- Индикатор начинает уважать `layoutDirection`, чтобы обе линии зеркалились одинаково.
- Разделитель размещается **до** контейнера табов, то есть уходит под них: индикатор остаётся непрерывным, правые края линии и выступа совпадают.
- Обе линии привязываются к краю контейнера табов (фактической ширины самого широкого таба), а не к доступной ширине родителя: `End` не меняет измеренные размеры компонента.
- Исправляется разрешение `indicatorThickness == Dp.Unspecified` для вертикали.
- **Изменение обратно совместимо**: дефолт `Start` воспроизводит текущий рендер 1-в-1, поэтому все существующие вызовы, сгенерированные стили брендов и скриншотные эталоны не меняются.

## Capabilities

### New Capabilities

- `tabs-compose-vertical-alignment`: сторона расположения разделителя и индикатора выбранного таба в вертикальном режиме `Tabs` — новый enum, свойство и метод билдера `TabsStyle`, привязка обеих линий к общему краю, согласованный z-порядок и одинаковое зеркаление в RTL, регрессионная защита поведения по умолчанию.

### Modified Capabilities

- Существующие спеки не затрагиваются: требований, описывающих сторону линий у `Tabs`, в `openspec/specs/` нет (ближайшая — `tab-bar-compose-motion`, про другой компонент). Изменение аддитивно и не меняет поведение при значении по умолчанию.

## Impact

- **`sdds-core`**:
  - `uikit-compose` — правки только здесь: `Tabs.kt` (новый enum), `TabsStyle.kt` (свойство + метод билдера + `DefaultTabsStyle`), `internal/tabs/TabIndicator.kt` (сторона + `layoutDirection` + разрешение `Dp.Unspecified`), `internal/tabs/measure/VerticalMeasurePolicy.kt` (X разделителя относительно края контейнера табов, порядок отрисовки), `internal/tabs/container/VerticalTabsContainer.kt` (проброс стороны в три вызова индикатора), `internal/tabs/BaseTabs.kt` (передача стороны в measure-policy).
  - BCV-бейзлайны: `api/android/uikit-compose.api` и `api/jvm/uikit-compose.api` — новый enum-класс, getter интерфейса (плюс запись в `TabsStyle$DefaultImpls`) и метод билдера; общий `api/uikit-compose.api` этим прогоном `apiDump` не обновляется и не правится вручную.
  - `plugin_theme_builder` — изменений кода не требуется: KSP классифицирует enum-параметр как `ParameterType.VALUE` и выносит его значения в мета-JSON (`sdds-core/api-info-ksp/.../ApiInfoProcessorProvider.kt:444-460`), генератор эмитит их через `ValuePropertyMapper`.
  - `sdds-core/uikit` (View-стек) — вне объёма.
- **`integration-core`** — новый тест-кейс не заводится: вертикальный `TabsLVerticalStretchFive` в `uikit-compose-testcases/.../TabsTestCases.kt:184` уже рисует и divider, и индикатор, так что он служит общим контейнером для пары Start/End. Демонстрация новой стороны — doc-сэмпл в `uikit-compose-fixtures/.../samples/tabs/TabsSamples.kt` (там уже собирается вертикальный стиль вручную, строка `:110`). Контрол в песочнице заведён полем `TabsUiState.indicatorAlignment` и применяется обёрткой над стилем варианта (`TabsAlignmentOverride` в `fixtures/stories/tabs/TabsStory.kt`), а не параметром `Tabs(...)`. Reminder: состояние стори принудительно выключает разделитель (`TabsStory.kt:69`), поэтому для просмотра стороны его надо включить тем же контролом.
- **`tokens`** — сгенерированные `styles/tabs/*Styles.kt` НЕ меняются: значение появится в них только после добавления пропса во внешний components-config (`components-name=sdds_serv`, `components-version=0.19.0`). Скриншотные эталоны существующих кейсов остаются валидны (дефолт `Start`); добавляется один новый метод прогона с `End`, запись которого снимается локально.
- **`build-system`** — обновление док-шаблона `docs-template/compose-template/docs/components/TabsUsage.md`: раздел про новую сторону (сейчас про ориентацию там две строки, про divider/сторону — ничего).
- **Публичное API** — аддитивно: `TabsStyle`/`TabsStyleBuilder` + новый public enum. Параметр в `Tabs(...)` сознательно не добавляется (см. design, решение 5).
- **Валидация** — `./gradlew :sdds-core:uikit-compose:apiDump`, затем отдельно `:sdds-core:uikit-compose:apiCheck`; `:sdds-core:uikit-compose:compileDebugKotlinAndroid` / `detektMetadataCommonMain` (spotless-задач у модуля нет); компиляция `:integration-core:uikit-compose-testcases` и `:integration-core:uikit-compose-fixtures`; скриншотный прогон затронутого токена (`:tokens:sdds.serv.compose:verifyRoborazziDebug`).
