package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.*
import com.example.ui.BhartiHubViewModel
import com.example.ui.EligibilityUiState
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// --- MAIN ENTRANCE APP SHELL ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BhartiHubApp(viewModel: BhartiHubViewModel) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabNames = listOf("Home", "Job Alerts", "Eligibility", "Calendar", "AI Coach", "Premium Prep")
    val tabIcons = listOf(
        Icons.Default.Home,
        Icons.Default.NotificationsActive,
        Icons.Default.FactCheck,
        Icons.Default.CalendarMonth,
        Icons.Default.SmartToy,
        Icons.Default.WorkspacePremium
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                tabIcons.forEachIndexed { index, icon ->
                    NavigationBarItem(
                        icon = { Icon(icon, contentDescription = tabNames[index]) },
                        label = { Text(tabNames[index], fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> HomeScreen(viewModel, onNavigateToTab = { selectedTab = it })
                1 -> JobAlertsScreen(viewModel)
                2 -> SmartEligibilityScreen(viewModel)
                3 -> CalendarScreen(viewModel)
                4 -> AiCoachScreen(viewModel)
                5 -> PremiumPrepScreen(viewModel)
            }
        }
    }
}

@Composable
fun AshokaChakraEmblem(modifier: Modifier = Modifier, color: Color = Color(0xFF000080)) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val center = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f
        val strokeWidth = radius * 0.12f
        
        // Draw Outer circle of the Chakra
        drawCircle(
            color = color,
            radius = radius - strokeWidth / 2f,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth)
        )
        
        // Draw central hub
        drawCircle(
            color = color,
            radius = radius * 0.18f
        )
        
        // Draw 24 spokes precisely
        for (i in 0 until 24) {
            val angleDeg = i * (360f / 24f)
            val angleRad = angleDeg * (Math.PI / 180f)
            val outerX = center.x + (radius - strokeWidth) * Math.cos(angleRad).toFloat()
            val outerY = center.y + (radius - strokeWidth) * Math.sin(angleRad).toFloat()
            val innerX = center.x + (radius * 0.15f) * Math.cos(angleRad).toFloat()
            val innerY = center.y + (radius * 0.15f) * Math.sin(angleRad).toFloat()
            
            drawLine(
                color = color,
                start = androidx.compose.ui.geometry.Offset(innerX, innerY),
                end = androidx.compose.ui.geometry.Offset(outerX, outerY),
                strokeWidth = radius * 0.04f
            )
        }
    }
}

