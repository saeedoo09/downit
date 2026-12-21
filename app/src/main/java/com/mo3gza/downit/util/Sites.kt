package com.mo3gza.downit.util

import android.content.Context
import com.mo3gza.downit.R

/** A well-known site. [reader] is its name in yt-dlp's list; [icon] its logo in SiteIcons, if any. */
data class Site(val name: String, val address: String, val reader: String, val icon: String = "")

data class SiteGroup(val title: Int, val sites: List<Site>)

/**
 * The sites yt-dlp has a reader for. [groups] are the ones people know, by kind;
 * [all] is the whole list (res/raw/sites.txt, made by scripts/update_sites.py).
 */
object Sites {
    /** The name people know for one of yt-dlp's readers ("Odnoklassniki" is OK.ru), if it is a listed site. */
    fun nameOf(reader: String): String? =
        groups.firstNotNullOfOrNull { g -> g.sites.firstOrNull { it.reader.equals(reader, ignoreCase = true) } }?.name

    val groups: List<SiteGroup> =
        listOf(
            SiteGroup(
                R.string.sites_social,
                listOf(
                    Site("YouTube", "youtube.com", "youtube", "youtube"),
                    Site("Facebook", "facebook.com", "facebook", "facebook"),
                    Site("Instagram", "instagram.com", "instagram", "instagram"),
                    Site("TikTok", "tiktok.com", "tiktok", "tiktok"),
                    Site("X", "x.com", "twitter", "x"),
                    Site("Reddit", "reddit.com", "reddit", "reddit"),
                    Site("Snapchat", "snapchat.com/spotlight", "snapchatspotlight", "snapchat"),
                    Site("Pinterest", "pinterest.com", "pinterest", "pinterest"),
                    Site("LinkedIn", "linkedin.com", "linkedin"),
                    Site("Telegram", "t.me", "telegram", "telegram"),
                    Site("Tumblr", "tumblr.com", "tumblr", "tumblr"),
                    Site("Bluesky", "bsky.app", "bluesky", "bluesky"),
                    Site("VK", "vk.com", "vk", "vk"),
                    Site("OK.ru", "ok.ru", "odnoklassniki", "odnoklassniki"),
                    Site("Likee", "likee.video", "likee"),
                    Site("Weibo", "weibo.com", "weibo", "sinaweibo"),
                    Site("Douyin", "douyin.com", "douyin", "tiktok"),
                    Site("Xiaohongshu", "xiaohongshu.com", "xiaohongshu", "xiaohongshu"),
                    Site("9GAG", "9gag.com", "9gag", "9gag"),
                    Site("Imgur", "imgur.com", "imgur"),
                    Site("Flickr", "flickr.com", "flickr", "flickr"),
                ),
            ),
            SiteGroup(
                R.string.sites_video,
                listOf(
                    Site("Vimeo", "vimeo.com", "vimeo", "vimeo"),
                    Site("Dailymotion", "dailymotion.com", "dailymotion", "dailymotion"),
                    Site("Bilibili", "bilibili.com", "bilibili", "bilibili"),
                    Site("Rumble", "rumble.com", "rumble", "rumble"),
                    Site("Odysee", "odysee.com", "lbry", "odysee"),
                    Site("Streamable", "streamable.com", "streamable"),
                    Site("BitChute", "bitchute.com", "bitchute"),
                    Site("PeerTube", "joinpeertube.org", "peertube", "peertube"),
                    Site("Niconico", "nicovideo.jp", "niconico", "niconico"),
                    Site("Rutube", "rutube.ru", "rutube"),
                    Site("Aparat", "aparat.com", "aparat"),
                    Site("Coub", "coub.com", "coub"),
                    Site("Youku", "youku.com", "youku"),
                    Site("iQIYI", "iq.com", "iqiyi"),
                    Site("Internet Archive", "archive.org", "archive.org", "internetarchive"),
                    Site("Google Drive", "drive.google.com", "googledrive", "googledrive"),
                    Site("Dropbox", "dropbox.com", "dropbox", "dropbox"),
                    Site("Loom", "loom.com", "loom", "loom"),
                ),
            ),
            SiteGroup(
                R.string.sites_music,
                listOf(
                    Site("SoundCloud", "soundcloud.com", "soundcloud", "soundcloud"),
                    Site("Bandcamp", "bandcamp.com", "bandcamp", "bandcamp"),
                    Site("Mixcloud", "mixcloud.com", "mixcloud", "mixcloud"),
                    Site("Audiomack", "audiomack.com", "audiomack", "audiomack"),
                    Site("Audius", "audius.co", "audius"),
                    Site("JioSaavn", "jiosaavn.com", "jiosaavn"),
                    Site("hearthis.at", "hearthis.at", "hearthisat"),
                    Site("Jamendo", "jamendo.com", "jamendo"),
                    Site("Apple Podcasts", "podcasts.apple.com", "apple"),
                    Site("Spreaker", "spreaker.com", "spreaker"),
                    Site("TuneIn", "tunein.com", "tunein"),
                    Site("Acast", "acast.com", "acast"),
                    Site("Palco MP3", "palcomp3.com.br", "palcomp3"),
                ),
            ),
            SiteGroup(
                R.string.sites_live,
                listOf(
                    Site("Twitch", "twitch.tv", "twitch", "twitch"),
                    Site("Kick", "kick.com", "kick", "kick"),
                    Site("Steam", "store.steampowered.com", "steam", "steam"),
                    Site("DLive", "dlive.tv", "dlive"),
                    Site("TwitCasting", "twitcasting.tv", "twitcasting"),
                    Site("SOOP", "sooplive.co.kr", "soop"),
                    Site("Picarto", "picarto.tv", "picarto"),
                    Site("IGN", "ign.com", "ign.com"),
                    Site("GameSpot", "gamespot.com", "gamespot"),
                    Site("Medal", "medal.tv", "medaltv"),
                    Site("Newgrounds", "newgrounds.com", "newgrounds", "newgrounds"),
                ),
            ),
            SiteGroup(
                R.string.sites_learn,
                listOf(
                    Site("TED", "ted.com", "tedtalk", "ted"),
                    Site("Khan Academy", "khanacademy.org", "khanacademy", "khanacademy"),
                    Site("MIT OCW", "ocw.mit.edu", "ocw.mit.edu"),
                    Site("Microsoft Learn", "learn.microsoft.com", "microsoftlearnepisode"),
                    Site("Udemy", "udemy.com", "udemy"),
                    Site("InfoQ", "infoq.com", "infoq"),
                    Site("Platzi", "platzi.com", "platzi"),
                    Site("media.ccc.de", "media.ccc.de", "media.ccc.de"),
                ),
            ),
            SiteGroup(
                R.string.sites_news,
                listOf(
                    Site("Al Jazeera", "aljazeera.net", "aljazeera"),
                    Site("BBC", "bbc.com", "bbc"),
                    Site("CNN", "cnn.com", "cnn"),
                    Site("TRT World", "trtworld.com", "trtworld"),
                    Site("CGTN", "cgtn.com", "cgtn"),
                    Site("Bloomberg", "bloomberg.com", "bloomberg"),
                    Site("NBC News", "nbcnews.com", "nbc"),
                    Site("CNBC", "cnbc.com", "cnbcvideo"),
                    Site("Fox News", "foxnews.com", "fox"),
                    Site("The New York Times", "nytimes.com", "nytimes"),
                    Site("Washington Post", "washingtonpost.com", "washingtonpost"),
                    Site("ARTE", "arte.tv", "artetv"),
                    Site("ZDF", "zdf.de", "zdf"),
                    Site("France TV", "france.tv", "francetv"),
                    Site("RAI", "raiplay.it", "rai"),
                    Site("RTVE", "rtve.es", "rtve.es"),
                    Site("NPR", "npr.org", "npr"),
                    Site("PBS", "pbs.org", "pbs"),
                    Site("ESPN", "espn.com", "espn"),
                    Site("FIFA", "fifa.com", "fifa"),
                ),
            ),
        )

    private var loaded: List<String>? = null

    fun all(context: Context): List<String> =
        loaded
            ?: context.resources.openRawResource(R.raw.sites).bufferedReader().useLines { lines ->
                    lines.map { it.trim() }.filter { it.isNotEmpty() }.toList()
                }
                .also { loaded = it }

    /** "900" for 957: true whatever yt-dlp drops tomorrow. */
    fun roundedCount(context: Context): Int = all(context).size / 100 * 100

    /** Names that hold [query], ignoring case, spaces and dots; those that start with it first. */
    fun search(names: List<String>, query: String): List<String> {
        val q = plain(query)
        if (q.isEmpty()) return names
        return names.filter { q in plain(it) }.sortedBy { !plain(it).startsWith(q) }
    }

    fun matches(site: Site, query: String): Boolean = plain(query).let { it in plain(site.name) || it in plain(site.address) }

    private fun plain(s: String) = s.lowercase().filter { it.isLetterOrDigit() }
}
