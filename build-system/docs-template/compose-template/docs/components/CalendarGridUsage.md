---
title: CalendarGrid
---

Сетка одного месяца: шесть рядов по семь равных ячеек, всегда шесть рядов — месяцы в четыре и пять рядов добиваются днями соседних месяцев. Компонент презентационный: выбора, листания и арифметики внутри нет, наружу идут клик `onDayClick`, наблюдатель о тапе `onCellClick`, селекция `selection`, доступность дня `isDayEnabled`, контент-слот `cellContent` и описание для доступности `cellContentDescription`. «Сегодня» приходит параметром `today`.

`onCellClick` ничего не решает: он вызывается ровно один раз и раньше `onDayClick`, поэтому его `role` показывает выбор таким, каким он был до тапа, а права вето у наблюдателя нет. Недоступный день не сообщает о себе вовсе. Правил выбора у сетки нет, поэтому о тапе по доступной ячейке она сообщает всегда; в [Calendar](CalendarUsage.md) тот же канал идёт рядом с правилами выбора — пример и подробности там, в разделе «Тап по ячейке».

В приложениях сетка обычно используется через [Calendar](CalendarUsage.md), где она — страница листания уровня дней. Публичной её сделали потому, что у неё собственный генерируемый стиль: оформить её можно и отдельно от календаря, задав `CalendarStyle.gridStyle(...)`.

## Примеры использования

Сетка месяца с одиночным выбором. Высоту нужно ограничить — строки делят предложенное пространство шестью равными долями:

```kotlin
// @sample: com/sdds/compose/uikit/fixtures/samples/calendar/CalendarGrid_Simple.kt
```

<!-- @screenshot: com.sdds.compose.uikit.fixtures.samples.calendar.CalendarGrid_Simple -->

Начало недели задаётся самой датой месяца — `CalendarMonth.of(year, month, weekStartDay)`.

## Выбор диапазона

Диапазон приходит одним значением `DaySelection` (`Single`, `PendingRange` или `Range`), роли ячеек (`GridItemRole.RangeStart`/`RangeMiddle`/`RangeEnd`) компонент вычисляет сам и по ним подбирает скругления: внешние — `cellExternalShape`, внутренние — `cellInternalShape`. Однодневный и незакрытый выбор рисуется ролью `Single`, отдельной роли для него нет.

```kotlin
// @sample: com/sdds/compose/uikit/fixtures/samples/calendar/CalendarGrid_RangeSelection.kt
```

## Недоступные дни

`isDayEnabled` помечает дни, которые нельзя выбрать: такой день приглушён стилевым `disabledAlpha` и не вызывает `onDayClick` — ни выбора, ни перелистывания, если сетка стоит внутри календаря. Форма канала на совести вызывающего кода: множество дат или условие; ни списка, ни множества в API сетки нет.

Правил выбора у сетки нет тоже: запрет закрыть диапазон через недоступный день — забота вызывающего кода (в [Calendar](CalendarUsage.md) это встроенное правило перехода выбора).

```kotlin
// @sample: com/sdds/compose/uikit/fixtures/samples/calendar/CalendarGrid_UnavailableDays.kt
```

## Содержимое ячейки и описание для доступности

Содержимое ячейки задаёт вызывающий код через `cellContent`, типовой случай рисует `DefaultCellContent()`. Высота ряда жёсткая, поэтому контент обязан в неё помещаться; выход за границу колонки не обрезается. Индикаторы событий — публичный `Modifier.calendarEventIndicators(brushes…)`, его геометрия берётся из `CalendarGridStyle.dimensions`.

```kotlin
// @sample: com/sdds/compose/uikit/fixtures/samples/calendar/CalendarGrid_CellContentDescription.kt
```

## Стиль CalendarGrid

В большинстве случаев можно использовать готовые сгенерированные стили, а при необходимости создать собственный стиль через соответствующий builder. Подробнее о том, как работают `Style`, `StyleBuilder` и stateful-параметры стиля, см. в разделе [Стилизация компонентов](../theme/Styles.md).

<!-- @style-api -->

Значения адресуются наборами состояний: `InteractiveState.Selected`, роли диапазона `GridItemRole.*` и флаги `GridItemExtraState.Current`, `GridItemExtraState.OutOfPeriod`. Подходящим считается набор, который целиком содержится в состояниях ячейки; при равенстве длины выигрывает тот, что объявлен раньше. Токена размера ячейки в стиле нет — геометрия ячейки производна от размеров календаря.

### Создание стиля с помощью builder()

```kotlin
// @sample: com/sdds/compose/uikit/fixtures/samples/calendar/CalendarGrid_Style.kt
```
