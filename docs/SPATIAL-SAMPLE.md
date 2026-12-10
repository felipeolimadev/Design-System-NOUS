# NOUS Spatial Sample

Independent debug APK, application ID com.felipeserver.nous.spatial.sample, minimum API29.
The experimental branch builds :spatial-sample:assembleDebug and :spatial-sample:lintDebug alongside library CI; raw APK artifact is NOUS-Spatial-Sample-<run>-<attempt>.apk. No release or Maven publication from this branch.

Initial view: interactive component gallery. Tap the top-left home icon or plus at bottom to switch between Hub, Orbit, Folio, Lens and Components. Preferences allow dark mode, reduced transparency/motion, RTL, font scaling, direction selection and compact dock. The app uses local mock content, synthetic viewfinder, no camera permission, no network. It is an experimental UI, not the actual consumer apps.

Debug signing is the runner's debug keystore; successive builds may require uninstalling the previous sample if the signing key differs. No production signing keys are touched.

Use the library project directly only inside this monorepo's sample. Consumer apps continue to use verified GitHub Packages artifacts.
