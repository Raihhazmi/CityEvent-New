package com.cityevent.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import java.util.Calendar

// --- COLOR PALETTE (Local Names) ---
private val LocalBrandPrimary = Color(0xFF6200EE)
private val LocalTextGrey = Color(0xFF7B6F72)
private val LocalBgColor = Color(0xFFF9F9F9)
private val LocalCardWhite = Color.White
private val LocalTextBlack = Color(0xFF1D1617)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmitEventScreen(
    onNavigateBack: () -> Unit,
    viewModel: SubmitEventViewModel = viewModel()
) {
    val context = LocalContext.current

    // --- STATE UI ---
    val title by viewModel.title.collectAsState()
    val description by viewModel.description.collectAsState()
    val locationName by viewModel.locationName.collectAsState()
    val mapsLink by viewModel.mapsLink.collectAsState()
    val category by viewModel.category.collectAsState()
    val date by viewModel.selectedDate.collectAsState()
    val time by viewModel.selectedTime.collectAsState()
    val imageUri by viewModel.imageUri.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val uploadStatus by viewModel.uploadStatus.collectAsState()

    // --- VALIDASI FORM (Semua Required) ---
    val isFormValid = title.isNotEmpty() &&
            description.isNotEmpty() &&
            locationName.isNotEmpty() &&
            mapsLink.isNotEmpty() &&
            date.isNotEmpty() &&
            time.isNotEmpty() &&
            imageUri != null

    // Handle Upload Status
    LaunchedEffect(uploadStatus) {
        if (uploadStatus == true) {
            Toast.makeText(context, "Event Berhasil Dibuat!", Toast.LENGTH_LONG).show()
            viewModel.resetStatus()
            onNavigateBack() // Kembali ke Home
        } else if (uploadStatus == false) {
            Toast.makeText(context, "Gagal membuat event. Coba lagi.", Toast.LENGTH_SHORT).show()
            viewModel.resetStatus()
        }
    }

    // Image Picker
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> viewModel.onImageSelected(uri) }

    // Date & Time Picker Logic
    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, day ->
            // Format Database: 2025-12-31
            val formattedDate = String.format("%04d-%02d-%02d", year, month + 1, day)
            viewModel.selectedDate.value = formattedDate
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    val timePickerDialog = TimePickerDialog(
        context,
        { _, hour, minute ->
            // Format Database: 14:30
            val formattedTime = String.format("%02d:%02d", hour, minute)
            viewModel.selectedTime.value = formattedTime
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        true
    )

    Scaffold(
        topBar = {
            // A. HEADER (Fixed)
            CenterAlignedTopAppBar(
                title = { Text("Create Event", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) {
                        Text("Cancel", color = LocalTextGrey, fontSize = 16.sp)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = LocalCardWhite)
            )
        },
        bottomBar = {
            // 🔘 STICKY SUBMIT BUTTON (THE FIX)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp), // Shadow agar terlihat floating
                color = LocalCardWhite
            ) {
                Box(
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars) // Jarak aman dari tombol sistem HP
                        .padding(horizontal = 16.dp, vertical = 16.dp) // Padding luar tombol
                ) {
                    Button(
                        onClick = { viewModel.submitEvent(context) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp), // Tinggi Tombol Besar
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LocalBrandPrimary,
                            disabledContainerColor = Color.LightGray
                        ),
                        enabled = !isLoading && isFormValid // Disable jika form belum lengkap
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Text("Submit Event", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        containerColor = LocalBgColor
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // B. UPLOAD POSTER (Dashed Border)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(LocalCardWhite)
                    .clickable {
                        imagePickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                contentAlignment = Alignment.Center
            ) {
                if (imageUri != null) {
                    // Preview Gambar
                    AsyncImage(
                        model = imageUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Tombol Edit Kecil
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .background(Color.Black.copy(0.6f), CircleShape)
                            .padding(8.dp)
                    ) {
                        Icon(Icons.Default.Edit, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                } else {
                    // Tampilan Dashed Border jika belum ada gambar
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 20f), 0f))
                        drawRoundRect(color = Color.LightGray, style = stroke, cornerRadius = androidx.compose.ui.geometry.CornerRadius(16.dp.toPx()))
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AddAPhoto, null, tint = LocalBrandPrimary, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Tap to upload poster", color = LocalTextGrey, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // C. INFORMASI UTAMA
            InputSection(label = "Event Title (Required)") {
                CustomTextField(
                    value = title,
                    onValueChange = { if (it.length <= 255) viewModel.title.value = it },
                    placeholder = "e.g. Downtown Jazz Night"
                )
            }

            InputSection(label = "About Event (Required)") {
                CustomTextField(
                    value = description,
                    onValueChange = { if (it.length <= 1000) viewModel.description.value = it },
                    placeholder = "Tell people what’s happening...",
                    singleLine = false,
                    height = 120.dp
                )
                Text("${description.length}/1000", fontSize = 12.sp, color = LocalTextGrey, modifier = Modifier.align(Alignment.End))
            }

            // D. TANGGAL & WAKTU
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    InputLabel("Date")
                    ClickableInputBox(
                        text = if (date.isEmpty()) "Select Date" else date,
                        icon = Icons.Default.CalendarToday,
                        onClick = { datePickerDialog.show() }
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    InputLabel("Time")
                    ClickableInputBox(
                        text = if (time.isEmpty()) "Select Time" else time,
                        icon = Icons.Default.Schedule,
                        onClick = { timePickerDialog.show() }
                    )
                }
            }

            // E. LOKASI & MAPS
            InputSection(label = "Location Name") {
                CustomTextField(
                    value = locationName,
                    onValueChange = { if (it.length <= 500) viewModel.locationName.value = it },
                    placeholder = "Where is it? (e.g. Central Park)",
                    icon = Icons.Default.LocationOn
                )
            }

            InputSection(label = "Google Maps Link (Required)") {
                CustomTextField(
                    value = mapsLink,
                    onValueChange = { viewModel.mapsLink.value = it },
                    placeholder = "https://goo.gl/maps/xxxx",
                    icon = Icons.Default.Link,
                    keyboardType = KeyboardType.Uri
                )
                if (mapsLink.isNotEmpty() && !mapsLink.startsWith("http")) {
                    Text("Must be a valid URL starting with http/https", color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }

            // F. KATEGORI
            InputSection(label = "Category") {
                CategoryDropdown(
                    selectedCategory = category,
                    onCategorySelected = { viewModel.category.value = it }
                )
            }

            // Spacer bawah agar form terakhir tidak tertutup tombol submit
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ==========================================
// 🎨 REUSABLE COMPONENTS
// ==========================================

@Composable
fun InputSection(label: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        InputLabel(label)
        content()
    }
}

@Composable
fun InputLabel(text: String) {
    Text(
        text = text,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        color = LocalTextBlack,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
fun ClickableInputBox(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(LocalCardWhite, RoundedCornerShape(12.dp))
            .border(1.dp, LocalTextGrey.copy(0.3f), RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = LocalBrandPrimary, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(text, color = if (text.startsWith("Select")) LocalTextGrey else LocalTextBlack)
        }
    }
}

@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    singleLine: Boolean = true,
    height: androidx.compose.ui.unit.Dp = 56.dp,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = LocalTextGrey) },
        leadingIcon = if (icon != null) { { Icon(icon, null, tint = LocalBrandPrimary) } } else null,
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(LocalCardWhite, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = LocalBrandPrimary,
            unfocusedBorderColor = LocalTextGrey.copy(0.3f),
            focusedContainerColor = LocalCardWhite,
            unfocusedContainerColor = LocalCardWhite
        ),
        singleLine = singleLine,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = ImeAction.Next)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDropdown(selectedCategory: String, onCategorySelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val categories = listOf("Music", "Festival", "Workshop", "Food", "Sport", "Tech", "Education")

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedCategory,
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
                .background(LocalCardWhite, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = LocalBrandPrimary,
                unfocusedBorderColor = LocalTextGrey.copy(0.3f),
                focusedContainerColor = LocalCardWhite,
                unfocusedContainerColor = LocalCardWhite
            )
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(LocalCardWhite)
        ) {
            categories.forEach { item ->
                DropdownMenuItem(
                    text = { Text(text = item) },
                    onClick = {
                        onCategorySelected(item)
                        expanded = false
                    }
                )
            }
        }
    }
}