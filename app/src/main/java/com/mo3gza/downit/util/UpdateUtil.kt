package com.mo3gza.downit.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.content.FileProvider
import com.mo3gza.downit.App
import com.mo3gza.downit.App.Companion.context
import com.mo3gza.downit.R
import com.mo3gza.downit.util.FileUtil.getFileProvider
import com.mo3gza.downit.util.PreferenceUtil.getInt
import com.mo3gza.downit.util.PreferenceUtil.updateLong
import com.yausername.youtubedl_android.YoutubeDL
import java.io.File
import java.util.regex.Pattern
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.ResponseBody

object UpdateUtil {

    /**
     * The one place that names Downit's own update feed. Creating this
     * repository and publishing releases is the user's call; until it
     * exists with a release, update checks simply find nothing.
     */
    const val DOWNIT_REPO = "saeedoo09/downit"
    private val OWNER = DOWNIT_REPO.substringBefore('/')
    private val REPO = DOWNIT_REPO.substringAfter('/')
    private const val ARM64 = "arm64-v8a"
    private const val ARM32 = "armeabi-v7a"
    private const val X86 = "x86"
    private const val X64 = "x86_64"
    private const val TAG = "UpdateUtil"

    private val client = OkHttpClient()
    private val requestForLatestRelease =
        Request.Builder()
            .url("https://api.github.com/repos/${OWNER}/${REPO}/releases/latest")
            .build()

    private val requestForReleases =
        Request.Builder().url("https://api.github.com/repos/${OWNER}/${REPO}/releases").build()

    private const val ytdlpNightlyBuildRelease =
        "https://api.github.com/repos/yt-dlp/yt-dlp-nightly-builds/releases/latest"

    private val jsonFormat = Json { ignoreUnknownKeys = true }

    suspend fun updateYtDlp(): YoutubeDL.UpdateStatus? =
        withContext(Dispatchers.IO) {
            val channel =
                when (YT_DLP_UPDATE_CHANNEL.getInt()) {
                    YT_DLP_NIGHTLY -> YoutubeDL.UpdateChannel.NIGHTLY
                    else -> YoutubeDL.UpdateChannel.STABLE
                }

            YoutubeDL.getInstance()
                .updateYoutubeDL(appContext = context, updateChannel = channel)
                .also {
                    if (it == YoutubeDL.UpdateStatus.DONE) {
                        YoutubeDL.getInstance().version(context)?.let {
                            PreferenceUtil.encodeString(YT_DLP_VERSION, it)
                        }
                    }
                    val now = System.currentTimeMillis()
                    YT_DLP_UPDATE_TIME.updateLong(now)
                }
        }

    private fun fetchReleases(): List<Release> =
        client.newCall(requestForReleases).execute().use { response ->
            if (!response.isSuccessful) {
                throw Exception("GitHub releases request failed: HTTP ${response.code}")
            }
            val body = response.body?.string() ?: throw Exception("empty response")
            jsonFormat.decodeFromString<List<Release>>(body)
        }

    /**
     * Pick the newest release that is actually an update for [current].
     * Drafts never count; on the stable channel prereleases are skipped.
     * Pure and network-free so it can be unit-tested with fake releases.
     */
    internal fun selectUpdate(
        releases: List<Release>,
        current: Version,
        stableOnly: Boolean,
    ): Release? =
        releases
            .filter { it.draft != true }
            .filter { if (stableOnly) it.preRelease != true else true }
            .filter { (it.tagName ?: it.name).toVersion() > current }
            .maxByOrNull { (it.tagName ?: it.name).toVersion() }

    /**
     * Check Downit's own GitHub releases. Returns the newer release, or
     * null when up to date. Network/HTTP failures throw so the manual
     * check can say "failed" instead of pretending to be up to date;
     * the automatic check catches and stays silent.
     */
    fun checkForUpdate(
        context: Context = App.context,
        fetch: (() -> List<Release>)? = null,
        currentVersion: Version = context.getCurrentVersion(),
        stableOnly: Boolean = UPDATE_CHANNEL.getInt() == STABLE,
    ): Release? {
        // Stable users follow GitHub's "latest release" (it never returns
        // drafts or pre-releases); the pre-release channel reads the full list.
        val releases =
            fetch?.invoke()
                ?: if (stableOnly) listOfNotNull(fetchLatestRelease()) else fetchReleases()
        return selectUpdate(releases, currentVersion, stableOnly)
    }

    /** Null when no release has been published yet (GitHub answers 404). */
    private fun fetchLatestRelease(): Release? =
        client.newCall(requestForLatestRelease).execute().use { response ->
            if (response.code == 404) return@use null
            if (!response.isSuccessful) {
                throw Exception("GitHub latest release request failed: HTTP ${response.code}")
            }
            val body = response.body?.string() ?: throw Exception("empty response")
            jsonFormat.decodeFromString<Release>(body)
        }

