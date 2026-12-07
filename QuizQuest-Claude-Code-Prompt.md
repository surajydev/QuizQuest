# Build "QuizQuest": an Android quiz app (Kotlin + Jetpack Compose)

You are building my university course project for **CSE451: Mobile App Development**. Build a complete, working Android Studio project from scratch in the current directory.

The app must stay **simple and easy to explain in a viva**. Every feature exists because it maps to a syllabus topic (mapping table below). Don't add anything beyond this spec: no ViewModel, Room, Hilt, Retrofit, Firebase, login or backend. Use plain, readable code with short comments that name the syllabus concept each part demonstrates.

---

## 1. What the app does

A user picks a quiz category on the Home screen. They answer 5 multiple-choice questions, one at a time, then see a Result screen with:

- their score
- a percentage and feedback message
- a review of every answer

From the Result screen they can **Retry**, go **Home** or **Share** the score. An **About** screen opens as a separate activity. After a quiz is submitted, a notification shows the score if the user granted notification permission.

### App flow

```
MainActivity (NavHost)
  Home ──category──▶ Quiz ──score + answers──▶ Result
   │                                             │  │
   │ app bar "Info" icon                         │  └─ Share button ──▶ implicit intent (ACTION_SEND)
   ▼                                             └──── on Submit ──▶ notification (runtime permission)
AboutActivity (explicit intent + putExtra)
Result ── Retry / Home ──▶ back to Quiz / Home
```

---

## 2. Syllabus mapping (every row must be visibly present in the code)

| Unit | Syllabus topics | Where it must appear |
|---|---|---|
| I | Android Studio, project structure, components, emulator | Standard Gradle project, `AndroidManifest.xml` with 2 activities, runs on emulator and phone |
| II | Variables, control flow, functions, null safety, collections, OOP, data classes, lambdas, scope functions | `data class Question` / `Category`; questions in `List`s; `Int?` for unanswered answers with `?.let` / `?:`; lambdas for all click callbacks; `apply` when building intents; `when` expressions |
| III | Activity lifecycle, state management, explicit and implicit intents, intent filters, passing data | All lifecycle callbacks logged in `MainActivity`; `rememberSaveable` keeps quiz progress across rotation; explicit intent + `putExtra` to `AboutActivity`; implicit `ACTION_SEND` for Share; launcher intent filter in manifest |
| IV | Composables, Row/Column/Box, images, shapes, buttons, state, dynamic UI | All screens are composables; logo `Image`; `Box` + `CircleShape` for the score circle and question chips; selected option highlights through state |
| V | Navigation Compose, NavHost/NavController, multi-screen, LazyRow/LazyColumn/LazyGrid, click handling, Material Design, themes, colours, typography, shapes, app bars | 3 routes with nav arguments; `LazyVerticalGrid` on Home; `LazyRow` question chips on Quiz; `LazyColumn` on Result; custom Material 3 theme (colours, typography, shapes, dark mode); `TopAppBar` on every screen |
| VI | Permissions (manifest + runtime), Logcat, exception handling, unit testing | `POST_NOTIFICATIONS` in manifest + runtime request; `Log.d` / `Log.e` everywhere useful; `try/catch` around share intent and notification; JUnit tests for scoring and question data |

---

## 3. Tech setup (use exactly these unless a version fails to resolve)

- Kotlin DSL Gradle files (`.kts`) and a version catalog at `gradle/libs.versions.toml`
- Gradle wrapper **8.11.1**, AGP **8.7.3**, Kotlin **2.0.21** with the `org.jetbrains.kotlin.plugin.compose` plugin
- `compileSdk = 35`, `targetSdk = 35`, **`minSdk = 26`**, Java/JVM target 11
- `namespace` and `applicationId`: `com.example.quizquest`
- Dependencies:
  - `androidx.core:core-ktx:1.15.0`
  - `androidx.lifecycle:lifecycle-runtime-ktx:2.8.7`
  - `androidx.activity:activity-compose:1.9.3`
  - Compose BOM `2024.12.01`, with `ui`, `ui-graphics`, `ui-tooling-preview`, `material3` and `material-icons-core`, plus `debugImplementation ui-tooling`
  - `androidx.navigation:navigation-compose:2.8.5`
  - `testImplementation junit:junit:4.13.2`
