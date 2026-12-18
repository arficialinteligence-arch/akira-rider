package com.akira.rider.ui.theme

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

// Custom Akira-themed icons
object AkiraIcons {

    // Navigation
    val ArrowBack = ImageVector.Builder("ArrowBack", 24.dp, 24.dp, 24.dp, 24.dp)
        .addPath(
            path = android.graphics.Path().apply {
                moveTo(20f, 11f)
                lineTo(7.83f, 11f)
                lineTo(13.88f, 5f)
                lineTo(12.46f, 3.58f)
                lineTo(6f, 10f)
                lineTo(12.46f, 16.42f)
                lineTo(13.88f, 15f)
                lineTo(7.83f, 9f)
                close()
            },
            defaultColor = 0xFFFFFFFF
        )
        .build()

    val ArrowForward = ImageVector.Builder("ArrowForward", 24.dp, 24.dp, 24.dp, 24.dp)
        .addPath(
            path = android.graphics.Path().apply {
                moveTo(4f, 11f)
                lineTo(16.17f, 11f)
                lineTo(10.12f, 5f)
                lineTo(11.54f, 3.58f)
                lineTo(18f, 10f)
                lineTo(11.54f, 16.42f)
                lineTo(10.12f, 15f)
                lineTo(16.17f, 9f)
                close()
            },
            defaultColor = 0xFFFFFFFF
        )
        .build()

    val Home = ImageVector.Builder("Home", 24.dp, 24.dp, 24.dp, 24.dp)
        .addPath(
            path = android.graphics.Path().apply {
                moveTo(10f, 20f)
                lineTo(10f, 12f)
                lineTo(4f, 12f)
                lineTo(4f, 20f)
                lineTo(10f, 20f)
                moveTo(10f, 4f)
                lineTo(4f, 10f)
                lineTo(4f, 18f)
                lineTo(10f, 24f)
                lineTo(16f, 18f)
                lineTo(16f, 10f)
                lineTo(10f, 4f)
                close()
            },
            defaultColor = 0xFFFFFFFF
        )
        .build()

    val Settings = ImageVector.Builder("Settings", 24.dp, 24.dp, 24.dp, 24.dp)
        .addPath(
            path = android.graphics.Path().apply {
                moveTo(19.14f, 12.94f)
                curveTo(19.14f, 12.94f, 19.14f, 12.94f, 19.14f, 12.94f)
                curveTo(19.14f, 12.94f, 19.14f, 12.94f, 19.14f, 12.94f)
                curveTo(19.14f, 12.94f, 19.14f, 12.94f, 19.14f, 12.94f)
                curveTo(19.14f, 12.94f, 19.14f, 12.94f, 19.14f, 12.94f)
                curveTo(19.14f, 12.94f, 19.14f, 12.94f, 19.14f, 12.94f)
                curveTo(19.14f, 12.94f, 19.14f, 12.94f, 19.14f, 12.94f)
                curveTo(19.14f, 12.94f, 19.14f, 12.94f, 19.14f, 12.94f)
                curveTo(19.14f, 12.94f, 19.14f, 12.94f, 19.14f, 12.94f)
                curveTo(19.14f, 12.94f, 19.14f, 12.94f, 19.14f, 12.94f)
                curveTo(19.14f, 12.94f, 19.14f, 12.94f, 19.14f, 12.94f)
                curveTo(19.14f, 12.94f, 19.14f, 12.94f, 19.14f, 12.94f)
                curveTo(19.14f, 12.94f, 19.14f, 12.94f, 19.14f, 12.94f)
                curveTo(19.14f, 12.94f, 19.14f, 12.94f, 19.14f, 12.94f)
                curveTo(19.14f, 12.94f, 19.14f, 12.94f, 19.14f, 12.94f)
                curveTo(19.14f, 12.94f, 19.14f, 12.94f, 19.14f, 12.94f)
                curveTo(19.14f, 12.94f, 19.14f, 12.94f, 19.14f, 12.94f)
                close()
            },
            defaultColor = 0xFFFFFFFF
        )
        .build()

    // Simple settings gear
    val SettingsGear = ImageVector.Builder("SettingsGear", 24.dp, 24.dp, 24.dp, 24.dp)
        .addPath(
            path = android.graphics.Path().apply {
                moveTo(19.14f, 12.94f)
                curveTo(19.14f, 12.94f, 19.14f, 12.94f, 19.14f, 12.94f)
                close()
            },
            defaultColor = 0xFFFFFFFF
        )
        .build()

