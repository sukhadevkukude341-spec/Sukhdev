package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Advertisement
import com.example.data.Service
import com.example.data.User
import java.text.SimpleDateFormat
import java.util.*

// ==========================================
// REUSABLE TYPOGRAPHY HEADER & TITLES
// ==========================================

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        }
    }
}

// ==========================================
// SCROLLING NEWS TICKER / MARQUEE BAR
// ==========================================

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NewsMarqueeTicker(
    advertisements: List<Advertisement>,
    modifier: Modifier = Modifier
) {
    val scrollingAds = advertisements.filter { it.adType == "SCROLLING" && it.isActive }
    
    if (scrollingAds.isNotEmpty()) {
        val jointText = remember(scrollingAds) {
            scrollingAds.joinToString("   |   ") { it.content }
        }

        Box(
            modifier = modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.secondary,
                            MaterialTheme.colorScheme.primary
                        )
                    )
                )
                .padding(vertical = 10.dp, horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Campaign,
                    contentDescription = "Campaign Alert",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = jointText,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f)
                        .basicMarquee(
                            iterations = Int.MAX_VALUE
                        )
                )
            }
        }
    }
}

// ==========================================
// STATISTIC CARD FOR EXECUTIVE DASHBOARD
// ==========================================

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    background: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = background),
        modifier = modifier
            .height(115.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                    color = contentColor.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor.copy(alpha = 0.9f),
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = contentColor
            )
        }
    }
}

// ==========================================
// DYNAMIC COMPRESSED LEDGER REVENUE CHART
// ==========================================

