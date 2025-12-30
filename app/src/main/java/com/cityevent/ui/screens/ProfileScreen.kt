package com.cityevent.ui.screens

import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.SubcomposeAsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest

// --- SHARED COLORS ---
private val ProfilePrimary = Color(0xFF6200EE)
private val ProfileRed = Color(0xFFD32F2F)
private val ProfileText = Color(0xFF1D1617)
private val ProfileGrey = Color(0xFF7B6F72)
private val ProfileBg = Color(0xFFF9F9F9)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    onNavigate: (String) -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val context = LocalContext.current

    // State Dialogs
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showCityDialog by remember { mutableStateOf(false) }
    var showInterestDialog by remember { mutableStateOf(false) }

    // --- PERBAIKAN PHOTO PICKER ---
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri: Uri? -> // Tipe eksplisit Uri?
            if (uri != null) {
                Toast.makeText(context, "Sedang mengupload...", Toast.LENGTH_SHORT).show()
                viewModel.updateProfilePhoto(context, uri)
            } else {
                Log.d("PROFILE_UI", "No media selected")
            }
        }
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Profile", fontWeight = FontWeight.Bold, color = ProfileText) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = { BottomNavBar(onNavigate = onNavigate, currentRoute = "profile") },
        containerColor = ProfileBg
    ) { padding ->

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ProfilePrimary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1️⃣ BAGIAN FOTO PROFIL
                Box(contentAlignment = Alignment.BottomEnd) {

                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(
                                if (uiState.photoUrl.isNotEmpty()) uiState.photoUrl
                                else "https://ui-avatars.com/api/?name=${uiState.name}&background=random&size=200&bold=true"
                            )
                            .crossfade(true)
                            .size(600, 600) // Resize
                            .memoryCachePolicy(CachePolicy.ENABLED)
                            .diskCachePolicy(CachePolicy.DISABLED)
                            .error(android.R.drawable.ic_menu_report_image)
                            .build(),
                        contentDescription = "Profile Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .border(3.dp, Color.White, CircleShape)
                            .background(Color.LightGray)
                            .clickable {
                                // Panggil picker dengan request ImageOnly
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        loading = {
                            CircularProgressIndicator(modifier = Modifier.padding(30.dp), color = ProfilePrimary)
                        }
                    )

                    // Ikon Kamera
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(ProfilePrimary, CircleShape)
                            .border(2.dp, Color.White, CircleShape)
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CameraAlt, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(uiState.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = ProfileText)
                Text(uiState.email, fontSize = 14.sp, color = ProfileGrey)

                Spacer(modifier = Modifier.height(32.dp))

                // 2️⃣ CITY & INTERESTS
                SectionHeader("Preferred City", onEdit = { showCityDialog = true })
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(40.dp).background(ProfilePrimary.copy(0.1f), CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.LocationOn, null, tint = ProfilePrimary)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(uiState.city, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ProfileText)
                            Text("Primary location", fontSize = 12.sp, color = ProfileGrey)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                SectionHeader("Interests", onEdit = { showInterestDialog = true })
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.interests.forEach { interest ->
                        SuggestionChip(
                            onClick = { },
                            label = { Text(interest) },
                            enabled = true,
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = ProfilePrimary.copy(alpha = 0.05f),
                                labelColor = ProfilePrimary
                            ),
                            border = BorderStroke(1.dp, ProfilePrimary.copy(alpha = 0.3f))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(50.dp))

                // 3️⃣ TOMBOL LOGOUT
                Button(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ProfileRed.copy(alpha = 0.1f), contentColor = ProfileRed),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ProfileRed.copy(alpha = 0.3f))
                ) {
                    Icon(Icons.Default.Logout, null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Log Out", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(50.dp))
            }
        }

        // --- DIALOGS ---

        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                title = { Text("Log Out?") },
                text = { Text("Apakah kamu yakin ingin keluar dari akun ini?") },
                confirmButton = {
                    Button(
                        onClick = {
                            showLogoutDialog = false
                            viewModel.logout { onNavigate("login") }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ProfileRed)
                    ) { Text("Ya, Keluar") }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutDialog = false }) { Text("Batal", color = ProfileText) }
                },
                containerColor = Color.White
            )
        }

        if (showCityDialog) {
            CitySelectionDialog(
                currentCity = uiState.city,
                onDismiss = { showCityDialog = false },
                onCitySelected = { newCity ->
                    viewModel.updateCity(newCity)
                    showCityDialog = false
                }
            )
        }

        if (showInterestDialog) {
            InterestSelectionDialog(
                currentInterests = uiState.interests,
                onDismiss = { showInterestDialog = false },
                onSave = { newInterests ->
                    viewModel.updateInterests(newInterests)
                    showInterestDialog = false
                }
            )
        }
    }
}

// --- SUB COMPONENTS ---

@Composable
fun SectionHeader(title: String, showEdit: Boolean = true, onEdit: () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ProfileText)
        if (showEdit) {
            Text("Edit", fontSize = 14.sp, color = ProfilePrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { onEdit() })
        }
    }
}

@Composable
fun CitySelectionDialog(
    currentCity: String,
    onDismiss: () -> Unit,
    onCitySelected: (String) -> Unit
) {
    val cities = listOf("Banjarbaru", "Banjarmasin", "Martapura", "Pelaihari", "Rantau")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pilih Kota Utama") },
        text = {
            Column {
                cities.forEach { city ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onCitySelected(city) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (city == currentCity),
                            onClick = { onCitySelected(city) },
                            colors = RadioButtonDefaults.colors(selectedColor = ProfilePrimary)
                        )
                        Text(text = city, fontSize = 16.sp, color = ProfileText)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal", color = ProfileGrey) } },
        containerColor = Color.White
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun InterestSelectionDialog(
    currentInterests: List<String>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    val allInterests = listOf("Music", "Tech", "Art", "Food & Drink", "Sports", "Gaming", "Business", "Health")
    val selectedOptions = remember { mutableStateListOf<String>().apply { addAll(currentInterests) } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pilih Minat") },
        text = {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                allInterests.forEach { interest ->
                    val isSelected = selectedOptions.contains(interest)
                    FilterChip(
                        selected = isSelected,
                        onClick = { if (isSelected) selectedOptions.remove(interest) else selectedOptions.add(interest) },
                        label = { Text(interest) },
                        enabled = true,
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ProfilePrimary.copy(alpha = 0.2f), selectedLabelColor = ProfilePrimary),
                        border = FilterChipDefaults.filterChipBorder(enabled = true, selected = isSelected, borderColor = Color.LightGray)
                    )
                }
            }
        },
        confirmButton = { Button(onClick = { onSave(selectedOptions) }, colors = ButtonDefaults.buttonColors(containerColor = ProfilePrimary)) { Text("Simpan") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal", color = ProfileGrey) } },
        containerColor = Color.White
    )
}