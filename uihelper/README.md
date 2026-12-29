# uihelper

`uihelper` is an Android UI framework for settings-oriented and utility-style apps.

Its design goal is:

- write business pages once
- switch between Material, MIUIX, Glasmio, and Fluent skins behind one abstraction layer
- keep project-specific widgets and business models out of the framework

This module is intended to be extractable and reusable in other projects.

## Reuse

`uihelper` is a standalone Android library project. It requires `compileSdk 37.2`, `minSdk 29`, Java/JVM 17 bytecode, and the Kotlin Compose compiler plugin. A JDK 21 build runtime is fine; the consumer does not have to match it. Its `rememberNavigator` uses a JVM-17-safe saver equivalent to MIUIX Nav's, because MIUIX Nav 0.9.5-rc06's own `rememberNavBackStack` is an inline JVM-21 API. This retains back-stack save/restore and allows JVM-17 consumers to call the public inline helper.

### MIUIX blur on API 29–32

The upstream `miuix-blur-android` 0.9.5-rc06 AAR declares `minSdk 33` even though the rest of the MIUIX UI used here supports older Android versions. `uihelper` includes a scoped `tools:overrideLibrary` for that artifact in its own manifest, so consumers can retain `minSdk 29` without adding a second manifest override.

Live MIUIX blur requires RenderEffect and RuntimeShader (Android 13 / API 33 or later). Android 12 and 12L can keep supported OS4 native chrome, menus, and dialogs with static materials. Components that require a live backdrop use their existing fallback, and Android 10 and 11 retain classic MIUIX chrome. Keep the capability guard in `miuix/effect/Blur.kt` in sync when upgrading MIUIX.

JVM-17 consumers can also use this library's reified `rememberNavigator` helper; do not call upstream MIUIX Nav's JVM-21 inline helper directly from a JVM-17 module. In projects with strict module dependency boundaries, consume the published AAR from a UI module (or classify the included module explicitly); do not add this UI dependency to a headless SDK module.

For active development, add this repository as a Git submodule or sibling directory, then include the **independent build** in the consumer's `settings.gradle.kts`. This preserves uihelper's own version catalog and plugin versions:

```kotlin
includeBuild("uihelper")
```

Consume it using the matching published coordinates (Gradle composite-build substitution):

```kotlin
dependencies {
    implementation("io.github.xiaotong6666:uihelper:<git-commit-count>")
}
```

Do **not** use `include(":uihelper")` with the current standalone build: it merges the consumer's `libs` catalog with uihelper's catalog and can silently resolve a different toolchain. Both projects must be configured for compatible Compose / Android APIs. Add a separate version-catalog mapping if the consumer uses aliases.

For a local binary dependency, publish the release AAR from this directory:

```bash
./gradlew publishReleasePublicationToMavenLocal
# For an unpublished smoke version that cannot overwrite a released commit-count version:
./gradlew publishReleasePublicationToMavenLocal -Puihelper.version=local-smoke
```

Then add `mavenLocal()` to the consumer's repositories and use:

```kotlin
implementation("io.github.xiaotong6666:uihelper:<git-commit-count>")
```

The default published version is `git rev-list --count HEAD` from the `uihelper` repository. Override it with `-Puihelper.version=...` for a uniquely named unpublished build; this override does not change any committed release. **Changes in a Git submodule worktree are not fetched by another project until committed and the consumer updates its submodule SHA.**

### Consumer API contracts

- Theme-scoped defaults: `GlasmioConfig` (native appearance, checked switch and settings icon tint, navigation compaction, sheet fit), `MiuixConfig` (blur, floating bar, card press transform), `InteractionConfig` (Compose haptics and UIHelper-managed overscroll), `ResponsiveConfig` (rail breakpoints), and `ContentSpacingConfig` (page and sheet spacing). Explicit component parameters override these defaults. The legacy `LocalMiuixBlurEnabled` is derived from `MiuixConfig.blurEnabled` unless explicitly provided. `UiContentSpacing.current` reads the configured presets; the legacy constants remain unchanged. Native Glasmio page overscroll is owned by the upstream scaffold and is not overridden by the UIHelper overscroll setting.

