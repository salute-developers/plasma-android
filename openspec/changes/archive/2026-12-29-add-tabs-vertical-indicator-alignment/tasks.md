## 0. Baseline

- [x] 0.1 Рабочее дерево по tabs чистое (`git status`); базлайном служат уже закоммиченные вертикальные эталоны `tokens/sdds.serv.compose/screenshots-compose/testTabsLVerticalStretchFive_{light,dark}.png`, `testTabsMVerticalTwentyIconStartValueHasActionCounter_{light,dark}.png`, `testIconTabsMVerticalFiveHasActionStretchCounter_*`, `testIconTabsXsVerticalScrollCounter_*` — сравнение после пересъёмки покажет любой непреднамеренный сдвиг
- [x] 0.2 Горизонтальный путь z-порядка не затрагивается по построению: divider переносится только в `VerticalMeasurePolicy`, `HorizontalMeasurePolicy` не меняется; контроль — отсутствие диффов на горизонтальных эталонах (п. 6.5)

## 1. Публичный API — sdds-core/uikit-compose

- [x] 1.1 `Tabs.kt`: добавить `enum class TabsIndicatorAlignment { Start, End }` рядом с `TabsClip`/`TabsOrientation`, KDoc: логическая сторона; управляет **и** индикатором, **и** разделителем; действует только при `TabsOrientation.Vertical`
- [x] 1.2 `TabsStyle.kt`: в интерфейс `TabsStyle` добавить `val indicatorAlignment: TabsIndicatorAlignment` с геттером по умолчанию `get() = TabsIndicatorAlignment.Start` и KDoc про обе линии, про игнорирование в горизонтали и про зеркало в RTL
- [x] 1.3 `TabsStyle.kt`: в `TabsStyleBuilder` добавить `fun indicatorAlignment(indicatorAlignment: TabsIndicatorAlignment): TabsStyleBuilder` с KDoc
- [x] 1.4 `TabsStyle.kt`: в `DefaultTabsStyle` — конструкторное поле, в `DefaultTabsStyle.Builder` — nullable-поле и метод-сеттер; в `style()` — `indicatorAlignment = indicatorAlignment ?: TabsIndicatorAlignment.Start`
- [x] 1.5 Параметр в `Tabs(...)` НЕ добавлять (решение 5 в design.md) — проверено, KDoc `Tabs` новой возможности не обещает

## 2. Внутренний слой — sdds-core/uikit-compose/internal/tabs

- [x] 2.1 `TabIndicator.kt`: добавить параметр `alignment: TabsIndicatorAlignment`; координату по поперечной оси для `Vertical` вычислять как `0f` для `Start` и `size.width - indicatorCrossAxisSize` для `End` с учётом `layoutDirection` (`Rtl` меняет сторону), потому что `drawOutline` не зеркалируется
- [x] 2.2 `TabIndicator.kt`: исправить разрешение неразрешённой толщины — `indicatorCrossAxisSize` при `Dp.Unspecified` брать из поперечного размера соответствующей ориентации (горизонталь — `size.height`, вертикаль — `size.width`) вместо безусловного `size.height`; итоговый X ограничить снизу `0f`. Расчёт стороны и толщины вынесен в `resolveCrossAxisSize`/`resolveCrossAxisOffset`: иначе `tabIndicator` переваливает за порог `CyclomaticComplexMethod` (15), а саппрессинг поверх существующего `@Suppress("LongMethod")` прятал бы рост сложности
- [x] 2.3 `VerticalTabsContainer.kt`: пробросить `style.indicatorAlignment` во все три вызова `tabIndicator` — `RegularColumn`, `AutoStretchScrollableColumn`, `ShowMoreColumn`
- [x] 2.4 `VerticalMeasurePolicy.kt`: X разделителя на конце считается от края табов — `contentX + contentWidth - dividerWidth` (`contentX` поднят над размещением), а не от ширины компонента. Растягивание колонки на доступную ширину (`fillWidthForEndAlignment` в `VerticalTabsContainer`) из реализации убрано: в песочнице оно растягивало компонент вместе с фоном и зоной нажатия и уводило линию к соседнему контенту (см. решение 3 в design.md). Цепочки модификаторов во всех трёх ветках остаются побитово прежними
- [x] 2.5 `VerticalMeasurePolicy.kt`: принимать сторону в конструкторе; X разделителя — `0` для `Start`, для `End` — формула из п. 2.4 (размещение остаётся через `placeRelative`, чтобы зеркало в RTL совпало с индикатором); вертикальное размещение (y = высота start-кнопки, охват = высота контента) не менять
- [x] 2.6 `VerticalMeasurePolicy.kt`: перенести `dividerPlaceable?.placeRelative(...)` выше размещения контейнера, чтобы divider рисовался под табами и индикатор оставался непрерывным
- [x] 2.7 `BaseTabs.kt`: конструировать `VerticalMeasurePolicy(indicatorAlignment = style.indicatorAlignment)` и добавить сторону в ключ `remember`; `HorizontalMeasurePolicy` не трогать

