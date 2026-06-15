package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import android.util.Log
import android.Manifest
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

// =========================================================================
// Data Models & Mock Definitions
// =========================================================================

data class DirectMessage(
    val sender: String,
    val text: String,
    val isMe: Boolean,
    val time: String
)

data class ChatItem(
    val id: String,
    val name: String,
    val lastMessage: String,
    val timestamp: String,
    val unreadCount: Int,
    val avatarColor: Color,
    val isOnline: Boolean,
    val isEncrypted: Boolean = true,
    val currentMessages: MutableList<DirectMessage> = mutableListOf()
)

data class FeedItem(
    val id: String,
    val author: String,
    val authorAvatar: Color,
    val description: String,
    val tags: List<String>,
    var initialLikes: Int,
    var isLiked: Boolean = false,
    val views: String,
    val comments: MutableList<String> = mutableListOf(),
    val visualType: String = "prism", // "prism", "cyber", "sunset", "hud", "pulse"
    val timestamp: String = "Just now"
)

data class CameraLens(
    val id: String,
    val name: String,
    val color: Color,
    val accentColor: Color,
    val description: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(darkTheme = true, dynamicColor = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF050505)
                ) {
                    GMSocialSuperApp()
                }
            }
        }
    }
}

// =========================================================================
// Custom Glassmorphism Composable Elements
// =========================================================================

@Composable
fun GlassBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    borderAlpha: Float = 0.08f,
    backgroundAlpha: Float = 0.03f,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .background(
                color = Color.White.copy(alpha = backgroundAlpha),
                shape = RoundedCornerShape(cornerRadius)
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = borderAlpha * 1.8f),
                        Color.White.copy(alpha = borderAlpha * 0.4f)
                    )
                ),
                shape = RoundedCornerShape(cornerRadius)
            ),
        content = content
    )
}

@Composable
fun GlassBackground(content: @Composable () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "orbs")

    val orbX1 by infiniteTransition.animateFloat(
        initialValue = -0.1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(22000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbX1"
    )
    val orbY1 by infiniteTransition.animateFloat(
        initialValue = -0.1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(25000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbY1"
    )

    val orbX2 by infiniteTransition.animateFloat(
        initialValue = 1.1f,
        targetValue = -0.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(28000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbX2"
    )
    val orbY2 by infiniteTransition.animateFloat(
        initialValue = 1.2f,
        targetValue = -0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(23000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbY2"
    )

    val density = LocalDensity.current
    val gridStepPx = remember(density) {
        with(density) { 44.dp.toPx() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF050505)) // Deep mesh base
            .drawBehind {
                // 1. Top-Left Gradient Layer (#1E1B4B)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF1E1B4B).copy(alpha = 0.75f),
                            Color.Transparent
                        ),
                        center = Offset(0f, 0f),
                        radius = size.width * 0.9f
                    )
                )

                // 2. Top-Right Gradient Layer (#312E81)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF312E81).copy(alpha = 0.65f),
                            Color.Transparent
                        ),
                        center = Offset(size.width, 0f),
                        radius = size.width * 0.9f
                    )
                )

                // 3. Bottom-Right Gradient Layer (#1E1B4B)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF1E1B4B).copy(alpha = 0.65f),
                            Color.Transparent
                        ),
                        center = Offset(size.width, size.height),
                        radius = size.width * 0.9f
                    )
                )

                // 4. Slow Ambient Floating cyan orb (#22D3EE)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF22D3EE).copy(alpha = 0.12f),
                            Color(0xFF22D3EE).copy(alpha = 0.02f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * orbX1, size.height * orbY1),
                        radius = size.width * 0.65f
                    )
                )

                // 5. Slow Ambient Floating purple orb (#9333EA)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF9333EA).copy(alpha = 0.14f),
                            Color(0xFF9333EA).copy(alpha = 0.02f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * orbX2, size.height * orbY2),
                        radius = size.width * 0.65f
                    )
                )

                // Subtle Technical Grid Matrix
                for (x in 0 until (size.width / gridStepPx).toInt() + 1) {
                    val actualX = x * gridStepPx
                    drawLine(
                        color = Color.White.copy(alpha = 0.012f),
                        start = Offset(actualX, 0f),
                        end = Offset(actualX, size.height),
                        strokeWidth = 1f
                    )
                }
                for (y in 0 until (size.height / gridStepPx).toInt() + 1) {
                    val actualY = y * gridStepPx
                    drawLine(
                        color = Color.White.copy(alpha = 0.012f),
                        start = Offset(0f, actualY),
                        end = Offset(size.width, actualY),
                        strokeWidth = 1f
                    )
                }
            }
    ) {
        content()
    }
}

// =========================================================================
// Main App Component & Screen Layout
// =========================================================================

enum class GMHub {
    CHATS,
    CAMERA,
    DISCOVERY
}