    /** The newest published release for the What's new card, or null when unavailable. */
    fun latestReleaseOrNull(): Release? = runCatching { fetchLatestRelease() }.getOrNull()

    private fun Context.getCurrentVersion(): Version =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager
                .getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
                .versionName
                .toVersion()
        } else {
            packageManager.getPackageInfo(packageName, 0).versionName.toVersion()
        }

    private fun Context.getLatestApk() = File(getExternalFilesDir("apk"), "latest.apk")

    fun installLatestApk(context: Context = App.context) =
        context.run {
            kotlin
                .runCatching {
                    val contentUri =
                        FileProvider.getUriForFile(this, getFileProvider(), getLatestApk())
                    val intent =
                        Intent(Intent.ACTION_VIEW).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            setDataAndType(contentUri, "application/vnd.android.package-archive")
                        }
                    startActivity(intent)
                }
                .onFailure { throwable: Throwable ->
                    android.util.Log.w("Downit", "failed", throwable)
                    ToastUtil.makeToast(R.string.app_update_failed)
                }
        }

    suspend fun deleteOutdatedApk(context: Context = App.context) =
        context.runCatching {
            val apkFile = getLatestApk()
            if (apkFile.exists()) {
                val apkVersion =
                    context.packageManager
                        .getPackageArchiveInfo(apkFile.absolutePath, 0)
                        ?.versionName
                        .toVersion()
                if (apkVersion <= context.getCurrentVersion()) {
                    apkFile.delete()
                }
            }
        }

    suspend fun downloadApk(
        context: Context = App.context,
        release: Release,
    ): Flow<DownloadStatus> =
        withContext(Dispatchers.IO) {
            val apkVersion =
                context.packageManager
                    .getPackageArchiveInfo(context.getLatestApk().absolutePath, 0)
                    ?.versionName
                    .toVersion()


            if (apkVersion >= (release.tagName ?: release.name).toVersion()) {
                return@withContext flow<DownloadStatus> {
                    emit(DownloadStatus.Finished(context.getLatestApk()))
                }
            }

            val abiList = Build.SUPPORTED_ABIS
            val preferredArch = abiList.firstOrNull() ?: return@withContext emptyFlow()

            val apkAssets =
                release.assets?.filter {
                    it.name?.endsWith(".apk", ignoreCase = true) == true &&
                        it.browserDownloadUrl != null
                }
            val targetAsset =
                apkAssets?.firstOrNull { it.name?.contains(preferredArch) == true }
                    ?: apkAssets?.firstOrNull()
            val targetUrl = targetAsset?.browserDownloadUrl ?: return@withContext emptyFlow()
            // GitHub sends "sha256:<hex>" for each uploaded asset. Older releases may have none.
            val expectedSha256 =
                targetAsset.digest
                    ?.takeIf { it.startsWith("sha256:", ignoreCase = true) }
                    ?.substringAfter(':')
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
            val request = Request.Builder().url(targetUrl).build()
            try {
                val response = client.newCall(request).execute()
                // An error page saved as the APK would be offered to the installer.
                if (!response.isSuccessful) {
                    response.close()
                    return@withContext emptyFlow()
                }
                val responseBody = response.body
                return@withContext responseBody.downloadFileWithProgress(context.getLatestApk(), expectedSha256)
            } catch (e: Exception) {
                android.util.Log.w("Downit", "failed", e)
            }
            emptyFlow()
        }

    private fun ResponseBody.downloadFileWithProgress(
        saveFile: File,
        expectedSha256: String? = null,
    ): Flow<DownloadStatus> =
        flow {
                emit(DownloadStatus.Progress(0))

                var deleteFile = true

                try {
                    byteStream().use { inputStream ->
                        saveFile.outputStream().use { outputStream ->
                            val totalBytes = contentLength()
                            val data = ByteArray(8_192)
                            var progressBytes = 0L

                            while (true) {
                                val bytes = inputStream.read(data)

                                if (bytes == -1) {
                                    break
                                }

                                outputStream.channel
                                outputStream.write(data, 0, bytes)
                                progressBytes += bytes
                                emit(
                                    DownloadStatus.Progress(
                                        percent =
                                            if (totalBytes > 0) ((progressBytes * 100) / totalBytes).toInt() else 0
                                    )
                                )
                            }

                            when {
                                progressBytes == 0L -> throw Exception("empty download")
                                totalBytes <= 0 -> Unit // size not sent: nothing to compare
                                progressBytes < totalBytes -> throw Exception("missing bytes")
                                progressBytes > totalBytes -> throw Exception("too many bytes")
                                else -> Unit
                            }
                        }
                    }

                    // A damaged or swapped file is deleted, not offered to the installer.
                    if (!expectedSha256.isNullOrBlank()) {
                        val actual = FileHash.compute(saveFile).sha256
                        if (!actual.equals(expectedSha256, ignoreCase = true)) {
                            throw Exception("APK hash mismatch")
                        }
                    }
                    deleteFile = false

                    emit(DownloadStatus.Finished(saveFile))
                } finally {
                    if (deleteFile) {
                        saveFile.delete()
                    }
                }
            }
            .flowOn(Dispatchers.IO)
            .distinctUntilChanged()

    @Serializable
    data class Release(
        @SerialName("html_url") val htmlUrl: String? = null,
        @SerialName("tag_name") val tagName: String? = null,
        val name: String? = null,
        val draft: Boolean? = null,
        @SerialName("prerelease") val preRelease: Boolean? = null,
        @SerialName("created_at") val createdAt: String? = null,
        @SerialName("published_at") val publishedAt: String? = null,
        val assets: List<AssetsItem>? = null,
        val body: String? = null,
    )

    @Serializable
    data class AssetsItem(
        val name: String? = null,
        @SerialName("content_type") val contentType: String? = null,
        val size: Int? = null,
        @SerialName("download_count") val downloadCount: Int? = null,
        @SerialName("created_at") val createdAt: String? = null,
        @SerialName("updated_at") val updatedAt: String? = null,
        @SerialName("browser_download_url") val browserDownloadUrl: String? = null,
        val digest: String? = null,
    )

    sealed class DownloadStatus {
        object NotYet : DownloadStatus()

        data class Progress(val percent: Int) : DownloadStatus()

        data class Finished(val file: File) : DownloadStatus()
    }

    private val pattern = Pattern.compile("""v?(\d+)\.(\d+)(?:\.(\d+))?(?:-(\w+)\.(\d+))?""")
    private val EMPTY_VERSION = Version.Stable()

    fun String?.toVersion(): Version =
        this?.run {
            val matcher = pattern.matcher(this)
            if (matcher.find()) {
                val major = matcher.group(1)?.toInt() ?: 0
                val minor = matcher.group(2)?.toInt() ?: 0
                val patch = matcher.group(3)?.toInt() ?: 0
                val buildNumber = matcher.group(5)?.toInt() ?: 0
                when (matcher.group(4)) {
                    "alpha" -> Version.Alpha(major, minor, patch, buildNumber)
                    "beta" -> Version.Beta(major, minor, patch, buildNumber)
                    "rc" -> Version.ReleaseCandidate(major, minor, patch, buildNumber)
                    else -> Version.Stable(major, minor, patch)
                }
            } else EMPTY_VERSION
        } ?: EMPTY_VERSION

    sealed class Version(val major: Int, val minor: Int, val patch: Int, val build: Int = 0) :
        Comparable<Version> {
        companion object {
            private const val BUILD = 10L
            private const val VARIANT = 100L
            private const val PATCH = 10_000L
            private const val MINOR = 1_000_000L
            private const val MAJOR = 100_000_000L

            private const val STABLE = VARIANT * 4
            private const val ALPHA = VARIANT * 1
            private const val BETA = VARIANT * 2
            private const val RELEASE_CANDIDATE = VARIANT * 3
        }

        abstract fun toVersionName(): String

        abstract fun toNumber(): Long

        class Alpha(
            versionMajor: Int = 0,
            versionMinor: Int = 0,
            versionPatch: Int = 0,
            versionBuild: Int = 0,
        ) : Version(versionMajor, versionMinor, versionPatch, versionBuild) {
            override fun toVersionName(): String = "${major}.${minor}.${patch}-alpha.$build"

            override fun toNumber(): Long =
                major * MAJOR + minor * MINOR + patch * PATCH + build * BUILD + ALPHA
        }

        class Beta(versionMajor: Int, versionMinor: Int, versionPatch: Int, versionBuild: Int) :
            Version(versionMajor, versionMinor, versionPatch, versionBuild) {
            override fun toVersionName(): String = "${major}.${minor}.${patch}-beta.$build"

            override fun toNumber(): Long =
                major * MAJOR + minor * MINOR + patch * PATCH + build * BUILD + BETA
        }

        class ReleaseCandidate(
            versionMajor: Int,
            versionMinor: Int,
            versionPatch: Int,
            versionBuild: Int,
        ) : Version(versionMajor, versionMinor, versionPatch, versionBuild) {
            override fun toVersionName(): String = "${major}.${minor}.${patch}-rc.$build"

            override fun toNumber(): Long =
                major * MAJOR + minor * MINOR + patch * PATCH + build * BUILD + RELEASE_CANDIDATE
        }

        class Stable(versionMajor: Int = 0, versionMinor: Int = 0, versionPatch: Int = 0) :
            Version(versionMajor, versionMinor, versionPatch) {
            override fun toVersionName(): String = "${major}.${minor}.${patch}"

            override fun toNumber(): Long =
                major * MAJOR + minor * MINOR + patch * PATCH + build * BUILD + STABLE

        }

        override operator fun compareTo(other: Version): Int =
            this.toNumber().compareTo(other.toNumber())
    }
}