- `AdaptiveTheme(glasmioConfig = GlasmioConfig(switchOnTintColor = ...))` sets the checked tint of UIHelper's Glasmio settings switches. Pass `Color.Unspecified` (the default) for native green, a theme primary color to follow app branding, or an explicit Compose `Color` for a custom tint. Unchecked tint and native switch interaction are unchanged.
- `AdaptiveTheme` accepts the app's optional `materialColorScheme` and `themeController`. A consumer controls branding; uihelper only provides standalone defaults. `materialCompatibilityColorSchemeFromMiuix` maps the active MIUIX palette into Material roles when a shared Material component must render inside the MIUIX skin, while `AdaptiveInteractionRuntime` installs the final skin-specific indication and overscroll locals after an app-owned theme layer.
- `Navigator<T>` uses typed mutation methods and allows duplicate routes with `push`. Use `pushSingleTop` or `pushUnique` explicitly when appropriate. Define a serializable route hierarchy when using `rememberNavigator`; do not mutate its public `backStack` except to integrate it with a host.
- `AdaptiveNavigationShell` defaults to first-page Back and responsive navigation rail, but callers can configure `backBehavior`, `onBackRequested`, `navigationRail`, and `swipeNavigationEnabled`. Pager/chrome synchronization is configurable through `pageSyncMode`: the default `NavigationShellPageSyncMode.SelectedPage` updates the top bar and navigation selection as soon as a destination is selected while `isCurrentPage` remains tied to the settled page; `NavigationShellPageSyncMode.VisiblePage` preserves the previous behavior in which the title, navigation highlight and `isCurrentPage` follow the page physically occupying most of the viewport during the transition. MIUIX chrome also ignores vertical nested-scroll deltas while the horizontal pager is moving, avoiding competing collapse state updates. All MIUIX tabs use one consistent, single-line native expanded-title measurement so switching between titles of different widths never changes the shared collapse range. The visible expanded heading is rendered in an independent row (one line with ellipsis), where an optional `largeTitleLeadingContent` slot reserves space only on the leading side; when paired with `leadingContent`, the compact glyph uses the same upward-fade Folme reveal as MIUIX's native compact title. The compact native title keeps its default horizontal padding and can use `compactTopBarTitle`; `materialTitleContent` can render an app-owned Material title without introducing a duplicate navigation glyph. Pages with child-owned drag/pinch regions should set `pagerGesturePolicy = NavigationShellPagerGesturePolicy.RegionAware` and apply `Modifier.then(pagerSwipeExclusion())` to those regions: gestures beginning there stay with the child, while swipes elsewhere still navigate. Each `NavigationShellItem` may also supply app-owned `leadingContent` and `trailingContent`; none of these slots assume app-specific branding.
- `rememberExpandableSectionState(identity = ...)` accepts a stable business ID, **never localized display text**. The default is positional state; when used in reorderable lists, wrap the call in a stable Compose `key(id)` or a keyed lazy item.
- `LabeledValueLayout` in `Auto` mode queries child intrinsic widths; use `mode = LabeledValueMode.Stacked` for children without intrinsic measurement support.
- `WrapSafeText` inserts visual U+200B breaks. Accessibility receives the original text, but selection may contain U+200B; explicit copy actions must use the original model value.
- Domain-shaped `HomeStatusCard` and `UpdatePromptDialogMiuix` are optional recipes, not required shell primitives. Release notes, status meanings, actions, and translations belong to the consumer.
- `StatusHeroCardMiuix` accepts optional, app-owned `metaContent` and `actionContent` slots. Both live inside one status hero, with a large decorative glyph clipped at the bottom/right card edges while its interior remains visible; metadata is restricted to the left column. The original `footer` slot remains supported for existing consumers. Interactive cards use native Tilt and visible pressed indication; uihelper does not know about build details, export, or any other app domain.

### Verification

