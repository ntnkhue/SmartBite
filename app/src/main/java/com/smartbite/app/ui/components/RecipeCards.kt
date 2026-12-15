package com.smartbite.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.smartbite.app.R
import com.smartbite.app.ui.theme.SmartBiteTheme

@Composable
private fun RecipeCardImage(
    @DrawableRes imageRes: Int?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    if (imageRes != null) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Restaurant,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
private fun CookTimeBadge(
    cookTimeText: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Schedule,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = cookTimeText,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            maxLines = 1
        )
    }
}

@Composable
fun FeaturedRecipeCard(
    title: String,
    description: String,
    cookTimeText: String,
    caloriesText: String,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes imageRes: Int? = null
) {
    val imageShape = RoundedCornerShape(14.dp)
    val infoShape = RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        // Bottom info card tucked under the top image
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 132.dp, start = 5.dp, end = 5.dp),
            shape = infoShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, top = 20.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    CookTimeBadge(cookTimeText = cookTimeText)
                    Text(
                        text = caloriesText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Top rounded image with subtle drop shadow and favorite button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(144.dp)
                .shadow(elevation = 4.dp, shape = imageShape)
                .clip(imageShape)
                .zIndex(1f)
        ) {
            RecipeCardImage(
                imageRes = imageRes,
                contentDescription = title,
                modifier = Modifier.fillMaxSize()
            )
            FavoriteCircleButton(
                isFavorite = isFavorite,
                onClick = onFavoriteClick,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 8.dp)
            )
        }
    }
}

@Composable
fun GridRecipeCard(
    title: String,
    cookTimeText: String,
    caloriesText: String,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes imageRes: Int? = null,
    subtitle: String? = null
) {
    val cardShape = RoundedCornerShape(14.dp)
    val infoShape = RoundedCornerShape(13.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .clickable(onClick = onClick)
    ) {
        // Top image
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp)
                .clip(cardShape)
        ) {
            RecipeCardImage(
                imageRes = imageRes,
                contentDescription = title,
                modifier = Modifier.fillMaxSize()
            )
            FavoriteCircleButton(
                isFavorite = isFavorite,
                onClick = onFavoriteClick,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 8.dp)
            )
        }

        // Overlapping white info sheet at bottom
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 134.dp),
            shape = infoShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 3.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = caloriesText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    CookTimeBadge(cookTimeText = cookTimeText)
                }
            }
        }
    }
}

@Composable
fun CompactRecipeCard(
    title: String,
    description: String,
    cookTimeText: String,
    difficultyText: String,
    caloriesText: String,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes imageRes: Int? = null
) {
    val imageShape = RoundedCornerShape(14.dp)
    val infoShape = RoundedCornerShape(topEnd = 14.dp, bottomEnd = 14.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(124.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left square-ish food image
        Box(
            modifier = Modifier
                .width(116.dp)
                .fillMaxHeight()
                .shadow(elevation = 3.dp, shape = imageShape)
                .clip(imageShape)
                .zIndex(1f)
        ) {
            RecipeCardImage(
                imageRes = imageRes,
                contentDescription = title,
                modifier = Modifier.fillMaxSize()
            )
            FavoriteCircleButton(
                isFavorite = isFavorite,
                onClick = onFavoriteClick,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 8.dp)
            )
        }

        // Right bordered info panel
        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(vertical = 8.dp),
            shape = infoShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CookTimeBadge(cookTimeText = cookTimeText)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = difficultyText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = Icons.Rounded.SignalCellularAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(12.dp)
                        )
                    }

                    Text(
                        text = caloriesText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Preview(
    name = "Recipe Cards Showcase",
    showBackground = true,
    backgroundColor = 0xFFFFFDF9
)
@Composable
private fun RecipeCardsPreview() {
    SmartBiteTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FeaturedRecipeCard(
                title = "Phở bò tái chín",
                description = "Nước dùng ninh xương đậm đà, thơm mùi quế hồi",
                cookTimeText = "45 phút",
                caloriesText = "520 kcal",
                isFavorite = false,
                onFavoriteClick = {},
                onClick = {},
                imageRes = R.drawable.img_pho_bo
            )

            // Most Viewed Today container matching Figma #FD5D69 frame
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primary
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Xem nhiều hôm nay",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GridRecipeCard(
                            title = "Salad ức gà",
                            cookTimeText = "15 phút",
                            caloriesText = "310 kcal",
                            isFavorite = true,
                            onFavoriteClick = {},
                            onClick = {},
                            imageRes = R.drawable.img_salad_uc_ga,
                            modifier = Modifier.weight(1f)
                        )
                        GridRecipeCard(
                            title = "Cá hồi áp chảo",
                            cookTimeText = "20 phút",
                            caloriesText = "420 kcal",
                            isFavorite = false,
                            onFavoriteClick = {},
                            onClick = {},
                            imageRes = R.drawable.img_ca_hoi_ap_chao,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            CompactRecipeCard(
                title = "Bánh mì trứng ốp la",
                description = "Bữa sáng nhanh gọn, giòn rụm kèm rau thơm và tương ớt",
                cookTimeText = "10 phút",
                difficultyText = "Dễ",
                caloriesText = "340 kcal",
                isFavorite = true,
                onFavoriteClick = {},
                onClick = {},
                imageRes = R.drawable.img_banh_mi_trung
            )
        }
    }
}
