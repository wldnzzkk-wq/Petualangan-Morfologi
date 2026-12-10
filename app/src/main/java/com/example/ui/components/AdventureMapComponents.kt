package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Help
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameUiState
import com.example.model.NodeStatus
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LockedNodeBorder
import com.example.ui.theme.LockedNodeFill
import com.example.ui.theme.MeadowLight
import com.example.ui.theme.MeadowMid
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDeep
import com.example.ui.theme.MintGreenSoft
import com.example.ui.theme.PastelPurple
import com.example.ui.theme.PastelPurpleDeep
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueSoft
import com.example.ui.theme.SoftPink
import com.example.ui.theme.SoftPinkDeep
import com.example.ui.theme.SunnyYellow
import com.example.ui.theme.SunnyYellowDeep
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrailBorder
import com.example.ui.theme.TrailFill
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Multi-biome continuous winding adventure map supporting dynamic challenge counts (1..N)
 * and crowned by a custom illustrated Kastel Morfologi summit.
 */
@Composable
fun AdventureMapCanvas(
    uiState: GameUiState,
    onNodeClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val density = LocalDensity.current

    val totalNodes = uiState.questions.size.coerceAtLeast(1)
    // Dynamic height scales cleanly for custom teacher packs (e.g. 3 questions or 15 questions)
    val mapHeightDp = (380 + totalNodes * 116).dp
    val castleYFraction = (130f / (380f + totalNodes * 116f)).coerceIn(0.05f, 0.24f)

    // Compute winding S-curve node coordinates from bottom (Node 1) upward toward Castle
    val nodeFractions = remember(totalNodes, castleYFraction) {
        val bottomY = 0.91f
        val topY = (castleYFraction + 0.11f).coerceAtMost(0.75f)
        val span = (bottomY - topY).coerceAtLeast(0.15f)
        List(totalNodes) { idx ->
            val progress = if (totalNodes == 1) 0.5f else idx.toFloat() / (totalNodes - 1).toFloat()
            val y = bottomY - progress * span
            val x = if (idx % 2 == 0) 0.29f else 0.71f
            Offset(x, y)
        }
    }

    val targetIndex = uiState.currentChallengeIndex.coerceIn(0, totalNodes)
    val targetFrac = if (targetIndex < totalNodes) {
        nodeFractions[targetIndex]
    } else {
        Offset(0.50f, castleYFraction + 0.05f)
    }

    val animatedCharX by animateFloatAsState(
        targetValue = targetFrac.x,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.75f),
        label = "charX"
    )
    val animatedCharY by animateFloatAsState(
        targetValue = targetFrac.y,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.75f),
        label = "charY"
    )

    val infiniteAnim = rememberInfiniteTransition(label = "mapAtmosphere")
    val waterShimmer by infiniteAnim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waterShimmer"
    )

    // Auto-scroll smoothly to keep active challenge node & explorer visible
    LaunchedEffect(uiState.currentChallengeIndex, uiState.currentScreen, totalNodes) {
        val totalPx = with(density) { mapHeightDp.toPx() }
        val targetY = targetFrac.y * totalPx
        val desiredScroll = (targetY - 400f).roundToInt().coerceIn(0, scrollState.maxValue.coerceAtLeast(1))
        scrollState.animateScrollTo(desiredScroll, tween(durationMillis = 650, easing = FastOutSlowInEasing))
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { mapHeightDp.toPx() }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(mapHeightDp)
        ) {
            // 1. Multi-biome Illustrated Scenery & Winding Trail
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Vibrant multi-biome full-color sky-to-emerald-valley gradient
                drawRect(
                    brush = Brush.verticalGradient(
                        0.0f to Color(0xFF38BDF8),
                        0.16f to SkyBlue,
                        0.32f to Color(0xFFFEF08A),
                        0.56f to MeadowLight,
                        1.0f to MeadowMid
                    )
                )

                // Soft decorative meadow grass bands for depth
                for (band in 0..5) {
                    val bandY = h * (0.36f + band * 0.11f)
                    drawOval(
                        color = if (band % 2 == 0) Color(0xFF22C55E).copy(alpha = 0.22f) else Color(0xFFBEF264).copy(alpha = 0.24f),
                        topLeft = Offset(if (band % 2 == 0) -w * 0.25f else w * 0.18f, bandY),
                        size = Size(w * 1.1f, h * 0.13f)
                    )
                }

                // Glowing golden sun in the upper-left sky
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(SunnyYellow, SunnyYellow.copy(alpha = 0.45f), Color.Transparent),
                        center = Offset(w * 0.14f, h * 0.045f),
                        radius = w * 0.19f
                    ),
                    radius = w * 0.19f,
                    center = Offset(w * 0.14f, h * 0.045f)
                )
                drawCircle(GoldAccent, radius = w * 0.065f, center = Offset(w * 0.14f, h * 0.045f))

                // Rainbow arc crowning Kastel Morfologi
                val rainbowCenter = Offset(w * 0.50f, h * (castleYFraction + 0.04f))
                val rainbowColors = listOf(SoftPink, SunnyYellow, MintGreen, SkyBlue, PastelPurple)
                rainbowColors.forEachIndexed { idx, col ->
                    val r = w * (0.40f - idx * 0.026f)
                    drawArc(
                        color = col.copy(alpha = 0.65f),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(rainbowCenter.x - r, rainbowCenter.y - r * 0.65f),
                        size = Size(r * 2f, r * 1.3f),
                        style = Stroke(width = 12f, cap = StrokeCap.Round)
                    )
                }

                // Layered emerald & lavender hills behind Castle
                drawOval(
                    color = Color(0xFF34D399).copy(alpha = 0.72f),
                    topLeft = Offset(-w * 0.15f, h * (castleYFraction + 0.01f)),
                    size = Size(w * 0.85f, h * 0.14f)
                )
                drawOval(
                    color = Color(0xFF22C55E).copy(alpha = 0.52f),
                    topLeft = Offset(w * 0.28f, h * (castleYFraction + 0.02f)),
                    size = Size(w * 0.85f, h * 0.14f)
                )

                // Fluffy clouds
                drawFluffyCloud(Offset(w * 0.17f, h * 0.048f), w * 0.19f)
                drawFluffyCloud(Offset(w * 0.84f, h * 0.055f), w * 0.21f)

                // Sparkling Vivid Turquoise River crossing at 52% height
                val riverY = h * 0.52f
                val riverPath = Path().apply {
                    moveTo(0f, riverY - 24f)
                    cubicTo(w * 0.32f, riverY - 48f, w * 0.65f, riverY + 18f, w, riverY - 10f)
                    lineTo(w, riverY + 46f)
                    cubicTo(w * 0.65f, riverY + 74f, w * 0.32f, riverY + 8f, 0f, riverY + 34f)
                    close()
                }
                drawPath(riverPath, Color(0xFF0EA5E9).copy(alpha = 0.92f))
                drawPath(
                    riverPath,
                    Color(0xFFBAE6FD).copy(alpha = 0.55f),
                    style = Stroke(width = 6f, cap = StrokeCap.Round)
                )

                // River lily pads
                drawCircle(Color(0xFF22C55E), radius = 14f, center = Offset(w * 0.16f, riverY + 6f))
                drawCircle(SoftPink, radius = 5.5f, center = Offset(w * 0.16f, riverY + 4f))
                drawCircle(Color(0xFF22C55E), radius = 13f, center = Offset(w * 0.84f, riverY + 18f))
                drawCircle(SunnyYellow, radius = 5f, center = Offset(w * 0.84f, riverY + 16f))

                // Animated water shimmer ripples
                for (i in 0..4) {
                    val rx = ((waterShimmer + i * 0.22f) % 1f) * w
                    val ry = riverY + sin((rx / w * 6.28f).toDouble()).toFloat() * 14f + 8f
                    drawLine(
                        color = PureWhite.copy(alpha = 0.78f),
                        start = Offset(rx, ry),
                        end = Offset(rx + 30f, ry),
                        strokeWidth = 4.5f,
                        cap = StrokeCap.Round
                    )
                }

                // Winding Full-Color Golden Adventure Path
                val pathPoints = nodeFractions.map { Offset(it.x * w, it.y * h) } +
                    listOf(Offset(0.50f * w, (castleYFraction + 0.05f) * h))

                val trailPath = Path().apply {
                    moveTo(pathPoints.first().x, pathPoints.first().y)
                    for (i in 0 until pathPoints.lastIndex) {
                        val curr = pathPoints[i]
                        val next = pathPoints[i + 1]
                        val midY = (curr.y + next.y) / 2f
                        cubicTo(curr.x, midY, next.x, midY, next.x, next.y)
                    }
                }

                // Deep emerald-earth shadow under road
                drawPath(
                    path = trailPath,
                    color = Color(0x3314532D),
                    style = Stroke(width = 62f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                // Warm amber-orange road border
                drawPath(
                    path = trailPath,
                    color = TrailBorder,
                    style = Stroke(width = 50f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                // Golden sandy trail surface
                drawPath(
                    path = trailPath,
                    color = TrailFill,
                    style = Stroke(width = 38f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                // Cheerful dashed center stepping stones
                drawPath(
                    path = trailPath,
                    color = Color(0xFFF59E0B).copy(alpha = 0.55f),
                    style = Stroke(
                        width = 6f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 18f), 0f)
                    )
                )

                // Detailed wooden bridge with posts over river
                drawWoodenBridge(Offset(w * 0.50f, riverY + 12f), w * 0.22f)

                // Rich full-color foliage, sakura blossom trees, cottages, mushrooms & butterflies
                for (row in 0 until totalNodes) {
                    val y = nodeFractions[row].y * h
                    val treeOnRight = row % 2 == 0
                    val tx = if (treeOnRight) w * 0.87f else w * 0.13f
                    if (row % 3 == 2) {
                        drawSakuraTree(Offset(tx, y), 27f)
                    } else {
                        drawCartoonTree(Offset(tx, y), if (row % 3 == 0) 29f else 24f)
                    }

                    if (row % 2 == 1) {
                        drawMushroomCluster(Offset(if (treeOnRight) w * 0.80f else w * 0.20f, y + 36f))
                    }
                    if (row % 3 == 0) {
                        drawLittleCottage(Offset(if (treeOnRight) w * 0.84f else w * 0.16f, y + 66f), 40f)
                    }
                    drawCuteFlower(
                        center = Offset(w * (0.44f + (row % 3) * 0.06f), y + 26f),
                        petalColor = listOf(SoftPinkDeep, GoldAccent, PastelPurpleDeep)[row % 3]
                    )
                    if (row % 2 == 0) {
                        val bx = w * (if (treeOnRight) 0.15f else 0.85f)
                        drawButterfly(
                            center = Offset(bx, y - 24f),
                            wingColor = listOf(SoftPink, SkyBlue, SunnyYellow)[row % 3]
                        )
                    }
                }

                drawSteppingRocks(Offset(w * 0.83f, h * 0.69f))
                drawSteppingRocks(Offset(w * 0.17f, h * 0.36f))

                // Illustrated Kastel Morfologi towers right above the summit node
                drawCartoonCastle(Offset(w * 0.50f, h * castleYFraction), w * 0.38f)
            }

            // 2. Kastel Morfologi Banner Ribbon
            KastelMorfologiBanner(
                isUnlocked = uiState.completedCount >= totalNodes,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
            )

            // 3. Dynamic Challenge Nodes (1..N)
            uiState.questions.forEachIndexed { index, question ->
                val frac = nodeFractions[index]
                val status = uiState.nodeStatus(index)
                val xDp = with(density) { (frac.x * widthPx).toDp() }
                val yDp = with(density) { (frac.y * heightPx).toDp() }

                ChallengeMapNode(
                    number = index + 1,
                    topic = question.topic,
                    status = status,
                    onClick = { if (status == NodeStatus.ACTIVE) onNodeClick(index) },
                    modifier = Modifier
                        .offset(x = xDp - 58.dp, y = yDp - 36.dp)
                        .testTag("challenge_node_${index + 1}")
                )
            }

            // 4. Single Animated Adventurer Character
            AdventurerCharacter(
                mood = uiState.characterMood,
                avatar = uiState.selectedAvatar,
                playerName = uiState.playerName,
                size = 76.dp,
                showNameBadge = true,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (animatedCharX * widthPx - with(density) { 38.dp.toPx() }).roundToInt(),
                            y = (animatedCharY * heightPx - with(density) { 102.dp.toPx() }).roundToInt()
                        )
                    }
                    .testTag("adventurer_character")
            )
        }
    }
}

