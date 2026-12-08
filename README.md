# QuizQuest

A simple Android quiz app built with **Kotlin** and **Jetpack Compose** for **CSE451: Mobile App Development**.

Source code: https://github.com/surajydev/QuizQuest · Project report: [docs/QuizQuest_Project_Report.docx](docs/QuizQuest_Project_Report.docx)

## 1. What the app is

The user picks a quiz category on the Home screen, answers 5 multiple-choice questions one at a time, and then sees a Result screen with their score, a percentage, a feedback message and a review of every answer. From the Result screen they can **Retry**, go **Home**, or **Share** their score. An **About** screen opens as a separate activity. After a quiz is submitted, a notification shows the score (if notification permission was granted).

There are three built-in categories: Kotlin Basics, Android Basics and General Knowledge.

### Admin panel

Tap the **lock icon** on the Home screen and enter the PIN **1234** to open the admin panel. There you can:

- create a new quiz (title + icon),
- add questions to it (question text, 4 options, and the correct answer),
- delete questions or whole custom quizzes,
- see **Results** (second tab): every submitted quiz is saved with its score and time; the tab shows attempts, average and best score per quiz, the recent attempts, and a **Clear results** button.

Custom quizzes are saved to `custom_quizzes.json` and results to `results.json` in the app's private storage, so they are still there after the app restarts. They appear on the Home screen as soon as they have at least one question. The three built-in quizzes are read-only.

### Screen flow

```
MainActivity (NavHost)
  Home ──category──▶ Quiz ──score + answers──▶ Result
   │ lock icon + PIN ──▶ Admin ──▶ Quiz editor (admin/{categoryId})
   │                                             │  │
   │ app bar "Info" icon                         │  └─ Share button ──▶ implicit intent (ACTION_SEND)
   ▼                                             └──── on Submit ──▶ notification (runtime permission)
AboutActivity (explicit intent + putExtra)
Result ── Retry / Home ──▶ back to Quiz / Home
```

## 2. How to run

1. Open the project folder in **Android Studio** (File → Open).
2. Let Gradle sync finish. It downloads Gradle 9.5.0 and the dependencies the first time.
3. Run on an emulator (**API 33 or higher recommended**, so the notification permission prompt appears) or on a phone with USB debugging enabled.

Tools used: Gradle 9.5.0, AGP 9.3.3 (with built-in Kotlin support), Kotlin 2.2.10, compileSdk/targetSdk 35, minSdk 26. Android Studio's bundled JDK works.

## 3. How to run the tests

- In Android Studio: right-click `app/src/test` → **Run Tests**.
- From a terminal: `./gradlew test` (Windows: `gradlew.bat test`).

There are 20 JUnit tests in `QuizLogicTest.kt`, `QuestionBankTest.kt`, `QuizValidatorTest.kt` and `ResultStatsTest.kt`.

## 4. Syllabus mapping

| Unit | Feature | File(s) |
|---|---|---|
| I | Standard Gradle project, version catalog, manifest with 2 activities | `settings.gradle.kts`, `app/build.gradle.kts`, `gradle/libs.versions.toml`, `AndroidManifest.xml` |
| II | `data class Question` / `Category` | `data/Question.kt` |
| II | Lists, `find`, `sumOf`, lambdas | `data/QuestionBank.kt` |
| II | Functions, `when`, null safety (`Int?`, `getOrNull`, `?.let`, `?:`) | `logic/QuizLogic.kt`, `ui/screens/ResultScreen.kt` |
| II | `apply` scope function when building intents | `MainActivity.kt`, `util/NotificationHelper.kt` |
| III | All lifecycle callbacks logged | `MainActivity.kt` |
| III | `rememberSaveable` keeps quiz progress across rotation | `ui/screens/QuizScreen.kt` |
| III | Explicit intent + `putExtra` → `AboutActivity` | `MainActivity.kt`, `AboutActivity.kt` |
| III | Implicit `ACTION_SEND` intent for Share | `MainActivity.kt` |
| III | Launcher intent filter | `AndroidManifest.xml` |
| III | Passing data between screens with nav arguments | `ui/navigation/QuizNavGraph.kt` |
| IV | Composables, Row / Column / Box | all files in `ui/screens/` |
| IV | Logo `Image` | `HomeScreen.kt`, `AboutActivity.kt` |
| IV | `Box` + `CircleShape` (score circle, question chips) | `ResultScreen.kt`, `QuizScreen.kt` |
| IV | Selected option highlighted through state | `QuizScreen.kt` (`OptionItem`) |
| V | Navigation Compose: NavHost, NavController, 5 routes with arguments (incl. admin) | `ui/navigation/QuizNavGraph.kt` |
| IV | Admin forms: `OutlinedTextField`, `RadioButton`, `FilterChip`, `AlertDialog`; `mutableStateListOf` updates Home live | `ui/screens/AdminScreen.kt`, `QuizEditorScreen.kt`, `data/QuizRepository.kt` |
| VI | Saving custom quizzes to a JSON file with `try/catch` for `IOException` / `JSONException` | `data/QuizRepository.kt` |
| V | `LazyVerticalGrid` / `LazyRow` / `LazyColumn` | `HomeScreen.kt` / `QuizScreen.kt` / `ResultScreen.kt` |
| V | Material 3 theme: colours, typography, shapes, dark mode | `ui/theme/Color.kt`, `Type.kt`, `Theme.kt` |
| V | `TopAppBar` on every screen | all screens + `AboutActivity.kt` |
| VI | `POST_NOTIFICATIONS` in manifest + runtime request | `AndroidManifest.xml`, `ui/components/NotificationPermissionCard.kt` |
| VI | Logcat (`Log.d` / `Log.w` / `Log.e`) | `MainActivity.kt`, `QuizScreen.kt`, `NotificationHelper.kt`, others |
| VI | `try/catch` around share intent and notification | `MainActivity.kt`, `util/NotificationHelper.kt` |
| VI | JUnit unit tests (incl. admin input validation) | `app/src/test/.../QuizLogicTest.kt`, `QuestionBankTest.kt`, `QuizValidatorTest.kt` |

