package com.sdds.compose.uikit.internal.grid

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp

/**
 * Оболочка «статичный заголовок + горизонтальный пейджер периодов».
 *
 * Заголовок рисуется **над** пейджером и не двигается при свайпе (design.md, Decision 8):
 * его содержимое — производная от [PagerState.currentPage], то есть текст меняется,
 * когда страница перелистана. Переиспользуется составным календарём и будущими
 * селекторами периодов (месяцы/четверти/годы).
 *
 * Высоту вьюпорта задаёт вызывающий код через [pageHeight]: `HorizontalPager` берёт
 * поперечный размер из входящих ограничений и никогда не считает его по контенту, а
 * [Column] отдаёт дочерним элементам без `weight` неограниченную высоту — без явной
 * высоты вьюпорт схлопывается в ноль и страница не рисуется вовсе. Число рядов знает
 * только вызывающий код (для месяца — `CalendarMonth.ROW_COUNT`, для годового селектора
 * своё), поэтому и высота считается снаружи, а не угадывается здесь.
 *
 * @param pagerState Состояние листания.
 * @param pageHeight Высота одной страницы (= высота вьюпорта); одинакова для всех страниц.
 * @param modifier Модификатор оболочки.
 * @param header Статичный слот заголовка; читает текущую страницу через [pagerState].
 * @param pageContent Содержимое одной страницы.
 */
@Composable
internal fun PeriodPager(
    pagerState: PagerState,
    pageHeight: Dp,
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
                .height(pageHeight),
        ) { page ->
            pageContent(page)
        }
    }
}