- Do **not** use dynamic colour, so the custom theme is visible
- Use string routes with `navArgument(...)`, not type-safe serializable routes; they are easier to explain

---

## 4. File structure to create

```
QuizQuest/
├── settings.gradle.kts, build.gradle.kts, gradle.properties, gradle/libs.versions.toml
├── gradle/wrapper/ (wrapper files) + gradlew, gradlew.bat
├── README.md
└── app/
    ├── build.gradle.kts, proguard-rules.pro
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── java/com/example/quizquest/
        │   │   ├── MainActivity.kt
        │   │   ├── AboutActivity.kt
        │   │   ├── data/Question.kt              (data classes)
        │   │   ├── data/QuestionBank.kt          (object with all questions)
        │   │   ├── logic/QuizLogic.kt            (pure Kotlin, no Android imports)
        │   │   ├── ui/navigation/QuizNavGraph.kt (Routes object + NavHost)
        │   │   ├── ui/screens/HomeScreen.kt
        │   │   ├── ui/screens/QuizScreen.kt
        │   │   ├── ui/screens/ResultScreen.kt
        │   │   ├── ui/components/NotificationPermissionCard.kt
        │   │   ├── ui/theme/Color.kt, Type.kt, Theme.kt
        │   │   └── util/NotificationHelper.kt
        │   └── res/
        │       ├── values/strings.xml, themes.xml, colors.xml
        │       ├── drawable/ic_quiz_logo.xml, ic_notification.xml, ic_launcher_foreground.xml
        │       └── mipmap-anydpi/ic_launcher.xml (adaptive icon)
        └── test/java/com/example/quizquest/
            ├── QuizLogicTest.kt
            └── QuestionBankTest.kt
```

---

## 5. Detailed specification per file

### 5.1 `data/Question.kt`

```kotlin
data class Question(val text: String, val options: List<String>, val correctIndex: Int)
data class Category(val id: String, val title: String, val emoji: String, val questions: List<Question>)
```

### 5.2 `data/QuestionBank.kt`

Make it an `object QuestionBank` with:

- `val categories: List<Category>`
- `fun findCategory(id: String): Category?`, using `find`
- `fun totalQuestions(): Int`, using `sumOf`

Use **exactly these questions**. They've been fact-checked; don't change them. The correct answer is shown in **bold**, and `correctIndex` is its 0-based position.

**Category `kotlin`, "Kotlin Basics", emoji 🟣**

1. Which keyword declares a read-only variable in Kotlin? var / **val** / const / let (1)
2. Which operator calls a method only if the variable is not null? !! / :: / **?.** / ?: (2)
3. What does a data class generate automatically? **equals(), hashCode(), toString() and copy()** / Only a constructor / A database table / Only getters (0)
4. Which scope function returns the object itself after configuring it? let / run / with / **apply** (3)
5. Which function creates a list that cannot be changed? mutableListOf() / **listOf()** / arrayListOf() / ArrayList() (1)

**Category `android`, "Android Basics", emoji 🤖**

1. Which lifecycle method is called first when an activity is created? onStart() / onResume() / **onCreate()** / onRestart() (2)
2. Which type of intent opens a specific activity inside your own app? **Explicit intent** / Implicit intent / Sticky intent / Broadcast intent (0)
3. Which file declares an app's activities and permissions? build.gradle.kts / strings.xml / MainActivity.kt / **AndroidManifest.xml** (3)
4. In Jetpack Compose, which layout stacks children on top of each other? Row / **Box** / Column / LazyRow (1)
5. Which composable efficiently shows a long, scrollable vertical list? Column / Row / **LazyColumn** / Box (2)

**Category `gk`, "General Knowledge", emoji 🌏**

1. What is the capital of India? Mumbai / Kolkata / Chennai / **New Delhi** (3)
2. Which planet is known as the Red Planet? **Mars** / Venus / Jupiter / Mercury (0)
3. Who wrote India's national anthem, Jana Gana Mana? Bankim Chandra Chatterjee / **Rabindranath Tagore** / Sarojini Naidu / Subramania Bharati (1)
4. Which is the largest planet in our solar system? Saturn / Earth / **Jupiter** / Neptune (2)
5. At sea level, water boils at what temperature? 90 °C / **100 °C** / 110 °C / 120 °C (1)

