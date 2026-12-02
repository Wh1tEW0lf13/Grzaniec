package com.example.grzeniec.ui.theme
import androidx.compose.runtime.Composable
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.ui.graphics.Color
val NavigatorBarLight = Color(0xFFB1E7FD)
val NavSelectedColor = Color(0xFF0028A9)
val NavUnselectedColor = Color.Black
val NavIndicatorColor = Color(0xFFFFFFFF)

val AddButtonColorContainer = Color(0xFF36EAF3)

val AddButtonColorContent = Color(0xFF234EF1)

val PlaceHolderColorForSpending = Color(0x9A90F7FF)

val ChartBlue = Color(0xC15A9BE1)
val ChartPink = Color(0xFFBD5AE1)
val ChartGreen = Color(0xFF7EE15A)

val CategoryPalette = listOf(
    Color(0xFF5A9BE1), Color(0xFFBD5AE1), Color(0xFF7EE15A),
    Color(0xFFE1A75A), Color(0xFFE15A5A), Color(0xFF5AE1D0),
    Color(0xFFE1D95A), Color(0xFF8D6E63), Color(0xFF90A4AE),
    Color(0xFFF06292), Color(0xFF9575CD), Color(0xFF4DB6AC)
)

@Composable
fun navigationBarItemColors(): NavigationBarItemColors{
    return NavigationBarItemDefaults.colors(
    selectedIconColor = NavSelectedColor,
    selectedTextColor = NavSelectedColor,
    indicatorColor = NavIndicatorColor,
    unselectedIconColor = NavUnselectedColor,
    unselectedTextColor = NavUnselectedColor
    )
}