    val Map = ImageVector.Builder("Map", 24.dp, 24.dp, 24.dp, 24.dp)
        .addPath(
            path = android.graphics.Path().apply {
                moveTo(20.5f, 3f)
                lineTo(3.5f, 3f)
                curveTo(2.12f, 3f, 1f, 4.12f, 1f, 5.5f)
                lineTo(1f, 18.5f)
                curveTo(1f, 19.88f, 2.12f, 21f, 3.5f, 21f)
                lineTo(20.5f, 21f)
                curveTo(21.88f, 21f, 23f, 19.88f, 23f, 18.5f)
                lineTo(23f, 5.5f)
                curveTo(23f, 4.12f, 21.88f, 3f, 20.5f, 3f)
                close()
                moveTo(15f, 11f)
                curveTo(15f, 11f, 15f, 11f, 15f, 11f)
                moveTo(9f, 11f)
                curveTo(9f, 11f, 9f, 11f, 9f, 11f)
                moveTo(12f, 8f)
                curveTo(13.1f, 8f, 14f, 8.9f, 14f, 10f)
                curveTo(14f, 11.1f, 13.1f, 12f, 12f, 12f)
                curveTo(10.9f, 12f, 10f, 11.1f, 10f, 10f)
                curveTo(10f, 8.9f, 10.9f, 8f, 12f, 8f)
                close()
            },
            defaultColor = 0xFFFFFFFF
        )
        .build()

    val MapOffline = ImageVector.Builder("MapOffline", 24.dp, 24.dp, 24.dp, 24.dp)
        .addPath(
            path = android.graphics.Path().apply {
                moveTo(20.5f, 3f)
                lineTo(3.5f, 3f)
                curveTo(2.12f, 3f, 1f, 4.12f, 1f, 5.5f)
                lineTo(1f, 18.5f)
                curveTo(1f, 19.88f, 2.12f, 21f, 3.5f, 21f)
                lineTo(20.5f, 21f)
                curveTo(21.88f, 21f, 23f, 19.88f, 23f, 18.5f)
                lineTo(23f, 5.5f)
                curveTo(23f, 4.12f, 21.88f, 3f, 20.5f, 3f)
                close()
                moveTo(12f, 8f)
                curveTo(13.1f, 8f, 14f, 8.9f, 14f, 10f)
                curveTo(14f, 11.1f, 13.1f, 12f, 12f, 12f)
                curveTo(10.9f, 12f, 10f, 11.1f, 10f, 10f)
                curveTo(10f, 8.9f, 10.9f, 8f, 12f, 8f)
                close()
                moveTo(15f, 11f)
                lineTo(9f, 11f)
                moveTo(12f, 14f)
                lineTo(12f, 16f)
                moveTo(12f, 17f)
                curveTo(13.1f, 17f, 14f, 17.9f, 14f, 19f)
                curveTo(14f, 20.1f, 13.1f, 21f, 12f, 21f)
                curveTo(10.9f, 21f, 10f, 20.1f, 10f, 19f)
                curveTo(10f, 17.9f, 10.9f, 17f, 12f, 17f)
                close()
            },
            defaultColor = 0xFFFFFFFF
        )
        .build()

    val Navigation = ImageVector.Builder("Navigation", 24.dp, 24.dp, 24.dp, 24.dp)
        .addPath(
            path = android.graphics.Path().apply {
                moveTo(12f, 2f)
                curveTo(8.13f, 2f, 5f, 5.13f, 5f, 9f)
                curveTo(5f, 14.25f, 12f, 22f, 12f, 22f)
                curveTo(12f, 22f, 19f, 14.25f, 19f, 9f)
                curveTo(19f, 5.13f, 15.87f, 2f, 12f, 2f)
                close()
                moveTo(12f, 11.5f)
                curveTo(10.62f, 11.5f, 9.5f, 10.38f, 9.5f, 9f)
                curveTo(9.5f, 7.62f, 10.62f, 6.5f, 12f, 6.5f)
                curveTo(13.38f, 6.5f, 14.5f, 7.62f, 14.5f, 9f)
                curveTo(14.5f, 10.38f, 13.38f, 11.5f, 12f, 11.5f)
                close()
            },
            defaultColor = 0xFFFFFFFF
        )
        .build()