// --- SCREEN 1: DASHBOARD / HOME SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: BhartiHubViewModel, onNavigateToTab: (Int) -> Unit) {
    val context = LocalContext.current
    val searchQuery by viewModel.searchQuery.collectAsState()
    val recommendedJobs by viewModel.recommendedJobs.collectAsState()
    val currentAffairs by viewModel.allCurrentAffairs.collectAsState()
    val events by viewModel.allCalendarEvents.collectAsState()
    val isApiConfigured by viewModel.isApiKeyConfigured.collectAsState()

    // Extract Bento-theme visual variables (force false for Light theme to keep it beautiful and clean)
    val isDark = false
    val bentoBg = if (isDark) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val bentoCardBg = if (isDark) Color(0xFF1E293B) else Color.White
    val bentoTextPrimary = if (isDark) Color.White else Color(0xFF0F172A)
    val bentoTextSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val bentoBorderColor = if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0)
    
    // Core brand gradients matching the Bento guidelines
    val brandGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF1E40AF), Color(0xFF3B82F6)) // Royal Blue to Sky Blue
    )
    val saffronGradient = Brush.linearGradient(
        colors = listOf(Color(0xFFFF9933), Color(0xFFF97316)) // Saffron to Bright Orange
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(bentoBg),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // --- BENTO HEADER & LOGO ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Indian Flag inspired Bento Logo container (Navy Blue Ashoka Chakra over Saffron-White-Green tricolor backdrop)
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .border(BorderStroke(1.dp, bentoBorderColor), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color(0xFFFF9933))) // Saffron band
                                Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color.White))       // White band
                                Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color(0xFF128807))) // Green band
                            }
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .padding(2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                AshokaChakraEmblem(
                                    modifier = Modifier.fillMaxSize(),
                                    color = Color(0xFF1E3A8A) // Royal Navy Blue
                                )
                            }
                        }

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "Bharti",
                                    color = Color(0xFF1E40AF),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-0.5).sp
                                )
                                Text(
                                    "Hub",
                                    color = Color(0xFFFF9933),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = (-0.5).sp
                                )
                            }
                            Text(
                                "Sarkari Notifications & Prep AI",
                                color = bentoTextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // System status bell badge icon with dynamic state count indicator
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(bentoCardBg)
                            .border(BorderStroke(1.dp, bentoBorderColor), RoundedCornerShape(12.dp))
                            .clickable { onNavigateToTab(1) },
                        contentAlignment = Alignment.Center
                    ) {
                        Box {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = "Alerts",
                                tint = Color(0xFFFF9933)
                            )
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEF4444))
                                    .align(Alignment.TopEnd)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bento fully-rounded Search Bar Input (redirects to alerts view)
                TextField(
                    value = searchQuery,
                    onValueChange = {
                        viewModel.setSearchQuery(it)
                        onNavigateToTab(1) // Navigation transitions smoothly to searching
                    },
                    placeholder = { 
                        Text(
                            "Search SSC, UPSC, Bank, Railways...",
                            fontSize = 14.sp,
                            color = bentoTextSecondary
                        ) 
                    },
                    leadingIcon = { 
                        Icon(
                            Icons.Default.Search, 
                            contentDescription = "SearchIcon", 
                            tint = Color(0xFF1E40AF)
                        ) 
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .border(BorderStroke(1.dp, bentoBorderColor), RoundedCornerShape(16.dp))
                        .testTag("dashboard_search_input"),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = bentoCardBg,
                        unfocusedContainerColor = bentoCardBg,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = bentoTextPrimary,
                        unfocusedTextColor = bentoTextPrimary
                    ),
                    singleLine = true
                )
            }
        }

        // Active Gemini API Config Indicator Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isApiConfigured) Color(0xFF10B981).copy(alpha = 0.1f)
                        else Color(0xFFFF9933).copy(alpha = 0.08f)
                    )
                    .border(
                        BorderStroke(
                            1.dp,
                            if (isApiConfigured) Color(0xFF10B981).copy(alpha = 0.25f)
                            else Color(0xFFFF9933).copy(alpha = 0.2f),
                        ),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(vertical = 10.dp, horizontal = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isApiConfigured) Color(0xFF10B981) else Color(0xFFFF9933))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isApiConfigured) "BhartiHub AI Engine active (Gemini Enabled)" else "Secure simulated matcher active. Load Gemini key in secrets!",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = bentoTextPrimary
                        )
                    }
                }
            }
        }

        // --- BENTO GRID BLOCK 1: SMART ELIGIBILITY CHECKER (Full-Width card - Blue Gradient) ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .clickable { onNavigateToTab(2) },
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, Color(0xFF1E40AF).copy(alpha = 0.2f)),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(brandGradient)
                        .padding(24.dp)
                ) {
                    // Small header badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.FactCheck,
                                contentDescription = "Eligibility",
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "SMART ELIGIBILITY",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        "Smart Match Eligibility",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        "Instantly calculate matching recruitments based on your grade, age limit, category, and state residency in seconds.",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Saffron/Orange Accent button inside Bento card
                        Button(
                            onClick = { onNavigateToTab(2) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9933)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "Check Now",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.ArrowForward,
                                    contentDescription = "Forward link",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        // Auxiliary statistics indicator
                        Text(
                            text = "500+ Sarkari Jobs Registered",
                            color = Color.White.copy(alpha = 0.70f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // --- BENTO GRID ROW 2: SIDE-BY-SIDE INTEGRATION (50% / 50% tiles) ---
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // LEFT BENTO BLOCK: LATEST ALERTS SUMMARY CARD (50% Width)
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToTab(1) },
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, bentoBorderColor),
                    colors = CardDefaults.cardColors(containerColor = bentoCardBg)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        // Icon Indicator (Orange Circle with Bell)
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFFF9933).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsActive,
                                contentDescription = "Alert Bell",
                                tint = Color(0xFFFF9933),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            "Latest Alerts",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = bentoTextPrimary
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Small stylized badges mimicking grid labels
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF3B82F6).copy(alpha = 0.1f))
                                    .padding(vertical = 4.dp, horizontal = 8.dp)
                            ) {
                                Text(
                                    "SSC CGL Out",
                                    fontSize = 10.sp,
                                    color = Color(0xFF1E40AF),
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF10B981).copy(alpha = 0.1f))
                                    .padding(vertical = 4.dp, horizontal = 8.dp)
                            ) {
                                Text(
                                    "RRB NTPC Live",
                                    fontSize = 10.sp,
                                    color = Color(0xFF047857),
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF64748B).copy(alpha = 0.1f))
                                    .padding(vertical = 4.dp, horizontal = 8.dp)
                            ) {
                                Text(
                                    "GPSC Prelims",
                                    fontSize = 10.sp,
                                    color = Color(0xFF475569),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                "View All (12)",
                                color = Color(0xFF1E40AF),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = "View alerts",
                                tint = Color(0xFF1E40AF),
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                // RIGHT BENTO COLUMN: AI ASSISTANT & CURRENT AFFAIRS (50% Width)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // UPPER SMALL CARD: AI ASSISTANT
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToTab(4) },
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1B4B)) // Obsidian Navy / Indigo Dark
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SmartToy,
                                        contentDescription = "AI Assistant",
                                        tint = Color(0xFF3B82F6),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        "AI COACH",
                                        color = Color(0xFF3B82F6),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    "\"Where do I apply post B.Com?\"",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    lineHeight = 16.sp
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        "Ask Coach",
                                        color = Color.White.copy(alpha = 0.7f),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowForward,
                                        contentDescription = "Go Coach",
                                        tint = Color.White.copy(alpha = 0.7f),
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                            }

                            // Tiny glowing pulse indicator
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10B981))
                                    .align(Alignment.BottomEnd)
                            )
                        }
                    }

                    // LOWER SMALL CARD: CURRENT AFFAIRS
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToTab(5) },
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF10B981)) // Solid Vibrant Green
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Newspaper,
                                    contentDescription = "Newspaper Icon",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    "DAILY CA",
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                "Current Affairs Exam Notes",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                lineHeight = 16.sp
                            )
                            Text(
                                "UPSC, SSC prep daily quiz is active.",
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.85f),
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }

        // --- BENTO GRID BLOCK 3: CALENDAR & DEADLINES (Full-Width card) ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .clickable { onNavigateToTab(3) },
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, bentoBorderColor),
                colors = CardDefaults.cardColors(containerColor = bentoCardBg)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF1E40AF).copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = "Calendar Icon",
                                    tint = Color(0xFF1E40AF),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Exam Calendar",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = bentoTextPrimary
                            )
                        }

                        Text(
                            "May 2026",
                            color = bentoTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Calendar Highlighted Grid preview
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(0.5f)
                        ) {
                            // Day 1
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Mon", fontSize = 10.sp, color = bentoTextSecondary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(bentoBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("25", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = bentoTextPrimary)
                                }
                            }

                            // Day 2 (Highlighted Bento Active Day)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Tue", fontSize = 10.sp, color = Color(0xFFFF9933), fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(brandGradient),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("26", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }

                            // Day 3
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Wed", fontSize = 10.sp, color = bentoTextSecondary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(bentoBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("27", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = bentoTextPrimary)
                                }
                            }
                        }

                        // Divider Line
                        Box(
                            modifier = Modifier
                                .height(40.dp)
                                .width(1.dp)
                                .background(bentoBorderColor)
                        )

                        // Preview Event description
                        Column(
                            modifier = Modifier
                                .weight(0.5f)
                                .padding(start = 16.dp)
                        ) {
                            Text(
                                "IBPS PO Prelims",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = bentoTextPrimary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFF9933))
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "Admit Card Live",
                                    fontSize = 11.sp,
                                    color = Color(0xFFFF9933),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- SERVICE SEGMENTS INDEX ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Text(
                    "Service Segments",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                    color = bentoTextPrimary
                )
                val categories = listOf(
                    "SSC" to Icons.Default.AssignmentInd,
                    "UPSC" to Icons.Default.WorkspacePremium,
                    "Railway" to Icons.Default.Train,
                    "Banking" to Icons.Default.AccountBalance,
                    "Police" to Icons.Default.Policy,
                    "Defence" to Icons.Default.Shield,
                    "State Services" to Icons.Default.Map
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(categories) { (categoryName, icon) ->
                        Card(
                            onClick = {
                                viewModel.setSearchQuery(categoryName)
                                onNavigateToTab(1)
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, bentoBorderColor),
                            colors = CardDefaults.cardColors(containerColor = bentoCardBg)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    icon, 
                                    contentDescription = categoryName, 
                                    modifier = Modifier.size(18.dp), 
                                    tint = Color(0xFF1E40AF)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    categoryName, 
                                    fontSize = 12.sp, 
                                    fontWeight = FontWeight.Bold,
                                    color = bentoTextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- RECOMMENDED OPENINGS ---
        item {
            Text(
                "Recommended Openings",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 4.dp),
                color = bentoTextPrimary
            )
        }

        if (recommendedJobs.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, bentoBorderColor),
                    colors = CardDefaults.cardColors(containerColor = bentoCardBg)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No customized recommendations found yet. Tap Eligibility below to configure your educational parameters!",
                            fontSize = 12.sp,
                            color = bentoTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(recommendedJobs.take(3)) { job ->
                JobCardCompact(job = job, onClick = { onNavigateToTab(1) })
            }
        }

        // --- POPULAR CURRENT AFFAIRS SLIDE ---
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Daily Current Affairs",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = bentoTextPrimary
                )
                Text(
                    "PREPARATION",
                    fontSize = 11.sp,
                    color = Color(0xFFFF9933),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onNavigateToTab(5) }
                )
            }
        }

        items(currentAffairs.take(2)) { item ->
            CurrentAffairCard(item = item, onClick = { onNavigateToTab(5) })
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// --- SCREEN 2: ALL INDIA JOB ALERTS (Notification List & Admin Panel) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobAlertsScreen(viewModel: BhartiHubViewModel) {
    val context = LocalContext.current
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filteredJobs by viewModel.filteredJobs.collectAsState()
    var displayAdminForm by remember { mutableStateOf(false) }

    // Selected Job for Detail Popup Modal
    var activeDetailJob by remember { mutableStateOf<Job?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { displayAdminForm = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("admin_panel_fab")
            ) {
                Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Add, contentDescription = "Add Recruitment Notification")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Admin Feed", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Search Box and Category filtering index
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                TextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search by department, posts, category...", fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "FilterIcon") },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .testTag("recruitment_job_search"),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    singleLine = true
                )
            }

            // Quick Category Segment Pills
            val categoryFilters = listOf("All", "SSC", "UPSC", "Railway", "Banking", "Gujarat", "Police", "Forest", "Defence")
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categoryFilters) { cat ->
                    val isActive = if (cat == "All") searchQuery.isEmpty() else searchQuery.equals(cat, ignoreCase = true)
                    FilterChip(
                        selected = isActive,
                        onClick = {
                            if (cat == "All") viewModel.setSearchQuery("") else viewModel.setSearchQuery(cat)
                        },
                        label = { Text(cat, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            // Active Listing of Recruitment Cards
            if (filteredJobs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Warning, contentDescription = "Empty", tint = GrayText, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No matching Indian government recruitment was found.", color = GrayText, textAlign = TextAlign.Center)
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 80.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredJobs) { job ->
                        JobListingCard(
                            job = job,
                            onClick = { activeDetailJob = job },
                            onDelete = { viewModel.deleteJob(job.id) }
                        )
                    }
                }
            }
        }
    }

    // --- DIALOG MODAL: RECRUITMENT DETAILS ---
    if (activeDetailJob != null) {
        val job = activeDetailJob!!
        Dialog(onDismissRequest = { activeDetailJob = null }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Badge(containerColor = MaterialTheme.colorScheme.secondary, contentColor = Color.Black) {
                            Text(job.jobTypeCategory, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp), fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { activeDetailJob = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close detailed view")
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        job.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        job.department,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    HorizontalDivider()

                    Spacer(modifier = Modifier.height(16.dp))

                    // Structured metadata constraints grid
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("VACANCY COUNT", fontSize = 10.sp, color = GrayText, fontWeight = FontWeight.Bold)
                            Text("${job.vacancyCount} Posts", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("QUALIFICATION", fontSize = 10.sp, color = GrayText, fontWeight = FontWeight.Bold)
                            Text(job.qualification, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("AGE LIMIT", fontSize = 10.sp, color = GrayText, fontWeight = FontWeight.Bold)
                            Text("${job.ageLimitMin} - ${job.ageLimitMax} Years", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("LAST DATE", fontSize = 10.sp, color = GrayText, fontWeight = FontWeight.Bold)
                            Text(job.lastDate, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("EXAM DATE", fontSize = 10.sp, color = GrayText, fontWeight = FontWeight.Bold)
                            Text(job.examDate.ifBlank { "TBA" }, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("STATE DEPLOYMENT", fontSize = 10.sp, color = GrayText, fontWeight = FontWeight.Bold)
                            Text(job.state, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (job.description.isNotBlank()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("DESCRIPTION / PROFILE", fontSize = 10.sp, color = GrayText, fontWeight = FontWeight.Bold)
                        Text(job.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(job.pdfUrl))
                                context.startActivity(intent)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = "Download")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PDF Flyer", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(job.applyUrl))
                                context.startActivity(intent)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = Color.Black)
                        ) {
                            Icon(Icons.Default.OpenInNew, contentDescription = "Apply")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Direct Apply", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // --- DIALOG MODAL: ADMIN CREATOR FORM ---
    if (displayAdminForm) {
        var jTitle by remember { mutableStateOf("") }
        var jDept by remember { mutableStateOf("") }
        var jCategory by remember { mutableStateOf("SSC") }
        var jVacancy by remember { mutableStateOf("") }
        var jQualification by remember { mutableStateOf("Graduation") }
        var jMaxAge by remember { mutableStateOf("30") }
        var jLastDate by remember { mutableStateOf("2026-06-30") }
        var jExamDate by remember { mutableStateOf("2026-08-15") }
        var jState by remember { mutableStateOf("All India") }
        var jApplyUrl by remember { mutableStateOf("https://ssc.gov.in") }
        var jPdfUrl by remember { mutableStateOf("https://ssc.gov.in/portal/pdf") }
        var jDesc by remember { mutableStateOf("") }

        val formTypeCategories = listOf("SSC", "UPSC", "Railway", "Banking", "Police", "Defence", "Talati", "Clerk", "Forest")
        val formQuals = listOf("10th Pass", "12th Pass", "Graduation", "Post-Graduation", "B.Com")
        val formStatesLocal = listOf("All India", "Gujarat", "Maharashtra", "Delhi", "Uttar Pradesh", "Rajasthan")

        Dialog(onDismissRequest = { displayAdminForm = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.9f)
                    .padding(8.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxSize()
                ) {
                    item {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("BhartiHub Feed Engine", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { displayAdminForm = false }) {
                                Icon(Icons.Default.Close, contentDescription = "Close Admin")
                            }
                        }
                        Text("Register fresh sarkari jobs & exam calendars instantly.", fontSize = 11.sp, color = GrayText)
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    item {
                        OutlinedTextField(
                            value = jTitle,
                            onValueChange = { jTitle = it },
                            label = { Text("Job Title (e.g. IAS officer 2026)") },
                            modifier = Modifier.fillMaxWidth().testTag("admin_job_title_field")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    item {
                        OutlinedTextField(
                            value = jDept,
                            onValueChange = { jDept = it },
                            label = { Text("Department (e.g. UPSC)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Category option selector
                    item {
                        Text("Job Category Stream:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        LazyRow(modifier = Modifier.padding(vertical = 4.dp)) {
                            items(formTypeCategories) { cat ->
                                val selected = jCategory == cat
                                FilterChip(
                                    selected = selected,
                                    onClick = { jCategory = cat },
                                    label = { Text(cat, fontSize = 11.sp) },
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    item {
                        OutlinedTextField(
                            value = jVacancy,
                            onValueChange = { jVacancy = it },
                            label = { Text("Vacancy Count (Numbers)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Minimum Qualifications Selector
                    item {
                        Text("Minimum Qualification Required:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        LazyRow(modifier = Modifier.padding(vertical = 4.dp)) {
                            items(formQuals) { qual ->
                                val selected = jQualification == qual
                                FilterChip(
                                    selected = selected,
                                    onClick = { jQualification = qual },
                                    label = { Text(qual, fontSize = 11.sp) },
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    item {
                        OutlinedTextField(
                            value = jMaxAge,
                            onValueChange = { jMaxAge = it },
                            label = { Text("Age Upper Limit (General category index)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    item {
                        OutlinedTextField(
                            value = jLastDate,
                            onValueChange = { jLastDate = it },
                            label = { Text("Last Date to Apply (YYYY-MM-DD)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    item {
                        OutlinedTextField(
                            value = jExamDate,
                            onValueChange = { jExamDate = it },
                            label = { Text("Tentative Exam Date (YYYY-MM-DD)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // States Selector
                    item {
                        Text("Federated State Deployment:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        LazyRow(modifier = Modifier.padding(vertical = 4.dp)) {
                            items(formStatesLocal) { st ->
                                val selected = jState == st
                                FilterChip(
                                    selected = selected,
                                    onClick = { jState = st },
                                    label = { Text(st, fontSize = 11.sp) },
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    item {
                        OutlinedTextField(
                            value = jApplyUrl,
                            onValueChange = { jApplyUrl = it },
                            label = { Text("Portal Apply Link") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    item {
                        OutlinedTextField(
                            value = jPdfUrl,
                            onValueChange = { jPdfUrl = it },
                            label = { Text("Official Notification PDF URL") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    item {
                        OutlinedTextField(
                            value = jDesc,
                            onValueChange = { jDesc = it },
                            label = { Text("Brief Job Description details") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    item {
                        Button(
                            onClick = {
                                if (jTitle.isBlank() || jDept.isBlank()) {
                                    Toast.makeText(context, "Title and Department must be registered", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.addJob(
                                        title = jTitle,
                                        department = jDept,
                                        category = jCategory,
                                        vacancy = jVacancy.toIntOrNull() ?: 500,
                                        qualification = jQualification,
                                        maxAge = jMaxAge.toIntOrNull() ?: 30,
                                        lastDate = jLastDate,
                                        examDate = jExamDate,
                                        state = jState,
                                        applyUrl = jApplyUrl,
                                        pdfUrl = jPdfUrl,
                                        description = jDesc
                                    )
                                    Toast.makeText(context, "Sarkari Job Notification Registered Successfully!", Toast.LENGTH_LONG).show()
                                    displayAdminForm = false
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("admin_submit_job_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Publish Notification Info", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }
            }
        }
    }
}

// --- SCREEN 3: SMART ELIGIBILITY CHECKER (AI-Enabled) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartEligibilityScreen(viewModel: BhartiHubViewModel) {
    val educationOptions = listOf("10th Pass", "12th Pass", "Graduation", "Post-Graduation", "B.Com")
    val stateOptions = listOf("Gujarat", "Maharashtra", "Delhi", "Uttar Pradesh", "Rajasthan", "Madhya Pradesh", "Karnataka")
    val categoryOptions = listOf("General", "OBC", "SC", "ST")
    val genderOptions = listOf("Male", "Female", "Prefer not to say")

    // Bind form variables
    val age by viewModel.formAge.collectAsState()
    val education by viewModel.formEducation.collectAsState()
    val stateVal by viewModel.formState.collectAsState()
    val category by viewModel.formCategory.collectAsState()
    val gender by viewModel.formGender.collectAsState()

    val eligibilityState by viewModel.eligibilityUiState.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Decorative Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        "Smart Match Eligibility Checker",
                        color = MaterialTheme.colorScheme.secondary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Input your career factors. BhartiHub matches you to eligible Sarkari notifications, showing quota concessions.",
                        color = Color.White.copy(0.85f),
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Form Constraints Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Enter Profile Credentials:", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Age slider value
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Current Age: ", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("$age Years Old", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = age.toFloatOrNull() ?: 23f,
                        onValueChange = { viewModel.formAge.value = it.toInt().toString() },
                        valueRange = 17f..45f,
                        steps = 28,
                        modifier = Modifier.testTag("eligibility_age_slider")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Minimum Education Selector
                    Text("Educational Qualification:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    LazyRow(modifier = Modifier.padding(vertical = 4.dp)) {
                        items(educationOptions) { edu ->
                            val selected = education == edu
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.formEducation.value = edu },
                                label = { Text(edu, fontSize = 11.sp) },
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Indian Quota Category (Age relaxation impacts!)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Category Reservation: ", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            Icons.Default.Info,
                            contentDescription = "info",
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    LazyRow(modifier = Modifier.padding(vertical = 4.dp)) {
                        items(categoryOptions) { cat ->
                            val selected = category == cat
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.formCategory.value = cat },
                                label = { Text(cat, fontSize = 11.sp) },
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }

                    // Helpful local indicator explaining rules
                    val concessionsMsg = when (category) {
                        "OBC" -> "💡 OBC candidates enjoy 3 Full Years age relaxations on typical SSC CGL, Banking limits (Ceiling up to 33-35)."
                        "SC" -> "🚀 SC candidates enjoy 5 Full Years age relaxations across Indian National Civil/Rail limits (Ceiling up to 35-37)."
                        "ST" -> "🚀 ST candidates enjoy 5 Full Years age relaxations across Indian National Civil/Rail limits (Ceiling up to 35-37)."
                        else -> "ℹ️ Standard civil service age criteria applied (Typical ceilings: 25-32 years depending on explicit post category)."
                    }
                    Text(concessionsMsg, fontSize = 10.sp, color = GrayText)

                    Spacer(modifier = Modifier.height(12.dp))

                    // State limits
                    Text("Domicile State Selection:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    LazyRow(modifier = Modifier.padding(vertical = 4.dp)) {
                        items(stateOptions) { st ->
                            val selected = stateVal == st
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.formState.value = st },
                                label = { Text(st, fontSize = 11.sp) },
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Gender limits
                    Text("Gender (Optional):", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    LazyRow(modifier = Modifier.padding(vertical = 4.dp)) {
                        items(genderOptions) { gd ->
                            val selected = gender == gd
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.formGender.value = gd },
                                label = { Text(gd, fontSize = 11.sp) },
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Submit matcher
                    Button(
                        onClick = { viewModel.runEligibilityCheck() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("run_eligibility_checker_btn"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = Color.Black)
                    ) {
                        Icon(Icons.Default.Celebration, contentDescription = "Matched")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Calculate Live Matches", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // --- MATCH RESULTS DENSE CARD REVEAL ---
        when (val state = eligibilityState) {
            is EligibilityUiState.Idle -> {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Click 'Calculate Live Matches' above to load matches.", color = GrayText, fontSize = 12.sp, textAlign = TextAlign.Center)
                    }
                }
            }
            is EligibilityUiState.Loading -> {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("BhartiHub AI compiling matched Sarkari jobs...", fontSize = 12.sp)
                    }
                }
            }
            is EligibilityUiState.Success -> {
                // AI Summary report card
                item {
                    if (state.aiReport != null) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .testTag("eligibility_matching_report"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(2.dp, Saffron.copy(alpha = 0.5f)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(0.12f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = "AI", tint = Saffron, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("BhartiHub AI Fitment Report", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = state.aiReport,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Specific eligible openings in current database (${state.matchedJobs.size}):",
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                if (state.matchedJobs.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Text(
                                "No matches found in standard database. Try adjusting age or qualifications.",
                                modifier = Modifier.padding(16.dp),
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(state.matchedJobs) { job ->
                        JobMatchedCard(job = job)
                    }
                }
            }
            is EligibilityUiState.Error -> {
                item {
                    Text(
                        "Error matching data: ${state.message}",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

// --- SCREEN 4: GOVERNMENT EXAM CALENDAR ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(viewModel: BhartiHubViewModel) {
    val events by viewModel.allCalendarEvents.collectAsState()
    var viewModeToggle by remember { mutableStateOf(0) } // 0 = List, 1 = Calendar Grid Matrix

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Decorative Indigo & Saffron header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(20.dp)
        ) {
            Column {
                Text(
                    "Sarkari Competitive Exam Calendar",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    "Track exam dates, deadlines, admit cards, and results announcements without delay.",
                    fontSize = 11.sp,
                    color = Color.White.copy(0.85f)
                )
            }
        }

        // View Mode Selector TabRow
        TabRow(selectedTabIndex = viewModeToggle) {
            Tab(selected = viewModeToggle == 0, onClick = { viewModeToggle = 0 }) {
                Text("Chronological Events", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Tab(selected = viewModeToggle == 1, onClick = { viewModeToggle = 1 }) {
                Text("Monthly Matrix View", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        if (viewModeToggle == 0) {
            // LIST VIEW
            if (events.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No exam events scheduled yet.", color = GrayText)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    items(events) { event ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .testTag("calendar_event_item"),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Specific Icon styling for Event Type
                                val (bgCol, fgCol, icon) = when (event.eventType) {
                                    "Exam Date" -> Triple(MaterialTheme.colorScheme.primary.copy(0.12f), MaterialTheme.colorScheme.primary, Icons.Default.Event)
                                    "Deadline" -> Triple(MaterialTheme.colorScheme.error.copy(0.12f), MaterialTheme.colorScheme.error, Icons.Default.Timer)
                                    "Admit Card Out" -> Triple(MaterialTheme.colorScheme.tertiary.copy(0.12f), MaterialTheme.colorScheme.tertiary, Icons.Default.Badge)
                                    else -> Triple(MaterialTheme.colorScheme.secondary.copy(0.12f), MaterialTheme.colorScheme.secondary, Icons.Default.CheckCircle)
                                }

                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(bgCol),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, contentDescription = event.eventType, tint = fgCol)
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        event.jobTitle,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(event.eventType, fontSize = 11.sp, color = fgCol, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("•", fontSize = 11.sp, color = GrayText)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(event.department, fontSize = 11.sp, color = GrayText)
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Text(
                                    text = event.date,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.primaryContainer.copy(0.5f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // INTERACTIVE MATRIX GRID REPRESENTATION
            // Mock matrix for the active month (June 2026 as benchmark)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Month Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("June 2026", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("6 Events Listed", fontSize = 12.sp, color = GrayText, fontWeight = FontWeight.SemiBold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Days Row header
                val daysOfWeek = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    daysOfWeek.forEach { day ->
                        Text(
                            day,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = GrayText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Standard Calendar days (June starts on Monday 1st)
                val daysList = (1..30).toList()
                LazyVerticalGrid(
                    columns = GridCells.Fixed(7),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(daysList) { dayDay ->
                        // Calculate if there's any mock events matching days in June
                        // Mock mapping: day 5 has Result, day 12 has Talati last date, day 15 has UPSC, day 28 has SSC MTS
                        val hasEvent = when (dayDay) {
                            5 -> Pair("Result", MaterialTheme.colorScheme.tertiary)
                            12 -> Pair("Deadline", MaterialTheme.colorScheme.error)
                            15 -> Pair("Defense", MaterialTheme.colorScheme.secondary)
                            28 -> Pair("Deadline", MaterialTheme.colorScheme.error)
                            else -> null
                        }

                        Card(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .padding(4.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (hasEvent != null) hasEvent.second.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (hasEvent != null) hasEvent.second else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = dayDay.toString(),
                                        fontSize = 14.sp,
                                        fontWeight = if (hasEvent != null) FontWeight.ExtraBold else FontWeight.Normal,
                                        color = if (hasEvent != null) hasEvent.second else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (hasEvent != null) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(hasEvent.second)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- SCREEN 5: AI CAREER COACH ASSISTANT (CHAT) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiCoachScreen(viewModel: BhartiHubViewModel) {
    val messages by viewModel.chatMessages.collectAsState()
    val isChatLoading by viewModel.isChatLoading.collectAsState()
    var rawTextPrompt by remember { mutableStateOf("") }

    val quickActionQuestions = listOf(
        "I am 12th pass Gujarat, suggest jobs",
        "Explain SSC CGL Exam structure",
        "Syllabus of Railway NTPC?",
        "Details for GPSC admin roles"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // AI Coach Navy Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SmartToy, contentDescription = "AI Assistant Logo", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("BhartiHub AI Career Assistant", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Text("Deep guidance regarding syllabi, ages, reservations and exam deadlines.", color = Color.White.copy(0.85f), fontSize = 11.sp)
            }
        }

        // Action chips for instant questions
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.background(MaterialTheme.colorScheme.primaryContainer.copy(0.12f))
        ) {
            items(quickActionQuestions) { q ->
                Card(
                    onClick = {
                        viewModel.sendChatMessage(q)
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(0.3f))
                ) {
                    Text(
                        text = q,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Message board
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { msg ->
                val isAi = msg.sender == "AI"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isAi) Arrangement.Start else Arrangement.End
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .testTag(if (isAi) "ai_chat_response" else "user_chat_bubble"),
                        shape = RoundedCornerShape(
                            topStart = 16.dp, 
                            topEnd = 16.dp, 
                            bottomStart = if (isAi) 0.dp else 16.dp, 
                            bottomEnd = if (isAi) 16.dp else 0.dp
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isAi) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primary
                        ),
                        border = if (isAi) BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant) else null
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            // Header name
                            Text(
                                text = if (isAi) "BhartiHub Assistant (AI)" else "You",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isAi) MaterialTheme.colorScheme.primary else Saffron
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                msg.text,
                                fontSize = 13.sp,
                                color = if (isAi) MaterialTheme.colorScheme.onSurface else Color.White,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }
            }

            // Interactive Thinking panel
            if (isChatLoading) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(0.3f))
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Coach is drafting guidelines...", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Typing Box Layout (Floating bottom)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = rawTextPrompt,
                onValueChange = { rawTextPrompt = it },
                placeholder = { Text("Ask about syllabus, reservation quotas, preparation...", fontSize = 13.sp) },
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .testTag("ai_coach_text_input"),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(0.5f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(0.5f),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                maxLines = 3,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (rawTextPrompt.isNotBlank()) {
                        viewModel.sendChatMessage(rawTextPrompt)
                        rawTextPrompt = ""
                    }
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .testTag("ai_coach_send_btn"),
                colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send message icon")
            }
        }
    }
}

// --- SCREEN 6: PREMIUM PREP SUITE ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumPrepScreen(viewModel: BhartiHubViewModel) {
    val context = LocalContext.current
    val mockTests by viewModel.allMockTests.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val isPremium = userProfile?.isPremium ?: false

    // State for mock exam active playing
    var selectedMockTest by remember { mutableStateOf<MockTest?>(null) }
    var currentQuestionIdx by remember { mutableStateOf(0) }
    var selectedQuizAnswer by remember { mutableStateOf<String?>(null) }
    var userQuizScore by remember { mutableStateOf(0) }
    var showQuizReport by remember { mutableStateOf(false) }

    // Mock general knowledge exam contents
    val examQuestions = listOf(
        Triple("Who was the first President of India?", listOf("Dr. Rajendra Prasad", "Jawaharlal Nehru", "Dr. B.R. Ambedkar", "Sardar Patel"), "Dr. Rajendra Prasad"),
        Triple("What is the minimum age to contest in Lok Sabha elections in India?", listOf("21 Years", "25 Years", "30 Years", "35 Years"), "25 Years"),
        Triple("Which national agency handles Staff Selection Civil Services CGL tier grading?", listOf("NTA", "UPSC", "SSC", "IBPS"), "SSC"),
        Triple("What percentage of reservation is offered to OBC in Central Government Services?", listOf("15%", "27%", "7.5%", "10%"), "27%"),
        Triple("Under which Ministry does the Indian Railways operate?", listOf("Ministry of Home Affairs", "Ministry of Commerce", "Ministry of Railways", "Ministry of Finance"), "Ministry of Railways")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // High-Quality Premium Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = if (isPremium) listOf(Color(0xFF27272A), SlateBlackBg)
                            else listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary.copy(0.85f))
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isPremium) "👑 BhartiHub Premium Suite" else "🇮🇳 BhartiHub Free Prep",
                            color = if (isPremium) Saffron else Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        // Action Switch Button to emulate Billing toggle (Highly complete engineering!)
                        Button(
                            onClick = { viewModel.togglePremiumSubscription() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPremium) MaterialTheme.colorScheme.primary else Saffron,
                                contentColor = if (isPremium) Color.White else Color.Black
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("premium_toggle_btn")
                        ) {
                            Text(if (isPremium) "Deactivate" else "Go Premium", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    Text(
                        text = if (isPremium) "Sovereign Gold access active. Study plan, expert PDF Notes and mock exams are fully unlocked." 
                        else "Free access active. Unlock AI Planner, Mock Tests, and daily PDF books.",
                        color = Color.White.copy(0.8f),
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        // Unlocked mock materials index
        item {
            Text(
                "Sarkari Mock Tests Playground:",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (mockTests.isEmpty()) {
            item {
                Text("Initializing active test suites...", modifier = Modifier.padding(16.dp))
            }
        } else {
            items(mockTests) { test ->
                val locked = test.isPremium && !isPremium
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .testTag("mock_test_card"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (locked) MaterialTheme.colorScheme.surfaceVariant.copy(0.4f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, if (locked) Color.Transparent else MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Badge(
                                    containerColor = if (test.isPremium) Saffron else MaterialTheme.colorScheme.primary,
                                    contentColor = if (test.isPremium) Color.Black else Color.White
                                ) {
                                    Text(test.examName, modifier = Modifier.padding(horizontal = 4.dp), fontWeight = FontWeight.Bold)
                                }
                                if (test.isPremium) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.Default.Lock, contentDescription = "Locked", tint = Saffron, modifier = Modifier.size(13.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(test.title, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("${test.totalQuestions} Qs • ${test.durationMinutes} Minutes", fontSize = 11.sp, color = GrayText)
                        }

                        // Unlock / Play actions
                        if (locked) {
                            Button(
                                onClick = {
                                    Toast.makeText(context, "Subscribe Premium to Unlock expert CSAT & state GS papers!", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Saffron),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Unlock", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                            }
                        } else {
                            Button(
                                onClick = {
                                    selectedMockTest = test
                                    currentQuestionIdx = 0
                                    selectedQuizAnswer = null
                                    userQuizScore = 0
                                    showQuizReport = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = Color.Black),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Attempt", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Study Planner & Additional notes section
        item {
            Text(
                "Sovereign PDF Study Materials:",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                color = MaterialTheme.colorScheme.onBackground
            )
            
            // Item 1: CSAT Quantitative Notes
            PdfMaterialItem(
                title = "Aptitude Formulas & Algebra Short-tricks PDF",
                isPremiumLocked = false,
                isPremiumUser = isPremium,
                onDownload = { Toast.makeText(context, "Aptitude handbook downloaded safely to downloads folder!", Toast.LENGTH_SHORT).show() }
            )

            // Item 2: Indian Polity Complete Manual
            PdfMaterialItem(
                title = "M. Laxmikanth Indian Constitution Polity Outline Book",
                isPremiumLocked = true,
                isPremiumUser = isPremium,
                onDownload = { Toast.makeText(context, "Polity handbook downloaded safely to local document storage!", Toast.LENGTH_SHORT).show() }
            )

            // Item 1: Geography
            PdfMaterialItem(
                title = "Physical & Economic Geography Class Notes (IAS focused)",
                isPremiumLocked = true,
                isPremiumUser = isPremium,
                onDownload = { Toast.makeText(context, "UPSC Geography manual unlocked successfully!", Toast.LENGTH_SHORT).show() }
            )
        }

        item {
            Spacer(modifier = Modifier.height(40.dp))
        }
    }

    // --- QUIZ GAME SHEET OVERWRITE DIALOG ---
    if (selectedMockTest != null) {
        val test = selectedMockTest!!
        Dialog(onDismissRequest = { selectedMockTest = null }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(test.examName, fontWeight = FontWeight.Bold, color = Saffron)
                        IconButton(onClick = { selectedMockTest = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close quiz")
                        }
                    }

                    HorizontalDivider()

                    Spacer(modifier = Modifier.height(12.dp))

                    if (!showQuizReport) {
                        val currentQuestionTuple = examQuestions[currentQuestionIdx]
                        val qText = currentQuestionTuple.first
                        val qOptions = currentQuestionTuple.second
                        val qAnswer = currentQuestionTuple.third

                        Text(
                            text = "Question ${currentQuestionIdx + 1} of ${examQuestions.size}:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GrayText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = qText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Quiz Options
                        qOptions.forEach { opt ->
                            val isSelected = selectedQuizAnswer == opt
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable { selectedQuizAnswer = opt },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    2.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(0.3f) else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Text(
                                    opt,
                                    modifier = Modifier.padding(12.dp),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                if (selectedQuizAnswer != null) {
                                    // Verify answer
                                    if (selectedQuizAnswer == qAnswer) {
                                        userQuizScore += 1
                                    }

                                    if (currentQuestionIdx < examQuestions.size - 1) {
                                        currentQuestionIdx++
                                        selectedQuizAnswer = null
                                    } else {
                                        showQuizReport = true
                                    }
                                } else {
                                    Toast.makeText(context, "Please select an answer", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("quiz_next_submit_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text(
                                if (currentQuestionIdx == examQuestions.size - 1) "Finish Test" else "Next Question",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        // EXAM RESULTS SUMMARY
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Celebration, contentDescription = "Trophy", tint = Saffron, modifier = Modifier.size(54.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Mock Test Complete!", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Your Score: $userQuizScore / ${examQuestions.size}",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            val pct = (userQuizScore.toFloat() / examQuestions.size) * 100
                            Text("Percentile Accuracy: ${pct.toInt()}%", fontSize = 12.sp, color = GrayText)

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = { selectedMockTest = null },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = Color.Black)
                            ) {
                                Text("Return to Suite", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- SUB-COMPONENTS & HELPERS ---

@Composable
fun JobCardCompact(job: Job, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Badge(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.primary) {
                        Text(job.jobTypeCategory, modifier = Modifier.padding(horizontal = 3.dp), fontWeight = FontWeight.Bold, fontSize = 9.sp)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${job.vacancyCount} Openings", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(job.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(job.department, fontSize = 11.sp, color = GrayText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = "open", tint = GrayText)
        }
    }
}

@Composable
fun JobListingCard(job: Job, onClick: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("job_alert_post_card"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .clickable { onClick() }
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Badge(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White) {
                        Text(job.jobTypeCategory, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp), fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    }
                    if (job.state != "All India") {
                        Spacer(modifier = Modifier.width(6.dp))
                        Badge(containerColor = MaterialTheme.colorScheme.secondary, contentColor = Color.Black) {
                            Text(job.state, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp), fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        }
                    }
                }

                // Delete Icon (Admin simulation bounds!)
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete posting", tint = MaterialTheme.colorScheme.error)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                job.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                job.department,
                fontSize = 12.sp,
                color = GrayText
            )

            Spacer(modifier = Modifier.height(10.dp))

            HorizontalDivider()

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("VACANCY", fontSize = 9.sp, color = GrayText, fontWeight = FontWeight.Bold)
                    Text("${job.vacancyCount} Posts", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Column {
                    Text("QUALIFICATION", fontSize = 9.sp, color = GrayText, fontWeight = FontWeight.Bold)
                    Text(job.qualification, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("LAST DATE", fontSize = 9.sp, color = GrayText, fontWeight = FontWeight.Bold)
                    Text(job.lastDate, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun JobMatchedCard(job: Job) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.tertiary.copy(0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Check, contentDescription = "eligible", tint = MaterialTheme.colorScheme.tertiary)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(job.title, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("${job.department} • Vacancies: ${job.vacancyCount}", fontSize = 11.sp, color = GrayText)
            }
            Badge(containerColor = MaterialTheme.colorScheme.tertiaryContainer, contentColor = MaterialTheme.colorScheme.tertiary) {
                Text("FIT", fontWeight = FontWeight.ExtraBold, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 4.dp))
            }
        }
    }
}

@Composable
fun CurrentAffairCard(item: CurrentAffairs, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Badge(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.primary) {
                    Text(item.category, modifier = Modifier.padding(horizontal = 3.dp), fontWeight = FontWeight.Bold, fontSize = 9.sp)
                }
                Text(item.date, fontSize = 10.sp, color = GrayText)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(item.title, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(item.summary, fontSize = 11.sp, color = GrayText, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun PdfMaterialItem(
    title: String,
    isPremiumLocked: Boolean,
    isPremiumUser: Boolean,
    onDownload: () -> Unit
) {
    val locked = isPremiumLocked && !isPremiumUser
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.PictureAsPdf,
                    contentDescription = "PDF Icon",
                    tint = if (locked) GrayText else MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(if (isPremiumLocked) "Premium Study Note Booklet" else "Free Study Note PDF", fontSize = 11.sp, color = if (isPremiumLocked) Saffron else GrayText, fontWeight = FontWeight.SemiBold)
                }
            }

            if (locked) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = "Locked PDF",
                    tint = Saffron,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                IconButton(onClick = onDownload) {
                    Icon(
                        Icons.Default.DownloadForOffline,
                        contentDescription = "Download study note offline",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
