package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Category
import com.example.model.QuranRepository
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.WarmGold

@Composable
fun CategoryListScreen(
    state: MainAppState,
    onSelectCategory: (Category) -> Unit,
    onOpenFavorites: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val filteredCategories = remember(state.categories, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) state.categories
        else state.categories.filter { cat ->
            cat.title.contains(q, ignoreCase = true) ||
                cat.azkar.any { it.text.contains(q, ignoreCase = true) }
        }
    }

    val morningCat = remember(state.categories) {
        state.categories.firstOrNull { it.title.contains("الصباح") }
    }
    val eveningCat = remember(state.categories) {
        state.categories.firstOrNull { it.title.contains("المساء") }
    }
    val sleepCat = remember(state.categories) {
        state.categories.firstOrNull { it.title.contains("النوم") }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Royal Hero Banner
        item(key = "hero_banner") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(DeepNavy)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.bg_kaaba_lanterns_1789062289146),
                    contentDescription = "حصن المسلم",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    DeepNavy.copy(alpha = 0.28f),
                                    DeepNavy.copy(alpha = 0.84f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = DeepNavy.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
                                style = MaterialTheme.typography.labelLarge,
                                color = WarmGold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        Surface(
                            onClick = onOpenFavorites,
                            color = DeepNavy.copy(alpha = 0.65f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("favorites_shortcut_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Bookmark,
                                    contentDescription = "المفضلة",
                                    tint = AntiqueGold
                                )
                            }
                        }
                    }

                    Column {
                        Text(
                            text = "حصن المسلم",
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${QuranRepository.toArabicDigits(state.categories.size)} باباً من الأذكار المأثورة",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFE0E5EE)
                        )
                    }
                }
            }
        }

        // Quick Daily Adhkar Chips
        item(key = "quick_chips") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                morningCat?.let { cat ->
                    item {
                        QuickAzkarShortcut(
                            label = "أذكار الصباح",
                            icon = Icons.Default.WbSunny,
                            tint = AntiqueGold,
                            testTag = "quick_morning",
                            onClick = { onSelectCategory(cat) }
                        )
                    }
                }
                eveningCat?.let { cat ->
                    item {
                        QuickAzkarShortcut(
                            label = "أذكار المساء",
                            icon = Icons.Default.WbTwilight,
                            tint = MaterialTheme.colorScheme.primary,
                            testTag = "quick_evening",
                            onClick = { onSelectCategory(cat) }
                        )
                    }
                }
                sleepCat?.let { cat ->
                    item {
                        QuickAzkarShortcut(
                            label = "أذكار النوم",
                            icon = Icons.Default.NightsStay,
                            tint = EmeraldLight,
                            testTag = "quick_sleep",
                            onClick = { onSelectCategory(cat) }
                        )
                    }
                }
                item {
                    QuickAzkarShortcut(
                        label = "المفضلة (${QuranRepository.toArabicDigits(state.favoriteIds.size)})",
                        icon = Icons.Default.Bookmark,
                        tint = AntiqueGold,
                        testTag = "quick_favorites",
                        onClick = onOpenFavorites
                    )
                }
            }
        }

        // Search Field
        item(key = "search_box") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("azkar_search_input"),
                placeholder = {
                    Text(
                        text = "ابحث عن قسم أو ذكر معين...",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "بحث",
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "مسح البحث")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }

        // Category Rows
        items(filteredCategories, key = { it.id }) { category ->
            val completedCount = category.azkar.count { z ->
                (state.progressMap[z.id] ?: 0) >= z.count
            }
            val isAllDone = category.azkar.isNotEmpty() && completedCount == category.azkar.size
            CategoryRowCard(
                category = category,
                completedCount = completedCount,
                isAllDone = isAllDone,
                onClick = { onSelectCategory(category) }
            )
        }
    }
}

@Composable
private fun QuickAzkarShortcut(
    label: String,
    icon: ImageVector,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun CategoryRowCard(
    category: Category,
    completedCount: Int,
    isAllDone: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("category_card_${category.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isAllDone) EmeraldLight else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                Image(
                    painter = painterResource(id = DrawableResolver.categoryImage(category.title)),
                    contentDescription = category.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DeepNavy.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = QuranRepository.toArabicDigits(category.id),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${QuranRepository.toArabicDigits(category.azkar.size)} ذكر" +
                        if (completedCount > 0) {
                            "  •  أُنجز ${QuranRepository.toArabicDigits(completedCount)}/${QuranRepository.toArabicDigits(category.azkar.size)}"
                        } else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isAllDone) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "مكتمل",
                    tint = EmeraldLight,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}
