package com.cityevent.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.cityevent.di.AppwriteService
import java.text.SimpleDateFormat
import java.util.Locale

// --- COLOR PALETTE ---
// CATATAN: BrandPrimary, TextBlack, TextGrey, BgColor, CardWhite
// DIHAPUS DARI SINI karena sudah diambil dari HomeScreen.kt (Shared)

private val BrandDanger = Color(0xFFD32F2F) // Merah untuk Hapus (Tetap disini karena unik)

@Composable
fun EventDetailScreen(
    eventId: String,
    onNavigateBack: () -> Unit,
    viewModel: EventDetailViewModel = viewModel()
) {
    val eventState by viewModel.event.collectAsState()
    val isLoadingState by viewModel.isLoading.collectAsState()
    val deleteStatus by viewModel.deleteStatus.collectAsState()

    // State untuk UI
    var showMenu by remember { mutableStateOf(false) } // Dropdown Menu
    var showDeleteDialog by remember { mutableStateOf(false) } // Konfirmasi Dialog
    val isBookmarked by viewModel.isBookmarked.collectAsState()

    val context = LocalContext.current

    // Load Data
    LaunchedEffect(eventId) {
        viewModel.loadEvent(eventId)
    }

    // Handle Delete Result
    LaunchedEffect(deleteStatus) {
        if (deleteStatus == true) {
            Toast.makeText(context, "Event berhasil dihapus", Toast.LENGTH_SHORT).show()
            viewModel.resetDeleteStatus()
            onNavigateBack() // Kembali ke Home
        } else if (deleteStatus == false) {
            Toast.makeText(context, "Gagal menghapus event", Toast.LENGTH_SHORT).show()
            viewModel.resetDeleteStatus()
        }
    }

    Scaffold(
        bottomBar = {
            if (!isLoadingState && eventState != null) {
                StickyLocationButton(mapsUrl = eventState!!.mapsLink)
            }
        },
        containerColor = BgColor // Menggunakan BgColor dari HomeScreen.kt
    ) { paddingValues ->
        if (isLoadingState) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = BrandPrimary) // Menggunakan BrandPrimary dari HomeScreen.kt
            }
        } else if (eventState == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Event not found", color = TextGrey)
            }
        } else {
            val data = eventState!!

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
            ) {
                // A. HERO SECTION
                Box(modifier = Modifier.height(350.dp).fillMaxWidth()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(if (data.posterId.isNotEmpty()) AppwriteService.getImageUrl(data.posterId) else "https://via.placeholder.com/500")
                            .crossfade(true).build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Gradient Overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(
                                colors = listOf(Color.Black.copy(0.4f), Color.Transparent, Color.Black.copy(0.6f))
                            ))
                    )

                    // TOP ACTIONS BAR
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp, start = 20.dp, end = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Back Button
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color.White.copy(0.3f), CircleShape)
                                .border(1.dp, Color.White.copy(0.5f), CircleShape)
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }

                        // Right Actions (Fav & Menu)
                        Row {
                            // Fav Button
                            IconButton(
                                onClick = { viewModel.toggleBookmark() },
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color.White.copy(0.3f), CircleShape)
                                    .border(1.dp, Color.White.copy(0.5f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Fav",
                                    tint = if (isBookmarked) Color.Red else Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))

                            // MENU BUTTON (Titik Tiga)
                            Box {
                                IconButton(
                                    onClick = { showMenu = true },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(Color.White.copy(0.3f), CircleShape)
                                        .border(1.dp, Color.White.copy(0.5f), CircleShape)
                                ) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Color.White)
                                }

                                // DROPDOWN MENU
                                DropdownMenu(
                                    expanded = showMenu,
                                    onDismissRequest = { showMenu = false },
                                    modifier = Modifier.background(CardWhite) // Pakai CardWhite Global
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Share Event", color = TextBlack) },
                                        onClick = { showMenu = false },
                                        leadingIcon = { Icon(Icons.Outlined.Share, null, tint = TextBlack) }
                                    )
                                    HorizontalDivider()
                                    // TOMBOL HAPUS (DANGER)
                                    DropdownMenuItem(
                                        text = { Text("Hapus Event", color = BrandDanger, fontWeight = FontWeight.Bold) },
                                        onClick = {
                                            showMenu = false
                                            showDeleteDialog = true
                                        },
                                        leadingIcon = { Icon(Icons.Outlined.Delete, null, tint = BrandDanger) }
                                    )
                                }
                            }
                        }
                    }
                }

                // B. EVENT INFO CARD
                Column(
                    modifier = Modifier
                        .offset(y = (-24).dp)
                        .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                        .background(BgColor)
                        .padding(24.dp)
                ) {
                    Text(
                        text = data.title,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextBlack,
                        lineHeight = 34.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, null, tint = BrandPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = data.locationName,
                            fontSize = 16.sp,
                            color = TextGrey,
                            maxLines = 1
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Badges
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = BrandPrimary.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = data.category.uppercase(),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Surface(
                            color = Color(0xFFFFD700).copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Star, null, tint = Color(0xFFFFA000), modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("4.8", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFA000))
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 24.dp), color = Color.LightGray.copy(0.4f))

                    // C. DATE & TIME
                    Row(modifier = Modifier.fillMaxWidth()) {
                        InfoBox(
                            icon = Icons.Default.CalendarMonth,
                            label = "Date",
                            value = formatDate(data.date),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        InfoBox(
                            icon = Icons.Default.Schedule,
                            label = "Time",
                            value = formatTimeDetail(data.date),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text("About Event", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextBlack)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = data.description,
                        fontSize = 15.sp,
                        color = TextGrey,
                        lineHeight = 24.sp
                    )

                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }

        // KONFIRMASI DIALOG HAPUS
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Hapus Event?") },
                text = { Text("Event ini akan dihapus permanen dan tidak bisa dikembalikan.") },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteEvent(eventId)
                            showDeleteDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandDanger)
                    ) {
                        Text("Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Batal", color = TextBlack)
                    }
                },
                containerColor = CardWhite,
                titleContentColor = TextBlack,
                textContentColor = TextGrey
            )
        }
    }
}

// --- SUB COMPONENTS ---

@Composable
fun InfoBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(CardWhite, RoundedCornerShape(12.dp))
            .border(1.dp, Color.LightGray.copy(0.3f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(BrandPrimary.copy(0.1f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = BrandPrimary, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(label, fontSize = 12.sp, color = TextGrey)
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextBlack, maxLines = 1)
        }
    }
}

// CTA LOKASI
@Composable
fun StickyLocationButton(mapsUrl: String) {
    val uriHandler = LocalUriHandler.current
    val hasMap = mapsUrl.isNotEmpty() && mapsUrl.length > 5

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 24.dp,
        color = CardWhite,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = {
                    if (hasMap) {
                        try {
                            uriHandler.openUri(mapsUrl)
                        } catch (e: Exception) { }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (hasMap) BrandPrimary else Color.LightGray,
                    contentColor = Color.White
                ),
                enabled = hasMap
            ) {
                Icon(Icons.Default.Map, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (hasMap) "Periksa Lokasi" else "Lokasi Belum Tersedia",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// --- UTILS FORMAT DATE ---
fun formatDate(isoString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSX", Locale.getDefault())
        val date = inputFormat.parse(isoString)
        SimpleDateFormat("MMM dd, EEE", Locale.getDefault()).format(date!!)
    } catch (e: Exception) { "Unknown Date" }
}

fun formatTimeDetail(isoString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSX", Locale.getDefault())
        val date = inputFormat.parse(isoString)
        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(date!!)
    } catch (e: Exception) { "Unknown Time" }
}