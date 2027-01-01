# Lab 2 — Interaction &amp; State with Jetpack Compose
### "HealthTrack" (SDG 3 — Responsible Consumption &amp; Production)

> **中文速览（已按你的信息改好）**
> 学号 **A206690** · 姓名 **SUBOZIHAO** · 讲师 **Rimaniza**
> 项目名已设为 `A206690_SUBOZIHAO_Rimaniza_Lab2`（文件夹名 + `rootProject.name` 均已一致），
> 屏幕上显示的也是 `Matric No: A206690`，**不用再改任何东西**，打开就能跑。
> 只有一处可选：如果 Lab 1 选的不是 HealthTrack 这个 SDG App，改 `HeaderCard()` 里的
> 标题和副标题文字即可，交互/主题部分不用动。

---

## 1. What is inside

| Folder | What it is |
|---|---|
| `app/` | **Part B — the graded project.** Full Android Studio project, ready to run. |
| `part-a-tip-calculator/MainActivity.kt` | **Part A — the "Tip Time" tutorial code** (reference only, not submitted). |
| `README.md` | This file. |

Build status: the project was compiled with the real Android toolchain
(AGP 9.4.1 / Gradle 9.6 / Kotlin 2.2.10 / compileSdk 37) and produced
`app-debug.apk` with **BUILD SUCCESSFUL**. The Part A file was compiled too.

## 2. Open and run

1. Unzip the folder.
2. Android Studio → **File ▸ Open** → select the project folder → OK.
3. Wait for Gradle sync to finish (it downloads dependencies on the first sync).
4. Pick an emulator (API 24 or newer) and press **Run ▸ Run 'app'**.

## 3. Where the Lab 2 requirements are

| Requirement from the lab sheet | Where it lives in the code |
|---|---|
| At least **one TextField** for user input | `OutlinedTextField(...)` inside `WelcomeCard()` |
| At least **one Button** | `Button(onClick = onStartClick)` — label "Start session" |
| **`remember { mutableStateOf("") }`** for state | Top of `HealthTrackScreen()` — `nameInput` and `savedName` |
| **UI updates dynamically** when typing + clicking | The live character counter under the field, and `GreetingCard` which appears only after the button is pressed |
| Project name `MatricNo_Name_Instructor_LabXX` | Folder name + `rootProject.name` in `settings.gradle.kts` |
| Matric number visible on screen (needed for the video evidence) | The footer line `Matric No: ...` in `HealthTrackScreen()` |

### The state code, in one block

```kotlin
var nameInput by remember { mutableStateOf("") }   // updated on every keystroke
var savedName by remember { mutableStateOf("") }   // updated only when the button is pressed
```

* `mutableStateOf("")` creates a **snapshot state** object that Compose can observe.
* `remember { ... }` keeps that object **alive across recompositions**, so the value is not
  thrown away each time the screen redraws.
* `by` + `getValue`/`setValue` lets you write `nameInput = "Ali"` instead of
  `nameInput.value = "Ali"`.
* Reading `nameInput` inside `HealthTrackScreen()` means Compose knows this screen depends on it,
  so **typing triggers recomposition**.

The state lives in `HealthTrackScreen()` and is passed *down* to `WelcomeCard()` as a value plus
callbacks (`onNameChange`, `onStartClick`). That is **state hoisting** — the card stays
stateless and reusable, and the single source of truth stays at the top.

## 4. Personalise before submitting

1. **Rename the project** (two places, both must match):
   * the folder name, e.g. `A213456_AliBinAbu_DrAhmad_Lab2`
   * `rootProject.name = "..."` on the last-but-one line of `settings.gradle.kts`
2. **Your matric number**: in `MainActivity.kt`, search for `Matric No: A206690` and replace it.
   (It is also a good idea to put it inside `HeaderCard()` so it is big on screen for the video.)
3. **Your SDG app name**: edit the strings inside `HeaderCard()` —
   `"SDG 3"`, `"HealthTrack"`, `"Good Health & Well-being"`.
   Change the package name too if you like (Android Studio ▸ right-click package ▸ Refactor ▸ Rename),
   but that is optional; the lab only grades the project *name* format.

## 5. Submission checklist (E-Portfolio — everything except the video)

| Step from the lab sheet | Done? |
|---|---|
| Project named `MatricNo_Name_Instructor_Lab2` | ☐ |
| App builds and runs on the emulator | ☐ |
| TextField + Button + `remember { mutableStateOf }` working | ☐ |
| Matric number visible on the screen | ☐ |
| UKMFolio ▸ **E-Portfolio Activity** ▸ **Add Entry** | ☐ |
| **Assignment Type**: Lab 2 | ☐ |
| **App Name**: e.g. `HealthTrack - SDG 3` | ☐ |
| VSR video 30–60 s recorded and uploaded to YouTube, link pasted | ☐ *(the only part left for you)* |
| **Save** the entry | ☐ |

## 6. Live Q&amp;A preparation (3 marks)

The lecturer will ask a question about your state code **and may ask you to modify it live**.
Rehearse these five answers and four edits.

**Answers**

* *"Explain what `remember` does."* — It keeps the state object in memory across
  recompositions; without it, every redraw would create a brand-new `mutableStateOf("")` and the
  text the user typed would disappear.
* *"What does `mutableStateOf` do?"* — It creates a value that Compose observes. When it changes,
  every composable that read it is recomposed, so the screen updates automatically.
* *"Why is the state in `HealthTrackScreen` and not in `WelcomeCard`?"* — State hoisting: the parent
  owns the source of truth and passes it down, so the child stays stateless, testable and reusable.
* *"What happens if you delete `remember`?"* — The field clears as you type, because each
  recomposition makes a fresh state object.
* *"When would you use `rememberSaveable`?"* — When the value must also survive a configuration
  change (screen rotation) or process death; `remember` alone loses it on rotation.

**Live edits you can do in under 30 seconds**

1. **Change the button label** — in `WelcomeCard()`: `Text("Start session")` → `Text("Say hello")`.
2. **Capitalise the greeting** — `"Welcome back, $name!"` → `"Welcome back, ${name.uppercase()}!"`.
3. **Add a reset button** — after the first `Button`, add:
   ```kotlin
   Button(onClick = { nameInput = ""; savedName = "" }) { Text("Reset") }
   ```
4. **Make the state survive rotation** — replace both `remember` with `rememberSaveable`
   and add `import androidx.compose.runtime.saveable.rememberSaveable`.

## 7. Note about the build files

`gradle.properties` contains `android.overridePathCheck=true`. Your Windows user folder
(`C:\Users\苏柏子皓`) contains non-ASCII characters, and AGP refuses to build from such a path
unless this flag is set. Keep the line, or move the project to `C:\AndroidProjects\...` instead.
