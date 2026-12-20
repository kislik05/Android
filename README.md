# RecallApp

<div align="center">

### Learn smarter. Remember longer.

An Android application for memorizing information with flashcards and the **Spaced Repetition System (SRS)**.

</div>

---

## Overview

**RecallApp** is an Android learning application designed to help users memorize information more effectively.

Users can create decks of flashcards containing questions and answers, organize learning materials by topic, and review cards using a spaced repetition algorithm.

The application helps users build consistent study habits by tracking progress and prioritizing cards that are due for review.

## Features

### Flashcards and Decks
- Create and manage flashcard decks.
- Add flashcards with questions and answers.
- Organize learning materials by subject.
- Track the number of cards in each deck.
- Monitor learning progress.

### Spaced Repetition System (SRS)
RecallApp uses spaced repetition to help users remember information over longer periods.

During a study session, users can rate their knowledge of each flashcard:

| Rating | Description |
|---|---|
| Again | Review the card again soon. |
| Hard | The card was difficult to remember. |
| Good | The card was remembered correctly. |
| Easy | The answer was remembered easily. |

The application calculates the next review interval based on the selected rating and the card's review history.

Additional study features:
- Study all flashcards in a deck.
- Study only cards that are due.
- View due and upcoming cards.
- Track mastered and new cards.
- Navigate between cards.
- Flip cards to reveal answers.
- Review mistakes and track study progress.

### Workout Timer
- Dedicated workout timer screen.
- Timer state management.
- Scheduled timer notifications and alarm handling.

### Authentication and Cloud Integration
- User authentication with Firebase Authentication.
- Cloud storage using Cloud Firestore.
- User-specific data organization.
- Firebase Cloud Messaging integration.

### External API
- REST API integration using Retrofit.
- Quote data retrieval.

## Tech Stack

| Technology | Purpose |
|---|---|
| Kotlin | Main programming language |
| Jetpack Compose | Declarative UI |
| Material 3 | UI components and styling |
| Navigation Compose | Screen navigation |
| StateFlow | Reactive UI state management |
| Koin | Dependency injection |
| Firebase Authentication | User authentication |
| Cloud Firestore | Cloud database |
| Firebase Cloud Messaging | Push notifications |
| Retrofit | REST API communication |
| Gradle | Build system |

## Architecture

The project is organized into separate layers to keep application logic, data operations, and UI code structured.

```text
RecallApp/
├── app/
│   └── src/
│       └── main/
│           ├── java/com/example/recallapp/
│           │   ├── data/
│           │   │   ├── remote/
│           │   │   └── repository/
│           │   ├── domain/
│           │   │   └── srs/
│           │   ├── di/
│           │   ├── navigation/
│           │   └── ui/
│           │       ├── components/
│           │       └── screens/
│           └── AndroidManifest.xml
└── build.gradle.kts
```

**Main layers:**

- **Data** — data models, remote services, and repository implementations.
- **Domain** — application logic, including spaced repetition calculations.
- **DI** — dependency injection configuration using Koin.
- **UI** — Jetpack Compose screens and reusable components.
- **Navigation** — application navigation between screens.

## Screenshots

Screenshots of the application will be added here.

<!-- Add screenshots to a repository folder, for example:
     RecallApp/screenshots/
     Then reference them using relative paths.
-->

## Getting Started

### Requirements

- Android Studio
- Android SDK
- JDK compatible with the project's Gradle configuration
- Android device or emulator

### Installation

1. Clone the repository:

```bash
git clone https://github.com/kislik05/Android.git
```

2. Open the `RecallApp` folder in Android Studio.

3. Configure Firebase:
   - Create or select a Firebase project.
   - Register the Android application.
   - Add the required `google-services.json` file to the `app/` directory.
   - Enable the Firebase services required by the application.

4. Sync the project with Gradle.

5. Run the application on an Android device or emulator.

### Build from Terminal

Navigate to the application directory:

```bash
cd RecallApp
```

Compile the Kotlin code:

```bash
./gradlew :app:compileDebugKotlin
```

Build the debug APK:

```bash
./gradlew :app:assembleDebug
```

## Project Purpose

RecallApp was developed as an Android Development university final project.

The main goal is to demonstrate practical Android development skills, including:

- Kotlin programming.
- Modern Android UI development with Jetpack Compose.
- Application architecture and separation of concerns.
- Dependency injection.
- Firebase integration.
- REST API communication.
- State management.
- Spaced repetition algorithms.
- Asynchronous operations.

## Author

**Timofey Kislov**

GitHub: [@kislik05](https://github.com/kislik05)

---

<div align="center">

**RecallApp — Learn today. Remember tomorrow.**

</div>
