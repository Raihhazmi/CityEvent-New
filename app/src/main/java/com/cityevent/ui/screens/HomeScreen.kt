package com.cityevent.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.cityevent.data.model.EventModel
import com.cityevent.di.AppwriteService
import java.text.SimpleDateFormat
import java.util.Locale

// Warna lokal dihapus, pakai dari SharedComponents.kt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToDetail: (String) -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    // --- STATE ---
    val nearbyList by viewModel.nearbyEvents.collectAsState()
    val todayList by viewModel.todayEvents.collectAsState()
    val currentCity by viewModel.currentCity.collectAsState()

    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // Bottom Sheet State
    var showLocationSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    val context = LocalContext.current

    // Permission Launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            viewModel.detectUserLocation(context)
        }
    }

    // Auto Refresh Logic
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.fetchAllEvents()
                if (currentCity == "Detecting..." || currentCity == "Unknown") {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED) {
                        viewModel.detectUserLocation(context)
                    } else {
                        permissionLauncher.launch(arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ))
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        topBar = {
            HeaderSection(
                locationName = currentCity,
                onLocationClick = { showLocationSheet = true }
            )
        },
        // Panggil BottomNavBar dari SharedComponents, set route = "home"
        bottomBar = { BottomNavBar(onNavigate = onNavigateToDetail, currentRoute = "home") },
        containerColor = BgColor
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // SEARCH BAR
            item {
                SearchBarWithFilter(
                    query = searchQuery,
                    onQueryChange = { viewModel.onSearchQueryChanged(it) }
                )
            }

            // CATEGORY TABS
            item {
                CategoryTabs(
                    selectedCategory = selectedCategory,
                    onCategorySelect = { viewModel.onCategorySelected(it) }
                )
            }

            // LOGIKA DISPLAY CONTENT
            if (isLoading && nearbyList.isEmpty() && todayList.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = BrandPrimary)
                    }
                }
            } else {
                // TODAY'S EVENTS (HORIZONTAL)
                if (todayList.isNotEmpty()) {
                    item {
                        SectionHeader(title = "Today's Events", onSeeAll = { onNavigateToDetail("events") })
                    }
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(todayList) { event ->
                                FeaturedEventCard(event = event, onClick = { onNavigateToDetail(event.id) })
                            }
                        }
                    }
                }

                // NEARBY EVENTS (VERTICAL)
                item {
                    val title = if (currentCity == "Unknown" || currentCity == "Detecting...") "Recommended Events" else "Nearby Events ($currentCity)"
                    SectionHeader(title = title, onSeeAll = { /* Filter logic nearby */ })
                }

                if (nearbyList.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No events found near $currentCity.", color = TextGrey)
                            Button(onClick = { viewModel.updateLocationManual("Banjarmasin") }, modifier = Modifier.padding(top=8.dp)) {
                                Text("Try Banjarmasin")
                            }
                        }
                    }
                } else {
                    items(nearbyList) { event ->
                        SecondaryEventCard(
                            event = event,
                            distance = "0.8 km",
                            onClick = { onNavigateToDetail(event.id) }
                        )
                    }
                }

                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }

        // BOTTOM SHEET
        if (showLocationSheet) {
            ModalBottomSheet(
                onDismissRequest = { showLocationSheet = false },
                sheetState = sheetState,
                containerColor = CardWhite
            ) {
                LocationSelectorSheet(
                    currentLocation = currentCity,
                    onLocationSelected = { newLoc ->
                        viewModel.updateLocationManual(newLoc)
                        showLocationSheet = false
                    },
                    onUseGPS = {
                        viewModel.detectUserLocation(context)
                        showLocationSheet = false
                    }
                )
            }
        }
    }
}

// ---------------- UI COMPONENTS ----------------

@Composable
fun HeaderSection(locationName: String, onLocationClick: () -> Unit) {
    Surface(color = BgColor, shadowElevation = 0.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 16.dp, start = 24.dp, end = 24.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.clickable { onLocationClick() }) {
                Text("Current Location", fontSize = 12.sp, color = TextGrey)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, tint = BrandPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(locationName, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = TextBlack)
                    Icon(Icons.Default.ArrowDropDown, null, tint = TextBlack)
                }
            }
            AsyncImage(
                model = "https://ui-avatars.com/api/?name=User&background=random",
                contentDescription = "Profile",
                modifier = Modifier.size(45.dp).clip(CircleShape).border(1.dp, Color.LightGray, CircleShape)
            )
        }
    }
}

