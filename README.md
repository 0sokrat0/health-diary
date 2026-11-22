# Дневник воды и сна

Итоговый проект по мобильной разработке, вариант 24. Автор: Кобелев Даниил Дмитриевич, 4ИСИП-423.
Приложение для Android: учёт воды, сна и самочувствия, графики за неделю, рекомендации.

## Что внутри

| Раздел | Что делает |
|---|---|
| Приветствие | три страницы с анимированными эмодзи: вода, сон, самочувствие; показывается один раз |
| Сегодня | приветствие по времени суток, кольцо воды с кнопками +150/+250/+500 мл, кольцо сна с ползунком и оценкой, пять настроений, совет на день |
| Статистика | три графика за неделю с пунктиром нормы; нажатие на столбик показывает день |

Норма воды 2000 мл, норма сна 7 часов.

## Стек

Kotlin, Jetpack Compose, Material 3 (стандартная тема с одним акцентом), Room, Compose Animation
(кольца, столбики по очереди, смена разделов), Coil (картинка шапки), Lottie Compose (анимированные эмодзи),
Material Icons Extended (иконки кнопок и навигации).

## Модули

Структура по образцу nowinandroid: приложение собирает независимые функции из общих модулей.

```
app                  MainActivity, нижняя навигация, приветствие
core/data            Room, HealthRepository, рекомендации, тест
core/ui              тема, кольцо, график, карточка, Lottie-иконка, настроения
feature/today        TodayViewModel, TodayScreen
feature/stats        StatsViewModel, StatsScreen
```

Экраны знают только `core`, друг о друге не знают. Данные берут из одного `HealthRepository`.

## Сборка и запуск

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
echo "sdk.dir=$HOME/Library/Android/sdk" > local.properties
gradle testDebugUnitTest assembleDebug   # тест в core/data
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Готовый APK лежит в `release/`, скриншоты с телефона в `screenshots/`.
Путь к проекту не должен содержать запятых: Kotlin делит по ним classpath.

## Источники ресурсов

- Анимированные эмодзи: [Noto Emoji Animation](https://googlefonts.github.io/noto-emoji-animation/), Google, лицензия CC BY 4.0 (файлы в `core/ui/src/main/res/raw`).
- Иконки: Material Icons, Google, лицензия Apache 2.0.
- Баннер нарисован для проекта.
