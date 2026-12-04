
package ca.gbc.comp3074.diamantino_nicole.restaurantguide.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ca.gbc.comp3074.diamantino_nicole.restaurantguide.model.Restaurant
import android.widget.Toast
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import ca.gbc.comp3074.diamantino_nicole.restaurantguide.data.RestaurantDataStorage
import kotlinx.coroutines.launch
import ca.gbc.comp3074.diamantino_nicole.restaurantguide.data.RestaurantDatabase

@Composable
fun RestaurantDetailsScreen(
    restaurantName: String,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit = {},
    onMapClick: () -> Unit,
    restaurant: Restaurant? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val restaurantStorage = remember(context) {
        RestaurantDatabase.getDatabase(context).restaurantDataStorage()
    }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var  isDeleting by remember { mutableStateOf(false) }

    val address = restaurant?.address ?: when (restaurantName) {
        "Bella Italia" -> "123 King Street, Toronto"
        "Sushi House" -> "456 Queen Street, Toronto"
        "Green Garden" -> "789 Bloor Street, Toronto"
        else -> "Address unavailable"
    }

    val phone = restaurant?.phoneNo ?: when (restaurantName) {
        "Bella Italia" -> "416-555-1234"
        "Sushi House" -> "416-555-5678"
        "Green Garden" -> "416-555-9012"
        else -> "Phone unavailable"
    }

    val description = restaurant?.description ?: when (restaurantName) {
        "Bella Italia" -> "Italian restaurant"
        "Sushi House" -> "Japanese restaurant"
        "Green Garden" -> "Vegetarian restaurant"
        else -> "No description"
    }

    val tags = restaurant?.tags ?: when (restaurantName) {
        "Bella Italia" -> "Italian, Pasta"
        "Sushi House" -> "Japanese, Sushi"
        "Green Garden" -> "Vegetarian, Healthy"
        else -> "No tags"
    }

    val rating = restaurant?.rating?.toInt() ?: when (restaurantName) {
        "Bella Italia" -> 5
        "Sushi House" -> 4
        "Green Garden" -> 5
        else -> 0
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Restaurant Details",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text("Name: $restaurantName")
        Text("Address: $address")
        Text("Phone: $phone")
        Text("Description: $description")
        Text("Tags: $tags")
        Text("Rating: ${"★".repeat(rating)}${"☆".repeat(5 - rating)}")

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = onEditClick) {
            Text("Edit Restaurant")
        }

        Button(
            onClick = {
                showDeleteDialog = true
            },
            enabled = restaurant != null && !isDeleting
            ) {
            Text("Delete Restaurant")
        }

        if (showDeleteDialog && restaurant != null) {
            AlertDialog(
                onDismissRequest = {
                if (!isDeleting) {
                    showDeleteDialog = false
                }
            },
            title = {
                Text("Delete Restaurant")
            },
            text = {
                Text("Are you sure you want to delete this restaurant?")
            },
            confirmButton = {
                TextButton(
                    enabled = !isDeleting,
                    onClick = {
                        if (!isDeleting) {
                            isDeleting = true

                            coroutineScope.launch {
                                try {
                                    restaurantStorage.deleteRestaurant(restaurant)
                                    showDeleteDialog = false

                                    Toast.makeText(
                                        context, "Restaurant deleted successfully!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    onBackClick()

                                } catch (e: Exception) {
                                    Toast.makeText(
                                        context, "Error deleting restaurant.",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    isDeleting = false
                                }
                            }
                        }
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isDeleting,
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
            )
        }
        Button(
            onClick = {
                val mapUrl = Uri.parse(
                    "https://www.google.com/maps/search/?api=1&query=" +
                        Uri.encode(address)
                )
                val intent = Intent(Intent.ACTION_VIEW, mapUrl)
                context.startActivity(intent)
            }
        ) {
            Text("View Map")
        }

        Button(onClick = onMapClick) {
            Text("Get Directions")
        }

        Button(onClick = {}) {
            Text("Share via Email")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = onBackClick) {
            Text("Back to Home")
        }
    }
}