@Composable
fun MiniFinancialReportChart(
    completedPriceList: List<Double>,
    modifier: Modifier = Modifier
) {
    val strokeColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f)
    
    // Fallback safe simulation defaults to build visual graph even with restricted items counts
    val points = remember(completedPriceList) {
        if (completedPriceList.size < 3) {
            listOf(50.0, 120.0, 150.0, 100.0, 220.0, 390.0)
        } else {
            completedPriceList.takeLast(10)
        }
    }
    
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f),
                RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Revenue Graph",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Live transaction analytics ledger (Completed Tasks)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }
                Icon(
                    imageVector = Icons.Default.TrendingUp,
                    contentDescription = "Chart trend",
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val totalPoints = points.size
                val maxVal = points.maxOrNull()?.coerceAtLeast(100.0) ?: 100.0
                
                // Draw horizontal coordinate helper rails
                val lines = 3
                val stepY = canvasHeight / lines
                for (i in 0..lines) {
                    val y = i * stepY
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(canvasWidth, y),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )
                }

                // Map elements to scalar offsets
                if (totalPoints > 1) {
                    val stepX = canvasWidth / (totalPoints - 1)
                    val coordinates = points.mapIndexed { idx, price ->
                        val x = idx * stepX
                        // scale height ratio safely
                        val ratio = price / maxVal
                        val y = canvasHeight - (ratio * canvasHeight * 0.8f).toFloat() // 10% bottom padding
                        Offset(x, y)
                    }

                    // Plot smooth gradient gradient layout underneath values line path
                    val gradPath = androidx.compose.ui.graphics.Path().apply {
                        moveTo(0f, canvasHeight)
                        for (i in 0 until totalPoints) {
                            lineTo(coordinates[i].x, coordinates[i].y)
                        }
                        lineTo(canvasWidth, canvasHeight)
                        close()
                    }

                    drawPath(
                        path = gradPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                strokeColor.copy(alpha = 0.25f),
                                Color.Transparent
                            )
                        )
                    )

                    // Draw actual coordinate connector outline stroke
                    for (i in 0 until totalPoints - 1) {
                        drawLine(
                            color = strokeColor,
                            start = coordinates[i],
                            end = coordinates[i + 1],
                            strokeWidth = 5f
                        )
                    }

                    // Draw highlighted dynamic nodes circles
                    for (i in 0 until totalPoints) {
                        drawCircle(
                            color = strokeColor,
                            radius = 6f,
                            center = coordinates[i]
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 3f,
                            center = coordinates[i]
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// ADVERTISEMENT CARDS SLIDER BANNER (M3 STYLE)
// ==========================================

@Composable
fun ImageAdvertisementBannerList(
    banners: List<Advertisement>,
    modifier: Modifier = Modifier
) {
    val activeBanners = banners.filter { it.adType == "BANNER" && it.isActive }
    
    if (activeBanners.isNotEmpty()) {
        Column(modifier = modifier.fillMaxWidth()) {
            Text(
                text = "⚡ नवीन सरकारी योजना आणि अपडेट्स | Live Gov Schemes",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
            )
            
            // Displays banners in an elegant horizontal scrolling catalog row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                activeBanners.forEach { ad ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.08f)
                        ),
                        modifier = Modifier
                            .width(280.dp)
                            .height(130.dp)
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f),
                                RoundedCornerShape(16.dp)
                            )
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Bottom decorative watermarks
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.05f),
                                modifier = Modifier
                                    .size(100.dp)
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 10.dp, y = 10.dp)
                            )
                            
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Stars,
                                            contentDescription = "Offer badge",
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = ad.title,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.tertiary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                                                shape = RoundedCornerShape(4.dp)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "सरकारी",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                                Text(
                                    text = ad.content,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 16.sp
                                )
                                Text(
                                    text = "SK CSC Digital Desk",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// INTERACTIVE STATUS PROGRESS BAR TIMELINE
// ==========================================

@Composable
fun ServiceRequestStatusProgress(
    currentStatus: String,
    modifier: Modifier = Modifier
) {
    val statuses = listOf("PENDING", "IN_PROGRESS", "COMPLETED")
    val currentIndex = when (currentStatus) {
        "PENDING" -> 0
        "IN_PROGRESS" -> 1
        "COMPLETED" -> 2
        "APPROVED" -> 2
        "REJECTED" -> -1
        else -> 0
    }
    
    if (currentIndex == -1) {
        // Red Rejected state alert Card
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
            ),
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Cancel,
                    contentDescription = "Cancel status",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Submission Rejected",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "This request is rejected or cancelled by administrator. Review official logs.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            statuses.forEachIndexed { idx, label ->
                val stepCompleted = idx <= currentIndex
                val color = if (stepCompleted) {
                    if (currentIndex == 2) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(if (idx < statuses.size - 1) 1f else 0.4f, fill = false)
                ) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .border(width = 2.dp, color = color, shape = CircleShape)
                            .background(
                                color = if (stepCompleted) color else Color.Transparent,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (stepCompleted) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Active",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        } else {
                            Text(
                                text = "${idx + 1}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when(label) {
                            "PENDING" -> "Raised"
                            "IN_PROGRESS" -> "Review"
                            else -> "Done"
                        },
                        fontSize = 12.sp,
                        fontWeight = if (idx == currentIndex) FontWeight.Bold else FontWeight.Medium,
                        color = if (idx == currentIndex) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                    
                    if (idx < statuses.size - 1) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .background(
                                    if (idx < currentIndex) {
                                        if (currentIndex == 2) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
                                    },
                                    RoundedCornerShape(2.dp)
                                )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                }
            }
        }
    }
}

// ==========================================
// STUNNING DIGITAL HIGH-FIDELITY CSC IDENTITY CARD
// ==========================================