Run uihelper's contract tests, independent Release AAR build, and its **separate**
consumer source build (which does not import Duck or share Duck's catalog):

```bash
./gradlew :testDebugUnitTest :assembleRelease
./gradlew -p smoke :consumer:compileDebugKotlin
```

The independent consumer source lives under `smoke/` and exercises typed routes,
theme injection, shell policies and the adaptive components. See `smoke/README.md`
for binary AAR verification. Runtime UI/gesture behavior still requires device tests.

## Scope

`uihelper` should own:

- UI mode and skin runtime
- app chrome and shared shell behavior
- reusable adaptive UI components
- skin-specific primitive implementations
- optional Android-app extensions that are still generic enough to reuse

`uihelper` should not own:

- app-specific data models
- business page semantics
- feature-specific widgets
- project-specific actions, routes, or search state machines

Examples of code that does **not** belong in `uihelper`:

- `AppInfo`
- `GroupedApps`
- `SearchStatus` tied to one feature flow
- `ConfigPageOverflowAction` tied to one app's config page
- app list rows, config detail cards, or any widget named after one project's domain nouns

## Package Contract

### Public API

These packages are the supported surface for feature and page code.

- `io.github.xiaotong6666.uihelper.adaptive`
  - semantic cross-skin components
  - preferred import target for business pages
  - `WrapSafeText` for long identifiers, paths and other unbroken text in either skin
  - `rememberExpandableSectionState` and `ExpandableSectionBody` for generic saveable disclosure state and skin-specific expansion motion; callers own headers, badges, and business meaning
  - `AdaptiveInteractiveCardSurface` for a stable native card composition whose optional click target can change without cutting off press feedback
  - `AdaptiveSectionGroup` for Material segmented geometry versus continuous MIUIX grouping, with caller-owned section content
  - `adaptiveInsetSurfaceColor` for the native inset-surface role without leaking MIUIX light/dark/dynamic palette details into consumers
  - `LabeledValueLayout` for responsive inline-or-stacked label/value placement without business-specific row models
- `io.github.xiaotong6666.uihelper.common`
  - small reusable UI helpers shared across skins
- `io.github.xiaotong6666.uihelper.model`
  - generic UI models and enums used by adaptive components
- `io.github.xiaotong6666.uihelper.mode`
  - UI mode runtime such as `UiMode`, `LocalUiMode`, `AdaptiveTheme`, `AdaptiveInteractionRuntime`, and the MIUIX-to-Material compatibility color bridge
- `io.github.xiaotong6666.uihelper.chrome`
  - shell and nested-scroll integration used by app-level containers
  - includes the public dual-skin host API for top-level navigation shells
  - public entry points should be shell-style APIs such as `AdaptiveNavigationShell`, `PageHost`, and `PageChrome`
- `io.github.xiaotong6666.uihelper.dialog`
  - reusable loading and confirm dialog handles plus dual-skin presenters
  - `rememberRetainedDialogPayload` for keeping caller-owned data alive only through a native dialog's exit transition
- `io.github.xiaotong6666.uihelper.navigation3`
  - reusable navigator helpers and logical layout-direction-aware back-swipe direction
- `io.github.xiaotong6666.uihelper.popup`
  - dual-skin popup and menu models used by app chrome and settings surfaces
- `io.github.xiaotong6666.uihelper.extensions.androidapp`
  - optional Android-app-specific helpers that remain generic enough to reuse

### Implementation Layers

These packages are framework internals and should normally only be used by `uihelper` itself or by app-specific skin widgets.

- `io.github.xiaotong6666.uihelper.material.scaffold`
- `io.github.xiaotong6666.uihelper.material.primitive`
- `io.github.xiaotong6666.uihelper.miuix.primitive`

Within `chrome`, shell internals such as composition locals and host state objects should stay internal to the module even though the package itself is public.

Rules:

- business pages should not import these packages directly
- if a feature page needs something from here more than once, add or extend an adaptive/common API instead
- app-specific Material or Miuix widgets may depend on these packages when they are intentionally skin-specific

## Dependency Direction

The intended dependency flow is:

`feature page -> adaptive/common/model -> material primitive or miuix primitive`

Not this:

`feature page -> material primitive`

And never this:

`uihelper -> app project feature code`

## Placement Rules

When deciding whether code belongs in `uihelper`, use this test:

> If the project name and business data changed, would this code still make sense?

If yes, it can belong in `uihelper`.

If no, keep it in the app project.

More specific guidance:

- put semantic cross-skin APIs in `adaptive`
- put tiny reusable visual helpers in `common`
- put generic presentation models in `model`
- put Material-only building blocks in `material.primitive`
- put Miuix-only building blocks in `miuix.primitive`
- put app-shell behavior in `chrome`
- put Android `PackageManager` or app-icon helpers in `extensions.androidapp` only if they stay project-agnostic

## Expected Usage

Business page code should look like this:

```kotlin
import io.github.xiaotong6666.uihelper.adaptive.SectionCard
import io.github.xiaotong6666.uihelper.adaptive.SectionTitle
import io.github.xiaotong6666.uihelper.adaptive.SettingsToggleItem
import io.github.xiaotong6666.uihelper.model.SectionTitleStyle
```

Not like this:

```kotlin
import io.github.xiaotong6666.uihelper.material.primitive.SettingsToggleItemMaterial
import io.github.xiaotong6666.uihelper.miuix.primitive.SettingsToggleItemMiuix
```

App shell code may use runtime and chrome packages directly:

```kotlin
import io.github.xiaotong6666.uihelper.chrome.AdaptiveNavigationShell
import io.github.xiaotong6666.uihelper.chrome.PageChrome
import io.github.xiaotong6666.uihelper.mode.UiMode
```

## Maintenance Rules

Before adding new code to `uihelper`:

1. Decide whether it is public API, implementation layer, or app-specific code.
2. Prefer extending `adaptive` over exposing a new skin-specific primitive to business pages.
3. Reject project-specific nouns in framework packages.
4. Keep `material/primitive` and `miuix/primitive` behavior aligned under one semantic contract.

If a future change makes a business page import `material.primitive` or `miuix.primitive` directly, treat that as architectural debt and either:

- lift the abstraction into `adaptive`, or
- keep the logic inside an app-specific skin widget layer

### Optional Glasmio symbol shrinking

Glasmio ships the full SFCompose symbol archive as Android assets, so R8
cannot remove unused symbols. Applications can opt in to the uihelper Gradle
plugin, which transforms the final merged **release** assets before AGP
compresses and packages them. Debug builds retain the original archive unless
the app also enables `uihelper.glasmio.shrinkDebug`.

For a source checkout, register the plugin build in `settings.gradle.kts` (inside `pluginManagement`; the path is chosen by the consumer):

```kotlin
includeBuild("uihelper/gradle/sfcompose-plugin")
```

In the Android application's `plugins` block, after the Android application
plugin or its convention plugin:

```kotlin
id("io.github.xiaotong6666.uihelper.glasmio-assets")
```

Alternatively, publish the plugin with `publishToMavenLocal` (or your Maven
repository), add that repository to `pluginManagement.repositories` and declare
the plugin ID with its published version. The library AAR can be resolved
separately from the same or another repository. No uihelper checkout is required
in the consuming build.

The plugin scans Kotlin, Java and XML sources in the host's project modules
and the application's configured Android variant source directories.
uihelper automatically publishes source-derived symbol candidates as generated
AAR assets; the shrinker intersects these with the actual SFCompose name catalog.
A versioned manifest also retains literals used by the
Glasmio 0.1.6 components and its public `SfSymbol` enum. Aliases, locale/RTL
counterparts, system variants and shared fill images are preserved, and retained
symbol payload bytes are verified against the original archive. Only the symbol
catalog and shard layout are rebuilt; the runtime renderer and other assets are
unchanged. Requires Python 3 (standard library only) and AGP 9.5.3.

Optional Gradle properties:

- `uihelper.glasmio.keep=house,star.fill`: retain dynamically constructed names or
  names used by binary dependencies or generated sources. Unknown explicit names
  fail the build instead of silently dropping them.
- `uihelper.glasmio.sourceRoots`: optional path-separator-delimited additional
  source roots. No particular checkout path is assumed or required.
- `uihelper.glasmio.python=python3`: Python executable.
- `uihelper.glasmio.shrinkDebug=true`: also shrink Debug variants.
- `uihelper.glasmio.shrink=false`: disable the transform.

Libraries and application modules can also ship
`src/main/assets/glasmio/sfcompose-keep/<unique-module-name>.txt` (one name or
glob per line, with optional `#` comments). The declarations are discovered
from the merged assets of each selected variant, including published AAR dependencies. Both
these files and `uihelper.glasmio.keep` accept case-sensitive glob patterns
such as `speaker.wave.*.fill`; unmatched patterns fail the build.

This is conservative source-literal selection, not a whole-program string
analysis. Dynamic symbol names must be explicitly retained. The supported
archive is fingerprinted; an upstream version change requires reviewing the
manifest and archive format before enabling shrinking again.

The [standalone consumer](smoke/README.md) illustrates the public library and plugin integration.
