package com.frostbrowser.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Iconos vectoriales minimalistas integrados para evitar dependencias pesadas de material-icons-extended.
 */
object FrostedIcons {
    val Shield: ImageVector by lazy {
        vector("Shield") {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
                moveTo(12f, 2f); lineTo(4f, 5f); verticalLineTo(11.09f)
                curveTo(4f, 16.14f, 7.41f, 20.85f, 12f, 22f)
                curveTo(16.59f, 20.85f, 20f, 16.14f, 20f, 11.09f)
                verticalLineTo(5f); lineTo(12f, 2f); close()
                moveTo(10.9f, 15.54f); lineTo(7.4f, 12.04f); lineTo(8.81f, 10.63f)
                lineTo(10.9f, 12.71f); lineTo(15.19f, 8.42f); lineTo(16.6f, 9.83f); lineTo(10.9f, 15.54f); close()
            }
        }
    }

    val Desktop: ImageVector by lazy {
        vector("Desktop") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(21f, 2f); horizontalLineTo(3f); curveTo(1.9f, 2f, 1f, 2.9f, 1f, 4f); verticalLineTo(16f)
                curveTo(1f, 17.1f, 1.9f, 18f, 3f, 18f); horizontalLineTo(10f); lineTo(8f, 21f); verticalLineTo(22f)
                horizontalLineTo(16f); verticalLineTo(21f); lineTo(14f, 18f); horizontalLineTo(21f)
                curveTo(22.1f, 18f, 23f, 17.1f, 23f, 16f); verticalLineTo(4f); curveTo(23f, 2.9f, 22.1f, 2f, 21f, 2f); close()
                moveTo(21f, 16f); horizontalLineTo(3f); verticalLineTo(4f); horizontalLineTo(21f); verticalLineTo(16f); close()
            }
        }
    }

    val Incognito: ImageVector by lazy {
        vector("Incognito") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 4f); curveTo(9.5f, 4f, 8.2f, 5.2f, 7.6f, 7f); lineTo(6.2f, 10.5f)
                horizontalLineTo(17.8f); lineTo(16.4f, 7f); curveTo(15.8f, 5.2f, 14.5f, 4f, 12f, 4f); close()
                moveTo(3f, 12f); horizontalLineTo(21f); verticalLineTo(13.8f); horizontalLineTo(3f); close()
                moveTo(7.5f, 15.2f); curveTo(5.8f, 15.2f, 4.5f, 16.5f, 4.5f, 18.2f)
                curveTo(4.5f, 19.9f, 5.8f, 21.2f, 7.5f, 21.2f); curveTo(9.1f, 21.2f, 10.4f, 20f, 10.5f, 18.5f)
                horizontalLineTo(13.5f); curveTo(13.6f, 20f, 14.9f, 21.2f, 16.5f, 21.2f)
                curveTo(18.2f, 21.2f, 19.5f, 19.9f, 19.5f, 18.2f); curveTo(19.5f, 16.5f, 18.2f, 15.2f, 16.5f, 15.2f)
                curveTo(15f, 15.2f, 13.8f, 16.2f, 13.5f, 17.5f); horizontalLineTo(10.5f)
                curveTo(10.2f, 16.2f, 9f, 15.2f, 7.5f, 15.2f); close()
            }
        }
    }

    val Share: ImageVector by lazy {
        vector("Share") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(18f, 16.08f); curveTo(17.24f, 16.08f, 16.56f, 16.38f, 16.04f, 16.85f); lineTo(8.91f, 12.7f)
                curveTo(8.96f, 12.47f, 9f, 12.24f, 9f, 12f); curveTo(9f, 11.76f, 8.96f, 11.53f, 8.91f, 11.3f)
                lineTo(15.96f, 7.19f); curveTo(16.5f, 7.69f, 17.21f, 8f, 18f, 8f); curveTo(19.66f, 8f, 21f, 6.66f, 21f, 5f)
                curveTo(21f, 3.34f, 19.66f, 2f, 18f, 2f); curveTo(16.34f, 2f, 15f, 3.34f, 15f, 5f)
                curveTo(15f, 5.24f, 15.04f, 5.47f, 15.09f, 5.7f); lineTo(8.04f, 9.81f)
                curveTo(7.5f, 9.31f, 6.79f, 9f, 6f, 9f); curveTo(4.34f, 9f, 3f, 10.34f, 3f, 12f)
                curveTo(3f, 13.66f, 4.34f, 15f, 6f, 15f); curveTo(6.79f, 15f, 7.5f, 14.69f, 8.04f, 14.19f)
                lineTo(15.16f, 18.35f); curveTo(15.11f, 18.56f, 15.08f, 18.78f, 15.08f, 19f)
                curveTo(15.08f, 20.61f, 16.39f, 21.92f, 18f, 21.92f); curveTo(19.61f, 21.92f, 20.92f, 20.61f, 20.92f, 19f)
                curveTo(20.92f, 17.39f, 19.61f, 16.08f, 18f, 16.08f); close()
            }
        }
    }

    val Copy: ImageVector by lazy {
        vector("Copy") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(16f, 1f); horizontalLineTo(4f); curveTo(2.9f, 1f, 2f, 1.9f, 2f, 3f); verticalLineTo(17f)
                horizontalLineTo(4f); verticalLineTo(3f); horizontalLineTo(16f); verticalLineTo(1f); close()
                moveTo(19f, 5f); horizontalLineTo(8f); curveTo(6.9f, 5f, 6f, 5.9f, 6f, 7f); verticalLineTo(21f)
                curveTo(6f, 22.1f, 6.9f, 23f, 8f, 23f); horizontalLineTo(19f); curveTo(20.1f, 23f, 21f, 22.1f, 21f, 21f)
                verticalLineTo(7f); curveTo(21f, 5.9f, 20.1f, 5f, 19f, 5f); close()
                moveTo(19f, 21f); horizontalLineTo(8f); verticalLineTo(7f); horizontalLineTo(19f); verticalLineTo(21f); close()
            }
        }
    }

    val Settings: ImageVector by lazy {
        vector("Settings") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(19.14f, 12.94f); curveTo(19.18f, 12.64f, 19.2f, 12.33f, 19.2f, 12f)
                curveTo(19.2f, 11.68f, 19.18f, 11.36f, 19.13f, 11.06f); lineTo(21.16f, 9.48f)
                curveTo(21.34f, 9.34f, 21.39f, 9.07f, 21.28f, 8.87f); lineTo(19.36f, 5.55f)
                curveTo(19.24f, 5.33f, 18.99f, 5.26f, 18.77f, 5.33f); lineTo(16.38f, 6.29f)
                curveTo(15.88f, 5.91f, 15.35f, 5.59f, 14.76f, 5.35f); lineTo(14.4f, 2.81f)
                curveTo(14.36f, 2.57f, 14.16f, 2.4f, 13.92f, 2.4f); horizontalLineTo(10.08f)
                curveTo(9.84f, 2.4f, 9.64f, 2.57f, 9.6f, 2.81f); lineTo(9.24f, 5.35f)
                curveTo(8.65f, 5.59f, 8.12f, 5.92f, 7.62f, 6.29f); lineTo(5.23f, 5.33f)
                curveTo(5.01f, 5.25f, 4.76f, 5.33f, 4.64f, 5.55f); lineTo(2.72f, 8.87f)
                curveTo(2.6f, 9.08f, 2.66f, 9.34f, 2.84f, 9.48f); lineTo(4.87f, 11.06f)
                curveTo(4.82f, 11.36f, 4.8f, 11.69f, 4.8f, 12f); curveTo(4.8f, 12.31f, 4.82f, 12.64f, 4.87f, 12.94f)
                lineTo(2.84f, 14.52f); curveTo(2.66f, 14.66f, 2.61f, 14.93f, 2.72f, 15.13f); lineTo(4.64f, 18.45f)
                curveTo(4.76f, 18.67f, 5.01f, 18.74f, 5.23f, 18.67f); lineTo(7.62f, 17.71f)
                curveTo(8.12f, 18.09f, 8.65f, 18.41f, 9.24f, 18.65f); lineTo(9.6f, 21.19f)
                curveTo(9.64f, 21.43f, 9.84f, 21.6f, 10.08f, 21.6f); horizontalLineTo(13.92f)
                curveTo(14.16f, 21.6f, 14.36f, 21.43f, 14.4f, 21.19f); lineTo(14.76f, 18.65f)
                curveTo(15.35f, 18.41f, 15.88f, 18.09f, 16.38f, 17.71f); lineTo(18.77f, 18.67f)
                curveTo(18.99f, 18.75f, 19.24f, 18.67f, 19.36f, 18.45f); lineTo(21.28f, 15.13f)
                curveTo(21.4f, 14.91f, 21.34f, 14.66f, 21.16f, 14.52f); lineTo(19.14f, 12.94f); close()
                moveTo(12f, 15.6f); curveTo(10.01f, 15.6f, 8.4f, 13.99f, 8.4f, 12f)
                curveTo(8.4f, 10.01f, 10.01f, 8.4f, 12f, 8.4f); curveTo(13.99f, 8.4f, 15.6f, 10.01f, 15.6f, 12f)
                curveTo(15.6f, 13.99f, 13.99f, 15.6f, 12f, 15.6f); close()
            }
        }
    }

    val FindInPage: ImageVector by lazy {
        vector("FindInPage") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(20f, 19.59f); verticalLineTo(8f); lineTo(14f, 2f); horizontalLineTo(6f)
                curveTo(4.9f, 2f, 4f, 2.9f, 4f, 4f); verticalLineTo(20f); curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f)
                horizontalLineTo(18f); curveTo(18.45f, 22f, 18.85f, 21.85f, 19.19f, 21.6f); lineTo(14.76f, 17.17f)
                curveTo(13.96f, 17.69f, 13.02f, 18f, 12f, 18f); curveTo(9.24f, 18f, 7f, 15.76f, 7f, 13f)
                curveTo(7f, 10.24f, 9.24f, 8f, 12f, 8f); curveTo(14.76f, 8f, 17f, 10.24f, 17f, 13f)
                curveTo(17f, 14.02f, 16.69f, 14.96f, 16.17f, 15.75f); lineTo(20f, 19.59f); close()
                moveTo(9f, 13f); curveTo(9f, 14.66f, 10.34f, 16f, 12f, 16f); curveTo(13.66f, 16f, 15f, 14.66f, 15f, 13f)
                curveTo(15f, 11.34f, 13.66f, 10f, 12f, 10f); curveTo(10.34f, 10f, 9f, 11.34f, 9f, 13f); close()
            }
        }
    }

    val Home: ImageVector by lazy {
        vector("Home") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(10f, 20f); verticalLineTo(14f); horizontalLineTo(14f); verticalLineTo(20f)
                horizontalLineTo(19f); verticalLineTo(12f); horizontalLineTo(22f); lineTo(12f, 3f)
                lineTo(2f, 12f); horizontalLineTo(5f); verticalLineTo(20f); close()
            }
        }
    }

    val Grid: ImageVector by lazy {
        vector("Grid") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(3f, 3f); horizontalLineTo(11f); verticalLineTo(11f); horizontalLineTo(3f); close()
                moveTo(13f, 3f); horizontalLineTo(21f); verticalLineTo(11f); horizontalLineTo(13f); close()
                moveTo(3f, 13f); horizontalLineTo(11f); verticalLineTo(21f); horizontalLineTo(3f); close()
                moveTo(13f, 13f); horizontalLineTo(21f); verticalLineTo(21f); horizontalLineTo(13f); close()
            }
        }
    }

    val ListView: ImageVector by lazy {
        vector("ListView") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(3f, 5f); horizontalLineTo(21f); verticalLineTo(8f); horizontalLineTo(3f); close()
                moveTo(3f, 10.5f); horizontalLineTo(21f); verticalLineTo(13.5f); horizontalLineTo(3f); close()
                moveTo(3f, 16f); horizontalLineTo(21f); verticalLineTo(19f); horizontalLineTo(3f); close()
            }
        }
    }

    val ChevronUp: ImageVector by lazy {
        vector("ChevronUp") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(7.41f, 15.41f); lineTo(12f, 10.83f); lineTo(16.59f, 15.41f); lineTo(18f, 14f); lineTo(12f, 8f); lineTo(6f, 14f); close()
            }
        }
    }

    val ChevronDown: ImageVector by lazy {
        vector("ChevronDown") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(7.41f, 8.59f); lineTo(12f, 13.17f); lineTo(16.59f, 8.59f); lineTo(18f, 10f); lineTo(12f, 16f); lineTo(6f, 10f); close()
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        vector("ChevronRight") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(8.59f, 16.59f); lineTo(13.17f, 12f); lineTo(8.59f, 7.41f); lineTo(10f, 6f); lineTo(16f, 12f); lineTo(10f, 18f); close()
            }
        }
    }

    val Delete: ImageVector by lazy {
        vector("Delete") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6f, 19f); curveTo(6f, 20.1f, 6.9f, 21f, 8f, 21f); horizontalLineTo(16f)
                curveTo(17.1f, 21f, 18f, 20.1f, 18f, 19f); verticalLineTo(7f); horizontalLineTo(6f); verticalLineTo(19f); close()
                moveTo(19f, 4f); horizontalLineTo(15.5f); lineTo(14.5f, 3f); horizontalLineTo(9.5f)
                lineTo(8.5f, 4f); horizontalLineTo(5f); verticalLineTo(6f); horizontalLineTo(19f); verticalLineTo(4f); close()
            }
        }
    }

    val Palette: ImageVector by lazy {
        vector("Palette") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 3f); curveTo(7.03f, 3f, 3f, 7.03f, 3f, 12f); curveTo(3f, 16.97f, 7.03f, 21f, 12f, 21f)
                curveTo(12.83f, 21f, 13.5f, 20.33f, 13.5f, 19.5f); curveTo(13.5f, 19.11f, 13.35f, 18.76f, 13.11f, 18.49f)
                curveTo(12.88f, 18.23f, 12.73f, 17.88f, 12.73f, 17.5f); curveTo(12.73f, 16.67f, 13.4f, 16f, 14.23f, 16f)
                horizontalLineTo(16f); curveTo(18.76f, 16f, 21f, 13.76f, 21f, 11f); curveTo(21f, 6.58f, 16.97f, 3f, 12f, 3f); close()
                moveTo(6.5f, 12f); curveTo(5.67f, 12f, 5f, 11.33f, 5f, 10.5f); curveTo(5f, 9.67f, 5.67f, 9f, 6.5f, 9f); curveTo(7.33f, 9f, 8f, 9.67f, 8f, 10.5f); curveTo(8f, 11.33f, 7.33f, 12f, 6.5f, 12f); close()
                moveTo(9.5f, 8f); curveTo(8.67f, 8f, 8f, 7.33f, 8f, 6.5f); curveTo(8f, 5.67f, 8.67f, 5f, 9.5f, 5f); curveTo(10.33f, 5f, 11f, 5.67f, 11f, 6.5f); curveTo(11f, 7.33f, 10.33f, 8f, 9.5f, 8f); close()
                moveTo(14.5f, 8f); curveTo(13.67f, 8f, 13f, 7.33f, 13f, 6.5f); curveTo(13f, 5.67f, 13.67f, 5f, 14.5f, 5f); curveTo(15.33f, 5f, 16f, 5.67f, 16f, 6.5f); curveTo(16f, 7.33f, 15.33f, 8f, 14.5f, 8f); close()
                moveTo(17.5f, 12f); curveTo(16.67f, 12f, 16f, 11.33f, 16f, 10.5f); curveTo(16f, 9.67f, 16.67f, 9f, 17.5f, 9f); curveTo(18.33f, 9f, 19f, 9.67f, 19f, 10.5f); curveTo(19f, 11.33f, 18.33f, 12f, 17.5f, 12f); close()
            }
        }
    }

    val NavBar: ImageVector by lazy {
        vector("NavBar") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(4f, 3f); horizontalLineTo(20f); curveTo(21.1f, 3f, 22f, 3.9f, 22f, 5f); verticalLineTo(19f)
                curveTo(22f, 20.1f, 21.1f, 21f, 20f, 21f); horizontalLineTo(4f); curveTo(2.9f, 21f, 2f, 20.1f, 2f, 19f)
                verticalLineTo(5f); curveTo(2f, 3.9f, 2.9f, 3f, 4f, 3f); close()
                moveTo(4f, 5f); verticalLineTo(14f); horizontalLineTo(20f); verticalLineTo(5f); horizontalLineTo(4f); close()
                moveTo(6f, 16.5f); horizontalLineTo(18f); verticalLineTo(18.5f); horizontalLineTo(6f); close()
            }
        }
    }

    val Accessibility: ImageVector by lazy {
        vector("Accessibility") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f); curveTo(13.1f, 2f, 14f, 2.9f, 14f, 4f); curveTo(14f, 5.1f, 13.1f, 6f, 12f, 6f)
                curveTo(10.9f, 6f, 10f, 5.1f, 10f, 4f); curveTo(10f, 2.9f, 10.9f, 2f, 12f, 2f); close()
                moveTo(21f, 9f); horizontalLineTo(15f); verticalLineTo(22f); horizontalLineTo(13f); verticalLineTo(16f)
                horizontalLineTo(11f); verticalLineTo(22f); horizontalLineTo(9f); verticalLineTo(9f); horizontalLineTo(3f)
                verticalLineTo(7f); horizontalLineTo(21f); verticalLineTo(9f); close()
            }
        }
    }

    val Font: ImageVector by lazy {
        vector("Font") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(5f, 4f); verticalLineTo(7f); horizontalLineTo(10.5f); verticalLineTo(19f); horizontalLineTo(13.5f)
                verticalLineTo(7f); horizontalLineTo(19f); verticalLineTo(4f); horizontalLineTo(5f); close()
            }
        }
    }

    val Wallpaper: ImageVector by lazy {
        vector("Wallpaper") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(21f, 19f); verticalLineTo(5f); curveTo(21f, 3.9f, 20.1f, 3f, 19f, 3f); horizontalLineTo(5f)
                curveTo(3.9f, 3f, 3f, 3.9f, 3f, 5f); verticalLineTo(19f); curveTo(3f, 20.1f, 3.9f, 21f, 5f, 21f)
                horizontalLineTo(19f); curveTo(20.1f, 21f, 21f, 20.1f, 21f, 19f); close()
                moveTo(8.5f, 13.5f); lineTo(11f, 16.51f); lineTo(14.5f, 12f); lineTo(19f, 18f); horizontalLineTo(5f); close()
            }
        }
    }

    val Edit: ImageVector by lazy {
        vector("Edit") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(3f, 17.25f); verticalLineTo(21f); horizontalLineTo(6.75f); lineTo(17.81f, 9.94f); lineTo(14.06f, 6.19f); close()
                moveTo(20.71f, 7.04f); curveTo(21.1f, 6.65f, 21.1f, 6.02f, 20.71f, 5.63f); lineTo(18.37f, 3.29f)
                curveTo(17.98f, 2.9f, 17.35f, 2.9f, 16.96f, 3.29f); lineTo(15.13f, 5.12f); lineTo(18.88f, 8.87f); close()
            }
        }
    }

    val Clock: ImageVector by lazy {
        vector("Clock") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(11.99f, 2f); curveTo(6.47f, 2f, 2f, 6.48f, 2f, 12f); curveTo(2f, 17.52f, 6.47f, 22f, 11.99f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f); curveTo(22f, 6.48f, 17.52f, 2f, 11.99f, 2f); close()
                moveTo(12f, 20f); curveTo(7.58f, 20f, 4f, 16.42f, 4f, 12f); curveTo(4f, 7.58f, 7.58f, 4f, 12f, 4f)
                curveTo(16.42f, 4f, 20f, 7.58f, 20f, 12f); curveTo(20f, 16.42f, 16.42f, 20f, 12f, 20f); close()
                moveTo(12.5f, 7f); horizontalLineTo(11f); verticalLineTo(13f); lineTo(16.25f, 16.15f); lineTo(17f, 14.92f)
                lineTo(12.5f, 12.25f); close()
            }
        }
    }

    val Book: ImageVector by lazy {
        vector("Book") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(18f, 2f); horizontalLineTo(6f); curveTo(4.9f, 2f, 4f, 2.9f, 4f, 4f); verticalLineTo(20f)
                curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f); horizontalLineTo(18f); curveTo(19.1f, 22f, 20f, 21.1f, 20f, 20f)
                verticalLineTo(4f); curveTo(20f, 2.9f, 19.1f, 2f, 18f, 2f); close()
                moveTo(6f, 4f); horizontalLineTo(11f); verticalLineTo(12f); lineTo(8.5f, 10.5f); lineTo(6f, 12f); verticalLineTo(4f); close()
            }
        }
    }

    val ImageOff: ImageVector by lazy {
        vector("ImageOff") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(21f, 5f); verticalLineTo(17.59f); lineTo(19f, 15.59f); verticalLineTo(5f); horizontalLineTo(8.41f)
                lineTo(6.41f, 3f); horizontalLineTo(19f); curveTo(20.1f, 3f, 21f, 3.9f, 21f, 5f); close()
                moveTo(2.81f, 2.81f); lineTo(1.39f, 4.22f); lineTo(3f, 5.83f); verticalLineTo(19f)
                curveTo(3f, 20.1f, 3.9f, 21f, 5f, 21f); horizontalLineTo(18.17f); lineTo(19.78f, 22.61f)
                lineTo(21.19f, 21.19f); lineTo(2.81f, 2.81f); close()
                moveTo(5f, 19f); verticalLineTo(7.83f); lineTo(11.17f, 14f); lineTo(9.5f, 16f); lineTo(7.5f, 13.5f)
                lineTo(5f, 16.5f); verticalLineTo(19f); close()
            }
        }
    }

    val Info: ImageVector by lazy {
        vector("Info") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f); curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f); curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f); curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f); close()
                moveTo(13f, 17f); horizontalLineTo(11f); verticalLineTo(11f); horizontalLineTo(13f); verticalLineTo(17f); close()
                moveTo(13f, 9f); horizontalLineTo(11f); verticalLineTo(7f); horizontalLineTo(13f); verticalLineTo(9f); close()
            }
        }
    }

    val VolumeUp: ImageVector by lazy {
        vector("VolumeUp") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(3f, 9f); verticalLineTo(15f); horizontalLineTo(7f); lineTo(12f, 20f); verticalLineTo(4f); lineTo(7f, 9f); horizontalLineTo(3f); close()
                moveTo(16.5f, 12f); curveTo(16.5f, 10.23f, 15.48f, 8.71f, 14f, 7.97f); verticalLineTo(16.02f)
                curveTo(15.48f, 15.29f, 16.5f, 13.77f, 16.5f, 12f); close()
                moveTo(14f, 3.23f); verticalLineTo(5.29f); curveTo(16.89f, 6.15f, 19f, 8.83f, 19f, 12f)
                curveTo(19f, 15.17f, 16.89f, 17.85f, 14f, 18.71f); verticalLineTo(20.77f)
                curveTo(18.01f, 19.86f, 21f, 16.28f, 21f, 12f); curveTo(21f, 7.72f, 18.01f, 4.14f, 14f, 3.23f); close()
            }
        }
    }

    val SelectAll: ImageVector by lazy {
        vector("SelectAll") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(3f, 5f); horizontalLineTo(5f); verticalLineTo(3f); curveTo(3.9f, 3f, 3f, 3.9f, 3f, 5f); close()
                moveTo(3f, 13f); horizontalLineTo(5f); verticalLineTo(11f); horizontalLineTo(3f); verticalLineTo(13f); close()
                moveTo(7f, 21f); horizontalLineTo(9f); verticalLineTo(19f); horizontalLineTo(7f); verticalLineTo(21f); close()
                moveTo(3f, 9f); horizontalLineTo(5f); verticalLineTo(7f); horizontalLineTo(3f); verticalLineTo(9f); close()
                moveTo(13f, 3f); horizontalLineTo(11f); verticalLineTo(5f); horizontalLineTo(13f); verticalLineTo(3f); close()
                moveTo(19f, 3f); verticalLineTo(5f); horizontalLineTo(21f); curveTo(21f, 3.9f, 20.1f, 3f, 19f, 3f); close()
                moveTo(5f, 21f); verticalLineTo(19f); horizontalLineTo(3f); curveTo(3f, 20.1f, 3.9f, 21f, 5f, 21f); close()
                moveTo(3f, 17f); horizontalLineTo(5f); verticalLineTo(15f); horizontalLineTo(3f); verticalLineTo(17f); close()
                moveTo(9f, 3f); horizontalLineTo(7f); verticalLineTo(5f); horizontalLineTo(9f); verticalLineTo(3f); close()
                moveTo(11f, 21f); horizontalLineTo(13f); verticalLineTo(19f); horizontalLineTo(11f); verticalLineTo(21f); close()
                moveTo(19f, 13f); horizontalLineTo(21f); verticalLineTo(11f); horizontalLineTo(19f); verticalLineTo(13f); close()
                moveTo(19f, 21f); curveTo(20.1f, 21f, 21f, 20.1f, 21f, 19f); horizontalLineTo(19f); verticalLineTo(21f); close()
                moveTo(19f, 9f); horizontalLineTo(21f); verticalLineTo(7f); horizontalLineTo(19f); verticalLineTo(9f); close()
                moveTo(19f, 17f); horizontalLineTo(21f); verticalLineTo(15f); horizontalLineTo(19f); verticalLineTo(17f); close()
                moveTo(15f, 21f); horizontalLineTo(17f); verticalLineTo(19f); horizontalLineTo(15f); verticalLineTo(21f); close()
                moveTo(15f, 5f); horizontalLineTo(17f); verticalLineTo(3f); horizontalLineTo(15f); verticalLineTo(5f); close()
                moveTo(7f, 17f); horizontalLineTo(17f); verticalLineTo(7f); horizontalLineTo(7f); verticalLineTo(17f); close()
            }
        }
    }

    val Bookmark: ImageVector by lazy {
        vector("Bookmark") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(17f, 3f); horizontalLineTo(7f); curveTo(5.9f, 3f, 5f, 3.9f, 5f, 5f); verticalLineTo(21f)
                lineTo(12f, 18f); lineTo(19f, 21f); verticalLineTo(5f); curveTo(19f, 3.9f, 18.1f, 3f, 17f, 3f); close()
            }
        }
    }

    val BookmarkOutline: ImageVector by lazy {
        vector("BookmarkOutline") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(17f, 3f); horizontalLineTo(7f); curveTo(5.9f, 3f, 5f, 3.9f, 5f, 5f); verticalLineTo(21f)
                lineTo(12f, 18f); lineTo(19f, 21f); verticalLineTo(5f); curveTo(19f, 3.9f, 18.1f, 3f, 17f, 3f); close()
                moveTo(17f, 18f); lineTo(12f, 15.82f); lineTo(7f, 18f); verticalLineTo(5f); horizontalLineTo(17f); verticalLineTo(18f); close()
            }
        }
    }

    val History: ImageVector by lazy {
        vector("History") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(13f, 3f); curveTo(8.03f, 3f, 4f, 7.03f, 4f, 12f); horizontalLineTo(1f)
                lineTo(4.89f, 15.89f); lineTo(4.96f, 16.03f); lineTo(9f, 12f); horizontalLineTo(6f)
                curveTo(6f, 8.13f, 9.13f, 5f, 13f, 5f); curveTo(16.87f, 5f, 20f, 8.13f, 20f, 12f)
                curveTo(20f, 15.87f, 16.87f, 19f, 13f, 19f); curveTo(11.07f, 19f, 9.32f, 18.21f, 8.06f, 16.94f)
                lineTo(6.64f, 18.36f); curveTo(8.27f, 19.99f, 10.51f, 21f, 13f, 21f)
                curveTo(17.97f, 21f, 22f, 16.97f, 22f, 12f); curveTo(22f, 7.03f, 17.97f, 3f, 13f, 3f); close()
                moveTo(12f, 8f); verticalLineTo(13f); lineTo(16.28f, 15.54f); lineTo(17f, 14.33f)
                lineTo(13.5f, 12.25f); verticalLineTo(8f); horizontalLineTo(12f); close()
            }
        }
    }

    val Download: ImageVector by lazy {
        vector("Download") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(5f, 20f); horizontalLineTo(19f); verticalLineTo(18f); horizontalLineTo(5f); verticalLineTo(20f); close()
                moveTo(19f, 9f); horizontalLineTo(15f); verticalLineTo(3f); horizontalLineTo(9f); verticalLineTo(9f)
                horizontalLineTo(5f); lineTo(12f, 16f); lineTo(19f, 9f); close()
            }
        }
    }

    val Print: ImageVector by lazy {
        vector("Print") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(19f, 8f); horizontalLineTo(5f); curveTo(3.34f, 8f, 2f, 9.34f, 2f, 11f); verticalLineTo(17f)
                horizontalLineTo(6f); verticalLineTo(21f); horizontalLineTo(18f); verticalLineTo(17f); horizontalLineTo(22f)
                verticalLineTo(11f); curveTo(22f, 9.34f, 20.66f, 8f, 19f, 8f); close()
                moveTo(16f, 19f); horizontalLineTo(8f); verticalLineTo(14f); horizontalLineTo(16f); verticalLineTo(19f); close()
                moveTo(19f, 12f); curveTo(18.45f, 12f, 18f, 11.55f, 18f, 11f); curveTo(18f, 10.45f, 18.45f, 10f, 19f, 10f)
                curveTo(19.55f, 10f, 20f, 10.45f, 20f, 11f); curveTo(20f, 11.55f, 19.55f, 12f, 19f, 12f); close()
                moveTo(18f, 3f); horizontalLineTo(6f); verticalLineTo(7f); horizontalLineTo(18f); verticalLineTo(3f); close()
            }
        }
    }

    val Fullscreen: ImageVector by lazy {
        vector("Fullscreen") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(7f, 14f); horizontalLineTo(5f); verticalLineTo(19f); horizontalLineTo(10f); verticalLineTo(17f)
                horizontalLineTo(7f); verticalLineTo(14f); close()
                moveTo(5f, 10f); horizontalLineTo(7f); verticalLineTo(7f); horizontalLineTo(10f); verticalLineTo(5f)
                horizontalLineTo(5f); verticalLineTo(10f); close()
                moveTo(17f, 17f); horizontalLineTo(14f); verticalLineTo(19f); horizontalLineTo(19f); verticalLineTo(14f)
                horizontalLineTo(17f); verticalLineTo(17f); close()
                moveTo(14f, 5f); verticalLineTo(7f); horizontalLineTo(17f); verticalLineTo(10f); horizontalLineTo(19f)
                verticalLineTo(5f); horizontalLineTo(14f); close()
            }
        }
    }

    val Code: ImageVector by lazy {
        vector("Code") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(9.4f, 16.6f); lineTo(4.8f, 12f); lineTo(9.4f, 7.4f); lineTo(8f, 6f); lineTo(2f, 12f)
                lineTo(8f, 18f); lineTo(9.4f, 16.6f); close()
                moveTo(14.6f, 16.6f); lineTo(19.2f, 12f); lineTo(14.6f, 7.4f); lineTo(16f, 6f); lineTo(22f, 12f)
                lineTo(16f, 18f); lineTo(14.6f, 16.6f); close()
            }
        }
    }

    val Translate: ImageVector by lazy {
        vector("Translate") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12.87f, 15.07f); lineTo(10.33f, 12.56f); lineTo(10.36f, 12.53f)
                curveTo(12.1f, 10.59f, 13.34f, 8.36f, 14.07f, 6f); horizontalLineTo(17f); verticalLineTo(4f)
                horizontalLineTo(10f); verticalLineTo(2f); horizontalLineTo(8f); verticalLineTo(4f); horizontalLineTo(1f)
                verticalLineTo(6f); horizontalLineTo(12.17f); curveTo(11.5f, 7.92f, 10.44f, 9.75f, 9f, 11.35f)
                curveTo(8.07f, 10.32f, 7.3f, 9.19f, 6.69f, 8f); horizontalLineTo(4.69f)
                curveTo(5.42f, 9.63f, 6.42f, 11.17f, 7.67f, 12.56f); lineTo(2.58f, 17.58f); lineTo(4f, 19f)
                lineTo(9f, 14f); lineTo(12.11f, 17.11f); lineTo(12.87f, 15.07f); close()
                moveTo(18.5f, 10f); horizontalLineTo(16.5f); lineTo(12f, 22f); horizontalLineTo(14f)
                lineTo(15.12f, 19f); horizontalLineTo(19.87f); lineTo(21f, 22f); horizontalLineTo(23f)
                lineTo(18.5f, 10f); close()
                moveTo(15.88f, 17f); lineTo(17.5f, 12.67f); lineTo(19.12f, 17f); horizontalLineTo(15.88f); close()
            }
        }
    }

    val Globe: ImageVector by lazy {
        vector("Globe") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f); curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f); curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f); curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f); close()
                moveTo(11f, 19.93f); curveTo(7.05f, 19.44f, 4f, 16.08f, 4f, 12f); curveTo(4f, 11.38f, 4.08f, 10.79f, 4.21f, 10.21f)
                lineTo(9f, 15f); verticalLineTo(16f); curveTo(9f, 17.1f, 9.9f, 18f, 11f, 18f); verticalLineTo(19.93f); close()
                moveTo(17.9f, 17.39f); curveTo(17.64f, 16.58f, 16.9f, 16f, 16f, 16f); horizontalLineTo(15f)
                verticalLineTo(13f); curveTo(15f, 12.45f, 14.55f, 12f, 14f, 12f); horizontalLineTo(8f); verticalLineTo(10f)
                horizontalLineTo(10f); curveTo(10.55f, 10f, 11f, 9.55f, 11f, 9f); verticalLineTo(7f); horizontalLineTo(13f)
                curveTo(14.1f, 7f, 15f, 6.1f, 15f, 5f); verticalLineTo(4.59f)
                curveTo(17.93f, 5.78f, 20f, 8.65f, 20f, 12f); curveTo(20f, 14.08f, 19.2f, 15.97f, 17.9f, 17.39f); close()
            }
        }
    }

    val Paste: ImageVector by lazy {
        vector("Paste") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(19f, 2f); horizontalLineTo(14.82f)
                curveTo(14.4f, 0.84f, 13.3f, 0f, 12f, 0f)
                curveTo(10.7f, 0f, 9.6f, 0.84f, 9.18f, 2f); horizontalLineTo(5f)
                curveTo(3.9f, 2f, 3f, 2.9f, 3f, 4f); verticalLineTo(20f)
                curveTo(3f, 21.1f, 3.9f, 22f, 5f, 22f); horizontalLineTo(19f)
                curveTo(20.1f, 22f, 21f, 21.1f, 21f, 20f); verticalLineTo(4f)
                curveTo(21f, 2.9f, 20.1f, 2f, 19f, 2f); close()
                moveTo(12f, 2f); curveTo(12.55f, 2f, 13f, 2.45f, 13f, 3f)
                curveTo(13f, 3.55f, 12.55f, 4f, 12f, 4f); curveTo(11.45f, 4f, 11f, 3.55f, 11f, 3f)
                curveTo(11f, 2.45f, 11.45f, 2f, 12f, 2f); close()
                moveTo(19f, 20f); horizontalLineTo(5f); verticalLineTo(4f); horizontalLineTo(7f)
                verticalLineTo(7f); horizontalLineTo(17f); verticalLineTo(4f); horizontalLineTo(19f)
                verticalLineTo(20f); close()
            }
        }
    }

    val FileDoc: ImageVector by lazy {
        vector("FileDoc") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(14f, 2f); horizontalLineTo(6f); curveTo(4.9f, 2f, 4f, 2.9f, 4f, 4f)
                verticalLineTo(20f); curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f); horizontalLineTo(18f)
                curveTo(19.1f, 22f, 20f, 21.1f, 20f, 20f); verticalLineTo(8f); lineTo(14f, 2f); close()
                moveTo(16f, 18f); horizontalLineTo(8f); verticalLineTo(16f); horizontalLineTo(16f); verticalLineTo(18f); close()
                moveTo(16f, 14f); horizontalLineTo(8f); verticalLineTo(12f); horizontalLineTo(16f); verticalLineTo(14f); close()
                moveTo(13f, 9f); verticalLineTo(3.5f); lineTo(18.5f, 9f); horizontalLineTo(13f); close()
            }
        }
    }

    val VideoFile: ImageVector by lazy {
        vector("VideoFile") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(17f, 10.5f); verticalLineTo(7f); curveTo(17f, 6.45f, 16.55f, 6f, 16f, 6f)
                horizontalLineTo(4f); curveTo(3.45f, 6f, 3f, 6.45f, 3f, 7f); verticalLineTo(17f)
                curveTo(3f, 17.55f, 3.45f, 18f, 4f, 18f); horizontalLineTo(16f)
                curveTo(16.55f, 18f, 17f, 17.55f, 17f, 17f); verticalLineTo(13.5f)
                lineTo(21f, 17.5f); verticalLineTo(6.5f); lineTo(17f, 10.5f); close()
            }
        }
    }

    val AudioFile: ImageVector by lazy {
        vector("AudioFile") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 3f); verticalLineTo(13.55f)
                curveTo(11.41f, 13.21f, 10.73f, 13f, 10f, 13f)
                curveTo(7.79f, 13f, 6f, 14.79f, 6f, 17f); curveTo(6f, 19.21f, 7.79f, 21f, 10f, 21f)
                curveTo(12.21f, 21f, 14f, 19.21f, 14f, 17f); verticalLineTo(7f); horizontalLineTo(18f)
                verticalLineTo(3f); horizontalLineTo(12f); close()
            }
        }
    }

    val ArchiveFile: ImageVector by lazy {
        vector("ArchiveFile") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(20f, 6f); horizontalLineTo(12f); lineTo(10f, 4f); horizontalLineTo(4f)
                curveTo(2.9f, 4f, 2f, 4.9f, 2f, 6f); verticalLineTo(18f)
                curveTo(2f, 19.1f, 2.9f, 20f, 4f, 20f); horizontalLineTo(20f)
                curveTo(21.1f, 20f, 22f, 19.1f, 22f, 18f); verticalLineTo(8f)
                curveTo(22f, 6.9f, 21.1f, 6f, 20f, 6f); close()
                moveTo(14f, 16f); horizontalLineTo(12f); verticalLineTo(14f); horizontalLineTo(14f); verticalLineTo(16f); close()
                moveTo(14f, 12f); horizontalLineTo(12f); verticalLineTo(10f); horizontalLineTo(14f); verticalLineTo(12f); close()
            }
        }
    }

    private inline fun vector(
        name: String,
        block: ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(block).build()
}
