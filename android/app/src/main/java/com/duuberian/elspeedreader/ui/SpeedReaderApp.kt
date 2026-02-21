package com.duuberian.elspeedreader.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duuberian.elspeedreader.ReaderViewModel
import com.duuberian.elspeedreader.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpeedReaderApp(
    modifier: Modifier = Modifier,
    viewModel: ReaderViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = modifier
            .background(BgColor)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        // Top bar with time estimate and accent picker
        TopBar(
            timeEstimate = state.timeEstimateText,
            showTimeEstimate = state.showTimeEstimate,
            accentColor = state.accentColor,
            onAccentChanged = viewModel::onAccentColorChanged,
        )

        // Reader display - takes up available space
        ReaderDisplay(
            prefix = state.wordDisplay.prefix,
            center = state.wordDisplay.center,
            suffix = state.wordDisplay.suffix,
            accentColor = state.accentColor,
            onClick = { viewModel.startTutorial() },
            modifier = Modifier.weight(1f),
        )

        // Controls
        ControlsSection(
            isPlaying = state.isPlaying,
            wpm = state.wpm,
            onTogglePlay = viewModel::togglePlay,
            onRestart = viewModel::restart,
            onWpmChanged = viewModel::onWpmChanged,
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Text input section
        InputSection(
            textInput = state.textInput,
            accentColor = state.accentColor,
            onTextChanged = viewModel::onTextInputChanged,
            onLoadText = viewModel::loadText,
            onClearText = viewModel::clearText,
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun TopBar(
    timeEstimate: String,
    showTimeEstimate: Boolean,
    accentColor: Color,
    onAccentChanged: (Color) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
    ) {
        // Time estimate centered
        AnimatedVisibility(
            visible = showTimeEstimate,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            Text(
                text = timeEstimate,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
        }

        // Accent color picker on the right
        AccentPicker(
            currentColor = accentColor,
            onColorSelected = onAccentChanged,
            modifier = Modifier.align(Alignment.CenterEnd),
        )
    }
}

@Composable
private fun AccentPicker(
    currentColor: Color,
    onColorSelected: (Color) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Current color trigger
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(currentColor)
                .border(1.dp, UiBorder)
                .clickable { expanded = !expanded },
        )

        // Dropdown
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                AccentColors.filter { it != currentColor }.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(color)
                            .border(1.dp, UiBorder)
                            .clickable {
                                onColorSelected(color)
                                expanded = false
                            },
                    )
                }
            }
        }
    }
}

@Composable
private fun ReaderDisplay(
    prefix: String,
    center: String,
    suffix: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top focus bar
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(1.dp)
                    .background(accentColor.copy(alpha = 0.4f)),
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Word display using Row with fixed center alignment
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Prefix - right aligned
                Text(
                    text = prefix,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = TextColor,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f),
                )
                // Center character - highlighted
                Text(
                    text = center,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = accentColor,
                    textAlign = TextAlign.Center,
                )
                // Suffix - left aligned
                Text(
                    text = suffix,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = TextColor,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Bottom focus bar
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(1.dp)
                    .background(accentColor.copy(alpha = 0.4f)),
            )
        }
    }
}

@Composable
private fun ControlsSection(
    isPlaying: Boolean,
    wpm: Int,
    onTogglePlay: () -> Unit,
    onRestart: () -> Unit,
    onWpmChanged: (Int) -> Unit,
) {
    val wpmOptions = listOf(100, 200, 300, 400, 500, 600, 700, 800, 900)
    var wpmExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .drawTopBorder(UiBorder)
            .drawBottomBorder(UiBorder)
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Playback controls
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Restart button
            OutlinedButton(
                onClick = onRestart,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = TextSecondary,
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, UiBorder),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(0.dp),
                contentPadding = PaddingValues(10.dp),
                modifier = Modifier.defaultMinSize(minWidth = 1.dp, minHeight = 1.dp),
            ) {
                Text("↺", fontSize = 16.sp)
            }

            // Play/Pause button
            Button(
                onClick = onTogglePlay,
                colors = ButtonDefaults.buttonColors(
                    containerColor = TextColor,
                    contentColor = BgColor,
                ),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(0.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            ) {
                Text(
                    text = if (isPlaying) "pause" else "start",
                    style = MaterialTheme.typography.labelLarge.copy(
                        letterSpacing = 0.5.sp,
                    ),
                )
            }
        }

        // WPM selector
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "WPM",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )

            Box {
                Box(
                    modifier = Modifier
                        .border(1.dp, UiBorder)
                        .clickable { wpmExpanded = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = "$wpm",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextColor,
                    )
                }

                DropdownMenu(
                    expanded = wpmExpanded,
                    onDismissRequest = { wpmExpanded = false },
                    modifier = Modifier.background(BgColor),
                ) {
                    wpmOptions.forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "$option",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (option == wpm) TextColor else TextSecondary,
                                )
                            },
                            onClick = {
                                onWpmChanged(option)
                                wpmExpanded = false
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InputSection(
    textInput: String,
    accentColor: Color = HighlightRed,
    onTextChanged: (String) -> Unit,
    onLoadText: () -> Unit,
    onClearText: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .drawTopBorder(UiBorder)
            .padding(top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Text input
        OutlinedTextField(
            value = textInput,
            onValueChange = onTextChanged,
            placeholder = {
                Text(
                    "Paste your text here to read...",
                    color = TextMuted,
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = TextColor,
                lineHeight = 20.sp,
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accentColor,
                unfocusedBorderColor = UiBorder,
                cursorColor = TextColor,
                focusedContainerColor = BgColor,
                unfocusedContainerColor = BgColor,
            ),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(0.dp),
        )

        // Action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            // Clear button
            OutlinedButton(
                onClick = onClearText,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = TextMuted,
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, UiBorder),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(0.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
            ) {
                Text(
                    "clear",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                    ),
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Load Text button
            Button(
                onClick = onLoadText,
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color.White,
                ),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(0.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
            ) {
                Text(
                    "load text",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                    ),
                )
            }
        }
    }
}

// Extension to draw border lines matching the website's style
private fun Modifier.drawTopBorder(color: Color): Modifier = this.drawWithContent {
    drawContent()
    drawLine(
        color = color,
        start = androidx.compose.ui.geometry.Offset(0f, 0f),
        end = androidx.compose.ui.geometry.Offset(size.width, 0f),
        strokeWidth = 1.dp.toPx(),
    )
}

private fun Modifier.drawBottomBorder(color: Color): Modifier = this.drawWithContent {
    drawContent()
    drawLine(
        color = color,
        start = androidx.compose.ui.geometry.Offset(0f, size.height),
        end = androidx.compose.ui.geometry.Offset(size.width, size.height),
        strokeWidth = 1.dp.toPx(),
    )
}
