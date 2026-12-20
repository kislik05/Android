# RecallApp

### Learn smarter. Remember longer.

An Android flashcard application that helps users organize learning
materials, practice active recall, and review information with spaced
repetition.

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Jetpack
Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4)

------------------------------------------------------------------------

## Overview

**RecallApp** is a mobile learning application built around flashcards
and a Spaced Repetition System (SRS). Users can create decks, add
question-and-answer cards, study a deck, rate how well they remembered
each answer, and track session progress.

The app also includes a **Focus Timer** to support focused study
sessions.

## Screenshots

| Authentication                                              | Deck list                                         |
|-------------------------------------------------------------|---------------------------------------------------|
| ![Authentication screen](screenshots/01-authentication.png) | ![Deck list screen](screenshots/02-deck-list.png) |

| Study session                                             | Deck details                                            |
|-----------------------------------------------------------|---------------------------------------------------------|
| ![Study session screen](screenshots/03-study-session.png) | ![Deck details screen](screenshots/04-deck-details.png) |

| Focus timer                                           | Session complete                                                |
|-------------------------------------------------------|-----------------------------------------------------------------|
| ![Focus timer screen](screenshots/05-focus-timer.png) | ![Session complete screen](screenshots/06-session-complete.png) |

## Features

### Flashcards and decks

- Create, edit, and delete learning decks.
- Organize decks by category.
- Add, edit, and delete flashcards with a question and an answer.
- View deck statistics, including total, mastered, new, due, and
  upcoming cards.

### Study mode and spaced repetition

- Study all cards in a deck or focus on cards that are due.
- Reveal the other side of a flashcard.
- Rate recall using **Again**, **Hard**, **Good**, and **Easy**.
- Move between cards and follow session progress.
- Review mistakes or repeat a completed session.
- View the number of reviewed cards and mistakes.

### Focus Timer

- Set a custom focus duration.
- Use quick presets.
- Start, pause, and reset the timer.
- Receive a notification when a timer session finishes.

### Account and cloud features

- Sign in and create an account with Firebase Authentication.
- Store user learning data in Cloud Firestore.
- Integrate Firebase Cloud Messaging for push notifications.

## Technology Stack

| Technology                    | Role in the project                     |
|-------------------------------|-----------------------------------------|
| Kotlin                        | Main application language               |
| Jetpack Compose               | Declarative UI toolkit                  |
| Material 3                    | UI components and visual styling        |
| Navigation Compose            | Navigation between app screens          |
| Android ViewModel / StateFlow | UI state management                     |
| Kotlin Coroutines             | Asynchronous work                       |
| Koin                          | Dependency injection                    |
| Firebase Authentication       | Account authentication                  |
| Cloud Firestore               | Cloud data storage                      |
| Firebase Cloud Messaging      | Push messaging                          |
| Retrofit + Gson               | REST API communication and JSON parsing |
| Gradle                        | Build configuration                     |

## Architecture

The codebase is organized into packages that separate UI, application
state, data access, and supporting infrastructure.

``` text
com.example.recallapp/
├── data/
│   ├── remote/          # API and Firebase messaging integration
│   └── repository/      # Repository implementations
├── di/                  # Koin and Firebase/Network modules
├── domain/
│   ├── model/           # Domain models
│   ├── repository/      # Repository contracts
│   └── srs/             # Spaced-repetition logic
├── navigation/          # Navigation Compose graph
└── ui/
    ├── components/      # Reusable Compose components
    ├── screens/         # App screens and ViewModels
    └── theme/           # Colors, typography, and theme
```

### Main responsibilities

- **UI:** Compose screens display application content and collect
  observable state.
- **ViewModels:** Hold screen state and coordinate user actions using
  lifecycle-aware coroutines.
- **Repositories:** Provide a boundary between UI-facing logic and data
  sources.
- **Data:** Contains repository implementations and remote-service
  integration.
- **Domain / SRS:** Contains the quote domain model and
  spaced-repetition calculation logic.
- **Dependency injection:** Koin provides application dependencies and
  ViewModels.

This is a high-level view of the current project structure; it does not
imply that every package is a fully isolated Clean Architecture layer.

## Spaced Repetition Workflow

During a study session, the user recalls an answer before revealing or
checking the card. The user then chooses one of four ratings:

| Rating    | Meaning                                     |
|-----------|---------------------------------------------|
| **Again** | The answer was forgotten; review it sooner. |
| **Hard**  | The answer was difficult to recall.         |
| **Good**  | The answer was remembered.                  |
| **Easy**  | The answer was recalled easily.             |

The selected rating is used by the app’s SRS logic to determine the next
review interval. The deck screen presents a summary of mastered, new,
due, and upcoming cards.

## Getting Started

### Requirements

- Android Studio with Android SDK support.
- A JDK compatible with the Gradle / Android Gradle Plugin versions
  configured in the project.
- An Android device or emulator.
- A Firebase project configured for the app.

### Setup

1.  Clone the repository:

    ``` bash
    git clone https://github.com/kislik05/Android.git
    ```

2.  Open the `RecallApp` directory in Android Studio.

3.  Configure Firebase for the Android application:

    - Register the application in your Firebase project using the
      application ID `com.example.recallapp`.
    - Place the matching `google-services.json` file in
      `RecallApp/app/`.
    - Enable the Firebase services used by the project, including
      Authentication, Cloud Firestore, and Cloud Messaging.

4.  Sync the project with Gradle.

5.  Run the `app` configuration on a connected Android device or
    emulator.

### Build from the terminal

From the `RecallApp` directory:

``` bash
./gradlew :app:compileDebugKotlin
./gradlew :app:assembleDebug
```

## Project Information

- **Project:** RecallApp
- **Course:** Android Development
- **Institution:** KBTU
- **Author:** Timofey Kislov
- **Repository:**
  [github.com/kislik05/Android](https://github.com/kislik05/Android)

------------------------------------------------------------------------

**RecallApp — Learn today. Remember tomorrow.**
