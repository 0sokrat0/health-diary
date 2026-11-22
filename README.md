# Дневник воды и сна

Итоговый проект по мобильной разработке, вариант 24. Автор: Кобелев Даниил Дмитриевич, 4ИСИП-423.
Приложение для Android: учёт воды, сна и самочувствия, графики за неделю, рекомендации.

## Что внутри

| Раздел | Что делает |
|---|---|
| Приветствие | три страницы: вода, сон, самочувствие; показывается один раз |
| Сегодня | приветствие по времени суток, серия дней, кольцо воды с кнопками +150/+250/+500 мл, кольцо сна с ползунком и оценкой, пять рожиц самочувствия, совет на день |
| Статистика | серия, итоги недели, три графика с пунктиром нормы; нажатие на столбик показывает день |
| Профиль | вес со счётчиком, из него считается норма воды: 30 мл на килограмм, число стаканов |

## Стек

Kotlin, Jetpack Compose, Material 3 (стандартная тема с одним акцентом), Room, Compose Animation
(кольца, столбики по очереди, смена разделов и цифр), Coil (картинка шапки), Lottie Compose (капля).

## Модули

Структура по образцу nowinandroid: приложение собирает независимые функции из общих модулей.

```
app                  MainActivity, нижняя навигация, приветствие
core/data            Room, HealthRepository, рекомендации и серия дней, тест
core/ui              тема, кольцо, рожицы, график, карточка, капля Lottie
feature/today        TodayViewModel, TodayScreen
feature/stats        StatsViewModel, StatsScreen
feature/profile      ProfileViewModel, ProfileScreen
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