@Composable
private fun KastelMorfologiBanner(
    isUnlocked: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(24.dp))
            .border(3.dp, PureWhite, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = PastelPurpleDeep
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.castle_name),
                style = MaterialTheme.typography.displaySmall.copy(
                    color = PureWhite,
                    fontSize = 20.sp
                )
            )
            Text(
                text = if (isUnlocked) "Gerbang Terbuka!" else "Tujuan Akhir Petualangan",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = SunnyYellow
                )
            )
        }
    }
}

@Composable
private fun ChallengeMapNode(
    number: Int,
    topic: String,
    status: NodeStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "nodePulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (status == NodeStatus.ACTIVE) 1.11f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val faceColor = when (status) {
        NodeStatus.COMPLETED -> MintGreen
        NodeStatus.ACTIVE -> SunnyYellow
        NodeStatus.LOCKED -> LockedNodeFill
    }
    val lipColor = when (status) {
        NodeStatus.COMPLETED -> MintGreenDeep
        NodeStatus.ACTIVE -> SunnyYellowDeep
        NodeStatus.LOCKED -> LockedNodeBorder
    }
    val borderColor = when (status) {
        NodeStatus.COMPLETED -> PureWhite
        NodeStatus.ACTIVE -> PastelPurpleDeep
        NodeStatus.LOCKED -> PureWhite
    }
    val iconColor = when (status) {
        NodeStatus.COMPLETED -> MintGreenDeep
        NodeStatus.ACTIVE -> PastelPurpleDeep
        NodeStatus.LOCKED -> PastelPurpleDeep
    }
    val nodeDesc = when (status) {
        NodeStatus.LOCKED -> "${stringResource(R.string.cd_node_locked)} $number"
        NodeStatus.ACTIVE -> "${stringResource(R.string.cd_node_active)} $number"
        NodeStatus.COMPLETED -> "${stringResource(R.string.cd_node_completed)} $number"
    }

    Column(
        modifier = modifier
            .width(116.dp)
            .semantics { contentDescription = nodeDesc },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(68.dp)
                .scale(pulseScale)
        ) {
            // Active halo glow
            if (status == NodeStatus.ACTIVE) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .background(PastelPurple.copy(alpha = 0.28f), CircleShape)
                )
            }

            // 3D Medallion bottom lip
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .offset(y = 4.dp)
                    .background(lipColor, CircleShape)
            )

            // 3D Medallion top face
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(faceColor)
                    .border(
                        width = if (status == NodeStatus.ACTIVE) 3.5.dp else 2.5.dp,
                        color = borderColor,
                        shape = CircleShape
                    )
                    .clickable(enabled = status == NodeStatus.ACTIVE, onClick = onClick)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = when (status) {
                            NodeStatus.LOCKED -> Icons.Rounded.Lock
                            NodeStatus.ACTIVE -> Icons.AutoMirrored.Rounded.Help
                            NodeStatus.COMPLETED -> Icons.Rounded.Check
                        },
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "$number",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = iconColor
                        )
                    )
                }
            }

            // Completed Star Crest
            if (status == NodeStatus.COMPLETED) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(22.dp)
                        .background(SunnyYellow, CircleShape)
                        .border(1.5.dp, PureWhite, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = SunnyYellowDeep,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = when (status) {
                NodeStatus.ACTIVE -> PastelPurpleDeep
                NodeStatus.COMPLETED -> MintGreenSoft
                NodeStatus.LOCKED -> SkyBlueSoft
            },
            shadowElevation = if (status == NodeStatus.ACTIVE) 4.dp else 2.dp
        ) {
            Text(
                text = topic,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (status == NodeStatus.ACTIVE) PureWhite else TextPrimary,
                    fontSize = 11.sp
                ),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCartoonCastle(
    center: Offset,
    width: Float
) {
    val left = center.x - width * 0.5f
    val top = center.y + 18f
    val bodyW = width * 0.72f
    val bodyH = width * 0.44f
    val bodyLeft = center.x - bodyW * 0.5f

    // Side towers
    drawRoundRect(
        color = Color(0xFFC4B5FD),
        topLeft = Offset(left, top + bodyH * 0.1f),
        size = Size(width * 0.22f, bodyH * 0.9f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = Color(0xFFC4B5FD),
        topLeft = Offset(left + width * 0.78f, top + bodyH * 0.1f),
        size = Size(width * 0.22f, bodyH * 0.9f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    // Main keep
    drawRoundRect(
        color = PastelPurple,
        topLeft = Offset(bodyLeft, top + bodyH * 0.25f),
        size = Size(bodyW, bodyH * 0.75f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    // Center tall spire
    drawRoundRect(
        color = PastelPurpleDeep,
        topLeft = Offset(center.x - width * 0.15f, top - bodyH * 0.12f),
        size = Size(width * 0.30f, bodyH * 0.65f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    // Cone Roofs
    val leftRoof = Path().apply {
        moveTo(left - 6f, top + bodyH * 0.12f)
        lineTo(left + width * 0.11f, top - bodyH * 0.22f)
        lineTo(left + width * 0.22f + 6f, top + bodyH * 0.12f)
        close()
    }
    val rightRoof = Path().apply {
        val rx = left + width * 0.78f
        moveTo(rx - 6f, top + bodyH * 0.12f)
        lineTo(rx + width * 0.11f, top - bodyH * 0.22f)
        lineTo(rx + width * 0.22f + 6f, top + bodyH * 0.12f)
        close()
    }
    val centerRoof = Path().apply {
        moveTo(center.x - width * 0.19f, top - bodyH * 0.10f)
        lineTo(center.x, top - bodyH * 0.52f)
        lineTo(center.x + width * 0.19f, top - bodyH * 0.10f)
        close()
    }
    drawPath(leftRoof, SunnyYellow)
    drawPath(rightRoof, SunnyYellow)
    drawPath(centerRoof, SoftPink)

    // Golden arched gate
    drawRoundRect(
        color = SunnyYellow,
        topLeft = Offset(center.x - width * 0.11f, top + bodyH * 0.55f),
        size = Size(width * 0.22f, bodyH * 0.45f),
        cornerRadius = CornerRadius(24f, 24f)
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFluffyCloud(
    center: Offset,
    width: Float
) {
    val h = width * 0.45f
    drawCircle(PureWhite.copy(alpha = 0.92f), radius = h * 0.55f, center = Offset(center.x - width * 0.22f, center.y))
    drawCircle(PureWhite.copy(alpha = 0.95f), radius = h * 0.72f, center = Offset(center.x, center.y - h * 0.14f))
    drawCircle(PureWhite.copy(alpha = 0.92f), radius = h * 0.50f, center = Offset(center.x + width * 0.24f, center.y + h * 0.04f))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCartoonTree(
    base: Offset,
    radius: Float
) {
    drawRoundRect(
        color = Color(0xFFA16207),
        topLeft = Offset(base.x - radius * 0.22f, base.y - radius * 0.3f),
        size = Size(radius * 0.44f, radius * 1.0f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawCircle(Color(0xFF4ADE80), radius = radius * 0.92f, center = Offset(base.x, base.y - radius * 0.85f))
    drawCircle(MintGreen, radius = radius * 0.70f, center = Offset(base.x - radius * 0.24f, base.y - radius * 1.0f))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawLittleCottage(
    center: Offset,
    sizePx: Float
) {
    drawRoundRect(
        color = SunnyYellow,
        topLeft = Offset(center.x - sizePx * 0.5f, center.y - sizePx * 0.3f),
        size = Size(sizePx, sizePx * 0.72f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    val roof = Path().apply {
        moveTo(center.x - sizePx * 0.62f, center.y - sizePx * 0.28f)
        lineTo(center.x, center.y - sizePx * 0.78f)
        lineTo(center.x + sizePx * 0.62f, center.y - sizePx * 0.28f)
        close()
    }
    drawPath(roof, SoftPink)
    drawRoundRect(
        color = PastelPurpleDeep,
        topLeft = Offset(center.x - sizePx * 0.14f, center.y + sizePx * 0.06f),
        size = Size(sizePx * 0.28f, sizePx * 0.36f),
        cornerRadius = CornerRadius(6f, 6f)
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawWoodenBridge(
    center: Offset,
    width: Float
) {
    drawRoundRect(
        color = Color(0xFF92400E),
        topLeft = Offset(center.x - width * 0.5f, center.y - 24f),
        size = Size(width, 48f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(
        color = Color(0xFFD97706),
        topLeft = Offset(center.x - width * 0.5f, center.y - 20f),
        size = Size(width, 40f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    for (i in -2..2) {
        val plankX = center.x + i * (width * 0.18f)
        drawLine(
            color = Color(0xFF78350F),
            start = Offset(plankX, center.y - 18f),
            end = Offset(plankX, center.y + 18f),
            strokeWidth = 3f
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSteppingRocks(center: Offset) {
    drawOval(Color(0xFFCBD5E1), Offset(center.x - 16f, center.y), Size(24f, 15f))
    drawOval(Color(0xFFE2E8F0), Offset(center.x + 6f, center.y + 8f), Size(18f, 12f))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMushroomCluster(center: Offset) {
    drawRoundRect(
        color = PureWhite,
        topLeft = Offset(center.x - 4f, center.y),
        size = Size(8f, 12f),
        cornerRadius = CornerRadius(3f, 3f)
    )
    drawArc(
        color = SoftPink,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(center.x - 12f, center.y - 8f),
        size = Size(24f, 18f)
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSakuraTree(
    base: Offset,
    radius: Float
) {
    drawRoundRect(
        color = Color(0xFF92400E),
        topLeft = Offset(base.x - radius * 0.20f, base.y - radius * 0.3f),
        size = Size(radius * 0.40f, radius * 1.0f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawCircle(SoftPink, radius = radius * 0.92f, center = Offset(base.x, base.y - radius * 0.85f))
    drawCircle(Color(0xFFFBCFE8), radius = radius * 0.66f, center = Offset(base.x - radius * 0.24f, base.y - radius * 1.02f))
    drawCircle(Color(0xFFF472B6), radius = 4f, center = Offset(base.x + radius * 0.28f, base.y - radius * 0.72f))
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawButterfly(
    center: Offset,
    wingColor: Color
) {
    drawOval(wingColor, topLeft = Offset(center.x - 11f, center.y - 7f), size = Size(10f, 12f))
    drawOval(wingColor, topLeft = Offset(center.x + 1f, center.y - 7f), size = Size(10f, 12f))
    drawRoundRect(
        color = PastelPurpleDeep,
        topLeft = Offset(center.x - 1.5f, center.y - 6f),
        size = Size(3f, 12f),
        cornerRadius = CornerRadius(2f, 2f)
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCuteFlower(
    center: Offset,
    petalColor: Color
) {
    val offset = 7f
    drawCircle(petalColor, radius = 5f, center = Offset(center.x - offset, center.y))
    drawCircle(petalColor, radius = 5f, center = Offset(center.x + offset, center.y))
    drawCircle(petalColor, radius = 5f, center = Offset(center.x, center.y - offset))
    drawCircle(petalColor, radius = 5f, center = Offset(center.x, center.y + offset))
    drawCircle(SunnyYellow, radius = 4f, center = center)
}
