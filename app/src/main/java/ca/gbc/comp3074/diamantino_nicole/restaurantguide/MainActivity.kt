
package ca.gbc.comp3074.diamantino_nicole.restaurantguide

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import ca.gbc.comp3074.diamantino_nicole.restaurantguide.data.RestaurantDatabase
import ca.gbc.comp3074.diamantino_nicole.restaurantguide.model.Restaurant
import ca.gbc.comp3074.diamantino_nicole.restaurantguide.ui.screens.AboutScreen
import ca.gbc.comp3074.diamantino_nicole.restaurantguide.ui.screens.AddEditRestaurantScreen
import ca.gbc.comp3074.diamantino_nicole.restaurantguide.ui.screens.HomeScreen
import ca.gbc.comp3074.diamantino_nicole.restaurantguide.ui.screens.MapScreen
import ca.gbc.comp3074.diamantino_nicole.restaurantguide.ui.screens.RestaurantDetailsScreen
import ca.gbc.comp3074.diamantino_nicole.restaurantguide.ui.theme.RestaurantGuideTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RestaurantGuideTheme {

                var currentScreen by remember {
                    mutableStateOf("Home")
                }

                var selectedRestaurant by remember {
                    mutableStateOf("Bella Italia")
                }
                var selectedRestaurantId by remember {
                    mutableStateOf(-1L)
                }

                val restaurantStorage = remember {
                    RestaurantDatabase.getDatabase(
                        applicationContext
                    ).restaurantDataStorage()
                }

                val restaurants by restaurantStorage
                    .getAllRestaurants()
                    .collectAsState(
                        initial = emptyList<Restaurant>()
                    )

                val restaurantToEdit = restaurants.find {
                    it.restaurantId == selectedRestaurantId
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    Box(
                        modifier = Modifier.padding(innerPadding)
                    ) {

                        when (currentScreen) {

                            "Home" -> HomeScreen(
                                onAboutClick = {
                                    currentScreen = "About"
                                },
                                onRestaurantClick = { restaurantId ->
                                    selectedRestaurantId = restaurantId
                                    selectedRestaurant = when (restaurantId) {
                                        -1L -> "Bella Italia"
                                        -2L -> "Sushi House"
                                        -3L -> "Green Garden"
                                        else -> restaurants.find {
                                            it.restaurantId == restaurantId
                                        }?.name ?: ""
                                    }

                                    currentScreen = "Details"
                                },
                                onAddRestaurantClick = {
                                    currentScreen = "add"
                                },
                                restaurants = restaurants
                            )

                            "About" -> AboutScreen(
                                onBack = {
                                    currentScreen = "Home"
                                }
                            )

                            "Details" -> RestaurantDetailsScreen(
                                restaurantName = selectedRestaurant,
                                restaurant = restaurantToEdit,
                                onBackClick = {
                                    currentScreen = "Home"
                                },
                                onMapClick = {
                                    currentScreen = "Map"
                                },
                                onEditClick = {
                                    currentScreen = "edit"
                                }
                            )
//FINAL IMPLEMENTATION
                            "Map" -> MapScreen(
                                restaurantName = selectedRestaurant,
                                //using the saved address for custom restaurants
                                address = restaurantToEdit?.address ?: when (selectedRestaurant) {
                                    "Bella Italia" -> "123 King Street, Toronto"
                                    "Sushi House" -> "456 Queen Street, Toronto"
                                    "Green Garden" -> "789 Bloor Street, Toronto"
                                    else -> ""
                                },

                                onBack = {
                                    currentScreen = "Details"
                                }
                            )

                            "add" -> AddEditRestaurantScreen(
                                onSaveSuccess = {
                                    currentScreen = "Home"
                                },
                                onBackClick = {
                                    currentScreen = "Home"
                                }
                            )

                            "edit" -> AddEditRestaurantScreen(
                                restaurantToEdit = restaurantToEdit,
                                onSaveSuccess = {
                                    currentScreen = "Home"
                                },
                                onBackClick = {
                                    currentScreen = "Home"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