## 3. BCV — sdds-core/uikit-compose

- [x] 3.1 `./gradlew :sdds-core:uikit-compose:apiDump` — прошло, обновились только `api/android/uikit-compose.api` и `api/jvm/uikit-compose.api` (по 11 строк: enum, геттер интерфейса, `DefaultImpls`, метод билдера)
- [x] 3.2 `./gradlew :sdds-core:uikit-compose:apiCheck` — прошёл зелёным после дампа. Общий `api/uikit-compose.api` не трогать: последние API-change коммиты (например `cb222651b`) правят только android/jvm-дампы

## 4. Тест-кейсы и песочница — integration-core

- [x] 4.1 Новый тест-кейс НЕ заводится: `TabsLVerticalStretchFive` (`TabsTestCases.kt:184`) уже вертикальный с `dividerEnabled = true` и `indicatorEnabled = true` — он и есть «тот же контейнер» для пары Start/End. Остальные вертикальные кейсы divider не показывают (`TabsMVerticalTwentyIconStartValueHasActionCounter` передаёт `dividerEnabled = false`) и остаются чистым регрессом на `Start`
- [x] 4.2 `uikit-compose-fixtures/src/androidMain/.../samples/tabs/TabsSamples.kt`: в doc-сэмпл `Tabs_Style` добавлен `.indicatorAlignment(TabsIndicatorAlignment.End)` рядом с `.orientation(TabsOrientation.Vertical)` — компилируется без внешнего конфига ДС
- [x] 4.3 Переключатель стороны в песочнице заведён полем `TabsUiState.indicatorAlignment` (контрол генерирует KSP из `@StoryUiState`) и применяется обёрткой `TabsAlignmentOverride` над стилем варианта (`fixtures/stories/tabs/TabsStory.kt`). Параметр `indicatorAlignment` в `Tabs(...)`/`BaseTabs` не заводим: доходит он только до `VerticalMeasurePolicy`, а индикатор и ширина колонки читаются из стиля — линия и индикатор едут по разные стороны. Reminder: состояние стори принудительно выключает разделитель (`dividerEnabled = state.dividerEnabled`, `TabsStory.kt:69`), поэтому для просмотра стороны его надо включить тем же контролом

## 5. Документация

- [x] 5.1 `build-system/docs-template/compose-template/docs/components/TabsUsage.md`: раздел `## TabsIndicatorAlignment` по образцу `## TabsOrientation`, с указанием, что в `Horizontal` значение игнорируется и что сторона общая для divider и индикатора
- [x] 5.2 Отдельная секция `@sample`/`@screenshot` для новой стороны не заводится: значение показано внутри существующего сэмпла `Tabs_Style`, который уже попадает в документацию стиля (п. 4.2)
- [x] 5.3 Формулировки KDoc (1.1-1.3) сверены с доком; KDoc `TabsStyle.dividerEnabled`/`indicatorEnabled` дополнены ссылкой на `indicatorAlignment`

## 6. Скриншотная приёмка — tokens

