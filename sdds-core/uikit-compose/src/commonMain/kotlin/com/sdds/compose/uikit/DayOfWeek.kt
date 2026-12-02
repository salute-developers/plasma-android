package com.sdds.compose.uikit

/**
 * День недели григорианского календаря.
 *
 * Порядок значений — от понедельника (ISO 8601), он же порядок колонок календаря
 * по умолчанию. Используется и как свойство даты ([DayDate.dayOfWeek]), и как
 * настройка сдвига сетки ([CalendarMonth.weekStartDay]).
 */
enum class DayOfWeek {
    MONDAY,
    TUESDAY,
    WEDNESDAY,
    THURSDAY,
    FRIDAY,
    SATURDAY,
    SUNDAY,
}
