package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.model.*
import com.example.ui.components.VideoPlayerView
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun MainApp(viewModel: MainViewModel) {
    val accessCode by viewModel.accessCode.collectAsState()
    val playingStreamUrl by viewModel.playingStreamUrl.collectAsState()
    val playingTitle by viewModel.playingTitle.collectAsState()
    val playingIsLive by viewModel.playingIsLive.collectAsState()

    val context = LocalContext.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ObsidianBlack
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (accessCode == null) {
                LoginScreen(viewModel = viewModel)
            } else {
                DashboardScreen(viewModel = viewModel)
            }

            // Cinematic Overlay Video Player (If playingStreamUrl is set)
            playingStreamUrl?.let { url ->
                VideoPlayerView(
                    streamUrl = url,
                    title = playingTitle,
                    isLive = playingIsLive,
                    onClose = { viewModel.stopPlaying() },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun LoginScreen(viewModel: MainViewModel) {
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    var inputCode by remember { mutableStateOf("") }
    val context = LocalContext.current

    // Animated Ambient Glow Circle
    val infiniteTransition = rememberInfiniteTransition(label = "ring_glow")
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentAlignment = Alignment.Center
    ) {
        // Blurred glow background elements
        Box(
            modifier = Modifier
                .size(340.dp)
                .graphicsLayer(scaleX = glowScale, scaleY = glowScale)
                .blur(80.dp)
                .background(Brush.radialGradient(listOf(LoopRed.copy(alpha = 0.35f), Color.Transparent)))
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Logo
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(LoopRed, ObsidianBlack)))
                    .border(2.dp, GoldGlow, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayCircleFilled,
                    contentDescription = "Loop Logo",
                    tint = Color.White,
                    modifier = Modifier.size(64.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "LOOP LIVE",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = "بوابة البث السينمائي الفاخر والقنوات المباشرة",
                color = SoftGreyText,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Glassmorphic Entry Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                    .padding(24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "أدخل كود تفعيل IPTV للبدء",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Access code field
                    OutlinedTextField(
                        value = inputCode,
                        onValueChange = { inputCode = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("access_code_input"),
                        placeholder = { Text("مثال: A1", color = SoftGreyText) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LoopRed,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                            focusedContainerColor = Color.Black.copy(alpha = 0.6f),
                            unfocusedContainerColor = Color.Black.copy(alpha = 0.4f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        trailingIcon = {
                            Icon(Icons.Default.VpnKey, contentDescription = "كود", tint = SoftGreyText)
                        }
                    )

                    // Sliding display for errors
                    AnimatedVisibility(
                        visible = errorMessage != null,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        errorMessage?.let { error ->
                            Text(
                                text = error,
                                color = LoopRedGlow,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(top = 10.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Login execute button
                    Button(
                        onClick = {
                            if (inputCode.trim().isEmpty()) {
                                Toast.makeText(context, "الرجاء إدخال كود IPTV أولاً", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.loginWithCode(inputCode)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("glowing_login_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LoopRed,
                            contentColor = Color.White
                        ),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.Login, contentDescription = "دخول")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "دخول وتفعيل الخدمة",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Footer credits
            Text(
                text = "LOOP LIVE V2.8 • NET SECURITY ENCRYPTED",
                color = Color.White.copy(alpha = 0.15f),
                fontSize = 11.sp,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
fun DashboardScreen(viewModel: MainViewModel) {
    val activeAccount by viewModel.activeAccount.collectAsState()
    val channels by viewModel.channels.collectAsState()
    val movies by viewModel.movies.collectAsState()
    val series by viewModel.series.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    val selectedMovie by viewModel.selectedMovie.collectAsState()
    val selectedSeries by viewModel.selectedSeries.collectAsState()

    var activeTab by remember { mutableStateOf("home") } // "home", "channels", "movies", "series", "settings"
    val context = LocalContext.current

    // Helper: Filter categories dynamically depending on search/tab
    val filteredChannels = channels.filter {
        (selectedCategory == "all" || it.category == selectedCategory) &&
                (searchQuery.isEmpty() || it.name.contains(searchQuery, ignoreCase = true))
    }
    val filteredMovies = movies.filter {
        (selectedCategory == "all" || it.category == selectedCategory) &&
                (searchQuery.isEmpty() || it.title.contains(searchQuery, ignoreCase = true))
    }
    val filteredSeries = series.filter {
        (selectedCategory == "all" || it.category == selectedCategory) &&
                (searchQuery.isEmpty() || it.title.contains(searchQuery, ignoreCase = true))
    }

    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        topBar = {
            if (!isLandscape) {
                // Cinema top header layout (only in portrait)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianBlack)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Left Brand
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LiveTv,
                                contentDescription = "Loop Live",
                                tint = LoopRed,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "LOOP LIVE",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                        }

                        // System interactions (Telegram & Logout)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/jdj_q"))
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "لا يمكن فتح تليجرام حالياً", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .background(Color.White.copy(alpha = 0.05f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Send, // Represents dynamic Telegram send icon cleanly
                                    contentDescription = "قناة تلغرام الدعم",
                                    tint = Color(0xFF229ED9)
                                )
                            }

                            IconButton(
                                onClick = { viewModel.logout() },
                                modifier = Modifier.background(LoopRed.copy(alpha = 0.15f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Logout,
                                    contentDescription = "تسجيل الخروج",
                                    tint = LoopRed
                                )
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (!isLandscape) {
                // Luxurious bottom navigation dock with glass effects (only in portrait)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .background(ObsidianBlack)
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MidnightGrey)
                            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val tabs = listOf(
                            Triple("home", Icons.Default.Home, "الرئيسية"),
                            Triple("channels", Icons.Default.Tv, "القنوات المباشرة"),
                            Triple("movies", Icons.Default.Movie, "الأفلام"),
                            Triple("series", Icons.Default.PlayCircle, "المسلسلات"),
                            Triple("settings", Icons.Default.Settings, "الإعدادات")
                        )

                        tabs.forEach { (tabId, icon, label) ->
                            val isSelected = activeTab == tabId
                            val activeColor = if (isSelected) LoopRed else SoftGreyText
                            val backgroundAlpha = if (isSelected) 0.08f else 0f

                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = backgroundAlpha))
                                    .clickable { activeTab = tabId }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = activeColor,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = label,
                                    color = activeColor,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        },
        containerColor = ObsidianBlack
    ) { padValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padValues)
                .background(ObsidianBlack)
        ) {
            if (isLandscape) {
                // Highly Advanced and Dynamic Landscape Layout supporting RTL natively
                Row(modifier = Modifier.fillMaxSize()) {
                    
                    // Left element of Row (Main Content Area): fills the space
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        // Landscape integrated compact header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Left Brand info
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LiveTv,
                                    contentDescription = "Loop Live",
                                    tint = LoopRed,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "LOOP LIVE",
                                    color = Color.White,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                )
                            }
                            
                            // User Profile name & Active status indicator
                            activeAccount?.let { acc ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "مرحباً: " + acc.name,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(GoldGlow.copy(alpha = 0.15f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = "VIP", color = GoldGlow, fontSize = 9.sp, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }

                        // Tab Page layout (Filling remaining space inside Landscape Content area)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            TabContent(
                                activeTab = activeTab,
                                categories = categories,
                                selectedCategory = selectedCategory,
                                searchQuery = searchQuery,
                                filteredChannels = filteredChannels,
                                filteredMovies = filteredMovies,
                                filteredSeries = filteredSeries,
                                movies = movies,
                                activeAccount = activeAccount,
                                isLandscape = true,
                                viewModel = viewModel
                            )
                        }
                    }

                    // Divider line
                    Spacer(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(Color.White.copy(alpha = 0.08f))
                    )

                    // Right element of Row (Sidebar Menu Panel in Landscape)
                    Column(
                        modifier = Modifier
                            .width(135.dp)
                            .fillMaxHeight()
                            .background(MidnightGrey)
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Branding logo top
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(45.dp)
                                    .clip(CircleShape)
                                    .background(Brush.verticalGradient(listOf(LoopRed, ObsidianBlack)))
                                    .border(1.5.dp, GoldGlow, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayCircleFilled,
                                    contentDescription = "Logo",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "LOOP LIVE",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        // Vertical list of tabs
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val tabs = listOf(
                                Triple("home", Icons.Default.Home, "الرئيسية"),
                                Triple("channels", Icons.Default.Tv, "بث مباشر"),
                                Triple("movies", Icons.Default.Movie, "الأفلام"),
                                Triple("series", Icons.Default.PlayCircle, "المسلسلات"),
                                Triple("settings", Icons.Default.Settings, "الإعدادات")
                            )

                            tabs.forEach { (tabId, icon, label) ->
                                val isSelected = activeTab == tabId
                                val activeColor = if (isSelected) LoopRed else SoftGreyText
                                val backgroundAlpha = if (isSelected) 0.08f else 0f

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = backgroundAlpha))
                                        .clickable { activeTab = tabId }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = activeColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = label,
                                        color = activeColor,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Bottom items (Telegram and Logout)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            // Support Button
                            IconButton(
                                onClick = {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/jdj_q"))
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "لا يمكن فتح تليجرام حالياً", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier
                                    .padding(bottom = 6.dp)
                                    .background(Color.White.copy(alpha = 0.05f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Send,
                                    contentDescription = "الدعم",
                                    tint = Color(0xFF229ED9),
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            // Logout Button
                            IconButton(
                                onClick = { viewModel.logout() },
                                modifier = Modifier
                                    .background(LoopRed.copy(alpha = 0.15f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Logout,
                                    contentDescription = "تسجيل الخروج",
                                    tint = LoopRed,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                // Portrait Layout with Clean Architecture (Using independent TabContent view)
                Column(modifier = Modifier.fillMaxSize()) {
                    
                    // Header account banner containing active codes info (only on home or settings dynamically)
                    activeAccount?.let { acc ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.horizontalGradient(listOf(LoopRed.copy(alpha = 0.15f), Color.Transparent)))
                                .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(16.dp))
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "مرحباً بك: " + acc.name,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "تاريخ انتهاء الاشتراك: " + acc.expiryDate,
                                    color = SoftGreyText,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(GoldGlow.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "نشط VIP",
                                    color = GoldGlow,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    // Content Area (Filling remaining vertical space)
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        TabContent(
                            activeTab = activeTab,
                            categories = categories,
                            selectedCategory = selectedCategory,
                            searchQuery = searchQuery,
                            filteredChannels = filteredChannels,
                            filteredMovies = filteredMovies,
                            filteredSeries = filteredSeries,
                            movies = movies,
                            activeAccount = activeAccount,
                            isLandscape = false,
                            viewModel = viewModel
                        )
                    }
                }
            }

            // Expanded media detail interactive dialog bottom sheets
            selectedMovie?.let { m ->
                MovieDetailsDialog(
                    movie = m,
                    onPlay = {
                        viewModel.startPlaying(m.streamUrl, m.title, isLive = false)
                        viewModel.addToContinueWatching(m)
                    },
                    onClose = { viewModel.selectMovie(null) }
                )
            }

            selectedSeries?.let { s ->
                val listSeasons by viewModel.seasons.collectAsState()
                val listEpisodes by viewModel.episodes.collectAsState()

                SeriesDetailsDialog(
                    series = s,
                    seasons = listSeasons,
                    episodes = listEpisodes,
                    onEpisodePlay = { ep ->
                        viewModel.startPlaying(ep.streamUrl, s.title + " - " + ep.title, isLive = false)
                    },
                    onClose = { viewModel.selectSeries(null) },
                    onSeasonSelect = { season ->
                        viewModel.loadEpisodes(s.id, season.id)
                    }
                )
            }
        }
    }
}

@Composable
fun TabContent(
    activeTab: String,
    categories: List<IPTVCategory>,
    selectedCategory: String,
    searchQuery: String,
    filteredChannels: List<Channel>,
    filteredMovies: List<Movie>,
    filteredSeries: List<Series>,
    movies: List<Movie>,
    activeAccount: IPTVAccount?,
    isLandscape: Boolean,
    viewModel: MainViewModel
) {
    when (activeTab) {
        "home" -> {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                // 1. Showcase Cinematic Hero Banner
                item {
                    val heroMovie = movies.firstOrNull()
                    if (heroMovie != null) {
                        CinematicHeroBanner(movie = heroMovie, onPlay = {
                            viewModel.startPlaying(heroMovie.streamUrl, heroMovie.title, isLive = false)
                            viewModel.addToContinueWatching(heroMovie)
                        }, onShowDetails = {
                            viewModel.selectMovie(heroMovie)
                        })
                    }
                }

                // 2. Search Bar component
                item {
                    SearchBarWidget(
                        value = searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) }
                    )
                }

                // 3. Category selectors
                item {
                    CategoryRow(
                        categories = categories,
                        selectedId = selectedCategory,
                        onSelect = { viewModel.selectCategory(it) }
                    )
                }

                // 4. Horizontal Lists
                item {
                    HScrollSection(
                        title = "أهم القنوات بث مباشر (LIVE)",
                        icon = Icons.Default.Tv,
                        content = filteredChannels,
                        onChannelClick = { chan ->
                            viewModel.startPlaying(chan.streamUrl, chan.name, isLive = true)
                        }
                    )
                }

                item {
                    HScrollMovieSection(
                        title = "أفلام حصرية ومميزة",
                        icon = Icons.Default.Movie,
                        content = filteredMovies,
                        onMovieClick = { viewModel.selectMovie(it) }
                    )
                }

                item {
                    HScrollSeriesSection(
                        title = "المسلسلات الكاملة والمواسم",
                        icon = Icons.Default.PlayCircle,
                        content = filteredSeries,
                        onSeriesClick = { viewModel.selectSeries(it) }
                    )
                }
            }
        }

        "channels" -> {
            Column(modifier = Modifier.fillMaxSize()) {
                // Embedded channels view
                SearchBarWidget(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) }
                )

                CategoryRow(
                    categories = categories.filter { it.type == "channel" },
                    selectedId = selectedCategory,
                    onSelect = { viewModel.selectCategory(it) }
                )

                if (filteredChannels.isEmpty()) {
                    EmptyStateView("لا توجد قنوات متاحة لتصنيف البحث حالياً")
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(if (isLandscape) 4 else 2),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(filteredChannels) { chan ->
                            ChannelGridCard(chan = chan, onClick = {
                                viewModel.startPlaying(chan.streamUrl, chan.name, isLive = true)
                            })
                        }
                    }
                }
            }
        }

        "movies" -> {
            Column(modifier = Modifier.fillMaxSize()) {
                // Embedded movies grid view
                SearchBarWidget(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) }
                )

                CategoryRow(
                    categories = categories.filter { it.type == "movie" },
                    selectedId = selectedCategory,
                    onSelect = { viewModel.selectCategory(it) }
                )

                if (filteredMovies.isEmpty()) {
                    EmptyStateView("لا توجد أفلام مطابقة في قاعدة البيانات")
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(if (isLandscape) 6 else 3),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(filteredMovies) { m ->
                            MovieGridCard(movie = m, onClick = { viewModel.selectMovie(m) })
                        }
                    }
                }
            }
        }

        "series" -> {
            Column(modifier = Modifier.fillMaxSize()) {
                // Embedded series grid view
                SearchBarWidget(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) }
                )

                CategoryRow(
                    categories = categories.filter { it.type == "series" },
                    selectedId = selectedCategory,
                    onSelect = { viewModel.selectCategory(it) }
                )

                if (filteredSeries.isEmpty()) {
                    EmptyStateView("لا توجد مسلسلات متوفرة حالياً")
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(if (isLandscape) 6 else 3),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(filteredSeries) { s ->
                            SeriesGridCard(series = s, onClick = { viewModel.selectSeries(s) })
                        }
                    }
                }
            }
        }

        "settings" -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                SettingsPanel(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun CinematicHeroBanner(
    movie: Movie,
    onPlay: () -> Unit,
    onShowDetails: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
            .padding(16.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(MidnightGrey)
    ) {
        // Hero Background Image Poster
        AsyncImage(
            model = movie.posterUrl,
            contentDescription = movie.title,
            placeholder = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
            error = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
            fallback = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Glass overlay bottom
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))
                    )
                )
        )

        // Display labels
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White.copy(alpha = 0.2f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "مترجم عربي • الأكثر شعبية",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = movie.title,
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    onClick = onPlay,
                    colors = ButtonDefaults.buttonColors(containerColor = LoopRed),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("hero_banner_play")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "شغل فيلم")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("مشاهدة الأن", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                }

                Spacer(modifier = Modifier.width(12.dp))

                OutlinedButton(
                    onClick = onShowDetails,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color.White),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = "تفاصيل")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تفاصيل وحلقات", fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun SearchBarWidget(
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("app_search_field"),
        placeholder = { Text("ابحث عن قنوات، أفلام، أو مسلسلات مباشرة...", color = SoftGreyText, fontSize = 13.sp) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "بحث", tint = SoftGreyText) },
        trailingIcon = {
            if (value.isNotEmpty()) {
                IconButton(onClick = { onValueChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "مسح", tint = SoftGreyText)
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = LoopRed,
            unfocusedBorderColor = Color.White.copy(alpha = 0.08f),
            focusedContainerColor = MidnightGrey,
            unfocusedContainerColor = MidnightGrey,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        ),
        shape = RoundedCornerShape(12.dp),
        singleLine = true
    )
}

@Composable
fun CategoryRow(
    categories: List<IPTVCategory>,
    selectedId: String,
    onSelect: (String) -> Unit
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            val isSelected = selectedId == "all"
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .border(
                        1.dp,
                        if (isSelected) LoopRed else Color.White.copy(alpha = 0.08f),
                        RoundedCornerShape(10.dp)
                    )
                    .background(if (isSelected) LoopRed else MidnightGrey)
                    .clickable { onSelect("all") }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "عرض الكل",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        items(categories) { cat ->
            val isSelected = selectedId == cat.id
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .border(
                        1.dp,
                        if (isSelected) LoopRed else Color.White.copy(alpha = 0.08f),
                        RoundedCornerShape(10.dp)
                    )
                    .background(if (isSelected) LoopRed else MidnightGrey)
                    .clickable { onSelect(cat.id) }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = cat.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun HScrollSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: List<Channel>,
    onChannelClick: (Channel) -> Unit
) {
    if (content.isEmpty()) return
    Column(modifier = Modifier.padding(vertical = 12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = LoopRed, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(content) { chan ->
                Box(
                    modifier = Modifier
                        .width(170.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MidnightGrey)
                        .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(16.dp))
                        .clickable { onChannelClick(chan) }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        AsyncImage(
                            model = chan.logoUrl,
                            contentDescription = chan.name,
                            placeholder = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                            error = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                            fallback = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(95.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = chan.name,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(Color.Red, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "LIVE", color = Color.Red, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HScrollMovieSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: List<Movie>,
    onMovieClick: (Movie) -> Unit
) {
    if (content.isEmpty()) return
    Column(modifier = Modifier.padding(vertical = 12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = LoopRed, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(content) { movie ->
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .clickable { onMovieClick(movie) }
                ) {
                    Column {
                        AsyncImage(
                            model = movie.posterUrl,
                            contentDescription = movie.title,
                            placeholder = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                            error = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                            fallback = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = movie.title,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = "تقييم", tint = GoldGlow, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(text = movie.rating.toString() + " • " + movie.year, color = SoftGreyText, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HScrollSeriesSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: List<Series>,
    onSeriesClick: (Series) -> Unit
) {
    if (content.isEmpty()) return
    Column(modifier = Modifier.padding(vertical = 12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = LoopRed, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(content) { ser ->
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .clickable { onSeriesClick(ser) }
                ) {
                    Column {
                        AsyncImage(
                            model = ser.posterUrl,
                            contentDescription = ser.title,
                            placeholder = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                            error = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                            fallback = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = ser.title,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = "تقييم", tint = GoldGlow, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(text = ser.rating.toString() + " • " + ser.year, color = SoftGreyText, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChannelGridCard(chan: Channel, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MidnightGrey)
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            AsyncImage(
                model = chan.logoUrl,
                contentDescription = chan.name,
                placeholder = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                error = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                fallback = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = chan.name,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(Color.Red, CircleShape)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "LIVE", color = Color.Red, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun MovieGridCard(movie: Movie, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column {
            AsyncImage(
                model = movie.posterUrl,
                contentDescription = movie.title,
                placeholder = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                error = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                fallback = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = movie.title,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SeriesGridCard(series: Series, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column {
            AsyncImage(
                model = series.posterUrl,
                contentDescription = series.title,
                placeholder = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                error = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                fallback = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = series.title,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EmptyStateView(msg: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.Search, contentDescription = "لا توجد نتائج", tint = SoftGreyText, modifier = Modifier.size(54.dp))
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = msg, color = SoftGreyText, fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun MovieDetailsDialog(
    movie: Movie,
    onPlay: () -> Unit,
    onClose: () -> Unit
) {
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = ObsidianBlack
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Background blurred banner
                AsyncImage(
                    model = movie.posterUrl,
                    contentDescription = null,
                    placeholder = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                    error = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                    fallback = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp)
                        .blur(20.dp),
                    contentScale = ContentScale.Crop
                )

                // Dark brush layer
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, ObsidianBlack)
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Close bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "غلق", tint = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(80.dp))

                    // Real details
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .width(130.dp)
                                .height(180.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(2.dp, LoopRed, RoundedCornerShape(16.dp))
                        ) {
                            AsyncImage(
                                model = movie.posterUrl,
                                contentDescription = movie.title,
                                placeholder = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                                error = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                                fallback = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(LoopRed)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(movie.category.uppercase(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(movie.title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = "حسب تقييم", tint = GoldGlow, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(movie.rating.toString(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("•  " + movie.year + "  •  " + movie.duration, color = SoftGreyText, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Button(
                            onClick = {
                                onClose()
                                onPlay()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("details_play_trigger"),
                            colors = ButtonDefaults.buttonColors(containerColor = LoopRed),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "شغل")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("تشغيل الفيلم الآن", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Description text Box
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Text("القصة والبيانات", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = movie.description.ifEmpty { "لا يوجد وصف تفصيلي متوفر حالياً لهذا الفيلم السينمائي الفاخر في السيرفر." },
                            color = SoftGreyText,
                            fontSize = 13.sp,
                            lineHeight = 22.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}

@Composable
fun SeriesDetailsDialog(
    series: Series,
    seasons: List<Season>,
    episodes: List<Episode>,
    onEpisodePlay: (Episode) -> Unit,
    onSeasonSelect: (Season) -> Unit,
    onClose: () -> Unit
) {
    var selectedSeasonKey by remember { mutableStateOf("") }

    // On init select first season
    LaunchedEffect(seasons) {
        if (seasons.isNotEmpty() && selectedSeasonKey.isEmpty()) {
            selectedSeasonKey = seasons.first().id
        }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = ObsidianBlack
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Blurred header backdrop
                AsyncImage(
                    model = series.posterUrl,
                    contentDescription = null,
                    placeholder = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                    error = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                    fallback = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .blur(20.dp),
                    contentScale = ContentScale.Crop
                )

                // Dark shadow Overlay
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, ObsidianBlack)))
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Back arrow icon header bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "خروج", tint = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(70.dp))

                    // Title grid info
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .width(120.dp)
                                .height(170.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(2.dp, LoopRed, RoundedCornerShape(16.dp))
                        ) {
                            AsyncImage(
                                model = series.posterUrl,
                                contentDescription = series.title,
                                placeholder = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                                error = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                                fallback = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(LoopRed)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(series.category.uppercase(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(series.title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = "رقم التقييم", tint = GoldGlow, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(series.rating.toString(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("•  " + series.year + "  •  مسلسل حائز على جوائز", color = SoftGreyText, fontSize = 11.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Story line
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Text(text = series.description, color = SoftGreyText, fontSize = 13.sp, lineHeight = 21.sp)
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Episode selector title
                    Text(
                        text = "اختر الموسم والحلقات المتوفرة",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )

                    // Seasons Horiz list
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(seasons) { season ->
                            val isSelected = selectedSeasonKey == season.id
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) LoopRed else MidnightGrey)
                                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                                    .clickable {
                                        selectedSeasonKey = season.id
                                        onSeasonSelect(season)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = season.title,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    // Episodes list cards
                    if (episodes.isEmpty()) {
                        Text(
                            text = "لا توجد حلقات مرفوعة لهذا الموسم حتى الآن.",
                            color = SoftGreyText,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(24.dp),
                            textAlign = TextAlign.Center
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            episodes.forEach { ep ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MidnightGrey)
                                        .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(14.dp))
                                        .clickable {
                                            onClose()
                                            onEpisodePlay(ep)
                                        }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    ) {
                                        AsyncImage(
                                            model = ep.posterUrl,
                                            contentDescription = ep.title,
                                            placeholder = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                                            error = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                                            fallback = androidx.compose.ui.res.painterResource(com.example.R.drawable.loop_live_logo),
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color.Black.copy(alpha = 0.3f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = "بلاي حلقة", tint = Color.White, modifier = Modifier.size(28.dp))
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = ep.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = ep.description,
                                            color = SoftGreyText,
                                            fontSize = 11.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "المدة: " + ep.duration,
                                            color = LoopRed,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}

@Composable
fun SettingsPanel(viewModel: MainViewModel) {
    var adminPasswordInput by remember { mutableStateOf("") }
    var showAdminLoginDialog by remember { mutableStateOf(false) }

    val isAdminAuthenticated by viewModel.isAdminAuthenticated.collectAsState()

    val context = LocalContext.current

    if (isAdminAuthenticated) {
        // Render Full Dashboard directly!
        AdminControlsDashboard(viewModel = viewModel)
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "الإعدادات العامة",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            // Aspect ratio toggle representation
            Card(
                colors = CardDefaults.cardColors(containerColor = MidnightGrey),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AspectRatio, contentDescription = null, tint = LoopRed)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("ملء تلقائي للشاشة الأفقية", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("تفعيل المشغل في وضع ملء الشاشة الكامل", color = SoftGreyText, fontSize = 11.sp)
                        }
                    }
                    var checkedState by remember { mutableStateOf(true) }
                    Switch(
                        checked = checkedState,
                        onCheckedChange = { checkedState = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = LoopRed, checkedTrackColor = LoopRed.copy(0.4f))
                    )
                }
            }

            // Telegram support
            Card(
                colors = CardDefaults.cardColors(containerColor = MidnightGrey),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/jdj_q"))
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "تليجرام غير مثبت في جهازك حالياً", Toast.LENGTH_SHORT).show()
                        }
                    },
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.HeadsetMic, contentDescription = null, tint = Color(0xFF229ED9))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("الدعم الفني والتلغرام مباشر", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("تواصل معنا للإبلاغ عن مشاكل أو تعديل الأكواد", color = SoftGreyText, fontSize = 11.sp)
                        }
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = SoftGreyText)
                }
            }

            // Admin panel security trigger
            Card(
                colors = CardDefaults.cardColors(containerColor = CrimsonGreyGlow),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showAdminLoginDialog = true },
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = GoldGlow)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("لوحة التحكم للمسؤول (Admin)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("أكواد تفعيل IPTV، إضافة قنوات، أفلام، ومسلسلات", color = SoftGreyText, fontSize = 11.sp)
                        }
                    }
                    Icon(Icons.Default.Lock, contentDescription = null, tint = GoldGlow)
                }
            }
        }
    }

    // Admin login passcode dialog
    if (showAdminLoginDialog) {
        Dialog(onDismissRequest = { showAdminLoginDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MidnightGrey),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(GoldGlow.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = GoldGlow)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "تسجيل دخول المسؤول",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = adminPasswordInput,
                        onValueChange = { adminPasswordInput = it },
                        placeholder = { Text("أدخل كلمة مرور الإدارة...", color = SoftGreyText) },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_passcode_field"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = GoldGlow,
                            unfocusedBorderColor = Color.White.copy(0.12f)
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showAdminLoginDialog = false },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                        ) {
                            Text("إلغاء")
                        }

                        Button(
                            onClick = {
                                val ok = viewModel.authenticateAdmin(adminPasswordInput)
                                if (ok) {
                                    showAdminLoginDialog = false
                                } else {
                                    Toast.makeText(context, "رمز المرور غير صحيح!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_login_submit"),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldGlow, contentColor = Color.Black)
                        ) {
                            Text("تأكيد الدخول", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminControlsDashboard(viewModel: MainViewModel) {
    val adminCodesList by viewModel.adminCodesList.collectAsState()
    val adminActionStatus by viewModel.adminActionStatus.collectAsState()

    var inputCodeKey by remember { mutableStateOf("") }
    var actionTypeSelected by remember { mutableStateOf("codes") } // "codes", "add_channel", "add_movie"

    // Inputs for Add Channel
    var chanName by remember { mutableStateOf("") }
    var chanCategory by remember { mutableStateOf("sports") }
    var chanStreamUrl by remember { mutableStateOf("") }
    var chanLogoUrl by remember { mutableStateOf("") }

    // Inputs for Add Movie
    var movieName by remember { mutableStateOf("") }
    var movieDesc by remember { mutableStateOf("") }
    var movieCategory by remember { mutableStateOf("action") }
    var movieStreamUrl by remember { mutableStateOf("") }
    var moviePosterUrl by remember { mutableStateOf("") }
    var movieDuration by remember { mutableStateOf("01:45:00") }

    val context = LocalContext.current

    // Clear operation status banner
    LaunchedEffect(adminActionStatus) {
        if (adminActionStatus != null) {
            delay(3000L)
            viewModel.clearAdminStatus()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "لوحة التحكم الحقيقية للمشرف 🛠️",
                color = GoldGlow,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Button(
                onClick = { viewModel.exitAdmin() },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(0.12f), contentColor = Color.White)
            ) {
                Text("خروج المسؤول")
            }
        }

        // Show toast-like status update bar
        AnimatedVisibility(visible = adminActionStatus != null) {
            adminActionStatus?.let { statusMsg ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(GoldGlow.copy(alpha = 0.2f))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = statusMsg, color = GoldGlow, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // Tabs to switch options
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                Pair("codes", "أكواد IPTV"),
                Pair("add_channel", "+ قناة لايف"),
                Pair("add_movie", "+ رفع فيلم")
            ).forEach { (id, title) ->
                val selected = actionTypeSelected == id
                Button(
                    onClick = { actionTypeSelected = id },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selected) GoldGlow else MidnightGrey,
                        contentColor = if (selected) Color.Black else Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Actions Router
        when (actionTypeSelected) {
            "codes" -> {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("إضافة / تنشيط كود حقيقي بالثواني المباشرة", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = inputCodeKey,
                            onValueChange = { inputCodeKey = it },
                            placeholder = { Text("أدخل كود جديد (مثال: A5)", color = SoftGreyText, fontSize = 12.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_new_code_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = GoldGlow,
                                unfocusedBorderColor = Color.White.copy(0.12f)
                            ),
                            singleLine = true
                        )

                        Button(
                            onClick = {
                                if (inputCodeKey.trim().isEmpty()) {
                                    Toast.makeText(context, "الرجاء كتابة كود تفعيل أولاً!", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.adminSaveAccessCode(inputCodeKey, true, "premium_account_a1")
                                    inputCodeKey = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldGlow, contentColor = Color.Black),
                            modifier = Modifier.testTag("admin_save_code_submit")
                        ) {
                            Text("توليد وتنشيط", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("سجل الأكواد الحالية المصرح بها في Firestore:", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)

                    // Vertical table listing codes
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MidnightGrey)
                            .padding(8.dp)
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(adminCodesList) { code ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(0.03f))
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .background(if (code.isActive) Color.Green else Color.Red, CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = "كود: ${code.code}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }

                                    IconButton(
                                        onClick = { viewModel.adminDeleteAccessCode(code.code) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "حذف الكود", tint = LoopRed, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "add_channel" -> {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("تفاصيل القناة المباشرة (LIVE)", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)

                    OutlinedTextField(
                        value = chanName,
                        onValueChange = { chanName = it },
                        placeholder = { Text("اسم القناة (مثال: beIN NBA Premium)", color = SoftGreyText) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldGlow)
                    )

                    OutlinedTextField(
                        value = chanCategory,
                        onValueChange = { chanCategory = it },
                        placeholder = { Text("التصنيف (sports, news)", color = SoftGreyText) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldGlow)
                    )

                    OutlinedTextField(
                        value = chanStreamUrl,
                        onValueChange = { chanStreamUrl = it },
                        placeholder = { Text("رابط البث HLS M3U8", color = SoftGreyText) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldGlow)
                    )

                    OutlinedTextField(
                        value = chanLogoUrl,
                        onValueChange = { chanLogoUrl = it },
                        placeholder = { Text("رابط صورة اللوغو", color = SoftGreyText) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldGlow)
                    )

                    Button(
                        onClick = {
                            if (chanName.isEmpty() || chanStreamUrl.isEmpty()) {
                                Toast.makeText(context, "أدخل الاسم ورابط البث على الأقل!", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.adminAddChannel(chanName, chanCategory, chanStreamUrl, chanLogoUrl)
                                chanName = ""
                                chanStreamUrl = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldGlow, contentColor = Color.Black)
                    ) {
                        Text("حفظ وإدراج في Firestore تلقائياً", fontWeight = FontWeight.Bold)
                    }
                }
            }

            "add_movie" -> {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("تفاصيل الفيلم الجديد", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)

                    OutlinedTextField(
                        value = movieName,
                        onValueChange = { movieName = it },
                        placeholder = { Text("اسم الفيلم السينمائي", color = SoftGreyText) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldGlow)
                    )

                    OutlinedTextField(
                        value = movieDesc,
                        onValueChange = { movieDesc = it },
                        placeholder = { Text("وصف القصة بالتفصيل", color = SoftGreyText) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldGlow)
                    )

                    OutlinedTextField(
                        value = movieStreamUrl,
                        onValueChange = { movieStreamUrl = it },
                        placeholder = { Text("رابط الفيديو أو HLS M3U8", color = SoftGreyText) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldGlow)
                    )

                    OutlinedTextField(
                        value = moviePosterUrl,
                        onValueChange = { moviePosterUrl = it },
                        placeholder = { Text("رابط صورة البوستر", color = SoftGreyText) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldGlow)
                    )

                    OutlinedTextField(
                        value = movieCategory,
                        onValueChange = { movieCategory = it },
                        placeholder = { Text("التصنيف (action, scientific)", color = SoftGreyText) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldGlow)
                    )

                    Button(
                        onClick = {
                            if (movieName.isEmpty() || movieStreamUrl.isEmpty()) {
                                Toast.makeText(context, "الرجاء تعبئة البيانات على الأقل الاسم والرابط!", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.adminAddMovie(movieName, movieDesc, movieStreamUrl, moviePosterUrl, movieDuration, movieCategory, 8.5, 2026)
                                movieName = ""
                                movieDesc = ""
                                movieStreamUrl = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldGlow, contentColor = Color.Black)
                    ) {
                        Text("حفظ الفيلم الحقيقي في بقية الحسابات", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Customized theme-adjacent constants
val CrimsonGreyGlow = Color(0xFF1F1214)