    val Database = ImageVector.Builder("Database", 24.dp, 24.dp, 24.dp, 24.dp)
        .addPath(
            path = android.graphics.Path().apply {
                moveTo(4f, 6f)
                lineTo(4f, 18f)
                curveTo(4f, 19.1f, 4.9f, 20f, 6f, 20f)
                lineTo(18f, 20f)
                curveTo(19.1f, 20f, 20f, 19.1f, 20f, 18f)
                lineTo(20f, 6f)
                curveTo(20f, 4.9f, 19.1f, 4f, 18f, 4f)
                lineTo(6f, 4f)
                curveTo(4.9f, 4f, 4f, 4.9f, 4f, 6f)
                close()
                moveTo(4f, 6f)
                lineTo(4f, 10f)
                lineTo(20f, 10f)
                lineTo(20f, 6f)
                lineTo(4f, 6f)
                close()
                moveTo(4f, 14f)
                lineTo(4f, 18f)
                lineTo(20f, 18f)
                lineTo(20f, 14f)
                lineTo(4f, 14f)
                close()
            },
            defaultColor = 0xFFFFFFFF
        )
        .build()

    val Route = ImageVector.Builder("Route", 24.dp, 24.dp, 24.dp, 24.dp)
        .addPath(
            path = android.graphics.Path().apply {
                moveTo(12f, 2f)
                curveTo(8.13f, 2f, 5f, 5.13f, 5f, 9f)
                curveTo(5f, 14.25f, 12f, 22f, 12f, 22f)
                curveTo(12f, 22f, 19f, 14.25f, 19f, 9f)
                curveTo(19f, 5.13f, 15.87f, 2f, 12f, 2f)
                close()
                moveTo(12f, 4.5f)
                curveTo(10.62f, 4.5f, 9.5f, 5.62f, 9.5f, 7f)
                curveTo(9.5f, 8.38f, 10.62f, 9.5f, 12f, 9.5f)
                curveTo(13.38f, 9.5f, 14.5f, 8.38f, 14.5f, 7f)
                curveTo(14.5f, 5.62f, 13.38f, 4.5f, 12f, 4.5f)
                close()
            },
            defaultColor = 0xFFFFFFFF
        )
        .build()

    val Clock = ImageVector.Builder("Clock", 24.dp, 24.dp, 24.dp, 24.dp)
        .addPath(
            path = android.graphics.Path().apply {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                close()
                moveTo(13f, 17f)
                lineTo(13f, 11f)
                lineTo(17f, 11f)
                moveTo(12f, 7f)
                lineTo(12f, 12.5f)
                lineTo(15.5f, 15f)
            },
            defaultColor = 0xFFFFFFFF
        )
        .build()

    val Gauge = ImageVector.Builder("Gauge", 24.dp, 24.dp, 24.dp, 24.dp)
        .addPath(
            path = android.graphics.Path().apply {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                close()
                moveTo(12f, 4f)
                lineTo(12f, 8f)
                moveTo(12f, 16f)
                lineTo(12f, 20f)
                moveTo(4f, 12f)
                lineTo(8f, 12f)
                moveTo(16f, 12f)
                lineTo(20f, 12f)
                moveTo(5.05f, 5.05f)
                lineTo(7.05f, 7.05f)
                moveTo(16.95f, 16.95f)
                lineTo(18.95f, 18.95f)
                moveTo(5.05f, 18.95f)
                lineTo(7.05f, 16.95f)
                moveTo(16.95f, 7.05f)
                lineTo(18.95f, 5.05f)
            },
            defaultColor = 0xFFFFFFFF
        )
        .build()

    val Speedometer = ImageVector.Builder("Speedometer", 24.dp, 24.dp, 24.dp, 24.dp)
        .addPath(
            path = android.graphics.Path().apply {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                close()
                moveTo(12f, 19f)
                curveTo(8.14f, 19f, 5f, 15.86f, 5f, 12f)
                curveTo(5f, 8.14f, 8.14f, 5f, 12f, 5f)
                curveTo(15.86f, 5f, 19f, 8.14f, 19f, 12f)
                curveTo(19f, 15.86f, 15.86f, 19f, 12f, 19f)
                close()
                moveTo(12f, 6f)
                lineTo(12f, 10f)
                moveTo(12f, 14f)
                lineTo(12f, 18f)
            },
            defaultColor = 0xFFFFFFFF
        )
        .build()

