package com.duuberian.elspeedreader

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duuberian.elspeedreader.ui.theme.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WordDisplay(
    val prefix: String = "Fo",
    val center: String = "c",
    val suffix: String = "us",
)

data class ReaderState(
    val wordDisplay: WordDisplay = WordDisplay(),
    val isPlaying: Boolean = false,
    val wpm: Int = 300,
    val accentColor: Color = HighlightRed,
    val textInput: String = "",
    val timeEstimateText: String = "",
    val showTimeEstimate: Boolean = false,
    val wordsLoaded: Boolean = false,
)

class ReaderViewModel : ViewModel() {

    private val _state = MutableStateFlow(ReaderState())
    val state: StateFlow<ReaderState> = _state.asStateFlow()

    private var words: List<String> = emptyList()
    private var currentIndex = 0
    private var playbackJob: Job? = null

    private val tutorialText = "Welcome to Speed Reader. This app helps you read faster by showing one word at a time. The highlighted letter in the center is your focus point. Your eyes stay fixed while words flow past. This technique is called RSVP or Rapid Serial Visual Presentation. You can customize the accent color using the color picker. Adjust your reading speed with the WPM control. Paste any text and tap Load Text to begin. Tap the reader display to replay this tutorial. Happy reading."

    // Placeholder carousel
    private val placeholderPhrases = listOf(
        WordDisplay("Fo", "c", "us"),
        WordDisplay("Th", "i", "nk"),
        WordDisplay("Thr", "i", "ve"),
        WordDisplay("Gr", "o", "w"),
        WordDisplay("Sp", "a", "rk"),
    )
    private var placeholderIndex = 0
    private var carouselJob: Job? = null

    init {
        startCarousel()
    }

    private fun startCarousel() {
        carouselJob?.cancel()
        carouselJob = viewModelScope.launch {
            while (true) {
                delay(2500)
                if (words.isNotEmpty() || _state.value.isPlaying) break
                placeholderIndex = (placeholderIndex + 1) % placeholderPhrases.size
                _state.value = _state.value.copy(
                    wordDisplay = placeholderPhrases[placeholderIndex]
                )
            }
        }
    }

    fun onTextInputChanged(text: String) {
        _state.value = _state.value.copy(textInput = text)
    }

    fun onWpmChanged(wpm: Int) {
        _state.value = _state.value.copy(wpm = wpm)
        if (words.isNotEmpty()) updateTimeEstimate()
    }

    fun onAccentColorChanged(color: Color) {
        _state.value = _state.value.copy(accentColor = color)
    }

    fun loadText() {
        val text = _state.value.textInput.trim()
        if (text.isEmpty()) return

        carouselJob?.cancel()
        words = text.split(Regex("\\s+")).filter { it.isNotEmpty() }
        currentIndex = 0

        if (words.isNotEmpty()) {
            _state.value = _state.value.copy(
                wordDisplay = renderWord(words[0]),
                isPlaying = false,
                wordsLoaded = true,
            )
            updateTimeEstimate()
        }
    }

    fun clearText() {
        stop()
        words = emptyList()
        currentIndex = 0
        _state.value = _state.value.copy(
            textInput = "",
            showTimeEstimate = false,
            wordsLoaded = false,
            wordDisplay = placeholderPhrases[0],
        )
        placeholderIndex = 0
        startCarousel()
    }

    fun togglePlay() {
        if (words.isEmpty()) {
            loadText()
            if (words.isEmpty()) return
        }
        if (_state.value.isPlaying) {
            stop()
        } else {
            start()
        }
    }

    fun restart() {
        stop()
        currentIndex = 0
        if (words.isNotEmpty()) {
            _state.value = _state.value.copy(
                wordDisplay = renderWord(words[0]),
            )
            updateTimeEstimate()
        }
    }

    fun startTutorial() {
        stop()
        carouselJob?.cancel()
        words = tutorialText.split(Regex("\\s+")).filter { it.isNotEmpty() }
        currentIndex = 0
        if (words.isNotEmpty()) {
            _state.value = _state.value.copy(
                wordDisplay = renderWord(words[0]),
                wordsLoaded = true,
            )
            updateTimeEstimate()
            start()
        }
    }

    private fun start() {
        if (currentIndex >= words.size) currentIndex = 0
        _state.value = _state.value.copy(isPlaying = true)
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            while (currentIndex < words.size && _state.value.isPlaying) {
                val currentWord = words[currentIndex]
                val baseInterval = 60000L / _state.value.wpm
                val delayMs = when {
                    currentWord.matches(Regex(".*[.!?]$")) -> (baseInterval * 2.5).toLong()
                    currentWord.matches(Regex(".*[,;:]$")) -> (baseInterval * 1.5).toLong()
                    else -> baseInterval
                }
                delay(delayMs)
                currentIndex++
                if (currentIndex < words.size) {
                    _state.value = _state.value.copy(
                        wordDisplay = renderWord(words[currentIndex]),
                    )
                    updateTimeEstimate()
                } else {
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        showTimeEstimate = false,
                    )
                }
            }
        }
    }

    private fun stop() {
        playbackJob?.cancel()
        _state.value = _state.value.copy(isPlaying = false)
    }

    private fun renderWord(word: String): WordDisplay {
        val centerIndex = calculateORP(word)
        return WordDisplay(
            prefix = word.substring(0, centerIndex),
            center = word[centerIndex].toString(),
            suffix = word.substring(centerIndex + 1),
        )
    }

    private fun calculateORP(word: String): Int {
        val len = word.length
        var pos = when {
            len == 1 -> 0
            len in 2..5 -> Math.ceil(len / 2.0).toInt() - 1
            len in 6..9 -> Math.ceil(len / 2.0).toInt() - 2
            len in 10..13 -> Math.ceil(len / 2.0).toInt() - 2
            else -> Math.ceil(len / 2.0).toInt() - 3
        }
        return pos.coerceIn(0, len - 1)
    }

    private fun updateTimeEstimate() {
        val remaining = words.size - currentIndex
        if (remaining <= 0 || words.isEmpty()) {
            _state.value = _state.value.copy(showTimeEstimate = false)
            return
        }
        val totalSeconds = Math.ceil(remaining.toDouble() / _state.value.wpm * 60).toInt()
        val text = if (totalSeconds < 60) {
            "${totalSeconds}s left"
        } else {
            val mins = totalSeconds / 60
            val secs = totalSeconds % 60
            if (secs == 0) "${mins}m left" else "${mins}m ${secs}s left"
        }
        _state.value = _state.value.copy(
            timeEstimateText = text,
            showTimeEstimate = true,
        )
    }
}
