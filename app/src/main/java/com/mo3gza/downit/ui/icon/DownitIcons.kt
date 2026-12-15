package com.mo3gza.downit.ui.icon

// Downit icon set: one consistent line style for the whole app —
// 24dp grid, 1.9dp stroke, round caps/joins. Glyph geometry is
// derived from the Lucide icon set (ISC licence, lucide.dev),
// redrawn as Compose vectors so every screen shares one voice.

import androidx.compose.ui.graphics.vector.PathData
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector

object DownitIcons {
    val Add: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Add", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(5f, 12f)
                    horizontalLineToRelative(14f)
                    moveTo(12f, 5f)
                    verticalLineToRelative(14f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val AddLink: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.AddLink", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(9f, 17f)
                    horizontalLineTo(7f)
                    arcTo(5f, 5f, 0f, false, true, 7f, 7f)
                    horizontalLineToRelative(2f)
                    moveTo(15f, 7f)
                    horizontalLineToRelative(2f)
                    arcToRelative(5f, 5f, 0f, true, true, 0f, 10f)
                    horizontalLineToRelative(-2f)
                    moveTo(8f, 12f)
                    lineTo(16f, 12f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Archive: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Archive", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(3f, 3f)
                    lineTo(21f, 3f)
                    arcTo(1f, 1f, 0f, false, true, 22f, 4f)
                    lineTo(22f, 7f)
                    arcTo(1f, 1f, 0f, false, true, 21f, 8f)
                    lineTo(3f, 8f)
                    arcTo(1f, 1f, 0f, false, true, 2f, 7f)
                    lineTo(2f, 4f)
                    arcTo(1f, 1f, 0f, false, true, 3f, 3f)
                    close()
                    moveTo(4f, 8f)
                    verticalLineToRelative(11f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                    horizontalLineToRelative(12f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
                    verticalLineTo(8f)
                    moveTo(10f, 12f)
                    horizontalLineToRelative(4f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val ArrowBack: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.ArrowBack", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f, autoMirror = true)
            .addPath(
                pathData = PathData {
                    moveToRelative(12f, 19f)
                    lineToRelative(-7f, -7f)
                    lineToRelative(7f, -7f)
                    moveTo(19f, 12f)
                    horizontalLineTo(5f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val ArrowForward: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.ArrowForward", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f, autoMirror = true)
            .addPath(
                pathData = PathData {
                    moveTo(5f, 12f)
                    horizontalLineToRelative(14f)
                    moveToRelative(12f, 5f)
                    lineToRelative(7f, 7f)
                    lineToRelative(-7f, 7f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val ArrowForwardIos: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.ArrowForwardIos", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f, autoMirror = true)
            .addPath(
                pathData = PathData {
                    moveToRelative(9f, 18f)
                    lineToRelative(6f, -6f)
                    lineToRelative(-6f, -6f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val ArrowRight: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.ArrowRight", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f, autoMirror = true)
            .addPath(
                pathData = PathData {
                    moveTo(5f, 12f)
                    horizontalLineToRelative(14f)
                    moveToRelative(12f, 5f)
                    lineToRelative(7f, 7f)
                    lineToRelative(-7f, 7f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val ArtTrack: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.ArtTrack", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(15f, 15.003f)
                    arcToRelative(1f, 1f, 0f, false, true, 1.517f, -0.859f)
                    lineToRelative(4.997f, 2.997f)
                    arcToRelative(1f, 1f, 0f, false, true, 0f, 1.718f)
                    lineToRelative(-4.997f, 2.997f)
                    arcToRelative(1f, 1f, 0f, false, true, -1.517f, -0.86f)
                    close()
                    moveTo(21f, 12.17f)
                    verticalLineTo(5f)
                    arcToRelative(2f, 2f, 0f, false, false, -2f, -2f)
                    horizontalLineTo(5f)
                    arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
                    verticalLineToRelative(14f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                    horizontalLineToRelative(6f)
                    moveToRelative(6f, 21f)
                    lineToRelative(5f, -5f)
                    moveTo(7f, 9f)
                    arcTo(2f, 2f, 0f, true, true, 11f, 9f)
                    arcTo(2f, 2f, 0f, true, true, 7f, 9f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val AssignmentReturn: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.AssignmentReturn", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(9f, 14f)
                    lineTo(4f, 9f)
                    lineToRelative(5f, -5f)
                    moveTo(4f, 9f)
                    horizontalLineToRelative(10.5f)
                    arcToRelative(5.5f, 5.5f, 0f, false, true, 5.5f, 5.5f)
                    arcToRelative(5.5f, 5.5f, 0f, false, true, -5.5f, 5.5f)
                    horizontalLineTo(11f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val AudioFile: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.AudioFile", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(4f, 6.835f)
                    verticalLineTo(4f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                    horizontalLineToRelative(8f)
                    arcToRelative(2.4f, 2.4f, 0f, false, true, 1.706f, 0.706f)
                    lineToRelative(3.588f, 3.588f)
                    arcTo(2.4f, 2.4f, 0f, false, true, 20f, 8f)
                    verticalLineToRelative(12f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    horizontalLineToRelative(-0.343f)
                    moveTo(14f, 2f)
                    verticalLineToRelative(5f)
                    arcToRelative(1f, 1f, 0f, false, false, 1f, 1f)
                    horizontalLineToRelative(5f)
                    moveTo(2f, 19f)
                    arcToRelative(2f, 2f, 0f, false, true, 4f, 0f)
                    verticalLineToRelative(1f)
                    arcToRelative(2f, 2f, 0f, false, true, -4f, 0f)
                    verticalLineToRelative(-4f)
                    arcToRelative(6f, 6f, 0f, false, true, 12f, 0f)
                    verticalLineToRelative(4f)
                    arcToRelative(2f, 2f, 0f, false, true, -4f, 0f)
                    verticalLineToRelative(-1f)
                    arcToRelative(2f, 2f, 0f, false, true, 4f, 0f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Audiotrack: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Audiotrack", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(2f, 10f)
                    verticalLineToRelative(3f)
                    moveTo(6f, 6f)
                    verticalLineToRelative(11f)
                    moveTo(10f, 3f)
                    verticalLineToRelative(18f)
                    moveTo(14f, 8f)
                    verticalLineToRelative(7f)
                    moveTo(18f, 5f)
                    verticalLineToRelative(13f)
                    moveTo(22f, 10f)
                    verticalLineToRelative(3f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val AutoAwesome: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.AutoAwesome", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(11.017f, 2.814f)
                    arcToRelative(1f, 1f, 0f, false, true, 1.966f, 0f)
                    lineToRelative(1.051f, 5.558f)
                    arcToRelative(2f, 2f, 0f, false, false, 1.594f, 1.594f)
                    lineToRelative(5.558f, 1.051f)
                    arcToRelative(1f, 1f, 0f, false, true, 0f, 1.966f)
                    lineToRelative(-5.558f, 1.051f)
                    arcToRelative(2f, 2f, 0f, false, false, -1.594f, 1.594f)
                    lineToRelative(-1.051f, 5.558f)
                    arcToRelative(1f, 1f, 0f, false, true, -1.966f, 0f)
                    lineToRelative(-1.051f, -5.558f)
                    arcToRelative(2f, 2f, 0f, false, false, -1.594f, -1.594f)
                    lineToRelative(-5.558f, -1.051f)
                    arcToRelative(1f, 1f, 0f, false, true, 0f, -1.966f)
                    lineToRelative(5.558f, -1.051f)
                    arcToRelative(2f, 2f, 0f, false, false, 1.594f, -1.594f)
                    close()
                    moveTo(20f, 2f)
                    verticalLineToRelative(4f)
                    moveTo(22f, 4f)
                    horizontalLineToRelative(-4f)
                    moveTo(2f, 20f)
                    arcTo(2f, 2f, 0f, true, true, 6f, 20f)
                    arcTo(2f, 2f, 0f, true, true, 2f, 20f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Bell: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Bell", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(10.268f, 21f)
                    arcToRelative(2f, 2f, 0f, false, false, 3.464f, 0f)
                    moveTo(3.262f, 15.326f)
                    arcTo(1f, 1f, 0f, false, false, 4f, 17f)
                    horizontalLineToRelative(16f)
                    arcToRelative(1f, 1f, 0f, false, false, 0.74f, -1.673f)
                    curveTo(19.41f, 13.956f, 18f, 12.499f, 18f, 8f)
                    arcTo(6f, 6f, 0f, false, false, 6f, 8f)
                    curveToRelative(0f, 4.499f, -1.411f, 5.956f, -2.738f, 7.326f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Bolt: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Bolt", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(15.914f, 4f)
                    arcToRelative(1.5f, 1.5f, 0f, false, false, -2.474f, -1.561f)
                    lineToRelative(-9f, 9f)
                    arcTo(1.5f, 1.5f, 0f, false, false, 5.5f, 14f)
                    horizontalLineToRelative(4.002f)
                    arcToRelative(0.5f, 0.5f, 0f, false, true, 0.471f, 0.666f)
                    lineTo(8.086f, 20f)
                    arcToRelative(1.5f, 1.5f, 0f, false, false, 2.475f, 1.56f)
                    lineToRelative(9f, -9f)
                    arcTo(1.5f, 1.5f, 0f, false, false, 18.5f, 10f)
                    horizontalLineToRelative(-3.997f)
                    arcToRelative(0.5f, 0.5f, 0f, false, true, -0.472f, -0.667f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val BookmarkAdd: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.BookmarkAdd", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(12f, 7f)
                    verticalLineToRelative(6f)
                    moveTo(15f, 10f)
                    horizontalLineTo(9f)
                    moveTo(17f, 3f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                    verticalLineToRelative(15f)
                    arcToRelative(1f, 1f, 0f, false, true, -1.496f, 0.868f)
                    lineToRelative(-4.512f, -2.578f)
                    arcToRelative(2f, 2f, 0f, false, false, -1.984f, 0f)
                    lineToRelative(-4.512f, 2.578f)
                    arcTo(1f, 1f, 0f, false, true, 5f, 20f)
                    verticalLineTo(5f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val BugReport: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.BugReport", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(12f, 20f)
                    verticalLineToRelative(-9f)
                    moveTo(14f, 7f)
                    arcToRelative(4f, 4f, 0f, false, true, 4f, 4f)
                    verticalLineToRelative(3f)
                    arcToRelative(6f, 6f, 0f, false, true, -12f, 0f)
                    verticalLineToRelative(-3f)
                    arcToRelative(4f, 4f, 0f, false, true, 4f, -4f)
                    close()
                    moveTo(14.12f, 3.88f)
                    lineTo(16f, 2f)
                    moveTo(21f, 21f)
                    arcToRelative(4f, 4f, 0f, false, false, -3.81f, -4f)
                    moveTo(21f, 5f)
                    arcToRelative(4f, 4f, 0f, false, true, -3.55f, 3.97f)
                    moveTo(22f, 13f)
                    horizontalLineToRelative(-4f)
                    moveTo(3f, 21f)
                    arcToRelative(4f, 4f, 0f, false, true, 3.81f, -4f)
                    moveTo(3f, 5f)
                    arcToRelative(4f, 4f, 0f, false, false, 3.55f, 3.97f)
                    moveTo(6f, 13f)
                    horizontalLineTo(2f)
                    moveToRelative(8f, 2f)
                    lineToRelative(1.88f, 1.88f)
                    moveTo(9f, 7.13f)
                    verticalLineTo(6f)
                    arcToRelative(3f, 3f, 0f, true, true, 6f, 0f)
                    verticalLineToRelative(1.13f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Cancel: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Cancel", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(2f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 22f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 2f, 12f)
                    close()
                    moveToRelative(15f, 9f)
                    lineToRelative(-6f, 6f)
                    moveToRelative(9f, 9f)
                    lineToRelative(6f, 6f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Captions: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Captions", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(5f, 5f)
                    lineTo(19f, 5f)
                    arcTo(2f, 2f, 0f, false, true, 21f, 7f)
                    lineTo(21f, 17f)
                    arcTo(2f, 2f, 0f, false, true, 19f, 19f)
                    lineTo(5f, 19f)
                    arcTo(2f, 2f, 0f, false, true, 3f, 17f)
                    lineTo(3f, 7f)
                    arcTo(2f, 2f, 0f, false, true, 5f, 5f)
                    close()
                    moveTo(7f, 15f)
                    horizontalLineToRelative(4f)
                    moveToRelative(4f, 0f)
                    horizontalLineToRelative(2f)
                    moveTo(7f, 11f)
                    horizontalLineToRelative(2f)
                    moveToRelative(4f, 0f)
                    horizontalLineToRelative(4f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Check: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Check", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(20f, 6f)
                    lineTo(9f, 17f)
                    lineToRelative(-5f, -5f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val CheckCircle: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.CheckCircle", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(2f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 22f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 2f, 12f)
                    close()
                    moveToRelative(16f, 9f)
                    lineToRelative(-5.5f, 5.5f)
                    lineTo(8f, 12f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val ChevronLeft: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.ChevronLeft", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f, autoMirror = true)
            .addPath(
                pathData = PathData {
                    moveToRelative(15f, 18f)
                    lineToRelative(-6f, -6f)
                    lineToRelative(6f, -6f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val ChevronRight: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.ChevronRight", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f, autoMirror = true)
            .addPath(
                pathData = PathData {
                    moveToRelative(9f, 18f)
                    lineToRelative(6f, -6f)
                    lineToRelative(-6f, -6f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val CircleCheck: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.CircleCheck", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(2f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 22f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 2f, 12f)
                    close()
                    moveToRelative(16f, 9f)
                    lineToRelative(-5.5f, 5.5f)
                    lineTo(8f, 12f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Clear: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Clear", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(18f, 6f)
                    lineTo(6f, 18f)
                    moveToRelative(6f, 6f)
                    lineToRelative(12f, 12f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Clock: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Clock", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(2f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 22f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 2f, 12f)
                    close()
                    moveTo(12f, 6f)
                    verticalLineToRelative(6f)
                    lineToRelative(4f, 2f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Close: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Close", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(18f, 6f)
                    lineTo(6f, 18f)
                    moveToRelative(6f, 6f)
                    lineToRelative(12f, 12f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val ClosedCaption: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.ClosedCaption", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(5f, 5f)
                    lineTo(19f, 5f)
                    arcTo(2f, 2f, 0f, false, true, 21f, 7f)
                    lineTo(21f, 17f)
                    arcTo(2f, 2f, 0f, false, true, 19f, 19f)
                    lineTo(5f, 19f)
                    arcTo(2f, 2f, 0f, false, true, 3f, 17f)
                    lineTo(3f, 7f)
                    arcTo(2f, 2f, 0f, false, true, 5f, 5f)
                    close()
                    moveTo(7f, 15f)
                    horizontalLineToRelative(4f)
                    moveToRelative(4f, 0f)
                    horizontalLineToRelative(2f)
                    moveTo(7f, 11f)
                    horizontalLineToRelative(2f)
                    moveToRelative(4f, 0f)
                    horizontalLineToRelative(4f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Code: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Code", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveToRelative(18f, 16f)
                    lineToRelative(4f, -4f)
                    lineToRelative(-4f, -4f)
                    moveToRelative(6f, 8f)
                    lineToRelative(-4f, 4f)
                    lineToRelative(4f, 4f)
                    moveToRelative(14.5f, 4f)
                    lineToRelative(-5f, 16f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Colorize: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Colorize", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveToRelative(12f, 9f)
                    lineToRelative(-8.414f, 8.414f)
                    arcTo(2f, 2f, 0f, false, false, 3f, 18.828f)
                    verticalLineToRelative(1.344f)
                    arcToRelative(2f, 2f, 0f, false, true, -0.586f, 1.414f)
                    arcTo(2f, 2f, 0f, false, true, 3.828f, 21f)
                    horizontalLineToRelative(1.344f)
                    arcToRelative(2f, 2f, 0f, false, false, 1.414f, -0.586f)
                    lineTo(15f, 12f)
                    moveToRelative(18f, 9f)
                    lineToRelative(0.4f, 0.4f)
                    arcToRelative(1f, 1f, 0f, true, true, -3f, 3f)
                    lineToRelative(-3.8f, -3.8f)
                    arcToRelative(1f, 1f, 0f, true, true, 3f, -3f)
                    lineToRelative(0.4f, 0.4f)
                    lineToRelative(3.4f, -3.4f)
                    arcToRelative(1f, 1f, 0f, true, true, 3f, 3f)
                    close()
                    moveToRelative(2f, 22f)
                    lineToRelative(0.414f, -0.414f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val ContactSupport: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.ContactSupport", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(2f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 22f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 2f, 12f)
                    close()
                    moveToRelative(4.93f, 4.93f)
                    lineToRelative(4.24f, 4.24f)
                    moveToRelative(14.83f, 9.17f)
                    lineToRelative(4.24f, -4.24f)
                    moveToRelative(14.83f, 14.83f)
                    lineToRelative(4.24f, 4.24f)
                    moveToRelative(9.17f, 14.83f)
                    lineToRelative(-4.24f, 4.24f)
                    moveTo(8f, 12f)
                    arcTo(4f, 4f, 0f, true, true, 16f, 12f)
                    arcTo(4f, 4f, 0f, true, true, 8f, 12f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val ContentCopy: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.ContentCopy", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(10f, 8f)
                    lineTo(20f, 8f)
                    arcTo(2f, 2f, 0f, false, true, 22f, 10f)
                    lineTo(22f, 20f)
                    arcTo(2f, 2f, 0f, false, true, 20f, 22f)
                    lineTo(10f, 22f)
                    arcTo(2f, 2f, 0f, false, true, 8f, 20f)
                    lineTo(8f, 10f)
                    arcTo(2f, 2f, 0f, false, true, 10f, 8f)
                    close()
                    moveTo(4f, 16f)
                    curveToRelative(-1.1f, 0f, -2f, -0.9f, -2f, -2f)
                    verticalLineTo(4f)
                    curveToRelative(0f, -1.1f, 0.9f, -2f, 2f, -2f)
                    horizontalLineToRelative(10f)
                    curveToRelative(1.1f, 0f, 2f, 0.9f, 2f, 2f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val ContentCut: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.ContentCut", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(3f, 6f)
                    arcTo(3f, 3f, 0f, true, true, 9f, 6f)
                    arcTo(3f, 3f, 0f, true, true, 3f, 6f)
                    close()
                    moveTo(8.12f, 8.12f)
                    lineTo(12f, 12f)
                    moveTo(20f, 4f)
                    lineTo(8.12f, 15.88f)
                    moveTo(3f, 18f)
                    arcTo(3f, 3f, 0f, true, true, 9f, 18f)
                    arcTo(3f, 3f, 0f, true, true, 3f, 18f)
                    close()
                    moveTo(14.8f, 14.8f)
                    lineTo(20f, 20f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val ContentPaste: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.ContentPaste", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(12f, 14f)
                    horizontalLineToRelative(8f)
                    moveTo(16f, 4f)
                    horizontalLineToRelative(2f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                    verticalLineToRelative(2.37f)
                    moveToRelative(17f, 17f)
                    lineToRelative(3f, -3f)
                    lineToRelative(-3f, -3f)
                    moveTo(8f, 4f)
                    horizontalLineTo(6f)
                    arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
                    verticalLineToRelative(14f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                    horizontalLineToRelative(12f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
                    verticalLineToRelative(-0.37f)
                    moveTo(9f, 2f)
                    lineTo(15f, 2f)
                    arcTo(1f, 1f, 0f, false, true, 16f, 3f)
                    lineTo(16f, 5f)
                    arcTo(1f, 1f, 0f, false, true, 15f, 6f)
                    lineTo(9f, 6f)
                    arcTo(1f, 1f, 0f, false, true, 8f, 5f)
                    lineTo(8f, 3f)
                    arcTo(1f, 1f, 0f, false, true, 9f, 2f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val ContentPasteGo: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.ContentPasteGo", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(9f, 2f)
                    lineTo(15f, 2f)
                    arcTo(1f, 1f, 0f, false, true, 16f, 3f)
                    lineTo(16f, 5f)
                    arcTo(1f, 1f, 0f, false, true, 15f, 6f)
                    lineTo(9f, 6f)
                    arcTo(1f, 1f, 0f, false, true, 8f, 5f)
                    lineTo(8f, 3f)
                    arcTo(1f, 1f, 0f, false, true, 9f, 2f)
                    close()
                    moveTo(16f, 4f)
                    horizontalLineToRelative(2f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                    verticalLineToRelative(14f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    horizontalLineTo(6f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    verticalLineTo(6f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                    horizontalLineToRelative(2f)
                    moveToRelative(9f, 14f)
                    lineToRelative(2f, 2f)
                    lineToRelative(4f, -4f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Contrast: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Contrast", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(2f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 22f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 2f, 12f)
                    close()
                    moveTo(12f, 18f)
                    arcToRelative(6f, 6f, 0f, false, false, 0f, -12f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Cookie: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Cookie", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(11f, 17f)
                    horizontalLineToRelative(0.01f)
                    moveTo(11.496f, 2f)
                    curveToRelative(0.324f, -0.016f, 0.558f, 0.292f, 0.529f, 0.615f)
                    arcToRelative(4f, 4f, 0f, false, false, 4.235f, 4.368f)
                    arcToRelative(0.713f, 0.713f, 0f, false, true, 0.758f, 0.757f)
                    arcToRelative(4f, 4f, 0f, false, false, 4.366f, 4.237f)
                    curveToRelative(0.323f, -0.03f, 0.63f, 0.204f, 0.614f, 0.527f)
                    arcToRelative(10f, 10f, 0f, false, true, -2.915f, 6.566f)
                    arcTo(1f, 1f, 0f, true, true, 4.93f, 4.918f)
                    arcTo(10f, 10f, 0f, false, true, 11.496f, 2f)
                    moveTo(12f, 12f)
                    horizontalLineToRelative(0.01f)
                    moveTo(16f, 16f)
                    horizontalLineToRelative(0.01f)
                    moveTo(16f, 3f)
                    horizontalLineToRelative(0.01f)
                    moveTo(21f, 4f)
                    horizontalLineToRelative(0.01f)
                    moveTo(21f, 8f)
                    horizontalLineToRelative(0.01f)
                    moveTo(7f, 14f)
                    horizontalLineToRelative(0.01f)
                    moveTo(9f, 8f)
                    horizontalLineToRelative(0.01f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Crop: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Crop", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(6f, 2f)
                    verticalLineToRelative(14f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                    horizontalLineToRelative(14f)
                    moveTo(18f, 22f)
                    verticalLineTo(8f)
                    arcToRelative(2f, 2f, 0f, false, false, -2f, -2f)
                    horizontalLineTo(2f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val DarkMode: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.DarkMode", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(20.985f, 12.486f)
                    arcToRelative(9f, 9f, 0f, true, true, -9.473f, -9.472f)
                    curveToRelative(0.405f, -0.022f, 0.617f, 0.46f, 0.402f, 0.803f)
                    arcToRelative(6f, 6f, 0f, false, false, 8.268f, 8.268f)
                    curveToRelative(0.344f, -0.215f, 0.825f, -0.004f, 0.803f, 0.401f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Delete: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Delete", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(10f, 11f)
                    verticalLineToRelative(6f)
                    moveTo(14f, 11f)
                    verticalLineToRelative(6f)
                    moveTo(19f, 6f)
                    verticalLineToRelative(14f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    horizontalLineTo(7f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    verticalLineTo(6f)
                    moveTo(3f, 6f)
                    horizontalLineToRelative(18f)
                    moveTo(8f, 6f)
                    verticalLineTo(4f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                    horizontalLineToRelative(4f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                    verticalLineToRelative(2f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val DeleteForever: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.DeleteForever", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(10f, 11f)
                    verticalLineToRelative(6f)
                    moveTo(14f, 11f)
                    verticalLineToRelative(6f)
                    moveTo(19f, 6f)
                    verticalLineToRelative(14f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    horizontalLineTo(7f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    verticalLineTo(6f)
                    moveTo(3f, 6f)
                    horizontalLineToRelative(18f)
                    moveTo(8f, 6f)
                    verticalLineTo(4f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                    horizontalLineToRelative(4f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                    verticalLineToRelative(2f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val DeleteSweep: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.DeleteSweep", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(21f, 21f)
                    horizontalLineTo(8f)
                    arcToRelative(2f, 2f, 0f, false, true, -1.42f, -0.587f)
                    lineToRelative(-3.994f, -3.999f)
                    arcToRelative(2f, 2f, 0f, false, true, 0f, -2.828f)
                    lineToRelative(10f, -10f)
                    arcToRelative(2f, 2f, 0f, false, true, 2.829f, 0f)
                    lineToRelative(5.999f, 6f)
                    arcToRelative(2f, 2f, 0f, false, true, 0f, 2.828f)
                    lineTo(12.834f, 21f)
                    moveToRelative(5.082f, 11.09f)
                    lineToRelative(8.828f, 8.828f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Description: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Description", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(6f, 22f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    verticalLineTo(4f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                    horizontalLineToRelative(8f)
                    arcToRelative(2.4f, 2.4f, 0f, false, true, 1.704f, 0.706f)
                    lineToRelative(3.588f, 3.588f)
                    arcTo(2.4f, 2.4f, 0f, false, true, 20f, 8f)
                    verticalLineToRelative(12f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    close()
                    moveTo(14f, 2f)
                    verticalLineToRelative(5f)
                    arcToRelative(1f, 1f, 0f, false, false, 1f, 1f)
                    horizontalLineToRelative(5f)
                    moveTo(10f, 9f)
                    horizontalLineTo(8f)
                    moveTo(16f, 13f)
                    horizontalLineTo(8f)
                    moveTo(16f, 17f)
                    horizontalLineTo(8f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val DoneAll: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.DoneAll", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(18f, 6f)
                    lineTo(7f, 17f)
                    lineToRelative(-5f, -5f)
                    moveToRelative(22f, 10f)
                    lineToRelative(-7.5f, 7.5f)
                    lineTo(13f, 16f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Download: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Download", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(12f, 15f)
                    verticalLineTo(3f)
                    moveTo(21f, 15f)
                    verticalLineToRelative(4f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    horizontalLineTo(5f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    verticalLineToRelative(-4f)
                    moveToRelative(7f, 10f)
                    lineToRelative(5f, 5f)
                    lineToRelative(5f, -5f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val DownloadDone: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.DownloadDone", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(12f, 21f)
                    verticalLineToRelative(-8f)
                    moveTo(5f, 16.748f)
                    arcTo(7f, 7f, 0f, true, true, 15.71f, 9f)
                    horizontalLineToRelative(1.79f)
                    arcToRelative(4.5f, 4.5f, 0f, false, true, 1.5f, 8.742f)
                    moveToRelative(9f, 18f)
                    lineToRelative(3f, 3f)
                    lineToRelative(3f, -3f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val DownloadTray: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.DownloadTray", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(12f, 15f)
                    verticalLineTo(3f)
                    moveTo(21f, 15f)
                    verticalLineToRelative(4f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    horizontalLineTo(5f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    verticalLineToRelative(-4f)
                    moveToRelative(7f, 10f)
                    lineToRelative(5f, 5f)
                    lineToRelative(5f, -5f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Downloading: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Downloading", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(12f, 21f)
                    verticalLineToRelative(-8f)
                    moveTo(5f, 16.748f)
                    arcTo(7f, 7f, 0f, true, true, 15.71f, 9f)
                    horizontalLineToRelative(1.79f)
                    arcToRelative(4.5f, 4.5f, 0f, false, true, 1.5f, 8.742f)
                    moveToRelative(9f, 18f)
                    lineToRelative(3f, 3f)
                    lineToRelative(3f, -3f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val DriveFileMove: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.DriveFileMove", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f, autoMirror = true)
            .addPath(
                pathData = PathData {
                    moveTo(2f, 13f)
                    horizontalLineToRelative(8f)
                    moveTo(2f, 7.37f)
                    verticalLineTo(5f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                    horizontalLineToRelative(3.9f)
                    arcToRelative(2f, 2f, 0f, false, true, 1.69f, 0.9f)
                    lineToRelative(0.81f, 1.2f)
                    arcToRelative(2f, 2f, 0f, false, false, 1.67f, 0.9f)
                    horizontalLineTo(20f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                    verticalLineToRelative(10f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    horizontalLineTo(4f)
                    arcToRelative(2f, 2f, 0f, false, true, -1.796f, -1f)
                    moveToRelative(5f, 10f)
                    lineToRelative(-3f, 3f)
                    lineToRelative(3f, 3f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Edit: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Edit", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(21.174f, 6.812f)
                    arcToRelative(1f, 1f, 0f, false, false, -3.986f, -3.987f)
                    lineTo(3.842f, 16.174f)
                    arcToRelative(2f, 2f, 0f, false, false, -0.5f, 0.83f)
                    lineToRelative(-1.321f, 4.352f)
                    arcToRelative(0.5f, 0.5f, 0f, false, false, 0.623f, 0.622f)
                    lineToRelative(4.353f, -1.32f)
                    arcToRelative(2f, 2f, 0f, false, false, 0.83f, -0.497f)
                    close()
                    moveToRelative(15f, 5f)
                    lineToRelative(4f, 4f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val EditNote: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.EditNote", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(13.4f, 2f)
                    horizontalLineTo(6f)
                    arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
                    verticalLineToRelative(16f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                    horizontalLineToRelative(12f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
                    verticalLineToRelative(-7.4f)
                    moveTo(2f, 6f)
                    horizontalLineToRelative(4f)
                    moveTo(2f, 10f)
                    horizontalLineToRelative(4f)
                    moveTo(2f, 14f)
                    horizontalLineToRelative(4f)
                    moveTo(2f, 18f)
                    horizontalLineToRelative(4f)
                    moveTo(21.378f, 5.626f)
                    arcToRelative(1f, 1f, 0f, true, false, -3.004f, -3.004f)
                    lineToRelative(-5.01f, 5.012f)
                    arcToRelative(2f, 2f, 0f, false, false, -0.506f, 0.854f)
                    lineToRelative(-0.837f, 2.87f)
                    arcToRelative(0.5f, 0.5f, 0f, false, false, 0.62f, 0.62f)
                    lineToRelative(2.87f, -0.837f)
                    arcToRelative(2f, 2f, 0f, false, false, 0.854f, -0.506f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val EnergySavingsLeaf: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.EnergySavingsLeaf", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(11f, 20f)
                    arcToRelative(10f, 10f, 0f, false, false, 10f, -10f)
                    arcToRelative(25.9f, 25.9f, 0f, false, false, -1.04f, -7.281f)
                    arcToRelative(1f, 1f, 0f, false, false, -1.755f, -0.325f)
                    curveTo(15.833f, 5.5f, 13f, 5.5f, 9.8f, 6.1f)
                    arcTo(7f, 7f, 0f, false, false, 11f, 20f)
                    moveTo(2f, 21f)
                    arcToRelative(5f, 5f, 0f, false, true, 2.911f, -4.544f)
                    curveTo(7.613f, 15.212f, 8.351f, 15.24f, 11f, 13f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Error: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Error", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(2f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 22f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 2f, 12f)
                    close()
                    moveTo(12f, 8f)
                    lineTo(12f, 12f)
                    moveTo(12f, 16f)
                    lineTo(12.01f, 16f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val ErrorOutline: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.ErrorOutline", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(2f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 22f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 2f, 12f)
                    close()
                    moveTo(12f, 8f)
                    lineTo(12f, 12f)
                    moveTo(12f, 16f)
                    lineTo(12.01f, 16f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val ExpandMore: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.ExpandMore", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveToRelative(6f, 9f)
                    lineToRelative(6f, 6f)
                    lineToRelative(6f, -6f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val FileAudio: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.FileAudio", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(4f, 6.835f)
                    verticalLineTo(4f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                    horizontalLineToRelative(8f)
                    arcToRelative(2.4f, 2.4f, 0f, false, true, 1.706f, 0.706f)
                    lineToRelative(3.588f, 3.588f)
                    arcTo(2.4f, 2.4f, 0f, false, true, 20f, 8f)
                    verticalLineToRelative(12f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    horizontalLineToRelative(-0.343f)
                    moveTo(14f, 2f)
                    verticalLineToRelative(5f)
                    arcToRelative(1f, 1f, 0f, false, false, 1f, 1f)
                    horizontalLineToRelative(5f)
                    moveTo(2f, 19f)
                    arcToRelative(2f, 2f, 0f, false, true, 4f, 0f)
                    verticalLineToRelative(1f)
                    arcToRelative(2f, 2f, 0f, false, true, -4f, 0f)
                    verticalLineToRelative(-4f)
                    arcToRelative(6f, 6f, 0f, false, true, 12f, 0f)
                    verticalLineToRelative(4f)
                    arcToRelative(2f, 2f, 0f, false, true, -4f, 0f)
                    verticalLineToRelative(-1f)
                    arcToRelative(2f, 2f, 0f, false, true, 4f, 0f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val FileCopy: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.FileCopy", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(15f, 2f)
                    horizontalLineToRelative(-4f)
                    arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
                    verticalLineToRelative(11f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                    horizontalLineToRelative(8f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
                    verticalLineTo(8f)
                    moveTo(16.706f, 2.706f)
                    arcTo(2.4f, 2.4f, 0f, false, false, 15f, 2f)
                    verticalLineToRelative(5f)
                    arcToRelative(1f, 1f, 0f, false, false, 1f, 1f)
                    horizontalLineToRelative(5f)
                    arcToRelative(2.4f, 2.4f, 0f, false, false, -0.706f, -1.706f)
                    close()
                    moveTo(5f, 7f)
                    arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
                    verticalLineToRelative(11f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                    horizontalLineToRelative(8f)
                    arcToRelative(2f, 2f, 0f, false, false, 1.732f, -1f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val FileDownload: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.FileDownload", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(12f, 15f)
                    verticalLineTo(3f)
                    moveTo(21f, 15f)
                    verticalLineToRelative(4f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    horizontalLineTo(5f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    verticalLineToRelative(-4f)
                    moveToRelative(7f, 10f)
                    lineToRelative(5f, 5f)
                    lineToRelative(5f, -5f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val FileVideo: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.FileVideo", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(6f, 22f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    verticalLineTo(4f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                    horizontalLineToRelative(8f)
                    arcToRelative(2.4f, 2.4f, 0f, false, true, 1.704f, 0.706f)
                    lineToRelative(3.588f, 3.588f)
                    arcTo(2.4f, 2.4f, 0f, false, true, 20f, 8f)
                    verticalLineToRelative(12f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    close()
                    moveTo(14f, 2f)
                    verticalLineToRelative(5f)
                    arcToRelative(1f, 1f, 0f, false, false, 1f, 1f)
                    horizontalLineToRelative(5f)
                    moveTo(15.033f, 13.44f)
                    arcToRelative(0.647f, 0.647f, 0f, false, true, 0f, 1.12f)
                    lineToRelative(-4.065f, 2.352f)
                    arcToRelative(0.645f, 0.645f, 0f, false, true, -0.968f, -0.56f)
                    verticalLineToRelative(-4.704f)
                    arcToRelative(0.645f, 0.645f, 0f, false, true, 0.967f, -0.56f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Film: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Film", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(5f, 3f)
                    lineTo(19f, 3f)
                    arcTo(2f, 2f, 0f, false, true, 21f, 5f)
                    lineTo(21f, 19f)
                    arcTo(2f, 2f, 0f, false, true, 19f, 21f)
                    lineTo(5f, 21f)
                    arcTo(2f, 2f, 0f, false, true, 3f, 19f)
                    lineTo(3f, 5f)
                    arcTo(2f, 2f, 0f, false, true, 5f, 3f)
                    close()
                    moveTo(7f, 3f)
                    verticalLineToRelative(18f)
                    moveTo(3f, 7.5f)
                    horizontalLineToRelative(4f)
                    moveTo(3f, 12f)
                    horizontalLineToRelative(18f)
                    moveTo(3f, 16.5f)
                    horizontalLineToRelative(4f)
                    moveTo(17f, 3f)
                    verticalLineToRelative(18f)
                    moveTo(17f, 7.5f)
                    horizontalLineToRelative(4f)
                    moveTo(17f, 16.5f)
                    horizontalLineToRelative(4f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Folder: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Folder", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(20f, 20f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
                    verticalLineTo(8f)
                    arcToRelative(2f, 2f, 0f, false, false, -2f, -2f)
                    horizontalLineToRelative(-7.9f)
                    arcToRelative(2f, 2f, 0f, false, true, -1.69f, -0.9f)
                    lineTo(9.6f, 3.9f)
                    arcTo(2f, 2f, 0f, false, false, 7.93f, 3f)
                    horizontalLineTo(4f)
                    arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
                    verticalLineToRelative(13f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val FolderDelete: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.FolderDelete", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(20f, 20f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
                    verticalLineTo(8f)
                    arcToRelative(2f, 2f, 0f, false, false, -2f, -2f)
                    horizontalLineToRelative(-7.9f)
                    arcToRelative(2f, 2f, 0f, false, true, -1.69f, -0.9f)
                    lineTo(9.6f, 3.9f)
                    arcTo(2f, 2f, 0f, false, false, 7.93f, 3f)
                    horizontalLineTo(4f)
                    arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
                    verticalLineToRelative(13f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                    close()
                    moveToRelative(9.5f, 10.5f)
                    lineToRelative(5f, 5f)
                    moveToRelative(14.5f, 10.5f)
                    lineToRelative(-5f, 5f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val FolderDown: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.FolderDown", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(20f, 20f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
                    verticalLineTo(8f)
                    arcToRelative(2f, 2f, 0f, false, false, -2f, -2f)
                    horizontalLineToRelative(-7.9f)
                    arcToRelative(2f, 2f, 0f, false, true, -1.69f, -0.9f)
                    lineTo(9.6f, 3.9f)
                    arcTo(2f, 2f, 0f, false, false, 7.93f, 3f)
                    horizontalLineTo(4f)
                    arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
                    verticalLineToRelative(13f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                    close()
                    moveTo(12f, 10f)
                    verticalLineToRelative(6f)
                    moveToRelative(15f, 13f)
                    lineToRelative(-3f, 3f)
                    lineToRelative(-3f, -3f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val FolderOpen: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.FolderOpen", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveToRelative(6f, 14f)
                    lineToRelative(1.5f, -2.9f)
                    arcTo(2f, 2f, 0f, false, true, 9.24f, 10f)
                    horizontalLineTo(20f)
                    arcToRelative(2f, 2f, 0f, false, true, 1.94f, 2.5f)
                    lineToRelative(-1.54f, 6f)
                    arcToRelative(2f, 2f, 0f, false, true, -1.95f, 1.5f)
                    horizontalLineTo(4f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    verticalLineTo(5f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                    horizontalLineToRelative(3.9f)
                    arcToRelative(2f, 2f, 0f, false, true, 1.69f, 0.9f)
                    lineToRelative(0.81f, 1.2f)
                    arcToRelative(2f, 2f, 0f, false, false, 1.67f, 0.9f)
                    horizontalLineTo(18f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                    verticalLineToRelative(2f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val FolderSpecial: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.FolderSpecial", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(10.638f, 20f)
                    horizontalLineTo(4f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    verticalLineTo(5f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                    horizontalLineToRelative(3.9f)
                    arcToRelative(2f, 2f, 0f, false, true, 1.69f, 0.9f)
                    lineToRelative(0.81f, 1.2f)
                    arcToRelative(2f, 2f, 0f, false, false, 1.67f, 0.9f)
                    horizontalLineTo(20f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                    verticalLineToRelative(3.417f)
                    moveTo(14.62f, 18.8f)
                    arcTo(2.25f, 2.25f, 0f, true, true, 18f, 15.836f)
                    arcToRelative(2.25f, 2.25f, 0f, true, true, 3.38f, 2.966f)
                    lineToRelative(-2.626f, 2.856f)
                    arcToRelative(0.998f, 0.998f, 0f, false, true, -1.507f, 0f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Gauge: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Gauge", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveToRelative(12f, 14f)
                    lineToRelative(4f, -4f)
                    moveTo(3.34f, 19f)
                    arcToRelative(10f, 10f, 0f, true, true, 17.32f, 0f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val GeneratingTokens: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.GeneratingTokens", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(2.586f, 17.414f)
                    arcTo(2f, 2f, 0f, false, false, 2f, 18.828f)
                    verticalLineTo(21f)
                    arcToRelative(1f, 1f, 0f, false, false, 1f, 1f)
                    horizontalLineToRelative(3f)
                    arcToRelative(1f, 1f, 0f, false, false, 1f, -1f)
                    verticalLineToRelative(-1f)
                    arcToRelative(1f, 1f, 0f, false, true, 1f, -1f)
                    horizontalLineToRelative(1f)
                    arcToRelative(1f, 1f, 0f, false, false, 1f, -1f)
                    verticalLineToRelative(-1f)
                    arcToRelative(1f, 1f, 0f, false, true, 1f, -1f)
                    horizontalLineToRelative(0.172f)
                    arcToRelative(2f, 2f, 0f, false, false, 1.414f, -0.586f)
                    lineToRelative(0.814f, -0.814f)
                    arcToRelative(6.5f, 6.5f, 0f, true, false, -4f, -4f)
                    close()
                    moveTo(16f, 7.5f)
                    arcTo(0.5f, 0.5f, 0f, true, true, 17f, 7.5f)
                    arcTo(0.5f, 0.5f, 0f, true, true, 16f, 7.5f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val GridView: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.GridView", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(4f, 3f)
                    lineTo(9f, 3f)
                    arcTo(1f, 1f, 0f, false, true, 10f, 4f)
                    lineTo(10f, 9f)
                    arcTo(1f, 1f, 0f, false, true, 9f, 10f)
                    lineTo(4f, 10f)
                    arcTo(1f, 1f, 0f, false, true, 3f, 9f)
                    lineTo(3f, 4f)
                    arcTo(1f, 1f, 0f, false, true, 4f, 3f)
                    close()
                    moveTo(15f, 3f)
                    lineTo(20f, 3f)
                    arcTo(1f, 1f, 0f, false, true, 21f, 4f)
                    lineTo(21f, 9f)
                    arcTo(1f, 1f, 0f, false, true, 20f, 10f)
                    lineTo(15f, 10f)
                    arcTo(1f, 1f, 0f, false, true, 14f, 9f)
                    lineTo(14f, 4f)
                    arcTo(1f, 1f, 0f, false, true, 15f, 3f)
                    close()
                    moveTo(15f, 14f)
                    lineTo(20f, 14f)
                    arcTo(1f, 1f, 0f, false, true, 21f, 15f)
                    lineTo(21f, 20f)
                    arcTo(1f, 1f, 0f, false, true, 20f, 21f)
                    lineTo(15f, 21f)
                    arcTo(1f, 1f, 0f, false, true, 14f, 20f)
                    lineTo(14f, 15f)
                    arcTo(1f, 1f, 0f, false, true, 15f, 14f)
                    close()
                    moveTo(4f, 14f)
                    lineTo(9f, 14f)
                    arcTo(1f, 1f, 0f, false, true, 10f, 15f)
                    lineTo(10f, 20f)
                    arcTo(1f, 1f, 0f, false, true, 9f, 21f)
                    lineTo(4f, 21f)
                    arcTo(1f, 1f, 0f, false, true, 3f, 20f)
                    lineTo(3f, 15f)
                    arcTo(1f, 1f, 0f, false, true, 4f, 14f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val HardDrive: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.HardDrive", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(10f, 16f)
                    horizontalLineToRelative(0.01f)
                    moveTo(2.212f, 11.577f)
                    arcToRelative(2f, 2f, 0f, false, false, -0.212f, 0.896f)
                    verticalLineTo(18f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                    horizontalLineToRelative(16f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
                    verticalLineToRelative(-5.527f)
                    arcToRelative(2f, 2f, 0f, false, false, -0.212f, -0.896f)
                    lineTo(18.55f, 5.11f)
                    arcTo(2f, 2f, 0f, false, false, 16.76f, 4f)
                    horizontalLineTo(7.24f)
                    arcToRelative(2f, 2f, 0f, false, false, -1.79f, 1.11f)
                    close()
                    moveTo(21.946f, 12.013f)
                    horizontalLineTo(2.054f)
                    moveTo(6f, 16f)
                    horizontalLineToRelative(0.01f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val HelpOutline: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.HelpOutline", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(2f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 22f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 2f, 12f)
                    close()
                    moveTo(9f, 9.5f)
                    arcToRelative(3f, 2.5f, 0f, false, true, 6f, 0f)
                    curveToRelative(0f, 2f, -2f, 2f, -3f, 3.5f)
                    moveTo(12f, 17f)
                    horizontalLineToRelative(0.01f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val HighQuality: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.HighQuality", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(15.033f, 9.44f)
                    arcToRelative(0.647f, 0.647f, 0f, false, true, 0f, 1.12f)
                    lineToRelative(-4.065f, 2.352f)
                    arcToRelative(0.645f, 0.645f, 0f, false, true, -0.968f, -0.56f)
                    verticalLineTo(7.648f)
                    arcToRelative(0.645f, 0.645f, 0f, false, true, 0.967f, -0.56f)
                    close()
                    moveTo(12f, 17f)
                    verticalLineToRelative(4f)
                    moveTo(8f, 21f)
                    horizontalLineToRelative(8f)
                    moveTo(4f, 3f)
                    lineTo(20f, 3f)
                    arcTo(2f, 2f, 0f, false, true, 22f, 5f)
                    lineTo(22f, 15f)
                    arcTo(2f, 2f, 0f, false, true, 20f, 17f)
                    lineTo(4f, 17f)
                    arcTo(2f, 2f, 0f, false, true, 2f, 15f)
                    lineTo(2f, 5f)
                    arcTo(2f, 2f, 0f, false, true, 4f, 3f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val History: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.History", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(3f, 12f)
                    arcToRelative(9f, 9f, 0f, true, false, 9f, -9f)
                    arcToRelative(9.75f, 9.75f, 0f, false, false, -6.74f, 2.74f)
                    lineTo(3f, 8f)
                    moveTo(3f, 3f)
                    verticalLineToRelative(5f)
                    horizontalLineToRelative(5f)
                    moveTo(12f, 7f)
                    verticalLineToRelative(5f)
                    lineToRelative(4f, 2f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val HistoryToggleOff: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.HistoryToggleOff", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(3f, 12f)
                    arcToRelative(9f, 9f, 0f, true, false, 9f, -9f)
                    arcToRelative(9.75f, 9.75f, 0f, false, false, -6.74f, 2.74f)
                    lineTo(3f, 8f)
                    moveTo(3f, 3f)
                    verticalLineToRelative(5f)
                    horizontalLineToRelative(5f)
                    moveTo(12f, 7f)
                    verticalLineToRelative(5f)
                    lineToRelative(4f, 2f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Home: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Home", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(15f, 21f)
                    verticalLineToRelative(-8f)
                    arcToRelative(1f, 1f, 0f, false, false, -1f, -1f)
                    horizontalLineToRelative(-4f)
                    arcToRelative(1f, 1f, 0f, false, false, -1f, 1f)
                    verticalLineToRelative(8f)
                    moveTo(3f, 10f)
                    arcToRelative(2f, 2f, 0f, false, true, 0.709f, -1.528f)
                    lineToRelative(7f, -6f)
                    arcToRelative(2f, 2f, 0f, false, true, 2.582f, 0f)
                    lineToRelative(7f, 6f)
                    arcTo(2f, 2f, 0f, false, true, 21f, 10f)
                    verticalLineToRelative(9f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    horizontalLineTo(5f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val HomeIcon: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.HomeIcon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(15f, 21f)
                    verticalLineToRelative(-8f)
                    arcToRelative(1f, 1f, 0f, false, false, -1f, -1f)
                    horizontalLineToRelative(-4f)
                    arcToRelative(1f, 1f, 0f, false, false, -1f, 1f)
                    verticalLineToRelative(8f)
                    moveTo(3f, 10f)
                    arcToRelative(2f, 2f, 0f, false, true, 0.709f, -1.528f)
                    lineToRelative(7f, -6f)
                    arcToRelative(2f, 2f, 0f, false, true, 2.582f, 0f)
                    lineToRelative(7f, 6f)
                    arcTo(2f, 2f, 0f, false, true, 21f, 10f)
                    verticalLineToRelative(9f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    horizontalLineTo(5f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val House: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.House", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(15f, 21f)
                    verticalLineToRelative(-8f)
                    arcToRelative(1f, 1f, 0f, false, false, -1f, -1f)
                    horizontalLineToRelative(-4f)
                    arcToRelative(1f, 1f, 0f, false, false, -1f, 1f)
                    verticalLineToRelative(8f)
                    moveTo(3f, 10f)
                    arcToRelative(2f, 2f, 0f, false, true, 0.709f, -1.528f)
                    lineToRelative(7f, -6f)
                    arcToRelative(2f, 2f, 0f, false, true, 2.582f, 0f)
                    lineToRelative(7f, 6f)
                    arcTo(2f, 2f, 0f, false, true, 21f, 10f)
                    verticalLineToRelative(9f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    horizontalLineTo(5f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Image: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Image", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(5f, 3f)
                    lineTo(19f, 3f)
                    arcTo(2f, 2f, 0f, false, true, 21f, 5f)
                    lineTo(21f, 19f)
                    arcTo(2f, 2f, 0f, false, true, 19f, 21f)
                    lineTo(5f, 21f)
                    arcTo(2f, 2f, 0f, false, true, 3f, 19f)
                    lineTo(3f, 5f)
                    arcTo(2f, 2f, 0f, false, true, 5f, 3f)
                    close()
                    moveTo(7f, 9f)
                    arcTo(2f, 2f, 0f, true, true, 11f, 9f)
                    arcTo(2f, 2f, 0f, true, true, 7f, 9f)
                    close()
                    moveToRelative(21f, 15f)
                    lineToRelative(-3.086f, -3.086f)
                    arcToRelative(2f, 2f, 0f, false, false, -2.828f, 0f)
                    lineTo(6f, 21f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Info: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Info", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(2f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 22f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 2f, 12f)
                    close()
                    moveTo(12f, 16f)
                    verticalLineToRelative(-4f)
                    moveTo(12f, 8f)
                    horizontalLineToRelative(0.01f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Language: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Language", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveToRelative(5f, 8f)
                    lineToRelative(6f, 6f)
                    moveToRelative(4f, 14f)
                    lineToRelative(6f, -6f)
                    lineToRelative(2f, -3f)
                    moveTo(2f, 5f)
                    horizontalLineToRelative(12f)
                    moveTo(7f, 2f)
                    horizontalLineToRelative(1f)
                    moveToRelative(22f, 22f)
                    lineToRelative(-5f, -10f)
                    lineToRelative(-5f, 10f)
                    moveTo(14f, 18f)
                    horizontalLineToRelative(6f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val LibraryMusic: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.LibraryMusic", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(4f, 3f)
                    lineTo(10f, 3f)
                    arcTo(1f, 1f, 0f, false, true, 11f, 4f)
                    lineTo(11f, 20f)
                    arcTo(1f, 1f, 0f, false, true, 10f, 21f)
                    lineTo(4f, 21f)
                    arcTo(1f, 1f, 0f, false, true, 3f, 20f)
                    lineTo(3f, 4f)
                    arcTo(1f, 1f, 0f, false, true, 4f, 3f)
                    close()
                    moveTo(7f, 3f)
                    verticalLineToRelative(18f)
                    moveTo(20.4f, 18.9f)
                    curveToRelative(0.2f, 0.5f, -0.1f, 1.1f, -0.6f, 1.3f)
                    lineToRelative(-1.9f, 0.7f)
                    curveToRelative(-0.5f, 0.2f, -1.1f, -0.1f, -1.3f, -0.6f)
                    lineTo(11.1f, 5.1f)
                    curveToRelative(-0.2f, -0.5f, 0.1f, -1.1f, 0.6f, -1.3f)
                    lineToRelative(1.9f, -0.7f)
                    curveToRelative(0.5f, -0.2f, 1.1f, 0.1f, 1.3f, 0.6f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val LightMode: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.LightMode", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(8f, 12f)
                    arcTo(4f, 4f, 0f, true, true, 16f, 12f)
                    arcTo(4f, 4f, 0f, true, true, 8f, 12f)
                    close()
                    moveTo(12f, 2f)
                    verticalLineToRelative(2f)
                    moveTo(12f, 20f)
                    verticalLineToRelative(2f)
                    moveToRelative(4.93f, 4.93f)
                    lineToRelative(1.41f, 1.41f)
                    moveToRelative(17.66f, 17.66f)
                    lineToRelative(1.41f, 1.41f)
                    moveTo(2f, 12f)
                    horizontalLineToRelative(2f)
                    moveTo(20f, 12f)
                    horizontalLineToRelative(2f)
                    moveToRelative(6.34f, 17.66f)
                    lineToRelative(-1.41f, 1.41f)
                    moveToRelative(19.07f, 4.93f)
                    lineToRelative(-1.41f, 1.41f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Link: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Link", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveToRelative(11f, 6f)
                    lineToRelative(1.5f, -1.5f)
                    arcToRelative(5f, 5f, 0f, false, true, 8.415f, 3.51f)
                    arcTo(5f, 5f, 0f, false, true, 19.5f, 11.5f)
                    lineTo(18f, 13f)
                    moveToRelative(13f, 18f)
                    lineToRelative(-1.5f, 1.5f)
                    arcToRelative(5f, 5f, 0f, false, true, -8.415f, -3.51f)
                    arcTo(5f, 5f, 0f, false, true, 4.5f, 12.5f)
                    lineTo(6f, 11f)
                    moveToRelative(9f, 15f)
                    lineToRelative(6f, -6f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val LinkIcon: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.LinkIcon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(9f, 17f)
                    horizontalLineTo(7f)
                    arcTo(5f, 5f, 0f, false, true, 7f, 7f)
                    horizontalLineToRelative(2f)
                    moveTo(15f, 7f)
                    horizontalLineToRelative(2f)
                    arcToRelative(5f, 5f, 0f, true, true, 0f, 10f)
                    horizontalLineToRelative(-2f)
                    moveTo(8f, 12f)
                    lineTo(16f, 12f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val List: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.List", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f, autoMirror = true)
            .addPath(
                pathData = PathData {
                    moveTo(3f, 5f)
                    horizontalLineToRelative(0.01f)
                    moveTo(3f, 12f)
                    horizontalLineToRelative(0.01f)
                    moveTo(3f, 19f)
                    horizontalLineToRelative(0.01f)
                    moveTo(8f, 5f)
                    horizontalLineToRelative(13f)
                    moveTo(8f, 12f)
                    horizontalLineToRelative(13f)
                    moveTo(8f, 19f)
                    horizontalLineToRelative(13f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val ListMusic: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.ListMusic", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(16f, 5f)
                    horizontalLineTo(3f)
                    moveTo(11f, 12f)
                    horizontalLineTo(3f)
                    moveTo(11f, 19f)
                    horizontalLineTo(3f)
                    moveTo(21f, 16f)
                    verticalLineTo(5f)
                    moveTo(15f, 16f)
                    arcTo(3f, 3f, 0f, true, true, 21f, 16f)
                    arcTo(3f, 3f, 0f, true, true, 15f, 16f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Loader: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Loader", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(21f, 12f)
                    arcToRelative(9f, 9f, 0f, true, true, -6.219f, -8.56f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Maximize: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Maximize", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(15f, 3f)
                    horizontalLineToRelative(6f)
                    verticalLineToRelative(6f)
                    moveToRelative(21f, 3f)
                    lineToRelative(-7f, 7f)
                    moveToRelative(3f, 21f)
                    lineToRelative(7f, -7f)
                    moveTo(9f, 21f)
                    horizontalLineTo(3f)
                    verticalLineToRelative(-6f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Menu: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Menu", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(4f, 5f)
                    horizontalLineToRelative(16f)
                    moveTo(4f, 12f)
                    horizontalLineToRelative(16f)
                    moveTo(4f, 19f)
                    horizontalLineToRelative(16f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val MoneyOff: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.MoneyOff", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(13f, 18f)
                    horizontalLineTo(4f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    verticalLineTo(8f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                    horizontalLineToRelative(16f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                    verticalLineToRelative(5f)
                    moveToRelative(17f, 17f)
                    lineToRelative(5f, 5f)
                    moveTo(18f, 12f)
                    horizontalLineToRelative(0.01f)
                    moveToRelative(22f, 17f)
                    lineToRelative(-5f, 5f)
                    moveTo(6f, 12f)
                    horizontalLineToRelative(0.01f)
                    moveTo(10f, 12f)
                    arcTo(2f, 2f, 0f, true, true, 14f, 12f)
                    arcTo(2f, 2f, 0f, true, true, 10f, 12f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val More: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.More", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(11f, 12f)
                    arcTo(1f, 1f, 0f, true, true, 13f, 12f)
                    arcTo(1f, 1f, 0f, true, true, 11f, 12f)
                    close()
                    moveTo(11f, 5f)
                    arcTo(1f, 1f, 0f, true, true, 13f, 5f)
                    arcTo(1f, 1f, 0f, true, true, 11f, 5f)
                    close()
                    moveTo(11f, 19f)
                    arcTo(1f, 1f, 0f, true, true, 13f, 19f)
                    arcTo(1f, 1f, 0f, true, true, 11f, 19f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val MoreVert: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.MoreVert", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(11f, 12f)
                    arcTo(1f, 1f, 0f, true, true, 13f, 12f)
                    arcTo(1f, 1f, 0f, true, true, 11f, 12f)
                    close()
                    moveTo(11f, 5f)
                    arcTo(1f, 1f, 0f, true, true, 13f, 5f)
                    arcTo(1f, 1f, 0f, true, true, 11f, 5f)
                    close()
                    moveTo(11f, 19f)
                    arcTo(1f, 1f, 0f, true, true, 13f, 19f)
                    arcTo(1f, 1f, 0f, true, true, 11f, 19f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Movie: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Movie", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveToRelative(12.296f, 3.464f)
                    lineToRelative(3.02f, 3.956f)
                    moveTo(20.2f, 6f)
                    lineTo(3f, 11f)
                    lineToRelative(-0.9f, -2.4f)
                    curveToRelative(-0.3f, -1.1f, 0.3f, -2.2f, 1.3f, -2.5f)
                    lineToRelative(13.5f, -4f)
                    curveToRelative(1.1f, -0.3f, 2.2f, 0.3f, 2.5f, 1.3f)
                    close()
                    moveTo(3f, 11f)
                    horizontalLineToRelative(18f)
                    verticalLineToRelative(8f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    horizontalLineTo(5f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    close()
                    moveToRelative(6.18f, 5.276f)
                    lineToRelative(3.1f, 3.899f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Music: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Music", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(21f, 16f)
                    verticalLineTo(3f)
                    arcToRelative(1f, 1f, 0f, false, false, -1.28f, -0.96f)
                    lineToRelative(-10f, 2.917f)
                    arcToRelative(1f, 1f, 0f, false, false, -0.72f, 0.96f)
                    verticalLineTo(19f)
                    moveTo(15f, 16f)
                    arcTo(3f, 3f, 0f, true, true, 21f, 16f)
                    arcTo(3f, 3f, 0f, true, true, 15f, 16f)
                    close()
                    moveTo(3f, 19f)
                    arcTo(3f, 3f, 0f, true, true, 9f, 19f)
                    arcTo(3f, 3f, 0f, true, true, 3f, 19f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val MusicNote: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.MusicNote", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(21f, 16f)
                    verticalLineTo(3f)
                    arcToRelative(1f, 1f, 0f, false, false, -1.28f, -0.96f)
                    lineToRelative(-10f, 2.917f)
                    arcToRelative(1f, 1f, 0f, false, false, -0.72f, 0.96f)
                    verticalLineTo(19f)
                    moveTo(15f, 16f)
                    arcTo(3f, 3f, 0f, true, true, 21f, 16f)
                    arcTo(3f, 3f, 0f, true, true, 15f, 16f)
                    close()
                    moveTo(3f, 19f)
                    arcTo(3f, 3f, 0f, true, true, 9f, 19f)
                    arcTo(3f, 3f, 0f, true, true, 3f, 19f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val NewLabel: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.NewLabel", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(12.586f, 2.586f)
                    arcTo(2f, 2f, 0f, false, false, 11.172f, 2f)
                    horizontalLineTo(4f)
                    arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
                    verticalLineToRelative(7.172f)
                    arcToRelative(2f, 2f, 0f, false, false, 0.586f, 1.414f)
                    lineToRelative(8.704f, 8.704f)
                    arcToRelative(2.426f, 2.426f, 0f, false, false, 3.42f, 0f)
                    lineToRelative(6.58f, -6.58f)
                    arcToRelative(2.426f, 2.426f, 0f, false, false, 0f, -3.42f)
                    close()
                    moveTo(7f, 7.5f)
                    arcTo(0.5f, 0.5f, 0f, true, true, 8f, 7.5f)
                    arcTo(0.5f, 0.5f, 0f, true, true, 7f, 7.5f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val NewReleases: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.NewReleases", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(11.017f, 2.814f)
                    arcToRelative(1f, 1f, 0f, false, true, 1.966f, 0f)
                    lineToRelative(1.051f, 5.558f)
                    arcToRelative(2f, 2f, 0f, false, false, 1.594f, 1.594f)
                    lineToRelative(5.558f, 1.051f)
                    arcToRelative(1f, 1f, 0f, false, true, 0f, 1.966f)
                    lineToRelative(-5.558f, 1.051f)
                    arcToRelative(2f, 2f, 0f, false, false, -1.594f, 1.594f)
                    lineToRelative(-1.051f, 5.558f)
                    arcToRelative(1f, 1f, 0f, false, true, -1.966f, 0f)
                    lineToRelative(-1.051f, -5.558f)
                    arcToRelative(2f, 2f, 0f, false, false, -1.594f, -1.594f)
                    lineToRelative(-5.558f, -1.051f)
                    arcToRelative(1f, 1f, 0f, false, true, 0f, -1.966f)
                    lineToRelative(5.558f, -1.051f)
                    arcToRelative(2f, 2f, 0f, false, false, 1.594f, -1.594f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Notifications: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Notifications", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(10.268f, 21f)
                    arcToRelative(2f, 2f, 0f, false, false, 3.464f, 0f)
                    moveTo(3.262f, 15.326f)
                    arcTo(1f, 1f, 0f, false, false, 4f, 17f)
                    horizontalLineToRelative(16f)
                    arcToRelative(1f, 1f, 0f, false, false, 0.74f, -1.673f)
                    curveTo(19.41f, 13.956f, 18f, 12.499f, 18f, 8f)
                    arcTo(6f, 6f, 0f, false, false, 6f, 8f)
                    curveToRelative(0f, 4.499f, -1.411f, 5.956f, -2.738f, 7.326f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val NotificationsActive: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.NotificationsActive", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(10.268f, 21f)
                    arcToRelative(2f, 2f, 0f, false, false, 3.464f, 0f)
                    moveTo(22f, 8f)
                    curveToRelative(0f, -2.3f, -0.8f, -4.3f, -2f, -6f)
                    moveTo(3.262f, 15.326f)
                    arcTo(1f, 1f, 0f, false, false, 4f, 17f)
                    horizontalLineToRelative(16f)
                    arcToRelative(1f, 1f, 0f, false, false, 0.74f, -1.673f)
                    curveTo(19.41f, 13.956f, 18f, 12.499f, 18f, 8f)
                    arcTo(6f, 6f, 0f, false, false, 6f, 8f)
                    curveToRelative(0f, 4.499f, -1.411f, 5.956f, -2.738f, 7.326f)
                    moveTo(4f, 2f)
                    curveTo(2.8f, 3.7f, 2f, 5.7f, 2f, 8f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val NotificationsOff: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.NotificationsOff", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(10.268f, 21f)
                    arcToRelative(2f, 2f, 0f, false, false, 3.464f, 0f)
                    moveTo(17f, 17f)
                    horizontalLineTo(4f)
                    arcToRelative(1f, 1f, 0f, false, true, -0.74f, -1.673f)
                    curveTo(4.59f, 13.956f, 6f, 12.499f, 6f, 8f)
                    arcToRelative(6f, 6f, 0f, false, true, 0.258f, -1.742f)
                    moveToRelative(2f, 2f)
                    lineToRelative(20f, 20f)
                    moveTo(8.668f, 3.01f)
                    arcTo(6f, 6f, 0f, false, true, 18f, 8f)
                    curveToRelative(0f, 2.687f, 0.77f, 4.653f, 1.707f, 6.05f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val OfflineBolt: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.OfflineBolt", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(10.768f, 5.111f)
                    lineTo(13.44f, 2.44f)
                    arcToRelative(1.5f, 1.5f, 0f, false, true, 2.474f, 1.561f)
                    lineToRelative(-1.633f, 4.625f)
                    moveToRelative(18.889f, 13.232f)
                    lineToRelative(0.672f, -0.672f)
                    arcTo(1.5f, 1.5f, 0f, false, false, 18.5f, 10f)
                    horizontalLineToRelative(-2.844f)
                    moveToRelative(2f, 2f)
                    lineToRelative(20f, 20f)
                    moveToRelative(7.94f, 7.94f)
                    lineToRelative(-3.5f, 3.499f)
                    arcTo(1.5f, 1.5f, 0f, false, false, 5.5f, 14f)
                    horizontalLineToRelative(4.002f)
                    arcToRelative(0.5f, 0.5f, 0f, false, true, 0.471f, 0.666f)
                    lineTo(8.086f, 20f)
                    arcToRelative(1.5f, 1.5f, 0f, false, false, 2.475f, 1.56f)
                    lineToRelative(5.5f, -5.5f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val OpenInNew: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.OpenInNew", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(21f, 13f)
                    verticalLineToRelative(6f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    horizontalLineTo(5f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    verticalLineTo(5f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                    horizontalLineToRelative(6f)
                    moveToRelative(21f, 3f)
                    lineToRelative(-9f, 9f)
                    moveTo(15f, 3f)
                    horizontalLineToRelative(6f)
                    verticalLineToRelative(6f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Palette: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Palette", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(12f, 22f)
                    arcToRelative(1f, 1f, 0f, false, true, 0f, -20f)
                    arcToRelative(10f, 9f, 0f, false, true, 10f, 9f)
                    arcToRelative(5f, 5f, 0f, false, true, -5f, 5f)
                    horizontalLineToRelative(-2.25f)
                    arcToRelative(1.75f, 1.75f, 0f, false, false, -1.4f, 2.8f)
                    lineToRelative(0.3f, 0.4f)
                    arcToRelative(1.75f, 1.75f, 0f, false, true, -1.4f, 2.8f)
                    close()
                    moveTo(13f, 6.5f)
                    arcTo(0.5f, 0.5f, 0f, true, true, 14f, 6.5f)
                    arcTo(0.5f, 0.5f, 0f, true, true, 13f, 6.5f)
                    close()
                    moveTo(17f, 10.5f)
                    arcTo(0.5f, 0.5f, 0f, true, true, 18f, 10.5f)
                    arcTo(0.5f, 0.5f, 0f, true, true, 17f, 10.5f)
                    close()
                    moveTo(6f, 12.5f)
                    arcTo(0.5f, 0.5f, 0f, true, true, 7f, 12.5f)
                    arcTo(0.5f, 0.5f, 0f, true, true, 6f, 12.5f)
                    close()
                    moveTo(8f, 7.5f)
                    arcTo(0.5f, 0.5f, 0f, true, true, 9f, 7.5f)
                    arcTo(0.5f, 0.5f, 0f, true, true, 8f, 7.5f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Paste: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Paste", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(12f, 14f)
                    horizontalLineToRelative(8f)
                    moveTo(16f, 4f)
                    horizontalLineToRelative(2f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                    verticalLineToRelative(2.37f)
                    moveToRelative(17f, 17f)
                    lineToRelative(3f, -3f)
                    lineToRelative(-3f, -3f)
                    moveTo(8f, 4f)
                    horizontalLineTo(6f)
                    arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
                    verticalLineToRelative(14f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                    horizontalLineToRelative(12f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
                    verticalLineToRelative(-0.37f)
                    moveTo(9f, 2f)
                    lineTo(15f, 2f)
                    arcTo(1f, 1f, 0f, false, true, 16f, 3f)
                    lineTo(16f, 5f)
                    arcTo(1f, 1f, 0f, false, true, 15f, 6f)
                    lineTo(9f, 6f)
                    arcTo(1f, 1f, 0f, false, true, 8f, 5f)
                    lineTo(8f, 3f)
                    arcTo(1f, 1f, 0f, false, true, 9f, 2f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Pause: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Pause", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(15f, 3f)
                    lineTo(18f, 3f)
                    arcTo(1f, 1f, 0f, false, true, 19f, 4f)
                    lineTo(19f, 20f)
                    arcTo(1f, 1f, 0f, false, true, 18f, 21f)
                    lineTo(15f, 21f)
                    arcTo(1f, 1f, 0f, false, true, 14f, 20f)
                    lineTo(14f, 4f)
                    arcTo(1f, 1f, 0f, false, true, 15f, 3f)
                    close()
                    moveTo(6f, 3f)
                    lineTo(9f, 3f)
                    arcTo(1f, 1f, 0f, false, true, 10f, 4f)
                    lineTo(10f, 20f)
                    arcTo(1f, 1f, 0f, false, true, 9f, 21f)
                    lineTo(6f, 21f)
                    arcTo(1f, 1f, 0f, false, true, 5f, 20f)
                    lineTo(5f, 4f)
                    arcTo(1f, 1f, 0f, false, true, 6f, 3f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val PauseIcon: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.PauseIcon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(15f, 3f)
                    lineTo(18f, 3f)
                    arcTo(1f, 1f, 0f, false, true, 19f, 4f)
                    lineTo(19f, 20f)
                    arcTo(1f, 1f, 0f, false, true, 18f, 21f)
                    lineTo(15f, 21f)
                    arcTo(1f, 1f, 0f, false, true, 14f, 20f)
                    lineTo(14f, 4f)
                    arcTo(1f, 1f, 0f, false, true, 15f, 3f)
                    close()
                    moveTo(6f, 3f)
                    lineTo(9f, 3f)
                    arcTo(1f, 1f, 0f, false, true, 10f, 4f)
                    lineTo(10f, 20f)
                    arcTo(1f, 1f, 0f, false, true, 9f, 21f)
                    lineTo(6f, 21f)
                    arcTo(1f, 1f, 0f, false, true, 5f, 20f)
                    lineTo(5f, 4f)
                    arcTo(1f, 1f, 0f, false, true, 6f, 3f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Photo: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Photo", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(5f, 3f)
                    lineTo(19f, 3f)
                    arcTo(2f, 2f, 0f, false, true, 21f, 5f)
                    lineTo(21f, 19f)
                    arcTo(2f, 2f, 0f, false, true, 19f, 21f)
                    lineTo(5f, 21f)
                    arcTo(2f, 2f, 0f, false, true, 3f, 19f)
                    lineTo(3f, 5f)
                    arcTo(2f, 2f, 0f, false, true, 5f, 3f)
                    close()
                    moveTo(7f, 9f)
                    arcTo(2f, 2f, 0f, true, true, 11f, 9f)
                    arcTo(2f, 2f, 0f, true, true, 7f, 9f)
                    close()
                    moveToRelative(21f, 15f)
                    lineToRelative(-3.086f, -3.086f)
                    arcToRelative(2f, 2f, 0f, false, false, -2.828f, 0f)
                    lineTo(6f, 21f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Play: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Play", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(5f, 5f)
                    arcToRelative(2f, 2f, 0f, false, true, 3.008f, -1.728f)
                    lineToRelative(11.997f, 6.998f)
                    arcToRelative(2f, 2f, 0f, false, true, 0.003f, 3.458f)
                    lineToRelative(-12f, 7f)
                    arcTo(2f, 2f, 0f, false, true, 5f, 19f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val PlayArrow: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.PlayArrow", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(5f, 5f)
                    arcToRelative(2f, 2f, 0f, false, true, 3.008f, -1.728f)
                    lineToRelative(11.997f, 6.998f)
                    arcToRelative(2f, 2f, 0f, false, true, 0.003f, 3.458f)
                    lineToRelative(-12f, 7f)
                    arcTo(2f, 2f, 0f, false, true, 5f, 19f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val PlaylistAdd: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.PlaylistAdd", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f, autoMirror = true)
            .addPath(
                pathData = PathData {
                    moveTo(16f, 5f)
                    horizontalLineTo(3f)
                    moveTo(11f, 12f)
                    horizontalLineTo(3f)
                    moveTo(16f, 19f)
                    horizontalLineTo(3f)
                    moveTo(18f, 9f)
                    verticalLineToRelative(6f)
                    moveTo(21f, 12f)
                    horizontalLineToRelative(-6f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val PlaylistAddCheck: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.PlaylistAddCheck", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(13f, 5f)
                    horizontalLineToRelative(8f)
                    moveTo(13f, 12f)
                    horizontalLineToRelative(8f)
                    moveTo(13f, 19f)
                    horizontalLineToRelative(8f)
                    moveToRelative(3f, 17f)
                    lineToRelative(2f, 2f)
                    lineToRelative(4f, -4f)
                    moveToRelative(3f, 7f)
                    lineToRelative(2f, 2f)
                    lineToRelative(4f, -4f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Print: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Print", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(6f, 18f)
                    horizontalLineTo(4f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    verticalLineToRelative(-5f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                    horizontalLineToRelative(16f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                    verticalLineToRelative(5f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    horizontalLineToRelative(-2f)
                    moveTo(6f, 9f)
                    verticalLineTo(3f)
                    arcToRelative(1f, 1f, 0f, false, true, 1f, -1f)
                    horizontalLineToRelative(10f)
                    arcToRelative(1f, 1f, 0f, false, true, 1f, 1f)
                    verticalLineToRelative(6f)
                    moveTo(7f, 14f)
                    lineTo(17f, 14f)
                    arcTo(1f, 1f, 0f, false, true, 18f, 15f)
                    lineTo(18f, 21f)
                    arcTo(1f, 1f, 0f, false, true, 17f, 22f)
                    lineTo(7f, 22f)
                    arcTo(1f, 1f, 0f, false, true, 6f, 21f)
                    lineTo(6f, 15f)
                    arcTo(1f, 1f, 0f, false, true, 7f, 14f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val PrintDisabled: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.PrintDisabled", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(12.531f, 22f)
                    horizontalLineTo(7f)
                    arcToRelative(1f, 1f, 0f, false, true, -1f, -1f)
                    verticalLineToRelative(-6f)
                    arcToRelative(1f, 1f, 0f, false, true, 1f, -1f)
                    horizontalLineToRelative(6.377f)
                    moveToRelative(16.5f, 16.5f)
                    lineToRelative(5f, 5f)
                    moveToRelative(16.5f, 21.5f)
                    lineToRelative(5f, -5f)
                    moveTo(6f, 18f)
                    horizontalLineTo(4f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    verticalLineToRelative(-5f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                    horizontalLineToRelative(16f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                    verticalLineToRelative(1.5f)
                    moveTo(6f, 9f)
                    verticalLineTo(3f)
                    arcToRelative(1f, 1f, 0f, false, true, 1f, -1f)
                    horizontalLineToRelative(10f)
                    arcToRelative(1f, 1f, 0f, false, true, 1f, 1f)
                    verticalLineToRelative(6f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val QuestionMark: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.QuestionMark", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(2f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 22f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 2f, 12f)
                    close()
                    moveTo(9f, 9.5f)
                    arcToRelative(3f, 2.5f, 0f, false, true, 6f, 0f)
                    curveToRelative(0f, 2f, -2f, 2f, -3f, 3.5f)
                    moveTo(12f, 17f)
                    horizontalLineToRelative(0.01f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val RemoveDone: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.RemoveDone", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(2f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 22f, 12f)
                    arcTo(10f, 10f, 0f, true, true, 2f, 12f)
                    close()
                    moveToRelative(15f, 9f)
                    lineToRelative(-6f, 6f)
                    moveToRelative(9f, 9f)
                    lineToRelative(6f, 6f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val RestartAlt: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.RestartAlt", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(3f, 12f)
                    arcToRelative(9f, 9f, 0f, true, false, 9f, -9f)
                    arcToRelative(9.75f, 9.75f, 0f, false, false, -6.74f, 2.74f)
                    lineTo(3f, 8f)
                    moveTo(3f, 3f)
                    verticalLineToRelative(5f)
                    horizontalLineToRelative(5f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Restore: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Restore", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(3f, 12f)
                    arcToRelative(9f, 9f, 0f, true, false, 9f, -9f)
                    arcToRelative(9.75f, 9.75f, 0f, false, false, -6.74f, 2.74f)
                    lineTo(3f, 8f)
                    moveTo(3f, 3f)
                    verticalLineToRelative(5f)
                    horizontalLineToRelative(5f)
                    moveTo(12f, 7f)
                    verticalLineToRelative(5f)
                    lineToRelative(4f, 2f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Save: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Save", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(15.2f, 3f)
                    arcToRelative(2f, 2f, 0f, false, true, 1.4f, 0.6f)
                    lineToRelative(3.8f, 3.8f)
                    arcToRelative(2f, 2f, 0f, false, true, 0.6f, 1.4f)
                    verticalLineTo(19f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    horizontalLineTo(5f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    verticalLineTo(5f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                    close()
                    moveTo(17f, 21f)
                    verticalLineToRelative(-7f)
                    arcToRelative(1f, 1f, 0f, false, false, -1f, -1f)
                    horizontalLineTo(8f)
                    arcToRelative(1f, 1f, 0f, false, false, -1f, 1f)
                    verticalLineToRelative(7f)
                    moveTo(7f, 3f)
                    verticalLineToRelative(4f)
                    arcToRelative(1f, 1f, 0f, false, false, 1f, 1f)
                    horizontalLineToRelative(7f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val SdCard: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.SdCard", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(12f, 12f)
                    verticalLineToRelative(-2f)
                    moveTo(12f, 18f)
                    verticalLineToRelative(-2f)
                    moveTo(16f, 12f)
                    verticalLineToRelative(-2f)
                    moveTo(16f, 18f)
                    verticalLineToRelative(-2f)
                    moveTo(2f, 11f)
                    horizontalLineToRelative(1.5f)
                    moveTo(20f, 18f)
                    verticalLineToRelative(-2f)
                    moveTo(20.5f, 11f)
                    horizontalLineTo(22f)
                    moveTo(4f, 18f)
                    verticalLineToRelative(-2f)
                    moveTo(8f, 12f)
                    verticalLineToRelative(-2f)
                    moveTo(8f, 18f)
                    verticalLineToRelative(-2f)
                    moveTo(4f, 6f)
                    lineTo(20f, 6f)
                    arcTo(2f, 2f, 0f, false, true, 22f, 8f)
                    lineTo(22f, 14f)
                    arcTo(2f, 2f, 0f, false, true, 20f, 16f)
                    lineTo(4f, 16f)
                    arcTo(2f, 2f, 0f, false, true, 2f, 14f)
                    lineTo(2f, 8f)
                    arcTo(2f, 2f, 0f, false, true, 4f, 6f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val SdCardAlert: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.SdCardAlert", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(12f, 12f)
                    verticalLineToRelative(-2f)
                    moveTo(12f, 18f)
                    verticalLineToRelative(-2f)
                    moveTo(16f, 12f)
                    verticalLineToRelative(-2f)
                    moveTo(16f, 18f)
                    verticalLineToRelative(-2f)
                    moveTo(2f, 11f)
                    horizontalLineToRelative(1.5f)
                    moveTo(20f, 18f)
                    verticalLineToRelative(-2f)
                    moveTo(20.5f, 11f)
                    horizontalLineTo(22f)
                    moveTo(4f, 18f)
                    verticalLineToRelative(-2f)
                    moveTo(8f, 12f)
                    verticalLineToRelative(-2f)
                    moveTo(8f, 18f)
                    verticalLineToRelative(-2f)
                    moveTo(4f, 6f)
                    lineTo(20f, 6f)
                    arcTo(2f, 2f, 0f, false, true, 22f, 8f)
                    lineTo(22f, 14f)
                    arcTo(2f, 2f, 0f, false, true, 20f, 16f)
                    lineTo(4f, 16f)
                    arcTo(2f, 2f, 0f, false, true, 2f, 14f)
                    lineTo(2f, 8f)
                    arcTo(2f, 2f, 0f, false, true, 4f, 6f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Search: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Search", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveToRelative(21f, 21f)
                    lineToRelative(-4.34f, -4.34f)
                    moveTo(3f, 11f)
                    arcTo(8f, 8f, 0f, true, true, 19f, 11f)
                    arcTo(8f, 8f, 0f, true, true, 3f, 11f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val SearchIcon: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.SearchIcon", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveToRelative(21f, 21f)
                    lineToRelative(-4.34f, -4.34f)
                    moveTo(3f, 11f)
                    arcTo(8f, 8f, 0f, true, true, 19f, 11f)
                    arcTo(8f, 8f, 0f, true, true, 3f, 11f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Settings: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Settings", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(14f, 17f)
                    horizontalLineTo(5f)
                    moveTo(19f, 7f)
                    horizontalLineToRelative(-9f)
                    moveTo(14f, 17f)
                    arcTo(3f, 3f, 0f, true, true, 20f, 17f)
                    arcTo(3f, 3f, 0f, true, true, 14f, 17f)
                    close()
                    moveTo(4f, 7f)
                    arcTo(3f, 3f, 0f, true, true, 10f, 7f)
                    arcTo(3f, 3f, 0f, true, true, 4f, 7f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val SettingsApplications: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.SettingsApplications", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(4f, 4f)
                    lineTo(20f, 4f)
                    arcTo(2f, 2f, 0f, false, true, 22f, 6f)
                    lineTo(22f, 18f)
                    arcTo(2f, 2f, 0f, false, true, 20f, 20f)
                    lineTo(4f, 20f)
                    arcTo(2f, 2f, 0f, false, true, 2f, 18f)
                    lineTo(2f, 6f)
                    arcTo(2f, 2f, 0f, false, true, 4f, 4f)
                    close()
                    moveTo(14f, 4f)
                    verticalLineToRelative(4f)
                    moveTo(18f, 4f)
                    verticalLineToRelative(4f)
                    moveTo(2f, 8f)
                    horizontalLineToRelative(20f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val SettingsEthernet: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.SettingsEthernet", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(10f, 8f)
                    verticalLineToRelative(1f)
                    moveTo(14f, 8f)
                    verticalLineToRelative(1f)
                    moveTo(18f, 8f)
                    verticalLineToRelative(1f)
                    moveTo(19f, 17f)
                    arcToRelative(2f, 2f, 0f, false, false, -1.765f, 1.059f)
                    lineToRelative(-0.47f, 0.882f)
                    arcTo(2f, 2f, 0f, false, true, 15f, 20f)
                    horizontalLineTo(9f)
                    arcToRelative(2f, 2f, 0f, false, true, -1.765f, -1.059f)
                    lineToRelative(-0.47f, -0.882f)
                    arcTo(2f, 2f, 0f, false, false, 5f, 17f)
                    horizontalLineTo(4f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    verticalLineTo(6f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                    horizontalLineToRelative(16f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                    verticalLineToRelative(9f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    close()
                    moveTo(6f, 8f)
                    verticalLineToRelative(1f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val SettingsGear: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.SettingsGear", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(9.671f, 4.136f)
                    arcToRelative(2.34f, 2.34f, 0f, false, true, 4.659f, 0f)
                    arcToRelative(2.34f, 2.34f, 0f, false, false, 3.319f, 1.915f)
                    arcToRelative(2.34f, 2.34f, 0f, false, true, 2.33f, 4.033f)
                    arcToRelative(2.34f, 2.34f, 0f, false, false, 0f, 3.831f)
                    arcToRelative(2.34f, 2.34f, 0f, false, true, -2.33f, 4.033f)
                    arcToRelative(2.34f, 2.34f, 0f, false, false, -3.319f, 1.915f)
                    arcToRelative(2.34f, 2.34f, 0f, false, true, -4.659f, 0f)
                    arcToRelative(2.34f, 2.34f, 0f, false, false, -3.32f, -1.915f)
                    arcToRelative(2.34f, 2.34f, 0f, false, true, -2.33f, -4.033f)
                    arcToRelative(2.34f, 2.34f, 0f, false, false, 0f, -3.831f)
                    arcTo(2.34f, 2.34f, 0f, false, true, 6.35f, 6.051f)
                    arcToRelative(2.34f, 2.34f, 0f, false, false, 3.319f, -1.915f)
                    moveTo(9f, 12f)
                    arcTo(3f, 3f, 0f, true, true, 15f, 12f)
                    arcTo(3f, 3f, 0f, true, true, 9f, 12f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val SettingsSuggest: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.SettingsSuggest", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(10f, 5f)
                    horizontalLineTo(3f)
                    moveTo(12f, 19f)
                    horizontalLineTo(3f)
                    moveTo(14f, 3f)
                    verticalLineToRelative(4f)
                    moveTo(16f, 17f)
                    verticalLineToRelative(4f)
                    moveTo(21f, 12f)
                    horizontalLineToRelative(-9f)
                    moveTo(21f, 19f)
                    horizontalLineToRelative(-5f)
                    moveTo(21f, 5f)
                    horizontalLineToRelative(-7f)
                    moveTo(8f, 10f)
                    verticalLineToRelative(4f)
                    moveTo(8f, 12f)
                    horizontalLineTo(3f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Share: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Share", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(15f, 5f)
                    arcTo(3f, 3f, 0f, true, true, 21f, 5f)
                    arcTo(3f, 3f, 0f, true, true, 15f, 5f)
                    close()
                    moveTo(3f, 12f)
                    arcTo(3f, 3f, 0f, true, true, 9f, 12f)
                    arcTo(3f, 3f, 0f, true, true, 3f, 12f)
                    close()
                    moveTo(15f, 19f)
                    arcTo(3f, 3f, 0f, true, true, 21f, 19f)
                    arcTo(3f, 3f, 0f, true, true, 15f, 19f)
                    close()
                    moveTo(8.59f, 13.51f)
                    lineTo(15.42f, 17.49f)
                    moveTo(15.41f, 6.51f)
                    lineTo(8.59f, 10.49f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val SignalCellular4Bar: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.SignalCellular4Bar", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(2f, 20f)
                    horizontalLineToRelative(0.01f)
                    moveTo(7f, 20f)
                    verticalLineToRelative(-4f)
                    moveTo(12f, 20f)
                    verticalLineToRelative(-8f)
                    moveTo(17f, 20f)
                    verticalLineTo(8f)
                    moveTo(22f, 4f)
                    verticalLineToRelative(16f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val SignalCellularConnectedNoInternet4Bar: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.SignalCellularConnectedNoInternet4Bar", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(2f, 20f)
                    horizontalLineToRelative(0.01f)
                    moveTo(7f, 20f)
                    verticalLineToRelative(-4f)
                    moveTo(12f, 20f)
                    verticalLineToRelative(-8f)
                    moveTo(17f, 20f)
                    verticalLineTo(8f)
                    moveTo(22f, 4f)
                    verticalLineToRelative(16f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val SignalWifi4Bar: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.SignalWifi4Bar", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(12f, 20f)
                    horizontalLineToRelative(0.01f)
                    moveTo(2f, 8.82f)
                    arcToRelative(15f, 15f, 0f, false, true, 20f, 0f)
                    moveTo(5f, 12.859f)
                    arcToRelative(10f, 10f, 0f, false, true, 14f, 0f)
                    moveTo(8.5f, 16.429f)
                    arcToRelative(5f, 5f, 0f, false, true, 7f, 0f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Sliders: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Sliders", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(10f, 5f)
                    horizontalLineTo(3f)
                    moveTo(12f, 19f)
                    horizontalLineTo(3f)
                    moveTo(14f, 3f)
                    verticalLineToRelative(4f)
                    moveTo(16f, 17f)
                    verticalLineToRelative(4f)
                    moveTo(21f, 12f)
                    horizontalLineToRelative(-9f)
                    moveTo(21f, 19f)
                    horizontalLineToRelative(-5f)
                    moveTo(21f, 5f)
                    horizontalLineToRelative(-7f)
                    moveTo(8f, 10f)
                    verticalLineToRelative(4f)
                    moveTo(8f, 12f)
                    horizontalLineTo(3f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val SnippetFolder: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.SnippetFolder", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(10f, 10.5f)
                    lineTo(8f, 13f)
                    lineToRelative(2f, 2.5f)
                    moveToRelative(14f, 10.5f)
                    lineToRelative(2f, 2.5f)
                    lineToRelative(-2f, 2.5f)
                    moveTo(20f, 20f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
                    verticalLineTo(8f)
                    arcToRelative(2f, 2f, 0f, false, false, -2f, -2f)
                    horizontalLineToRelative(-7.9f)
                    arcToRelative(2f, 2f, 0f, false, true, -1.69f, -0.9f)
                    lineTo(9.6f, 3.9f)
                    arcTo(2f, 2f, 0f, false, false, 7.93f, 3f)
                    horizontalLineTo(4f)
                    arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
                    verticalLineToRelative(13f)
                    arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Sort: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Sort", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f, autoMirror = true)
            .addPath(
                pathData = PathData {
                    moveToRelative(3f, 16f)
                    lineToRelative(4f, 4f)
                    lineToRelative(4f, -4f)
                    moveTo(7f, 20f)
                    verticalLineTo(4f)
                    moveTo(11f, 4f)
                    horizontalLineToRelative(10f)
                    moveTo(11f, 8f)
                    horizontalLineToRelative(7f)
                    moveTo(11f, 12f)
                    horizontalLineToRelative(4f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Sparkles: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Sparkles", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(11.017f, 2.814f)
                    arcToRelative(1f, 1f, 0f, false, true, 1.966f, 0f)
                    lineToRelative(1.051f, 5.558f)
                    arcToRelative(2f, 2f, 0f, false, false, 1.594f, 1.594f)
                    lineToRelative(5.558f, 1.051f)
                    arcToRelative(1f, 1f, 0f, false, true, 0f, 1.966f)
                    lineToRelative(-5.558f, 1.051f)
                    arcToRelative(2f, 2f, 0f, false, false, -1.594f, 1.594f)
                    lineToRelative(-1.051f, 5.558f)
                    arcToRelative(1f, 1f, 0f, false, true, -1.966f, 0f)
                    lineToRelative(-1.051f, -5.558f)
                    arcToRelative(2f, 2f, 0f, false, false, -1.594f, -1.594f)
                    lineToRelative(-5.558f, -1.051f)
                    arcToRelative(1f, 1f, 0f, false, true, 0f, -1.966f)
                    lineToRelative(5.558f, -1.051f)
                    arcToRelative(2f, 2f, 0f, false, false, 1.594f, -1.594f)
                    close()
                    moveTo(20f, 2f)
                    verticalLineToRelative(4f)
                    moveTo(22f, 4f)
                    horizontalLineToRelative(-4f)
                    moveTo(2f, 20f)
                    arcTo(2f, 2f, 0f, true, true, 6f, 20f)
                    arcTo(2f, 2f, 0f, true, true, 2f, 20f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val SpatialAudioOff: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.SpatialAudioOff", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(11f, 4.702f)
                    arcToRelative(0.7f, 0.7f, 0f, false, false, -1.203f, -0.498f)
                    lineTo(6.413f, 7.587f)
                    arcTo(1.4f, 1.4f, 0f, false, true, 5.416f, 8f)
                    horizontalLineTo(3f)
                    arcToRelative(1f, 1f, 0f, false, false, -1f, 1f)
                    verticalLineToRelative(6f)
                    arcToRelative(1f, 1f, 0f, false, false, 1f, 1f)
                    horizontalLineToRelative(2.416f)
                    arcToRelative(1.4f, 1.4f, 0f, false, true, 0.997f, 0.413f)
                    lineToRelative(3.383f, 3.384f)
                    arcTo(0.7f, 0.7f, 0f, false, false, 11f, 19.298f)
                    close()
                    moveToRelative(16.5f, 14.5f)
                    lineToRelative(5f, -5f)
                    moveToRelative(16.5f, 9.5f)
                    lineToRelative(5f, 5f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Speed: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Speed", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveToRelative(12f, 14f)
                    lineToRelative(4f, -4f)
                    moveTo(3.34f, 19f)
                    arcToRelative(10f, 10f, 0f, true, true, 17.32f, 0f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Spellcheck: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Spellcheck", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveToRelative(20f, 15f)
                    lineToRelative(-5.5f, 5.5f)
                    lineTo(12f, 18f)
                    moveToRelative(4f, 16f)
                    lineToRelative(6f, -12f)
                    lineToRelative(5.115f, 10.23f)
                    moveTo(6f, 12f)
                    horizontalLineToRelative(8f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Subscriptions: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Subscriptions", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(5f, 3f)
                    lineTo(19f, 3f)
                    arcTo(2f, 2f, 0f, false, true, 21f, 5f)
                    lineTo(21f, 19f)
                    arcTo(2f, 2f, 0f, false, true, 19f, 21f)
                    lineTo(5f, 21f)
                    arcTo(2f, 2f, 0f, false, true, 3f, 19f)
                    lineTo(3f, 5f)
                    arcTo(2f, 2f, 0f, false, true, 5f, 3f)
                    close()
                    moveTo(9f, 9.003f)
                    arcToRelative(1f, 1f, 0f, false, true, 1.517f, -0.859f)
                    lineToRelative(4.997f, 2.997f)
                    arcToRelative(1f, 1f, 0f, false, true, 0f, 1.718f)
                    lineToRelative(-4.997f, 2.997f)
                    arcTo(1f, 1f, 0f, false, true, 9f, 14.996f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Subtitles: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Subtitles", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(5f, 5f)
                    lineTo(19f, 5f)
                    arcTo(2f, 2f, 0f, false, true, 21f, 7f)
                    lineTo(21f, 17f)
                    arcTo(2f, 2f, 0f, false, true, 19f, 19f)
                    lineTo(5f, 19f)
                    arcTo(2f, 2f, 0f, false, true, 3f, 17f)
                    lineTo(3f, 7f)
                    arcTo(2f, 2f, 0f, false, true, 5f, 5f)
                    close()
                    moveTo(7f, 15f)
                    horizontalLineToRelative(4f)
                    moveToRelative(4f, 0f)
                    horizontalLineToRelative(2f)
                    moveTo(7f, 11f)
                    horizontalLineToRelative(2f)
                    moveToRelative(4f, 0f)
                    horizontalLineToRelative(4f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Sync: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Sync", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(3f, 12f)
                    arcToRelative(9f, 9f, 0f, false, true, 9f, -9f)
                    arcToRelative(9.75f, 9.75f, 0f, false, true, 6.74f, 2.74f)
                    lineTo(21f, 8f)
                    moveTo(21f, 3f)
                    verticalLineToRelative(5f)
                    horizontalLineToRelative(-5f)
                    moveTo(21f, 12f)
                    arcToRelative(9f, 9f, 0f, false, true, -9f, 9f)
                    arcToRelative(9.75f, 9.75f, 0f, false, true, -6.74f, -2.74f)
                    lineTo(3f, 16f)
                    moveTo(8f, 16f)
                    horizontalLineTo(3f)
                    verticalLineToRelative(5f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val SyncAlt: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.SyncAlt", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveToRelative(16f, 3f)
                    lineToRelative(4f, 4f)
                    lineToRelative(-4f, 4f)
                    moveTo(20f, 7f)
                    horizontalLineTo(4f)
                    moveToRelative(8f, 21f)
                    lineToRelative(-4f, -4f)
                    lineToRelative(4f, -4f)
                    moveTo(4f, 17f)
                    horizontalLineToRelative(16f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val TabUnselected: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.TabUnselected", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(5f, 3f)
                    arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
                    moveTo(19f, 3f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                    moveTo(21f, 19f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    moveTo(5f, 21f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    moveTo(9f, 3f)
                    horizontalLineToRelative(1f)
                    moveTo(9f, 21f)
                    horizontalLineToRelative(1f)
                    moveTo(14f, 3f)
                    horizontalLineToRelative(1f)
                    moveTo(14f, 21f)
                    horizontalLineToRelative(1f)
                    moveTo(3f, 9f)
                    verticalLineToRelative(1f)
                    moveTo(21f, 9f)
                    verticalLineToRelative(1f)
                    moveTo(3f, 14f)
                    verticalLineToRelative(1f)
                    moveTo(21f, 14f)
                    verticalLineToRelative(1f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Star: ImageVector by lazy { starIcon("Downit.Star", filled = false) }

    val StarFilled: ImageVector by lazy { starIcon("Downit.StarFilled", filled = true) }

    private fun starIcon(name: String, filled: Boolean): ImageVector =
        ImageVector.Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(12f, 2.8f)
                    lineTo(14.9f, 8.7f)
                    lineTo(21.4f, 9.6f)
                    lineTo(16.7f, 14.2f)
                    lineTo(17.8f, 20.7f)
                    lineTo(12f, 17.6f)
                    lineTo(6.2f, 20.7f)
                    lineTo(7.3f, 14.2f)
                    lineTo(2.6f, 9.6f)
                    lineTo(9.1f, 8.7f)
                    close()
                },
                fill = if (filled) SolidColor(Color.Black) else SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()

    val Terminal: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Terminal", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveToRelative(7f, 11f)
                    lineToRelative(2f, -2f)
                    lineToRelative(-2f, -2f)
                    moveTo(11f, 13f)
                    horizontalLineToRelative(4f)
                    moveTo(5f, 3f)
                    lineTo(19f, 3f)
                    arcTo(2f, 2f, 0f, false, true, 21f, 5f)
                    lineTo(21f, 19f)
                    arcTo(2f, 2f, 0f, false, true, 19f, 21f)
                    lineTo(5f, 21f)
                    arcTo(2f, 2f, 0f, false, true, 3f, 19f)
                    lineTo(3f, 5f)
                    arcTo(2f, 2f, 0f, false, true, 5f, 3f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val TextSnippet: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.TextSnippet", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f, autoMirror = true)
            .addPath(
                pathData = PathData {
                    moveTo(6f, 22f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    verticalLineTo(4f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                    horizontalLineToRelative(8f)
                    arcToRelative(2.4f, 2.4f, 0f, false, true, 1.704f, 0.706f)
                    lineToRelative(3.588f, 3.588f)
                    arcTo(2.4f, 2.4f, 0f, false, true, 20f, 8f)
                    verticalLineToRelative(12f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    close()
                    moveTo(14f, 2f)
                    verticalLineToRelative(5f)
                    arcToRelative(1f, 1f, 0f, false, false, 1f, 1f)
                    horizontalLineToRelative(5f)
                    moveTo(10f, 9f)
                    horizontalLineTo(8f)
                    moveTo(16f, 13f)
                    horizontalLineTo(8f)
                    moveTo(16f, 17f)
                    horizontalLineTo(8f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val TipsAndUpdates: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.TipsAndUpdates", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(15f, 14f)
                    curveToRelative(0.2f, -1f, 0.7f, -1.7f, 1.5f, -2.5f)
                    curveToRelative(1f, -0.9f, 1.5f, -2.2f, 1.5f, -3.5f)
                    arcTo(6f, 6f, 0f, false, false, 6f, 8f)
                    curveToRelative(0f, 1f, 0.2f, 2.2f, 1.5f, 3.5f)
                    curveToRelative(0.7f, 0.7f, 1.3f, 1.5f, 1.5f, 2.5f)
                    moveTo(9f, 18f)
                    horizontalLineToRelative(6f)
                    moveTo(10f, 22f)
                    horizontalLineToRelative(4f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val ToggleOn: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.ToggleOn", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(12f, 12f)
                    arcTo(3f, 3f, 0f, true, true, 18f, 12f)
                    arcTo(3f, 3f, 0f, true, true, 12f, 12f)
                    close()
                    moveTo(9f, 5f)
                    lineTo(15f, 5f)
                    arcTo(7f, 7f, 0f, false, true, 22f, 12f)
                    lineTo(22f, 12f)
                    arcTo(7f, 7f, 0f, false, true, 15f, 19f)
                    lineTo(9f, 19f)
                    arcTo(7f, 7f, 0f, false, true, 2f, 12f)
                    lineTo(2f, 12f)
                    arcTo(7f, 7f, 0f, false, true, 9f, 5f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Translate: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Translate", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveToRelative(5f, 8f)
                    lineToRelative(6f, 6f)
                    moveToRelative(4f, 14f)
                    lineToRelative(6f, -6f)
                    lineToRelative(2f, -3f)
                    moveTo(2f, 5f)
                    horizontalLineToRelative(12f)
                    moveTo(7f, 2f)
                    horizontalLineToRelative(1f)
                    moveToRelative(22f, 22f)
                    lineToRelative(-5f, -10f)
                    lineToRelative(-5f, 10f)
                    moveTo(14f, 18f)
                    horizontalLineToRelative(6f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Trash: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Trash", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(10f, 11f)
                    verticalLineToRelative(6f)
                    moveTo(14f, 11f)
                    verticalLineToRelative(6f)
                    moveTo(19f, 6f)
                    verticalLineToRelative(14f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    horizontalLineTo(7f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    verticalLineTo(6f)
                    moveTo(3f, 6f)
                    horizontalLineToRelative(18f)
                    moveTo(8f, 6f)
                    verticalLineTo(4f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                    horizontalLineToRelative(4f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
                    verticalLineToRelative(2f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val UnfoldMore: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.UnfoldMore", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveToRelative(7f, 15f)
                    lineToRelative(5f, 5f)
                    lineToRelative(5f, -5f)
                    moveToRelative(7f, 9f)
                    lineToRelative(5f, -5f)
                    lineToRelative(5f, 5f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Update: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Update", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(21f, 12f)
                    arcToRelative(9f, 9f, 0f, false, false, -9f, -9f)
                    arcToRelative(9.75f, 9.75f, 0f, false, false, -6.74f, 2.74f)
                    lineTo(3f, 8f)
                    moveTo(3f, 3f)
                    verticalLineToRelative(5f)
                    horizontalLineToRelative(5f)
                    moveTo(3f, 12f)
                    arcToRelative(9f, 9f, 0f, false, false, 9f, 9f)
                    arcToRelative(9.75f, 9.75f, 0f, false, false, 6.74f, -2.74f)
                    lineTo(21f, 16f)
                    moveTo(16f, 16f)
                    horizontalLineToRelative(5f)
                    verticalLineToRelative(5f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val UpdateDisabled: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.UpdateDisabled", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveToRelative(21f, 8f)
                    lineToRelative(-2.26f, -2.26f)
                    arcTo(9.75f, 9.75f, 0f, false, false, 12f, 3f)
                    curveToRelative(-1f, 0f, -1.97f, 0.16f, -2.87f, 0.47f)
                    moveTo(8f, 16f)
                    horizontalLineTo(3f)
                    verticalLineToRelative(5f)
                    moveTo(3f, 12f)
                    curveToRelative(0f, -2.49f, 1f, -4.74f, 2.64f, -6.36f)
                    moveToRelative(3f, 16f)
                    lineToRelative(2.26f, 2.26f)
                    arcTo(9.75f, 9.75f, 0f, false, false, 12f, 21f)
                    curveToRelative(2.49f, 0f, 4.74f, -1f, 6.36f, -2.64f)
                    moveTo(21f, 12f)
                    curveToRelative(0f, 1f, -0.16f, 1.97f, -0.47f, 2.87f)
                    moveTo(21f, 3f)
                    verticalLineToRelative(5f)
                    horizontalLineToRelative(-5f)
                    moveTo(22f, 22f)
                    lineTo(2f, 2f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val VerticalSplit: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.VerticalSplit", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(5f, 3f)
                    lineTo(19f, 3f)
                    arcTo(2f, 2f, 0f, false, true, 21f, 5f)
                    lineTo(21f, 19f)
                    arcTo(2f, 2f, 0f, false, true, 19f, 21f)
                    lineTo(5f, 21f)
                    arcTo(2f, 2f, 0f, false, true, 3f, 19f)
                    lineTo(3f, 5f)
                    arcTo(2f, 2f, 0f, false, true, 5f, 3f)
                    close()
                    moveTo(12f, 3f)
                    verticalLineToRelative(18f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Vibrate: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Vibrate", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveToRelative(2f, 8f)
                    lineToRelative(2f, 2f)
                    lineToRelative(-2f, 2f)
                    lineToRelative(2f, 2f)
                    lineToRelative(-2f, 2f)
                    moveToRelative(22f, 8f)
                    lineToRelative(-2f, 2f)
                    lineToRelative(2f, 2f)
                    lineToRelative(-2f, 2f)
                    lineToRelative(2f, 2f)
                    moveTo(10f, 5f)
                    lineTo(14f, 5f)
                    arcTo(2f, 2f, 0f, false, true, 16f, 7f)
                    lineTo(16f, 17f)
                    arcTo(2f, 2f, 0f, false, true, 14f, 19f)
                    lineTo(10f, 19f)
                    arcTo(2f, 2f, 0f, false, true, 8f, 17f)
                    lineTo(8f, 7f)
                    arcTo(2f, 2f, 0f, false, true, 10f, 5f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val VideoFile: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.VideoFile", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(6f, 22f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
                    verticalLineTo(4f)
                    arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
                    horizontalLineToRelative(8f)
                    arcToRelative(2.4f, 2.4f, 0f, false, true, 1.704f, 0.706f)
                    lineToRelative(3.588f, 3.588f)
                    arcTo(2.4f, 2.4f, 0f, false, true, 20f, 8f)
                    verticalLineToRelative(12f)
                    arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
                    close()
                    moveTo(14f, 2f)
                    verticalLineToRelative(5f)
                    arcToRelative(1f, 1f, 0f, false, false, 1f, 1f)
                    horizontalLineToRelative(5f)
                    moveTo(15.033f, 13.44f)
                    arcToRelative(0.647f, 0.647f, 0f, false, true, 0f, 1.12f)
                    lineToRelative(-4.065f, 2.352f)
                    arcToRelative(0.645f, 0.645f, 0f, false, true, -0.968f, -0.56f)
                    verticalLineToRelative(-4.704f)
                    arcToRelative(0.645f, 0.645f, 0f, false, true, 0.967f, -0.56f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val VideoLibrary: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.VideoLibrary", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(4f, 3f)
                    lineTo(10f, 3f)
                    arcTo(1f, 1f, 0f, false, true, 11f, 4f)
                    lineTo(11f, 20f)
                    arcTo(1f, 1f, 0f, false, true, 10f, 21f)
                    lineTo(4f, 21f)
                    arcTo(1f, 1f, 0f, false, true, 3f, 20f)
                    lineTo(3f, 4f)
                    arcTo(1f, 1f, 0f, false, true, 4f, 3f)
                    close()
                    moveTo(7f, 3f)
                    verticalLineToRelative(18f)
                    moveTo(20.4f, 18.9f)
                    curveToRelative(0.2f, 0.5f, -0.1f, 1.1f, -0.6f, 1.3f)
                    lineToRelative(-1.9f, 0.7f)
                    curveToRelative(-0.5f, 0.2f, -1.1f, -0.1f, -1.3f, -0.6f)
                    lineTo(11.1f, 5.1f)
                    curveToRelative(-0.2f, -0.5f, 0.1f, -1.1f, 0.6f, -1.3f)
                    lineToRelative(1.9f, -0.7f)
                    curveToRelative(0.5f, -0.2f, 1.1f, 0.1f, 1.3f, 0.6f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val VideoSettings: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.VideoSettings", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(10f, 5f)
                    horizontalLineTo(3f)
                    moveTo(12f, 19f)
                    horizontalLineTo(3f)
                    moveTo(14f, 3f)
                    verticalLineToRelative(4f)
                    moveTo(16f, 17f)
                    verticalLineToRelative(4f)
                    moveTo(21f, 12f)
                    horizontalLineToRelative(-9f)
                    moveTo(21f, 19f)
                    horizontalLineToRelative(-5f)
                    moveTo(21f, 5f)
                    horizontalLineToRelative(-7f)
                    moveTo(8f, 10f)
                    verticalLineToRelative(4f)
                    moveTo(8f, 12f)
                    horizontalLineTo(3f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Videocam: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Videocam", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveToRelative(16f, 13f)
                    lineToRelative(5.223f, 3.482f)
                    arcToRelative(0.5f, 0.5f, 0f, false, false, 0.777f, -0.416f)
                    verticalLineTo(7.87f)
                    arcToRelative(0.5f, 0.5f, 0f, false, false, -0.752f, -0.432f)
                    lineTo(16f, 10.5f)
                    moveTo(4f, 6f)
                    lineTo(14f, 6f)
                    arcTo(2f, 2f, 0f, false, true, 16f, 8f)
                    lineTo(16f, 16f)
                    arcTo(2f, 2f, 0f, false, true, 14f, 18f)
                    lineTo(4f, 18f)
                    arcTo(2f, 2f, 0f, false, true, 2f, 16f)
                    lineTo(2f, 8f)
                    arcTo(2f, 2f, 0f, false, true, 4f, 6f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val ViewComfy: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.ViewComfy", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(4f, 3f)
                    lineTo(9f, 3f)
                    arcTo(1f, 1f, 0f, false, true, 10f, 4f)
                    lineTo(10f, 9f)
                    arcTo(1f, 1f, 0f, false, true, 9f, 10f)
                    lineTo(4f, 10f)
                    arcTo(1f, 1f, 0f, false, true, 3f, 9f)
                    lineTo(3f, 4f)
                    arcTo(1f, 1f, 0f, false, true, 4f, 3f)
                    close()
                    moveTo(15f, 3f)
                    lineTo(20f, 3f)
                    arcTo(1f, 1f, 0f, false, true, 21f, 4f)
                    lineTo(21f, 9f)
                    arcTo(1f, 1f, 0f, false, true, 20f, 10f)
                    lineTo(15f, 10f)
                    arcTo(1f, 1f, 0f, false, true, 14f, 9f)
                    lineTo(14f, 4f)
                    arcTo(1f, 1f, 0f, false, true, 15f, 3f)
                    close()
                    moveTo(15f, 14f)
                    lineTo(20f, 14f)
                    arcTo(1f, 1f, 0f, false, true, 21f, 15f)
                    lineTo(21f, 20f)
                    arcTo(1f, 1f, 0f, false, true, 20f, 21f)
                    lineTo(15f, 21f)
                    arcTo(1f, 1f, 0f, false, true, 14f, 20f)
                    lineTo(14f, 15f)
                    arcTo(1f, 1f, 0f, false, true, 15f, 14f)
                    close()
                    moveTo(4f, 14f)
                    lineTo(9f, 14f)
                    arcTo(1f, 1f, 0f, false, true, 10f, 15f)
                    lineTo(10f, 20f)
                    arcTo(1f, 1f, 0f, false, true, 9f, 21f)
                    lineTo(4f, 21f)
                    arcTo(1f, 1f, 0f, false, true, 3f, 20f)
                    lineTo(3f, 15f)
                    arcTo(1f, 1f, 0f, false, true, 4f, 14f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Visibility: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Visibility", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(2.062f, 12.348f)
                    arcToRelative(1f, 1f, 0f, false, true, 0f, -0.696f)
                    arcToRelative(10.75f, 10.75f, 0f, false, true, 19.876f, 0f)
                    arcToRelative(1f, 1f, 0f, false, true, 0f, 0.696f)
                    arcToRelative(10.75f, 10.75f, 0f, false, true, -19.876f, 0f)
                    moveTo(9f, 12f)
                    arcTo(3f, 3f, 0f, true, true, 15f, 12f)
                    arcTo(3f, 3f, 0f, true, true, 9f, 12f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val VisibilityOff: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.VisibilityOff", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(10.733f, 5.076f)
                    arcToRelative(10.744f, 10.744f, 0f, false, true, 11.205f, 6.575f)
                    arcToRelative(1f, 1f, 0f, false, true, 0f, 0.696f)
                    arcToRelative(10.8f, 10.8f, 0f, false, true, -1.444f, 2.49f)
                    moveTo(14.084f, 14.158f)
                    arcToRelative(3f, 3f, 0f, false, true, -4.242f, -4.242f)
                    moveTo(17.479f, 17.499f)
                    arcToRelative(10.75f, 10.75f, 0f, false, true, -15.417f, -5.151f)
                    arcToRelative(1f, 1f, 0f, false, true, 0f, -0.696f)
                    arcToRelative(10.75f, 10.75f, 0f, false, true, 4.446f, -5.143f)
                    moveToRelative(2f, 2f)
                    lineToRelative(20f, 20f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val VolunteerActivism: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.VolunteerActivism", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(19.414f, 14.414f)
                    curveTo(21f, 12.828f, 22f, 11.5f, 22f, 9.5f)
                    arcToRelative(5.5f, 5.5f, 0f, false, false, -9.591f, -3.676f)
                    arcToRelative(0.6f, 0.6f, 0f, false, true, -0.818f, 0.001f)
                    arcTo(5.5f, 5.5f, 0f, false, false, 2f, 9.5f)
                    curveToRelative(0f, 2.3f, 1.5f, 4f, 3f, 5.5f)
                    lineToRelative(5.535f, 5.362f)
                    arcToRelative(2f, 2f, 0f, false, false, 2.879f, 0.052f)
                    arcToRelative(2.12f, 2.12f, 0f, false, false, -0.004f, -3f)
                    arcToRelative(2.124f, 2.124f, 0f, true, false, 3f, -3f)
                    arcToRelative(2.124f, 2.124f, 0f, false, false, 3.004f, 0f)
                    arcToRelative(2f, 2f, 0f, false, false, 0f, -2.828f)
                    lineToRelative(-1.881f, -1.882f)
                    arcToRelative(2.41f, 2.41f, 0f, false, false, -3.409f, 0f)
                    lineToRelative(-1.71f, 1.71f)
                    arcToRelative(2f, 2f, 0f, false, true, -2.828f, 0f)
                    arcToRelative(2f, 2f, 0f, false, true, 0f, -2.828f)
                    lineToRelative(2.823f, -2.762f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val VpnKey: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.VpnKey", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(2.586f, 17.414f)
                    arcTo(2f, 2f, 0f, false, false, 2f, 18.828f)
                    verticalLineTo(21f)
                    arcToRelative(1f, 1f, 0f, false, false, 1f, 1f)
                    horizontalLineToRelative(3f)
                    arcToRelative(1f, 1f, 0f, false, false, 1f, -1f)
                    verticalLineToRelative(-1f)
                    arcToRelative(1f, 1f, 0f, false, true, 1f, -1f)
                    horizontalLineToRelative(1f)
                    arcToRelative(1f, 1f, 0f, false, false, 1f, -1f)
                    verticalLineToRelative(-1f)
                    arcToRelative(1f, 1f, 0f, false, true, 1f, -1f)
                    horizontalLineToRelative(0.172f)
                    arcToRelative(2f, 2f, 0f, false, false, 1.414f, -0.586f)
                    lineToRelative(0.814f, -0.814f)
                    arcToRelative(6.5f, 6.5f, 0f, true, false, -4f, -4f)
                    close()
                    moveTo(16f, 7.5f)
                    arcTo(0.5f, 0.5f, 0f, true, true, 17f, 7.5f)
                    arcTo(0.5f, 0.5f, 0f, true, true, 16f, 7.5f)
                    close()
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val Wifi: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Wifi", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(12f, 20f)
                    horizontalLineToRelative(0.01f)
                    moveTo(2f, 8.82f)
                    arcToRelative(15f, 15f, 0f, false, true, 20f, 0f)
                    moveTo(5f, 12.859f)
                    arcToRelative(10f, 10f, 0f, false, true, 14f, 0f)
                    moveTo(8.5f, 16.429f)
                    arcToRelative(5f, 5f, 0f, false, true, 7f, 0f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }

    val X: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.X", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(18f, 6f)
                    lineTo(6f, 18f)
                    moveToRelative(6f, 6f)
                    lineToRelative(12f, 12f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }


    /** The Downit mark: a play triangle pointing down over a tray line (108 grid). */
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

    /** Phone with two side ticks: haptic feedback. */
    val Vibration: ImageVector by lazy {
        ImageVector.Builder(name = "Downit.Vibration", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(
                pathData = PathData {
                    moveTo(9f, 4f)
                    horizontalLineToRelative(6f)
                    arcToRelative(1f, 1f, 0f, false, true, 1f, 1f)
                    verticalLineToRelative(14f)
                    arcToRelative(1f, 1f, 0f, false, true, -1f, 1f)
                    horizontalLineTo(9f)
                    arcToRelative(1f, 1f, 0f, false, true, -1f, -1f)
                    verticalLineTo(5f)
                    arcToRelative(1f, 1f, 0f, false, true, 1f, -1f)
                    close()
                    moveTo(4.5f, 9f)
                    verticalLineToRelative(6f)
                    moveTo(19.5f, 9f)
                    verticalLineToRelative(6f)
                },
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
            .build()
    }
}