## 5. Demo script for the viva

a. Open **Logcat** and filter by `QuizQuestLifecycle`. Launch the app and point out **onCreate → onStart → onResume**.

b. On the Home screen, tap **Allow** on the notification card and accept the permission.

c. Start a quiz and answer 2 questions. **Rotate the phone.** Show that the current question and the answers are kept, and that Logcat shows `onCreate (re-created after rotation: true)`.

d. Finish and **Submit**. Show the notification with the score, then scroll through the **Answer review**.

e. Tap **Share score** to show the system chooser (implicit intent).

f. Go Home and tap the **Info** icon in the app bar to open About (explicit intent). Point out that the category and question counts came from `putExtra()`.

g. Press the phone's **Home** button and show **onPause → onStop** in Logcat.

h. Tap the **lock** icon, enter 1234, create a quiz, add two questions, go back to Home and play it. Restart the app to show it was saved.

i. Run the unit tests (right-click `app/src/test` → Run Tests) and show 20 passing.

## 6. Prototype in Base44

The three screens (Home, Quiz, Result) were first prototyped in Base44.

**Screenshots and prototype vs. final comparison**

_TODO: add Base44 screenshots here._

| Screen | Base44 prototype | Final app | Differences |
|---|---|---|---|
| Home | | | |
| Quiz | | | |
| Result | | | |

**Benefits of AI-assisted development**

- Fast to get a working first version and try out layouts.
- Helps with boilerplate (Gradle setup, imports, theme files).
- Good for exploring different UI ideas before committing to one.

**Limitations**

- Generated code still has to be read, understood and tested by the developer.
- It can use outdated or mismatched library versions.
- A prototype tool does not show Android-specific concepts such as the lifecycle, intents or permissions.

## 7. Likely viva questions

**What is the difference between an explicit and an implicit intent?**
An explicit intent names the exact component to start (`Intent(this, AboutActivity::class.java)`). An implicit intent only describes an action (`ACTION_SEND`), and Android finds apps that can handle it, showing a chooser.

**`remember` vs `rememberSaveable`?**
`remember` keeps a value across recompositions but loses it when the activity is re-created (for example on rotation). `rememberSaveable` also saves it in the saved-instance-state bundle, so the quiz progress survives rotation.

**Why `LazyColumn` instead of `Column`?**
`LazyColumn` only composes the items that are visible on screen, so it stays fast for long lists. A `Column` composes every child at once.

**What does a data class give you?**
`equals()`, `hashCode()`, `toString()`, `copy()` and `componentN()` functions, generated automatically from the constructor properties.

**What happens if the notification permission is denied?**
The app still works. The card changes to "Notifications are off…", and `NotificationHelper.showResult` checks the permission, logs a warning and returns without posting.

**How does the admin panel save quizzes?**
`QuizRepository` turns the custom quizzes into JSON with `org.json` (built into Android) and writes it to a file in `context.filesDir`. On start-up `MainActivity` calls `QuizRepository.init()`, which reads the file back. The list is a `mutableStateListOf`, so screens recompose when a quiz is added or deleted.

**Why is `minSdk` 26?**
API 26 (Android 8.0) introduced notification channels and adaptive icons, which the app uses directly without version checks. It still covers almost all active devices.

**Why is the scoring logic in a separate file?**
`QuizLogic.kt` is pure Kotlin with no Android imports, so it can be unit-tested with plain JUnit on the computer, without an emulator. It also keeps the UI code simple.

**Why encode the answers as a string?**
Navigation route arguments are simple types. `encodeAnswers` turns `[1, null, 3]` into `"1,-1,3"`, and `decodeAnswers` turns it back on the Result screen.

**What does `popUpTo(Routes.HOME)` do?**
It removes screens above Home from the back stack, so pressing Back on the Result screen returns to Home instead of to a finished quiz.
