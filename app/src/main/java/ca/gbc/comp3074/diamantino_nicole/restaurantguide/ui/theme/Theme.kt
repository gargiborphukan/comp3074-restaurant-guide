package ca.gbc.comp3074.diamantino_nicole.restaurantguide.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

import androidx.compose.ui.platform.LocalContext
import ca.gbc.comp3074.diamantino_nicole.restaurantguide.model.Restaurant


private val RestaurantLightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = White,
    secondary = DarkGreen,
    onSecondary = White,
    background = Cream,
    onBackground = TextDark,
    surface = White,
    onSurface = TextDark,
    error = DeleteRed,
    onError = White
)


private val RestaurantDarkColorScheme = darkColorScheme(
    primary = LightGreen,
    onPrimary = DarkGreen,
    secondary = ForestGreen,
    onSecondary = White,
    background = DarkGreen,
    onBackground = White,
    surface = Color(0xFF35483B),
    onSurface = White,
    error = DeleteRed,
    onError = White


    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun RestaurantGuideTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if(darkTheme) {
        RestaurantDarkColorScheme
    } else{
        RestaurantLightColorScheme
    }


    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}