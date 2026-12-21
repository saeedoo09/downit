package com.mo3gza.downit.ui.icon

// Downit icon set = Kept 0.7.9's rule (docs/KEPT-DESIGN.md §10): Material
// Icons, Outlined everywhere, Filled only for the tabs and status marks,
// AutoMirrored for anything with a direction.

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathData
import androidx.compose.ui.unit.dp

object DownitIcons {
    val Add: ImageVector get() = Icons.Outlined.Add
    val AddLink: ImageVector get() = Icons.Outlined.AddLink
    val Android: ImageVector get() = Icons.Outlined.Android
    val Archive: ImageVector get() = Icons.Outlined.Archive
    val ArrowBack: ImageVector get() = Icons.AutoMirrored.Outlined.ArrowBack
    val ArrowForward: ImageVector get() = Icons.AutoMirrored.Outlined.ArrowForward
    val ArrowForwardIos: ImageVector get() = Icons.AutoMirrored.Outlined.ArrowForwardIos
    val ArrowRight: ImageVector get() = Icons.AutoMirrored.Outlined.ArrowRight
    val ArtTrack: ImageVector get() = Icons.Outlined.ArtTrack
    val AssignmentReturn: ImageVector get() = Icons.AutoMirrored.Outlined.AssignmentReturn
    val AudioFile: ImageVector get() = Icons.Outlined.AudioFile
    val Audiotrack: ImageVector get() = Icons.Outlined.Audiotrack
    val AutoAwesome: ImageVector get() = Icons.Outlined.AutoAwesome
    val Backup: ImageVector get() = Icons.Outlined.Backup
    val Bell: ImageVector get() = Icons.Outlined.Notifications
    val Bolt: ImageVector get() = Icons.Outlined.Bolt
    val BookmarkAdd: ImageVector get() = Icons.Outlined.BookmarkAdd
    val BugReport: ImageVector get() = Icons.Outlined.BugReport
    val Cancel: ImageVector get() = Icons.Outlined.Cancel
    val Captions: ImageVector get() = Icons.Outlined.ClosedCaption
    val Check: ImageVector get() = Icons.Outlined.Check
    val CheckCircle: ImageVector get() = Icons.Outlined.CheckCircle
    val ChevronLeft: ImageVector get() = Icons.AutoMirrored.Outlined.KeyboardArrowLeft
    val ChevronRight: ImageVector get() = Icons.AutoMirrored.Outlined.KeyboardArrowRight
    val CircleCheck: ImageVector get() = Icons.Outlined.CheckCircle
    val Clear: ImageVector get() = Icons.Outlined.Clear
    val Clock: ImageVector get() = Icons.Outlined.Schedule
    val Close: ImageVector get() = Icons.Outlined.Close
    val ClosedCaption: ImageVector get() = Icons.Outlined.ClosedCaption
    val Code: ImageVector get() = Icons.Outlined.Code
    val Colorize: ImageVector get() = Icons.Outlined.Colorize
    val ContactSupport: ImageVector get() = Icons.AutoMirrored.Outlined.ContactSupport
    val ContentCopy: ImageVector get() = Icons.Outlined.ContentCopy
    val ContentCut: ImageVector get() = Icons.Outlined.ContentCut
    val ContentPaste: ImageVector get() = Icons.Outlined.ContentPaste
    val ContentPasteGo: ImageVector get() = Icons.Outlined.ContentPasteGo
    val Contrast: ImageVector get() = Icons.Outlined.Contrast
    val CheckBox: ImageVector get() = Icons.Outlined.CheckBox
    val CheckBoxOutlineBlank: ImageVector get() = Icons.Outlined.CheckBoxOutlineBlank
    val Key: ImageVector get() = Icons.Outlined.Key
    val Cookie: ImageVector get() = Icons.Outlined.Cookie
    val Crop: ImageVector get() = Icons.Outlined.Crop
    val DarkMode: ImageVector get() = Icons.Outlined.DarkMode
    val Delete: ImageVector get() = Icons.Outlined.Delete
    val DeleteForever: ImageVector get() = Icons.Outlined.DeleteForever
    val DeleteSweep: ImageVector get() = Icons.Outlined.DeleteSweep
    val Description: ImageVector get() = Icons.Outlined.Description
    val DoneAll: ImageVector get() = Icons.Outlined.DoneAll
    val Download: ImageVector get() = Icons.Outlined.Download
    val DownloadDone: ImageVector get() = Icons.Outlined.DownloadDone
    val DownloadTray: ImageVector get() = Icons.Outlined.SaveAlt
    val Downloading: ImageVector get() = Icons.Outlined.Downloading
    val DriveFileMove: ImageVector get() = Icons.AutoMirrored.Outlined.DriveFileMove
    val DragHandle: ImageVector get() = Icons.Outlined.DragHandle
    val MoveFirst: ImageVector get() = Icons.Outlined.VerticalAlignTop
    val MoveLast: ImageVector get() = Icons.Outlined.VerticalAlignBottom
    val Edit: ImageVector get() = Icons.Outlined.Edit
    val EditNote: ImageVector get() = Icons.Outlined.EditNote
    val EnergySavingsLeaf: ImageVector get() = Icons.Outlined.EnergySavingsLeaf
    val Error: ImageVector get() = Icons.Outlined.Error
    val ErrorOutline: ImageVector get() = Icons.Outlined.ErrorOutline
    val ExpandMore: ImageVector get() = Icons.Outlined.ExpandMore
    val FileAudio: ImageVector get() = Icons.Outlined.AudioFile
    val FileCopy: ImageVector get() = Icons.Outlined.FileCopy
    val FileDownload: ImageVector get() = Icons.Outlined.FileDownload
    val FileVideo: ImageVector get() = Icons.Outlined.VideoFile
    val Film: ImageVector get() = Icons.Outlined.Movie
    val Folder: ImageVector get() = Icons.Outlined.Folder
    val FolderDelete: ImageVector get() = Icons.Outlined.FolderDelete
    val FolderDown: ImageVector get() = Icons.Outlined.FolderOpen
    val FolderOpen: ImageVector get() = Icons.Outlined.FolderOpen
    val FolderSpecial: ImageVector get() = Icons.Outlined.FolderSpecial
    val FolderZip: ImageVector get() = Icons.Outlined.FolderZip
    val Gauge: ImageVector get() = Icons.Outlined.Speed
    val GeneratingTokens: ImageVector get() = Icons.Outlined.GeneratingTokens
    val GridView: ImageVector get() = Icons.Outlined.GridView
    val HardDrive: ImageVector get() = Icons.Outlined.Storage
    val HelpOutline: ImageVector get() = Icons.AutoMirrored.Outlined.HelpOutline
    val HighQuality: ImageVector get() = Icons.Outlined.HighQuality
    val History: ImageVector get() = Icons.Outlined.History
    val HistoryToggleOff: ImageVector get() = Icons.Outlined.HistoryToggleOff
    val Home: ImageVector get() = Icons.Outlined.Home
    val HomeIcon: ImageVector get() = Icons.Outlined.Home
    val House: ImageVector get() = Icons.Outlined.Home
    val Storage: ImageVector get() = Icons.Outlined.Storage
    val PriorityHigh: ImageVector get() = Icons.Outlined.PriorityHigh
    val LowPriority: ImageVector get() = Icons.Outlined.LowPriority
    val Article: ImageVector get() = Icons.AutoMirrored.Outlined.Article
    val Fingerprint: ImageVector get() = Icons.Outlined.Fingerprint
    val Image: ImageVector get() = Icons.Outlined.Image
    val Info: ImageVector get() = Icons.Outlined.Info
    val InsertDriveFile: ImageVector get() = Icons.Outlined.InsertDriveFile
    val Language: ImageVector get() = Icons.Outlined.Language
    val LibraryMusic: ImageVector get() = Icons.Outlined.LibraryMusic
    val Smartphone: ImageVector get() = Icons.Outlined.Smartphone
    val LightMode: ImageVector get() = Icons.Outlined.LightMode
    val Link: ImageVector get() = Icons.Outlined.Link
    val LinkIcon: ImageVector get() = Icons.Outlined.Link
    val List: ImageVector get() = Icons.AutoMirrored.Outlined.List
    val ListMusic: ImageVector get() = Icons.AutoMirrored.Outlined.QueueMusic
    val Loader: ImageVector get() = Icons.Outlined.Autorenew
    val Maximize: ImageVector get() = Icons.Outlined.OpenInFull
    val Menu: ImageVector get() = Icons.Outlined.Menu
    val MoneyOff: ImageVector get() = Icons.Outlined.MoneyOff
    val More: ImageVector get() = Icons.Outlined.MoreVert
    val MoreVert: ImageVector get() = Icons.Outlined.MoreVert
    val Movie: ImageVector get() = Icons.Outlined.Movie
    val Music: ImageVector get() = Icons.Outlined.MusicNote
    val MusicNote: ImageVector get() = Icons.Outlined.MusicNote
    val NewLabel: ImageVector get() = Icons.Outlined.NewLabel
    val NewReleases: ImageVector get() = Icons.Outlined.NewReleases
    val Notifications: ImageVector get() = Icons.Outlined.Notifications
    val NotificationsActive: ImageVector get() = Icons.Outlined.NotificationsActive
    val NotificationsOff: ImageVector get() = Icons.Outlined.NotificationsOff
    val OfflineBolt: ImageVector get() = Icons.Outlined.OfflineBolt
    val OpenInNew: ImageVector get() = Icons.AutoMirrored.Outlined.OpenInNew
    val Palette: ImageVector get() = Icons.Outlined.Palette
    val Paste: ImageVector get() = Icons.Outlined.ContentPaste
    val Pause: ImageVector get() = Icons.Outlined.Pause
    val PauseIcon: ImageVector get() = Icons.Outlined.Pause
    val Photo: ImageVector get() = Icons.Outlined.Photo
    val PictureAsPdf: ImageVector get() = Icons.Outlined.PictureAsPdf
    val Play: ImageVector get() = Icons.Outlined.PlayArrow
    val PlayArrow: ImageVector get() = Icons.Outlined.PlayArrow
    val PlaylistAdd: ImageVector get() = Icons.AutoMirrored.Outlined.PlaylistAdd
    val PlaylistAddCheck: ImageVector get() = Icons.AutoMirrored.Outlined.PlaylistAddCheck
    val Print: ImageVector get() = Icons.Outlined.Print
    val PrintDisabled: ImageVector get() = Icons.Outlined.PrintDisabled
    val Public: ImageVector get() = Icons.Outlined.Public
    val QuestionMark: ImageVector get() = Icons.Outlined.QuestionMark
    val Refresh: ImageVector get() = Icons.Outlined.Refresh
    val RemoveDone: ImageVector get() = Icons.Outlined.RemoveDone
    val RestartAlt: ImageVector get() = Icons.Outlined.RestartAlt
    val Restore: ImageVector get() = Icons.Outlined.Restore
    val Save: ImageVector get() = Icons.Outlined.Save
    val Schedule: ImageVector get() = Icons.Outlined.Schedule
    val SdCard: ImageVector get() = Icons.Outlined.SdCard
    val SdCardAlert: ImageVector get() = Icons.Outlined.SdCardAlert
    val Search: ImageVector get() = Icons.Outlined.Search
    val SearchIcon: ImageVector get() = Icons.Outlined.Search
    val SelectAll: ImageVector get() = Icons.Outlined.SelectAll
    val Settings: ImageVector get() = Icons.Outlined.Settings
    val SettingsApplications: ImageVector get() = Icons.Outlined.SettingsApplications
    val SettingsEthernet: ImageVector get() = Icons.Outlined.SettingsEthernet
    val SettingsGear: ImageVector get() = Icons.Outlined.Settings
    val SettingsSuggest: ImageVector get() = Icons.Outlined.SettingsSuggest
    val Share: ImageVector get() = Icons.Outlined.Share
    val SignalCellular4Bar: ImageVector get() = Icons.Outlined.SignalCellular4Bar
    val SignalCellularConnectedNoInternet4Bar: ImageVector get() = Icons.Outlined.SignalCellularConnectedNoInternet4Bar
    val SignalWifi4Bar: ImageVector get() = Icons.Outlined.SignalWifi4Bar
    val Sliders: ImageVector get() = Icons.Outlined.Tune
    val SnippetFolder: ImageVector get() = Icons.Outlined.SnippetFolder
    val Sort: ImageVector get() = Icons.AutoMirrored.Outlined.Sort
    val Sparkles: ImageVector get() = Icons.Outlined.AutoAwesome
    val SpatialAudioOff: ImageVector get() = Icons.Outlined.SpatialAudioOff
    val Speed: ImageVector get() = Icons.Outlined.Speed
    val Spellcheck: ImageVector get() = Icons.Outlined.Spellcheck
    val Star: ImageVector get() = Icons.Outlined.StarOutline
    val Person: ImageVector get() = Icons.Outlined.Person
    val StarFilled: ImageVector get() = Icons.Filled.Star
    val Subscriptions: ImageVector get() = Icons.Outlined.Subscriptions
    val Subtitles: ImageVector get() = Icons.Outlined.Subtitles
    val Sync: ImageVector get() = Icons.Outlined.Sync
    val SyncAlt: ImageVector get() = Icons.Outlined.SyncAlt
    val TabDownloads: ImageVector get() = Icons.Filled.Download
    val TabHome: ImageVector get() = Icons.Filled.Home
    val TabSettings: ImageVector get() = Icons.Filled.Settings
    val TabUnselected: ImageVector get() = Icons.Outlined.TabUnselected
    val Terminal: ImageVector get() = Icons.Outlined.Terminal
    val TextFields: ImageVector get() = Icons.Outlined.TextFields
    val TextSnippet: ImageVector get() = Icons.AutoMirrored.Outlined.TextSnippet
    val TipsAndUpdates: ImageVector get() = Icons.Outlined.TipsAndUpdates
    val ToggleOn: ImageVector get() = Icons.Outlined.ToggleOn
    val Translate: ImageVector get() = Icons.Outlined.Translate
    val Trash: ImageVector get() = Icons.Outlined.Delete
    val Tune: ImageVector get() = Icons.Outlined.Tune
    val UnfoldMore: ImageVector get() = Icons.Outlined.UnfoldMore
    val Update: ImageVector get() = Icons.Outlined.Update
    val UpdateDisabled: ImageVector get() = Icons.Outlined.UpdateDisabled
    val VerticalSplit: ImageVector get() = Icons.Outlined.VerticalSplit
    val Vibrate: ImageVector get() = Icons.Outlined.Vibration
    val Vibration: ImageVector get() = Icons.Outlined.Vibration
    val VideoFile: ImageVector get() = Icons.Outlined.VideoFile
    val VideoLibrary: ImageVector get() = Icons.Outlined.VideoLibrary
    val VideoSettings: ImageVector get() = Icons.Outlined.VideoSettings
    val Videocam: ImageVector get() = Icons.Outlined.Videocam
    val ViewComfy: ImageVector get() = Icons.Outlined.ViewComfy
    val Visibility: ImageVector get() = Icons.Outlined.Visibility
    val VisibilityOff: ImageVector get() = Icons.Outlined.VisibilityOff
    val VolunteerActivism: ImageVector get() = Icons.Outlined.VolunteerActivism
    val VpnKey: ImageVector get() = Icons.Outlined.VpnKey
    val Warning: ImageVector get() = Icons.Outlined.Warning
    val Wifi: ImageVector get() = Icons.Outlined.Wifi
    val WifiOff: ImageVector get() = Icons.Outlined.WifiOff
    val X: ImageVector get() = Icons.Outlined.Close

    /** The Downit brand mark glyph (drawn, not from Material). */
    val BrandGlyph: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.BrandGlyph", defaultWidth = 108.dp, defaultHeight = 108.dp, viewportWidth = 108f, viewportHeight = 108f)
            .addPath(
                pathData = PathData {
                    moveTo(37f, 34f)
                    horizontalLineToRelative(34f)
                    arcToRelative(4f, 4f, 0f, false, true, 3.4f, 6.1f)
                    lineTo(57.4f, 67.4f)
                    arcToRelative(4f, 4f, 0f, false, true, -6.8f, 0f)
                    lineTo(33.6f, 40.1f)
                    arcTo(4f, 4f, 0f, false, true, 37f, 34f)
                    close()
                },
                fill = SolidColor(Color.Black),
            )
            .addPath(
                pathData = PathData {
                    moveTo(34f, 80f)
                    horizontalLineToRelative(40f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 7f,
                strokeLineCap = StrokeCap.Round,
            )
            .build()
    }
}
