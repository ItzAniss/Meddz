package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Dangerous
import androidx.compose.material.icons.outlined.LocalPharmacy
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.pow
import kotlin.math.sqrt

data class PharmacyLocation(
    val id: String,
    val name: String,
    val address: String,
    val phone: String,
    val distanceMeters: Int,
    val acceptsChifa: Boolean,
    val isOnDuty: Boolean,
    val rating: Double,
    val x: Float, // relative location on canvas (0.0 to 1.0)
    val y: Float  // relative location on canvas (0.0 to 1.0)
)

enum class MapFilter {
    ALL, CHIFA_ONLY, DUTY_ONLY
}

@Composable
fun PharmacyMapScreen(
    currentLanguage: AppLanguage,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Mock pharmacy list reflecting genuine landmark areas in Algiers (Algeria)
    val allPharmacies = remember {
        listOf(
            PharmacyLocation(
                id = "p1",
                name = "Pharmacie de la Grande Poste",
                address = "12 Avenue Pasteur, Centre d'Alger",
                phone = "021735502",
                distanceMeters = 150,
                acceptsChifa = true,
                isOnDuty = false,
                rating = 4.8,
                x = 0.35f,
                y = 0.42f
            ),
            PharmacyLocation(
                id = "p2",
                name = "Pharmacie de Garde Didouche Mourad",
                address = "84 Rue Didouche Mourad, Alger",
                phone = "021634021",
                distanceMeters = 450,
                acceptsChifa = true,
                isOnDuty = true,
                rating = 4.7,
                x = 0.58f,
                y = 0.28f
            ),
            PharmacyLocation(
                id = "p3",
                name = "Pharmacie Ibn Sina El Biar",
                address = "Place Kennedy, El Biar, Alger",
                phone = "021921345",
                distanceMeters = 1200,
                acceptsChifa = true,
                isOnDuty = false,
                rating = 4.5,
                x = 0.20f,
                y = 0.75f
            ),
            PharmacyLocation(
                id = "p4",
                name = "Pharmacie Saidal Bab El Oued",
                address = "Boulevard Colonel Lotfi, Bab El Oued",
                phone = "021285499",
                distanceMeters = 1800,
                acceptsChifa = true,
                isOnDuty = true,
                rating = 4.9,
                x = 0.45f,
                y = 0.85f
            ),
            PharmacyLocation(
                id = "p5",
                name = "Pharmacie El Chifa Hydra",
                address = "Sidi Yahia, Hydra, Alger",
                phone = "021603512",
                distanceMeters = 2500,
                acceptsChifa = true,
                isOnDuty = false,
                rating = 4.6,
                x = 0.80f,
                y = 0.60f
            ),
            PharmacyLocation(
                id = "p6",
                name = "Pharmacie Amirouche",
                address = "Boulevard Amirouche, Centre Alger",
                phone = "021743011",
                distanceMeters = 800,
                acceptsChifa = false,
                isOnDuty = false,
                rating = 4.2,
                x = 0.72f,
                y = 0.18f
            )
        )
    }

    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(MapFilter.ALL) }
    var selectedPharmacy by remember { mutableStateOf<PharmacyLocation?>(null) }

    // Map Pan state for rendering camera tracking (centering on selected pharmacy)
    val targetOffsetX = remember(selectedPharmacy) {
        if (selectedPharmacy != null) {
            0.5f - selectedPharmacy!!.x
        } else {
            0.0f
        }
    }
    val targetOffsetY = remember(selectedPharmacy) {
        if (selectedPharmacy != null) {
            0.5f - selectedPharmacy!!.y
        } else {
            0.0f
        }
    }

    val animatedOffsetX by animateFloatAsState(
        targetValue = targetOffsetX,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "CamX"
    )
    val animatedOffsetY by animateFloatAsState(
        targetValue = targetOffsetY,
        animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "CamY"
    )

    // Filter items based on criteria
    val filteredPharmacies = remember(searchQuery, activeFilter, allPharmacies) {
        allPharmacies.filter { ph ->
            val matchesQuery = ph.name.contains(searchQuery, ignoreCase = true) ||
                    ph.address.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (activeFilter) {
                MapFilter.ALL -> true
                MapFilter.CHIFA_ONLY -> ph.acceptsChifa
                MapFilter.DUTY_ONLY -> ph.isOnDuty
            }
            matchesQuery && matchesFilter
        }
    }

    // User location (fixed in center of map)
    val userLocationX = 0.5f
    val userLocationY = 0.5f

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // --- SEARCH BAR ---
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = BilingualText.get("search_pharmacy_hint", currentLanguage),
                    fontSize = 14.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear",
                            tint = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp)
                .testTag("pharmacy_search_input")
        )

        // --- FILTER CHIPS ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChipItem(
                label = BilingualText.get("filter_map_all", currentLanguage),
                selected = activeFilter == MapFilter.ALL,
                onClick = { activeFilter = MapFilter.ALL }
            )
            FilterChipItem(
                label = BilingualText.get("filter_map_chifa", currentLanguage),
                selected = activeFilter == MapFilter.CHIFA_ONLY,
                onClick = { activeFilter = MapFilter.CHIFA_ONLY }
            )
            FilterChipItem(
                label = BilingualText.get("filter_map_duty", currentLanguage),
                selected = activeFilter == MapFilter.DUTY_ONLY,
                onClick = { activeFilter = MapFilter.DUTY_ONLY }
            )
        }

        // --- BOX CONTAINING CANVAS INTERACTIVE MAP ---
        val isDark = isSystemInDarkTheme()
        val mapBgColor = if (isDark) Color(0xFF1E272C) else Color(0xFFF2F4F8)
        val roadColor = if (isDark) Color(0xFF2C3941) else Color(0xFFE6EBF2)
        val textMeasure = rememberTextMeasurer()

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.1f)
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(2.dp, MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(20.dp))
                .background(mapBgColor)
                .pointerInput(filteredPharmacies) {
                    detectTapGestures { offset ->
                        val cellW = size.width
                        val cellH = size.height

                        var closestPh: PharmacyLocation? = null
                        var limitPx = 32.dp.toPx()

                        filteredPharmacies.forEach { ph ->
                            val finalX = (ph.x + animatedOffsetX) * cellW
                            val finalY = (ph.y + animatedOffsetY) * cellH

                            val dist = sqrt((offset.x - finalX).pow(2) + (offset.y - finalY).pow(2))
                            if (dist < limitPx) {
                                limitPx = dist
                                closestPh = ph
                            }
                        }

                        if (closestPh != null) {
                            selectedPharmacy = closestPh
                        } else {
                            selectedPharmacy = null
                        }
                    }
                }
        ) {
            val infiniteTransition = rememberInfiniteTransition(label = "pulse")
            val pulseRadius by infiniteTransition.animateFloat(
                initialValue = 10f,
                targetValue = 60f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1500, easing = LinearOutSlowInEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "pulseRadius"
            )
            val pulseAlpha by infiniteTransition.animateFloat(
                initialValue = 0.8f,
                targetValue = 0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1500, easing = LinearOutSlowInEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "pulseAlpha"
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasW = size.width
                val canvasH = size.height

                // 1. Draw Roads
                drawRect(
                    color = roadColor,
                    topLeft = Offset(0f, canvasH * 0.4f),
                    size = Size(canvasW, 42.dp.toPx())
                )
                drawRect(
                    color = roadColor,
                    topLeft = Offset(0f, canvasH * 0.7f),
                    size = Size(canvasW, 30.dp.toPx())
                )
                drawRect(
                    color = roadColor,
                    topLeft = Offset(canvasW * 0.3f, 0f),
                    size = Size(36.dp.toPx(), canvasH)
                )
                drawRect(
                    color = roadColor,
                    topLeft = Offset(canvasW * 0.7f, 0f),
                    size = Size(34.dp.toPx(), canvasH)
                )
                drawLine(
                    color = roadColor,
                    start = Offset(0f, 0f),
                    end = Offset(canvasW, canvasH),
                    strokeWidth = 20.dp.toPx()
                )

                // 2. Draw street names using standard androidx.compose.ui.text.drawText API
                val labelStyle = TextStyle(
                    color = if (isDark) Color.White.copy(alpha = 0.25f) else Color.DarkGray.copy(alpha = 0.4f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )

                drawText(
                    textMeasurer = textMeasure,
                    text = "AVENUE PASTEUR",
                    topLeft = Offset(16.dp.toPx(), canvasH * 0.41f),
                    style = labelStyle
                )

                drawText(
                    textMeasurer = textMeasure,
                    text = "RUE DIDOUCHE MOURAD",
                    topLeft = Offset(canvasW * 0.32f, 20.dp.toPx()),
                    style = labelStyle
                )

                drawText(
                    textMeasurer = textMeasure,
                    text = "BD COLONEL LOTFI",
                    topLeft = Offset(canvasW * 0.12f, canvasH * 0.71f),
                    style = labelStyle
                )

                // 3. Draw GPS Pulsing Marker (User current location)
                val userX = (userLocationX + animatedOffsetX) * canvasW
                val userY = (userLocationY + animatedOffsetY) * canvasH

                drawCircle(
                    color = Color(0xFF007AFF).copy(alpha = pulseAlpha),
                    radius = pulseRadius.dp.toPx(),
                    center = Offset(userX, userY),
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = Color(0xFF007AFF),
                    radius = 8.dp.toPx(),
                    center = Offset(userX, userY)
                )
                drawCircle(
                    color = Color.White,
                    radius = 3.dp.toPx(),
                    center = Offset(userX, userY)
                )

                // 4. Draw Pharmacy Pins
                filteredPharmacies.forEach { ph ->
                    val pinX = (ph.x + animatedOffsetX) * canvasW
                    val pinY = (ph.y + animatedOffsetY) * canvasH

                    val isSelected = selectedPharmacy?.id == ph.id

                    if (isSelected) {
                        drawCircle(
                            color = Color(0xFFFFB300).copy(alpha = 0.3f),
                            radius = 28.dp.toPx(),
                            center = Offset(pinX, pinY)
                        )
                        drawCircle(
                            color = Color(0xFFFFB300).copy(alpha = 0.5f),
                            radius = 20.dp.toPx(),
                            center = Offset(pinX, pinY),
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }

                    val pinColor = when {
                        ph.isOnDuty -> Color(0xFFE53935)
                        ph.acceptsChifa -> Color(0xFF2E7D32)
                        else -> Color(0xFF757575)
                    }

                    // Simulated dropshadow circle under the white envelope pin
                    drawCircle(
                        color = Color.Black.copy(alpha = 0.15f),
                        radius = 18.dp.toPx(),
                        center = Offset(pinX, pinY + 2.dp.toPx())
                    )

                    // Outer Pin circle
                    drawCircle(
                        color = Color.White,
                        radius = 16.dp.toPx(),
                        center = Offset(pinX, pinY)
                    )
                    drawCircle(
                        color = pinColor,
                        radius = 13.dp.toPx(),
                        center = Offset(pinX, pinY)
                    )

                    // Draw a white cross in center
                    val barWidth = 3.dp.toPx()
                    val barLength = 14.dp.toPx()
                    drawRect(
                        color = Color.White,
                        topLeft = Offset(pinX - barLength / 2, pinY - barWidth / 2),
                        size = Size(barLength, barWidth)
                    )
                    drawRect(
                        color = Color.White,
                        topLeft = Offset(pinX - barWidth / 2, pinY - barLength / 2),
                        size = Size(barWidth, barLength)
                    )
                }
            }

            // Recenter Button
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f), CircleShape)
                    .clickable { selectedPharmacy = null }
                    .padding(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = "Recenter",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Small watermark overlay
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "Alger, DZ (Simulated GPS)",
                    color = Color.White,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // --- BOTTOM PANEL: ULTRA-SMOOTH PANEL SWITCHER USING CROSSFADE ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.9f)
        ) {
            Crossfade(targetState = selectedPharmacy, label = "BottomPanelTransition") { currentSelectedPh ->
                if (currentSelectedPh != null) {
                    val ph = currentSelectedPh
                    ElevatedCard(
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f, fill = false)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalPharmacy,
                                        contentDescription = null,
                                        tint = if (ph.isOnDuty) Color.Red else Color(0xFF2E7D32),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = ph.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                IconButton(
                                    onClick = { selectedPharmacy = null },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Close",
                                        tint = MaterialTheme.colorScheme.outline
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = Color(0xFFFFB300),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${ph.rating}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Navigation,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "${ph.distanceMeters}m",
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (ph.isOnDuty) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFFFDECEE))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = BilingualText.get("filter_map_duty", currentLanguage),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFFB71C1C)
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFFE5F8EE))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Ouvert (8h-21h)",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF047248)
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
                            )

                            Row(verticalAlignment = Alignment.Top, modifier = Modifier.fillMaxWidth()) {
                                Icon(
                                    imageVector = Icons.Default.Place,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = ph.address,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Icon(
                                    imageVector = Icons.Default.Phone,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = ph.phone,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (ph.acceptsChifa) Color(0xFFE5F8EE) else Color(0xFFFDECEE)
                                    )
                                    .border(
                                        0.5.dp,
                                        if (ph.acceptsChifa) Color(0xFF00A86B).copy(alpha = 0.3f) else Color(0xFFE57373).copy(alpha = 0.3f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (ph.acceptsChifa) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                        contentDescription = null,
                                        tint = if (ph.acceptsChifa) Color(0xFF047248) else Color(0xFFB71C1C),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (ph.acceptsChifa)
                                            BilingualText.get("accept_chifa", currentLanguage)
                                        else
                                            BilingualText.get("no_chifa", currentLanguage),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (ph.acceptsChifa) Color(0xFF047248) else Color(0xFFB71C1C)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                                            data = Uri.parse("tel:${ph.phone}")
                                        }
                                        context.startActivity(dialIntent)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(BilingualText.get("call", currentLanguage), fontSize = 12.sp)
                                }

                                Button(
                                    onClick = {
                                        val geoUri = "geo:36.7538,3.0588?q=${ph.name}"
                                        val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse(geoUri))
                                        mapIntent.setPackage("com.google.android.apps.maps")
                                        if (mapIntent.resolveActivity(context.packageManager) != null) {
                                            context.startActivity(mapIntent)
                                        } else {
                                            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=${ph.name}"))
                                            context.startActivity(webIntent)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1.3f)
                                ) {
                                    Icon(Icons.Default.Place, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(BilingualText.get("navigate", currentLanguage), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else {
                    if (filteredPharmacies.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                                Icon(
                                    imageVector = Icons.Default.SearchOff,
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                    tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = BilingualText.get("empty_search", currentLanguage),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(filteredPharmacies, key = { it.id }) { ph ->
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedPharmacy = ph }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (ph.isOnDuty) Color(0xFFFDECEE) else Color(0xFFE5F8EE)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.LocalPharmacy,
                                                contentDescription = null,
                                                tint = if (ph.isOnDuty) Color(0xFFB71C1C) else Color(0xFF2E7D32),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = ph.name,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontSize = 14.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            Text(
                                                text = ph.address,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.padding(top = 4.dp)
                                            ) {
                                                Text(
                                                    text = "${ph.distanceMeters}m",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = "•",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.outline
                                                )
                                                Text(
                                                    text = if (ph.acceptsChifa)
                                                        BilingualText.get("accept_chifa", currentLanguage)
                                                    else
                                                        BilingualText.get("no_chifa", currentLanguage),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (ph.acceptsChifa) Color(0xFF047248) else Color(0xFFB71C1C)
                                                )
                                            }
                                        }

                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = "Select",
                                            tint = MaterialTheme.colorScheme.outline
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

// Custom chips are styled globally on PharmacyApp.kt
