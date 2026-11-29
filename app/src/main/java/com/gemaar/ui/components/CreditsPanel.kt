package com.gemaar.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gemaar.R
import com.gemaar.data.CreditCatalog
import com.gemaar.data.CreditCategory
import com.gemaar.data.CreditEntry
import com.gemaar.ui.theme.GemaARBody
import com.gemaar.ui.theme.GemaARColors
import com.gemaar.ui.theme.GemaARFontSize
import com.gemaar.ui.theme.GemaARLayout
import com.gemaar.ui.theme.GemaARRadius
import com.gemaar.ui.theme.GemaARShadow
import com.gemaar.ui.theme.GemaARSpace
import com.gemaar.ui.theme.GemaARStroke

/**
 * Overlay Kredit & Lisensi (F-09).
 *
 * Hanya memuat Model 3D dan Audio. Font, ilustrasi AI, dan pustaka perangkat
 * lunak tidak ditampilkan; lisensinya tetap di `CREDITS.md`/`NOTICE.md`.
 */
@Composable
fun CreditsPanel(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    entries: List<CreditEntry> = CreditCatalog.entries,
) {
    BackHandler(onBack = onClose)

    val scrollState = rememberScrollState()
    val panelShape = RoundedCornerShape(GemaARRadius.lg)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.62f))
            .pointerInput(Unit) { detectTapGestures { } },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = GemaARLayout.panelMaxWidth)
                .fillMaxHeight(0.86f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .shadow(GemaARShadow.panel, panelShape)
                    .background(GemaARColors.Surface, panelShape)
                    .border(GemaARStroke.panel, GemaARColors.Border, panelShape)
                    .padding(horizontal = GemaARSpace.x6, vertical = GemaARSpace.x6)
                    .padding(top = GemaARSpace.x8),
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(end = GemaARSpace.x3),
                        verticalArrangement = Arrangement.spacedBy(GemaARSpace.x4),
                    ) {
                        CreditGroup(
                            title = stringResource(R.string.credits_group_model),
                            entries = entries.filter { it.category == CreditCategory.MODEL_3D },
                        )
                        CreditGroup(
                            title = stringResource(R.string.credits_group_audio),
                            entries = entries.filter { it.category == CreditCategory.AUDIO },
                        )
                        Text(
                            text = CreditCatalog.AI_ASSET_NOTE,
                            color = GemaARColors.Muted,
                            fontFamily = GemaARBody,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = GemaARFontSize.caption,
                            lineHeight = 16.sp,
                        )
                    }

                    VerticalScrollIndicator(
                        scrollState = scrollState,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(vertical = GemaARSpace.x1),
                    )
                }
            }

            PlaqueTitle(
                text = stringResource(R.string.credits_title),
                fontSize = 26.sp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-22).dp),
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(GemaARSpace.x3)
                    .size(GemaARLayout.touchTarget)
                    .clip(RoundedCornerShape(GemaARRadius.sm))
                    .background(GemaARColors.Wood)
                    .border(
                        GemaARStroke.panel,
                        GemaARColors.Border,
                        RoundedCornerShape(GemaARRadius.sm),
                    )
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.credits_close),
                    tint = GemaARColors.Fg,
                    modifier = Modifier.size(GemaARSpace.x6),
                )
            }
        }
    }
}

@Composable
private fun CreditGroup(title: String, entries: List<CreditEntry>) {
    Column(verticalArrangement = Arrangement.spacedBy(GemaARSpace.x2)) {
        Text(
            text = title,
            color = GemaARColors.Primary,
            fontFamily = GemaARBody,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
        )
        entries.forEach { entry ->
            CreditRow(entry)
        }
    }
}

@Composable
private fun CreditRow(entry: CreditEntry) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = entry.name,
            color = GemaARColors.Fg,
            fontFamily = GemaARBody,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            lineHeight = 20.sp,
        )
        Text(
            text = stringResource(R.string.credits_by, entry.creator),
            color = GemaARColors.Muted,
            fontFamily = GemaARBody,
            fontWeight = FontWeight.SemiBold,
            fontSize = GemaARFontSize.caption,
            lineHeight = 16.sp,
        )
        Text(
            text = stringResource(
                R.string.credits_license,
                entry.license.ifBlank {
                    stringResource(R.string.credits_missing_license)
                },
            ),
            color = GemaARColors.Fg,
            fontFamily = GemaARBody,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 17.sp,
        )
        if (entry.source.isNotBlank()) {
            Text(
                text = stringResource(R.string.credits_source, entry.source),
                color = GemaARColors.Muted,
                fontFamily = GemaARBody,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            )
        }
        Spacer(Modifier.height(GemaARSpace.x2))
    }
}
