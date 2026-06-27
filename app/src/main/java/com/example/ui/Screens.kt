package com.example.ui

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// --- Shared Utility: Clipboard copy & Android standard Share sheets ---
fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
    val clip = android.content.ClipData.newPlainText("Love SMS", text)
    clipboard.setPrimaryClip(clip)
    Toast.makeText(context, "Copied to clipboard! ❤️", Toast.LENGTH_SHORT).show()
}

fun shareText(context: Context, text: String, title: String = "Share Love SMS") {
    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, text)
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, title)
    context.startActivity(shareIntent)
}

// --- Dynamic Floating Heart Animation ---
@Composable
fun FloatingHeartsEffect(trigger: Boolean) {
    var heartsCount by remember { mutableStateOf(0) }
    LaunchedEffect(trigger) {
        if (trigger) {
            heartsCount = 12
        }
    }
    if (heartsCount > 0) {
        Box(modifier = Modifier.fillMaxSize()) {
            repeat(heartsCount) { index ->
                var visible by remember { mutableStateOf(true) }
                val startDelay = index * 120L
                val duration = remember { (1000..2000).random() }
                val startX = remember { (10..90).random() / 100f }
                val scale = remember { (5..15).random() / 10f }
                val offsetY = remember { Animatable(1f) }

                LaunchedEffect(Unit) {
                    delay(startDelay)
                    offsetY.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = duration, easing = LinearEasing)
                    )
                    visible = false
                }

                if (visible) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = LoveRed.copy(alpha = 0.6f),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth(startX)
                            .offset(y = (offsetY.value * 500).dp)
                            .scale(scale)
                    )
                }
            }
        }
    }
}

// --- NAVIGATION NAVIGATION HELPER ---
sealed class Screen(val route: String) {
    object Explore : Screen("explore")
    object CategoryViewer : Screen("category_viewer")
    object StoryChapters : Screen("story_chapters")
    object StoryReader : Screen("story_reader")
    object Riddles : Screen("riddles")
    object Proverbs : Screen("proverbs")
    object Advice : Screen("advice")
    object Quotes : Screen("quotes")
    object Poems : Screen("poems")
    object PoemReader : Screen("poem_reader")
    object AiWriter : Screen("ai_writer")
    object Favorites : Screen("favorites")
    object Search : Screen("search")
    object Settings : Screen("settings")
}

