package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.ActiveGameState
import com.example.game.DialogueState
import com.example.game.FloatingPopup
import com.example.game.GridPos
import com.example.game.Speaker
import com.example.game.TempleUiState
import com.example.game.TileType
import com.example.ui.components.CarvedStoneCard
import com.example.ui.components.ResourcePill
import com.example.ui.components.StoneButtonVariant
import com.example.ui.components.StoneGoldButton
import com.example.ui.components.TempleAtmosphereLayer
import com.example.ui.theme.AncientGold
import com.example.ui.theme.BrightAmberGold
import com.example.ui.theme.BronzeShadow
import com.example.ui.theme.MysticCyanBright
import com.example.ui.theme.MysticTealDeep
import com.example.ui.theme.MysticTurquoise
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.SandstoneMuted
import com.example.ui.theme.ShrineEmerald
import com.example.ui.theme.TempleObsidian
import com.example.ui.theme.TempleStoneBorder
import com.example.ui.theme.TempleStoneDark
import com.example.ui.theme.TempleStoneElevated
import com.example.ui.theme.TempleStoneMid
import com.example.ui.theme.TorchEmberOrange
import com.example.ui.theme.TorchFlameGold
import com.example.ui.theme.TrapCrimson
import com.example.ui.theme.TrapCrimsonDark
import com.example.util.formatPersianNumber
import com.example.util.toPersianDigits
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun GameScreen(
    uiState: TempleUiState,
    onTileTapped: (GridPos) -> Unit,
    onSwipeDirection: (Int, Int) -> Unit,
    onUseCompass: () -> Unit,
    onUseHourglass: () -> Unit,
    onUseMasterKey: () -> Unit,
    onOpenStore: () -> Unit,
    onOpenJournal: () -> Unit,
    onRestartLevel: () -> Unit,
    onBackToMenu: () -> Unit,
    onToggleMute: () -> Unit
) {
    val game = uiState.activeGame ?: return

    BackHandler(enabled = !uiState.isTransactionBusy) {
        onBackToMenu()
    }

    // Screen-shake spring animation on trap trigger / gate unlock
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(game.shakeCounter) {
        if (game.shakeCounter > 0) {
            val pattern = listOf(-14f, 14f, -10f, 10f, -5f, 5f, 0f)
            for (target in pattern) {
                shakeOffset.animateTo(target, tween(34))
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF1B1510),
                        TempleObsidian,
                        Color(0xFF120E0B)
                    )
                )
            )
    ) {
        TempleAtmosphereLayer(showLightShafts = true, moteCount = 16)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- TOP HUD ---
            GameTopHud(
                uiState = uiState,
                game = game,
                onBackToMenu = onBackToMenu,
                onRestartLevel = onRestartLevel,
                onOpenJournal = onOpenJournal,
                onToggleMute = onToggleMute
            )

            Spacer(modifier = Modifier.height(6.dp))

            // --- ACTIVE 5x5 / 6x6 CARVED STONE GRID ---
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 540.dp),
                contentAlignment = Alignment.Center
            ) {
                TemplePuzzleBoard(
                    game = game,
                    isBusy = uiState.isTransactionBusy,
                    onTileTapped = onTileTapped,
                    onSwipeDirection = onSwipeDirection
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // --- MAHNOUSH DIALOGUE CLUE BOX ---
            MahnoushDialogueCard(
                dialogue = game.dialogue,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // --- BACKPACK TOOLS & TEMPLE STORE BAR ---
            BackpackToolsBar(
                uiState = uiState,
                canUndo = game.moveHistory.isNotEmpty(),
                onUseCompass = onUseCompass,
                onUseHourglass = onUseHourglass,
                onUseMasterKey = onUseMasterKey,
                onOpenStore = onOpenStore,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
            )
        }
    }
}

