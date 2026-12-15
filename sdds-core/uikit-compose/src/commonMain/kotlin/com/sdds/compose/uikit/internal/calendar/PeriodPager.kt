package com.sdds.compose.uikit.internal.calendar

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Оболочка «статичный заголовок + горизонтальный пейджер периодов».
 *
 * Заголовок рисуется **над** пейджером и не двигается при свайпе (design.md, Decision 8):
 * его содержимое — производная от [PagerState.currentPage], то есть текст меняется,
 * когда страница перелистана. Переиспользуется составным календарём и будущими
 * селекторами периодов (месяцы/четверти/годы).
 *
 * Высоту вьюпорта задаёт не вызывающий код, а остаток предложенного пространства: [Column]
 * сначала измеряет невешенных детей (всё, что положит в [header]), а пейджеру с `weight(1f)`
 * отдаёт оставшееся как жёсткие ограничения (`minHeight == maxHeight`). Считать высоту
 * заголовка наружу незачем: её знает раскладка, а сетка внутри страницы делит полученный
 * остаток на своё число рядов (design.md, Decision 16). Раньше высота страницы считалась
 * функцией от стиля, и любое расхождение этой функции с фактической высотой ряда ломало
 * однородность страниц.
 *
 * [modifier] обязан задать оболочке ограниченную высоту (токен высоты компонента её и даёт):
 * без предложенной высоты делить нечего, остаток нулевой и пейджер схлопывается.
 *
 * @param pagerState Состояние листания.
 * @param modifier Модификатор оболочки; отвечает за её размеры.
 * @param header Статичный слот заголовка; читает текущую страницу через [pagerState].
 * @param pageContent Содержимое одной страницы.
 */
@Composable
internal fun PeriodPager(
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    header: @Composable () -> Unit = {},
    pageContent: @Composable (page: Int) -> Unit,
) {
    Column(modifier = modifier) {
        header()
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) { page ->
            pageContent(page)
        }
    }
}