@Composable
fun GMSocialSuperApp() {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Current Tab / Active Hub
    var currentHub by remember { mutableStateOf(GMHub.CAMERA) } 

    // Shared State Database
    val defaultChats = remember {
        mutableStateListOf(
            ChatItem(
                id = "c1",
                name = "Kira (Creative Lead)",
                lastMessage = "Refraction shaders feel incredible. Give me feedback.",
                timestamp = "10:42 AM",
                unreadCount = 2,
                avatarColor = Color(0xFFFF0D70),
                isOnline = true,
                currentMessages = mutableStateListOf(
                    DirectMessage("Kira (Creative Lead)", "Are you checking the high-fidelity render components?", false, "09:12 AM"),
                    DirectMessage("you", "Yes, they look pristine! Edge glow is gorgeous.", true, "09:15 AM"),
                    DirectMessage("Kira (Creative Lead)", "Refraction shaders feel incredible. Give me feedback.", false, "10:42 AM")
                )
            ),
            ChatItem(
                id = "c2",
                name = "Zephyr (Systems Analyst)",
                lastMessage = "Encryption checked. Keys rotated successfully.",
                timestamp = "09:15 AM",
                unreadCount = 0,
                avatarColor = Color(0xFF00FFCC),
                isOnline = true,
                currentMessages = mutableStateListOf(
                    DirectMessage("Zephyr (Systems Analyst)", "Primary handshakes are secure.", false, "09:10 AM"),
                    DirectMessage("Zephyr (Systems Analyst)", "Encryption checked. Keys rotated successfully.", false, "09:15 AM")
                )
            ),
            ChatItem(
                id = "c3",
                name = "Nova Core Agent",
                lastMessage = "Live diagnostics standard: 0 milliseconds routing lag.",
                timestamp = "Yesterday",
                unreadCount = 0,
                avatarColor = Color(0xFF9000FF),
                isOnline = false,
                currentMessages = mutableStateListOf(
                    DirectMessage("Nova Core Agent", "Initializing remote secure bridge in silent partition...", false, "Yesterday"),
                    DirectMessage("Nova Core Agent", "Live diagnostics standard: 0 milliseconds routing lag.", false, "Yesterday")
                )
            ),
            ChatItem(
                id = "c4",
                name = "Aura Matrix Group",
                lastMessage = "All super-app mockups are top trending on Dribbble as of today!",
                timestamp = "Sunday",
                unreadCount = 1,
                avatarColor = Color(0xFFFFFF00),
                isOnline = true,
                currentMessages = mutableStateListOf(
                    DirectMessage("Zephyr", "Aura mockup files uploaded.", false, "Sunday"),
                    DirectMessage("Kira", "Check trending topics.", false, "Sunday"),
                    DirectMessage("Aura Matrix Group", "All super-app mockups are top trending on Dribbble as of today!", false, "Sunday")
                )
            )
        )
    }

    val defaultFeed = remember {
        mutableStateListOf(
            FeedItem(
                id = "f1",
                author = "@kira_graphics",
                authorAvatar = Color(0xFFFF0D70),
                description = "Unveiling the iridescent 3D gemstone refraction for the GM super-app moniker. Designed with premium high-index glass shaders running at 300fps. Built purely for high-fidelity social experiences.",
                tags = listOf("aesthetic", "futuristic", "gemstone", "dribbble", "glow"),
                initialLikes = 1420,
                isLiked = true,
                views = "524.3K",
                comments = mutableStateListOf(
                    "Beautifully holographic!",
                    "This glassmorphic styling is next level.",
                    "The lighting feels incredibly organic."
                ),
                visualType = "prism"
            ),
            FeedItem(
                id = "f2",
                author = "@zephyr_dev",
                authorAvatar = Color(0xFF00FFCC),
                description = "Encrypted messaging layer overview: SHA-256 peer-to-peer verification, decentralized signal rotation, zero meta-data tracking. Beautiful, cyber-sterile layout.",
                tags = listOf("cybernetics", "security", "encryption", "clean_code"),
                initialLikes = 890,
                isLiked = false,
                views = "112.5K",
                comments = mutableStateListOf(
                    "WhatsApp needs this design ASAP.",
                    "Truly private. Zero packet signatures."
                ),
                visualType = "hud"
            ),
            FeedItem(
                id = "f3",
                author = "@nova_system",
                authorAvatar = Color(0xFF9000FF),
                description = "Synthesizing generative neon mesh models on live camera viewports. Track multiple points dynamically to render customized virtual geometry overlays.",
                tags = listOf("computervision", "design", "creativecoding", "scifi"),
                initialLikes = 2510,
                isLiked = false,
                views = "1.2M",
                comments = mutableStateListOf(
                    "Is there a setting for custom shapes?",
                    "Mind-boggling particle frame flows."
                ),
                visualType = "cyber"
            )
        )
    }

    // Interactive Camera Hub Settings State
    val lenses = remember {
        listOf(
            CameraLens("lens_prism", "Prism Shader", Color(0xFFFF2D76), Color(0xFFFFFF00), "Iridescent crystalline fractals"),
            CameraLens("lens_cyber", "Hyper Cyber", Color(0xFF00FFCC), Color(0xFF9000FF), "Dynamic mesh coordinates overlay"),
            CameraLens("lens_sunset", "Sunset Glow", Color(0xFFFF9900), Color(0xFFFF0D70), "Deep warm chromatic solar flare"),
            CameraLens("lens_hud", "Glass HUD", Color(0xFF00FFF0), Color(0xFFFFFFFF), "Tactical coordinate targeting system"),
            CameraLens("lens_pulse", "Neon Pulse", Color(0xFF9000FF), Color(0xFF00FFCC), "Vibrating neon sonic waveforms")
        )
    }
    var activeLensIndex by remember { mutableIntStateOf(0) }

    // Camera Hub Quick Options State
    var flashActive by remember { mutableStateOf(false) }
    var gridActive by remember { mutableStateOf(false) }
    var timerCountdownSec by remember { mutableIntStateOf(0) } 
    var lensFrontSide by remember { mutableStateOf(false) }

    // Shutter Trigger Effect State
    var physicalShutterFlashVisible by remember { mutableStateOf(false) }

    // Floating Overlay Action States
    var selectedChatItemForDetails by remember { mutableStateOf<ChatItem?>(null) }
    var selectedFeedItemForComments by remember { mutableStateOf<FeedItem?>(null) }
    var mockShareSheetTargetPost by remember { mutableStateOf<FeedItem?>(null) }

    // Floating Top notifications Toast state
    var quickNoticeMessage by remember { mutableStateOf("") }
    LaunchedEffect(quickNoticeMessage) {
        if (quickNoticeMessage.isNotEmpty()) {
            delay(3000)
            quickNoticeMessage = ""
        }
    }

    GlassBackground {
        Scaffold(
            containerColor = Color.Transparent,
            modifier = Modifier.fillMaxSize(),
            topBar = {
                // Headers
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .testTag("monogram_heading")
                                .clickable {
                                    currentHub = GMHub.CAMERA
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = 1.dp,
                                        brush = Brush.linearGradient(
                                            colors = listOf(
                                                Color.White.copy(alpha = 0.25f),
                                                Color.White.copy(alpha = 0.05f)
                                            )
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                Color(0xFF22D3EE).copy(alpha = 0.4f),
                                                Color(0xFF9333EA).copy(alpha = 0.4f)
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "GM",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "GM",
                                        color = Color.White,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = (.8).sp
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Filled.Verified,
                                        contentDescription = "Verified concept",
                                        tint = Color(0xFF00FFCC),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = "SUPER-APP CONCEPT",
                                    color = Color.White.copy(alpha = 0.45f),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            }
                        }

                        // Encrypted pulse indicator
                        val pulseTransition = rememberInfiniteTransition(label = "pulse")
                        val pulseAlpha by pulseTransition.animateFloat(
                            initialValue = 0.4f,
                            targetValue = 1.0f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(2000, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "pulseAlpha"
                        )

                        Row(
                            modifier = Modifier
                                .background(
                                    Color(0xFF09291A).copy(alpha = 0.7f),
                                    RoundedCornerShape(20.dp)
                                )
                                .border(
                                    1.dp,
                                    Color(0xFF0DF28D).copy(alpha = 0.25f),
                                    RoundedCornerShape(20.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(Color(0xFF0DF28D).copy(alpha = pulseAlpha), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SECURE",
                                color = Color(0xFF0DF28D),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = .5.sp
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                tint = Color(0xFF0DF28D),
                                contentDescription = "Encrypted key verified",
                                modifier = Modifier.size(10.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)
                }
            },
            bottomBar = {
                // Floating Bottom Glass Nav Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(bottom = 12.dp, start = 16.dp, end = 16.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    GlassBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .testTag("floating_navbar"),
                        cornerRadius = 24.dp,
                        borderAlpha = 0.08f,
                        backgroundAlpha = 0.03f
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { currentHub = GMHub.CHATS },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("nav_chats_btn"),
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = if (currentHub == GMHub.CHATS) Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline,
                                        contentDescription = "Chat Hub",
                                        tint = if (currentHub == GMHub.CHATS) Color(0xFFC084FC) else Color.White.copy(alpha = 0.45f),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "CHATS",
                                        color = if (currentHub == GMHub.CHATS) Color(0xFFC084FC) else Color.White.copy(alpha = 0.4f),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // AR Shutter Button (Central Gemstone)
                            IconButton(
                                onClick = { currentHub = GMHub.CAMERA },
                                modifier = Modifier
                                    .size(64.dp)
                                    .testTag("nav_camera_btn"),
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .background(
                                            color = Color.White.copy(alpha = 0.15f),
                                            shape = CircleShape
                                        )
                                        .padding(2.dp)
                                        .background(
                                            Brush.linearGradient(
                                                colors = if (currentHub == GMHub.CAMERA) {
                                                    listOf(Color(0xFF22D3EE).copy(alpha = 0.65f), Color(0xFF9333EA).copy(alpha = 0.65f))
                                                } else {
                                                    listOf(Color(0xFF22D3EE).copy(alpha = 0.25f), Color(0xFF9333EA).copy(alpha = 0.25f))
                                                }
                                            ),
                                            CircleShape
                                        )
                                        .border(2.dp, Color.White.copy(alpha = 0.9f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .rotate(45f)
                                            .border(2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(3.dp))
                                    )
                                }
                            }

                            IconButton(
                                onClick = { currentHub = GMHub.DISCOVERY },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("nav_discovery_btn"),
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Filled.Explore,
                                        contentDescription = "Feed Hub",
                                        tint = if (currentHub == GMHub.DISCOVERY) Color(0xFFC084FC) else Color.White.copy(alpha = 0.45f),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "DISCOVER",
                                        color = if (currentHub == GMHub.DISCOVERY) Color(0xFFC084FC) else Color.White.copy(alpha = 0.4f),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding(), bottom = 90.dp) 
            ) {
                AnimatedContent(
                    targetState = currentHub,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(220)) + scaleIn(initialScale = 0.96f)) togetherWith
                        fadeOut(animationSpec = tween(180))
                    },
                    label = "tabSwitcher"
                ) { targetHub ->
                    when (targetHub) {
                        GMHub.CHATS -> {
                            ChatsHubLayout(
                                chatsList = defaultChats,
                                onOpenChat = { chat ->
                                    selectedChatItemForDetails = chat
                                }
                            )
                        }
                        GMHub.CAMERA -> {
                            CameraHubLayout(
                                activeLens = lenses[activeLensIndex],
                                lenses = lenses,
                                onLensSelected = { index -> activeLensIndex = index },
                                flashActive = flashActive,
                                onToggleFlash = { flashActive = !flashActive },
                                gridActive = gridActive,
                                onToggleGrid = { gridActive = !gridActive },
                                timerCountdownSec = timerCountdownSec,
                                onCycleTimer = {
                                    timerCountdownSec = when (timerCountdownSec) {
                                        0 -> 5
                                        5 -> 10
                                        else -> 0
                                    }
                                },
                                lensFrontSide = lensFrontSide,
                                onToggleLensDirection = { lensFrontSide = !lensFrontSide },
                                onCaptureShutter = {
                                    physicalShutterFlashVisible = true
                                    coroutineScope.launch {
                                        delay(150)
                                        physicalShutterFlashVisible = false

                                        val activeLensObj = lenses[activeLensIndex]
                                        val generatedPost = FeedItem(
                                            id = "f_gen_${System.currentTimeMillis()}",
                                            author = "@you (Creator)",
                                            authorAvatar = Color(0xFF00FFCC),
                                            description = "Captured visual element utilizing the GM holographic AR '${activeLensObj.name}' filter. Perfect gemstone micro-mesh details rendered locally.",
                                            tags = listOf("cybernetics", activeLensObj.name.lowercase().replace(" ", "_"), "gmapp", "3drefraction"),
                                            initialLikes = 1,
                                            isLiked = true,
                                            views = "1",
                                            visualType = activeLensObj.id.replace("lens_", ""),
                                            timestamp = "Just took"
                                        )
                                        defaultFeed.add(0, generatedPost)
                                        quickNoticeMessage = "Saved! Immersive lens capture added to discovery feed."
                                    }
                                }
                            )
                        }
                        GMHub.DISCOVERY -> {
                            DiscoveryHubLayout(
                                feedItems = defaultFeed,
                                onLikePost = { post ->
                                    post.isLiked = !post.isLiked
                                    if (post.isLiked) {
                                        post.initialLikes++
                                    } else {
                                        post.initialLikes--
                                    }
                                    val index = defaultFeed.indexOf(post)
                                    if (index != -1) {
                                        defaultFeed[index] = post.copy()
                                    }
                                },
                                onOpenComments = { post ->
                                    selectedFeedItemForComments = post
                                },
                                onOpenShare = { post ->
                                    mockShareSheetTargetPost = post
                                }
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = physicalShutterFlashVisible,
                    enter = fadeIn(tween(30)),
                    exit = fadeOut(tween(250))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White)
                    )
                }

                AnimatedVisibility(
                    visible = quickNoticeMessage.isNotEmpty(),
                    enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 16.dp, start = 16.dp, end = 16.dp)
                ) {
                    GlassBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        cornerRadius = 16.dp,
                        borderAlpha = 0.25f,
                        backgroundAlpha = 0.16f
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(Color(0xFF0DF28D).copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Success tick",
                                    tint = Color(0xFF0DF28D),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = quickNoticeMessage,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Chat Room overlay
        AnimatedVisibility(
            visible = selectedChatItemForDetails != null,
            enter = slideInVertically(initialOffsetY = { it }, animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow)),
            exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(220))
        ) {
            val scopeChat = selectedChatItemForDetails
            if (scopeChat != null) {
                ChatDetailsOverlay(
                    chat = scopeChat,
                    onClose = { selectedChatItemForDetails = null },
                    onSendMessage = { text ->
                        val myMsg = DirectMessage("you", text, true, "10:45 AM")
                        scopeChat.currentMessages.add(myMsg)

                        val chatIndex = defaultChats.indexOfFirst { it.id == scopeChat.id }
                        if (chatIndex != -1) {
                            defaultChats[chatIndex] = scopeChat.copy(
                                lastMessage = text,
                                timestamp = "Just now"
                            )
                        }

                        coroutineScope.launch {
                            delay(1500)
                            val answerText = when (scopeChat.id) {
                                "c1" -> "Synchronizing encryption frames. That looks absolutely pristine."
                                "c2" -> "Decentralized Spanner query successfully registered. Zero lag."
                                "c3" -> "Core agent network updated sequence parameters."
                                else -> "Message compiled. Glowing metrics checked, lookin' solid!"
                            }
                            val botMsg = DirectMessage(scopeChat.name, answerText, false, "10:46 AM")
                            scopeChat.currentMessages.add(botMsg)

                            if (chatIndex != -1) {
                                defaultChats[chatIndex] = scopeChat.copy(
                                    lastMessage = answerText,
                                    timestamp = "Just now"
                                )
                            }
                        }
                    }
                )
            }
        }

        // Post Comments overlay
        AnimatedVisibility(
            visible = selectedFeedItemForComments != null,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it })
        ) {
            val scopeFeed = selectedFeedItemForComments
            if (scopeFeed != null) {
                CommentsOverlay(
                    feedItem = scopeFeed,
                    onClose = { selectedFeedItemForComments = null },
                    onPostComment = { text ->
                        scopeFeed.comments.add(text)
                        val index = defaultFeed.indexOfFirst { it.id == scopeFeed.id }
                        if (index != -1) {
                            defaultFeed[index] = scopeFeed.copy()
                        }
                    }
                )
            }
        }

        // Share overlays
        AnimatedVisibility(
            visible = mockShareSheetTargetPost != null,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it })
        ) {
            val scopeShare = mockShareSheetTargetPost
            if (scopeShare != null) {
                ShareSheetOverlay(
                    post = scopeShare,
                    contacts = defaultChats.toList(),
                    onClose = { mockShareSheetTargetPost = null },
                    onShareToContact = { contact ->
                        mockShareSheetTargetPost = null
                        quickNoticeMessage = "Successfully forwarded post to ${contact.name}"
                        contact.currentMessages.add(
                            DirectMessage("you", "Shared post from ${scopeShare.author}: '${scopeShare.description.take(30)}...'", true, "Just took")
                        )
                    }
                )
            }
        }
    }
}

