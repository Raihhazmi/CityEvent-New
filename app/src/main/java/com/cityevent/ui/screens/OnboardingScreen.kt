package com.cityevent.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cityevent.R
import kotlinx.coroutines.launch

// Definisi warna agar konsisten (Bisa dipindah ke ui/theme/Color.kt nanti)
private val BrandPurple = Color(0xFF6200EE)
private val TextPrimary = Color(0xFF1D1617) // Hitam pekat untuk judul
private val TextSecondary = Color(0xFF7B6F72) // Abu-abu lembut untuk deskripsi

data class OnboardingPage(
    val title: String,
    val description: String,
    val imageRes: Int? = null,
    val iconVector: ImageVector? = null
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(onNavigateToLogin: () -> Unit) {
    val pages = listOf(
        OnboardingPage(
            title = "Discover Nearby",
            description = "Temukan konser, workshop, dan event seru di sekitarmu dengan mudah.",
            imageRes = R.drawable.onboarding_image
        ),
        OnboardingPage(
            title = "Create & Share",
            description = "Punya acara sendiri? Promosikan event kamu ke ribuan pengguna di kotamu.",
            iconVector = Icons.Default.Edit
        ),
        OnboardingPage(
            title = "Stay Updated",
            description = "Atur jadwalmu dan jangan sampai ketinggalan event favorit dengan fitur kalender.",
            iconVector = Icons.Default.DateRange
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White) // Bisa diganti warna off-white (misal 0xFFF8F8F8) agar lebih lembut
    ) {
        // --- TOP BAR (Tombol Skip) ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.End
        ) {
            if (pagerState.currentPage < pages.size - 1) {
                TextButton(onClick = onNavigateToLogin) {
                    Text("Skip", color = TextSecondary, fontSize = 16.sp)
                }
            } else {
                Spacer(modifier = Modifier.height(48.dp))
            }
        }

        // --- BAGIAN TENGAH (Slider Konten) ---
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f) // Mengisi ruang tengah
        ) { position ->
            val page = pages[position]
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                // Mengatur konten agar lebih naik sedikit, tidak terlalu tengah mati
                verticalArrangement = Arrangement.Top,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp) // Padding samping lebih besar agar teks tidak mepet
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                // --- GAMBAR/IKON DENGAN FRAME MODERN ---
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f), // Membuat wadah menjadi persegi (responsif)
                    shape = RoundedCornerShape(28.dp), // Sudut sangat membulat
                    shadowElevation = 10.dp, // Memberikan efek bayangan/mengambang
                    color = Color.White // Warna latar belakang frame
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(16.dp)) {
                        if (page.imageRes != null) {
                            Image(
                                painter = painterResource(id = page.imageRes),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit // Atau Crop jika ingin gambar memenuhi kotak
                            )
                        } else if (page.iconVector != null) {
                            Icon(
                                imageVector = page.iconVector,
                                contentDescription = null,
                                modifier = Modifier.size(150.dp),
                                tint = BrandPurple
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(48.dp))

                // --- JUDUL ---
                Text(
                    text = page.title,
                    fontSize = 30.sp, // Lebih besar
                    fontWeight = FontWeight.ExtraBold, // Lebih tebal
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // --- DESKRIPSI ---
                Text(
                    text = page.description,
                    fontSize = 16.sp,
                    color = TextSecondary, // Warna abu-abu lebih lembut
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp // Jarak antar baris lebih lega
                )
            }
        }

        // --- BAGIAN BAWAH (Indikator & Tombol) ---
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            // --- INDIKATOR MODERN (Garis yang memanjang) ---
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 32.dp)
            ) {
                repeat(pages.size) { iteration ->
                    val isSelected = pagerState.currentPage == iteration
                    // Animasi lebar indikator
                    val width by animateDpAsState(targetValue = if (isSelected) 24.dp else 8.dp, label = "width")
                    val color = if (isSelected) BrandPurple else Color.LightGray.copy(alpha = 0.5f)

                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .height(8.dp)
                            .width(width) // Lebar berubah sesuai status aktif
                            .clip(RoundedCornerShape(50)) // Bentuk kapsul/lonjong
                            .background(color)
                    )
                }
            }

            // --- TOMBOL UTAMA ---
            Button(
                onClick = {
                    if (pagerState.currentPage < pages.size - 1) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    } else {
                        onNavigateToLogin()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPurple),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 6.dp,
                    pressedElevation = 2.dp
                )
            ) {
                Text(
                    text = if (pagerState.currentPage == pages.size - 1) "Get Started" else "Next",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}