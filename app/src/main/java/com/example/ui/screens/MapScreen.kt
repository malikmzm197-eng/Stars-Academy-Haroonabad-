package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

data class CampusBuilding(
    val name: String,
    val description: String,
    val features: List<String>,
    val offices: List<String>,
    val openHours: String,
    val relativeLocation: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val buildings = listOf(
        CampusBuilding(
            name = "Admin & Admission Block",
            description = "Main institutional administrative headquarters housing college leadership, finance portal, and admission helpdesks.",
            features = listOf("Principal Office", "Academics Branch", "Fee Submission Office", "Reception & General Inquiry"),
            offices = listOf("Registrar Desk", "Accounts Section", "Admission Desk 1 & 2"),
            openHours = "08:30 AM - 04:30 PM",
            relativeLocation = "Front entry block, immediately to the right of main gate",
            icon = Icons.Default.Home
        ),
        CampusBuilding(
            name = "Academic Block A",
            description = "Spacious lecture halls and modern classrooms for Science and Humanities departments.",
            features = listOf("Physics Lab", "Chemistry Lab", "General Classrooms 101-108", "Auditorium Hall"),
            offices = listOf("Professors Faculty Room", "Science Department HOD Office"),
            openHours = "08:00 AM - 04:00 PM",
            relativeLocation = "East wing of the campus, past administrative gardens",
            icon = Icons.Default.School
        ),
        CampusBuilding(
            name = "IT & Computing Complex",
            description = "State-of-the-art software systems facility, containing multiple computer labs and research chambers.",
            features = listOf("General Computing Lab", "Advanced AI Lab", "High-speed Fiber Server Room", "Seminar Hall 2"),
            offices = listOf("Computer Science Department Office", "IT Support Center"),
            openHours = "08:00 AM - 06:00 PM",
            relativeLocation = "North block, connected directly to Academic Block B",
            icon = Icons.Default.Computer
        ),
        CampusBuilding(
            name = "Central Library & Media Center",
            description = "Quiet studying hubs, research stations, digital repositories, and textbook counters.",
            features = listOf("Reference Reading Room", "Digital Library Terminal Row", "Archived Periodicals Counter"),
            offices = listOf("Chief Librarian Desk", "Book Card Issue Desk"),
            openHours = "08:30 AM - 05:00 PM",
            relativeLocation = "West wing, facing central athletic ground",
            icon = Icons.Default.Book
        ),
        CampusBuilding(
            name = "Cafeteria & Student Lounge",
            description = "Recreational hub serving healthy breakfast, snacks, lunch, and a spacious seating lounge.",
            features = listOf("Dining Hall", "Outdoor Garden Patio", "Indoor Table Tennis Lounge"),
            offices = listOf("Food Quality Inspector Desk", "Student Council Office"),
            openHours = "07:30 AM - 05:00 PM",
            relativeLocation = "Behind Academic Block A, adjacent to Sports Field",
            icon = Icons.Default.Restaurant
        ),
        CampusBuilding(
            name = "Athletics & Sports Ground",
            description = "Lush green athletic stadium hosting cricket matches, football drills, running track and outdoor courts.",
            features = listOf("Cricket Pitch", "Football Goalposts", "Badminton Court", "Spectator Stand"),
            offices = listOf("Sports Director Office", "Gymnasium Locker Rooms"),
            openHours = "06:00 AM - 07:00 PM",
            relativeLocation = "Southeastern boundary area, easily visible from gate",
            icon = Icons.Default.SportsCricket
        )
    )

    var selectedBuilding by remember { mutableStateOf<CampusBuilding?>(buildings.first()) }
    var directionsSimulated by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Map Heading
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Map,
                    contentDescription = "Map",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Campus Navigation & Map",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Interactive blueprint of Haroonabad Campus layout",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Beautiful Interactive Map Image Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(Color.LightGray)
                .testTag("campus_map_container")
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_campus_map),
                contentDescription = "Star College Campus Map",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Dynamic Overlay pins representing the buildings on the map
            PinHotspot(
                label = "Admin",
                isSelected = selectedBuilding?.name == buildings[0].name,
                modifier = Modifier.align(Alignment.Center).offset(x = (-80).dp, y = 40.dp),
                onClick = {
                    selectedBuilding = buildings[0]
                    directionsSimulated = false
                }
            )

            PinHotspot(
                label = "Block A",
                isSelected = selectedBuilding?.name == buildings[1].name,
                modifier = Modifier.align(Alignment.Center).offset(x = 80.dp, y = (-20).dp),
                onClick = {
                    selectedBuilding = buildings[1]
                    directionsSimulated = false
                }
            )

            PinHotspot(
                label = "IT Block",
                isSelected = selectedBuilding?.name == buildings[2].name,
                modifier = Modifier.align(Alignment.TopCenter).offset(x = 20.dp, y = 30.dp),
                onClick = {
                    selectedBuilding = buildings[2]
                    directionsSimulated = false
                }
            )

            PinHotspot(
                label = "Library",
                isSelected = selectedBuilding?.name == buildings[3].name,
                modifier = Modifier.align(Alignment.CenterStart).offset(x = 30.dp, y = (-40).dp),
                onClick = {
                    selectedBuilding = buildings[3]
                    directionsSimulated = false
                }
            )

            PinHotspot(
                label = "Cafe",
                isSelected = selectedBuilding?.name == buildings[4].name,
                modifier = Modifier.align(Alignment.BottomCenter).offset(x = 10.dp, y = (-40).dp),
                onClick = {
                    selectedBuilding = buildings[4]
                    directionsSimulated = false
                }
            )

            PinHotspot(
                label = "Sports",
                isSelected = selectedBuilding?.name == buildings[5].name,
                modifier = Modifier.align(Alignment.BottomEnd).offset(x = (-30).dp, y = (-20).dp),
                onClick = {
                    selectedBuilding = buildings[5]
                    directionsSimulated = false
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Hotspot selection pills row
        Text(
            text = "Select a Building to Explore",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            buildings.take(3).forEach { building ->
                val isSelected = selectedBuilding?.name == building.name
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        selectedBuilding = building
                        directionsSimulated = false
                    },
                    label = { Text(building.name.split(" ").first()) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            buildings.drop(3).forEach { building ->
                val isSelected = selectedBuilding?.name == building.name
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        selectedBuilding = building
                        directionsSimulated = false
                    },
                    label = { Text(building.name.split(" ").first()) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Building Info Card
        selectedBuilding?.let { building ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("building_detail_card")
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(16.dp)
                    ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                building.icon,
                                contentDescription = building.name,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = building.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.AccessTime,
                                    contentDescription = "Hours",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = building.openHours,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = building.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Divider()

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Key Facilitations & Rooms",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Column(modifier = Modifier.padding(top = 4.dp)) {
                        building.features.forEach { feat ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = feat,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Relative Location Context",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = building.relativeLocation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = { directionsSimulated = true },
                        modifier = Modifier.fillMaxWidth().testTag("simulate_directions_button")
                    ) {
                        Icon(Icons.Default.Navigation, contentDescription = "Directions")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Get Directions From Current Spot")
                    }

                    AnimatedVisibility(
                        visible = directionsSimulated,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Simulating Real-Time Guidance...",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.DirectionsWalk,
                                        contentDescription = "Walk",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Walk 60m past Main Entrance gate. Take a slight right at the Stars monument. Destination is in front of you.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                        Text(
                                            text = "Estimated Time: 1 min • 85 meters away",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
fun PinHotspot(
    label: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clickable { onClick() }
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(if (isSelected) 36.dp else 28.dp)
                .clip(CircleShape)
                .background(
                    if (isSelected) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                )
                .border(
                    width = 2.dp,
                    color = Color.White,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(if (isSelected) 20.dp else 16.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(Color.Black.copy(alpha = 0.65f))
                .padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}