// =========================================================================
// HUB 1: CHATS (WhatsApp Inspired Encrypted Chat Hub)
// =========================================================================

@Composable
fun ChatsHubLayout(
    chatsList: List<ChatItem>,
    onOpenChat: (ChatItem) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredChats = chatsList.filter {
        it.name.contains(searchQuery, ignoreCase = true) || it.lastMessage.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("chats_hub_root")
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        GlassBox(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 16.dp,
            borderAlpha = 0.12f,
            backgroundAlpha = 0.08f
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(Color(0xFF00FFCC).copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Encrypted key icon",
                        tint = Color(0xFF00FFCC),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Encrypted Private Tunnel",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "All keys are compiled locally. Zero meta log tracker.",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 10.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Cyber Glass Search Field
        GlassBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            cornerRadius = 14.dp,
            borderAlpha = 0.15f,
            backgroundAlpha = 0.1f
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search bar icon",
                    tint = Color.White.copy(alpha = 0.4f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search secure chats...",
                            color = Color.White.copy(alpha = 0.35f),
                            fontSize = 13.sp
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        textStyle = TextStyle(
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_chats_input")
                    )
                }

                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { searchQuery = "" },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Clear search query",
                                tint = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "CHANNELS ONLINE",
            color = Color.White.copy(alpha = 0.4f),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(start = 2.dp, bottom = 8.dp)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(chatsList.filter { it.isOnline }) { chat ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onOpenChat(chat) }
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .border(
                                width = 1.5.dp,
                                brush = Brush.sweepGradient(
                                    colors = listOf(Color(0xFF00FFCC), Color(0xFFFF2D76), Color(0xFF00FFCC))
                                ),
                                shape = CircleShape
                            )
                            .padding(3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(chat.avatarColor.copy(alpha = 0.2f), CircleShape)
                                .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = chat.name.split(" ").first().take(1),
                                color = chat.avatarColor,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .align(Alignment.BottomEnd)
                                .background(Color(0xFF060312), CircleShape)
                                .padding(1.5.dp)
                                .background(Color(0xFF0DF28D), CircleShape)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = chat.name.split(" ").first(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(60.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "SECURE CONVERSATIONS",
            color = Color.White.copy(alpha = 0.4f),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(start = 2.dp, bottom = 10.dp)
        )

        // Conversation List
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (filteredChats.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Empty secure logo",
                            tint = Color.White.copy(alpha = 0.15f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No private connections found",
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                items(filteredChats) { chat ->
                    GlassBox(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenChat(chat) }
                            .testTag("chat_item_${chat.id}"),
                        cornerRadius = 16.dp,
                        borderAlpha = 0.1f,
                        backgroundAlpha = 0.05f
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(chat.avatarColor.copy(alpha = 0.2f), CircleShape)
                                    .border(1.dp, chat.avatarColor.copy(alpha = 0.4f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = chat.name.take(1),
                                    color = chat.avatarColor,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                if (chat.isOnline) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .align(Alignment.BottomEnd)
                                            .background(Color(0xFF0DF28D), CircleShape)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = chat.name,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = chat.timestamp,
                                        color = Color.White.copy(alpha = 0.35f),
                                        fontSize = 9.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = chat.lastMessage,
                                        color = Color.White.copy(alpha = 0.5f),
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Lock,
                                            contentDescription = "Encrypted key icon",
                                            tint = Color(0xFF00FFCC).copy(alpha = 0.6f),
                                            modifier = Modifier.size(10.dp)
                                        )

                                        if (chat.unreadCount > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFF00FFCC), CircleShape)
                                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = chat.unreadCount.toString(),
                                                    color = Color(0xFF060312),
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Black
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
    }
}

// =========================================================================
// HUB 2: CAMERA (Snapchat-inspired AR Camera & Generative Wireframe Viewport)
// =========================================================================

@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    lensFacing: Int = CameraSelector.LENS_FACING_BACK
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }

    LaunchedEffect(lensFacing) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val cameraSelector = CameraSelector.Builder()
                    .requireLensFacing(lensFacing)
                    .build()
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview
                )
            } catch (ex: Exception) {
                Log.e("CameraPreview", "Camera initialization failed", ex)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraHubLayout(
    activeLens: CameraLens,
    lenses: List<CameraLens>,
    onLensSelected: (Int) -> Unit,
    flashActive: Boolean,
    onToggleFlash: () -> Unit,
    gridActive: Boolean,
    onToggleGrid: () -> Unit,
    timerCountdownSec: Int,
    onCycleTimer: () -> Unit,
    lensFrontSide: Boolean,
    onToggleLensDirection: () -> Unit,
    onCaptureShutter: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("camera_hub_root")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(2.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                .background(Color.Black)
        ) {
            val permissionState = rememberPermissionState(Manifest.permission.CAMERA)

            if (permissionState.status.isGranted) {
                CameraPreview(
                    modifier = Modifier.fillMaxSize(),
                    lensFacing = if (lensFrontSide) CameraSelector.LENS_FACING_FRONT else CameraSelector.LENS_FACING_BACK
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF0C0B14).copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(Color.White.copy(alpha = 0.03f), CircleShape)
                                .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PhotoCamera,
                                contentDescription = "Camera Permission Required",
                                tint = Color(0xFF22D3EE),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "AR VIEWPORT ACTIVE",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "To overlay high-fidelity holographic projection vectors onto your environment, user media access is required.",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { permissionState.launchPermissionRequest() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent
                            ),
                            contentPadding = PaddingValues(),
                            modifier = Modifier
                                .height(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = 1.dp,
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color(0xFF22D3EE), Color(0xFF9333EA))
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .background(Color.White.copy(alpha = 0.04f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "GRANT MEDIA ACCESS",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ChevronRight,
                                        contentDescription = null,
                                        tint = Color(0xFF22D3EE),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val infiniteTransition = rememberInfiniteTransition(label = "scanning")

            val rotationDegrees by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(25000, easing = LinearEasing)
                ),
                label = "rotation"
            )

            val radarScalePulse by infiniteTransition.animateFloat(
                initialValue = 0.82f,
                targetValue = 1.12f,
                animationSpec = infiniteRepeatable(
                    animation = tween(4000, easing = FastOutLinearInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "radarPulse"
            )

            val gridSweepY by infiniteTransition.animateFloat(
                initialValue = -0.1f,
                targetValue = 1.1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(6000, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "gridSweep"
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height

                when (activeLens.id) {
                    "lens_prism" -> {
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF1E0E35), Color(0xFFFF2D76).copy(alpha = 0.35f), Color(0xFFFFFF00).copy(alpha = 0.15f), Color(0xFF03010B)),
                                start = Offset(0f, 0f),
                                end = Offset(canvasWidth, canvasHeight)
                            )
                        )
                        rotate(rotationDegrees) {
                            val pathPrism = Path().apply {
                                moveTo(canvasWidth * 0.5f, canvasHeight * 0.25f)
                                lineTo(canvasWidth * 0.75f, canvasHeight * 0.65f)
                                lineTo(canvasWidth * 0.25f, canvasHeight * 0.65f)
                                close()
                            }
                            drawPath(
                                path = pathPrism,
                                color = Color.White.copy(alpha = 0.08f),
                                style = Stroke(width = 3f)
                            )
                            drawPath(
                                path = pathPrism,
                                color = Color(0xFFFF2D76).copy(alpha = 0.15f)
                            )
                        }
                    }
                    "lens_cyber" -> {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF00302E), Color(0xFF07191E), Color(0xFF01050A)),
                                center = Offset(canvasWidth * 0.5f, canvasHeight * 0.5f),
                                radius = canvasWidth
                            )
                        )
                        drawLine(
                            color = Color(0xFF00FFCC).copy(alpha = 0.6f),
                            start = Offset(0f, canvasHeight * gridSweepY),
                            end = Offset(canvasWidth, canvasHeight * gridSweepY),
                            strokeWidth = 4f
                        )
                        val columns = 12
                        val rows = 16
                        val colSpacing = canvasWidth / columns
                        val rowSpacing = canvasHeight / rows
                        for (i in 1..columns) {
                            for (j in 1..rows) {
                                val factorVal = sin((i * 0.5f + j * 0.3f) + (rotationDegrees * 0.02f)) * 4f
                                drawCircle(
                                    color = Color(0xFF00FFCC).copy(alpha = 0.22f),
                                    radius = 2f,
                                    center = Offset(i * colSpacing + factorVal, j * rowSpacing + factorVal)
                                )
                            }
                        }
                    }
                    "lens_sunset" -> {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFF9900).copy(alpha = 0.4f), Color(0xFFFF0D70).copy(alpha = 0.2f), Color(0xFF0E0412)),
                                center = Offset(canvasWidth * 0.5f, canvasHeight * 0.4f),
                                radius = canvasWidth * 0.85f
                            )
                        )
                        val circlesList = listOf(
                            Offset(0.2f, 0.3f) to 25f, Offset(0.8f, 0.25f) to 40f, Offset(0.35f, 0.72f) to 55f,
                            Offset(0.7f, 0.68f) to 30f, Offset(0.5f, 0.5f) to 15f
                        )
                        circlesList.forEach { (offsetPercent, sizeVal) ->
                            val dynamicSineOffset = sin(rotationDegrees * 0.05f) * 12f
                            drawCircle(
                                color = Color(0xFFFF5E00).copy(alpha = 0.12f),
                                radius = sizeVal + dynamicSineOffset,
                                center = Offset(canvasWidth * offsetPercent.x + dynamicSineOffset, canvasHeight * offsetPercent.y - dynamicSineOffset)
                            )
                        }
                    }
                    "lens_hud" -> {
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF021B27), Color(0xFF030C16)),
                                start = Offset(0f, 0f),
                                end = Offset(canvasWidth, canvasHeight)
                            )
                        )
                        drawCircle(
                            color = Color(0xFF00FFF0).copy(alpha = 0.15f),
                            radius = canvasWidth * 0.35f * radarScalePulse,
                            center = Offset(canvasWidth * 0.5f, canvasHeight * 0.5f),
                            style = Stroke(width = 2f)
                        )
                        drawCircle(
                            color = Color(0xFF00FFF0).copy(alpha = 0.07f),
                            radius = canvasWidth * 0.35f * radarScalePulse * 0.5f,
                            center = Offset(canvasWidth * 0.5f, canvasHeight * 0.5f),
                            style = Stroke(width = 1f)
                        )
                        drawCircle(
                            color = Color(0xFF00FFF0),
                            radius = 4f,
                            center = Offset(canvasWidth * 0.5f, canvasHeight * 0.5f)
                        )
                    }
                    "lens_pulse" -> {
                        drawRect(color = Color(0xFF050114))
                        val ringsCount = 6
                        val maxRad = canvasWidth * 0.5f * radarScalePulse
                        for (r in 1..ringsCount) {
                            val activeRad = (maxRad / ringsCount) * r
                            drawCircle(
                                color = Color(0xFF9000FF).copy(alpha = (1.0f - (r.toFloat() / ringsCount)) * 0.25f),
                                radius = activeRad,
                                center = Offset(canvasWidth * 0.5f, canvasHeight * 0.5f),
                                style = Stroke(width = 3f)
                            )
                        }
                    }
                }

                // 3D Gemstone Wireframe
                rotate(rotationDegrees) {
                    val pCenter = Offset(canvasWidth * 0.5f, canvasHeight * 0.5f)
                    val sizeG = canvasWidth * 0.18f

                    val pointsArr = Array(6) { i ->
                        val radian = Math.toRadians((i * 60).toDouble() + rotationDegrees)
                        Offset((pCenter.x + sizeG * cos(radian)).toFloat(), (pCenter.y + sizeG * sin(radian)).toFloat())
                    }
                    val pointsInner = Array(6) { i ->
                        val radian = Math.toRadians((i * 60).toDouble() + rotationDegrees)
                        Offset((pCenter.x + (sizeG * 0.55f) * cos(radian)).toFloat(), (pCenter.y + (sizeG * 0.55f) * sin(radian)).toFloat())
                    }

                    for (i in 0..5) {
                        val next = if (i == 5) 0 else i + 1
                        drawLine(
                            color = Color.White.copy(alpha = 0.5f),
                            start = pointsArr[i],
                            end = pointsArr[next],
                            strokeWidth = 2.5f
                        )
                    }

                    for (i in 0..5) {
                        val next = if (i == 5) 0 else i + 1
                        drawLine(
                            color = activeLens.color.copy(alpha = 0.7f),
                            start = pointsInner[i],
                            end = pointsInner[next],
                            strokeWidth = 1.5f
                        )
                    }

                    for (i in 0..5) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.35f),
                            start = pointsArr[i],
                            end = pointsInner[i],
                            strokeWidth = 2f
                        )
                        drawLine(
                            color = activeLens.accentColor.copy(alpha = 0.5f),
                            start = pointsInner[i],
                            end = pCenter,
                            strokeWidth = 1f
                        )
                    }
                }

                // Guide lines
                if (gridActive) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.2f),
                        start = Offset(0f, canvasHeight * 0.33f),
                        end = Offset(canvasWidth, canvasHeight * 0.33f),
                        strokeWidth = 1f
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.2f),
                        start = Offset(0f, canvasHeight * 0.66f),
                        end = Offset(canvasWidth, canvasHeight * 0.66f),
                        strokeWidth = 1f
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.2f),
                        start = Offset(canvasWidth * 0.33f, 0f),
                        end = Offset(canvasWidth * 0.33f, canvasHeight),
                        strokeWidth = 1f
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.2f),
                        start = Offset(canvasWidth * 0.66f, 0f),
                        end = Offset(canvasWidth * 0.66f, canvasHeight),
                        strokeWidth = 1f
                    )
                }
            }

            // Tech HUD labels
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopStart)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color.Red, RoundedCornerShape(3.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "LIVE",
                            color = Color.White,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "8K CINEMATIC LENS • 300 FPS",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = .5.sp
                    )
                }

                Text(
                    text = "ACTIVE LENS: ${activeLens.name.uppercase()}",
                    color = activeLens.color,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "SCAN_LATENCY <1MS | P2P_ROTATE_KEY_ON",
                    color = Color.White.copy(alpha = 0.45f),
                    fontSize = 7.sp,
                    letterSpacing = .5.sp
                )
            }

            Text(
                text = if (lensFrontSide) "FRONT FACING" else "REAR LENS",
                color = Color.White.copy(alpha = 0.45f),
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )

            // Viewfinder side actions
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp)
                    .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(30.dp))
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconButton(
                    onClick = onToggleFlash,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("flash_toggle_btn")
                ) {
                    Icon(
                        imageVector = if (flashActive) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                        contentDescription = "Flash toggle",
                        tint = if (flashActive) Color(0xFFFFFF00) else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onToggleGrid,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("grid_toggle_btn")
                ) {
                    Icon(
                        imageVector = if (gridActive) Icons.Filled.Grid3x3 else Icons.Filled.Grid4x4,
                        contentDescription = "Grid toggle",
                        tint = if (gridActive) Color(0xFF00FFCC) else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onCycleTimer,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("timer_cycle_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.AccessTime,
                            contentDescription = "Timer toggle",
                            tint = if (timerCountdownSec > 0) Color(0xFFFF2D76) else Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        if (timerCountdownSec > 0) {
                            Text(
                                text = "${timerCountdownSec}s",
                                color = Color.White,
                                fontSize = 7.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(top = 1.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onToggleLensDirection,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("direction_toggle_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.FlipCameraAndroid,
                        contentDescription = "Camera Flip toggle",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = activeLens.description.uppercase(),
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = .5.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Swipe/tap below horizontal carousel to rotate refractive hologram matrices",
                        color = Color.White.copy(alpha = 0.45f),
                        fontSize = 7.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Carousel of Lens selectors
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "HOLOGRAPHIC FILTER LENSES",
                color = Color.White.copy(alpha = 0.4f),
                fontSize = 8.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 40.dp)
            ) {
                items(lenses.size) { index ->
                    val lensItem = lenses[index]
                    val isSelected = lensItem.id == activeLens.id

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { onLensSelected(index) }
                            .testTag("lens_select_$index")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) {
                                        Brush.sweepGradient(listOf(lensItem.color, lensItem.accentColor, lensItem.color))
                                    } else {
                                        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.1f), Color.White.copy(alpha = 0.02f)))
                                    }
                                )
                                .padding(2.dp)
                                .background(Color(0xFF03010B), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(lensItem.color.copy(alpha = if (isSelected) 1.0f else 0.4f), CircleShape)
                                    .border(
                                        1.dp,
                                        lensItem.accentColor.copy(alpha = if (isSelected) 1.0f else 0.3f),
                                        CircleShape
                                    )
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = lensItem.name,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.45f),
                            fontSize = 9.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Center primary GM capture physical button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .clickable { onCaptureShutter() }
                    .testTag("camera_shutter_shutter"),
                contentAlignment = Alignment.Center
            ) {
                val infiniteTransition = rememberInfiniteTransition(label = "shutter_aura")
                val spinDegree by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(12000, easing = LinearEasing)
                    ),
                    label = "spinDegree"
                )
                val pulseScale by infiniteTransition.animateFloat(
                    initialValue = 1.0f,
                    targetValue = 1.08f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1800, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "pulseScale"
                )

                // Outer gemstone glowing aura
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .scale(pulseScale)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF22D3EE).copy(alpha = 0.25f),
                                    Color(0xFF9333EA).copy(alpha = 0.15f),
                                    Color.Transparent
                                )
                            ),
                            CircleShape
                        )
                )

                // 3D Cut Faceted Gemstone Canvas
                Canvas(
                    modifier = Modifier
                        .size(68.dp)
                        .scale(pulseScale)
                ) {
                    val w = size.width
                    val h = size.height
                    val cx = w / 2f
                    val cy = h / 2f
                    val outerRadius = w * 0.48f
                    val innerRadius = w * 0.28f

                    // Cut facet background path
                    val bgPath = Path().apply {
                        for (i in 0..5) {
                            val angleRad = Math.toRadians((i * 60.0) + spinDegree)
                            val px = cx + outerRadius * cos(angleRad).toFloat()
                            val py = cy + outerRadius * sin(angleRad).toFloat()
                            if (i == 0) moveTo(px, py) else lineTo(px, py)
                        }
                        close()
                    }
                    drawPath(
                        path = bgPath,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF22D3EE).copy(alpha = 0.45f),
                                Color(0xFF9333EA).copy(alpha = 0.45f)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(w, h)
                        )
                    )

                    val outerPoints = Array(6) { i ->
                        val angleRad = Math.toRadians((i * 60.0) + spinDegree)
                        Offset(
                            cx + outerRadius * cos(angleRad).toFloat(),
                            cy + outerRadius * sin(angleRad).toFloat()
                        )
                    }

                    val innerPoints = Array(6) { i ->
                        val angleRad = Math.toRadians((i * 60.0) + spinDegree)
                        Offset(
                            cx + innerRadius * cos(angleRad).toFloat(),
                            cy + innerRadius * sin(angleRad).toFloat()
                        )
                    }

                    // Outer Hexagon Ridge lines
                    for (i in 0..5) {
                        val next = if (i == 5) 0 else i + 1
                        drawLine(
                            color = Color.White.copy(alpha = 0.85f),
                            start = outerPoints[i],
                            end = outerPoints[next],
                            strokeWidth = 2.5f
                        )
                    }

                    // Inner Hexagon Table lines
                    for (i in 0..5) {
                        val next = if (i == 5) 0 else i + 1
                        drawLine(
                            color = Color.White.copy(alpha = 0.5f),
                            start = innerPoints[i],
                            end = innerPoints[next],
                            strokeWidth = 1.5f
                        )
                    }

                    // Radiating crown and pavilion facet junctions
                    for (i in 0..5) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.6f),
                            start = outerPoints[i],
                            end = innerPoints[i],
                            strokeWidth = 2.0f
                        )
                        drawLine(
                            color = Color.White.copy(alpha = 0.35f),
                            start = innerPoints[i],
                            end = Offset(cx, cy),
                            strokeWidth = 1.0f
                        )
                    }
                }

                // Shutter text layer
                Text(
                    text = "GM",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.scale(pulseScale)
                )
            }
        }
    }
}

