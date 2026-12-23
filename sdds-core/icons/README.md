# sdds-icons

Для новых интеграций используйте ресурсы напрямую, например `R.drawable.ic_arrow_back_24`.

## Временный реестр (Deprecated)

`SddsIconRegistry` и `IconSize` предназначены только для одного существующего клиента.
Не используйте этот API в новых интеграциях.

`SddsIconRegistry.resolve(name, size)` возвращает ID drawable или `null`, если имя или размер отсутствует.

```kotlin
import com.sdds.icons.registry.IconSize
import com.sdds.icons.registry.SddsIconRegistry

val drawable = SddsIconRegistry.resolve("arrowBack", IconSize.SIZE_24)
imageView.setImageResource(drawable ?: 0)
```

Доступны `IconSize.SIZE_16`, `IconSize.SIZE_24` и `IconSize.SIZE_36`. Если размер приходит с сервера,
преобразуйте число через `IconSize.fromValue`. Для неподдерживаемого размера метод возвращает `null`.

```kotlin
val drawable = IconSize.fromValue(size)?.let { SddsIconRegistry.resolve(name, it) }
```

## Контракт Android и iOS

[Канонические имена для бэкенда](src/test/resources/canonical-icon-names.txt) — 1 459 имён,
по одному на строку в UTF-8. Для каждого имени доступны размеры 16, 24 и 36.
Релизный тест читает этот файл, сверяет написание с зафиксированным списком iOS
и проверяет точный Android drawable для каждой пары имени и размера.

В текущем Android-реестре ещё 12 имён доступны только в размере 24. Они не входят
в общий список для iOS и Android и не подходят для межплатформенной отправки.

```text
chartBarFill
chartBarOutline
click
hand
hand24Line
handAction24Line
handPointer24Line
handTap24Line
volumeDashFill
volumeDashOutline
volumeLevel3Fill
volumeLevel3Outline
```

Бэкенд передаёт точное значение `SDDSIcons.IconName.rawValue` в `lowerCamelCase`.
Размер передаётся отдельно числом. Пример сообщения для обеих платформ

```json
{"name": "arrowBack", "size": 24}
```

Поиск через `resolve` и `IconName(name:)` допускает разный регистр. Используйте каноническое
написание при сериализации. Учитывайте исключения, например `qrCode`, `co2` и `pressure25`.
Имена Web могут отличаться, например `CloseOutline` вместо `close`.
Автоматической замены начертания или размера нет.

[Снимок контракта](src/test/resources/ios-icon-names.tsv) содержит имя iOS и базовое имя
Android drawable без размера. Источник — [IconName в plasma-ios](https://github.com/salute-developers/plasma-ios/blob/f3a6b3c03ce0ffc0d98719738826bf5d3d6d3494/SDDSIcons/Generated/Assets.swift#L4534).
При обновлении SDDSIcons синхронизируйте TXT и первый столбец TSV с `IconName.allCases`, проверьте соответствия
во втором столбце и обновите ревизию и число имён в `IosIconContractTest`.
Тест проверяет каждое имя для всех размеров без доступа к репозиторию iOS.

## Размер приложения

Реестр ссылается на drawable напрямую. Дополнительные правила R8 и `tools:keep` не требуются.
Поиск по динамическому имени и размеру может сохранить в APK весь набор иконок.
Если иконка известна при сборке, используйте прямую ссылку, например `R.drawable.ic_arrow_back_24`.

## Обновление реестра

При изменении набора XML обновите файлы пакета `com.sdds.icons.registry.internal` — `IconRegistry16.kt`, `IconRegistry24.kt`
и `IconRegistry36.kt`. Ключ для `ic_arrow_back_24` — `arrowback`. Для шести пар имён
SbBoom и SbBox используется вариант с префиксом `sb_`, как в Compose.
Проверить соответствие всех XML и реестра можно из корня репозитория.

```sh
./gradlew -p sdds-core :icons:testDebugUnitTest
```