@Composable
private fun GameTopHud(
    uiState: TempleUiState,
    game: ActiveGameState,
    onBackToMenu: () -> Unit,
    onRestartLevel: () -> Unit,
    onOpenJournal: () -> Unit,
    onToggleMute: () -> Unit
) {
    val lowTorch = game.currentTorches <= 4
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Row 1: Navigation, Chapter Header, Journal, Restart, and Top-Left Mute Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HudIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(id = R.string.cd_back_to_menu),
                    tint = AncientGold,
                    enabled = !uiState.isTransactionBusy,
                    onClick = onBackToMenu,
                    modifier = Modifier.testTag("hud_back_button")
                )
                Column {
                    Text(
                        text = game.level.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = ParchmentInk,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = game.level.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = SandstoneMuted
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box {
                    HudIconButton(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = stringResource(id = R.string.menu_explorer_journal),
                        tint = TorchFlameGold,
                        enabled = !uiState.isTransactionBusy,
                        onClick = onOpenJournal,
                        modifier = Modifier.testTag("hud_journal_button")
                    )
                    if (uiState.unclaimedAchievementsCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(TrapCrimson)
                                .border(1.dp, ParchmentInk, CircleShape)
                        )
                    }
                }
                HudIconButton(
                    icon = Icons.Filled.Refresh,
                    contentDescription = stringResource(id = R.string.cd_restart_level),
                    tint = SandstoneMuted,
                    enabled = !uiState.isTransactionBusy,
                    onClick = onRestartLevel,
                    modifier = Modifier.testTag("hud_restart_button")
                )
                AudioMuteButton(
                    isMuted = uiState.profile.soundMuted,
                    onClick = onToggleMute,
                    modifier = Modifier.testTag("hud_audio_toggle")
                )
            }
        }

        // Row 2: 3 Core Resource Counters (Torches, Coins, Mystic Gems)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ResourcePill(
                icon = Icons.Filled.LocalFireDepartment,
                valueText = "${game.currentTorches.toPersianDigits()}/${game.maxTorches.toPersianDigits()}",
                iconTint = if (lowTorch) TrapCrimson else TorchEmberOrange,
                borderColor = if (lowTorch) TrapCrimson else BrightAmberGold,
                badgeGlow = lowTorch,
                modifier = Modifier
                    .weight(1f)
                    .testTag("hud_torches_counter")
            )
            ResourcePill(
                icon = Icons.Filled.MonetizationOn,
                valueText = uiState.profile.coins.formatPersianNumber(),
                iconTint = TorchFlameGold,
                borderColor = AncientGold,
                modifier = Modifier
                    .weight(1f)
                    .testTag("hud_coins_counter")
            )
            ResourcePill(
                icon = Icons.Filled.Diamond,
                valueText = uiState.profile.gems.formatPersianNumber(),
                iconTint = MysticTurquoise,
                borderColor = MysticTurquoise,
                modifier = Modifier
                    .weight(1f)
                    .testTag("hud_gems_counter")
            )
        }
    }
}