### 5.3 `logic/QuizLogic.kt`

Make it an `object QuizLogic` with **no Android imports**, so JUnit can test it. It needs:

- `calculateScore(questions: List<Question>, answers: List<Int?>): Int` counts the indices where `answers.getOrNull(i) == questions[i].correctIndex`. Null answers count as wrong, and a shorter answer list must not crash.
- `percentage(score: Int, total: Int): Int` returns 0 when `total <= 0` (no divide-by-zero), otherwise `score * 100 / total`.
- `feedback(percent: Int): String` uses `when`:
  - 100 → `"Perfect score! 🏆"`
  - ≥70 → `"Great job! 🎉"`
  - ≥40 → `"Good try! 👍"`
  - else → `"Keep practising! 📚"`
- `encodeAnswers(answers: List<Int?>): String` turns `[1, null, 3]` into `"1,-1,3"`, so the list can travel as a navigation argument.
- `decodeAnswers(encoded: String): List<Int?>` reverses it. A blank string gives an empty list, and negative or invalid values become `null`.

### 5.4 `MainActivity.kt` (extends `ComponentActivity`)

- `onCreate`:
  - Log `"onCreate (re-created after rotation: ${savedInstanceState != null})"`.
  - Call `NotificationHelper.createChannel(this)`, then `enableEdgeToEdge()`.
  - Call `setContent { QuizQuestTheme { QuizNavGraph(onOpenAbout, onShareScore, onQuizFinished) } }`.
- Override `onStart`, `onResume`, `onPause`, `onStop`, `onRestart` and `onDestroy`. Each calls `super` and then `Log.d("QuizQuestLifecycle", "<name>")`.
- `private fun openAbout()` uses an **explicit intent**:

  ```kotlin
  Intent(this, AboutActivity::class.java).apply {
      putExtra(EXTRA_CATEGORY_COUNT, ...)
      putExtra(EXTRA_QUESTION_COUNT, ...)
  }
  ```

  then calls `startActivity`.
- `private fun shareScore(message: String)` uses an **implicit intent**: `Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, message) }`.
  - Start it with `Intent.createChooser(...)` inside `try`.
  - In `catch (e: ActivityNotFoundException)`, call `Log.e` and show a `Toast`.
- `onQuizFinished` calls `NotificationHelper.showResult(this@MainActivity, title, score, total)`.
- Tags go in a `companion object`: `TAG = "QuizQuest"` and `LIFECYCLE_TAG = "QuizQuestLifecycle"`.

### 5.5 `AboutActivity.kt`

- A separate `ComponentActivity`. It reads `intent.getIntExtra(EXTRA_CATEGORY_COUNT, 0)` and `EXTRA_QUESTION_COUNT`, then logs them.
- The extra key constants live in its `companion object`.
- It shows a Compose screen inside a `Scaffold`:
  - `TopAppBar` titled "About QuizQuest", with a back arrow (`Icons.AutoMirrored.Filled.ArrowBack`) that calls `finish()`
  - a `verticalScroll` column with the logo `Image`, the app name, "Version 1.0", and "Categories: X • Questions: Y" (the values received from the intent)
  - a line saying it was built with Kotlin and Jetpack Compose for CSE451
  - a small note explaining it was opened with an explicit intent and that the numbers came from `putExtra()`

### 5.6 `ui/navigation/QuizNavGraph.kt`

- `object Routes`:
  - `HOME = "home"`
  - `QUIZ = "quiz/{categoryId}"`
  - `RESULT = "result/{categoryId}/{score}/{answers}"`
  - helper functions `quiz(id)` and `result(id, score, answersEncoded)`
- `@Composable fun QuizNavGraph(onOpenAbout: () -> Unit, onShareScore: (String) -> Unit, onQuizFinished: (String, Int, Int) -> Unit, navController: NavHostController = rememberNavController())`
- **Home** destination: on category click, `navController.navigate(Routes.quiz(category.id))`.
- **Quiz** destination:
  - Declare `navArgument("categoryId") { type = NavType.StringType }` and look up the category.
  - If it's null, show a simple "Category not found" message with a Home button.
  - On submit, first call `onQuizFinished(title, score, total)`, then navigate to Result with `popUpTo(Routes.HOME)`.
