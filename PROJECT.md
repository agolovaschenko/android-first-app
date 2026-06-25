# MovieCatalog — учебный Android-проект

> Этот файл — общий контекст проекта. Читай его в начале каждой новой сессии,
> чтобы не объяснять заново, чем мы занимаемся.

## Зачем всё это

Я (Alex) — **опытный iOS-разработчик**, который осваивает Android с нуля.
Цель — не просто получить приложение, а **разобраться в азах Android**, проходя
полный цикл: создание проекта → настройка → код → сборка → запуск → отладка.

Поэтому объясняй концепты Android **подробно и через аналогии с iOS/Swift/
SwiftUI/UIKit** — так я учусь быстрее всего.

## Приложение, которое делаем

**MovieCatalog** — маленькое приложение-каталог фильмов на данных **TMDb API**.
Два экрана:
1. **Список фильмов** (популярные) — постеры, названия.
2. **Деталь фильма** — постер крупно, описание, рейтинг и т.п.

Networking + пара экранов + навигация — этого достаточно, чтобы закрыть азы.

## Обязательные темы для изучения (хард-требование)

Эти технологии должны быть в проекте обязательно — ради них всё и затевается:

- **Hilt** — dependency injection
- **Navigation Component с XML nav graph** (`nav_graph.xml`)
- **Coroutines** — асинхронность / сеть
- **Старый View-based UI** — XML-разметка, Fragment'ы, RecyclerView.
  **НЕ Jetpack Compose.** Это принципиально.

## Как мы работаем (важно!)

- **Весь код пишу я сам, руками.** Claude НЕ редактирует исходники за меня —
  он объясняет, даёт сниппеты, говорит куда и что вставить, проверяет, отлаживает.
  Смысл — научиться, а не получить сгенерённый проект.
  (Claude может сам: запускать сборки, читать файлы, дебажить, искать инфу.)
- **Маленькие сессии под конкретную задачу** (одна тема за раз), чтобы не упираться
  в лимит контекста.
- Claude объясняет **с аналогиями на iOS**.

## Стек и аналогии с iOS

| Задача | Берём (Android) | Аналог в iOS |
|---|---|---|
| Язык | Kotlin | Swift |
| UI-разметка | XML layouts + **ViewBinding** | Storyboard/XIB + `@IBOutlet` |
| Экран | **Fragment** | `UIViewController` |
| Контейнер/вход | одна `MainActivity` (Single-Activity) | `UIWindow` + root controller |
| Список | **RecyclerView** + Adapter + ViewHolder | `UITableView` + dataSource |
| Навигация | **Navigation Component** + `nav_graph.xml` | `UINavigationController` + segues |
| DI | **Hilt** | DI-контейнер (Swinject/Factory) |
| Асинхронность | **Coroutines / Flow** | `async/await` / Combine |
| Сеть | **Retrofit + OkHttp** | `URLSession` |
| JSON | **Gson** (пока; см. решения) | `Codable` |
| Картинки | **Coil** | `AsyncImage` / SDWebImage |
| Состояние экрана | **ViewModel + StateFlow** | `ObservableObject` + `@Published` |
| Сборка | **Gradle (Kotlin DSL)** + version catalog | SwiftPM + xcodebuild |

Архитектура — **MVVM** (как в iOS). DI — через Hilt.

## Окружение (проверено 2026-06-23)

- macOS, Android Studio установлен.
- SDK: `~/Library/Android/sdk` (платформы android-35, android-36.1; build-tools до 37).
- Эмулятор (AVD): **`Pixel_10_Pro`**, Android **API 37**, arm64. Обычно уже запущен.
- JDK: Temurin 17 (системный); Gradle daemon — toolchain JDK 21.
- **AGP 9.2.1**, **Gradle 9.4.1**. Kotlin **встроен в AGP 9** (built-in Kotlin);
  по умолчанию это 2.2.10, но мы **подняли до 2.3.20** (см. «Принятые решения»).
  ⚠️ Отдельный плагин `org.jetbrains.kotlin.android` подключать НЕ нужно (вызовет
  ошибку дублирования extension `kotlin`). Версию Kotlin меняем не плагином, а
  override'ом в корневом `build.gradle.kts`. Многие туториалы 2023–24 устарели тут.

## Параметры проекта

