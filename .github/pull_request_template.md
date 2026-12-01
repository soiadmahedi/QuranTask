## Summary

<!-- Describe what this pull request changes and why. -->

## Related Issue

<!-- Link any related issue, e.g., Closes #12 -->

## Checklist

- [ ] Added/updated localized strings in `AppStrings` across English, Bangla, and Arabic (if UI changed)
- [ ] Preserved card-free Surface layout and RTL/LTR formatting conventions
- [ ] Added or updated unit tests for new logic where applicable
- [ ] Verified local build & tests pass:
  ```bash
  ./gradlew :shared:compileKotlinJvm :shared:jvmTest :shared:testAndroidHostTest :androidApp:assembleDebug :desktopApp:compileKotlin
  ```
