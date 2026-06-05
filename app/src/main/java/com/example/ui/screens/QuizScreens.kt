package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.MatchHistoryEntity
import com.example.data.model.LeaderboardEntry
import com.example.data.model.LiveMatchState
import com.example.data.model.PlayerProfile
import com.example.data.model.QuizCategory
import com.example.ui.QuizViewModel
import com.example.ui.ScreenState
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

// --- Color Constants for Esports Styling ---
val EsportBg = Color(0xFF13111E)
val EsportCardBg = Color(0xFF1E1A35)
val EsportGold = Color(0xFFFFD700)
val EsportGoldLight = Color(0xFFFFF2AC)
val EsportPurple = Color(0xFF7C4DFF)
val EsportPurpleLight = Color(0xFFB388FF)
val EsportCorrect = Color(0xFF2ECC71)
val EsportIncorrect = Color(0xFFE74C3C)
val EsportTextWhite = Color(0xFFF1F2F6)
val EsportTextSub = Color(0xFFA4B0BE)

@Composable
fun QuizMainContainer(viewModel: QuizViewModel) {
    val screenState by viewModel.screenState.collectAsState()
    val playerProfile by viewModel.playerProfile.collectAsState()
    val activeMatch by viewModel.activeMatch.collectAsState()
    val matchHistory by viewModel.matchHistory.collectAsState()

    // Base background layout supporting Persian RTL
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = EsportBg
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Subtle glowing background decorations
                AnimatedAmbientBackground()

                Crossfade(
                    targetState = screenState,
                    animationSpec = tween(400),
                    modifier = Modifier.fillMaxSize(),
                    label = "ScreenCrossfade"
                ) { state ->
                    when (state) {
                        ScreenState.DASHBOARD -> DashboardView(
                            profile = playerProfile,
                            history = matchHistory,
                            onCategorySelected = { cat -> viewModel.startMatchmaking(cat) },
                            onOpenLeaderboard = { viewModel.setScreen(ScreenState.LEADERBOARD) },
                            onOpenEditProfile = { viewModel.setScreen(ScreenState.EDIT_PROFILE) }
                        )
                        ScreenState.MATCHMAKING -> MatchmakingView(
                            viewModel = viewModel
                        )
                        ScreenState.PLAYING -> PlayingArenaView(
                            viewModel = viewModel,
                            activeMatch = activeMatch
                        )
                        ScreenState.ROUND_RESULT -> RoundResultView(
                            viewModel = viewModel
                        )
                        ScreenState.LEADERBOARD -> LeaderboardView(
                            profile = playerProfile,
                            onBackToDashboard = { viewModel.setScreen(ScreenState.DASHBOARD) }
                        )
                        ScreenState.EDIT_PROFILE -> EditProfileView(
                            profile = playerProfile,
                            onSave = { name, avatar -> viewModel.saveEditedProfile(name, avatar) },
                            onCancel = { viewModel.setScreen(ScreenState.DASHBOARD) },
                            onReset = { viewModel.resetAllGameStats() }
                        )
                    }
                }
            }
        }
    }
}

// --- Sub-views ---