- Корень проекта: `/Users/alexgolov/Develop/android/tests/android-first-app`
- Package / applicationId: `com.example.android_first_app`
  (мастер взял из имени проекта `android-first-app`; не `moviecatalog` — это ок).
- `compileSdk` = 36.1, `minSdk` = 24, `targetSdk` = 36.
- UI-тип: **Views (XML)**, шаблон Empty Views Activity. ViewBinding включаем.

## TMDb API

- Креды лежат в `themoviedb-creds.txt` (в корне).
- Используем **v4 Read Access Token** в заголовке `Authorization: Bearer <token>`.
- Base URL: `https://api.themoviedb.org/3/`. Постеры: `https://image.tmdb.org/t/p/w500<poster_path>`.
- ⚠️ **Безопасность:** токен НЕ хардкодить в коде и НЕ коммитить.
  План — вынести в `local.properties` (он в `.gitignore`) и пробросить в
  `BuildConfig`. `themoviedb-creds.txt` тоже добавить в `.gitignore`, когда заведём git.

## Принятые решения

- **JSON = Gson** (а не kotlinx.serialization): serialization требует компиляторного
  плагина, привязанного к версии Kotlin — лишний риск на bleeding-edge стеке.
  Gson — через рефлексию, без плагинов. Позже можем мигрировать как упражнение.
- **Hilt через KSP** (не kapt): `ksp("com.google.dagger:hilt-compiler")`.
- **Подняли встроенный Kotlin до 2.3.20 (вместо костылей).** Дефолтный Kotlin 2.2.10
  из AGP 9 не мог читать `kotlin-stdlib:2.4.0`, который транзитивно тянут свежие
  библиотеки (Coil/Lifecycle/Navigation) → ошибка несовместимости метаданных. Сперва
  пробовали 2 костыля (`android.disallowKotlinSourceSets=false` + `enforcedPlatform`
  на kotlin-bom 2.2.10) — собралось, но это заплатки. Правильное решение: поднять
  компилятор до **2.3.20** override'ом в корневом `build.gradle.kts`
  (`classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.3.20")`). Kotlin читает
  метаданные на 1 минор вперёд → 2.3 читает 2.4 → всё сходится без форса. **Потолок —
  2.3.x:** под Kotlin 2.4 ещё нет KSP (свежий KSP — 2.3.9). Оба костыля убраны.
- Остальные версии библиотек — см. таблицу ниже.

## Выверенные координаты зависимостей

Формат Maven: `group:artifact:version`. В version catalog (`gradle/libs.versions.toml`)
раскладывается на `[versions]` + `[libraries]`, подключается как `libs.xxx`.

| Библиотека | Координата | Версия |
|---|---|---|
| Retrofit | `com.squareup.retrofit2:retrofit` | `3.0.0` |
| Retrofit Gson converter | `com.squareup.retrofit2:converter-gson` | `3.0.0` |
| OkHttp logging | `com.squareup.okhttp3:logging-interceptor` | `4.12.0` |
| Coroutines | `org.jetbrains.kotlinx:kotlinx-coroutines-android` | `1.8.1` |
| Lifecycle ViewModel | `androidx.lifecycle:lifecycle-viewmodel-ktx` | `2.11.0` |
| Lifecycle runtime | `androidx.lifecycle:lifecycle-runtime-ktx` | `2.11.0` |
| Fragment | `androidx.fragment:fragment-ktx` | `1.8.5` |
| RecyclerView | `androidx.recyclerview:recyclerview` | `1.3.2` |
| Navigation fragment | `androidx.navigation:navigation-fragment` | `2.9.8` |
| Navigation UI | `androidx.navigation:navigation-ui` | `2.9.8` |
| Hilt runtime | `com.google.dagger:hilt-android` | `2.59.2` |
| Hilt compiler (ksp) | `com.google.dagger:hilt-compiler` | `2.59.2` |
| Coil (Views) | `io.coil-kt.coil3:coil` | `3.5.0` |
| Coil network | `io.coil-kt.coil3:coil-network-okhttp` | `3.5.0` |

Плагины (в `[plugins]` + root `build.gradle.kts` с `apply false`):
| Плагин | id | Версия |
|---|---|---|
| KSP | `com.google.devtools.ksp` | `2.3.9` |
| Hilt | `com.google.dagger.hilt.android` | `2.59.2` |
| Safe Args | `androidx.navigation.safeargs.kotlin` | `2.9.8` |

