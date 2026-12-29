/**
 * The one place the app version is set. The app build reads it, and so does the
 * GitHub workflow (it reads the NAME line) to name the release `v<NAME>`.
 * Raise CODE by one with every release, or phones won't see the update.
 */
object AppVersion {
    const val NAME = "1.7.1"
    const val CODE = 9
}
