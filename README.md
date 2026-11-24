# Дневник воды и сна

Андроид-приложение, в котором за минуту в день записываешь воду, сон, шаги, самочувствие и лекарства. Из записей считается индекс дня от 0 до 100, есть графики за неделю, напоминания и PDF-отчёт для врача. Итоговый проект по мобильной разработке, вариант 24. Кобелев Даниил, Закирова Эльмира, 4ИСИП-423.

<p>
<img src="screenshots/01_приветствие.png" width="24%">
<img src="screenshots/02_сегодня.png" width="24%">
<img src="screenshots/06_ии_коуч.png" width="24%">
<img src="screenshots/03_статистика.png" width="24%">
</p>

<p>
<img src="screenshots/02a_вода.png" width="24%">
<img src="screenshots/02d_активность.png" width="24%">
<img src="screenshots/02e_вес_и_имт.png" width="24%">
<img src="screenshots/05_лекарства.png" width="24%">
</p>
<p>
<img src="screenshots/04_журнал.png" width="24%">
<img src="screenshots/03_статистика.png" width="24%">
<img src="screenshots/02a_вода.png" width="24%">
</p>

## Что умеет

- **Сегодня.** Вода кнопками +150, +250, +500 мл с отменой последнего стакана, сон ползунком, шаги и кофе, самочувствие от 1 до 5, вес и ИМТ, симптомы и заметка, совет на день.
- **Лекарства.** Время приёма, отметка «принял», напоминание с кнопкой в уведомлении.
- **Журнал.** Все дни, правка любого дня, добавление пропущенного.
- **Статистика.** Графики за неделю, отправка недели в мессенджер, PDF-отчёт за 30 дней.
- **Уведомления.** Вода каждые 3 часа с 9 до 22, самочувствие в 20:00, сон в 22:00, итог вчерашнего дня в 8:30, итоги недели в воскресенье. На воду, самочувствие и лекарства можно ответить кнопкой прямо в уведомлении.
- **Нейросеть.** Расшифровка записей дня и недели через OpenRouter и вкладка «ИИ-коуч»: чат, где можно задать вопрос про сон, воду или самочувствие, ответ строится по записям за неделю. Если нет ключа или сети, блоков нет, а в чате появляется сообщение об ошибке, остальное работает.

Шаги берутся из шагомера телефона и Health Connect (шаги, сон, пульс, тренировки). Из двух значений шагов записывается большее.

## Персонаж и шрифты

Проводник по приложению Люми, добрый призрак. Она здоровается в шапке экрана «Сегодня» (ночью дремлет), встречает в онбординге и в чате, а рядом с её ответами стоит её аватар. Нарисована в коде на `Canvas` (`ui/common/Mascot.kt`), без картинок, поэтому чёткая на любом экране. Настроений четыре: радуется, спит, ликует, думает. Заголовки и крупные числа набраны шрифтом Unbounded, текст шрифтом Nunito, оба с кириллицей и лежат в `res/font`. Карточки сделаны стеклянными (полупрозрачная заливка и светлая кромка на градиентном фоне), нижняя панель размывает контент через Haze. Тема переключается значками в правом верхнем углу экрана «Сегодня»: как в системе, светлая, тёмная; выбор хранится в `SharedPreferences` и проходит весь путь `PreferencesDataSource` → `ProfileRepository` → `MainViewModel` → `HealthTheme`. Иконка приложения и значок уведомлений тоже Люми, уведомления подписаны её именем и окрашены в основной цвет.

## Индекс дня

Складывается из четырёх частей: вода 30 очков (норма 2000 мл), сон 30 (7 часов), шаги 20 (8000), самочувствие 20. Каждая чашка кофе сверх трёх отнимает 5 очков, но не больше 10.

## Как устроен код

Один Gradle-модуль `app`, три слоя по руководству Google «Guide to app architecture»: ui, domain, data. Зависимости идут сверху вниз: ui знает про domain, domain знает про data, data не знает ни про кого. Пакет `app` собирает всё вместе и ни от кого не зависит в обратную сторону.

```
ui  ──▶  domain  ──▶  data
 │          │           │
 │          │           ├─ Room, SharedPreferences
 │          │           ├─ шагомер, Health Connect
 │          │           └─ OpenRouter, PDF
 │          └─ юзкейсы и правила
 └─ экран, ViewModel, UiState
```

### Дерево

