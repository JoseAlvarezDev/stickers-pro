package com.josealvarezdev.stickerspro

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.request.ImageRequest
import com.josealvarezdev.stickerspro.ui.theme.*
import kotlin.math.sin

class MainActivity : ComponentActivity() {

    private val stickerPackResult = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            Toast.makeText(this, "¡Pack añadido a WhatsApp! ✨", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        installSplashScreen()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            var isDarkMode by remember { mutableStateOf(false) }
            
            StickersPROTheme(darkTheme = isDarkMode) {
                MainContainer(
                    isDarkMode = isDarkMode,
                    onDarkModeChange = { isDarkMode = it },
                    onAddClick = { pack -> onAddToWhatsAppClicked(pack) }
                )
            }
        }
    }

    private fun onAddToWhatsAppClicked(stickerPack: StickerPackInfo) {
        val intent = Intent().apply {
            action = "com.whatsapp.intent.action.ENABLE_STICKER_PACK"
            putExtra("sticker_pack_id", stickerPack.identifier)
            putExtra("sticker_pack_authority", "${packageName}.stickercontentprovider")
            putExtra("sticker_pack_name", stickerPack.name)
        }
        
        try {
            stickerPackResult.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "WhatsApp no instalado ❌", Toast.LENGTH_LONG).show()
        }
    }
}

@Composable
fun MainContainer(
    isDarkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    onAddClick: (StickerPackInfo) -> Unit
) {
    var currentTab by remember { mutableIntStateOf(0) }
    var selectedPack by remember { mutableStateOf<StickerPackInfo?>(null) }
    val packs = remember { loadStickerPacks() }

    Box(modifier = Modifier.fillMaxSize()) {
        // Animated gradient background
        AnimatedGradientBackground(isDarkMode)
        
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                GlassmorphicBottomNav(
                    selectedTab = currentTab,
                    onTabSelected = { currentTab = it },
                    isDarkMode = isDarkMode
                )
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding).fillMaxSize()) {
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = {
                        (slideInHorizontally { width -> width } + fadeIn()).togetherWith(
                            slideOutHorizontally { width -> -width } + fadeOut()
                        )
                    },
                    label = "tabChange"
                ) { tab ->
                    when (tab) {
                        0 -> ModernStickersListScreen(packs, onPackClick = { selectedPack = it }, onAddClick = onAddClick)
                        1 -> ModernSettingsScreen(isDarkMode, onDarkModeChange)
                    }
                }
            }
        }

        // Detail Screen Overlay
        AnimatedVisibility(
            visible = selectedPack != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            selectedPack?.let { pack ->
                ModernPackDetailScreen(
                    pack = pack,
                    onBack = { selectedPack = null },
                    onAddClick = { onAddClick(it) },
                    isDarkMode = isDarkMode
                )
            }
        }
    }
}

@Composable
fun AnimatedGradientBackground(isDarkMode: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "gradient")
    val offsetX by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "offsetX"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (isDarkMode) {
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1A1A2E),
                            Color(0xFF16213E),
                            Color(0xFF0F3460)
                        )
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFAFAFC),
                            Color(0xFFF0F0F5),
                            Color(0xFFE8E8F0)
                        )
                    )
                }
            )
    )
}