- **Result** destination:
  - Declare String, Int and String arguments, and decode the answers with `QuizLogic.decodeAnswers`.
  - **Retry** navigates to `Routes.quiz(id)` with `popUpTo(Routes.HOME)`, which gives fresh quiz state.
  - **Home** calls `navController.popBackStack(Routes.HOME, inclusive = false)`.
  - **Share** calls `onShareScore("I scored $score/$total in ${title} on QuizQuest! 🎯")`.

### 5.7 `ui/screens/HomeScreen.kt`

- `Scaffold` with a `TopAppBar` titled "QuizQuest" on a `primaryContainer` colour, plus an `Icons.Filled.Info` action that calls `onAboutClick`.
- The body is a `LazyVerticalGrid(GridCells.Fixed(2))` with 16dp content padding and 12dp spacing. It contains:
  1. A full-width header item (`span = { GridItemSpan(maxLineSpan) }`): a `Row` with the 64dp logo `Image`, the text "Ready to test yourself?" (`titleLarge`), and "Pick a category to start a quiz." below it.
  2. A full-width item for `NotificationPermissionCard()`.
  3. `items(categories, key = { it.id })`, each a `CategoryCard`:
     - a clickable `Card(onClick = ...)` with `shapes.large` and a `secondaryContainer` colour, 140dp tall
     - the emoji at 32sp, the title in `titleMedium`, and "5 questions" in `bodySmall`
- Add a `@Preview` for `CategoryCard` only. Don't preview the whole HomeScreen, because the permission launcher breaks previews.

### 5.8 `ui/components/NotificationPermissionCard.kt`

- If `Build.VERSION.SDK_INT < TIRAMISU`, return immediately, since no permission is needed.
- `granted` state starts from `ContextCompat.checkSelfPermission(context, POST_NOTIFICATIONS) == PERMISSION_GRANTED`.
- `denied` is held in `rememberSaveable`.
- Register `rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted -> ... }`. It updates both states and logs the result.
- If permission is granted, show nothing.
- Otherwise, show a `Card`:
  - Normally it reads "Allow notifications to get your score after each quiz", with an **Allow** button that calls `launcher.launch(Manifest.permission.POST_NOTIFICATIONS)`.
  - If the user denied, it reads "Notifications are off. You can still play — enable them later in Settings." with no button.

### 5.9 `ui/screens/QuizScreen.kt`

Signature: `QuizScreen(category, onBack, onSubmit: (score: Int, answers: List<Int?>) -> Unit)`. If the question list is empty, show a message and a back button, then `return` (exception-safe).

**State** (must survive rotation):

```kotlin
var currentIndex by rememberSaveable { mutableIntStateOf(0) }
var answers by rememberSaveable { mutableStateOf(List<Int?>(questions.size) { null }) }
val selectedAnswer: Int? = answers[currentIndex]
```

**UI**: a `Scaffold` with a `TopAppBar` (category title and back arrow), wrapping a `verticalScroll` `Column` with 16dp spacing:

1. **QuestionChips**: a `LazyRow` of 40dp circles (`Box` + `clip(CircleShape)` + `background`) numbered 1–5.
   - The current question uses `primary`, answered ones use `primaryContainer`, and the rest use `surfaceVariant`.
   - Clicking a chip jumps to that question.
2. `LinearProgressIndicator(progress = { (currentIndex + 1) / total.toFloat() })`
3. "Question X of 5" in `labelLarge`, `primary` colour
4. The question text in `titleLarge`
5. Four `OptionItem`s.
   - Each is a `Surface(onClick)` with `shapes.medium` and a `BorderStroke`: 2dp `primary` when selected, 1dp `outlineVariant` otherwise. A selected option also gets a `primaryContainer` background.
   - Inside is a `Row` with `RadioButton(selected, onClick = null)` and the text.
   - On click, run `answers = answers.toMutableList().also { it[currentIndex] = index }` and log the selection.
6. A bottom `Row`:
   - `OutlinedButton` "Previous", enabled when `currentIndex > 0`
   - `Button` "Next", which becomes "Submit" on the last question and is enabled only when `selectedAnswer != null`
   - On Submit: compute `QuizLogic.calculateScore`, log it, and call `onSubmit(score, answers)`.

Add a `@Preview` for `OptionItem`.