```
healthdiary/
├── app/   # композиционный корень
│   ├── AppContainer.kt   # Room, источники и репозитории, создаются один раз
│   ├── HealthDiaryApp.kt   # Application: расписание уведомлений, восстановление напоминаний
│   └── WorkManagerReminders.kt   # реализация MedicineReminders на WorkManager
├── data/   # слой данных
│   ├── device/   # шагомер и Health Connect
│   │   ├── HealthConnectDataSource.kt
│   │   └── StepCounterDataSource.kt
│   ├── local/   # Room и SharedPreferences
│   │   ├── Daos.kt
│   │   ├── Database.kt
│   │   ├── Entities.kt
│   │   └── PreferencesDataSource.kt
│   ├── model/   # модели без Android: Day, Medicine, Intake, ChatMessage, цели, ИМТ
│   │   ├── Bmi.kt
│   │   ├── Goals.kt
│   │   ├── ThemeMode.kt
│   │   └── Models.kt
│   ├── remote/   # клиент OpenRouter через прокси
│   │   └── AiRemoteDataSource.kt
│   ├── report/   # построение PDF
│   │   └── ReportPdf.kt
│   ├── AiRepository.kt   # запросы к нейросети
│   ├── Dates.kt   # сегодня, вчера, смена суток
│   ├── DiaryRepository.kt   # дни: чтение, атомарная запись, шаги и Health Connect
│   ├── InsightRepository.kt   # кэш ответов нейросети
│   ├── MedicineReminders.kt   # интерфейс планировщика напоминаний
│   ├── MedicineRepository.kt   # лекарства и приёмы, напоминания
│   ├── ProfileRepository.kt   # рост, онбординг, разрешения Health Connect
│   └── ReportRepository.kt   # PDF-отчёт
├── domain/   # правила приложения
│   ├── usecase/   # сложные сценарии, простые вызовы идут в репозиторий напрямую
│   │   ├── CoachUseCases.kt
│   │   ├── DiaryUseCases.kt
│   │   ├── MedicineUseCases.kt
│   │   ├── NotificationUseCases.kt
│   │   └── ProfileUseCases.kt
│   ├── Advice.kt   # советы
│   ├── AiPrompts.kt   # тексты запросов к нейросети
│   ├── Challenges.kt   # челлендж дня
│   ├── ChatContext.kt   # контекст для чата
│   ├── DayEdits.kt   # как запись меняет день, слияние правок журнала
│   ├── DayProgress.kt   # готовые значения для экрана: индекс, советы, неделя
│   ├── DiaryLookups.kt
│   ├── MedicineRow.kt
│   ├── NotificationKind.kt
│   ├── Score.kt   # индекс дня
│   ├── SuspendRunCatching.kt
│   ├── Symptoms.kt
│   └── TodayEntry.kt   # виды записей за сегодня
├── ui/   # экраны и состояние
│   ├── chat/
│   │   ├── ChatScreen.kt
│   │   └── ChatViewModel.kt
│   ├── common/   # тема, шрифты, графики, общие компоненты
│   │   ├── AdaptiveGrid.kt
│   │   ├── BarChart.kt
│   │   ├── Components.kt
│   │   ├── InsightState.kt
│   │   ├── Markdown.kt
│   │   ├── Mascot.kt   # Люми, персонаж приложения
│   │   ├── Pickers.kt
│   │   ├── StateFlows.kt
│   │   ├── Theme.kt
│   │   ├── Type.kt   # шрифты Nunito и Unbounded
│   │   └── WavyProgress.kt
│   ├── journal/
│   │   ├── JournalScreen.kt
│   │   └── JournalViewModel.kt
│   ├── medicines/
│   │   ├── MedicinesScreen.kt
│   │   └── MedicinesViewModel.kt
│   ├── notifications/   # уведомления: расписание, показ, кнопки
│   │   ├── ActionReceiver.kt
│   │   ├── ActionType.kt
│   │   ├── NotificationScheduler.kt
│   │   ├── NotificationWorker.kt
│   │   └── Notifier.kt
│   ├── stats/
│   │   ├── StatsScreen.kt
│   │   └── StatsViewModel.kt
│   ├── today/
│   │   ├── BodyCards.kt
│   │   ├── ChallengeCard.kt
│   │   ├── Hero.kt
│   │   ├── SummaryRow.kt
│   │   ├── ThemeSwitch.kt
│   │   ├── TodayScreen.kt
│   │   ├── TodayViewModel.kt
│   │   └── WaterCelebration.kt
│   ├── HealthApp.kt
│   ├── MainViewModel.kt
│   └── Onboarding.kt
└── MainActivity.kt   # точка входа, права, контракт Health Connect
```

