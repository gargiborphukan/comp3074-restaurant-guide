package ca.gbc.comp3074.diamantino_nicole.restaurantguide.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.util.TableInfo


@Composable //annotation used to identify fun that describes the applications user interface
fun AboutScreen(onBack: () -> Unit){
    Column( //arranges components vertically-top to bottom
        modifier = Modifier //controls size,spacing,alignment
            .padding(16.dp)
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text( //displays words
            text = "Restaurant Guide",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Your personal guide to restaurants you love!",
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "About Us",
            style = MaterialTheme.typography.titleLarge,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(24.dp))


        TeamMember(
            "Nicole Diamantino ",
            studentId = "101394035"
        )

        HorizontalDivider()

        TeamMember(
            "Vera Brazao ",
            studentId = "101428180"
        )
        HorizontalDivider()


        TeamMember("Gargi Borphukan",
            studentId = "101534508"
        )
        HorizontalDivider()

        Spacer(modifier = Modifier.height(24.dp))

        //button provides a back action
        Button(onClick = onBack) { //button creates clickable button that performs an action
            Text(text = "Back")
        }

    }
}
@Composable
//RestaurantListItem builds a reusable row for each iyem
fun TeamMember
            (name: String,
             studentId: String
) {
    Column(
        modifier = Modifier
            .padding(vertical = 12.dp)
            .fillMaxWidth(),

    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.titleMedium,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Student ID: $studentId",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary

        )
    }
}