## Этапы разработки (роадмап)

- [x] **Фаза 0 — каркас.** Проект создан (Views), собран и запущен на эмуляторе
      («Hello World»). Pipeline сборки проверен. ✅
- [x] **Фаза 0.5 — зависимости.** Весь стек добавлен в `libs.versions.toml` +
      `build.gradle.kts`, sync прошёл. Разобрали: Maven-координаты, репозитории,
      version catalog (`version.ref`, дефис→точка), library vs plugin (3 шага:
      каталог → корень `apply false` → модуль), особая конфигурация `ksp(...)`
      для Hilt-компилятора. ✅
- [x] **Фаза 1 — Hilt (DI).** `@HiltAndroidApp` Application (`MovieApp`),
      `@AndroidEntryPoint` на `MainActivity`, первый `@Module`/`@Provides`
      (`di/NetworkModule.kt` отдаёт `OkHttpClient` как `@Singleton`). Проверено
      field injection'ом в `MainActivity` + лог в Logcat (`tag:HiltCheck`). ✅
- [x] **Фаза 2 — навигация.** Single-Activity + `NavHostFragment` в
      `activity_main.xml`, 2 Fragment (`ListFragment`/`DetailFragment`),
      `nav_graph.xml` (узлы + `<action>`), переход
      `findNavController().navigate(...)`, back stack через `defaultNavHost`,
      передача аргумента `movieId` через Safe Args (`ListFragmentDirections` +
      `DetailFragmentArgs`/`navArgs()`). ViewBinding включён. Проверено на
      эмуляторе: список → деталь («Film id: 42») → назад. ✅
- [x] **Фаза 3 — сеть + корутины.** Токен в `BuildConfig` (из `local.properties`,
      env-fallback не делали) + auth-интерцептор (`Authorization: Bearer`); `Retrofit`
      (baseUrl `…/3/`, Gson) в `NetworkModule`; DTO (`MovieDto`/`MoviesResponse`,
      `@SerializedName`); `TmdbApi` (`@GET`, `suspend fun`, `@Query`); `MovieRepository`
      (`@Inject constructor`); `ListViewModel` (`@HiltViewModel`, `viewModelScope`,
      `withContext(Dispatchers.IO)`, `try/catch`). `INTERNET` в манифест. Проверено:
      `GET movie/popular` → `200`, 20 фильмов в Logcat (`tag:MoviesCheck`). ✅
- [x] **Фаза 4 — UI на RecyclerView.** `MoviesUiState`/`DetailUiState`
      (`sealed interface` Loading/Success/Error) + `StateFlow` в VM; подписка во
      фрагментах через `viewLifecycleOwner.lifecycleScope` + `repeatOnLifecycle`.
      Список: `MovieAdapter` (`ListAdapter` + `ViewHolder` + `DiffUtil`),
      `movie_item.xml`, постеры через Coil (`imageView.load(url)`). Клик по строке
      → колбэк `(MovieDto) -> Unit` в адаптере → навигация с настоящим `movie.id`.
      Деталь: эндпоинт `movie/{id}` (`@Path`), `MovieDetailDto`, `DetailViewModel`
      получает `movieId` через `SavedStateHandle`, экран с постером/слоганом/описанием.
      Проверено на эмуляторе: список с постерами → тап → деталь «Obsession» (★7.9). ✅
- [x] **Фаза 5 — отладка.** Через временные логи (`tag:LifeCycle`) на колбэках
      разобрали жизненный цикл фрагмента в 4 сценариях (старт / тап→деталь / назад /
      поворот) и увидели вживую в Logcat: **два времени жизни** — Fragment vs View
      (`onCreate/onDestroy` ≠ `onCreateView/onDestroyView`); при уходе на деталь у
      списка зовётся только `onDestroyView` (Fragment жив в back stack), при возврате —
      `onCreateView`/`onViewCreated` без `onCreate`; поворот = полное пересоздание
      (config change), но данные выживают, т.к. **ViewModel переживает config change**.
      Выводы закреплены: код, трогающий View → в `onViewCreated`; `_binding = null` в
      `onDestroyView` обязателен (иначе утечка мёртвой View-иерархии). Логи-леса убраны,
      фрагменты вернули к чистому коду. ✅

