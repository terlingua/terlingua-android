package io.github.terlingua.books.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Original line icons for concepts missing from material-icons-core. */
object AppIcons {
    val Book by icon("Book", "M12 6.5C10 5 7.2 4.3 3.5 4.5V18C7.2 17.8 10 18.5 12 20C14 18.5 16.8 17.8 20.5 18V4.5C16.8 4.3 14 5 12 6.5Z", "M12 6.5V20")
    val Flame by icon("Flame", "M12 3C12.6 6.4 17.5 8.6 17.5 14A5.5 5.5 0 0 1 6.5 14C6.5 11.8 7.5 10.3 8.6 9.2C9 10.6 9.7 11.4 10.6 11.8C10.2 8.6 10.6 5.4 12 3Z")
    val Sort by icon("Sort", "M7 5V19", "M3.5 15.5L7 19L10.5 15.5", "M17 19V5", "M13.5 8.5L17 5L20.5 8.5")
    val Flashlight by icon("Flashlight", "M8 3H16V7L14 10.5V20.5H10V10.5L8 7Z", "M8 7H16", "M12 13V15")
    val FlashlightOff by icon("FlashlightOff", "M8 3H16V7L14 10.5V20.5H10V10.5L8 7Z", "M8 7H16", "M4 4L20 20")
    val ExpandAll by icon("ExpandAll", "M7 9L12 4L17 9", "M7 15L12 20L17 15")
    val CollapseAll by icon("CollapseAll", "M7 4L12 9L17 4", "M7 20L12 15L17 20")
    val ChevronDown by icon("ChevronDown", "M6 9.5L12 15.5L18 9.5")
    val Copy by icon("Copy", "M9 9H19V20H9Z", "M15 9V4.5H5V15.5H9")
    val Wrap by icon("Wrap", "M4 6H20", "M4 12H16.5A3.25 3.25 0 0 1 16.5 18.5H12.5", "M14.5 16L12 18.5L14.5 21", "M4 18.5H8")
    val Tip by icon("Tip", "M9 17.5C9 15 6.2 13.6 6.2 9.8A5.8 5.8 0 0 1 17.8 9.8C17.8 13.6 15 15 15 17.5Z", "M10 21H14")
    val Note by icon("Note", "M12 3.5A8.5 8.5 0 1 1 12 20.5A8.5 8.5 0 1 1 12 3.5Z", "M12 11.5V16", "M12 8V8.05")
    val Warning by icon("Warning", "M12 4L21 19.5H3Z", "M12 10V14", "M12 16.8V16.85")
    val Important by icon("Important", "M4 4.5H20V16.5H13L9 20.5V16.5H4Z", "M12 7.5V11", "M12 13.6V13.65")
    val Key by icon("Key", "M8 11.5A4 4 0 1 1 8 19.5A4 4 0 1 1 8 11.5Z", "M11 12.7L19.5 4.2", "M15.5 8.2L18.5 11.2")
    val Sparkle by icon("Sparkle", "M11 4L12.9 10.1L19 12L12.9 13.9L11 20L9.1 13.9L3 12L9.1 10.1Z", "M19 3.5V7.5", "M17 5.5H21")
    val Trophy by icon("Trophy", "M7.5 4H16.5V10A4.5 4.5 0 0 1 7.5 10Z", "M7.5 5.5H4C4 9 5.3 10.8 7.8 11", "M16.5 5.5H20C20 9 18.7 10.8 16.2 11", "M12 14.5V18", "M8 20.5H16", "M9.5 20.5L10 18H14L14.5 20.5")
    val Zoom by icon("Zoom", "M10.5 4A6.5 6.5 0 1 1 10.5 17A6.5 6.5 0 1 1 10.5 4Z", "M15.3 15.3L20.5 20.5", "M10.5 7.8V13.2", "M7.8 10.5H13.2")
    val HidePane by icon("HidePane", "M3.5 5H20.5V19H3.5Z", "M9.5 5V19", "M17 9L14 12L17 15")
    val ShowPane by icon("ShowPane", "M3.5 5H20.5V19H3.5Z", "M9.5 5V19", "M14 9L17 12L14 15")
    val Chapter by icon("Chapter", "M9 6H20", "M9 12H20", "M9 18H20", "M4.5 6V6.05", "M4.5 12V12.05", "M4.5 18V18.05")
    val Section by icon("Section", "M6 3.5H14.5L18.5 7.5V20.5H6Z", "M14.5 3.5V7.5H18.5", "M9 12H15.5", "M9 16H13.5")
    val History by icon("History", "M4.2 9A8.3 8.3 0 1 1 3.7 13", "M3.5 4.5V9H8", "M12 7.8V12.3L15 14.2")
    val Quiz by icon("Quiz", "M12 3.5A8.5 8.5 0 1 1 12 20.5A8.5 8.5 0 1 1 12 3.5Z", "M9.4 9.6A2.7 2.7 0 1 1 13.2 12.1C12.3 12.6 12 13 12 13.9", "M12 16.6V16.65")
    val Check by icon("Check", "M5 12.5L10 17.5L19.5 7")
    val ArrowUp by icon("ArrowUp", "M12 19V5.5", "M6 11L12 5L18 11")
    val Palette by icon("Palette", "M12 3.5A8.5 8.5 0 1 0 12 20.5C13.6 20.5 14.2 19.4 13.7 18.2C13.1 16.6 14 15.3 15.8 15.3H17.6C19.4 15.3 20.5 14 20.5 12.1A8.5 8.5 0 0 0 12 3.5Z", "M8 10V10.05", "M12 7.6V7.65", "M16 10V10.05")
    val Volume by icon("Volume", "M4 9.5H7.5L12 5.5V18.5L7.5 14.5H4Z", "M15.5 9.5A3.8 3.8 0 0 1 15.5 14.5", "M18 7A7.4 7.4 0 0 1 18 17")
    val Save by icon("Save", "M12 4V14.5", "M7.5 10.5L12 15L16.5 10.5", "M4.5 16V20H19.5V16")
    val Import by icon("Import", "M12 15V4.5", "M7.5 8.5L12 4L16.5 8.5", "M4.5 16V20H19.5V16")
    val QrCode by icon("QrCode", "M4 4H10V10H4Z", "M14 4H20V10H14Z", "M4 14H10V20H4Z", "M14 14H16.5V16.5H14Z", "M20 14V16.5", "M14 20H16.5", "M20 20V20.05")
    val Scan by icon("Scan", "M4 8.5V4H8.5", "M15.5 4H20V8.5", "M20 15.5V20H15.5", "M8.5 20H4V15.5", "M4 12H20")

    private fun icon(name: String, vararg paths: String): Lazy<ImageVector> = lazy(LazyThreadSafetyMode.NONE) {
        ImageVector.Builder("Terlingua.$name", 24.dp, 24.dp, 24f, 24f).apply {
            paths.forEach { path ->
                addPath(
                    pathData = addPathNodes(path),
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 2f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
        }.build()
    }
}