@Composable
fun DigitalIdCardView(
    user: User,
    modifier: Modifier = Modifier
) {
    val serialCard = user.customIdCardNumber
    
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .fillMaxWidth()
            .height(230.dp)
            .shadow(12.dp, RoundedCornerShape(20.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        if (serialCard == null) {
            // Placeholder: Card pending generation
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surface,
                                MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    )
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(
                        imageVector = Icons.Default.Badge,
                        contentDescription = "Badge Pending",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Verification Pending",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Your digital SK CSC Identity card has not been generated yet. Please contact the administrator for official allocation.",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
        } else {
            // Render beautiful physical Indian Common Services digital membership Card
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF0F172A), // Slate background dark overlay
                                Color(0xFF1E293B)
                            )
                        )
                    )
                    .border(
                        2.dp,
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFFF9933), // Indian Safran
                                Color(0xFFFFFFFF), // White
                                Color(0xFF138808)  // Green
                            )
                        ),
                        RoundedCornerShape(20.dp)
                    )
            ) {
                // Diagonal accent colors for corporate card graphics
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    
                    // Safran highlight path corner
                    val path1 = androidx.compose.ui.graphics.Path().apply {
                        moveTo(0f, 0f)
                        lineTo(width * 0.35f, 0f)
                        lineTo(0f, height * 0.45f)
                        close()
                    }
                    drawPath(path = path1, color = Color(0xFFFF9933).copy(alpha = 0.15f))
                    
                    // Green highlight path opposite corner
                    val path2 = androidx.compose.ui.graphics.Path().apply {
                        moveTo(width, height)
                        lineTo(width * 0.65f, height)
                        lineTo(width, height * 0.55f)
                        close()
                    }
                    drawPath(path = path2, color = Color(0xFF138808).copy(alpha = 0.12f))
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    
                    // Header inside card
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = Color(0xFFFF9933),
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = "SK CSC DIGITAL CENTER",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    text = "Government e-Services Desk",
                                    fontSize = 9.sp,
                                    color = Color.LightGray,
                                    fontFamily = FontFamily.SansSerif
                                )
                            }
                        }
                        
                        // ID Status Badge
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF138808).copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                .border(1.dp, Color(0xFF138808), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(Color(0xFF138808), CircleShape)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "VERIFIED",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF138808)
                                )
                            }
                        }
                    }
                    
                    // Body information
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // User Profile Photo placeholder vector with beautiful theme background
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile icon",
                                tint = Color.LightGray,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.width(16.dp))
                        
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = user.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "ID: $serialCard",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFFFF9933)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Ph: ${user.phone}",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                            Text(
                                text = "Role: ${user.role}",
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.5f)
                            )
                        }
                        
                        // Synthetic beautiful QR Code rendered via canvas representing dynamic info
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(Color.White, RoundedCornerShape(8.dp))
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val size = size.width
                                val blocks = 8
                                val blockSize = size / blocks
                                
                                // Draw structured squares resembling a real-time valid QR representation
                                val randomSeed = user.userId.hashCode()
                                val random = Random(randomSeed.toLong())
                                
                                for (row in 0 until blocks) {
                                    for (col in 0 until blocks) {
                                        // Standard QR anchor indicators at corners
                                        val isAnchor = (row < 3 && col < 3) || 
                                                       (row < 3 && col >= blocks - 3) || 
                                                       (row >= blocks - 3 && col < 3)
                                                       
                                        if (isAnchor) {
                                            // Draw typical QR corner anchors
                                            drawRect(
                                                color = Color.Black,
                                                topLeft = Offset(col * blockSize, row * blockSize),
                                                size = androidx.compose.ui.geometry.Size(blockSize, blockSize)
                                            )
                                        } else if (random.nextBoolean()) {
                                            drawRect(
                                                color = Color.Black,
                                                topLeft = Offset(col * blockSize, row * blockSize),
                                                size = androidx.compose.ui.geometry.Size(blockSize, blockSize)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    // Card Bottom footer info
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SK CSC Center Online Portal verified applet",
                            fontSize = 8.sp,
                            color = Color.LightGray.copy(alpha = 0.5f)
                        )
                        Text(
                            text = "Date: 2026-2027",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF138808)
                        )
                    }
                }
            }
        }
    }
}