## Текущий статус

**Фаза 5 закрыта — проект завершён.** Прошли полный цикл: каркас → зависимости →
Hilt → навигация → сеть/корутины → UI → отладка. Приложение работает end-to-end на
классическом View-based стеке, разобрали жизненный цикл фрагментов на практике.

В Фазе 5 также почистили тех-долг: убрали `HiltCheck`-лог и field-injection
`@Inject okHttpClient` из `MainActivity` (наследие проверки графа с Фазы 1 — OkHttp
давно живёт в графе через `NetworkModule`/репозиторий). `@AndroidEntryPoint` на
`MainActivity` оставлен — он нужен для инъекции в дочерние фрагменты.

<details>
<summary>Детали Фазы 4 (UI)</summary>

Слой состояния: `MoviesUiState.kt` / `DetailUiState.kt` — `sealed interface`
(Loading/Success/Error), несут данные в `Success` (аналог enum c associated values).
VM (`ListViewModel`, `DetailViewModel`) отдают `StateFlow` через пару
`private MutableStateFlow` + публичный `asStateFlow()` (≈ `@Published private(set)`);
логи `MoviesCheck` убраны, состояние пишется в `_uiState.value`. `withContext(IO)`
вокруг Retrofit убран (main-safe).

Список: `ListFragment` подписан через `viewLifecycleOwner.lifecycleScope.launch {
repeatOnLifecycle(STARTED) { uiState.collect } }`; `MovieAdapter` (`ListAdapter` +
`MovieViewHolder` + `DiffCallback` по `id`), `movie_item.xml` (постер + название +
рейтинг `★ %.1f`), постеры через Coil (`moviePoster.load(url){crossfade}`,
`null`-safe URL `…/w500$posterPath`). Клик: адаптер принимает колбэк
`(MovieDto) -> Unit`, вешается на `itemView` в `onBindViewHolder`; фрагмент задаёт
навигацию с `movie.id` (кнопка-заглушка и хардкод `42` удалены).

Деталь: `TmdbApi.getMovieDetails(@Path("id"))` → `movie/{id}`; `MovieDetailDto`
(+`tagline`/`runtime`/`genres`) + `GenreDto`; `MovieRepository.getMovieDetails(id)`.
`DetailViewModel` (`@HiltViewModel`) достаёт `movieId` из `SavedStateHandle["movieId"]`
(Hilt прокидывает `SavedStateHandle` в конструктор — так VM получает «входной аргумент»
навигации). `fragment_detail.xml` — `ScrollView` с постером/названием/рейтингом/слоганом/
описанием. `DetailFragment` стал `@AndroidEntryPoint`, та же подписка `repeatOnLifecycle`.
Проверено на эмуляторе: список с постерами → тап по фильму → деталь «Obsession» (★7.9,
постер, слоган, overview).

</details>

> Остаточный тех-долг (необязательное, для возможных будущих упражнений):
> - ~~лог `HiltCheck` + `@Inject okHttpClient` в `MainActivity`~~ — **сделано в Фазе 5**;
> - состояния loading/empty на экране списка минимальны (текст в заголовке `listTitle`) —
>   при желании довести `ProgressBar` + empty-view;
> - `DetailFragment` при `Loading`/`Error` пишет текст в `detailTitle` без отдельного
>   индикатора — норм для учёбы, можно улучшить;
> - placeholder/error-картинку для постеров (сейчас при `null` poster_path Coil рисует
>   пусто) — опционально.

## Полезные команды

```bash
SDK=~/Library/Android/sdk
ADB=$SDK/platform-tools/adb

# Сборка + установка на запущенный эмулятор
./gradlew :app:installDebug

# Только сборка (проверить, что компилируется/резолвится)
./gradlew :app:assembleDebug

# Дерево зависимостей (≈ Package.resolved)
./gradlew :app:dependencies --configuration debugCompileClasspath

# Список устройств / запущен ли эмулятор
$ADB devices -l

# Запустить приложение
$ADB shell am start -n com.example.android_first_app/.MainActivity

# Скриншот с эмулятора
$ADB exec-out screencap -p > /tmp/screen.png
```
