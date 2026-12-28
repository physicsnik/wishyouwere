# Improvement Plan: WishYouWere App

Implement code quality improvements, deprecation fixes, accessibility enhancements, and unit test coverage.

## Proposed Changes

### [UI & Deprecation Fixes]
#### [MODIFY] [AlbumScreen.kt](file:///C:/Users/xie_x/switchdrive/Institution/Android/WishYouWere/app/src/main/java/com/wishyouwere/app/ui/AlbumScreen.kt)
- Replace deprecated `Icons.Filled.OpenInNew` with `Icons.AutoMirrored.Filled.OpenInNew`.
- Simplify redundant `if (collected && rec != null)` to `if (collected)`.
- Add meaningful `contentDescription` for accessibility on icons (`Lock`, `OpenInNew`).

#### [MODIFY] [PlayScreen.kt](file:///C:/Users/xie_x/switchdrive/Institution/Android/WishYouWere/app/src/main/java/com/wishyouwere/app/ui/PlayScreen.kt)
- Replace deprecated `Icons.Filled.OpenInNew` with `Icons.AutoMirrored.Filled.OpenInNew`.
- Add meaningful `contentDescription` for accessibility on icons.

### [Unit Testing]
#### [NEW] [GameLogicTest.kt](file:///C:/Users/xie_x/switchdrive/Institution/Android/WishYouWere/app/src/test/java/com/wishyouwere/app/game/GameLogicTest.kt)
- Add unit tests for `GeoMath.haversineKm`, coordinate transformations, and `Scoring.scoreFromDistanceKm`, `ratingEmoji`, `formatDistance`.

## Verification Plan
- Run `./gradlew testDebugUnitTest` to ensure all unit tests pass.
- Run `./gradlew app:assembleDebug` to verify clean compilation without warnings.
