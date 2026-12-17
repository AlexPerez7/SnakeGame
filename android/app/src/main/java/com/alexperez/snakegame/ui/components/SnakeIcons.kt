package com.alexperez.snakegame.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object SnakeIcons {
    val Pause: ImageVector by lazy {
        ImageVector.Builder(
            name = "Pause",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(6f, 5f)
                horizontalLineTo(10f)
                verticalLineTo(19f)
                horizontalLineTo(6f)
                close()
                moveTo(14f, 5f)
                horizontalLineTo(18f)
                verticalLineTo(19f)
                horizontalLineTo(14f)
                close()
            }
        }.build()
    }

    val Trophy: ImageVector by lazy {
        ImageVector.Builder(
            name = "Trophy",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(19f, 5f)
                horizontalLineTo(17f)
                verticalLineTo(3f)
                horizontalLineTo(7f)
                verticalLineTo(5f)
                horizontalLineTo(5f)
                curveTo(3.9f, 5f, 3f, 5.9f, 3f, 7f)
                verticalLineTo(8f)
                curveTo(3f, 10.55f, 4.92f, 12.63f, 7.39f, 12.94f)
                curveTo(8.02f, 14.44f, 9.37f, 15.57f, 11f, 15.9f)
                verticalLineTo(19f)
                horizontalLineTo(7f)
                verticalLineTo(21f)
                horizontalLineTo(17f)
                verticalLineTo(19f)
                horizontalLineTo(13f)
                verticalLineTo(15.9f)
                curveTo(14.63f, 15.57f, 15.98f, 14.44f, 16.61f, 12.94f)
                curveTo(19.08f, 12.63f, 21f, 10.55f, 21f, 8f)
                verticalLineTo(7f)
                curveTo(21f, 5.9f, 20.1f, 5f, 19f, 5f)
                close()
                moveTo(5f, 8f)
                verticalLineTo(7f)
                horizontalLineTo(7f)
                verticalLineTo(10.82f)
                curveTo(5.84f, 10.4f, 5f, 9.3f, 5f, 8f)
                close()
                moveTo(19f, 8f)
                curveTo(19f, 9.3f, 18.16f, 10.4f, 17f, 10.82f)
                verticalLineTo(7f)
                horizontalLineTo(19f)
                verticalLineTo(8f)
                close()
            }
        }.build()
    }

    val Speed: ImageVector by lazy {
        ImageVector.Builder(
            name = "Speed",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(13f, 2f)
                lineTo(4f, 14f)
                horizontalLineTo(11f)
                lineTo(10f, 22f)
                lineTo(20f, 10f)
                horizontalLineTo(13f)
                close()
            }
        }.build()
    }

    val InfiniteWalls: ImageVector by lazy {
        ImageVector.Builder(
            name = "InfiniteWalls",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(18.6f, 6.62f)
                curveTo(17.16f, 6.62f, 15.8f, 7.18f, 14.83f, 8.15f)
                lineTo(7.8f, 14.39f)
                curveTo(7.16f, 15.03f, 6.31f, 15.38f, 5.4f, 15.38f)
                curveTo(3.53f, 15.38f, 2f, 13.87f, 2f, 12f)
                curveTo(2f, 10.13f, 3.53f, 8.62f, 5.4f, 8.62f)
                curveTo(6.31f, 8.62f, 7.16f, 8.97f, 7.84f, 9.65f)
                lineTo(8.97f, 10.65f)
                lineTo(10.5f, 9.31f)
                lineTo(9.22f, 8.2f)
                curveTo(8.2f, 7.18f, 6.84f, 6.62f, 5.4f, 6.62f)
                curveTo(2.42f, 6.62f, 0f, 9.04f, 0f, 12f)
                curveTo(0f, 14.96f, 2.42f, 17.38f, 5.4f, 17.38f)
                curveTo(6.84f, 17.38f, 8.2f, 16.82f, 9.17f, 15.85f)
                lineTo(16.2f, 9.61f)
                curveTo(16.84f, 8.97f, 17.69f, 8.62f, 18.6f, 8.62f)
                curveTo(20.47f, 8.62f, 22f, 10.13f, 22f, 12f)
                curveTo(22f, 13.87f, 20.47f, 15.38f, 18.6f, 15.38f)
                curveTo(17.7f, 15.38f, 16.84f, 15.03f, 16.16f, 14.35f)
                lineTo(15.04f, 13.35f)
                lineTo(13.5f, 14.69f)
                lineTo(14.78f, 15.8f)
                curveTo(15.8f, 16.82f, 17.16f, 17.38f, 18.6f, 17.38f)
                curveTo(21.58f, 17.38f, 24f, 14.96f, 24f, 12f)
                curveTo(24f, 9.04f, 21.58f, 6.62f, 18.6f, 6.62f)
                close()
            }
        }.build()
    }

    val SolidWalls: ImageVector by lazy {
        ImageVector.Builder(
            name = "SolidWalls",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(3f, 3f)
                verticalLineTo(21f)
                horizontalLineTo(21f)
                verticalLineTo(3f)
                horizontalLineTo(3f)
                close()
                moveTo(19f, 19f)
                horizontalLineTo(5f)
                verticalLineTo(5f)
                horizontalLineTo(19f)
                verticalLineTo(19f)
                close()
            }
        }.build()
    }

    val Labyrinth: ImageVector by lazy {
        ImageVector.Builder(
            name = "Labyrinth",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(3f, 3f)
                horizontalLineTo(10f)
                verticalLineTo(10f)
                horizontalLineTo(3f)
                close()
                moveTo(14f, 3f)
                horizontalLineTo(21f)
                verticalLineTo(10f)
                horizontalLineTo(14f)
                close()
                moveTo(3f, 14f)
                horizontalLineTo(10f)
                verticalLineTo(21f)
                horizontalLineTo(3f)
                close()
                moveTo(14f, 14f)
                horizontalLineTo(21f)
                verticalLineTo(21f)
                horizontalLineTo(14f)
                close()
            }
        }.build()
    }

    val Gamepad: ImageVector by lazy {
        ImageVector.Builder(
            name = "Gamepad",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(15f, 7.5f)
                verticalLineTo(2f)
                horizontalLineTo(9f)
                verticalLineTo(7.5f)
                lineTo(12f, 10.5f)
                close()
                moveTo(7.5f, 9f)
                horizontalLineTo(2f)
                verticalLineTo(15f)
                horizontalLineTo(7.5f)
                lineTo(10.5f, 12f)
                close()
                moveTo(9f, 16.5f)
                verticalLineTo(22f)
                horizontalLineTo(15f)
                verticalLineTo(16.5f)
                lineTo(12f, 13.5f)
                close()
                moveTo(16.5f, 9f)
                lineTo(13.5f, 12f)
                lineTo(16.5f, 15f)
                horizontalLineTo(22f)
                verticalLineTo(9f)
                close()
            }
        }.build()
    }

    val VolumeOn: ImageVector by lazy {
        ImageVector.Builder(
            name = "VolumeOn",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(3f, 9f)
                verticalLineTo(15f)
                horizontalLineTo(7f)
                lineTo(12f, 20f)
                verticalLineTo(4f)
                lineTo(7f, 9f)
                close()
                moveTo(15f, 8.5f)
                horizontalLineTo(17f)
                verticalLineTo(15.5f)
                horizontalLineTo(15f)
                close()
                moveTo(19f, 6f)
                horizontalLineTo(21f)
                verticalLineTo(18f)
                horizontalLineTo(19f)
                close()
            }
        }.build()
    }

    val VolumeOff: ImageVector by lazy {
        ImageVector.Builder(
            name = "VolumeOff",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(3f, 9f)
                verticalLineTo(15f)
                horizontalLineTo(7f)
                lineTo(12f, 20f)
                verticalLineTo(4f)
                lineTo(7f, 9f)
                close()
                moveTo(15.4f, 8.6f)
                lineTo(14f, 10f)
                lineTo(16.6f, 12.6f)
                lineTo(14f, 15.2f)
                lineTo(15.4f, 16.6f)
                lineTo(18f, 14f)
                lineTo(20.6f, 16.6f)
                lineTo(22f, 15.2f)
                lineTo(19.4f, 12.6f)
                lineTo(22f, 10f)
                lineTo(20.6f, 8.6f)
                lineTo(18f, 11.2f)
                close()
            }
        }.build()
    }
}