@Composable
fun DashboardView(
    profile: PlayerProfile?,
    history: List<MatchHistoryEntity>,
    onCategorySelected: (QuizCategory) -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenEditProfile: () -> Unit
) {
    var showCategorySelector by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        // 1. Sleek Dashboard Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onOpenEditProfile() }
            ) {
                AvatarBadge(avatarId = profile?.avatarId ?: "avatar_orange", size = 52.dp, level = profile?.level ?: 1)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = profile?.name ?: "در حال بارگذاری...",
                        color = EsportTextWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Rating",
                            tint = EsportGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${profile?.rating ?: 1000} امتیاز",
                            color = EsportGold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Wallet details
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(Color(0xFF2C244C), RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = "Coins",
                    tint = EsportGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${profile?.coins ?: 500} سکه",
                    color = EsportGoldLight,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Expanded Profile Progress Card
        if (profile != null) {
            val levelTargetXp = profile.level * 100
            val xpProgress = profile.xp.toFloat() / levelTargetXp.toFloat()

            Card(
                colors = CardDefaults.cardColors(containerColor = EsportCardBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .border(1.dp, Color(0xFF3B335E), RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "سطح مهارتی کینگ: ${profile.level}",
                        color = EsportPurpleLight,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { xpProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = EsportPurple,
                        trackColor = Color(0xFF2E2A4A)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${profile.xp} / $levelTargetXp XP",
                            color = EsportTextSub,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "برد: ${profile.wins} / باخت: ${profile.losses}",
                            color = EsportTextSub,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Leaderboard Navigation Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .background(Color(0xFF252042), RoundedCornerShape(12.dp))
                .clickable { onOpenLeaderboard() }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Face,
                    contentDescription = "Leaderboard",
                    tint = EsportPurpleLight,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "رتبه‌بندی برترین بازیکنان (جدول لیگ)",
                    color = EsportTextWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Icon(
                imageVector = Icons.Filled.KeyboardArrowLeft, // RTL layout direction makes this point forward
                contentDescription = "More",
                tint = EsportTextSub,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Big visual Play Trigger
        HorizontalDivider(color = Color(0xFF2D264E), thickness = 1.dp)
        Spacer(modifier = Modifier.height(14.dp))

        if (!showCategorySelector) {
            Column(modifier = Modifier.weight(1f)) {
                Button(
                    onClick = { showCategorySelector = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .testTag("start_quick_game_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = EsportPurple),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Start",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "شروع رقابت زنده آنلاین ⚔️",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Historical match list
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "تاریخچه نبردهای اخیر",
                        color = EsportTextWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "مجموع: ${history.size}",
                        color = EsportTextSub,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (history.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.Info,
                                contentDescription = "Empty",
                                tint = EsportTextSub.copy(alpha = 0.5f),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "هنوز هیچ رقابتی بازی نکرده‌اید!",
                                color = EsportTextSub,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "برای کسب اولین کاپ کینگ دکمه بالا را بزنید.",
                                color = EsportTextSub.copy(alpha = 0.7f),
                                fontSize = 12.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(history) { match ->
                            MatchHistoryCard(match)
                        }
                    }
                }
            }
        } else {
            // Category Selector Layout
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "موضوع مسابقه را انتخاب کنید:",
                        color = EsportTextWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { showCategorySelector = false }) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Cancel",
                            tint = EsportIncorrect
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Grid mapping for QuizCategories
                val categories = QuizCategory.values()
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(categories.toList().chunked(2)) { list ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            list.forEach { category ->
                                Box(modifier = Modifier.weight(1f)) {
                                    QuizCategoryCard(category = category) {
                                        onCategorySelected(category)
                                    }
                                }
                            }
                            if (list.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuizCategoryCard(category: QuizCategory, onClick: () -> Unit) {
    val brushColor = Color(android.graphics.Color.parseColor(category.colorHex))
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = EsportCardBg),
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .border(1.dp, brushColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag("category_card_${category.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(brushColor.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = mapIconStringToVector(category.iconName),
                    contentDescription = category.titleEnglish,
                    tint = brushColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column {
                Text(
                    text = category.titlePersian,
                    color = EsportTextWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = category.titleEnglish,
                    color = EsportTextSub,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun MatchHistoryCard(match: MatchHistoryEntity) {
    val category = QuizCategory.values().find { it.id == match.categoryId } ?: QuizCategory.GENERAL
    val bulletColor = Color(android.graphics.Color.parseColor(category.colorHex))

    Card(
        colors = CardDefaults.cardColors(containerColor = EsportCardBg),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF2C2548), RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Opponent simple avatar
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFF2C244C), CircleShape)
                        .border(1.5.dp, EsportPurpleLight, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "Opponent",
                        tint = EsportPurpleLight,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "رقیب: ${match.opponentName}",
                        color = EsportTextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(bulletColor, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = category.titlePersian,
                            color = EsportTextSub,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Scorecard and badges
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(end = 12.dp)
                ) {
                    Text(
                        text = "پاسخ صحیح: ${match.playerCorrectCount} از ۵",
                        color = EsportTextWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "رقیب: ${match.opponentCorrectCount}",
                        color = EsportTextSub,
                        fontSize = 11.sp
                    )
                }

                val statusText: String
                val statusColor: Color
                when (match.result) {
                    "WIN" -> {
                        statusText = "برد"
                        statusColor = EsportCorrect
                    }
                    "LOSS" -> {
                        statusText = "باخت"
                        statusColor = EsportIncorrect
                    }
                    else -> {
                        statusText = "مساوی"
                        statusColor = EsportTextSub
                    }
                }

                Box(
                    modifier = Modifier
                        .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .border(1.dp, statusColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = statusText,
                        color = statusColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun MatchmakingView(viewModel: QuizViewModel) {
    val status by viewModel.matchmakingStatus.collectAsState()
    val category by viewModel.selectedCategory.collectAsState()
    val profile by viewModel.playerProfile.collectAsState()
    val isLoadingQuestions by viewModel.isLoadingQuestions.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top category announcement
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val brushColor = Color(android.graphics.Color.parseColor(category?.colorHex ?: "#7C4DFF"))
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(brushColor.copy(alpha = 0.15f), CircleShape)
                    .border(2.dp, brushColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = mapIconStringToVector(category?.iconName ?: "Info"),
                    contentDescription = "",
                    tint = brushColor,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "دسته مسابقه: ${category?.titlePersian ?: ""}",
                color = EsportTextWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "هزینه ورود: ۵۰ سکه کالیبره",
                color = EsportTextSub,
                fontSize = 12.sp
            )
        }

        // Radar Scanning animation
        Box(
            modifier = Modifier
                .size(240.dp)
                .testTag("radar_matchmaking_box"),
            contentAlignment = Alignment.Center
        ) {
            if (status == "searching") {
                RadarMatchmakingAnimation()
            }

            // Simple profile card in physical middle of radar
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(EsportCardBg, CircleShape)
                    .border(3.dp, EsportPurple, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "Player",
                    tint = EsportPurpleLight,
                    modifier = Modifier.size(50.dp)
                )
            }
        }

        // Status messages
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (status == "searching") {
                Text(
                    text = if (isLoadingQuestions) "در حال بارگذاری سوالات لیگ از هوش مصنوعی..." else "در حال اتصال به سرور و یافتن رقیب زنده...",
                    color = EsportGold,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "لطفاً تامل نمایید. مسابقه کینگ اکنون برقرار می‌گردد...",
                    color = EsportTextSub,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            } else {
                Text(
                    text = "رقیب آنلاین پیدا شد! ⚔️",
                    color = EsportCorrect,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "آماده نبرد علمی باشید...",
                    color = EsportTextWhite,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun RadarMatchmakingAnimation() {
    val infiniteTransition = rememberInfiniteTransition(label = "RadarLoop")
    val sizeProgress1 by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Radar1"
    )
    val alphaProgress1 by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Alpha1"
    )

    val sizeProgress2 by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Radar2"
    )
    val alphaProgress2 by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing, delayMillis = 1000),
            repeatMode = RepeatMode.Restart
        ),
        label = "Alpha2"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2, size.height / 2)
        val maxRadius = size.minDimension / 2

        // Visual radar ring 1
        drawCircle(
            color = EsportPurple.copy(alpha = alphaProgress1),
            radius = maxRadius * sizeProgress1,
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx())
        )

        // Visual radar ring 2
        drawCircle(
            color = EsportPurple.copy(alpha = alphaProgress2),
            radius = maxRadius * sizeProgress2,
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
        )
    }
}

@Composable
fun PlayingArenaView(
    viewModel: QuizViewModel,
    activeMatch: LiveMatchState?
) {
    if (activeMatch == null) return

    val currentQIndex = activeMatch.currentQuestionIndex
    val question = activeMatch.questions.getOrNull(currentQIndex) ?: return

    val timerValue by viewModel.currentQuestionTimer.collectAsState()
    val playerSelectedIdx by viewModel.selectedAnswerIndex.collectAsState()
    val opponentSelectedIdx by viewModel.opponentAnswerIndex.collectAsState()
    val opponentIsThinking by viewModel.opponentIsThinking.collectAsState()
    val isRevealed by viewModel.currentQuestionRevealed.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // 1. Dual HUD: Player vs Opponent stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Player HUD
            Row(verticalAlignment = Alignment.CenterVertically) {
                AvatarBadge(avatarId = "avatar_orange", size = 44.dp, level = 10)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "شما",
                        color = EsportTextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    // Score dots
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        activeMatch.playerAnswers.forEach { result ->
                            ScoreDot(result)
                        }
                    }
                }
            }

            // VS tag
            Box(
                modifier = Modifier
                    .background(Color(0xFF2C244C), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(text = "ضد", color = EsportGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            // Opponent HUD (RTL forces them layout horizontally correctly)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = activeMatch.opponentName,
                        color = EsportTextWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        activeMatch.opponentAnswers.forEach { result ->
                            ScoreDot(result)
                        }
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                AvatarBadge(avatarId = activeMatch.opponentAvatar, size = 44.dp, level = activeMatch.opponentLevel)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Countdown Timer & indicator
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "سوال ${currentQIndex + 1} از ۵",
                    color = EsportPurpleLight,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = String.format("%.1f ثانیه", timerValue.toFloat() / 10f),
                    color = if (timerValue < 40) EsportIncorrect else EsportGold,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressTimer(timerValue)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Question text
        Card(
            colors = CardDefaults.cardColors(containerColor = EsportCardBg),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.2f)
                .border(1.dp, Color(0xFF3B335E), RoundedCornerShape(16.dp)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = question.questionText,
                    color = EsportTextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 28.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Live Match Opponent choice tag of the King match
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF252042), RoundedCornerShape(8.dp))
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (opponentIsThinking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = EsportPurpleLight
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${activeMatch.opponentName} در حال فکر کردن روی سوال...",
                        color = EsportTextSub,
                        fontSize = 12.sp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Ready",
                        tint = EsportCorrect,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${activeMatch.opponentName} گزینه خود را ثبت کرد! ⚡",
                        color = EsportCorrect,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Multiple choice options
        Column(
            modifier = Modifier.weight(2.0f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            question.options.forEachIndexed { optIndex, text ->
                val isSelectedByPlayer = playerSelectedIdx == optIndex
                val isCorrectAnswer = optIndex == question.correctAnswerIndex
                val isSelectedByOpponent = !opponentIsThinking && opponentSelectedIdx == optIndex

                // Determine border and background tints during reveal
                val cardColor: Color
                val borderColor: Color

                when {
                    isRevealed && isCorrectAnswer -> {
                        cardColor = EsportCorrect.copy(alpha = 0.15f)
                        borderColor = EsportCorrect
                    }
                    isRevealed && isSelectedByPlayer && !isCorrectAnswer -> {
                        cardColor = EsportIncorrect.copy(alpha = 0.15f)
                        borderColor = EsportIncorrect
                    }
                    !isRevealed && isSelectedByPlayer -> {
                        cardColor = EsportPurple.copy(alpha = 0.25f)
                        borderColor = EsportPurpleLight
                    }
                    else -> {
                        cardColor = EsportCardBg
                        borderColor = Color(0xFF3B335E)
                    }
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .border(1.5.dp, borderColor, RoundedCornerShape(12.dp))
                        .clickable(enabled = playerSelectedIdx == null && !isRevealed) {
                            viewModel.selectPlayerAnswer(optIndex)
                        }
                        .testTag("quiz_option_$optIndex"),
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(Color(0xFF2C244C), CircleShape)
                                    .border(1.dp, EsportPurpleLight, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (optIndex + 1).toString(),
                                    color = EsportTextWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = text,
                                color = EsportTextWhite,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Opponent placement pointer helper
                        if (isSelectedByOpponent && isRevealed) {
                            Box(
                                modifier = Modifier
                                    .background(EsportPurpleLight.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                    .border(1.dp, EsportPurpleLight, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = "",
                                        tint = EsportPurpleLight,
                                        modifier = Modifier.size(10.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "رقیب",
                                        color = EsportPurpleLight,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Post-reveal Fact explaining the trivia concept
        AnimatedVisibility(
            visible = isRevealed,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
            ) {
                // Fact card
                if (!question.fact.isNullOrBlank()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1F2B48)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFF35487B), RoundedCornerShape(12.dp)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "",
                                    tint = EsportGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "بیشتر بدانید (دانستنی کینگ):",
                                    color = EsportGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = question.fact,
                                color = EsportTextWhite,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { viewModel.nextQuestion() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("next_question_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = EsportPurple),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (currentQIndex == 4) "دیدن نتیجه نهایی 🏁" else "سوال بعدی ➡️",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun ScoreDot(result: Boolean?) {
    val color = when (result) {
        true -> EsportCorrect
        false -> EsportIncorrect
        null -> Color(0xFF2E2A4A)
    }

    Box(
        modifier = Modifier
            .size(14.dp)
            .background(color, CircleShape)
            .border(
                1.dp,
                if (result == null) Color.Transparent else Color.White.copy(alpha = 0.3f),
                CircleShape
            )
    )
}

@Composable
fun LinearProgressTimer(timerValue: Int) {
    val progress = timerValue.toFloat() / 150f
    val barColor = if (timerValue < 40) EsportIncorrect else EsportGold

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(Color(0xFF2C244C))
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress)
                .background(barColor)
        )
    }
}

@Composable
fun RoundResultView(viewModel: QuizViewModel) {
    val activeMatch by viewModel.activeMatch.collectAsState()
    val stats by viewModel.lastGameStats.collectAsState()

    if (activeMatch == null) return

    val correctAnswers = stats?.first ?: 0
    val xpEarned = stats?.second ?: 0
    val coinsEarned = stats?.third ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Result Banner title
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val titleText: String
            val titleColor: Color
            when (activeMatch?.result) {
                com.example.data.model.MatchResult.WIN -> {
                    titleText = "پیروزی شیرین! 🎉"
                    titleColor = EsportCorrect
                }
                com.example.data.model.MatchResult.LOSS -> {
                    titleText = "شکست سنگین! 💔"
                    titleColor = EsportIncorrect
                }
                else -> {
                    titleText = "نتیجه مساوی! 🤝"
                    titleColor = EsportTextSub
                }
            }

            Text(
                text = titleText,
                color = titleColor,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "کاپ قهرمانی کوییزآرنا",
                color = EsportTextSub,
                fontSize = 14.sp
            )
        }

        // Versus comparative score card
        Card(
            colors = CardDefaults.cardColors(containerColor = EsportCardBg),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, EsportPurple.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // You
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AvatarBadge(avatarId = "avatar_orange", size = 60.dp, level = 1)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "شما", color = EsportTextWhite, fontWeight = FontWeight.Bold)
                        Text(
                            text = "$correctAnswers پاسخ صحیح",
                            color = EsportCorrect,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Score block
                    val oppCorrect = activeMatch?.opponentAnswers?.count { it == true } ?: 0
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$correctAnswers - $oppCorrect",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = EsportGold
                        )
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF2C244C), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Text(text = "امتیـاز", color = EsportPurpleLight, fontSize = 11.sp)
                        }
                    }

                    // Opponent
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AvatarBadge(avatarId = activeMatch?.opponentAvatar ?: "avatar_purple", size = 60.dp, level = activeMatch?.opponentLevel ?: 1)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = activeMatch?.opponentName ?: "", color = EsportTextWhite, fontWeight = FontWeight.Bold)
                        Text(
                            text = "$oppCorrect پاسخ صحیح",
                            color = if (oppCorrect > correctAnswers) EsportCorrect else EsportTextSub,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Rewards layout grid
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "جوایز و غنائم این رقابت:",
                color = EsportTextWhite,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Coin card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, EsportGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = EsportCardBg)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "",
                            tint = EsportGold,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "سکه دریافتی", color = EsportTextSub, fontSize = 11.sp)
                        Text(text = "+$coinsEarned سکه", color = EsportGold, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    }
                }

                // XP card
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, EsportPurple.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = EsportCardBg)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "",
                            tint = EsportPurpleLight,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "امتیاز مهارت", color = EsportTextSub, fontSize = 11.sp)
                        Text(text = "+$xpEarned XP", color = EsportPurpleLight, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        // Return Home
        Button(
            onClick = { viewModel.setScreen(ScreenState.DASHBOARD) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("finish_match_result_button"),
            colors = ButtonDefaults.buttonColors(containerColor = EsportPurple),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(imageVector = Icons.Filled.Refresh, contentDescription = "", tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "بازگشت به لابی کینگ", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
fun LeaderboardView(
    profile: PlayerProfile?,
    onBackToDashboard: () -> Unit
) {
    // Generate simulated Leaderboard with tiers
    val leaderboardEntries = remember(profile) {
        listOf(
            LeaderboardEntry("سولماز_نخبه", 2350, 32, "avatar_gold"),
            LeaderboardEntry("الناز_دانشمند", 1980, 24, "avatar_red"),
            LeaderboardEntry("کیان_تاجدار", 1870, 21, "avatar_gold"),
            LeaderboardEntry("نیلوفر_دانش", 1660, 19, "avatar_cyan"),
            LeaderboardEntry("سارا_تیزبین", 1590, 18, "avatar_cyan"),
            LeaderboardEntry("فریبرز_کبیر", 1420, 14, "avatar_red"),
            LeaderboardEntry(profile?.name ?: "کوییز باز قهرمان", profile?.rating ?: 1000, profile?.level ?: 1, profile?.avatarId ?: "avatar_orange", isCurrentUser = true),
            LeaderboardEntry("مهران_شطرنجی", 1350, 11, "avatar_green"),
            LeaderboardEntry("بردیا_کوییزباز", 1280, 12, "avatar_purple"),
            LeaderboardEntry("دنا_رئال", 1185, 9, "avatar_purple"),
            LeaderboardEntry("آرش_آریایی", 1120, 8, "avatar_orange")
        ).sortedByDescending { it.rating }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        // Simple Leaderboard Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackToDashboard) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Back",
                    tint = EsportTextWhite
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "لیگ قهرمانان کوییزآرنا 🏆",
                    color = EsportTextWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "رتبه‌بندی زنده کل کشور به تفکیک ریتینگ کینگ",
                    color = EsportTextSub,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Listing leaderboard
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(leaderboardEntries.toList().withIndex().toList()) { (index, entry) ->
                val cardColor = if (entry.isCurrentUser) Color(0xFF33295A) else EsportCardBg
                val borderColor = if (entry.isCurrentUser) EsportGold else Color(0xFF2C2548)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, borderColor, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Rank number
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .background(
                                        when (index) {
                                            0 -> EsportGold
                                            1 -> Color(0xFFC0C0C0)
                                            2 -> Color(0xFFCD7F32)
                                            else -> Color(0xFF2C244C)
                                        },
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (index + 1).toString(),
                                    color = if (index < 3) Color.Black else EsportTextWhite,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            AvatarBadge(avatarId = entry.avatar, size = 36.dp, level = entry.level)

                            Spacer(modifier = Modifier.width(10.dp))

                            Column {
                                Text(
                                    text = entry.name + if (entry.isCurrentUser) " (شما)" else "",
                                    color = if (entry.isCurrentUser) EsportGold else EsportTextWhite,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "سطح ${entry.level}",
                                    color = EsportTextSub,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Rating points representation
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "",
                                tint = EsportGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${entry.rating} امتیاز",
                                color = EsportGold,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EditProfileView(
    profile: PlayerProfile?,
    onSave: (String, String) -> Unit,
    onCancel: () -> Unit,
    onReset: () -> Unit
) {
    if (profile == null) return

    var usernameText by remember { mutableStateOf(profile.name) }
    var selectedAvatarId by remember { mutableStateOf(profile.avatarId) }

    val avatars = listOf(
        Pair("avatar_orange", "نارنجی ملتهب"),
        Pair("avatar_purple", "بنفش صاعقه‌ای"),
        Pair("avatar_cyan", "آبی علمی"),
        Pair("avatar_red", "ققنوس سرخ"),
        Pair("avatar_green", "سودای پیروزی"),
        Pair("avatar_gold", "پادشاه طلایی")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "تنظیمات آواتار و حساب کاربری ⚙️",
                color = EsportTextWhite,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(18.dp))

            // Text input: Username
            OutlinedTextField(
                value = usernameText,
                onValueChange = { usernameText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_username_input"),
                label = { Text("نام مستعار کوییز باز (فارسی/انگلیسی)") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EsportPurpleLight,
                    unfocusedBorderColor = Color(0xFF2C244C),
                    focusedLabelColor = EsportPurpleLight,
                    unfocusedLabelColor = EsportTextSub,
                    focusedTextColor = EsportTextWhite,
                    unfocusedTextColor = EsportTextWhite
                ),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "یک نماد قهرمان (آواتار) برگزینید:",
                color = EsportTextSub,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Grid choice of avatars
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                avatars.chunked(3).forEach { chunk ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        chunk.forEach { (avatarId, label) ->
                            val isChosen = selectedAvatarId == avatarId
                            val borderCol = if (isChosen) EsportGold else Color.Transparent

                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(2.dp, borderCol, RoundedCornerShape(12.dp))
                                    .clickable { selectedAvatarId = avatarId },
                                colors = CardDefaults.cardColors(containerColor = EsportCardBg),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    AvatarBadge(avatarId = avatarId, size = 48.dp, level = profile.level)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = label,
                                        color = if (isChosen) EsportGold else EsportTextSub,
                                        fontSize = 10.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Hard reset action link
            Text(
                text = "تنظیم مجدد کل اطلاعات بازی",
                color = EsportIncorrect,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable { onReset() }
                    .padding(vertical = 8.dp)
            )
        }

        // Action controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onCancel,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C2548)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "انصراف", color = EsportTextSub)
            }

            Button(
                onClick = { if (usernameText.isNotBlank()) onSave(usernameText, selectedAvatarId) },
                modifier = Modifier
                    .weight(1.5f)
                    .testTag("save_profile_button"),
                colors = ButtonDefaults.buttonColors(containerColor = EsportPurple),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "ذخیره تغییرات", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AvatarBadge(avatarId: String, size: androidx.compose.ui.unit.Dp, level: Int) {
    val avatarColor = when (avatarId) {
        "avatar_orange" -> Color(0xFFFFA502)
        "avatar_purple" -> Color(0xFF70FFFA)
        "avatar_cyan" -> Color(0xFF00D2D3)
        "avatar_red" -> Color(0xFFFF5252)
        "avatar_green" -> Color(0xFF10AC84)
        "avatar_gold" -> Color(0xFFFFA900)
        else -> EsportPurpleLight
    }

    Box(
        modifier = Modifier.size(size)
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(avatarColor.copy(alpha = 0.5f), Color(0xFF1E1A35))
                    )
                )
                .border(2.dp, avatarColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when (avatarId) {
                    "avatar_gold" -> Icons.Filled.Star
                    "avatar_cyan" -> Icons.Filled.Settings
                    "avatar_purple" -> Icons.Filled.PlayArrow
                    "avatar_red" -> Icons.Filled.Favorite
                    "avatar_green" -> Icons.Filled.Place
                    else -> Icons.Filled.Person
                },
                contentDescription = "",
                tint = avatarColor,
                modifier = Modifier.size(size * 0.55f)
            )
        }

        // Level pill overlay on avatar bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .background(Color.Black, RoundedCornerShape(4.dp))
                .border(1.dp, avatarColor, RoundedCornerShape(4.dp))
                .padding(horizontal = 4.dp, vertical = 1.dp)
        ) {
            Text(
                text = "Lvl $level",
                color = Color.White,
                fontSize = 7.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun AnimatedAmbientBackground() {
    val infiniteTransition = rememberInfiniteTransition(label = "StarAmbient")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "AlphaStar"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // Background decorative floating stars
        drawCircle(
            color = EsportPurple.copy(alpha = alphaAnim * 0.35f),
            radius = 120.dp.toPx(),
            center = Offset(width * 0.15f, height * 0.25f)
        )

        drawCircle(
            color = Color(0xFF00D2D3).copy(alpha = alphaAnim * 0.25f),
            radius = 160.dp.toPx(),
            center = Offset(width * 0.85f, height * 0.75f)
        )
    }
}

// Utility mapper to translate icon configurations safely
fun mapIconStringToVector(name: String): ImageVector {
    return when (name) {
        "Info" -> Icons.Filled.Info
        "Settings" -> Icons.Filled.Settings
        "Star" -> Icons.Filled.Star
        "Play" -> Icons.Filled.PlayArrow
        "Place" -> Icons.Filled.Place
        "Edit" -> Icons.Filled.Edit
        else -> Icons.Filled.Info
    }
}