@Composable
fun SearchBarWithFilter(query: String, onQueryChange: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Find concerts, workshops...", color = TextGrey, fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = BrandPrimary, modifier = Modifier.size(24.dp)) },
            modifier = Modifier.weight(1f).background(CardWhite, RoundedCornerShape(14.dp)),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BrandPrimary,
                unfocusedBorderColor = Color.Transparent,
                focusedContainerColor = CardWhite,
                unfocusedContainerColor = CardWhite
            ),
            singleLine = true
        )
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier.size(56.dp).background(BrandPrimary, RoundedCornerShape(14.dp)).clickable { },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Tune, contentDescription = "Filter", tint = Color.White)
        }
    }
}

@Composable
fun CategoryTabs(selectedCategory: String, onCategorySelect: (String) -> Unit) {
    val categories = listOf("Trending", "Music", "Art", "Food", "Sport", "Tech")
    LazyRow(
        contentPadding = PaddingValues(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(categories) { category ->
            val isSelected = category.equals(selectedCategory, ignoreCase = true)
            val bgColor = if (isSelected) BrandPrimary else CardWhite
            val contentColor = if (isSelected) Color.White else TextGrey

            Row(
                modifier = Modifier
                    .height(40.dp)
                    .background(bgColor, RoundedCornerShape(50))
                    .clickable { onCategorySelect(category) }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(category, color = contentColor, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, onSeeAll: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextBlack)
        Text("See All", fontSize = 14.sp, color = TextGrey, modifier = Modifier.clickable { onSeeAll() })
    }
}

@Composable
fun FeaturedEventCard(event: EventModel, onClick: () -> Unit) {
    Card(
        modifier = Modifier.width(320.dp).height(350.dp).clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Column {
            Box(modifier = Modifier.height(180.dp).fillMaxWidth()) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(if (event.posterId.isNotEmpty()) AppwriteService.getImageUrl(event.posterId) else "https://via.placeholder.com/400")
                        .crossfade(true).build(),
                    contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
                )
                Box(modifier = Modifier.padding(12.dp).background(Color.White.copy(0.9f), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                    Text("FEATURED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BrandPrimary)
                }
            }
            Column(modifier = Modifier.padding(16.dp).weight(1f), verticalArrangement = Arrangement.SpaceBetween) {
                Text(
                    event.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, tint = TextGrey, modifier = Modifier.size(14.dp))
                    Text(" ${event.locationName}", fontSize = 14.sp, color = TextGrey, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                Button(
                    onClick = onClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
                ) {
                    Text("More Details")
                }
            }
        }
    }
}

@Composable
fun SecondaryEventCard(event: EventModel, distance: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 6.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(if (event.posterId.isNotEmpty()) AppwriteService.getImageUrl(event.posterId) else "https://via.placeholder.com/150")
                    .crossfade(true).build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(80.dp).clip(RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(event.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextBlack, maxLines = 1)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.NearMe, null, tint = TextGrey, modifier = Modifier.size(12.dp))
                    Text(" $distance • ${event.locationName}", fontSize = 12.sp, color = TextGrey, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            OutlinedButton(
                onClick = onClick,
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = Modifier.height(36.dp),
                border = BorderStroke(1.dp, BrandPrimary)
            ) {
                Text("Info", fontSize = 10.sp, color = BrandPrimary)
            }
        }
    }
}

@Composable
fun LocationSelectorSheet(
    currentLocation: String,
    onLocationSelected: (String) -> Unit,
    onUseGPS: () -> Unit
) {
    Column(modifier = Modifier.padding(24.dp).fillMaxWidth()) {
        Text("Select Location", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth().clickable { onUseGPS() }.padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.MyLocation, null, tint = BrandPrimary)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Use Current Location", fontWeight = FontWeight.Bold)
                Text("Banjarbaru, South Kalimantan", fontSize = 12.sp, color = TextGrey)
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        val cities = listOf("Banjarbaru", "Banjarmasin", "Martapura", "Pelaihari", "Jakarta")
        cities.forEach { city ->
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onLocationSelected(city) }.padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(city, fontSize = 16.sp)
                if (city == currentLocation) {
                    Icon(Icons.Default.Check, null, tint = BrandPrimary)
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

fun formatTime(isoString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSX", Locale.getDefault())
        val date = inputFormat.parse(isoString)
        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(date!!)
    } catch (e: Exception) { "-" }
}