@Composable
fun GlassmorphicBottomNav(selectedTab: Int, onTabSelected: (Int) -> Unit, isDarkMode: Boolean) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .height(72.dp),
        shape = RoundedCornerShape(36.dp),
        color = if (isDarkMode) Color(0x40FFFFFF) else Color(0x80FFFFFF),
        tonalElevation = 0.dp,
        shadowElevation = 20.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val items = listOf(
                "Explorar" to Icons.Rounded.Explore,
                "Ajustes" to Icons.Rounded.Settings
            )
            
            items.forEachIndexed { index, (label, icon) ->
                val isSelected = selectedTab == index
                val scale by animateFloatAsState(if (isSelected) 1.0f else 0.85f, label = "scale")
                
                Surface(
                    onClick = { onTabSelected(index) },
                    modifier = Modifier
                        .weight(1f)
                        .padding(4.dp)
                        .scale(scale),
                    shape = RoundedCornerShape(28.dp),
                    color = if (isSelected) {
                        if (isDarkMode) PurplePrimary.copy(alpha = 0.3f) else PurplePrimary.copy(alpha = 0.15f)
                    } else Color.Transparent
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (isSelected) PurplePrimary else Color.Gray,
                            modifier = Modifier.size(24.dp)
                        )
                        
                        AnimatedVisibility(visible = isSelected) {
                            Text(
                                text = label,
                                color = PurplePrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ModernStickersListScreen(packs: List<StickerPackInfo>, onPackClick: (StickerPackInfo) -> Unit, onAddClick: (StickerPackInfo) -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        SpectacularHeader()
        
        LazyColumn(
            contentPadding = PaddingValues(top = 16.dp, bottom = 120.dp, start = 20.dp, end = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            itemsIndexed(packs) { index, pack ->
                val delay = index * 50
                var isVisible by remember { mutableStateOf(false) }
                
                LaunchedEffect(Unit) {
                    kotlinx.coroutines.delay(delay.toLong())
                    isVisible = true
                }
                
                AnimatedVisibility(
                    visible = isVisible,
                    enter = slideInVertically(initialOffsetY = { 100 }) + fadeIn()
                ) {
                    GlassmorphicStickerCard(
                        pack = pack,
                        onClick = { onPackClick(pack) },
                        onAddClick = { onAddClick(pack) }
                    )
                }
            }
        }
    }
}

@Composable
fun SpectacularHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
    ) {
        // Gradient background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            PurplePrimary,
                            PinkAccent,
                            OrangeAccent
                        )
                    )
                )
        )
        
        // Floating particles effect
        FloatingParticles()
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            // Animated icon
            val infiniteTransition = rememberInfiniteTransition(label = "icon")
            val rotation by infiniteTransition.animateFloat(
                initialValue = -5f,
                targetValue = 5f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2000, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "rotation"
            )
            
            Icon(
                imageVector = Icons.Rounded.EmojiEmotions,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier
                    .size(56.dp)
                    .scale(1f + sin(rotation) * 0.1f)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                "Stickers PRO",
                color = Color.White,
                fontSize = 42.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1.5).sp
            )
            
            Text(
                "Colección Premium de Stickers Animados",
                color = Color.White.copy(alpha = 0.95f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun FloatingParticles() {
    Box(modifier = Modifier.fillMaxSize()) {
        repeat(8) { index ->
            val infiniteTransition = rememberInfiniteTransition(label = "particle$index")
            val offsetY by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = -100f,
                animationSpec = infiniteRepeatable(
                    animation = tween((3000 + index * 500), easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "offsetY$index"
            )
            
            val alpha by infiniteTransition.animateFloat(
                initialValue = 0.3f,
                targetValue = 0f,
                animationSpec = infiniteRepeatable(
                    animation = tween((3000 + index * 500), easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "alpha$index"
            )
            
            Box(
                modifier = Modifier
                    .offset(
                        x = (index * 45).dp,
                        y = offsetY.dp + 200.dp
                    )
                    .size((8 + index * 2).dp)
                    .background(Color.White.copy(alpha = alpha), CircleShape)
            )
        }
    }
}

@Composable
fun GlassmorphicStickerCard(pack: StickerPackInfo, onClick: () -> Unit, onAddClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = Color(0x30FFFFFF),
        tonalElevation = 0.dp,
        shadowElevation = 8.dp
    ) {
        Box {
            // Gradient overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                PurplePrimary.copy(alpha = 0.05f),
                                CyanPrimary.copy(alpha = 0.05f)
                            )
                        )
                    )
            )
            
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Icon with gradient border
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(PurplePrimary, CyanPrimary)
                                ),
                                CircleShape
                            )
                            .padding(3.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            AsyncImage(
                                model = "file:///android_asset/stickers/${pack.identifier}/${pack.trayImageFile}",
                                contentDescription = null,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            pack.name,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Gif,
                                contentDescription = null,
                                tint = PurplePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "${pack.stickerCount} Stickers",
                                color = PurplePrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                    
                    // Gradient add button
                    Surface(
                        onClick = onAddClick,
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        color = Color.Transparent
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(PurplePrimary, PinkAccent)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.Add,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // Sticker preview grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (i in 0 until minOf(pack.stickerCount, 4)) {
                        val imageFile = NativeLib.getStickerImageFile(pack.identifier, i.toLong())
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0x20FFFFFF),
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp)
                                .aspectRatio(1f)
                        ) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data("file:///android_asset/stickers/${pack.identifier}/$imageFile")
                                    .decoderFactory(GifDecoder.Factory())
                                    .build(),
                                contentDescription = null,
                                modifier = Modifier.padding(8.dp),
                                contentScale = ContentScale.Fit
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ModernPackDetailScreen(pack: StickerPackInfo, onBack: () -> Unit, onAddClick: (StickerPackInfo) -> Unit, isDarkMode: Boolean) {
    BackHandler { onBack() }
    
    Box(modifier = Modifier.fillMaxSize()) {
        // Background with blur effect
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isDarkMode) Color(0xE0000000) else Color(0xE0FFFFFF)
                )
        )
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Header with gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    PurplePrimary,
                                    PinkAccent,
                                    OrangeAccent
                                )
                            )
                        )
                )
                
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Icon with animated shadow
                    val infiniteTransition = rememberInfiniteTransition(label = "shadow")
                    val shadowSize by infiniteTransition.animateFloat(
                        initialValue = 8f,
                        targetValue = 16f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1500, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "shadowSize"
                    )
                    
                    Surface(
                        shape = RoundedCornerShape(32.dp),
                        color = Color.White,
                        modifier = Modifier
                            .size(140.dp)
                            .shadow(shadowSize.dp, RoundedCornerShape(32.dp))
                    ) {
                        AsyncImage(
                            model = "file:///android_asset/stickers/${pack.identifier}/${pack.trayImageFile}",
                            contentDescription = null,
                            modifier = Modifier.padding(28.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    Text(
                        pack.name,
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black
                    )
                    
                    Text(
                        "Por ${pack.publisher}",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                // Back button
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .padding(16.dp)
                        .background(Color(0x40000000), CircleShape)
                ) {
                    Icon(
                        Icons.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }
            
            // Content
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = if (isDarkMode) CardDark else CardLight
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Stickers en este pack",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = PurplePrimary.copy(alpha = 0.1f)
                        ) {
                            Text(
                                "${pack.stickerCount} stickers",
                                color = PurplePrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items((0 until pack.stickerCount).toList()) { index ->
                            val imageFile = NativeLib.getStickerImageFile(pack.identifier, index.toLong())
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = if (isDarkMode) Color(0x20FFFFFF) else Color(0x10000000),
                                modifier = Modifier.aspectRatio(1f)
                            ) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data("file:///android_asset/stickers/${pack.identifier}/$imageFile")
                                        .decoderFactory(GifDecoder.Factory())
                                        .build(),
                                    contentDescription = null,
                                    modifier = Modifier.padding(12.dp),
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Gradient button
                    Surface(
                        onClick = { onAddClick(pack) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp),
                        shape = RoundedCornerShape(32.dp),
                        color = Color.Transparent
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(PurplePrimary, PinkAccent)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "AÑADIR A WHATSAPP",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    color = Color.White,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ModernSettingsScreen(isDarkMode: Boolean, onDarkModeChange: (Boolean) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .statusBarsPadding()
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            "Ajustes",
            fontSize = 36.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        
        // Dark mode setting
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = if (isDarkMode) Color(0x20FFFFFF) else Color(0x10000000)
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(PurplePrimary, CyanPrimary)
                            ),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (isDarkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Modo Oscuro",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        "Cambia el tema de la app",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Switch(
                    checked = isDarkMode,
                    onCheckedChange = { onDarkModeChange(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = PurplePrimary
                    )
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // About card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = Color.Transparent
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                PurplePrimary.copy(alpha = 0.15f),
                                PinkAccent.copy(alpha = 0.15f)
                            )
                        )
                    )
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Stars,
                            contentDescription = null,
                            tint = PurplePrimary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Stickers PRO v2.0",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = PurplePrimary
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        "Aplicación premium con motor nativo en Rust para la mejor calidad de stickers animados. Diseño moderno con Jetpack Compose y Material 3.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun loadStickerPacks(): List<StickerPackInfo> {
    val packCount = NativeLib.getStickerPackCount()
    val packs = mutableListOf<StickerPackInfo>()
    for (i in 0 until packCount) {
        val identifier = NativeLib.getStickerPackIdentifier(i) ?: continue
        val name = NativeLib.getStickerPackName(identifier) ?: ""
        val publisher = NativeLib.getStickerPackPublisher(identifier) ?: ""
        val trayImage = NativeLib.getStickerPackTrayImage(identifier) ?: ""
        val stickerCount = NativeLib.getStickerCount(identifier)
        packs.add(StickerPackInfo(identifier, name, publisher, trayImage, stickerCount.toInt()))
    }
    return packs
}

data class StickerPackInfo(
    val identifier: String,
    val name: String,
    val publisher: String,
    val trayImageFile: String,
    val stickerCount: Int
)