- [x] 6.1 Пара «тот же контейнер, Start vs End» заводится одним новым методом в `tokens/sdds.serv.compose/src/androidUnitTest/.../ComposeTabsScreenshotTest.kt`: `testTabsLVerticalStretchFiveIndicatorAlignmentEnd` берёт тот же кейс `TabsLVerticalStretchFive` и стиль `TabsDefault.L.Vertical.builder.indicatorAlignment(TabsIndicatorAlignment.End).style()` (`BuilderWrapper.builder` публичный — `sdds-core/uikit-compose/.../style/Style.kt:45-51`). Роль Start-эталона играет существующий `testTabsLVerticalStretchFive`, поэтому второй снимок «для сравнения» не нужен, а состояние билдера между методами не протекает — билдер вызывается заново
- [x] 6.2 Запись и проверка прогнаны повторно после смены якоря (п. 2.4): `recordRoborazziDebug --tests "…ComposeTabsScreenshotTest.testTabsLVerticalStretchFiveIndicatorAlignmentEnd*"` записал `testTabsLVerticalStretchFiveIndicatorAlignmentEnd_{light,dark}.png`. Снимок разобран по пикселям: размер 460×2249 — ровно как у Start-эталона, то есть компонент не растянут; hairline разделителя занимает колонки 457-459 (правый край 459 — последний пиксел), полоса индикатора на строках выбранного таба — колонки 454-459, то есть выступает наружу на ту же границу и растёт внутрь, как на макете. В Start-эталоле те же линии занимают колонки 0-2 и 0-5 (внешний край 0) — зеркальная картина
- [x] 6.3 В `tokens/sdds-finai-compose` и `tokens/sdds-sbcom-compose` методы НЕ дублируются: их `ComposeTabsScreenshotTest` уже разошлись по покрытию (у sbcom нет ни одного вертикального кейса), а разница в 1-2 dp различается только компаратором эталонов (`changeThreshold = 0.005f`, `integration-core/uikit-compose-testcases/src/androidMain/.../RoborazziConfigCompose.kt:90`) — достаточно одного бренда
- [x] 6.4 После смены якоря прогнаны заново и зелёные: `:sdds-core:uikit-compose:compileDebugKotlinAndroid` + `:sdds-core:uikit-compose:detektMetadataCommonMain`, `:sdds-core:uikit-compose:apiCheck` (публичный API в этом шаге не менялся, пересъёмка дампов не потребовалась), `:integration-core:uikit-compose-fixtures:compileDebugKotlinAndroid` + `:integration-core:uikit-compose-testcases:compileDebugKotlinAndroid` (spotless/ktlint-задач у модулей нет), `:tokens:sdds.serv.compose:verifyRoborazziDebug --tests "com.sdds.serv.ComposeTabsScreenshotTest"` — BUILD SUCCESSFUL, все 32 теста класса
- [x] 6.5 Существующие эталоны не сдвинулись: `git status` по каталогу эталонов показывает ровно два новых файла (`testTabsLVerticalStretchFiveIndicatorAlignmentEnd_{light,dark}.png`) и ни одного изменённого — дефолтный `Start` рисуется побитово как раньше. Отдельно это подтверждено первым verify до записи нового эталона: 30 совпадений и ровно 2 падения, оба на новый метод без снимка
- [x] 6.6a Ручная проверка в песочнице (LTR): переключение стороны контролом `indicatorAlignment` при включённом `dividerEnabled` даёт корректную картину — divider и индикатор на одной вертикали у правого края табов, компонент не растягивается. Подтверждено заказчиком визуально
- [x] 6.6b Проверка RTL: логика зеркалирования проверена локальным временным прогоном в `tokens/sdds.serv.compose` (`CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl)` вокруг того же `TabsLVerticalStretchFive`); четыре комбинации LTR/RTL × Start/End разобраны по пикселям — divider и индикатор каждый раз на одной вертикали и зеркалятся согласованно: LTR Start `0-2` / `0-5`, LTR End `457-459` / `454-459`, RTL Start `457-459` / `454-459`, RTL End `0-2` / `0-5`; MD5 всех четырёх снимков различаются, значит направление реально доходит до composition. Временный тест и его снимки удалены — постоянной пары RTL-эталонов в CI нет (`qualifiers` Roborazzi снимают только light/dark), при необходимости заводится отдельным change

## 7. Границы change (не является незакрытой работой)

Сторона в брендовых темах остаётся `Start`, и это ожидаемое состояние заложенного API, а не дефект: пропса нет во внешнем components-config, поэтому сгенерированные `tokens/*/styles/tabs/*Styles.kt` этим change не пересматриваются — когда пропс появится в конфиге, они перегенерируются сами.

Выбор стороны в макетах Figma подразумевается для `TabIcon`, отдельного стиля или компонента под это в системе нет, поэтому сторона — ответственность потребителя, который собирает стиль через `TabsStyle.builder()`. Сюда же относится симметрия паддингов вертикального `TabItem`: у `TabItemDefault.L.Vertical` стоит `paddingStart(22)/paddingEnd(14)` (`tokens/sdds.serv.compose/.../tabitem/TabItemDefaultStyles.kt:242-250`, `:282-290`); значения живут во внешнем конфиге ДС и правятся там либо на стороне потребителя, а не в этом change.

View-стек (`sdds-core/uikit/src/main/kotlin/com/sdds/uikit/Tabs.kt:1146-1151`, `:1382-1399`) к задаче отношения не имеет: запрос и макеты — только Compose.
