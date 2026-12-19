# Отчёт о внедрении Koin Dependency Injection (Задание SIS6 + Бонус)

Все требования по внедрению **Koin DI** и **бонусному заданию (+0.5 балла)** с параметризованной ViewModel и Unit-тестом графа успешно выполнены и проверены тестами (`2 passed, 0 failed`).

---

## 🛠️ Что было изменено в коде

### 1. Подключение Koin
- **`gradle/libs.versions.toml`**: Добавлена версия `koin = "4.0.2"` и библиотеки `koin-bom`, `koin-android`, `koin-androidx-compose`, `koin-test`.
- **`app/build.gradle.kts`**: Подключен `koin-bom`, `koin-android`, `koin-androidx-compose` и тестовые библиотеки.

### 2. Слой DI (`com.example.recallapp.di`)
- **[NetworkModule.kt](file:///Users/timofeykislov/Desktop/Android/RecallApp/app/src/main/java/com/example/recallapp/di/NetworkModule.kt)**
  - Зарегистрированы синглтоны (`single`) для `OkHttpClient`, `Retrofit` и `ApiService`.
- **[AppModule.kt](file:///Users/timofeykislov/Desktop/Android/RecallApp/app/src/main/java/com/example/recallapp/di/AppModule.kt)**
  - Реализация `QuoteRepositoryImpl` привязана к интерфейсу `QuoteRepository` через `single<QuoteRepository> { QuoteRepositoryImpl(get()) }`.
  - Зарегистрирован `WorkoutTimerViewModel` через `viewModelOf`.
  - **Бонус**: Зарегистрирована `DeckDetailViewModel` с динамическим параметром `deckId`:
    `viewModel { params -> DeckDetailViewModel(deckId = params.get(), repository = get()) }`.

### 3. Инициализация и очистка ручной сборки
- **[RecallApp.kt](file:///Users/timofeykislov/Desktop/Android/RecallApp/app/src/main/java/com/example/recallapp/RecallApp.kt)**: Класс `Application` запускает `startKoin { androidLogger(); androidContext(...); modules(networkModule, appModule) }`.
- **[AndroidManifest.xml](file:///Users/timofeykislov/Desktop/Android/RecallApp/app/src/main/AndroidManifest.xml)**: Зарегистрирован `android:name=".RecallApp"`.
- **[ApiService.kt](file:///Users/timofeykislov/Desktop/Android/RecallApp/app/src/main/java/com/example/recallapp/data/remote/ApiService.kt)**: Полностью удален `RetrofitClient` синглтон ручной сборки.

### 4. Внедрение в Экраны и ViewModels
- **[DeckDetailViewModel.kt](file:///Users/timofeykislov/Desktop/Android/RecallApp/app/src/main/java/com/example/recallapp/ui/screens/DeckDetailViewModel.kt)**: Теперь принимает `deckId: String` и `QuoteRepository` прямо в конструктор.
- **[DeckDetailScreen.kt](file:///Users/timofeykislov/Desktop/Android/RecallApp/app/src/main/java/com/example/recallapp/ui/screens/DeckDetailScreen.kt)**: Использует `koinViewModel { parametersOf(deckId) }`.
- **[WorkoutTimerScreen.kt](file:///Users/timofeykislov/Desktop/Android/RecallApp/app/src/main/java/com/example/recallapp/ui/screens/workout/WorkoutTimerScreen.kt)**: Использует `koinViewModel()`.

### 5. Бонусный Unit-тест (+0.5 балла)
- **[KoinGraphTest.kt](file:///Users/timofeykislov/Desktop/Android/RecallApp/app/src/test/java/com/example/recallapp/KoinGraphTest.kt)**: Написан JUnit-тест, который инициализирует Koin и проверяет успешное внедрение всех синглтонов, стандартных и параметризованных ViewModels (`get { parametersOf(...) }`).

---

## 🎓 Шпаргалка для защиты (Объяснение простыми словами)

> [!TIP]
> **Используйте эти ответы при защите лаборатории перед преподавателем:**

### 1. Что такое Dependency Injection (DI) и зачем мы используем Koin?
- **DI (Внедрение зависимостей)** — это архитектурный паттерн, при котором объект не создаёт свои зависимости сам через `new` / `Retrofit.Builder()`, а получает их извне.
- **Зачем Koin**: Koin — это прагматичный Kotlin DI фреймворк. Он избавляет от написания boilerplate-кода (как в фабриках), устраняет синглтоны ручной сборки и делает код гибким для тестирования.

### 2. Как связались модули `networkModule` и `appModule`?
- В `networkModule` мы зарегистрировали `ApiService` как `single`.
- В `appModule` при объявлении `QuoteRepositoryImpl(apiService = get())` вызов `get()` автоматически находит и подставляет `ApiService` из `networkModule`. Koin сам разрешает эту зависимость по типу данных!

### 3. Почему мы используем интерфейс `QuoteRepository`, а не конкретный класс?
- **Принцип инверсии зависимостей (DIP из SOLID)**: Высокоуровневые модули (ViewModel) должны зависеть от абстракций (интерфейсов), а не от конкретных деталей (`QuoteRepositoryImpl`).
- Это позволяет легко подменить настоящую сеть на Mock-репозиторий в Unit-тестах: `single<QuoteRepository> { MockQuoteRepository() }`.

### 4. Как работает внедрение с параметрами (`parametersOf(deckId)`)?
- На экране деталей колоды `DeckDetailScreen` ID колоды известен только во время навигации.
- Мы передаем этот ID при вызове `koinViewModel { parametersOf(deckId) }`.
- Koin берет этот параметр и подставляет в лямбду создания ViewModel в `appModule`:
  `viewModel { params -> DeckDetailViewModel(deckId = params.get(), repository = get()) }`.