    val Engine = ImageVector.Builder("Engine", 24.dp, 24.dp, 24.dp, 24.dp)
        .addPath(
            path = android.graphics.Path().apply {
                moveTo(6f, 4f)
                lineTo(6f, 20f)
                curveTo(6f, 21.1f, 6.9f, 22f, 8f, 22f)
                lineTo(16f, 22f)
                curveTo(17.1f, 22f, 18f, 21.1f, 18f, 20f)
                lineTo(18f, 4f)
                curveTo(18f, 2.9f, 17.1f, 2f, 16f, 2f)
                lineTo(8f, 2f)
                curveTo(6.9f, 2f, 6f, 2.9f, 6f, 4f)
                close()
                moveTo(8f, 4f)
                lineTo(8f, 10f)
                lineTo(16f, 10f)
                lineTo(16f, 4f)
                lineTo(8f, 4f)
                close()
                moveTo(9f, 12f)
                lineTo(9f, 18f)
                lineTo(15f, 18f)
                lineTo(15f, 12f)
                lineTo(9f, 12f)
                close()
            },
            defaultColor = 0xFFFFFFFF
        )
        .build()

    val Battery = ImageVector.Builder("Battery", 24.dp, 24.dp, 24.dp, 24.dp)
        .addPath(
            path = android.graphics.Path().apply {
                moveTo(15.67f, 4f)
                lineTo(14f, 4f)
                lineTo(14f, 2f)
                curveTo(14f, 1.45f, 13.55f, 1f, 13f, 1f)
                lineTo(11f, 1f)
                curveTo(10.45f, 1f, 10f, 1.45f, 10f, 2f)
                lineTo(10f, 4f)
                lineTo(8.33f, 4f)
                curveTo(7.78f, 4f, 7.33f, 4.45f, 7.33f, 5f)
                lineTo(7.33f, 19f)
                curveTo(7.33f, 19.55f, 7.78f, 20f, 8.33f, 20f)
                lineTo(15.67f, 20f)
                curveTo(16.22f, 20f, 16.67f, 19.55f, 16.67f, 19f)
                lineTo(16.67f, 5f)
                curveTo(16.67f, 4.45f, 16.22f, 4f, 15.67f, 4f)
                close()
                moveTo(13f, 5f)
                lineTo(11f, 5f)
                lineTo(11f, 19f)
                lineTo(13f, 19f)
                lineTo(13f, 5f)
                close()
            },
            defaultColor = 0xFFFFFFFF
        )
        .build()

    val Brakes = ImageVector.Builder("Brakes", 24.dp, 24.dp, 24.dp, 24.dp)
        .addPath(
            path = android.graphics.Path().apply {
                moveTo(12f, 2f)
                curveTo(13.1f, 2f, 14f, 2.9f, 14f, 4f)
                lineTo(14f, 10f)
                curveTo(14f, 11.1f, 13.1f, 12f, 12f, 12f)
                curveTo(10.9f, 12f, 10f, 11.1f, 10f, 10f)
                lineTo(10f, 4f)
                curveTo(10f, 2.9f, 10.9f, 2f, 12f, 2f)
                close()
                moveTo(10f, 14f)
                lineTo(10f, 20f)
                curveTo(10f, 21.1f, 10.9f, 22f, 12f, 22f)
                curveTo(13.1f, 22f, 14f, 21.1f, 14f, 20f)
                lineTo(14f, 14f)
                lineTo(10f, 14f)
                close()
            },
            defaultColor = 0xFFFFFFFF
        )
        .build()

    val Suspension = ImageVector.Builder("Suspension", 24.dp, 24.dp, 24.dp, 24.dp)
        .addPath(
            path = android.graphics.Path().apply {
                moveTo(6f, 4f)
                lineTo(6f, 20f)
                moveTo(18f, 4f)
                lineTo(18f, 20f)
                moveTo(6f, 10f)
                curveTo(6f, 10f, 8f, 8f, 12f, 8f)
                curveTo(16f, 8f, 18f, 10f, 18f, 10f)
                moveTo(6f, 14f)
                curveTo(6f, 14f, 8f, 12f, 12f, 12f)
                curveTo(16f, 12f, 18f, 14f, 18f, 14f)
            },
            defaultColor = 0xFFFFFFFF
        )
        .build()