### Слои

**data.** Единственный вход в данные. Репозиторий скрывает источники: `DiaryRepository` читает Room, шагомер и Health Connect и отдаёт один поток дней, запись дня идёт одним методом под замком, поэтому два быстрых нажатия не затирают друг друга. Источники (`local`, `remote`, `device`) не видны наружу. Модели в `data/model` чистые Kotlin-классы, без Room и без Android, а в `local/Entities.kt` лежат сущности базы и мапперы к ним. Цели (вода, сон, шаги) и ИМТ лежат рядом с моделями, чтобы слой данных ничего не импортировал сверху.

**domain.** Правила приложения и юзкейсы. Правила это обычные функции без Android: индекс дня, советы, челлендж, ИМТ, тексты запросов к нейросети, слияние правок журнала. Юзкейс есть только там, где за вызовом стоит логика (запись за сегодня, сохранение дня, отчёт, тексты уведомлений, прогресс дня), и вызывается как функция. Простые чтения и записи ViewModel берёт прямо из репозитория, как допускает руководство Google. Все записи за сегодня (вода, сон, самочувствие, кофе, вес, заметка, симптом) идут через один `RecordTodayEntryUseCase` с видом записи `TodayEntry`, поэтому правила вроде «отмена не уводит воду ниже нуля» лежат в одном месте и не дублируются между экраном и кнопкой в уведомлении.

**ui.** Экраны на Compose. У каждого экрана свой `ViewModel`, который отдаёт один неизменяемый `UiState` и получает юзкейсы и репозитории через конструктор. Фабрики берут репозитории из `AppContainer`. ViewModel ничего не считает: готовые индекс, советы, отчёт недели и значения графика приходят из domain в `UiState`, экран только рисует.

### Состояние: state holders и state hoisting

Как в разделе «State holders and UI state» руководства:

- **Состояние экрана** живёт в `ViewModel`, это holder уровня экрана. Он собирает потоки репозиториев в один `StateFlow<UiState>` через `combine` и `stateIn(WhileSubscribed(5000))`, поэтому поток не работает в фоне и переживает поворот экрана. Экран подписывается через `collectAsStateWithLifecycle()`.
- **Событие идёт вверх, данные вниз.** Экран зовёт методы ViewModel (`addWater`, `setMood`, `save`), ViewModel меняет данные через юзкейс, поток репозитория обновляется, новый `UiState` приходит в экран.
- **State hoisting.** Карточки (`ScoreCard`, `AdviceCard`, вода, сон, вес) без состояния: получают значения и лямбды, ничего не хранят и не знают про ViewModel. Короткое чисто визуальное состояние (раскрыта ли карточка, значение ползунка до отпускания, открыт ли диалог) остаётся локальным через `remember` и поднимается только до ближайшего экрана.
- **Загрузка ответов нейросети.** Блок ИИ показывает `InsightState` (`Loading`, `Ready`, `Failed`), запрос уходит один раз при создании ViewModel.

### Ссылки

- Руководство по архитектуре: https://developer.android.com/topic/architecture
- UI layer: https://developer.android.com/topic/architecture/ui-layer
- State holders and UI state: https://developer.android.com/topic/architecture/ui-layer/stateholders
- Domain layer: https://developer.android.com/topic/architecture/domain-layer
- Data layer: https://developer.android.com/topic/architecture/data-layer
- State hoisting в Compose: https://developer.android.com/develop/ui/compose/state-hoisting
- Состояние в Compose: https://developer.android.com/develop/ui/compose/state
- ViewModel: https://developer.android.com/topic/libraries/architecture/viewmodel
- Room: https://developer.android.com/training/data-storage/room
- WorkManager: https://developer.android.com/topic/libraries/architecture/workmanager
- Health Connect: https://developer.android.com/health-and-fitness/health-connect
- Образец структуры, Now in Android: https://github.com/android/nowinandroid

## Сборка

Нужны JDK 21 и Android SDK.

```bash
echo "sdk.dir=$HOME/Library/Android/sdk" > local.properties
gradle assembleDebug
```

Чтобы заработала нейросеть, добавь в `local.properties` строку `ai.token=...` (токен доступа к серверу-посреднику) и собери заново. Запросы идут через небольшой прокси на сервере в США, ключ OpenRouter хранится только там. Готовый APK без ключа лежит в `release/HealthDiary.apk`, минимальная версия Android 8.0.
