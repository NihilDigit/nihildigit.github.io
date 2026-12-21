package dev.nihildigit.portfolio.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object PortfolioIcons {
    private fun icon(
        name: String,
        block: ImageVector.Builder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(block).build()

    val ProjectsOutlined: ImageVector = icon("ProjectsOutlined") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(4f, 5f); horizontalLineTo(11f); verticalLineTo(12f); horizontalLineTo(4f); close()
            moveTo(6f, 7f); verticalLineTo(10f); horizontalLineTo(9f); verticalLineTo(7f); close()
            moveTo(13f, 5f); horizontalLineTo(20f); verticalLineTo(9f); horizontalLineTo(13f); close()
            moveTo(15f, 7f); verticalLineTo(7.5f); horizontalLineTo(18f); verticalLineTo(7f); close()
            moveTo(4f, 14f); horizontalLineTo(11f); verticalLineTo(19f); horizontalLineTo(4f); close()
            moveTo(6f, 16f); verticalLineTo(17f); horizontalLineTo(9f); verticalLineTo(16f); close()
            moveTo(13f, 11f); horizontalLineTo(20f); verticalLineTo(19f); horizontalLineTo(13f); close()
            moveTo(15f, 13f); verticalLineTo(17f); horizontalLineTo(18f); verticalLineTo(13f); close()
        }
    }

    val ProjectsFilled: ImageVector = icon("ProjectsFilled") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(4f, 5f); horizontalLineTo(11f); verticalLineTo(12f); horizontalLineTo(4f); close()
            moveTo(13f, 5f); horizontalLineTo(20f); verticalLineTo(9f); horizontalLineTo(13f); close()
            moveTo(4f, 14f); horizontalLineTo(11f); verticalLineTo(19f); horizontalLineTo(4f); close()
            moveTo(13f, 11f); horizontalLineTo(20f); verticalLineTo(19f); horizontalLineTo(13f); close()
        }
    }

    val OpenSourceOutlined: ImageVector = icon("OpenSourceOutlined") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(7f, 4f); horizontalLineTo(9f); verticalLineTo(14.17f)
            lineTo(14.59f, 8.59f); lineTo(16f, 10f); lineTo(9f, 17f); verticalLineTo(20f); horizontalLineTo(7f); close()
            moveTo(15f, 4f); horizontalLineTo(19f); verticalLineTo(8f); horizontalLineTo(15f); close()
            moveTo(16.5f, 5.5f); verticalLineTo(6.5f); horizontalLineTo(17.5f); verticalLineTo(5.5f); close()
        }
    }

    val OpenSourceFilled: ImageVector = icon("OpenSourceFilled") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(6.5f, 4f); horizontalLineTo(9.5f); verticalLineTo(13.5f)
            lineTo(15f, 8f); lineTo(17f, 10f); lineTo(9.5f, 17.5f); verticalLineTo(20f); horizontalLineTo(6.5f); close()
            moveTo(14.5f, 4f); horizontalLineTo(19.5f); verticalLineTo(9f); horizontalLineTo(14.5f); close()
        }
    }

    val PapersOutlined: ImageVector = icon("PapersOutlined") {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
            moveTo(5f, 3f); horizontalLineTo(15f); lineTo(19f, 7f); verticalLineTo(21f); horizontalLineTo(5f); close()
            moveTo(7f, 5f); verticalLineTo(19f); horizontalLineTo(17f); verticalLineTo(8f); horizontalLineTo(14f); verticalLineTo(5f); close()
            moveTo(8.5f, 11f); horizontalLineTo(15.5f); verticalLineTo(12.6f); horizontalLineTo(8.5f); close()
            moveTo(8.5f, 14.5f); horizontalLineTo(13.5f); verticalLineTo(16.1f); horizontalLineTo(8.5f); close()
        }
    }

    val PapersFilled: ImageVector = icon("PapersFilled") {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
            moveTo(5f, 3f); horizontalLineTo(14.5f); lineTo(19f, 7.5f); verticalLineTo(21f); horizontalLineTo(5f); close()
            moveTo(13.5f, 4.8f); verticalLineTo(8.5f); horizontalLineTo(17.2f); close()
            moveTo(8.5f, 11.5f); horizontalLineTo(15.5f); verticalLineTo(13.1f); horizontalLineTo(8.5f); close()
            moveTo(8.5f, 15f); horizontalLineTo(13.5f); verticalLineTo(16.6f); horizontalLineTo(8.5f); close()
        }
    }

    val AboutOutlined: ImageVector = icon("AboutOutlined") {
        addPath(
            pathData = addPathNodes(
                "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2z" +
                    "M12,4c4.41,0 8,3.59 8,8 0,1.85 -0.63,3.55 -1.69,4.9 -1.42,-1.74 -3.9,-2.9 -6.31,-2.9s-4.89,1.16 -6.31,2.9C4.63,15.55 4,13.85 4,12 4,7.59 7.59,4 12,4z" +
                    "M12,6.5c-1.93,0 -3.5,1.57 -3.5,3.5s1.57,3.5 3.5,3.5 3.5,-1.57 3.5,-3.5 -1.57,-3.5 -3.5,-3.5z" +
                    "M12,8.3c0.94,0 1.7,0.76 1.7,1.7s-0.76,1.7 -1.7,1.7 -1.7,-0.76 -1.7,-1.7 0.76,-1.7 1.7,-1.7z" +
                    "M12,20c-1.84,0 -3.54,-0.63 -4.89,-1.68 1.07,-1.36 2.86,-2.32 4.89,-2.32s3.82,0.96 4.89,2.32C15.54,19.37 13.84,20 12,20z",
            ),
            fill = SolidColor(Color.Black),
            pathFillType = PathFillType.EvenOdd,
        )
    }

    val AboutFilled: ImageVector = icon("AboutFilled") {
        addPath(
            pathData = addPathNodes(
                "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2z" +
                    "M12,6c1.93,0 3.5,1.57 3.5,3.5S13.93,13 12,13s-3.5,-1.57 -3.5,-3.5S10.07,6 12,6z" +
                    "M12,20c-2.03,0 -4.43,-0.82 -6.14,-2.88 1.66,-1.73 3.99,-2.62 6.14,-2.62s4.48,0.89 6.14,2.62C16.43,19.18 14.03,20 12,20z",
            ),
            fill = SolidColor(Color.Black),
            pathFillType = PathFillType.EvenOdd,
        )
    }

    val ArrowOutward: ImageVector = icon("ArrowOutward") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(6.4f, 18f); lineTo(5f, 16.6f); lineTo(14.6f, 7f)
            horizontalLineTo(6f); verticalLineTo(5f); horizontalLineTo(18f)
            verticalLineTo(17f); horizontalLineTo(16f); verticalLineTo(8.4f); close()
        }
    }

    val Award: ImageVector = icon("Award") {
        addPath(
            pathData = addPathNodes(
                "M12,2C8.69,2 6,4.69 6,8c0,2.22 1.21,4.15 3,5.19V22l3,-1.5L15,22v-8.81c1.79,-1.04 3,-2.97 3,-5.19 0,-3.31 -2.69,-6 -6,-6z" +
                    "M12,4c2.21,0 4,1.79 4,4s-1.79,4 -4,4 -4,-1.79 -4,-4 1.79,-4 4,-4z" +
                    "M11,13.92c0.33,0.05 0.66,0.08 1,0.08s0.67,-0.03 1,-0.08v5.28l-1,-0.5 -1,0.5v-5.28z",
            ),
            fill = SolidColor(Color.Black),
            pathFillType = PathFillType.EvenOdd,
        )
    }

    val ArrowDropDown: ImageVector = icon("ArrowDropDown") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(7f, 10f); lineTo(12f, 15f); lineTo(17f, 10f); close()
        }
    }

    val Star: ImageVector = icon("Star") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 2.5f); lineTo(14.9f, 8.6f); lineTo(21.6f, 9.5f)
            lineTo(16.7f, 14.2f); lineTo(17.9f, 20.9f); lineTo(12f, 17.7f)
            lineTo(6.1f, 20.9f); lineTo(7.3f, 14.2f); lineTo(2.4f, 9.5f)
            lineTo(9.1f, 8.6f); close()
        }
    }

    val DarkMode: ImageVector = icon("DarkMode") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12.3f, 3.2f)
            curveTo(8.1f, 3.4f, 4.7f, 6.9f, 4.7f, 11.2f)
            curveTo(4.7f, 15.6f, 8.3f, 19.2f, 12.7f, 19.2f)
            curveTo(16.2f, 19.2f, 19.2f, 17f, 20.3f, 13.8f)
            curveTo(19.6f, 14f, 18.9f, 14.1f, 18.1f, 14.1f)
            curveTo(14.2f, 14.1f, 11.1f, 11f, 11.1f, 7.1f)
            curveTo(11.1f, 5.7f, 11.5f, 4.3f, 12.3f, 3.2f)
            close()
        }
    }

    val LightMode: ImageVector = icon("LightMode") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 7f)
            curveTo(14.76f, 7f, 17f, 9.24f, 17f, 12f)
            curveTo(17f, 14.76f, 14.76f, 17f, 12f, 17f)
            curveTo(9.24f, 17f, 7f, 14.76f, 7f, 12f)
            curveTo(7f, 9.24f, 9.24f, 7f, 12f, 7f)
            close()
            moveTo(11f, 1.5f); horizontalLineTo(13f); verticalLineTo(4.5f); horizontalLineTo(11f); close()
            moveTo(11f, 19.5f); horizontalLineTo(13f); verticalLineTo(22.5f); horizontalLineTo(11f); close()
            moveTo(1.5f, 11f); horizontalLineTo(4.5f); verticalLineTo(13f); horizontalLineTo(1.5f); close()
            moveTo(19.5f, 11f); horizontalLineTo(22.5f); verticalLineTo(13f); horizontalLineTo(19.5f); close()
        }
    }

    val SidebarToggle: ImageVector = icon("SidebarToggle") {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
            moveTo(3f, 4f); horizontalLineTo(21f); verticalLineTo(20f); horizontalLineTo(3f); close()
            moveTo(5f, 6f); verticalLineTo(18f); horizontalLineTo(9f); verticalLineTo(6f); close()
            moveTo(11f, 6f); verticalLineTo(18f); horizontalLineTo(19f); verticalLineTo(6f); close()
        }
    }

    val Copy: ImageVector = icon("Copy") {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
            moveTo(8f, 3f); horizontalLineTo(19f); verticalLineTo(16f); horizontalLineTo(8f); close()
            moveTo(10f, 5f); verticalLineTo(14f); horizontalLineTo(17f); verticalLineTo(5f); close()
            moveTo(4f, 7f); horizontalLineTo(6f); verticalLineTo(19f); horizontalLineTo(16f); verticalLineTo(21f); horizontalLineTo(4f); close()
        }
    }

    val Close: ImageVector = icon("Close") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(6.4f, 5f); lineTo(12f, 10.6f); lineTo(17.6f, 5f); lineTo(19f, 6.4f)
            lineTo(13.4f, 12f); lineTo(19f, 17.6f); lineTo(17.6f, 19f); lineTo(12f, 13.4f)
            lineTo(6.4f, 19f); lineTo(5f, 17.6f); lineTo(10.6f, 12f); lineTo(5f, 6.4f); close()
        }
    }

    val ArrowBack: ImageVector = icon("ArrowBack") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(20f, 11f); horizontalLineTo(7.83f); lineTo(13.42f, 5.41f)
            lineTo(12f, 4f); lineTo(4f, 12f); lineTo(12f, 20f)
            lineTo(13.41f, 18.59f); lineTo(7.83f, 13f); horizontalLineTo(20f); close()
        }
    }

    val ArrowForward: ImageVector = icon("ArrowForward") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 4f); lineTo(10.59f, 5.41f); lineTo(16.17f, 11f)
            horizontalLineTo(4f); verticalLineTo(13f); horizontalLineTo(16.17f)
            lineTo(10.59f, 18.59f); lineTo(12f, 20f); lineTo(20f, 12f); close()
        }
    }

    val Check: ImageVector = icon("Check") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(9.55f, 18f); lineTo(3.85f, 12.3f); lineTo(5.275f, 10.875f)
            lineTo(9.55f, 15.15f); lineTo(18.725f, 5.975f); lineTo(20.15f, 7.4f); close()
        }
    }

    val GitFork: ImageVector = icon("GitFork") {
        path(fill = SolidColor(Color.Black)) {
            // Left branch node (6, 6) -> stem down to (6, 18) -> bottom node (6, 18)
            moveTo(6f, 3.5f)
            curveTo(7.38f, 3.5f, 8.5f, 4.62f, 8.5f, 6f)
            curveTo(8.5f, 7.04f, 7.87f, 7.93f, 6.97f, 8.31f)
            verticalLineTo(11f)
            horizontalLineTo(15.03f)
            curveTo(15.57f, 11f, 16f, 10.57f, 16f, 10.03f)
            verticalLineTo(8.31f)
            curveTo(15.1f, 7.93f, 14.5f, 7.04f, 14.5f, 6f)
            curveTo(14.5f, 4.62f, 15.62f, 3.5f, 17f, 3.5f)
            curveTo(18.38f, 3.5f, 19.5f, 4.62f, 19.5f, 6f)
            curveTo(19.5f, 7.04f, 18.87f, 7.93f, 17.97f, 8.31f)
            verticalLineTo(10.03f)
            curveTo(17.97f, 11.67f, 16.64f, 13f, 15f, 13f)
            horizontalLineTo(12.5f)
            verticalLineTo(15.69f)
            curveTo(13.4f, 16.07f, 14f, 16.96f, 14f, 18f)
            curveTo(14f, 19.38f, 12.88f, 20.5f, 11.5f, 20.5f)
            curveTo(10.12f, 20.5f, 9f, 19.38f, 9f, 18f)
            curveTo(9f, 16.96f, 9.63f, 16.07f, 10.53f, 15.69f)
            verticalLineTo(13f)
            horizontalLineTo(7f)
            curveTo(5.9f, 13f, 5.03f, 12.1f, 5.03f, 11f)
            verticalLineTo(8.31f)
            curveTo(4.13f, 7.93f, 3.5f, 7.04f, 3.5f, 6f)
            curveTo(3.5f, 4.62f, 4.62f, 3.5f, 6f, 3.5f)
            close()
        }
    }

    val IssueClosed: ImageVector = icon("IssueClosed") {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
            curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
            curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
            close()
            moveTo(12f, 4f)
            curveTo(16.41f, 4f, 20f, 7.59f, 20f, 12f)
            curveTo(20f, 16.41f, 16.41f, 20f, 12f, 20f)
            curveTo(7.59f, 20f, 4f, 16.41f, 4f, 12f)
            curveTo(4f, 7.59f, 7.59f, 4f, 12f, 4f)
            close()
            moveTo(16.24f, 8.76f)
            lineTo(10.75f, 14.25f)
            lineTo(7.76f, 11.26f)
            lineTo(6.35f, 12.67f)
            lineTo(10.75f, 17.07f)
            lineTo(17.65f, 10.17f)
            close()
        }
    }

    val Download: ImageVector = icon("Download") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(11f, 4f); horizontalLineTo(13f); verticalLineTo(12.17f)
            lineTo(15.59f, 9.59f); lineTo(17f, 11f); lineTo(12f, 16f); lineTo(7f, 11f)
            lineTo(8.41f, 9.59f); lineTo(11f, 12.17f); close()
            moveTo(5f, 18f); horizontalLineTo(19f); verticalLineTo(20f); horizontalLineTo(5f); close()
        }
    }

    val GitMerge: ImageVector = icon("GitMerge") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(7f, 3.5f)
            curveTo(8.38f, 3.5f, 9.5f, 4.62f, 9.5f, 6f)
            curveTo(9.5f, 6.96f, 8.96f, 7.79f, 8.16f, 8.21f)
            curveTo(8.62f, 10.45f, 10.4f, 12f, 12.8f, 12f)
            horizontalLineTo(14.6f)
            curveTo(15.02f, 11.12f, 15.93f, 10.5f, 17f, 10.5f)
            curveTo(18.38f, 10.5f, 19.5f, 11.62f, 19.5f, 13f)
            curveTo(19.5f, 14.38f, 18.38f, 15.5f, 17f, 15.5f)
            curveTo(15.93f, 15.5f, 15.02f, 14.88f, 14.6f, 14f)
            horizontalLineTo(12.8f)
            curveTo(10.72f, 14f, 8.95f, 13.06f, 8f, 11.6f)
            verticalLineTo(15.79f)
            curveTo(8.88f, 16.21f, 9.5f, 17.04f, 9.5f, 18f)
            curveTo(9.5f, 19.38f, 8.38f, 20.5f, 7f, 20.5f)
            curveTo(5.62f, 20.5f, 4.5f, 19.38f, 4.5f, 18f)
            curveTo(4.5f, 17.04f, 5.12f, 16.21f, 6f, 15.79f)
            verticalLineTo(8.21f)
            curveTo(5.12f, 7.79f, 4.5f, 6.96f, 4.5f, 6f)
            curveTo(4.5f, 4.62f, 5.62f, 3.5f, 7f, 3.5f)
            close()
        }
    }

    val GitHub: ImageVector = icon("GitHub") {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
            moveTo(12f, 2f)
            curveTo(6.475f, 2f, 2f, 6.475f, 2f, 12f)
            curveTo(2f, 16.425f, 4.8625f, 20.1625f, 8.8375f, 21.4875f)
            curveTo(9.3375f, 21.575f, 9.525f, 21.275f, 9.525f, 21.0125f)
            curveTo(9.525f, 20.775f, 9.5125f, 19.9875f, 9.5125f, 19.15f)
            curveTo(7f, 19.6125f, 6.35f, 18.5375f, 6.15f, 17.975f)
            curveTo(6.0375f, 17.6875f, 5.55f, 16.8f, 5.125f, 16.5625f)
            curveTo(4.775f, 16.375f, 4.275f, 15.9125f, 5.1125f, 15.9f)
            curveTo(5.9f, 15.8875f, 6.4625f, 16.625f, 6.65f, 16.925f)
            curveTo(7.55f, 18.4375f, 8.9875f, 18.0125f, 9.5625f, 17.75f)
            curveTo(9.65f, 17.1f, 9.9125f, 16.6625f, 10.2f, 16.4125f)
            curveTo(7.975f, 16.1625f, 5.65f, 15.3f, 5.65f, 11.475f)
            curveTo(5.65f, 10.3875f, 6.0375f, 9.4875f, 6.675f, 8.7875f)
            curveTo(6.575f, 8.5375f, 6.225f, 7.5125f, 6.775f, 6.1375f)
            curveTo(6.775f, 6.1375f, 7.6125f, 5.875f, 9.525f, 7.1625f)
            curveTo(10.325f, 6.9375f, 11.175f, 6.825f, 12.025f, 6.825f)
            curveTo(12.875f, 6.825f, 13.725f, 6.9375f, 14.525f, 7.1625f)
            curveTo(16.4375f, 5.8625f, 17.275f, 6.1375f, 17.275f, 6.1375f)
            curveTo(17.825f, 7.5125f, 17.475f, 8.5375f, 17.375f, 8.7875f)
            curveTo(18.0125f, 9.4875f, 18.4f, 10.375f, 18.4f, 11.475f)
            curveTo(18.4f, 15.3125f, 16.0625f, 16.1625f, 13.8375f, 16.4125f)
            curveTo(14.2f, 16.725f, 14.5125f, 17.325f, 14.5125f, 18.2625f)
            curveTo(14.5125f, 19.6f, 14.5f, 20.675f, 14.5f, 21.0125f)
            curveTo(14.5f, 21.275f, 14.6875f, 21.5875f, 15.1875f, 21.4875f)
            curveTo(19.1375f, 20.1625f, 22f, 16.4125f, 22f, 12f)
            curveTo(22f, 6.475f, 17.525f, 2f, 12f, 2f)
            close()
        }
    }

    val Info: ImageVector = icon("Info") {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
            curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
            curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
            close()
            moveTo(12f, 4f)
            curveTo(16.41f, 4f, 20f, 7.59f, 20f, 12f)
            curveTo(20f, 16.41f, 16.41f, 20f, 12f, 20f)
            curveTo(7.59f, 20f, 4f, 16.41f, 4f, 12f)
            curveTo(4f, 7.59f, 7.59f, 4f, 12f, 4f)
            close()
            moveTo(11f, 7f); horizontalLineTo(13f); verticalLineTo(9f); horizontalLineTo(11f); close()
            moveTo(11f, 11f); horizontalLineTo(13f); verticalLineTo(17f); horizontalLineTo(11f); close()
        }
    }

    val Mail: ImageVector = icon("Mail") {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
            moveTo(4f, 4f)
            horizontalLineTo(20f)
            curveTo(21.1f, 4f, 22f, 4.9f, 22f, 6f)
            verticalLineTo(18f)
            curveTo(22f, 19.1f, 21.1f, 20f, 20f, 20f)
            horizontalLineTo(4f)
            curveTo(2.9f, 20f, 2f, 19.1f, 2f, 18f)
            verticalLineTo(6f)
            curveTo(2f, 4.9f, 2.9f, 4f, 4f, 4f)
            close()
            moveTo(20f, 8f)
            lineTo(12f, 13f)
            lineTo(4f, 8f)
            verticalLineTo(18f)
            horizontalLineTo(20f)
            verticalLineTo(8f)
            close()
            moveTo(12f, 11f)
            lineTo(20f, 6f)
            horizontalLineTo(4f)
            lineTo(12f, 11f)
            close()
        }
    }

    // Exact monochrome brand vector from NihilDigit/piko (ic_launcher_monochrome.xml)
    val PikoBrand: ImageVector = ImageVector.Builder(
        name = "PikoBrand",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 48f,
        viewportHeight = 48f,
    ).apply {
        // Left ear
        path(fill = SolidColor(Color.Black)) {
            moveTo(10.5f, 16.8f)
            curveTo(10.5f, 14.0f, 12.2f, 11.0f, 13.5f, 9.8f)
            curveTo(14.2f, 9.0f, 15.5f, 9.2f, 16.0f, 10.2f)
            lineTo(20.8f, 15.2f)
            close()
        }
        // Right ear
        path(fill = SolidColor(Color.Black)) {
            moveTo(37.5f, 16.8f)
            curveTo(37.5f, 14.0f, 35.8f, 11.0f, 34.5f, 9.8f)
            curveTo(33.8f, 9.0f, 32.5f, 9.2f, 32.0f, 10.2f)
            lineTo(27.2f, 15.2f)
            close()
        }
        // Rounded face outline
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 3.0f,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(15f, 15f)
            horizontalLineTo(33f)
            arcTo(7.5f, 7.5f, 0f, false, true, 40.5f, 22.5f)
            verticalLineTo(32.5f)
            arcTo(7.5f, 7.5f, 0f, false, true, 33f, 40f)
            horizontalLineTo(15f)
            arcTo(7.5f, 7.5f, 0f, false, true, 7.5f, 32.5f)
            verticalLineTo(22.5f)
            arcTo(7.5f, 7.5f, 0f, false, true, 15f, 15f)
            close()
        }
        // Left capsule eye
        path(fill = SolidColor(Color.Black)) {
            moveTo(17.5f, 22.5f)
            arcTo(1.7f, 1.7f, 0f, false, true, 19.2f, 24.2f)
            verticalLineTo(27.0f)
            arcTo(1.7f, 1.7f, 0f, false, true, 17.5f, 28.7f)
            arcTo(1.7f, 1.7f, 0f, false, true, 15.8f, 27.0f)
            verticalLineTo(24.2f)
            arcTo(1.7f, 1.7f, 0f, false, true, 17.5f, 22.5f)
            close()
        }
        // Right capsule eye
        path(fill = SolidColor(Color.Black)) {
            moveTo(30.5f, 22.5f)
            arcTo(1.7f, 1.7f, 0f, false, true, 32.2f, 24.2f)
            verticalLineTo(27.0f)
            arcTo(1.7f, 1.7f, 0f, false, true, 30.5f, 28.7f)
            arcTo(1.7f, 1.7f, 0f, false, true, 28.8f, 27.0f)
            verticalLineTo(24.2f)
            arcTo(1.7f, 1.7f, 0f, false, true, 30.5f, 22.5f)
            close()
        }
        // Smile
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2.6f,
            strokeLineCap = StrokeCap.Round,
        ) {
            moveTo(20.8f, 31.8f)
            quadTo(24f, 35.5f, 27.2f, 31.8f)
        }
    }.build()

    // Exact monochrome brand vector from NihilDigit/Bilby (ic_launcher_monochrome.xml, centered 76x76 crop)
    val BilbyBrand: ImageVector = ImageVector.Builder(
        name = "BilbyBrand",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 76f,
        viewportHeight = 76f,
    ).apply {
        // Offset by (-16, -18) so original (39..68, 28..84) sits optically centered in 76x76
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 5.4f,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(23f, 22f)
            horizontalLineTo(38.5f)
            arcTo(10.5f, 10.5f, 0f, false, true, 38.5f, 43f)
            horizontalLineTo(40.5f)
            arcTo(11.5f, 11.5f, 0f, false, true, 40.5f, 66f)
            horizontalLineTo(23f)
            close()
        }
        // Eye
        path(fill = SolidColor(Color.Black)) {
            moveTo(40f, 28.1f)
            arcTo(2.6f, 3.1f, 0f, false, true, 40f, 34.3f)
            arcTo(2.6f, 3.1f, 0f, false, true, 40f, 28.1f)
            close()
        }
        // Left ear
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 5.4f,
            strokeLineCap = StrokeCap.Round,
        ) {
            moveTo(29f, 23f)
            curveTo(27f, 17.5f, 25.5f, 14f, 25f, 10f)
        }
        // Right ear
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 5.4f,
            strokeLineCap = StrokeCap.Round,
        ) {
            moveTo(40f, 23f)
            curveTo(42.5f, 17.5f, 44.8f, 13.5f, 46f, 10f)
        }
    }.build()

    // Exact official monochrome brand vector from open-ani/animeko (ic_launcher_monochrome.xml)
    val AnimekoBrand: ImageVector = ImageVector.Builder(
        name = "AnimekoBrand",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 72f,
        viewportHeight = 72f,
    ).apply {
        group(translationX = -18f, translationY = -17f) {
            addPath(
                pathData = addPathNodes(
                    "m53.7,25.5 l-0.5,1.8 -0.4,1.6a120.4,120.4 0,0 0,-1.7 32.4,64.4 64.4,0 0,0 3.5,14.4L47.2,78A72.3,72.3 0,0 1,44 62.6a74.7,74.7 0,0 1,-0.4 -15.7,2019.8 2019.8,0 0,1 1,-12.5 245.5,245.5 0,0 0,0.8 -7.2v-2l8.3,0.3ZM42.4,32.5a237.4,237.4 0,0 0,21.6 -1c3.4,-0.5 6.7,-1.1 10,-2L74,37a166,166 0,0 1,-35.7 2.4l-4,-0.1 -3.5,-0.2 -0.2,-7.4a465.5,465.5 0,0 1,7.5 0.8h4.3ZM69.9,42a49,49 0,0 1,-1.3 3.7l-0.5,1.8a57.9,57.9 0,0 1,-10.3 18.8,39.6 39.6,0 0,1 -13.2,10 20.5,20.5 0,0 1,-8.1 1.7c-1.6,0 -3,-0.3 -4.3,-1a7.5,7.5 0,0 1,-3.2 -3,11 11,0 0,1 -1.2,-5.3c0,-2.3 0.5,-4.5 1.4,-6.8a28.9,28.9 0,0 1,16.9 -15.4A43.2,43.2 0,0 1,60.4 44c4,0 7.5,0.7 10.6,2.2 3.2,1.4 5.7,3.4 7.4,6 1.8,2.5 2.7,5.4 2.7,8.8a21,21 0,0 1,-1 6.6,17 17,0 0,1 -3.6,6 20.7,20.7 0,0 1,-6.5 4.7,35 35,0 0,1 -10,2.9l-4,-6.8a29,29 0,0 0,10 -2.8,14 14,0 0,0 5.5,-5c1.2,-2 1.8,-4 1.8,-6.1 0,-1.9 -0.5,-3.6 -1.5,-5a9.8,9.8 0,0 0,-4.5 -3.7c-2,-0.9 -4.4,-1.4 -7.3,-1.4a29.2,29.2 0,0 0,-19.2 7c-1.7,1.5 -3,3.1 -4,4.8a10,10 0,0 0,-1.3 4.8c0,1 0.2,1.8 0.7,2.3 0.4,0.5 1.2,0.8 2.2,0.8 1.6,0 3.3,-0.5 5.3,-1.5s4,-2.4 6,-4.3A39.6,39.6 0,0 0,62 40l7.8,2Z",
                ),
                fill = SolidColor(Color.Black),
            )
        }
    }.build()

    // Material Symbols Science flask icon for Research & Awards
    val ScienceOutlined: ImageVector = icon("ScienceOutlined") {
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
            moveTo(7f, 3f); horizontalLineTo(17f); verticalLineTo(5f); horizontalLineTo(15f); verticalLineTo(9.2f)
            lineTo(19.6f, 16.8f)
            curveTo(20.4f, 18.1f, 19.5f, 19.8f, 17.9f, 19.8f)
            horizontalLineTo(6.1f)
            curveTo(4.5f, 19.8f, 3.6f, 18.1f, 4.4f, 16.8f)
            lineTo(9f, 9.2f); verticalLineTo(5f); horizontalLineTo(7f); close()
            moveTo(11f, 5f); verticalLineTo(9.8f); lineTo(6.2f, 17.8f)
            horizontalLineTo(17.8f); lineTo(13f, 9.8f); verticalLineTo(5f); close()
        }
    }

    val ScienceFilled: ImageVector = icon("ScienceFilled") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(7f, 3f); horizontalLineTo(17f); verticalLineTo(5f); horizontalLineTo(15f); verticalLineTo(9.2f)
            lineTo(19.6f, 16.8f)
            curveTo(20.4f, 18.1f, 19.5f, 19.8f, 17.9f, 19.8f)
            horizontalLineTo(6.1f)
            curveTo(4.5f, 19.8f, 3.6f, 18.1f, 4.4f, 16.8f)
            lineTo(9f, 9.2f); verticalLineTo(5f); horizontalLineTo(7f); close()
        }
    }

    val PlayArrow: ImageVector = icon("PlayArrow") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(8f, 5.14f); verticalLineTo(18.86f); lineTo(19f, 12f); close()
        }
    }

    val Pause: ImageVector = icon("Pause") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(6f, 5f); horizontalLineTo(10f); verticalLineTo(19f); horizontalLineTo(6f); close()
            moveTo(14f, 5f); horizontalLineTo(18f); verticalLineTo(19f); horizontalLineTo(14f); close()
        }
    }

    val OpenInFull: ImageVector = icon("OpenInFull") {
        path(fill = SolidColor(Color.Black)) {
            moveTo(14f, 3f); horizontalLineTo(21f); verticalLineTo(10f); horizontalLineTo(19f)
            verticalLineTo(6.41f); lineTo(14.41f, 11f); lineTo(13f, 9.59f); lineTo(17.59f, 5f)
            horizontalLineTo(14f); close()
            moveTo(10f, 21f); horizontalLineTo(3f); verticalLineTo(14f); horizontalLineTo(5f)
            verticalLineTo(17.59f); lineTo(9.59f, 13f); lineTo(11f, 14.41f); lineTo(6.41f, 19f)
            horizontalLineTo(10f); close()
        }
    }

    val Hammer: ImageVector = icon("Hammer") {
        path(fill = SolidColor(Color.Black)) {
            // Diagonal mallet/hammer head + handle (24x24)
            moveTo(13.78f, 3.22f)
            lineTo(18.78f, 8.22f)
            lineTo(16.66f, 10.34f)
            lineTo(15.25f, 8.93f)
            lineTo(14.0f, 10.18f)
            lineTo(14.0f, 10.18f)
            lineTo(5.76f, 18.42f)
            curveTo(5.17f, 19.01f, 4.22f, 19.01f, 3.64f, 18.42f)
            lineTo(3.58f, 18.36f)
            curveTo(2.99f, 17.78f, 2.99f, 16.83f, 3.58f, 16.24f)
            lineTo(11.82f, 8.0f)
            lineTo(13.07f, 6.75f)
            lineTo(11.66f, 5.34f)
            lineTo(13.78f, 3.22f)
            close()
            moveTo(16.66f, 11.76f)
            lineTo(20.19f, 8.22f)
            lineTo(15.19f, 3.22f)
            lineTo(11.66f, 6.75f)
            lineTo(16.66f, 11.76f)
            close()
        }
    }
}
