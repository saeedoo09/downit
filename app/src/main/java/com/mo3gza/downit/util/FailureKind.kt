package com.mo3gza.downit.util

/**
 * Why a download failed, so we know whether to try again (transient), tell the user something
 * specific, or give up. Only [Other] and the transient kinds after all retries are worth a report.
 */
enum class FailureKind(val retryable: Boolean) {
    /** Timeouts, resets, 5xx/429/403: usually fixed by trying again, possibly another way. */
    Transient(true),
    /** No usable connection right now. */
    Offline(true),
    /** The site is not supported by yt-dlp. */
    Unsupported(false),
    /** Private, removed, region-locked, members-only, age or sign-in gated. */
    Unavailable(false),
    /** Disk full or no permission to write. */
    Storage(false),
    Other(false);

    companion object {
        private val unsupported = listOf("unsupported url", "no suitable extractor", "is not a valid url")
        private val unavailable =
            listOf(
                "private video",
                "video unavailable",
                "this video is not available",
                "has been removed",
                "been terminated",
                "members-only",
                "members only",
                "not available in your country",
                "not made this video available",
                "geo restricted",
                "geo-restricted",
                "copyright",
                "this video is only available",
                "sign in to confirm your age",
                "login required",
                "this live event will begin",
                "premieres in",
                "no video could be found",
                "does not exist",
            )
        private val storage =
            listOf("no space left", "permission denied", "read-only file system", "disk quota")
        private val offline =
            listOf(
                "network is unreachable",
                "name or service not known",
                "temporary failure in name resolution",
                "unable to resolve host",
                "no address associated",
                "failed to resolve",
                "nodename nor servname",
            )
        private val transient =
            listOf(
                "timed out",
                "timeout",
                "connection reset",
                "connection aborted",
                "connection refused",
                "remote end closed",
                "incompleteread",
                "incomplete read",
                "eof occurred",
                "ssl",
                "unable to download",
                "http error 5",
                "http error 429",
                "http error 403",
                "http error 408",
                "too many requests",
                "unable to connect",
                "fragment",
                "bad gateway",
                "service unavailable",
                "try again",
                "sign in to confirm you",
                "po token",
                "requested format is not available",
            )

        fun classify(message: String?): FailureKind {
            val m = message?.lowercase().orEmpty()
            if (m.isEmpty()) return Other
            return when {
                unsupported.any(m::contains) -> Unsupported
                storage.any(m::contains) -> Storage
                unavailable.any(m::contains) -> Unavailable
                offline.any(m::contains) -> Offline
                transient.any(m::contains) -> Transient
                else -> Other
            }
        }

        fun classify(t: Throwable): FailureKind = classify(t.message ?: t.toString())
    }
}

/** Short, user-facing reason for a failure kind. */
fun FailureKind.messageRes(fetching: Boolean = false): Int =
    when (this) {
        FailureKind.Unsupported -> com.mo3gza.downit.R.string.fail_unsupported
        FailureKind.Unavailable -> com.mo3gza.downit.R.string.fail_unavailable
        FailureKind.Storage -> com.mo3gza.downit.R.string.fail_storage
        FailureKind.Offline -> com.mo3gza.downit.R.string.fail_offline
        FailureKind.Transient -> com.mo3gza.downit.R.string.fail_network
        FailureKind.Other ->
            if (fetching) com.mo3gza.downit.R.string.fetch_info_error_msg else com.mo3gza.downit.R.string.fail_generic
    }