@Composable
private fun HudIconButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(TempleStoneMid.copy(alpha = if (enabled) 0.92f else 0.55f))
            .border(1.dp, TempleStoneBorder, CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) tint else tint.copy(alpha = 0.45f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun TemplePuzzleBoard(
    game: ActiveGameState,
    isBusy: Boolean,
    onTileTapped: (GridPos) -> Unit,
    onSwipeDirection: (Int, Int) -> Unit
) {
    val level = game.level
    val pulseTransition = rememberInfiniteTransition(label = "board_pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tile_pulse"
    )
    val torchFlicker by pulseTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "torch_flicker"
    )

    var dragAccumX by remember { mutableFloatStateOf(0f) }
    var dragAccumY by remember { mutableFloatStateOf(0f) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        val boardSize = minOf(maxWidth, maxHeight).coerceAtMost(420.dp)
        val innerPadding = 8.dp
        val tileGap = 4.dp
        val contentSize = boardSize - innerPadding * 2
        val tileSize = (contentSize - tileGap * (level.cols - 1)) / level.cols
        val density = LocalDensity.current

        val animatedCol by animateFloatAsState(
            targetValue = game.hesamPos.col.toFloat(),
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            ),
            label = "hesam_col"
        )
        val animatedRow by animateFloatAsState(
            targetValue = game.hesamPos.row.toFloat(),
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            ),
            label = "hesam_row"
        )

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier
                    .size(boardSize)
                    .shadow(14.dp, RoundedCornerShape(22.dp))
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF282019),
                                Color(0xFF1A1410)
                            )
                        )
                    )
                    .border(
                        width = 2.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                AncientGold.copy(alpha = 0.85f),
                                BronzeShadow.copy(alpha = 0.55f),
                                MysticTealDeep.copy(alpha = 0.6f)
                            )
                        ),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .pointerInput(level.id, isBusy) {
                        if (isBusy) return@pointerInput
                        detectDragGestures(
                            onDragStart = {
                                dragAccumX = 0f
                                dragAccumY = 0f
                            },
                            onDragEnd = {
                                val threshold = 42f
                                if (abs(dragAccumX) > abs(dragAccumY) && abs(dragAccumX) > threshold) {
                                    val dCol = if (dragAccumX > 0) 1 else -1
                                    onSwipeDirection(0, dCol)
                                } else if (abs(dragAccumY) > threshold) {
                                    val dRow = if (dragAccumY > 0) 1 else -1
                                    onSwipeDirection(dRow, 0)
                                }
                                dragAccumX = 0f
                                dragAccumY = 0f
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragAccumX += dragAmount.x
                                dragAccumY += dragAmount.y
                            }
                        )
                    }
                    .padding(innerPadding)
            ) {
            // Grid Tiles Layer (Explicit coordinate placement so LTR/RTL never flips swipe/token math)
            for (r in 0 until level.rows) {
                for (c in 0 until level.cols) {
                    val pos = GridPos(r, c)
                    val tile = level.grid[r][c]
                    val isAdjacent = game.hesamPos.isAdjacentTo(pos) && tile != TileType.WALL
                    val isCompassHint = pos in game.compassPath
                    val isChestOpened = pos in game.openedChests
                    val isShrineUsed = pos in game.usedShrines
                    val isTrapRevealed = pos in game.revealedTraps
                    val isGateUnlocked = pos in game.unlockedGates

                    val xOffset = (tileSize + tileGap) * c
                    val yOffset = (tileSize + tileGap) * r

                    // Use absolute LTR coordinate box so columns match token & swipe seamlessly
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    with(density) { xOffset.roundToPx() },
                                    with(density) { yOffset.roundToPx() }
                                )
                            }
                            .size(tileSize)
                    ) {
                        StoneGridTile(
                            pos = pos,
                            tile = tile,
                            isAdjacent = isAdjacent,
                            isInteractive = isAdjacent && !isBusy,
                            isCompassHint = isCompassHint,
                            isChestOpened = isChestOpened,
                            isShrineUsed = isShrineUsed,
                            isTrapRevealed = isTrapRevealed,
                            isGateUnlocked = isGateUnlocked,
                            pulse = pulse,
                            onClick = { onTileTapped(pos) }
                        )
                    }
                }
            }

            // Hesam Explorer Token Layer with Flickering Torchlight Halo
            val hesamX = (tileSize + tileGap) * animatedCol
            val hesamY = (tileSize + tileGap) * animatedRow
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            with(density) { hesamX.roundToPx() },
                            with(density) { hesamY.roundToPx() }
                        )
                    }
                    .size(tileSize),
                contentAlignment = Alignment.Center
            ) {
                // Warm radial torch glow
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                TorchFlameGold.copy(alpha = 0.55f * torchFlicker),
                                TorchEmberOrange.copy(alpha = 0.22f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.minDimension * 0.85f * torchFlicker
                        )
                    )
                }

                // Hesam Portrait Token
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.8f)
                        .shadow(6.dp, CircleShape)
                        .clip(CircleShape)
                        .border(2.2.dp, TorchFlameGold, CircleShape)
                        .background(TempleObsidian)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_portrait_hesam_1797115284467),
                        contentDescription = stringResource(id = R.string.cd_hesam_portrait),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Miniature glowing torch flame indicator on Hesam's token
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(TempleObsidian)
                        .border(1.dp, BrightAmberGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalFireDepartment,
                        contentDescription = null,
                        tint = TorchFlameGold,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            // Floating Reward / Damage Popups Layer
            for (popup in game.floatingPopups) {
                FloatingTilePopup(
                    popup = popup,
                    tileSize = tileSize,
                    tileGap = tileGap
                )
            }
        }
        }
    }
}