// =========================================================================
// HUB 3: DISCOVERY FEED (Instagram Inspired Feed & Glass visual Tiles)
// =========================================================================

@Composable
fun DiscoveryHubLayout(
    feedItems: List<FeedItem>,
    onLikePost: (FeedItem) -> Unit,
    onOpenComments: (FeedItem) -> Unit,
    onOpenShare: (FeedItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("discovery_hub_root")
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        val filterTags = listOf("Algorithm", "Iridescence", "Encrypted", "Trending", "HUD Lenses", "Motion")
        var selectedTagIndex by remember { mutableStateOf(0) }

        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(filterTags.size) { idx ->
                val tag = filterTags[idx]
                val isSelected = idx == selectedTagIndex
                Box(
                    modifier = Modifier
                        .background(
                            if (isSelected) Color(0xFFFF2D76).copy(alpha = 0.18f) else Color.White.copy(alpha = 0.04f),
                            RoundedCornerShape(12.dp)
                        )
                        .border(
                            1.dp,
                            if (isSelected) Color(0xFFFF2D76).copy(alpha = 0.5f) else Color.White.copy(alpha = 0.12f),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { selectedTagIndex = idx }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = tag,
                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            val tagFilterWord = filterTags[selectedTagIndex].lowercase()
            val filteredFeed = if (selectedTagIndex == 0) {
                feedItems
            } else {
                feedItems.filter { item ->
                    item.tags.any { it.contains(tagFilterWord) || tagFilterWord.contains(it) } ||
                            (tagFilterWord == "encrypted" && item.visualType == "hud") ||
                            (tagFilterWord == "iridescence" && item.visualType == "prism")
                }
            }

            if (filteredFeed.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 60.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Explore,
                            contentDescription = "Empty secure feed logo",
                            tint = Color.White.copy(alpha = 0.15f),
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No visual refraction cards under this algorithmic tier",
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(filteredFeed, key = { it.id }) { post ->
                    DiscoveryFeedCard(
                        post = post,
                        onLike = { onLikePost(post) },
                        onCommentClick = { onOpenComments(post) },
                        onShareClick = { onOpenShare(post) }
                    )
                }
            }
        }
    }
}

@Composable
fun DiscoveryFeedCard(
    post: FeedItem,
    onLike: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit
) {
    GlassBox(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("feed_card_${post.id}"),
        cornerRadius = 24.dp,
        borderAlpha = 0.12f,
        backgroundAlpha = 0.06f
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(post.authorAvatar.copy(alpha = 0.2f), CircleShape)
                        .border(1.dp, post.authorAvatar.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = post.author.replace("@", "").take(1).uppercase(),
                        color = post.authorAvatar,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = post.author,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = post.timestamp,
                        color = Color.White.copy(alpha = 0.4f),
                        fontSize = 8.sp
                    )
                }

                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Verify digital watermarked post",
                    tint = Color(0xFF0DF28D).copy(alpha = 0.4f),
                    modifier = Modifier.size(12.dp)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .padding(horizontal = 14.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                    .background(Color.Black)
            ) {
                val infiniteTransition = rememberInfiniteTransition(label = "refractCard")
                val spinDegree by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(tween(22000, easing = LinearEasing)),
                    label = "cardSpin"
                )
                val pulseScale by infiniteTransition.animateFloat(
                    initialValue = 0.85f,
                    targetValue = 1.05f,
                    animationSpec = infiniteRepeatable(tween(3500, easing = FastOutLinearInEasing), RepeatMode.Reverse),
                    label = "cardPulse"
                )

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    when (post.visualType) {
                        "prism" -> {
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFF2C0B18), Color(0xFF0F0B24)),
                                    start = Offset(0f, 0f),
                                    end = Offset(w, h)
                                )
                            )
                            rotate(spinDegree) {
                                for (i in 0..3) {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(Color(0xFFFF2D76).copy(alpha = 0.12f), Color(0xFF00FFCC).copy(alpha = 0.08f), Color.Transparent),
                                            center = Offset(w * 0.5f + (i * 30), h * 0.5f),
                                            radius = w * 0.25f
                                        )
                                    )
                                }
                                val pentagonPath = Path().apply {
                                    moveTo(w * 0.5f, h * 0.3f)
                                    lineTo(w * 0.7f, h * 0.45f)
                                    lineTo(w * 0.65f, h * 0.7f)
                                    lineTo(w * 0.35f, h * 0.7f)
                                    lineTo(w * 0.3f, h * 0.45f)
                                    close()
                                }
                                drawPath(
                                    path = pentagonPath,
                                    color = Color.White.copy(alpha = 0.05f)
                                )
                                drawPath(
                                    path = pentagonPath,
                                    color = Color(0xFFFF2D76).copy(alpha = 0.3f),
                                    style = Stroke(width = 2.5f)
                                )
                            }
                        }
                        "cyber" -> {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color(0xFF03141F), Color(0xFF010609))
                                )
                            )
                            val curvePoints = 8
                            val spacingX = w / curvePoints
                            val wavePath = Path()
                            wavePath.moveTo(0f, h * 0.5f)
                            for (i in 0..curvePoints) {
                                val dx = i * spacingX
                                val dy = h * 0.5f + sin((i * 1.2f) + (spinDegree * 0.04f)) * 40f
                                if (i == 0) wavePath.moveTo(dx, dy) else wavePath.lineTo(dx, dy)
                            }
                            drawPath(
                                path = wavePath,
                                color = Color(0xFF00FFCC).copy(alpha = 0.45f),
                                style = Stroke(width = 3.5f)
                            )
                        }
                        "sunset" -> {
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFFFF5E00).copy(alpha = 0.25f), Color(0xFF1E040D)),
                                    center = Offset(w * 0.5f, h * 0.5f),
                                    radius = w
                                )
                            )
                            drawCircle(
                                color = Color(0xFFFF0D70).copy(alpha = 0.4f),
                                radius = w * 0.22f * pulseScale,
                                style = Stroke(width = 5f)
                            )
                        }
                        "hud" -> {
                            drawRect(color = Color(0xFF04060C))
                            drawLine(
                                color = Color(0xFF00FFF0).copy(alpha = 0.25f),
                                start = Offset(w * 0.5f, 20f),
                                end = Offset(w * 0.5f, h - 20f),
                                strokeWidth = 1.5f
                            )
                            drawLine(
                                color = Color(0xFF00FFF0).copy(alpha = 0.25f),
                                start = Offset(20f, h * 0.5f),
                                end = Offset(w - 20f, h * 0.5f),
                                strokeWidth = 1.5f
                            )
                            drawCircle(
                                color = Color(0xFF00FFF0).copy(alpha = 0.4f),
                                radius = w * 0.18f,
                                style = Stroke(width = 2f)
                            )
                        }
                        else -> {
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(Color(0xFF13092C), Color(0xFF06030F))
                                )
                            )
                            drawCircle(
                                color = Color(0xFF9000FF).copy(alpha = 0.35f),
                                radius = w * 0.25f * pulseScale,
                                style = Stroke(width = 2f)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Cinematic video preview",
                        tint = Color.White,
                        modifier = Modifier.size(10.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = post.views,
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "${post.visualType.uppercase()} LENS EFFECT",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = post.description,
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    post.tags.forEach { tag ->
                        Text(
                            text = "#$tag",
                            color = Color(0xFF00FFCC),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onLike,
                    modifier = Modifier.testTag("post_like_btn")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like button action",
                            tint = if (post.isLiked) Color(0xFFFF2D76) else Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = post.initialLikes.toString(),
                            color = if (post.isLiked) Color(0xFFFF2D76) else Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(
                    onClick = onCommentClick,
                    modifier = Modifier.testTag("post_comment_btn")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.ChatBubbleOutline,
                            contentDescription = "Comments action button",
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = post.comments.size.toString(),
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(
                    onClick = onShareClick,
                    modifier = Modifier.testTag("post_share_btn")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Decentralized share",
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "SHARE",
                            color = Color.White.copy(alpha = 0.45f),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// FLOATING OVERLAY: Encrypted Chat Direct Messaging
// =========================================================================

@Composable
fun ChatDetailsOverlay(
    chat: ChatItem,
    onClose: () -> Unit,
    onSendMessage: (String) -> Unit
) {
    var rawText by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("chat_details_root"),
        color = Color(0xFF03010B) 
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("chat_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back back arrow",
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(2.dp))

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(chat.avatarColor.copy(alpha = 0.2f), CircleShape)
                        .border(1.dp, chat.avatarColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = chat.name.take(1),
                        color = chat.avatarColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = chat.name,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        if (chat.isOnline) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(Color(0xFF0DF28D), CircleShape)
                            )
                        }
                    }
                    Text(
                        text = "SHA-256 ROTARY TUNNEL",
                        color = Color(0xFF00FFCC),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = .5.sp
                    )
                }

                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "E2E Secure Key Lock",
                    tint = Color(0xFF0DF28D),
                    modifier = Modifier
                        .size(24.dp)
                        .padding(end = 6.dp)
                )
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0A2B1D).copy(alpha = 0.6f))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "E2E secure tag",
                        tint = Color(0xFF0DF28D),
                        modifier = Modifier.size(10.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "All keys rotated. Checksum SHA-256: 9F8D...CBA2",
                        color = Color(0xFF0DF28D),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(chat.currentMessages) { message ->
                        val isMe = message.isMe
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                            ) {
                                if (!isMe) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .background(chat.avatarColor.copy(alpha = 0.2f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = chat.name.take(1),
                                            color = chat.avatarColor,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                }

                                GlassBox(
                                    modifier = Modifier.widthIn(max = 280.dp),
                                    cornerRadius = 14.dp,
                                    borderAlpha = if (isMe) 0.25f else 0.12f,
                                    backgroundAlpha = if (isMe) 0.14f else 0.05f
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = message.text,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = message.time,
                                            color = Color.White.copy(alpha = 0.35f),
                                            fontSize = 8.sp,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            GlassBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .padding(14.dp),
                cornerRadius = 18.dp,
                borderAlpha = 0.15f,
                backgroundAlpha = 0.08f
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (rawText.isEmpty()) {
                            Text(
                                text = "Tunnel private message...",
                                color = Color.White.copy(alpha = 0.35f),
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            )
                        }
                        BasicTextField(
                            value = rawText,
                            onValueChange = { rawText = it },
                            textStyle = TextStyle(
                                color = Color.White,
                                fontSize = 13.sp
                            ),
                            singleLine = false,
                            maxLines = 4,
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Default
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp)
                                .testTag("chat_input_textfield")
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = {
                            val msg = rawText.trim()
                            if (msg.isNotEmpty()) {
                                onSendMessage(msg)
                                rawText = ""
                                keyboardController?.hide()
                            }
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("chat_send_message_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send message",
                            tint = Color(0xFF00FFCC)
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// FLOATING OVERLAY: Discovery Post Comments Drawer
// =========================================================================

@Composable
fun CommentsOverlay(
    feedItem: FeedItem,
    onClose: () -> Unit,
    onPostComment: (String) -> Unit
) {
    var textInput by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("comments_overlay_root"),
        color = Color(0xFF05030E).copy(alpha = 0.98f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("comments_close_btn")
                ) {
                    Icon(imageVector = Icons.Filled.Close, contentDescription = "Close feedback window", tint = Color.White)
                }

                Text(
                    text = "FEEDBACK CHANNELS",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.width(48.dp)) 
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.02f))
                    .padding(16.dp)
            ) {
                Text(
                    text = "Post by " + feedItem.author,
                    color = feedItem.authorAvatar,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = feedItem.description,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 10.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (feedItem.comments.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = "Empty feedback logo",
                                tint = Color.White.copy(alpha = 0.15f),
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Be the first to leave a feedback mesh note!",
                                color = Color.White.copy(alpha = 0.4f),
                                fontSize = 11.sp
                            )
                        }
                    }
                } else {
                    items(feedItem.comments) { comment ->
                        GlassBox(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 14.dp,
                            borderAlpha = 0.1f,
                            backgroundAlpha = 0.04f
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .background(Color(0xFF00FFCC).copy(alpha = 0.2f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "A",
                                        color = Color(0xFF00FFCC),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "@anonymous_refraction",
                                        color = Color.White.copy(alpha = 0.45f),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = comment,
                                        color = Color.White,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            GlassBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .padding(14.dp),
                cornerRadius = 18.dp,
                borderAlpha = 0.15f,
                backgroundAlpha = 0.08f
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (textInput.isEmpty()) {
                            Text(
                                text = "Construct feedback note...",
                                color = Color.White.copy(alpha = 0.35f),
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            )
                        }
                        BasicTextField(
                            value = textInput,
                            onValueChange = { textInput = it },
                            textStyle = TextStyle(
                                color = Color.White,
                                fontSize = 13.sp
                            ),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp)
                                .testTag("comment_input_textfield")
                        )
                    }

                    IconButton(
                        onClick = {
                            val textTrimmed = textInput.trim()
                            if (textTrimmed.isNotEmpty()) {
                                onPostComment(textTrimmed)
                                textInput = ""
                                keyboardController?.hide()
                            }
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("comment_submit_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddComment,
                            contentDescription = "Submit comment",
                            tint = Color(0xFFFF2D76)
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// FLOATING OVERLAY: Share Post Bottom Sheet Simulator
// =========================================================================

@Composable
fun ShareSheetOverlay(
    post: FeedItem,
    contacts: List<ChatItem>,
    onClose: () -> Unit,
    onShareToContact: (ChatItem) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .testTag("share_sheet_root"),
        color = Color.Black.copy(alpha = 0.45f)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onClose() }
            )

            GlassBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                cornerRadius = 24.dp,
                borderAlpha = 0.25f,
                backgroundAlpha = 0.16f
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "FORWARD REFRACTION MESH",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )

                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("share_close_btn")
                        ) {
                            Icon(imageVector = Icons.Filled.Close, contentDescription = "Close sheet", tint = Color.White.copy(alpha = 0.6f))
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Encrypted forwarding with zero log residue metadata.",
                        color = Color.White.copy(alpha = 0.45f),
                        fontSize = 9.sp
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "SELECT SECURE CHANNEL Target",
                        color = Color(0xFF00FFCC),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = .5.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(contacts) { contact ->
                            GlassBox(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onShareToContact(contact) }
                                    .testTag("share_to_contact_${contact.id}"),
                                cornerRadius = 14.dp,
                                borderAlpha = 0.12f,
                                backgroundAlpha = 0.05f
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .background(contact.avatarColor.copy(alpha = 0.2f), CircleShape)
                                            .border(1.dp, contact.avatarColor.copy(alpha = 0.4f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = contact.name.take(1),
                                            color = contact.avatarColor,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = contact.name,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Verified cryptographic target ID",
                                            color = Color.White.copy(alpha = 0.45f),
                                            fontSize = 8.sp
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = "Forward now",
                                        tint = Color(0xFF00FFCC),
                                        modifier = Modifier.size(16.dp)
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
