package ca.gbc.comp3074.diamantino_nicole.restaurantguide.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults



@Composable
fun MapScreen(
    restaurantName: String,
    address: String, //FINAL IMPLEMENTATION-receive the actual restaurant address
    onBack :() -> Unit
) {
//FINAL IMPLEMENTATION
    //getting the android context so we can open another application
    val context = LocalContext.current

//Creating the google play serivces location client
    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    //storing the users current location
    val currentLocation = remember {
        mutableStateOf<Location?>(null)
    }

    //displaying location or permission messages
    val locationStatus = remember {
        mutableStateOf("Location not retrieved")
    }

    //checking weather locaion permision was granted
    fun checkLocationPermission(): Boolean {
        val finePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarsePermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return finePermission || coarsePermission
    }

    //retrieving the current location after permisiion is granted
    @SuppressLint("MissingPermission")
    fun getUserLocation() {
        if (!checkLocationPermission()) {
            locationStatus.value = "Location permission not granted"
            return

        }
        locationStatus.value = "Getting location..."

        //requesting the current location permission
        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            CancellationTokenSource().token
        ).addOnSuccessListener { location ->

            if (location != null) {
                //saving the retrieved location
                currentLocation.value = location

                locationStatus.value = "Location retrieved"
            } else {
                locationStatus.value = "Location not found.Check GPS"
            }
        }.addOnFailureListener {

                //displaying an error if location retrieval fails
                locationStatus.value = "Location retrieval failed"
            }
    }
    //asking android to display the location permission dialog
    val locationPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            //checking if either approximate or precise permission was granted

            val granted = permissions.values.any { it }
            if (granted) {
                getUserLocation()
            } else {
                locationStatus.value = "Location permission not granted"
            }
        }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .background(Color(0xFFF7F3EA))
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Map & Directions",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "$restaurantName\n$address",
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        //requesting location permission
        Button(
            onClick = {
                if (checkLocationPermission()) {
                    getUserLocation()
                } else {
                    locationPermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF355C46),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(text = "Get Location")
        }
        Spacer(modifier = Modifier.height(16.dp))

        //placeholder for map preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(
                    Color.White,
                    shape = RoundedCornerShape(16.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "My Current Location",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp

                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(text = locationStatus.value)

                //Displaying latitude and longitude when available
                currentLocation.value?.let { location ->

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(text = "Latitude: ${location.latitude}")
                    Text(text = "Longitude: ${location.longitude}")
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        //opening google maps to search for the restaurant
        Button(
            onClick = {
                val mapUrl = Uri.parse(
                    "https://www.google.com/maps/search/?api=1&query=" +
                            Uri.encode(address)

                )
                //opening Google Maps using an android intent
                val intent = Intent(Intent.ACTION_VIEW, mapUrl)

                context.startActivity(intent)

            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF355C46),
                contentColor = Color.White
        ),
            shape = RoundedCornerShape(12.dp)
        )
            {
            Text("View Google Maps")
        }
        //opening directions using the users current coordinates
        Button(
            onClick = {
                val directionsUrl = buildString {
                    append("https://www.google.com/maps/dir/?api=1")

                    //using the retrieved GPS coordinates as th starting point
                    currentLocation.value?.let { location ->
                        val origin = "${location.latitude},${location.longitude}"

                        append("&origin=${Uri.encode(origin)}")

                    }
                    //seting the selected restaurant as the destination
                    append("&destination=${Uri.encode(address)}")

                    //requesting driving directions
                    append("&travelmode=driving")
                }
                //creating the google maps directions intent
                val directionsIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(directionsUrl)
                )

                //open Google Maps
                context.startActivity(directionsIntent)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF355C46),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp)

        ) {
            Text("Get Directions")
        }
        //return button
        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF355C46),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp)

        ) {
            Text(text = "Back")
        }

    }

}