@Composable
private fun StoneGridTile(
    pos: GridPos,
    tile: TileType,
    isAdjacent: Boolean,
    isInteractive: Boolean,
    isCompassHint: Boolean,
    isChestOpened: Boolean,
    isShrineUsed: Boolean,
    isTrapRevealed: Boolean,
    isGateUnlocked: Boolean,
    pulse: Float,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    val bgBrush = when (tile) {
        TileType.WALL -> Brush.verticalGradient(
            listOf(Color(0xFF3A2F26), Color(0xFF1F1813))
        )
        TileType.RELIC_ALTAR -> Brush.radialGradient(
            listOf(Color(0xFF5A4018), Color(0xFF281E14))
        )
        TileType.SHRINE -> if (!isShrineUsed) {
            Brush.radialGradient(listOf(Color(0xFF0E4D5E), Color(0xFF1A2224)))
        } else {
            Brush.verticalGradient(listOf(TempleStoneMid, TempleStoneDark))
        }
        TileType.RUNE_GATE -> if (!isGateUnlocked) {
            Brush.radialGradient(listOf(Color(0xFF134E5E), Color(0xFF1E1A17)))
        } else {
            Brush.verticalGradient(listOf(Color(0xFF2D251E), Color(0xFF1E1813)))
        }
        TileType.TRAP -> if (isTrapRevealed) {
            Brush.radialGradient(listOf(TrapCrimsonDark, Color(0xFF241614)))
        } else {
            Brush.verticalGradient(listOf(Color(0xFF2E261F), Color(0xFF211B16)))
        }
        else -> Brush.verticalGradient(
            listOf(Color(0xFF2D251F), Color(0xFF211B16))
        )
    }

    val borderColor = when {
        isCompassHint -> MysticTurquoise.copy(alpha = 0.95f)
        isAdjacent && tile == TileType.RUNE_GATE && !isGateUnlocked -> MysticCyanBright.copy(alpha = pulse)
        isAdjacent -> BrightAmberGold.copy(alpha = 0.45f + pulse * 0.55f)
        tile == TileType.RELIC_ALTAR -> AncientGold
        tile == TileType.WALL -> Color(0xFF4F4135)
        else -> TempleStoneBorder.copy(alpha = 0.55f)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(shape)
            .background(bgBrush)
            .border(
                width = if (isAdjacent || isCompassHint || tile == TileType.RELIC_ALTAR) 1.8.dp else 1.dp,
                color = borderColor,
                shape = shape
            )
            .clickable(enabled = isInteractive, onClick = onClick)
            .testTag("tile_${pos.row}_${pos.col}"),
        contentAlignment = Alignment.Center
    ) {
        // Subtle carved stone relief or pulse ring
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (tile == TileType.WALL) {
                // Carved basalt pillar X-relief
                val pad = size.minDimension * 0.2f
                drawRect(
                    color = Color(0xFF4D3E31).copy(alpha = 0.45f),
                    topLeft = Offset(pad, pad),
                    size = androidx.compose.ui.geometry.Size(
                        size.width - pad * 2,
                        size.height - pad * 2
                    ),
                    style = Stroke(width = 2f)
                )
            } else if (tile == TileType.TRAP && !isTrapRevealed) {
                // Subtle hairline crack hint for observant players (implicit patience philosophy!)
                val p = Path().apply {
                    moveTo(size.width * 0.28f, size.height * 0.35f)
                    lineTo(size.width * 0.52f, size.height * 0.55f)
                    lineTo(size.width * 0.68f, size.height * 0.42f)
                }
                drawPath(
                    path = p,
                    color = Color(0xFF120D0A).copy(alpha = 0.65f),
                    style = Stroke(width = 1.6f)
                )
            }

            if (isAdjacent) {
                drawCircle(
                    color = (if (tile == TileType.RUNE_GATE && !isGateUnlocked) MysticTurquoise else BrightAmberGold)
                        .copy(alpha = 0.25f * pulse),
                    radius = size.minDimension * (0.28f + 0.14f * pulse),
                    style = Stroke(width = 2.2f)
                )
            }
            if (isCompassHint) {
                drawCircle(
                    color = MysticTurquoise.copy(alpha = 0.28f),
                    radius = size.minDimension * 0.32f
                )
            }
        }

        // Tile Feature Iconography
        when (tile) {
            TileType.CHEST -> {
                Icon(
                    imageVector = Icons.Filled.Inventory2,
                    contentDescription = "صندوقچه گنج",
                    tint = if (isChestOpened) SandstoneMuted.copy(alpha = 0.35f) else TorchFlameGold,
                    modifier = Modifier.size(22.dp)
                )
            }

            TileType.SHRINE -> {
                Icon(
                    imageVector = Icons.Filled.WaterDrop,
                    contentDescription = "چشمه فیروزه‌ای",
                    tint = if (isShrineUsed) SandstoneMuted.copy(alpha = 0.3f) else MysticTurquoise,
                    modifier = Modifier.size(22.dp)
                )
            }

            TileType.TRAP -> {
                if (isTrapRevealed) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = "تله باستانی",
                        tint = TrapCrimson,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            TileType.RUNE_GATE -> {
                if (!isGateUnlocked) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "دروازه کتیبه‌ای قفل‌شده",
                        tint = MysticCyanBright,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = "دروازه بازشده",
                        tint = ShrineEmerald.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            TileType.RELIC_ALTAR -> {
                Icon(
                    imageVector = Icons.Filled.Diamond,
                    contentDescription = "محراب نشان باستانی",
                    tint = TorchFlameGold,
                    modifier = Modifier.size(26.dp)
                )
            }

            TileType.ENTRANCE -> {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = "ورودی",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            lineHeight = 16.sp
                        ),
                        color = SandstoneMuted.copy(alpha = 0.7f)
                    )
                }
            }

            else -> {
                if (isCompassHint) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = MysticCyanBright,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingTilePopup(
    popup: FloatingPopup,
    tileSize: androidx.compose.ui.unit.Dp,
    tileGap: androidx.compose.ui.unit.Dp
) {
    val riseOffset = remember { Animatable(0f) }
    val alphaAnim = remember { Animatable(1f) }
    val density = LocalDensity.current

    LaunchedEffect(popup.id) {
        riseOffset.animateTo(-44f, tween(1200, easing = FastOutSlowInEasing))
        alphaAnim.animateTo(0f, tween(250))
    }

    val xPos = (tileSize + tileGap) * popup.pos.col
    val yPos = (tileSize + tileGap) * popup.pos.row

    val badgeColor = when {
        popup.isDanger -> TrapCrimson
        popup.isTurquoise -> MysticTurquoise
        else -> TorchFlameGold
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        with(density) { xPos.roundToPx() - 12 },
                        with(density) { yPos.roundToPx() } + riseOffset.value.roundToInt()
                    )
                }
                .clip(RoundedCornerShape(50))
                .background(TempleObsidian.copy(alpha = 0.92f * alphaAnim.value))
                .border(1.dp, badgeColor.copy(alpha = alphaAnim.value), RoundedCornerShape(50))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = popup.text,
                style = MaterialTheme.typography.labelSmall,
                color = badgeColor.copy(alpha = alphaAnim.value),
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MahnoushDialogueCard(
    dialogue: DialogueState,
    modifier: Modifier = Modifier
) {
    val portraitRes = when (dialogue.speaker) {
        Speaker.MAHNOUSH -> R.drawable.img_portrait_mahnoush_1797115286192
        Speaker.GUARDIAN -> R.drawable.img_portrait_guardian_1797115284996
        Speaker.HESAM -> R.drawable.img_portrait_hesam_1797115284467
    }
    val portraitCdRes = when (dialogue.speaker) {
        Speaker.MAHNOUSH -> R.string.cd_mahnoush_portrait
        Speaker.GUARDIAN -> R.string.cd_guardian_portrait
        Speaker.HESAM -> R.string.cd_hesam_portrait
    }
    val speakerRole = when (dialogue.speaker) {
        Speaker.MAHNOUSH -> "همسفر باستان‌شناس"
        Speaker.GUARDIAN -> "پاسدار کهن معبد"
        Speaker.HESAM -> "کاوشگر"
    }
    val borderColor = when (dialogue.speaker) {
        Speaker.GUARDIAN -> MysticTurquoise.copy(alpha = 0.7f)
        else -> AncientGold.copy(alpha = 0.6f)
    }

    CarvedStoneCard(
        modifier = modifier,
        borderColor = borderColor,
        containerColor = TempleStoneMid.copy(alpha = 0.94f),
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(id = portraitRes),
                contentDescription = stringResource(id = portraitCdRes),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .border(1.8.dp, borderColor, CircleShape)
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = dialogue.speakerName,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (dialogue.speaker == Speaker.GUARDIAN) MysticCyanBright else TorchFlameGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• $speakerRole",
                        style = MaterialTheme.typography.labelSmall,
                        color = SandstoneMuted
                    )
                }
                Text(
                    text = dialogue.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = ParchmentInk,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BackpackToolsBar(
    uiState: TempleUiState,
    canUndo: Boolean,
    onUseCompass: () -> Unit,
    onUseHourglass: () -> Unit,
    onUseMasterKey: () -> Unit,
    onOpenStore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val toolsEnabled = !uiState.isTransactionBusy
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BackpackToolButton(
            icon = Icons.Filled.Explore,
            title = "قطب‌نما",
            costLabel = "${uiState.compassCostCoins.toPersianDigits()} سکه",
            iconTint = MysticTurquoise,
            enabled = toolsEnabled,
            onClick = onUseCompass,
            modifier = Modifier
                .weight(1f)
                .testTag("tool_compass_button")
        )
        BackpackToolButton(
            icon = Icons.Filled.HourglassBottom,
            title = "ساعت شنی",
            costLabel = "${uiState.hourglassCostCoins.toPersianDigits()} سکه",
            iconTint = BrightAmberGold,
            enabled = canUndo && toolsEnabled,
            onClick = onUseHourglass,
            modifier = Modifier
                .weight(1f)
                .testTag("tool_hourglass_button")
        )
        val keyLabel = if (uiState.profile.masterKeyCharges > 0) {
            "×${uiState.profile.masterKeyCharges.toPersianDigits()} رایگان"
        } else {
            "${uiState.masterKeyCostGems.toPersianDigits()} یاقوت"
        }
        BackpackToolButton(
            icon = Icons.Filled.Key,
            title = "شاه‌کلید",
            costLabel = keyLabel,
            iconTint = TorchFlameGold,
            enabled = toolsEnabled,
            onClick = onUseMasterKey,
            modifier = Modifier
                .weight(1f)
                .testTag("tool_master_key_button")
        )

        // Quick Temple Store CTA
        StoneGoldButton(
            onClick = onOpenStore,
            enabled = toolsEnabled,
            variant = StoneButtonVariant.Gold,
            cornerRadius = 14.dp,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            modifier = Modifier
                .width(76.dp)
                .testTag("game_store_button")
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Filled.Storefront,
                    contentDescription = stringResource(id = R.string.menu_temple_store),
                    tint = TempleObsidian,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "فروشگاه",
                    style = MaterialTheme.typography.labelSmall,
                    color = TempleObsidian,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun BackpackToolButton(
    icon: ImageVector,
    title: String,
    costLabel: String,
    iconTint: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    StoneGoldButton(
        onClick = onClick,
        enabled = enabled,
        variant = StoneButtonVariant.Stone,
        cornerRadius = 14.dp,
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
        modifier = modifier
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = ParchmentInk,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = costLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    lineHeight = 16.sp
                ),
                color = iconTint,
                maxLines = 1
            )
        }
    }
}
