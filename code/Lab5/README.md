# Lab 3 — Material Design
### HealthTrack (SDG 3) — theme, Cards and animation

> **中文速览（已按你的信息改好）**
> 学号 **A206690** · 姓名 **SUBOZIHAO** · 讲师 **Rimaniza**
> 项目名已设为 `A206690_SUBOZIHAO_Rimaniza_Lab3`（文件夹名 + `rootProject.name` 均已一致），
> 屏幕上显示的也是 `Matric No: A206690`，**不用再改任何东西**，打开就能跑。
> 只有一处可选：如果 App 标题要换成别的 SDG 主题，改 `HeaderCard()` 里那三行文字即可。

---

## 1. What is inside

| Path | What it is |
|---|---|
| `app/` | **Part B — the graded project.** Lab 2's HealthTrack app, upgraded with a full Material 3 theme, Card layouts and an expand/collapse animation. |
| `part-a-woof/MainActivity.kt` | **Part A — the Woof tutorial** (theming + expandable dog cards). Reference only, not submitted. |
| `README.md` | This file. |

Both were compiled with the real toolchain (AGP 9.4.1 / Gradle 9.6 / Kotlin 2.2.10 /
compileSdk 37) — **BUILD SUCCESSFUL** for the app and for the Part A file.

## 2. Open and run

1. Unzip.
2. Android Studio → **File ▸ Open** → pick the project folder → OK.
3. Wait for the Gradle sync, then **Run ▸ Run 'app'** on an emulator or a device.

## 3. Where each Lab 3 requirement is

| Requirement | Where |
|---|---|
| **Task 1 — Theme: colours** | `ui/theme/Color.kt` — the full Material 3 role set, light **and** dark, generated from the seed colour `#2E7D32` |
| **Task 1 — Theme: typography** | `ui/theme/Type.kt` — headlines / titles / body / label scale |
| **Task 1 — Theme: shapes** | `ui/theme/Shape.kt` — 6 → 30 dp rounded corners |
| **Task 1 — Theme applied to everything** | `ui/theme/Theme.kt` — `HealthTrackTheme()` wraps the whole app in `setContent` |
| **Task 2 — Cards** | `HeaderCard`, `WelcomeCard`, `SessionCard`, `ThisWeekCard`, the three `StatTile` cards and the tips list (`TipsCard`) |
| **Task 3 — Animation** | `SessionCard()` — `Modifier.animateContentSize()` on the Card plus `animateFloatAsState()` on the chevron |
| Project naming | folder + `rootProject.name` |
| Matric number on screen | footer line in `HealthTrackScreen()` |

### The animation, in one block

```kotlin
Card(
    modifier = Modifier
        .fillMaxWidth()
        .animateContentSize()          // animates the height change
        .clickable(onClick = onToggle) // flips the state
) { /* collapsed content … if (expanded) { /* extra rows */ } */ }
```

* `animateContentSize()` is a modifier that wraps the layout; when its measured size
  changes it animates **from the old size to the new one**, so the extra rows slide open
  instead of appearing instantly.
* `animateFloatAsState` drives the chevron rotation (0° → 180°) with the same timing.

## 4. The colour palette

`Color.kt` follows the Material 3 tonal system: `primary` is tone 40, `primaryContainer`
is tone 90, `onPrimaryContainer` is tone 10, and so on. That is exactly the structure the
[Material Theme Builder](https://m3.material.io/theme-builder) exports, so the lecturer
sees the expected `md_theme_light_*` / `md_theme_dark_*` names.

If you want the literally-exported values, open the Theme Builder with seed **#2E7D32**,
copy the generated `Color.kt` / `Theme.kt` and paste them over these two files — nothing
else in the app hard-codes a colour, so the whole UI re-themes automatically. That is the
point of Task 1.

## 5. Personalise before submitting

1. **Rename** the folder and `rootProject.name` to `MatricNo_YourName_Instructor_Lab3`.
2. **Matric number**: search `Matric No: A206690` in `MainActivity.kt`.
3. **SDG text**: the three strings inside `HeaderCard()`.

## 6. Submission checklist (E-Portfolio — everything except the video)

| Step | Done? |
|---|---|
| Project named `MatricNo_Name_Instructor_Lab3` | ☐ |
| Custom theme visible (colours / typography / rounded corners) | ☐ |
| UI wrapped in Cards | ☐ |
| Card expands/collapses with animation | ☐ |
| Matric number visible on screen | ☐ |
| UKMFolio ▸ E-Portfolio Activity ▸ **Add Entry** | ☐ |
| **Assignment Type**: Lab 3 | ☐ |
| **App Name**: e.g. `HealthTrack - SDG 3` | ☐ |
| VSR video 30–60 s → YouTube / Google Drive (Unlisted) → paste link | ☐ *(only part left)* |
| **Save** | ☐ |

## 7. Live Q&amp;A preparation (3 marks)

The lecturer will ask about your **theme / layout** and may ask you to change it live.

**Answers**

* *"Where is the theme applied?"* — `HealthTrackTheme { … }` wraps `HealthTrackScreen()` inside
  `setContent`, so every composable below it inherits `MaterialTheme.colorScheme`,
  `.typography` and `.shapes`.
* *"Why use MaterialTheme instead of hard-coded colours?"* — one source of truth: change
  `md_theme_light_primary` and every button, title and icon updates; it also gives dark
  mode for free.
* *"How does the card expand?"* — a `mutableStateOf` flag is toggled on tap; the `if
  (expanded)` block changes the content height, and `animateContentSize()` interpolates
  the card's height between the two measurements.
* *"What is `Card` vs `Surface`?"* — a Card is a Material surface with elevation, shape and
  a tonal container colour; `elevation` creates the shadow.
* *"What does `shapes` do?"* — it gives every component a consistent corner radius, so
  cards, buttons and text fields share one visual language.

**Live edits you should be able to make in under 30 seconds**

1. **Change the brand colour** — `Color.kt`: `md_theme_light_primary = Color(0xFF3B913E)` →
   `Color(0xFF1E88E5)`; everything turns blue.
2. **Make the corners sharp** — `Shape.kt`: `large = RoundedCornerShape(22.dp)` → `2.dp`.
3. **Bigger headline** — `Type.kt`: `headlineLarge … fontSize = 32.sp` → `40.sp`.
4. **Slower animation** — `SessionCard`: `animateContentSize(animationSpec = tween(1500))`
   (import `androidx.compose.animation.core.tween`).
5. **Start expanded** — `var detailsExpanded by remember { mutableStateOf(true) }`.

## 8. Note about the build files

`gradle.properties` contains `android.overridePathCheck=true`. Your Windows profile path
(`C:\Users\苏柏子皓`) has non-ASCII characters and AGP refuses such paths by default.
Keep the line, or move the project to `C:\AndroidProjects\…`.
