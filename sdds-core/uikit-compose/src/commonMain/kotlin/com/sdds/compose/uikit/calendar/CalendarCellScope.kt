package com.sdds.compose.uikit.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import com.sdds.compose.uikit.CalendarType
import com.sdds.compose.uikit.GridItemRole
import com.sdds.compose.uikit.Text

/**
 * Всё, что вызывающий код знает об ячейке сетки: и когда рисует её содержимое, и когда собирает
 * её описание для доступности.
 *
 * Один тип на все уровни календаря (design.md, Decision 18/20): одинаково нужны и день месяца,
 * и месяц года, и четверть, и год окна, поэтому канал один и внутренняя модель периодов наружу
 * не выходит. Конструктор закрыт: поля добавляет только библиотека, вызывающий код обязан
 * оставаться готовым к этому (новый параметр слота или колбэка ломал бы его код).
 *
 * Кроме [label] текстов здесь нет — локализации в компоненте нет, подписи приходят параметрами
 * [com.sdds.compose.uikit.Calendar] (design.md, Decision 13). Чужих данных здесь тоже нет:
 * события и всё остальное содержимое вызывающий код замыкает сам (design.md, Decision 20).
 *
 * @property date Дата ячейки: сам день на уровне [CalendarType.Days], первый день периода на
 * уровнях [CalendarType.Months], [CalendarType.Quarters] и [CalendarType.Years]. Год, месяц и
 * номер четверти берутся из неё.
 * @property label Подпись, которая рисуется в ячейке по умолчанию («19», «Ноя», «QIII», «2026»).
 * @property role Роль ячейки в текущем выборе — та же, по которой ей выбрана форма и фон.
 * @property isToday Ячейка совпадает с переданной «сегодняшней» датой: у уровней периодов всегда
 * `false`, «сегодня» — понятие сетки дней.
 * @property isOutOfPeriod Ячейка не относится к периоду страницы: для дней это «хвост» соседнего
 * месяца ([CalendarDay.isOutOfMonth]), для периодов — месяц, четверть
 * или год за границами листания.
 * @property type Уровень сетки, в котором нарисована ячейка.
 */
@Immutable
class CalendarCellScope internal constructor(
    val date: DayDate,
    val label: String,
    val role: GridItemRole,
    val isToday: Boolean,
    val isOutOfPeriod: Boolean,
    val type: CalendarType,
) {

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CalendarCellScope) return false

        if (date != other.date) return false
        if (label != other.label) return false
        if (role != other.role) return false
        if (isToday != other.isToday) return false
        if (isOutOfPeriod != other.isOutOfPeriod) return false
        if (type != other.type) return false

        return true
    }

    override fun hashCode(): Int {
        var result = date.hashCode()
        result = 31 * result + label.hashCode()
        result = 31 * result + role.hashCode()
        result = 31 * result + isToday.hashCode()
        result = 31 * result + isOutOfPeriod.hashCode()
        result = 31 * result + type.hashCode()
        return result
    }
}

/**
 * Содержимое ячейки по умолчанию: её подпись [CalendarCellScope.label] — ровно то, что рисовала
 * ячейка до появления контент-слота.
 *
 * Публично ровно затем, чтобы содержимое можно было **добавить** к типовому виду, а не переписать
 * его (design.md, Decision 20):
 *
 * ```kotlin
 * cellContent = { cell ->
 *     Box(
 *         modifier = Modifier
 *             .fillMaxSize()
 *             .calendarEventIndicators(brushes = eventsByDay[cell.date].orEmpty()),
 *         contentAlignment = Alignment.Center,
 *     ) {
 *         cell.DefaultCellContent()
 *     }
 * }
 * ```
 *
 * Отдельных размеров и цвета у подписи нет: ячейка центрирует контент сама и оборачивает его
 * своим стилем текста и кистью цвета (см. `cellContent` у [com.sdds.compose.uikit.CalendarGrid]).
 */
@Composable
fun CalendarCellScope.DefaultCellContent() {
    Text(
        text = label,
        maxLines = 1,
    )
}