    val Wrench = ImageVector.Builder("Wrench", 24.dp, 24.dp, 24.dp, 24.dp)
        .addPath(
            path = android.graphics.Path().apply {
                moveTo(14.06f, 9f)
                lineTo(12f, 11.06f)
                lineTo(6.06f, 17f)
                lineTo(4f, 19.06f)
                lineTo(5.06f, 20.12f)
                lineTo(11f, 14.18f)
                lineTo(11f, 18f)
                lineTo(13f, 18f)
                lineTo(13f, 14.18f)
                lineTo(18.94f, 8.24f)
                lineTo(17.88f, 7.18f)
                lineTo(14.06f, 9f)
                close()
            },
            defaultColor = 0xFFFFFFFF
        )
        .build()

    val GasStation = ImageVector.Builder("GasStation", 24.dp, 24.dp, 24.dp, 24.dp)
        .addPath(
            path = android.graphics.Path().apply {
                moveTo(19.33f, 17.43f)
                lineTo(15.41f, 13.5f)
                lineTo(15.41f, 7.48f)
                curveTo(15.41f, 5.9f, 16.51f, 4.6f, 18f, 4.6f)
                lineTo(20.5f, 4.6f)
                curveTo(22.08f, 4.6f, 23.33f, 5.85f, 23.33f, 7.38f)
                lineTo(23.33f, 13.33f)
                curveTo(23.33f, 14.75f, 22.25f, 15.95f, 20.83f, 15.95f)
                lineTo(18.83f, 15.95f)
                curveTo(18.13f, 15.95f, 17.5f, 15.55f, 17.25f, 15f)
                lineTo(17.25f, 15f)
                lineTo(15.83f, 16.43f)
                lineTo(15.83f, 19f)
                curveTo(15.83f, 20.1f, 16.73f, 21f, 17.83f, 21f)
                lineTo(20.17f, 21f)
                curveTo(21.27f, 21f, 22.17f, 20.1f, 22.17f, 19f)
                lineTo(22.17f, 17.67f)
                curveTo(22.17f, 17.17f, 21.83f, 16.73f, 21.33f, 16.43f)
                lineTo(19.33f, 17.43f)
                close()
                moveTo(18f, 6.6f)
                curveTo(17.17f, 6.6f, 16.5f, 7.27f, 16.5f, 8.1f)
                curveTo(16.5f, 8.93f, 17.17f, 9.6f, 18f, 9.6f)
                curveTo(18.83f, 9.6f, 19.5f, 8.93f, 19.5f, 8.1f)
                curveTo(19.5f, 7.27f, 18.83f, 6.6f, 18f, 6.6f)
                close()
            },
            defaultColor = 0xFFFFFFFF
        )
        .build()

    val Location = ImageVector.Builder("Location", 24.dp, 24.dp, 24.dp, 24.dp)
        .addPath(
            path = android.graphics.Path().apply {
                moveTo(12f, 2f)
                curveTo(8.13f, 2f, 5f, 5.13f, 5f, 9f)
                curveTo(5f, 14.25f, 12f, 22f, 12f, 22f)
                curveTo(12f, 22f, 19f, 14.25f, 19f, 9f)
                curveTo(19f, 5.13f, 15.87f, 2f, 12f, 2f)
                close()
                moveTo(12f, 11.5f)
                curveTo(10.62f, 11.5f, 9.5f, 10.38f, 9.5f, 9f)
                curveTo(9.5f, 7.62f, 10.62f, 6.5f, 12f, 6.5f)
                curveTo(13.38f, 6.5f, 14.5f, 7.62f, 14.5f, 9f)
                curveTo(14.5f, 10.38f, 13.38f, 11.5f, 12f, 11.5f)
                close()
            },
            defaultColor = 0xFFFFFFFF
        )
        .build()

    val CheckCircle = ImageVector.Builder("CheckCircle", 24.dp, 24.dp, 24.dp, 24.dp)
        .addPath(
            path = android.graphics.Path().apply {
                moveTo(12f, 2f)
                curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                close()
                moveTo(10f, 12.5f)
                lineTo(12f, 14.5f)
                lineTo(16f, 10.5f)
            },
            defaultColor = 0xFFFFFFFF
        )
        .build()

    val Check = ImageVector.Builder("Check", 24.dp, 24.dp, 24.dp, 24.dp)
        .addPath(
            path = android.graphics.Path().apply {
                moveTo(9f, 16.17f)
                lineTo(19.59f, 5.59f)
                lineTo(21f, 7f)
                lineTo(9f, 19f)
                lineTo(3.41f, 13.41f)
                lineTo(4.83f, 12f)
                lineTo(9f, 16.17f)
                close()
            },
            defaultColor = 0xFFFFFFFF
        )
        .build()
}