### 5.10 `ui/screens/ResultScreen.kt`

Signature: `ResultScreen(category, score, answers, onRetry, onHome, onShare)`. Use a `Scaffold` with a `TopAppBar` "Your Result", wrapping a `LazyColumn` with 16dp padding and 12dp spacing:

1. **ScoreSummary**, centred:
   - a 140dp `Box` with `clip(CircleShape)` and a `primaryContainer` background, showing "score/total" (`headlineMedium`) and "X%"
   - the `QuizLogic.feedback` message in `titleLarge`
   - "in <category title>"
2. **Action buttons**:
   - a `Row` with an `OutlinedButton` "Home" (`Icons.Filled.Home`) and a `Button` "Retry" (`Icons.Filled.Refresh`), each `weight(1f)`
   - below it, a full-width `FilledTonalButton` "Share score" (`Icons.Filled.Share`)
3. The heading "Answer review"
4. `itemsIndexed(category.questions)`, each a **ReviewItem** `Card`:
   - "N. question text"
   - `Icons.Filled.CheckCircle` in `secondary` colour if correct, `Icons.Filled.Close` in `error` colour if wrong
   - "Your answer: …", using `selected?.let { options.getOrNull(it) } ?: "Not answered"`
   - "Correct answer: …" when the answer is wrong

### 5.11 `util/NotificationHelper.kt` (object)

- `CHANNEL_ID = "quiz_results"`
- `createChannel(context)` creates a `NotificationChannel` with `IMPORTANCE_DEFAULT` and the name and description from `strings.xml`.
- `showResult(context, title, score, total)`:
  - On API 33+, if permission isn't granted, `Log.w` and return.
  - Build the tap action: `context.packageManager.getLaunchIntentForPackage(context.packageName)?.let { PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_IMMUTABLE) }`. Note the null safety.
  - Build with `NotificationCompat.Builder`:
    - small icon `R.drawable.ic_notification`
    - title "Quiz complete: $title"
    - text "You scored $score out of $total"
    - `setAutoCancel(true)` and `setContentIntent(pendingIntent)`
  - Call `NotificationManagerCompat.from(context).notify(1001, …)` inside `try/catch (e: SecurityException)`.
  - Mark the function `@SuppressLint("MissingPermission")`, with a comment explaining that the permission is checked just above.

### 5.12 Theme (`ui/theme/`)

- **Color.kt**:
  - Light: primary `#4F46E5`, onPrimary white, primaryContainer `#E0E7FF`, onPrimaryContainer `#1E1B4B`, secondary `#0F766E`, secondaryContainer `#CCFBF1`, onSecondaryContainer `#042F2E`, tertiary `#F59E0B`
  - Dark: primary `#A5B4FC`, onPrimary `#1E1B4B`, primaryContainer `#3730A3`, onPrimaryContainer `#E0E7FF`, secondary `#5EEAD4`, secondaryContainer `#115E59`, onSecondaryContainer `#CCFBF1`, tertiary `#FCD34D`
- **Type.kt**: override these styles in `Typography`:
  - `headlineMedium`: Bold 28sp
  - `titleLarge`: SemiBold 22sp
  - `titleMedium`: SemiBold 17sp
  - `bodyLarge`: 16sp / 24sp line height
- **Theme.kt**:
  - `Shapes(small = 8.dp, medium = 16.dp, large = 24.dp)`, all `RoundedCornerShape`
  - `QuizQuestTheme(darkTheme = isSystemInDarkTheme())` applies the colour scheme, typography and shapes

### 5.13 Manifest and resources

- **Manifest**:
  - `<uses-permission android:name="android.permission.POST_NOTIFICATIONS"/>`, with a comment
  - `MainActivity` exported with the MAIN/LAUNCHER intent filter
  - `AboutActivity` with `exported="false"`
  - `android:icon="@mipmap/ic_launcher"`, theme `@style/Theme.QuizQuest`
- **themes.xml**: `Theme.QuizQuest` with parent `android:Theme.Material.Light.NoActionBar`
- **strings.xml**: `app_name`, `about_title`, `share_chooser_title`, `no_share_app`, `notification_channel_name`, `notification_channel_description`
- **Vector drawables**, all built from the Material "check" path `M9,16.17L4.83,12l-1.42,1.41L9,19 21,7l-1.41,-1.41z`:
  - `ic_quiz_logo`: an indigo circle with a white check, scaled to 0.6 around the centre
  - `ic_notification`: a white check, 24dp
  - `ic_launcher_foreground`: 108dp, with the check scaled 2.5× and translated 24,24
