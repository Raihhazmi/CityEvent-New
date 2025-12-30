package com.cityevent.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Visibility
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.cityevent.data.model.EventModel
import com.cityevent.di.AppwriteService
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// --- LOCAL COLORS (Untuk Badge & Status) ---
private val StatusLiveBg = Color(0xFFE8F5E9)
private val StatusLiveText = Color(0xFF2E7D32)
private val StatusPastBg = Color(0xFFEEEEEE)
private val StatusPastText = Color(0xFF616161)
private val StatusDraftBg = Color(0xFFFFF3E0)
private val StatusDraftText = Color(0xFFEF6C00)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedScreen(
    onNavigateToDetail: (String) -> Unit,
    viewModel: SavedViewModel = viewModel()
) {
    val savedEvents by viewModel.savedEvents.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // State untuk Filter Tab
    var selectedTab by remember { mutableStateOf("All Events") }
    val filterOptions = listOf("All Events", "Published", "Past") // Draft dihapus sementara jika belum ada di DB

    // State untuk Dialog Hapus
    var showDeleteDialog by remember { mutableStateOf(false) }
    var eventToDelete by remember { mutableStateOf<EventModel?>(null) }

    // Auto Refresh Logic
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.fetchSavedEvents()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Logic Filtering List
    val filteredEvents = remember(savedEvents, selectedTab) {
        when (selectedTab) {
            "Published" -> savedEvents.filter { !isEventPast(it.date) }
            "Past" -> savedEvents.filter { isEventPast(it.date) }
            else -> savedEvents
        }
    }

    Scaffold(
        // B. Header Saved Screen
        topBar = {
            Column(modifier = Modifier.background(Color.White)) {
                CenterAlignedTopAppBar(
                    title = { Text("Saved Events", fontWeight = FontWeight.Bold, color = TextBlack) },
                    actions = {
                        IconButton(onClick = { /* Todo: Open Filter Settings */ }) {
                            Icon(Icons.Outlined.Tune, contentDescription = "Filter", tint = TextBlack)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
                )
                // C. Tab Filter Event
                FilterTabs(
                    options = filterOptions,
                    selectedOption = selectedTab,
                    onOptionSelected = { selectedTab = it }
                )
                Divider(color = Color.LightGray.copy(alpha = 0.3f), thickness = 1.dp)
            }
        },
        // H. Floating Action Button (FAB) - DIHAPUS SESUAI PERMINTAAN
        /* floatingActionButton = {
            FloatingActionButton(...)
        },
        */

        // I. Bottom Navigation
        bottomBar = { BottomNavBar(onNavigate = onNavigateToDetail, currentRoute = "saved") },
        containerColor = BgColor
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BrandPrimary)
                }
            } else if (filteredEvents.isEmpty()) {
                // J. Empty State Saved Screen
                EmptySavedState(onExploreClick = { onNavigateToDetail("home") })
            } else {
                // D. Struktur Daftar Event (Vertical List)
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filteredEvents) { event ->
                        SavedEventCard(
                            event = event,
                            onClick = { onNavigateToDetail(event.id) },
                            onDeleteClick = {
                                eventToDelete = event
                                showDeleteDialog = true
                            },
                            onActionClick = {
                                // Logic Tombol Edit/View
                                if (isEventPast(event.date)) {
                                    onNavigateToDetail(event.id) // View
                                } else {
                                    // Todo: Arahkan ke Edit Screen jika sudah ada
                                    onNavigateToDetail(event.id)
                                }
                            }
                        )
                    }
                    // Spacer
                    item { Spacer(modifier = Modifier.height(20.dp)) }
                }
            }
        }

        // Dialog Konfirmasi Hapus
        if (showDeleteDialog && eventToDelete != null) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Hapus dari Saved?") },
                text = { Text("Event ini akan dihapus dari daftar favoritmu, tetapi tidak akan menghapus event asli.") },
                confirmButton = {
                    Button(
                        onClick = {
                            // TODO: Panggil fungsi delete di ViewModel nantinya
                            showDeleteDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text("Ya, Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) { Text("Batal", color = TextBlack) }
                },
                containerColor = Color.White
            )
        }
    }
}

// --- COMPONENTS ---

@Composable
fun FilterTabs(
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(options) { option ->
            val isSelected = option == selectedOption
            val containerColor = if (isSelected) BrandPrimary else Color.Transparent
            val contentColor = if (isSelected) Color.White else TextGrey
            val borderStroke = if (isSelected) null else BorderStroke(1.dp, Color.LightGray)

            Surface(
                modifier = Modifier
                    .height(36.dp)
                    .clickable { onOptionSelected(option) },
                shape = RoundedCornerShape(20.dp),
                color = containerColor,
                contentColor = contentColor,
                border = borderStroke
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Text(text = option, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

// E. Event Card (Saved Event)
@Composable
fun SavedEventCard(
    event: EventModel,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onActionClick: () -> Unit
) {
    val isPast = isEventPast(event.date)
    val statusText = if (isPast) "PAST" else "LIVE"
    val statusBg = if (isPast) StatusPastBg else StatusLiveBg
    val statusColor = if (isPast) StatusPastText else StatusLiveText

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Row(modifier = Modifier.padding(12.dp)) {
                // 🖼️ Thumbnail Event
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(if (event.posterId.isNotEmpty()) AppwriteService.getImageUrl(event.posterId) else "https://via.placeholder.com/150")
                        .crossfade(true).build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.LightGray)
                )

                Spacer(modifier = Modifier.width(16.dp))

                // 📝 Informasi Event
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = event.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextBlack,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatSavedDate(event.date),
                        fontSize = 12.sp,
                        color = TextGrey
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, null, tint = TextGrey, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = event.locationName,
                            fontSize = 12.sp,
                            color = TextGrey,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Divider(color = BgColor, thickness = 1.dp)

            // Bottom Actions Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // F. Badge Status Event (Kiri Bawah)
                Surface(
                    color = statusBg,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = statusText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }

                // G. Tombol Aksi & Hapus
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Tombol Edit/View
                    OutlinedButton(
                        onClick = onActionClick,
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier.height(32.dp),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if(isPast) TextGrey else BrandPrimary)
                    ) {
                        Icon(
                            imageVector = if (isPast) Icons.Outlined.Visibility else Icons.Outlined.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = if(isPast) TextGrey else BrandPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPast) "View" else "Edit",
                            fontSize = 12.sp,
                            color = if(isPast) TextGrey else BrandPrimary
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Tombol Hapus (Trash)
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Delete,
                            contentDescription = "Delete",
                            tint = Color.Red.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

// J. Empty State Saved Screen
@Composable
fun EmptySavedState(onExploreClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.CollectionsBookmark, // Ikon Bookmark/Collection
                contentDescription = null,
                tint = Color.LightGray,
                modifier = Modifier.size(100.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Belum ada event yang disimpan",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TextBlack
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Event favoritmu akan muncul di sini",
                color = TextGrey,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onExploreClick,
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                shape = RoundedCornerShape(50)
            ) {
                Text("Explore Events")
            }
        }
    }
}

// --- UTILS ---

fun isEventPast(dateString: String): Boolean {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val eventDate = sdf.parse(dateString)
        eventDate != null && eventDate.before(Date())
    } catch (e: Exception) { false }
}

fun formatSavedDate(dateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val outputFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val date = inputFormat.parse(dateString)
        outputFormat.format(date!!)
    } catch (e: Exception) { dateString }
}