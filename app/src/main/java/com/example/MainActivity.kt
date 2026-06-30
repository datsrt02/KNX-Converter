package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.KnxConversion
import com.example.ui.ConversionExplanation
import com.example.ui.KnxViewModel
import com.example.ui.UiTab
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SleekAccentLight
import com.example.ui.theme.SleekAccentLightBorder
import com.example.ui.theme.SleekBackground
import com.example.ui.theme.SleekBorder
import com.example.ui.theme.SleekHeading
import com.example.ui.theme.SleekInputBg
import com.example.ui.theme.SleekMuted
import com.example.ui.theme.SleekPrimary
import com.example.ui.theme.SleekSecondaryText
import com.example.ui.theme.SleekSlash
import com.example.ui.theme.SleekTextDark
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val viewModel: KnxViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        KnxBottomNavigation(viewModel = viewModel)
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(SleekBackground)
                            .padding(innerPadding)
                    ) {
                        val currentTab by viewModel.currentTab.collectAsState()
                        when (currentTab) {
                            UiTab.Convert -> ConverterScreen(viewModel = viewModel)
                            UiTab.History -> HistoryScreen(viewModel = viewModel)
                            UiTab.Info -> InfoScreen()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConverterScreen(viewModel: KnxViewModel) {
    val level1 by viewModel.level1.collectAsState()
    val level2 by viewModel.level2.collectAsState()
    val level3 by viewModel.level3.collectAsState()
    val hexValue by viewModel.hexValue.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val explanation by viewModel.explanation.collectAsState()

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp, top = 8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "KNX Address",
                color = SleekHeading,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            )
            Text(
                text = "Convert between 3-level and Hexadecimal",
                color = SleekSecondaryText,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // Error message banner
        AnimatedVisibility(
            visible = errorMessage != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            errorMessage?.let { error ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEEBEE)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFFFCDD2))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Warning",
                            tint = Color(0xFFD32F2F),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = error,
                            color = Color(0xFFC62828),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Card 1: KNX 3-Level Address
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 2.dp, shape = RoundedCornerShape(28.dp), clip = false)
                .border(1.dp, SleekBorder, RoundedCornerShape(28.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = "KNX 3-Level Address",
                    color = SleekPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Level 1 input
                    AddressLevelInputField(
                        value = level1,
                        onValueChange = { viewModel.onLevel1Changed(it) },
                        placeholder = "0",
                        testTag = "level1_input",
                        modifier = Modifier.weight(1f),
                        onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Right) }
                    )

                    Text(
                        text = "/",
                        color = SleekSlash,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Light,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    // Level 2 input
                    AddressLevelInputField(
                        value = level2,
                        onValueChange = { viewModel.onLevel2Changed(it) },
                        placeholder = "0",
                        testTag = "level2_input",
                        modifier = Modifier.weight(1f),
                        onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Right) }
                    )

                    Text(
                        text = "/",
                        color = SleekSlash,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Light,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    // Level 3 input
                    AddressLevelInputField(
                        value = level3,
                        onValueChange = { viewModel.onLevel3Changed(it) },
                        placeholder = "0",
                        testTag = "level3_input",
                        modifier = Modifier.weight(1f),
                        onDone = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                            viewModel.triggerKnxToHex()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        keyboardController?.hide()
                        focusManager.clearFocus()
                        viewModel.triggerKnxToHex()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("convert_knx_to_hex_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = SleekPrimary),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Convert")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Quy đổi sang Hex",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Circular Intermediary Dual Arrows
        Spacer(modifier = Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .size(48.dp)
                .shadow(6.dp, CircleShape)
                .background(SleekPrimary, CircleShape)
                .clickable {
                    // Check which direction was updated most recently or convert both
                    viewModel.triggerKnxToHex()
                }
                .testTag("swap_directions_button"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Convert Direction",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = "Convert Direction",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Card 2: Hexadecimal Value
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 2.dp, shape = RoundedCornerShape(28.dp), clip = false)
                .border(1.dp, SleekBorder, RoundedCornerShape(28.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    text = "Hexadecimal Value",
                    color = SleekPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(SleekInputBg)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "[",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = SleekMuted
                        )

                        TextField(
                            value = hexValue,
                            onValueChange = { viewModel.onHexChanged(it) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("hex_input"),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                textAlign = TextAlign.Center,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = SleekHeading,
                                letterSpacing = 4.sp
                            ),
                            placeholder = {
                                Text(
                                    text = "0B0A",
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = SleekMuted,
                                    letterSpacing = 4.sp
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Ascii,
                                capitalization = KeyboardCapitalization.Characters,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                    viewModel.triggerHexToKnx()
                                }
                            )
                        )

                        Text(
                            text = "]",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = SleekMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        keyboardController?.hide()
                        focusManager.clearFocus()
                        viewModel.triggerHexToKnx()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("convert_hex_to_knx_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = SleekPrimary),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Convert")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Quy đổi sang KNX",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Card 3: Dynamic Conversion Explanation
        ConversionLogicCard(explanation = explanation)

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun AddressLevelInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    testTag: String,
    modifier: Modifier = Modifier,
    onNext: (() -> Unit)? = null,
    onDone: (() -> Unit)? = null
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(SleekInputBg)
            .testTag(testTag),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        textStyle = LocalTextStyle.current.copy(
            textAlign = TextAlign.Center,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = SleekHeading
        ),
        placeholder = {
            Text(
                text = placeholder,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SleekMuted
            )
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = if (onDone != null) ImeAction.Done else ImeAction.Next
        ),
        keyboardActions = KeyboardActions(
            onNext = { onNext?.invoke() },
            onDone = { onDone?.invoke() }
        )
    )
}

@Composable
fun ConversionLogicCard(explanation: ConversionExplanation) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SleekAccentLightBorder, RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(containerColor = SleekAccentLight),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Info Icon",
                    tint = SleekHeading,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "CONVERSION LOGIC",
                    color = SleekHeading,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ExplanationRow(
                    label = "Part 1 / High Byte (${explanation.part1Hex}):",
                    value = "${explanation.level1Bin} | ${explanation.level2Bin} (Binary)"
                )
                ExplanationRow(
                    label = "• First level (5 bits):",
                    value = "bin ${explanation.level1Bin} = dec ${explanation.level1Dec}"
                )
                ExplanationRow(
                    label = "• Second level (3 bits):",
                    value = "bin ${explanation.level2Bin} = dec ${explanation.level2Dec}"
                )
                Divider(color = SleekAccentLightBorder.copy(alpha = 0.5f))
                ExplanationRow(
                    label = "Part 2 / Low Byte (${explanation.part2Hex}):",
                    value = "dec ${explanation.part2Dec}"
                )
                Divider(color = SleekAccentLightBorder.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Result Summary:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SleekHeading,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "${explanation.finalKnx}  ↔  [${explanation.finalHex}]",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SleekPrimary,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
fun ExplanationRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = SleekSecondaryText,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1.2f)
        )
        Text(
            text = value,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = SleekPrimary,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistoryScreen(viewModel: KnxViewModel) {
    val history by viewModel.history.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp, top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Conversion History",
                    color = SleekHeading,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "${history.size} items stored",
                    color = SleekSecondaryText,
                    fontSize = 12.sp
                )
            }

            if (history.isNotEmpty()) {
                IconButton(
                    onClick = { viewModel.clearHistory() },
                    modifier = Modifier
                        .background(Color(0xFFFEEBEE), CircleShape)
                        .size(40.dp)
                        .testTag("clear_history_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Clear all",
                        tint = Color(0xFFD32F2F),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.List,
                        contentDescription = "History empty",
                        tint = SleekMuted,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No history conversions yet",
                        color = SleekSecondaryText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Perform some conversions in the first tab.",
                        color = SleekMuted,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = history,
                    key = { it.id }
                ) { item ->
                    val sdf = SimpleDateFormat("HH:mm, dd MMM yyyy", Locale.getDefault())
                    val dateStr = sdf.format(Date(item.timestamp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItemPlacement()
                            .shadow(1.dp, RoundedCornerShape(18.dp))
                            .border(
                                1.dp,
                                if (item.isFavorite) SleekPrimary.copy(alpha = 0.3f) else SleekBorder,
                                RoundedCornerShape(18.dp)
                            )
                            .combinedClickable(
                                onClick = { viewModel.loadConversion(item) },
                                onLongClick = { viewModel.toggleFavorite(item) }
                            )
                            .testTag("history_item_card_${item.id}"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (item.isFavorite) Color(0xFFF0F6FF) else Color.White
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Direction Indicator Arrow
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        if (item.isFavorite) SleekPrimary.copy(alpha = 0.15f) else SleekInputBg,
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (item.direction == "KNX_TO_HEX") Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                                    contentDescription = item.direction,
                                    tint = SleekPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${item.level1}/${item.level2}/${item.level3}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SleekHeading,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "↔",
                                        fontSize = 14.sp,
                                        color = SleekMuted
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "[${item.hexValue}]",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SleekPrimary,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                                Text(
                                    text = dateStr,
                                    fontSize = 11.sp,
                                    color = SleekMuted,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }

                            // Favorite star icon button
                            IconButton(
                                onClick = { viewModel.toggleFavorite(item) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("favorite_button_${item.id}")
                            ) {
                                Icon(
                                    imageVector = if (item.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (item.isFavorite) Color.Red else SleekMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(4.dp))

                            // Delete button
                            IconButton(
                                onClick = { viewModel.deleteHistoryItem(item.id) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("delete_button_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = SleekMuted,
                                    modifier = Modifier.size(20.dp)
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
fun InfoScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = "KNX Protocol Guide",
            color = SleekHeading,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp, top = 8.dp)
        )

        // Guide Card 1: 3-Level Group Address
        InfoCard(
            title = "What is a KNX 3-Level Address?",
            content = "KNX group addresses are standard 16-bit identifiers used to bind communications between sensors and actuators on a KNX home automation bus. In standard configuration, they are formatted in 3 levels (e.g. Main/Middle/Sub):"
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 12.dp)
            ) {
                BulletPoint(bold = "Main Group (Level 1):", normal = "Allocated 5 bits (values 0 - 31). Often represents the floor or major block.")
                BulletPoint(bold = "Middle Group (Level 2):", normal = "Allocated 3 bits (values 0 - 7). Often represents the trade (lighting, heating, blinds).")
                BulletPoint(bold = "Subgroup (Level 3):", normal = "Allocated 8 bits (values 0 - 255). Represents the exact actuator/group ID.")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Guide Card 2: Binary Conversion Explanation
        InfoCard(
            title = "The Conversion Formula",
            content = "KNX group address (16-bit total) is formatted as: [High Byte][Low Byte]"
        ) {
            Column(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SleekBackground)
                    .padding(12.dp)
            ) {
                Text(
                    text = "High Byte = (Level 1 << 3) | Level 2",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SleekPrimary
                )
                Text(
                    text = "Low Byte = Level 3",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SleekPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = SleekBorder)
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Example: [0B0A]",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SleekHeading
                )
                Text(
                    text = "0B (hex) = 11 (dec) = 01011 (binary)\n" +
                            "• First 5 bits: 00001 = 1 (Level 1)\n" +
                            "• Last 3 bits: 011 = 3 (Level 2)\n" +
                            "0A (hex) = 10 (dec) = 10 (Level 3)\n" +
                            "Result: 1/3/10",
                    fontSize = 12.sp,
                    color = SleekSecondaryText,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Guide Card 3: Reference Examples Table
        InfoCard(
            title = "Reference Examples",
            content = "Common address conversions for system testing:"
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 12.dp)
            ) {
                ReferenceTableRow(knx = "3-Level Address", hex = "Hexadecimal Code", isHeader = true)
                ReferenceTableRow(knx = "0/0/1", hex = "[0001]")
                ReferenceTableRow(knx = "1/1/1", hex = "[0901]")
                ReferenceTableRow(knx = "1/3/10", hex = "[0B0A]")
                ReferenceTableRow(knx = "15/7/255", hex = "[7FFF]")
                ReferenceTableRow(knx = "31/7/255", hex = "[FFFF]")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun InfoCard(
    title: String,
    content: String,
    additionalContent: @Composable () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SleekBorder, RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = SleekHeading,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = content,
                fontSize = 13.sp,
                color = SleekSecondaryText,
                lineHeight = 18.sp
            )
            additionalContent()
        }
    }
}

@Composable
fun BulletPoint(bold: String, normal: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "•",
            color = SleekPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(end = 8.dp)
        )
        Column {
            Text(
                text = bold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = SleekHeading
            )
            Text(
                text = normal,
                fontSize = 12.sp,
                color = SleekSecondaryText,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
fun ReferenceTableRow(knx: String, hex: String, isHeader: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isHeader) SleekInputBg else Color.Transparent)
            .padding(vertical = 8.dp, horizontal = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = knx,
            fontSize = 12.sp,
            fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Medium,
            color = if (isHeader) SleekHeading else SleekSecondaryText,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = hex,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isHeader) SleekHeading else SleekPrimary,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
fun KnxBottomNavigation(viewModel: KnxViewModel) {
    val currentTab by viewModel.currentTab.collectAsState()
    val history by viewModel.history.collectAsState()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .border(
                1.dp,
                SleekBorder,
                RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            ),
        color = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())
                .height(72.dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Tab 1: Convert
            BottomNavItem(
                icon = Icons.Default.Refresh,
                label = "Quy đổi",
                selected = currentTab is UiTab.Convert,
                testTag = "convert_tab_button",
                onClick = { viewModel.selectTab(UiTab.Convert) }
            )

            // Tab 2: History
            BottomNavItem(
                icon = Icons.Default.List,
                label = "Lịch sử",
                selected = currentTab is UiTab.History,
                badgeCount = if (history.isNotEmpty()) history.size else null,
                testTag = "history_tab_button",
                onClick = { viewModel.selectTab(UiTab.History) }
            )

            // Tab 3: Info
            BottomNavItem(
                icon = Icons.Default.Info,
                label = "Tài liệu",
                selected = currentTab is UiTab.Info,
                testTag = "info_tab_button",
                onClick = { viewModel.selectTab(UiTab.Info) }
            )
        }
    }
}

@Composable
fun BottomNavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    badgeCount: Int? = null
) {
    Box(
        modifier = Modifier
            .width(88.dp)
            .fillMaxHeight()
            .clickable(
                onClick = onClick,
                interactionSource = null,
                indication = null // Custom clean look with direct feedback in the Composable below
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (selected) SleekAccentLight else Color.Transparent)
                    .padding(vertical = 4.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Box {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (selected) SleekPrimary else SleekSecondaryText,
                        modifier = Modifier.size(24.dp)
                    )

                    if (badgeCount != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = (-4).dp, end = (-8).dp)
                                .background(Color.Red, CircleShape)
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = badgeCount.toString(),
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) SleekPrimary else SleekSecondaryText,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
