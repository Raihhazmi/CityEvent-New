package com.cityevent.ui.screens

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
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.cityevent.data.model.EventModel
import com.cityevent.di.AppwriteService
import java.text.SimpleDateFormat
import java.util.Locale

// --- COLOR PALETTE ---
// DIHAPUS: Kita menggunakan warna dari HomeScreen.kt (BrandPrimary, TextBlack, dll)

@Composable
fun EventsScreen(
    onNavigateToDetail: (String) -> Unit,
    viewModel: EventsViewModel = viewModel()
) {
    val filteredEvents by viewModel.filteredEvents.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val calendarDays = viewModel.calendarDays

    // Auto refresh data saat layar dibuka
    LaunchedEffect(Unit) {
        viewModel.fetchEvents()
    }

    Scaffold(
        // FIXED: Menggunakan Shared BottomNavBar dengan route "events"
        bottomBar = { BottomNavBar(onNavigate = onNavigateToDetail, currentRoute = "events") },
        containerColor = BgColor, // Pakai dari HomeScreen
        topBar = {
            // Header: "Calendar"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Calendar", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = TextBlack) // Ganti DarkBlack -> TextBlack
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.White, CircleShape)
                        .border(1.dp, Color.LightGray.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Search, contentDescription = "Search", tint = TextBlack)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // 1. DATE FILTER (Pill Shape)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(calendarDays) { day ->
                    DateFilterPill(
                        date = day,
                        isSelected = day.fullDate == selectedDate,
                        onClick = { viewModel.onDateSelected(day.fullDate) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 2. CATEGORY FILTER (Pill Shape)
            val categories = listOf("All", "Music", "Art", "Food", "Sport", "Tech")
            LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(categories) { category ->
                    CategoryFilterPill(
                        text = category,
                        isSelected = category.equals(selectedCategory, true),
                        onClick = { viewModel.onCategorySelected(category) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 3. HEADER "Events"
            PaddingValues(horizontal = 24.dp).let {
                Text(
                    text = "Events Schedule",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextBlack,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. EVENT LIST
            if (filteredEvents.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.EventBusy, null, tint = TextGrey, modifier = Modifier.size(64.dp)) // Ganti TextGray -> TextGrey
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No events found on this date", color = TextGrey)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 100.dp, start = 24.dp, end = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    items(filteredEvents) { event ->
                        BigEventCard(
                            event = event,
                            onClick = { onNavigateToDetail(event.id) }
                        )
                    }
                }
            }
        }
    }
}

// --- KOMPONEN UI ---

@Composable
fun DateFilterPill(date: CalendarDate, isSelected: Boolean, onClick: () -> Unit) {
    val bgColor = if (isSelected) TextBlack else CardWhite
    val contentColor = if (isSelected) Color.White else TextBlack
    val borderColor = if (isSelected) TextBlack else Color.LightGray.copy(alpha = 0.5f)

    Column(
        modifier = Modifier
            .width(70.dp)
            .height(75.dp)
            .background(bgColor, RoundedCornerShape(30.dp))
            .border(1.dp, borderColor, RoundedCornerShape(30.dp))
            .clip(RoundedCornerShape(30.dp))
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = date.dayName,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = contentColor.copy(alpha = 0.7f)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = date.dayNumber,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = contentColor
        )
    }
}

@Composable
fun CategoryFilterPill(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val bgColor = if (isSelected) BrandPrimary else CardWhite // Ganti BrandBlue -> BrandPrimary
    val contentColor = if (isSelected) Color.White else TextBlack
    val icon = when(text) {
        "Music" -> Icons.Default.MusicNote
        "Art" -> Icons.Default.Palette
        "Food" -> Icons.Default.Restaurant
        "Sport" -> Icons.Default.SportsSoccer
        "Tech" -> Icons.Default.Computer
        else -> Icons.Default.Category
    }

    Row(
        modifier = Modifier
            .height(40.dp)
            .background(bgColor, RoundedCornerShape(50))
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if(text != "All") {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text, color = contentColor, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

// --- BIG CARD DESIGN ---
@Composable
fun BigEventCard(event: EventModel, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite)
    ) {
        Column {
            Box(modifier = Modifier.weight(1f)) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(if (event.posterId.isNotEmpty()) AppwriteService.getImageUrl(event.posterId) else "https://via.placeholder.com/400")
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .size(40.dp)
                        .background(Color.White.copy(alpha = 0.3f), CircleShape)
                        .clickable { },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, tint = Color.White)
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = event.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    // Hapus Badge Price/Free agar konsisten dengan desain baru
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, null, tint = TextGrey, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(formatDateForEvent(event.date), fontSize = 14.sp, color = TextGrey)

                    Spacer(modifier = Modifier.width(16.dp))

                    Icon(Icons.Default.LocationOn, null, tint = TextGrey, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(event.locationName, fontSize = 14.sp, color = TextGrey, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onClick,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("More Details", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// --- HELPER FUNCTION ---
fun formatDateForEvent(isoString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSX", Locale.getDefault())
        val date = inputFormat.parse(isoString)
        val outputFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        outputFormat.format(date!!)
    } catch (e: Exception) {
        "-"
    }
}

// DIHAPUS: EventsBottomNavBar
// Karena kita sudah menggunakan BottomNavBar dari HomeScreen.kt