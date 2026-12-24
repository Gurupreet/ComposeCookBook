# Contributing to ComposeCookBook

Thanks for helping out! ComposeCookBook is a gallery of Compose widgets, screens and
demos. All contributions are welcome — please read the
[Code of Conduct](CODE_OF_CONDUCT.md) first and follow the conventions below so that the
automated quality gates keep passing.

## What to add and where

- New widget, tool or UI element: add it to the **Widget screen** (or as a standalone
  module under `components/`).
- Feature showcase (Collapsing AppBar, BottomSheets, Dialogs, etc.): add it to
  the **HomeScreen list**.
- Demo UI: add it to the **Demo UI** section (or a dedicated module under `demos/`).
- Avoid adding new icons or images unless they are really needed.
- Everything you add must support **dark mode**, use `ComposeCookBookMaterial3Theme`
  for new Material 3 screens, and include at least one `@Preview`.
- Where practical, add a Roborazzi golden (see below) and a Robolectric Compose UI test
  so the screen is covered without a device.

## Local setup

- JDK 17
- Android SDK 37 (`compileSdk = 37`, see `buildSrc`)
- Android Studio, or the Gradle wrapper from the command line:

```bash
./gradlew assembleDebug
```

## Running the quality gates

Formatting is enforced by [ktfmt](https://github.com/facebook/ktfmt)
(`googleStyle()`, `maxWidth = 100`, applied to every module in the root
`build.gradle.kts`).

The four checks in [`.github/workflows/pr-quality.yml`](.github/workflows/pr-quality.yml)
run on every PR to `master` and are intended to be registered as required branch
protection checks:

| Job | Command | What it guards |
|---|---|---|
| `unit-tests` | `./gradlew testDebugUnitTest` | JUnit + Robolectric Compose UI + Roborazzi screenshot tests |
| `screenshot-verification` | `./gradlew verifyRoborazziDebug` | Roborazzi golden screenshots |
| `lint` | `./gradlew lintDebug --continue` | Android Lint (incl. Compose lint rules) |
| `ktfmt` | `./gradlew ktfmtCheck` | `ktfmt` googleStyle (max width 100) formatting |

Registering those four job ids as *required status checks* on `master` is a
repository-settings action for the maintainer and is not automated from the workflow.

Before opening a pull request, format and run the checks locally:

```bash
./gradlew ktfmtFormat
./gradlew build --continue
./gradlew ktfmtCheck
./gradlew testDebugUnitTest
./gradlew verifyRoborazziDebug
./gradlew lintDebug --continue
```

## Branches and pull requests

1. Open or pick an issue first, so the change is discussed before it is built.
2. Branch from `master`, with a short descriptive name such as
   `fix/123-short-slug` or `feat/123-short-slug`.
3. Keep the pull request focused on one issue, and link it (`Closes #123`).
4. Fill in the pull request template: problem, solution, how to test, risks,
   and the checklist.
5. For UI changes, say which device/API level you tested, in light and dark
   mode, and with gesture and 3-button navigation where relevant. Add
   screenshots.

## Updating Golden Screenshots

Golden screenshots are captured with [Roborazzi](https://github.com/takahirom/roborazzi)
under [Robolectric](https://github.com/robolectric/robolectric) (no device required) and
stored under each module's `src/test/screenshots/` directory. `verifyRoborazziDebug`
compares the rendered output of every test against its committed baseline and fails when
they differ.

To update the baselines after an intentional visual change:

1. Record new goldens for the affected module(s):

   ```bash
   ./gradlew :components:tags:recordRoborazziDebug
   # or all modules at once:
   ./gradlew recordRoborazziDebug
   ```

   `recordRoborazziDebug` overwrites the PNGs under `src/test/screenshots/` with the
   newly rendered images.

2. Review the generated/changed PNGs (they are ordinary files in the tree) and confirm
   the differences are the intended ones.

3. Commit the updated PNGs together with the code change.

4. Verify the full set is consistent with:

   ```bash
   ./gradlew verifyRoborazziDebug
   ```

### Reviewing diffs in CI

When a preview changes but the golden was not re-recorded, the
`screenshot-verification` job fails and uploads per-image diff PNGs as a
`roborazzi-diffs` artifact (under `**/build/outputs/roborazzi/`). Open that artifact to
see exactly which pixels changed before either re-recording the baseline or fixing the
regression.

Screenshots are captured at `w360dp-h640dp` with `@Config(sdk = [35])`, in light and
dark variants where the preview supports them.

## Reporting security issues

Please do not open a public issue. See [SECURITY.md](SECURITY.md).