- **Adaptive icon**: `mipmap-anydpi/ic_launcher.xml` with background `@color/ic_launcher_background` (`#4F46E5`), the foreground drawable and a monochrome layer

### 5.14 Unit tests (`app/src/test/...`, JUnit 4)

**`QuizLogicTest`** uses 4 sample questions with correct indices 0, 1, 2, 3, and checks:

- all correct gives 4
- all wrong gives 0
- `[0, null, 2, null]` gives 2
- a shorter answer list doesn't crash
- `percentage(3, 4)` is 75 and `percentage(0, 0)` is 0
- all four feedback bands
- encode/decode round trip: `"1,-1,3,0"` turns back into the same list

**`QuestionBankTest`** checks:

- every question has 4 options and a `correctIndex` within range
- category ids are unique
- `findCategory("kotlin")` isn't null and `findCategory("does-not-exist")` is null

---

## 6. README.md (write it for a student explaining the project in a viva)

Include:

1. **What the app is**, with a screen-flow diagram in text.
2. **How to run**: open in Android Studio, let Gradle sync, run on an emulator (API 33+ recommended, so the permission prompt appears) or a phone.
3. **How to run tests**: right-click `app/src/test` → Run Tests, or `./gradlew test`.
4. **Syllabus mapping table**: unit → feature → file name.
5. **Demo script for the viva**, step by step:
   - (a) Open Logcat and filter `QuizQuestLifecycle`. Launch the app and point out onCreate → onStart → onResume.
   - (b) Allow the notification permission.
   - (c) Start a quiz, answer 2 questions, **rotate the phone**, and show that progress is kept and `onCreate (re-created after rotation: true)` was logged.
   - (d) Submit, then show the notification and the answer review.
   - (e) Tap Share to show the chooser (implicit intent).
   - (f) Open About from the app bar (explicit intent, with data shown).
   - (g) Press Home on the phone and show onPause → onStop.
   - (h) Run the unit tests.
6. **Base44 note**: I'll prototype the 3 screens in Base44 first. Leave a short section for me to add screenshots and a prototype-vs-final comparison, and briefly list the benefits and limitations of AI-assisted development.
7. **"Likely viva questions" section** with short answers, for example:
   - explicit vs implicit intent
   - `remember` vs `rememberSaveable`
   - why LazyColumn instead of Column
   - what a data class gives you
   - what happens if the permission is denied
   - why `minSdk` is 26
   - why the scoring logic lives in a separate file

---

## 7. How to work

1. Build in phases, and after each phase run `./gradlew assembleDebug` (and `./gradlew test` once tests exist). Fix every error before moving on:
   1. Gradle setup, theme and an empty MainActivity
   2. Data and logic, plus unit tests
   3. Home screen and navigation
   4. Quiz screen
   5. Result screen
   6. Intents, About activity and lifecycle logs
   7. Permission and notification
   8. README
2. If the Gradle wrapper files are missing, generate them with `gradle wrapper --gradle-version 8.11.1`, or tell me to open the project in Android Studio. Don't hand-write the wrapper jar.
3. If a dependency version doesn't resolve, use the nearest stable version and tell me which one you changed.
4. Keep every file short and readable. Prefer clear names over clever code. Each file starts with a 1–3 line comment saying what it does and which syllabus unit it covers.
5. Don't add features, libraries or screens that aren't in this spec.
6. At the end, give me:
   - the file tree
   - the build and test results
   - a checklist confirming each row of the syllabus-mapping table is implemented, with file names

## 8. Done means

- `./gradlew assembleDebug` succeeds and `./gradlew test` passes (10 tests).
- The app launches, all 3 categories work, and Next/Previous/Submit/Retry/Home/Share/About all work.
- Rotating the phone mid-quiz keeps the current question and answers.
- On Android 13+, the permission card appears. Allowing it gives a notification after Submit, and denying it still lets you play.
- Lifecycle callbacks appear in Logcat under `QuizQuestLifecycle`.
- Dark mode looks correct.