// --- TOP HEADER BANNER ---
@Composable
fun ExploreHeader(viewModel: LoveViewModel) {
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val dailySms by viewModel.dailySms.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp, start = 16.dp, end = 16.dp, bottom = 8.dp)
    ) {
        // Upper row: Subtitle + Title AND Language Switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (lang == "English") "MUNDA MULI?" else "MUNDA MULI?",
                    fontSize = 10.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold,
                    color = EditorialRose400
                )
                Text(
                    text = "SniqueSophie",
                    fontSize = 32.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Black,
                    color = EditorialRose900,
                    style = androidx.compose.ui.text.TextStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                )
            }

            // Custom styled language switcher pill: border rose-100, background white with 60% opacity
            Row(
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                    .border(1.dp, EditorialRose100, RoundedCornerShape(24.dp))
                    .padding(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // ENG button
                Box(
                    modifier = Modifier
                        .background(
                            if (lang == "English") EditorialRose600 else Color.Transparent,
                            RoundedCornerShape(24.dp)
                        )
                        .clickable { viewModel.setLanguage("English") }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "ENG",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (lang == "English") Color.White else EditorialRose600
                    )
                }

                // LUG button
                Box(
                    modifier = Modifier
                        .background(
                            if (lang == "Luganda") EditorialRose600 else Color.Transparent,
                            RoundedCornerShape(24.dp)
                        )
                        .clickable { viewModel.setLanguage("Luganda") }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "LUG",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (lang == "Luganda") Color.White else EditorialRose600
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Featured Story Banner (Daily highlight of the day)
        dailySms?.let { sms ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(EditorialRose600, Color(0xFFD946EF)) // rose-500 to fuchsia-600
                        ),
                        shape = RoundedCornerShape(32.dp)
                    )
                    .clickable {
                        copyToClipboard(context, sms.content)
                    }
                    .padding(20.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                // Floating decoration heart
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.15f),
                    modifier = Modifier
                        .size(110.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 10.dp, y = (-20).dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .align(Alignment.BottomStart),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Badge
                    Box(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (lang == "English") "TRENDING NOW" else "KIPYA KIPYA",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            letterSpacing = 1.sp
                        )
                    }

                    Column(modifier = Modifier.padding(end = 40.dp)) {
                        Text(
                            text = "\"${sms.content}\"",
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (lang == "English") "Snique & Sophie Series" else "Kigambo ky'Oluleero",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }

                // Copy/Action button circle on bottom right
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color.White, CircleShape)
                        .align(Alignment.BottomEnd)
                        .clickable {
                            copyToClipboard(context, sms.content)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy",
                        tint = EditorialRose600,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// --- EXPLORE SCREEN MAIN GRID ---
@Composable
fun ExploreScreen(
    viewModel: LoveViewModel,
    onNavigate: (Screen) -> Unit,
    onSelectSmsCategory: (String) -> Unit
) {
    val lang by viewModel.language.collectAsStateWithLifecycle()

    val smsCategories = listOf(
        "For Her" to Icons.Filled.Favorite,
        "For Him" to Icons.Filled.Favorite,
        "Good Morning" to Icons.Filled.WbSunny,
        "Good Night" to Icons.Filled.NightsStay,
        "Missing You" to Icons.Filled.Schedule,
        "Birthday Love" to Icons.Filled.Cake,
        "Anniversary Messages" to Icons.Filled.Star,
        "Valentine's Messages" to Icons.Filled.VolunteerActivism,
        "Apology Messages" to Icons.Filled.SentimentDissatisfied,
        "Long Romantic Messages" to Icons.Filled.MenuBook,
        "Flirty Texts" to Icons.Filled.FilterTiltShift,
        "Pickup Lines" to Icons.Filled.EmojiEmotions,
        "Wedding Wishes" to Icons.Filled.Diversity1
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("explore_screen")
    ) {
        item {
            ExploreHeader(viewModel)
        }

        // Section header
        item {
            Text(
                text = if (lang == "English") "Love Messages & SMS" else "Ebigambo By'okwagala",
                fontSize = 20.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Black,
                color = EditorialRose900,
                modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 12.dp)
            )
        }

        // Horizontal Row of SMS categories
        item {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(smsCategories) { (title, icon) ->
                    Card(
                        modifier = Modifier
                            .width(135.dp)
                            .height(115.dp)
                            .clickable {
                                onSelectSmsCategory(title)
                                onNavigate(Screen.CategoryViewer)
                            }
                            .testTag("sms_cat_$title"),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, EditorialRose100),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        EditorialRose50,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = title,
                                    tint = EditorialRose600,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                color = EditorialRose900,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Secondary Main Content Section
        item {
            Text(
                text = if (lang == "English") "Romantic Collections" else "Ebikunganyiddwa Eby'omukwano",
                fontSize = 20.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Black,
                color = EditorialRose900,
                modifier = Modifier.padding(start = 16.dp, top = 24.dp, bottom = 12.dp)
            )
        }

        // Grid of static resources: Poems, Stories, Riddles, Proverbs, Advice, Quotes
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CollectionCard(
                        title = if (lang == "English") "Love Poems" else "Ebitontome",
                        desc = if (lang == "English") "Deep verses of passion" else "Ebitontome eby'amaanyi",
                        icon = Icons.Filled.MenuBook,
                        color = RomanceSecondary,
                        modifier = Modifier.weight(1f)
                    ) {
                        onNavigate(Screen.Poems)
                    }
                    CollectionCard(
                        title = if (lang == "English") "Romantic Stories" else "Engero z'Okukwagala",
                        desc = if (lang == "English") "Touching romantic tales" else "Snique & Sophie n'endala",
                        icon = Icons.Filled.AutoStories,
                        color = HotPink,
                        modifier = Modifier.weight(1f)
                    ) {
                        onNavigate(Screen.StoryChapters)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CollectionCard(
                        title = if (lang == "English") "Love Riddles" else "Riddles z'Okwagala",
                        desc = if (lang == "English") "Playful Luganda riddles" else "Riddles mu Luganda",
                        icon = Icons.Filled.QuestionAnswer,
                        color = RomancePrimary,
                        modifier = Modifier.weight(1f)
                    ) {
                        onNavigate(Screen.Riddles)
                    }
                    CollectionCard(
                        title = if (lang == "English") "Luganda Proverbs" else "Engero z'Oluganda",
                        desc = if (lang == "English") "Traditional romantic wisdom" else "Engero n'amakulu gaazo",
                        icon = Icons.Filled.WorkspacePremium,
                        color = RoseGold,
                        modifier = Modifier.weight(1f)
                    ) {
                        onNavigate(Screen.Proverbs)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CollectionCard(
                        title = if (lang == "English") "Relationship Advice" else "Okubulirira",
                        desc = if (lang == "English") "Building beautiful bonds" else "Okuzimba omukwano omunyevu",
                        icon = Icons.Filled.SupportAgent,
                        color = Color(0xFF673AB7),
                        modifier = Modifier.weight(1f)
                    ) {
                        onNavigate(Screen.Advice)
                    }
                    CollectionCard(
                        title = if (lang == "English") "Love Quotes" else "Ebigambo Eby'amazima",
                        desc = if (lang == "English") "Famous words of love" else "Quotes ezikutte mutima",
                        icon = Icons.Filled.FormatQuote,
                        color = Color(0xFF009688),
                        modifier = Modifier.weight(1f)
                    ) {
                        onNavigate(Screen.Quotes)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun CollectionCard(
    title: String,
    desc: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(115.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, EditorialRose100),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(color.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = color,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(EditorialRose50, CircleShape)
                        .border(1.dp, EditorialRose100, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = EditorialRose600,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Column {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Black,
                    color = EditorialRose900,
                    maxLines = 1
                )
                Text(
                    text = desc,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = EditorialSlate400,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// --- SMS DETAIL CATEGORY VIEWER WITH SWIPE/SWIPE & CONTROLS ---
@Composable
fun CategoryViewerScreen(viewModel: LoveViewModel, onBack: () -> Unit) {
    val category by viewModel.selectedSmsCategory.collectAsStateWithLifecycle()
    val list by viewModel.smsList.collectAsStateWithLifecycle()
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val isTtsSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val fontSizeMultiplier by viewModel.fontSizeMultiplier.collectAsStateWithLifecycle()

    val context = LocalContext.current
    var currentIndex by remember { mutableStateOf(0) }
    var scaleTrigger by remember { mutableStateOf(false) }

    LaunchedEffect(list) {
        currentIndex = 0
    }

    Scaffold(
        topBar = {
            OptIn {
                TopAppBar(
                    title = { Text("$category (${list.size})") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        },
        modifier = Modifier.testTag("sms_viewer_screen")
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (list.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.FolderOpen,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (lang == "English") "No love messages here yet..." else "Tewali bigambo bisangiddwa wano...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                val currentSms = list[currentIndex]

                // Automatically increment view count once when index changes
                LaunchedEffect(currentIndex) {
                    viewModel.incrementSmsViewCount(currentSms.id)
                }

                FloatingHeartsEffect(trigger = scaleTrigger)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Header progress
                    Text(
                        text = "${currentIndex + 1} of ${list.size}",
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Black,
                        color = EditorialRose900,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Card Content
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 12.dp)
                            .testTag("sms_card_$currentIndex"),
                        shape = RoundedCornerShape(32.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(1.dp, EditorialRose100),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FormatQuote,
                                    contentDescription = null,
                                    tint = EditorialRose600.copy(alpha = 0.25f),
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = currentSms.content,
                                    fontSize = (18 * fontSizeMultiplier).sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 26.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Visibility,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${currentSms.viewCount + 1} views",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    }

                    // Card operations buttons (TTS, Copy, Share, Rate, Favorite)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Favorite toggler
                        IconButton(
                            onClick = {
                                viewModel.toggleSmsFavorite(currentSms.id, currentSms.isFavorite)
                                if (!currentSms.isFavorite) {
                                    scaleTrigger = !scaleTrigger
                                }
                            },
                            modifier = Modifier.background(MaterialTheme.colorScheme.surface, CircleShape)
                        ) {
                            Icon(
                                imageVector = if (currentSms.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (currentSms.isFavorite) LoveRed else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Text-to-Speech Aloud Speak
                        IconButton(
                            onClick = {
                                if (isTtsSpeaking) {
                                    viewModel.stopSpeaking()
                                } else {
                                    viewModel.speak(currentSms.content)
                                }
                            },
                            modifier = Modifier.background(MaterialTheme.colorScheme.surface, CircleShape)
                        ) {
                            Icon(
                                imageVector = if (isTtsSpeaking) Icons.Filled.VolumeMute else Icons.Filled.VolumeUp,
                                contentDescription = "Listen",
                                tint = RomancePrimary
                            )
                        }

                        // Copy Button
                        IconButton(
                            onClick = {
                                copyToClipboard(context, currentSms.content)
                            },
                            modifier = Modifier.background(MaterialTheme.colorScheme.surface, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = "Copy",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Share Sheet
                        IconButton(
                            onClick = {
                                shareText(context, currentSms.content)
                            },
                            modifier = Modifier.background(MaterialTheme.colorScheme.surface, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = "Share",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Swipe Navigation Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                if (currentIndex > 0) currentIndex--
                            },
                            enabled = currentIndex > 0,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (lang == "English") "Prev" else "Mabega", color = MaterialTheme.colorScheme.onSecondaryContainer)
                        }

                        Button(
                            onClick = {
                                if (currentIndex < list.size - 1) currentIndex++
                            },
                            enabled = currentIndex < list.size - 1,
                            colors = ButtonDefaults.buttonColors(containerColor = RomancePrimary)
                        ) {
                            Text(if (lang == "English") "Next" else "Maaso", color = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next")
                        }
                    }
                }
            }
        }
    }
}

// --- POEMS LIST & VIEWER ---
@Composable
fun PoemsScreen(viewModel: LoveViewModel, onNavigate: (Screen) -> Unit, onBack: () -> Unit) {
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val poemCategories = listOf("Short Poems", "Deep Love Poems", "Wedding Poems", "Anniversary Poems")
    val selectedCat by viewModel.selectedPoemCategory.collectAsStateWithLifecycle()
    val list by viewModel.poemsList.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            OptIn {
                TopAppBar(
                    title = { Text(if (lang == "English") "Love Poems" else "Ebitontome") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Categories Horizontal Row Selector
            ScrollableTabRow(
                selectedTabIndex = poemCategories.indexOf(selectedCat).coerceAtLeast(0),
                edgePadding = 16.dp,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                poemCategories.forEach { category ->
                    Tab(
                        selected = selectedCat == category,
                        onClick = { viewModel.selectPoemCategory(category) },
                        text = { Text(category, fontWeight = FontWeight.Bold) }
                    )
                }
            }

            if (list.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (lang == "English") "No poems available in this category." else "Tewali bitontome mu kika kino.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(list) { poem ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.incrementPoemViewCount(poem.id)
                                    onNavigate(Screen.PoemReader)
                                },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = poem.title,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "By ${poem.author}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Read",
                                    tint = RomancePrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- POEM READER SCREEN ---
@Composable
fun PoemReaderScreen(viewModel: LoveViewModel, onBack: () -> Unit) {
    val list by viewModel.poemsList.collectAsStateWithLifecycle()
    val isTtsSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val fontSizeMultiplier by viewModel.fontSizeMultiplier.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val poem = list.firstOrNull() // Simplify reading currently selected

    Scaffold(
        topBar = {
            OptIn {
                TopAppBar(
                    title = { Text(poem?.title ?: "Read Poem") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        poem?.let { p ->
                            IconButton(onClick = {
                                viewModel.togglePoemFavorite(p.id, p.isFavorite)
                            }) {
                                Icon(
                                    imageVector = if (p.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (p.isFavorite) LoveRed else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        poem?.let { p ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = p.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = RomancePrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Written by ${p.author}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, RomancePrimary.copy(alpha = 0.1f))
                ) {
                    Text(
                        text = p.body,
                        fontSize = (16 * fontSizeMultiplier).sp,
                        lineHeight = 24.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(24.dp),
                        fontFamily = FontFamily.Serif
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action Controls Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(
                        onClick = {
                            if (isTtsSpeaking) viewModel.stopSpeaking() else viewModel.speak(p.body)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RomancePrimary)
                    ) {
                        Icon(if (isTtsSpeaking) Icons.Filled.VolumeMute else Icons.Filled.VolumeUp, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isTtsSpeaking) "Stop Voice" else "Listen Aloud", color = Color.White)
                    }

                    OutlinedButton(
                        onClick = { shareText(context, "${p.title}\nBy ${p.author}\n\n${p.body}") }
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share")
                    }
                }
            }
        }
    }
}

// --- STORIES SERIES CHAPTER LIST SCREEN ---
@Composable
fun StoryChaptersScreen(viewModel: LoveViewModel, onNavigate: (Screen) -> Unit, onBack: () -> Unit) {
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val seriesNames by viewModel.storiesSeriesNames.collectAsStateWithLifecycle()
    val selectedSeries by viewModel.selectedSeries.collectAsStateWithLifecycle()
    val chapters by viewModel.storyChapters.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            OptIn {
                TopAppBar(
                    title = { Text(if (lang == "English") "Romantic Stories" else "Engero z'Okukwagala") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        },
        modifier = Modifier.testTag("story_chapters_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Series Selector Horizontal Tab Row
            ScrollableTabRow(
                selectedTabIndex = seriesNames.indexOf(selectedSeries).coerceAtLeast(0),
                edgePadding = 16.dp
            ) {
                seriesNames.forEach { name ->
                    Tab(
                        selected = selectedSeries == name,
                        onClick = { viewModel.selectSeries(name) },
                        text = { Text(name, fontWeight = FontWeight.Bold) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(chapters) { story ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                viewModel.incrementStoryViewCount(story.id)
                                // Keep this as active story inside ViewModel by reusing state or similar
                                onNavigate(Screen.StoryReader)
                            }
                            .testTag("story_chapter_card_${story.chapterNumber}"),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Chapter ${story.chapterNumber}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RomancePrimary
                                    )
                                    Text(
                                        text = story.chapterTitle,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = RomancePrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            // Simple reading progress indicator
                            if (story.readingProgress > 0f) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    LinearProgressIndicator(
                                        progress = { story.readingProgress },
                                        color = RomancePrimary,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(4.dp)
                                            .clip(CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${(story.readingProgress * 100).toInt()}% Read",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                Text(
                                    text = "Not read yet 📖",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- STORY READER WITH LIVE DYNAMIC FONT SIZE CONTROLS & MORAL LESSON CARD ---
@Composable
fun StoryReaderScreen(viewModel: LoveViewModel, onBack: () -> Unit) {
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val chapters by viewModel.storyChapters.collectAsStateWithLifecycle()
    val fontSizeMultiplier by viewModel.fontSizeMultiplier.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val story = chapters.firstOrNull() // Display the active chapter

    Scaffold(
        topBar = {
            OptIn {
                TopAppBar(
                    title = { Text(story?.chapterTitle ?: "Read Chapter") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        story?.let { s ->
                            IconButton(onClick = {
                                viewModel.toggleStoryFavorite(s.id, s.isFavorite)
                            }) {
                                Icon(
                                    imageVector = if (s.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (s.isFavorite) LoveRed else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        story?.let { s ->
            // Update reading progress dynamically based on scroll
            val scrollState = rememberScrollState()

            LaunchedEffect(scrollState.value) {
                val maxScroll = scrollState.maxValue
                if (maxScroll > 0) {
                    val progress = scrollState.value.toFloat() / maxScroll
                    viewModel.updateStoryReadingProgress(s.id, progress)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Live Font Size Adjuster Panel
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.TextFormat,
                            contentDescription = "Text Size",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (lang == "English") "Text Size:" else "Obunene bw'Ebigambo:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Slider(
                            value = fontSizeMultiplier,
                            onValueChange = { viewModel.setFontSizeMultiplier(it) },
                            valueRange = 0.8f..1.6f,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Story Content Viewport
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Chapter ${s.chapterNumber}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = RomancePrimary
                    )
                    Text(
                        text = s.chapterTitle,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontFamily = FontFamily.Serif,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Text(
                        text = s.content,
                        fontSize = (16 * fontSizeMultiplier).sp,
                        lineHeight = 26.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontFamily = FontFamily.SansSerif,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )

                    // Moral Lesson Card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 30.dp),
                        colors = CardDefaults.cardColors(containerColor = RomancePrimary.copy(alpha = 0.08f)),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, RomancePrimary.copy(alpha = 0.2f))
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Lightbulb,
                                    contentDescription = null,
                                    tint = RomancePrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (lang == "English") "Moral Lesson" else "Ekiyigirizwa",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RomancePrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = s.moralLesson,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- INTERACTIVE LUGANDA RIDDLES SCREEN WITH INTERACTIVE FLIP MECHANISM ---
@Composable
fun RiddlesScreen(viewModel: LoveViewModel, onBack: () -> Unit) {
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val list by viewModel.riddlesList.collectAsStateWithLifecycle()
    var flippedStates = remember { mutableStateMapOf<Int, Boolean>() }

    Scaffold(
        topBar = {
            OptIn {
                TopAppBar(
                    title = { Text(if (lang == "English") "Love Riddles" else "Riddles z'Okwagala") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        if (list.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading Riddles...")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(list) { riddle ->
                    val isFlipped = flippedStates[riddle.id] ?: false

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                flippedStates[riddle.id] = !isFlipped
                                viewModel.incrementRiddleViewCount(riddle.id)
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isFlipped) RomancePrimary.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isFlipped) RomancePrimary.copy(alpha = 0.3f) else Color.Transparent
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Ekibuuzo (Question)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RomancePrimary
                                )
                                IconButton(onClick = {
                                    viewModel.toggleRiddleFavorite(riddle.id, riddle.isFavorite)
                                }) {
                                    Icon(
                                        imageVector = if (riddle.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Favorite",
                                        tint = if (riddle.isFavorite) LoveRed else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = riddle.question,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Interactive sliding reveal answer
                            AnimatedVisibility(
                                visible = isFlipped,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Divider(color = RomancePrimary.copy(alpha = 0.2f))
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Ddamu (Answer):",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RomanceSecondary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = riddle.answer,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = RomancePrimary
                                    )
                                }
                            }

                            if (!isFlipped) {
                                Text(
                                    text = "Tap Card to Reveal Answer 🤫",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- PROVERBS LIST SCREEN ---
@Composable
fun ProverbsScreen(viewModel: LoveViewModel, onBack: () -> Unit) {
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val list by viewModel.proverbsList.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            OptIn {
                TopAppBar(
                    title = { Text(if (lang == "English") "Luganda Proverbs" else "Engero z'Oluganda") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(list) { proverb ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Ngero (Proverb)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = RomancePrimary
                            )
                            IconButton(onClick = {
                                viewModel.toggleProverbFavorite(proverb.id, proverb.isFavorite)
                            }) {
                                Icon(
                                    imageVector = if (proverb.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (proverb.isFavorite) LoveRed else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = proverb.proverb,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontFamily = FontFamily.Serif
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Translation: ${proverb.translation}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                        ) {
                            Text(
                                text = "Explanation: ${proverb.explanation}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- RELATIONSHIP ADVICE SCREEN ---
@Composable
fun AdviceScreen(viewModel: LoveViewModel, onBack: () -> Unit) {
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val list by viewModel.relationshipTips.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            OptIn {
                TopAppBar(
                    title = { Text(if (lang == "English") "Relationship Advice" else "Okubulirira") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(list) { tip ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = tip.topic,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = RomancePrimary
                            )
                            IconButton(onClick = {
                                viewModel.toggleTipFavorite(tip.id, tip.isFavorite)
                            }) {
                                Icon(
                                    imageVector = if (tip.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (tip.isFavorite) LoveRed else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = tip.content,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }
    }
}

// --- QUOTES LIST SCREEN ---
@Composable
fun QuotesScreen(viewModel: LoveViewModel, onBack: () -> Unit) {
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val selectedCat by viewModel.selectedQuoteCategory.collectAsStateWithLifecycle()
    val list by viewModel.quotesList.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val quoteCategories = listOf("Love Quotes", "Relationship Quotes", "Marriage Quotes", "Motivational Love Quotes")

    Scaffold(
        topBar = {
            OptIn {
                TopAppBar(
                    title = { Text(if (lang == "English") "Romantic Quotes" else "Ebigambo Eby'amazima") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Horizontal Selector
            ScrollableTabRow(
                selectedTabIndex = quoteCategories.indexOf(selectedCat).coerceAtLeast(0),
                edgePadding = 16.dp
            ) {
                quoteCategories.forEach { category ->
                    Tab(
                        selected = selectedCat == category,
                        onClick = { viewModel.selectQuoteCategory(category) },
                        text = { Text(category, fontWeight = FontWeight.Bold) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(list) { quote ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Icon(
                                imageVector = Icons.Filled.FormatQuote,
                                contentDescription = null,
                                tint = RomancePrimary.copy(alpha = 0.15f),
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = quote.text,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 21.sp,
                                fontFamily = FontFamily.Serif
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "— ${quote.author}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.align(Alignment.End)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                IconButton(onClick = {
                                    viewModel.toggleQuoteFavorite(quote.id, quote.isFavorite)
                                }) {
                                    Icon(
                                        imageVector = if (quote.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Favorite",
                                        tint = if (quote.isFavorite) LoveRed else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = {
                                    copyToClipboard(context, quote.text)
                                }) {
                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy")
                                }
                                IconButton(onClick = {
                                    shareText(context, "${quote.text}\n— ${quote.author}")
                                }) {
                                    Icon(Icons.Filled.Share, contentDescription = "Share")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- PREMIUM GENERATIVE AI LOVE LETTERS WRITER ---
@Composable
fun AiWriterScreen(viewModel: LoveViewModel) {
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val aiResult by viewModel.aiResult.collectAsStateWithLifecycle()
    val isLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()
    val aiError by viewModel.aiError.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var selectedTopic by remember { mutableStateOf("Deep Vow") }
    var selectedStyle by remember { mutableStateOf("Poetic") }
    var selectedLanguage by remember { mutableStateOf("English") }

    val topics = listOf("Deep Vow", "Sweet Apology", "Secret Crush", "Good Morning", "Missing You", "Valentine Vow")
    val styles = listOf("Poetic", "Casual & Witty", "Longing", "Passionate", "Short & Sweet")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("ai_writer_screen")
    ) {
        // AI Title Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = RomancePrimary),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "AI Magic",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (lang == "English") "Romantic AI Letter Generator" else "Omuwandiisi ow'omukwano ow'amaanyi",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (lang == "English") "Use server-side Gemini AI to write custom personalized love texts or poems!" else "Kozesa Gemini AI okukola ebitontome n'ebigambo ebiwoomu",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Form Fields: Topic
        Text(
            text = "Select Topic",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            topics.forEach { t ->
                val active = selectedTopic == t
                FilterChip(
                    selected = active,
                    onClick = { selectedTopic = t },
                    label = { Text(t) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RomancePrimary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Form Fields: Style
        Text(
            text = "Select Writing Style",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            styles.forEach { s ->
                val active = selectedStyle == s
                FilterChip(
                    selected = active,
                    onClick = { selectedStyle = s },
                    label = { Text(s) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RomanceSecondary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Form Fields: Language Switcher
        Text(
            text = "Target Language",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(selected = selectedLanguage == "English", onClick = { selectedLanguage = "English" })
            Text("English")
            Spacer(modifier = Modifier.width(16.dp))
            RadioButton(selected = selectedLanguage == "Luganda", onClick = { selectedLanguage = "Luganda" })
            Text("Luganda")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Generation Trigger
        Button(
            onClick = { viewModel.generateAiContent(selectedTopic, selectedStyle, selectedLanguage) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("ai_generate_button"),
            colors = ButtonDefaults.buttonColors(containerColor = RomancePrimary),
            shape = RoundedCornerShape(12.dp),
            enabled = !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generate AI Love Magic ✨", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Outcome Section
        if (aiError != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Generative Helper Alert",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    if (aiError == "API_KEY_MISSING") {
                        Text(
                            text = "Your server-side Gemini API key is missing. Please instruct the AI Studio workspace or add the key to the Secrets Panel as GEMINI_API_KEY to enable live dynamic AI generations!",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 12.sp
                        )
                    } else {
                        Text(text = aiError ?: "", color = MaterialTheme.colorScheme.onErrorContainer, fontSize = 12.sp)
                    }
                }
            }
        }

        aiResult?.let { result ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, RomancePrimary.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "AI Result ✨",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = RomancePrimary
                        )
                        Row {
                            IconButton(onClick = { copyToClipboard(context, result) }) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy")
                            }
                            IconButton(onClick = { shareText(context, result) }) {
                                Icon(Icons.Filled.Share, contentDescription = "Share")
                            }
                        }
                    }
                    Divider(color = RomancePrimary.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = result,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontFamily = FontFamily.Serif
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        content = { content() }
    )
}

// --- FAVORITES TABBED DASHBOARD ---
@Composable
fun FavoritesScreen(viewModel: LoveViewModel, onNavigate: (Screen) -> Unit) {
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val smsFavs by viewModel.smsFavorites.collectAsStateWithLifecycle()
    val poemFavs by viewModel.poemFavorites.collectAsStateWithLifecycle()
    val storyFavs by viewModel.storyFavorites.collectAsStateWithLifecycle()
    val quoteFavs by viewModel.quoteFavorites.collectAsStateWithLifecycle()
    val riddleFavs by viewModel.riddleFavorites.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(0) }
    val tabNames = listOf("SMS", "Poems", "Stories", "Quotes", "Riddles")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("favorites_screen")
    ) {
        TabRow(selectedTabIndex = activeTab) {
            tabNames.forEachIndexed { index, name ->
                Tab(
                    selected = activeTab == index,
                    onClick = { activeTab = index },
                    text = { Text(name, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {
            when (activeTab) {
                0 -> { // SMS
                    if (smsFavs.isEmpty()) {
                        EmptyFavoritesView(lang)
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(smsFavs) { sms ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = sms.content,
                                            fontSize = 14.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(onClick = { viewModel.toggleSmsFavorite(sms.id, true) }) {
                                            Icon(Icons.Filled.Favorite, contentDescription = "Unfavorite", tint = LoveRed)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> { // Poems
                    if (poemFavs.isEmpty()) {
                        EmptyFavoritesView(lang)
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(poemFavs) { p ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = p.title, fontWeight = FontWeight.Bold)
                                            Text(text = "By ${p.author}", fontSize = 11.sp)
                                        }
                                        IconButton(onClick = { viewModel.togglePoemFavorite(p.id, true) }) {
                                            Icon(Icons.Filled.Favorite, contentDescription = null, tint = LoveRed)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> { // Stories
                    if (storyFavs.isEmpty()) {
                        EmptyFavoritesView(lang)
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(storyFavs) { s ->
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = s.chapterTitle, fontWeight = FontWeight.Bold)
                                            Text(text = s.series, fontSize = 11.sp, color = RomancePrimary)
                                        }
                                        IconButton(onClick = { viewModel.toggleStoryFavorite(s.id, true) }) {
                                            Icon(Icons.Filled.Favorite, contentDescription = null, tint = LoveRed)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                3 -> { // Quotes
                    if (quoteFavs.isEmpty()) {
                        EmptyFavoritesView(lang)
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(quoteFavs) { q ->
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = q.text, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                        IconButton(onClick = { viewModel.toggleQuoteFavorite(q.id, true) }) {
                                            Icon(Icons.Filled.Favorite, contentDescription = null, tint = LoveRed)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                4 -> { // Riddles
                    if (riddleFavs.isEmpty()) {
                        EmptyFavoritesView(lang)
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(riddleFavs) { r ->
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = r.question, fontWeight = FontWeight.Bold)
                                            Text(text = "Answer: ${r.answer}", fontSize = 13.sp, color = RomancePrimary)
                                        }
                                        IconButton(onClick = { viewModel.toggleRiddleFavorite(r.id, true) }) {
                                            Icon(Icons.Filled.Favorite, contentDescription = null, tint = LoveRed)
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
}

@Composable
fun EmptyFavoritesView(lang: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Outlined.FavoriteBorder,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (lang == "English") "No saved favorites yet..." else "Tewali birunze wano ebyasigaddewo...",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// --- SEARCH EVERYTHING SCREEN WITH MULTI-SOURCE CATEGORIZATION ---
@Composable
fun SearchScreen(viewModel: LoveViewModel, onNavigate: (Screen) -> Unit) {
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val results by viewModel.searchResults.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("search_screen")
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { viewModel.setSearchQuery(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("search_input"),
            placeholder = { Text(if (lang == "English") "Search Love content..." else "Noonyeza ebigambo...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { viewModel.setSearchQuery("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(4.dp))

        if (query.isBlank()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (lang == "English") "Type to search SMS, Poems, Stories..." else "Wandika okusaka ebigambo eby'omukwano...",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // SMS results
                if (results.sms.isNotEmpty()) {
                    item {
                        Text("SMS Messages (${results.sms.size})", fontWeight = FontWeight.Bold, color = RomancePrimary)
                    }
                    items(results.sms) { item ->
                        SearchMatchCard(text = item.content, label = item.category) {
                            copyToClipboard(context, item.content)
                        }
                    }
                }

                // Poems results
                if (results.poems.isNotEmpty()) {
                    item {
                        Text("Poems (${results.poems.size})", fontWeight = FontWeight.Bold, color = RomanceSecondary)
                    }
                    items(results.poems) { item ->
                        SearchMatchCard(text = "${item.title} - By ${item.author}\n\n${item.body}", label = "Poem") {
                            copyToClipboard(context, item.body)
                        }
                    }
                }

                // Stories
                if (results.stories.isNotEmpty()) {
                    item {
                        Text("Stories (${results.stories.size})", fontWeight = FontWeight.Bold, color = HotPink)
                    }
                    items(results.stories) { item ->
                        SearchMatchCard(text = "${item.chapterTitle} (${item.series})", label = "Story Chapter") {
                            // Trigger story click or copy
                        }
                    }
                }

                if (results.sms.isEmpty() && results.poems.isEmpty() && results.stories.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No matching romance content found.")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchMatchCard(text: String, label: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = RomancePrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = text, fontSize = 13.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
        }
    }
}

// --- SETTINGS CONTROLS DASHBOARD ---
@Composable
fun SettingsScreen(viewModel: LoveViewModel) {
    val lang by viewModel.language.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val fontSizeMultiplier by viewModel.fontSizeMultiplier.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
            .testTag("settings_screen")
    ) {
        Text(
            text = if (lang == "English") "Application Settings" else "Okukyusa n'Entegeka",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 20.dp)
        )

        // Language setting Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = if (lang == "English") "App Language" else "Olulimi lw'App", fontWeight = FontWeight.Bold)
                    Text(text = if (lang == "English") "English vs. Luganda" else "English ne Luganda", fontSize = 12.sp)
                }
                Switch(
                    checked = lang == "Luganda",
                    onCheckedChange = { viewModel.setLanguage(if (it) "Luganda" else "English") }
                )
            }
        }

        // Dark Theme setting Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Dark Mode / Theme", fontWeight = FontWeight.Bold)
                    Text(text = "Romantic velvet styling dark contrast theme", fontSize = 12.sp)
                }
                Switch(
                    checked = isDarkMode,
                    onCheckedChange = { viewModel.setDarkMode(it) }
                )
            }
        }

        // Live Font Size setting Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Text Size Scale", fontWeight = FontWeight.Bold)
                Text(text = "Increase reading visibility scale across all categories", fontSize = 12.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("A", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Slider(
                        value = fontSizeMultiplier,
                        onValueChange = { viewModel.setFontSizeMultiplier(it) },
                        valueRange = 0.8f..1.6f,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp)
                    )
                    Text("A", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // App Info / Credits Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = RomancePrimary.copy(alpha = 0.05f)),
            border = BorderStroke(1.dp, RomancePrimary.copy(alpha = 0.2f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = LoveRed,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "SniqueSophie v1.0",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "Love SMS, Poems & Romantic Stories\nDesigned with ultimate offline care for couples.",
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

// Custom annotation for experimental opt-ins
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptIn(content: @Composable () -> Unit) {
    content()
}
