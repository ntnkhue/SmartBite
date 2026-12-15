package com.smartbite.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

private data class ColorTokenSample(
    val name: String,
    val color: Color,
    val onColor: Color
)

@Composable
private fun ColorSwatchItem(
    sample: ColorTokenSample,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(sample.color)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(8.dp),
        contentAlignment = Alignment.BottomStart
    ) {
        Text(
            text = sample.name,
            style = MaterialTheme.typography.labelMedium,
            color = sample.onColor
        )
    }
}

@Preview(
    name = "SmartBite Design System",
    showBackground = true,
    backgroundColor = 0xFFFFFDF9
)
@Composable
fun SmartBiteThemePreview() {
    SmartBiteTheme {
        val colorScheme = MaterialTheme.colorScheme
        val typography = MaterialTheme.typography

        val colorSamples = listOf(
            ColorTokenSample("WhiteBg", colorScheme.background, colorScheme.onBackground),
            ColorTokenSample("SoftPink", colorScheme.primaryContainer, colorScheme.onPrimaryContainer),
            ColorTokenSample("SweetPink", colorScheme.secondary, colorScheme.onSecondary),
            ColorTokenSample("RedPink", colorScheme.primary, colorScheme.onPrimary),
            ColorTokenSample("BrownPod", colorScheme.onBackground, colorScheme.background),
            ColorTokenSample("NearBlack", colorScheme.tertiary, colorScheme.onTertiary)
        )

        Surface(color = colorScheme.background) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Bảng màu SmartBite",
                    style = typography.titleLarge,
                    color = colorScheme.onBackground
                )

                colorSamples.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { sample ->
                            ColorSwatchItem(
                                sample = sample,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                HorizontalDivider(color = colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Kiểu chữ (Typography)",
                    style = typography.titleLarge,
                    color = colorScheme.onBackground
                )

                Text(
                    text = "Headline Large — Thực đơn thông minh",
                    style = typography.headlineLarge,
                    color = colorScheme.onBackground
                )
                Text(
                    text = "Headline Medium — Gợi ý bữa ăn hôm nay",
                    style = typography.headlineMedium,
                    color = colorScheme.onBackground
                )
                Text(
                    text = "Headline Small — Món ngon mỗi ngày",
                    style = typography.headlineSmall,
                    color = colorScheme.onBackground
                )
                Text(
                    text = "Title Large — Công thức yêu thích",
                    style = typography.titleLarge,
                    color = colorScheme.onBackground
                )
                Text(
                    text = "Title Medium — Canh chua cá lóc miền Tây",
                    style = typography.titleMedium,
                    color = colorScheme.onBackground
                )
                Text(
                    text = "Title Small — Thời gian chuẩn bị 25 phút",
                    style = typography.titleSmall,
                    color = colorScheme.onBackground
                )
                Text(
                    text = "Body Large — Theo dõi lượng calo và cân bằng dinh dưỡng mỗi ngày cùng SmartBite.",
                    style = typography.bodyLarge,
                    color = colorScheme.onBackground
                )
                Text(
                    text = "Body Medium — Nguyên liệu tươi sạch, dễ tìm tại chợ hoặc siêu thị gần nhà.",
                    style = typography.bodyMedium,
                    color = colorScheme.onBackground
                )
                Text(
                    text = "Body Small — Khẩu phần gợi ý cho 2 người, khoảng 420 kcal.",
                    style = typography.bodySmall,
                    color = colorScheme.onBackground
                )
                Text(
                    text = "Label Large — Bắt đầu nấu ngay",
                    style = typography.labelLarge,
                    color = colorScheme.primary
                )
                Text(
                    text = "Label Medium — Ít béo • Giàu đạm",
                    style = typography.labelMedium,
                    color = colorScheme.secondary
                )
                Text(
                    text = "Label Small — Cập nhật ngoại tuyến",
                    style = typography.labelSmall,
                    color = colorScheme.onBackground
                )
            }
        }
    }
}
