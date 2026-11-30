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
                moveTo(12f, 2f)
                lineTo(4f, 5f)
                verticalLineTo(11.09f)
                curveTo(4f, 16.14f, 7.41f, 20.85f, 12f, 22f)
                curveTo(16.59f, 20.85f, 20f, 16.14f, 20f, 11.09f)
                verticalLineTo(5f)
                lineTo(12f, 2f)
                close()
                moveTo(10.9f, 15.54f)
                lineTo(7.4f, 12.04f)
                lineTo(8.81f, 10.63f)
                lineTo(10.9f, 12.71f)
                lineTo(15.19f, 8.42f)
                lineTo(16.6f, 9.83f)
                lineTo(10.9f, 15.54f)
                close()
            }
        }
    }

    val Desktop: ImageVector by lazy {
        vector("Desktop") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(21f, 2f)
                horizontalLineTo(3f)
                curveTo(1.9f, 2f, 1f, 2.9f, 1f, 4f)
                verticalLineTo(16f)
                curveTo(1f, 17.1f, 1.9f, 18f, 3f, 18f)
                horizontalLineTo(10f)
                lineTo(8f, 21f)
                verticalLineTo(22f)
                horizontalLineTo(16f)
                verticalLineTo(21f)
                lineTo(14f, 18f)
                horizontalLineTo(21f)
                curveTo(22.1f, 18f, 23f, 17.1f, 23f, 16f)
                verticalLineTo(4f)
                curveTo(23f, 2.9f, 22.1f, 2f, 21f, 2f)
                close()
                moveTo(21f, 16f)
                horizontalLineTo(3f)
                verticalLineTo(4f)
                horizontalLineTo(21f)
                verticalLineTo(16f)
                close()
            }
        }
    }

    val Incognito: ImageVector by lazy {
        vector("Incognito") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 4f)
                curveTo(9.5f, 4f, 8.2f, 5.2f, 7.6f, 7f)
                lineTo(6.2f, 10.5f)
                horizontalLineTo(17.8f)
                lineTo(16.4f, 7f)
                curveTo(15.8f, 5.2f, 14.5f, 4f, 12f, 4f)
                close()
                moveTo(3f, 12f)
                horizontalLineTo(21f)
                verticalLineTo(13.8f)
                horizontalLineTo(3f)
                close()
                moveTo(7.5f, 15.2f)
                curveTo(5.8f, 15.2f, 4.5f, 16.5f, 4.5f, 18.2f)
                curveTo(4.5f, 19.9f, 5.8f, 21.2f, 7.5f, 21.2f)
                curveTo(9.1f, 21.2f, 10.4f, 20f, 10.5f, 18.5f)
                horizontalLineTo(13.5f)
                curveTo(13.6f, 20f, 14.9f, 21.2f, 16.5f, 21.2f)
                curveTo(18.2f, 21.2f, 19.5f, 19.9f, 19.5f, 18.2f)
                curveTo(19.5f, 16.5f, 18.2f, 15.2f, 16.5f, 15.2f)
                curveTo(15f, 15.2f, 13.8f, 16.2f, 13.5f, 17.5f)
                horizontalLineTo(10.5f)
                curveTo(10.2f, 16.2f, 9f, 15.2f, 7.5f, 15.2f)
                close()
            }
        }
    }

    val Share: ImageVector by lazy {
        vector("Share") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(18f, 16.08f)
                curveTo(17.24f, 16.08f, 16.56f, 16.38f, 16.04f, 16.85f)
                lineTo(8.91f, 12.7f)
                curveTo(8.96f, 12.47f, 9f, 12.24f, 9f, 12f)
                curveTo(9f, 11.76f, 8.96f, 11.53f, 8.91f, 11.3f)
                lineTo(15.96f, 7.19f)
                curveTo(16.5f, 7.69f, 17.21f, 8f, 18f, 8f)
                curveTo(19.66f, 8f, 21f, 6.66f, 21f, 5f)
                curveTo(21f, 3.34f, 19.66f, 2f, 18f, 2f)
                curveTo(16.34f, 2f, 15f, 3.34f, 15f, 5f)
                curveTo(15f, 5.24f, 15.04f, 5.47f, 15.09f, 5.7f)
                lineTo(8.04f, 9.81f)
                curveTo(7.5f, 9.31f, 6.79f, 9f, 6f, 9f)
                curveTo(4.34f, 9f, 3f, 10.34f, 3f, 12f)
                curveTo(3f, 13.66f, 4.34f, 15f, 6f, 15f)
                curveTo(6.79f, 15f, 7.5f, 14.69f, 8.04f, 14.19f)
                lineTo(15.16f, 18.35f)
                curveTo(15.11f, 18.56f, 15.08f, 18.78f, 15.08f, 19f)
                curveTo(15.08f, 20.61f, 16.39f, 21.92f, 18f, 21.92f)
                curveTo(19.61f, 21.92f, 20.92f, 20.61f, 20.92f, 19f)
                curveTo(20.92f, 17.39f, 19.61f, 16.08f, 18f, 16.08f)
                close()
            }
        }
    }

    val Copy: ImageVector by lazy {
        vector("Copy") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(16f, 1f)
                horizontalLineTo(4f)
                curveTo(2.9f, 1f, 2f, 1.9f, 2f, 3f)
                verticalLineTo(17f)
                horizontalLineTo(4f)
                verticalLineTo(3f)
                horizontalLineTo(16f)
                verticalLineTo(1f)
                close()
                moveTo(19f, 5f)
                horizontalLineTo(8f)
                curveTo(6.9f, 5f, 6f, 5.9f, 6f, 7f)
                verticalLineTo(21f)
                curveTo(6f, 22.1f, 6.9f, 23f, 8f, 23f)
                horizontalLineTo(19f)
                curveTo(20.1f, 23f, 21f, 22.1f, 21f, 21f)
                verticalLineTo(7f)
                curveTo(21f, 5.9f, 20.1f, 5f, 19f, 5f)
                close()
                moveTo(19f, 21f)
                horizontalLineTo(8f)
                verticalLineTo(7f)
                horizontalLineTo(19f)
                verticalLineTo(21f)
                close()
            }
        }
    }

    val Settings: ImageVector by lazy {
        vector("Settings") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(19.14f, 12.94f)
                curveTo(19.18f, 12.64f, 19.2f, 12.33f, 19.2f, 12f)
                curveTo(19.2f, 11.68f, 19.18f, 11.36f, 19.13f, 11.06f)
                lineTo(21.16f, 9.48f)
                curveTo(21.34f, 9.34f, 21.39f, 9.07f, 21.28f, 8.87f)
                lineTo(19.36f, 5.55f)
                curveTo(19.24f, 5.33f, 18.99f, 5.26f, 18.77f, 5.33f)
                lineTo(16.38f, 6.29f)
                curveTo(15.88f, 5.91f, 15.35f, 5.59f, 14.76f, 5.35f)
                lineTo(14.4f, 2.81f)
                curveTo(14.36f, 2.57f, 14.16f, 2.4f, 13.92f, 2.4f)
                horizontalLineTo(10.08f)
                curveTo(9.84f, 2.4f, 9.64f, 2.57f, 9.6f, 2.81f)
                lineTo(9.24f, 5.35f)
                curveTo(8.65f, 5.59f, 8.12f, 5.92f, 7.62f, 6.29f)
                lineTo(5.23f, 5.33f)
                curveTo(5.01f, 5.25f, 4.76f, 5.33f, 4.64f, 5.55f)
                lineTo(2.72f, 8.87f)
                curveTo(2.6f, 9.08f, 2.66f, 9.34f, 2.84f, 9.48f)
                lineTo(4.87f, 11.06f)
                curveTo(4.82f, 11.36f, 4.8f, 11.69f, 4.8f, 12f)
                curveTo(4.8f, 12.31f, 4.82f, 12.64f, 4.87f, 12.94f)
                lineTo(2.84f, 14.52f)
                curveTo(2.66f, 14.66f, 2.61f, 14.93f, 2.72f, 15.13f)
                lineTo(4.64f, 18.45f)
                curveTo(4.76f, 18.67f, 5.01f, 18.74f, 5.23f, 18.67f)
                lineTo(7.62f, 17.71f)
                curveTo(8.12f, 18.09f, 8.65f, 18.41f, 9.24f, 18.65f)
                lineTo(9.6f, 21.19f)
                curveTo(9.64f, 21.43f, 9.84f, 21.6f, 10.08f, 21.6f)
                horizontalLineTo(13.92f)
                curveTo(14.16f, 21.6f, 14.36f, 21.43f, 14.4f, 21.19f)
                lineTo(14.76f, 18.65f)
                curveTo(15.35f, 18.41f, 15.88f, 18.09f, 16.38f, 17.71f)
                lineTo(18.77f, 18.67f)
                curveTo(18.99f, 18.75f, 19.24f, 18.67f, 19.36f, 18.45f)
                lineTo(21.28f, 15.13f)
                curveTo(21.4f, 14.91f, 21.34f, 14.66f, 21.16f, 14.52f)
                lineTo(19.14f, 12.94f)
                close()
                moveTo(12f, 15.6f)
                curveTo(10.01f, 15.6f, 8.4f, 13.99f, 8.4f, 12f)
                curveTo(8.4f, 10.01f, 10.01f, 8.4f, 12f, 8.4f)
                curveTo(13.99f, 8.4f, 15.6f, 10.01f, 15.6f, 12f)
                curveTo(15.6f, 13.99f, 13.99f, 15.6f, 12f, 15.6f)
                close()
            }
        }
    }

    val FindInPage: ImageVector by lazy {
        vector("FindInPage") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(20f, 19.59f)
                verticalLineTo(8f)
                lineTo(14f, 2f)
                horizontalLineTo(6f)
                curveTo(4.9f, 2f, 4f, 2.9f, 4f, 4f)
                verticalLineTo(20f)
                curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f)
                horizontalLineTo(18f)
                curveTo(18.45f, 22f, 18.85f, 21.85f, 19.19f, 21.6f)
                lineTo(14.76f, 17.17f)
                curveTo(13.96f, 17.69f, 13.02f, 18f, 12f, 18f)
                curveTo(9.24f, 18f, 7f, 15.76f, 7f, 13f)
                curveTo(7f, 10.24f, 9.24f, 8f, 12f, 8f)
                curveTo(14.76f, 8f, 17f, 10.24f, 17f, 13f)
                curveTo(17f, 14.02f, 16.69f, 14.96f, 16.17f, 15.75f)
                lineTo(20f, 19.59f)
                close()
                moveTo(9f, 13f)
                curveTo(9f, 14.66f, 10.34f, 16f, 12f, 16f)
                curveTo(13.66f, 16f, 15f, 14.66f, 15f, 13f)
                curveTo(15f, 11.34f, 13.66f, 10f, 12f, 10f)
                curveTo(10.34f, 10f, 9f, 11.34f, 9f, 13f)
                close()
            }
        }
    }

    val Home: ImageVector by lazy {
        vector("Home") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(10f, 20f)
                verticalLineTo(14f)
                horizontalLineTo(14f)
                verticalLineTo(20f)
                horizontalLineTo(19f)
                verticalLineTo(12f)
                horizontalLineTo(22f)
                lineTo(12f, 3f)
                lineTo(2f, 12f)
                horizontalLineTo(5f)
                verticalLineTo(20f)
                close()
            }
        }
    }

    val Grid: ImageVector by lazy {
        vector("Grid") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(3f, 3f)
                horizontalLineTo(11f)
                verticalLineTo(11f)
                horizontalLineTo(3f)
                close()
                moveTo(13f, 3f)
                horizontalLineTo(21f)
                verticalLineTo(11f)
                horizontalLineTo(13f)
                close()
                moveTo(3f, 13f)
                horizontalLineTo(11f)
                verticalLineTo(21f)
                horizontalLineTo(3f)
                close()
                moveTo(13f, 13f)
                horizontalLineTo(21f)
                verticalLineTo(21f)
                horizontalLineTo(13f)
                close()
            }
        }
    }

    val ListView: ImageVector by lazy {
        vector("ListView") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(3f, 5f)
                horizontalLineTo(21f)
                verticalLineTo(8f)
                horizontalLineTo(3f)
                close()
                moveTo(3f, 10.5f)
                horizontalLineTo(21f)
                verticalLineTo(13.5f)
                horizontalLineTo(3f)
                close()
                moveTo(3f, 16f)
                horizontalLineTo(21f)
                verticalLineTo(19f)
                horizontalLineTo(3f)
                close()
            }
        }
    }

    val ChevronUp: ImageVector by lazy {
        vector("ChevronUp") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(7.41f, 15.41f)
                lineTo(12f, 10.83f)
                lineTo(16.59f, 15.41f)
                lineTo(18f, 14f)
                lineTo(12f, 8f)
                lineTo(6f, 14f)
                close()
            }
        }
    }

    val ChevronDown: ImageVector by lazy {
        vector("ChevronDown") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(7.41f, 8.59f)
                lineTo(12f, 13.17f)
                lineTo(16.59f, 8.59f)
                lineTo(18f, 10f)
                lineTo(12f, 16f)
                lineTo(6f, 10f)
                close()
            }
        }
    }

    val Delete: ImageVector by lazy {
        vector("Delete") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6f, 19f)
                curveTo(6f, 20.1f, 6.9f, 21f, 8f, 21f)
                horizontalLineTo(16f)
                curveTo(17.1f, 21f, 18f, 20.1f, 18f, 19f)
                verticalLineTo(7f)
                horizontalLineTo(6f)
                verticalLineTo(19f)
                close()
                moveTo(19f, 4f)
                horizontalLineTo(15.5f)
                lineTo(14.5f, 3f)
                horizontalLineTo(9.5f)
                lineTo(8.5f, 4f)
                horizontalLineTo(5f)
                verticalLineTo(6f)
                horizontalLineTo(19f)
                verticalLineTo(4f)
                close()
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
