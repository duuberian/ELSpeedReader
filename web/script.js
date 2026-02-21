class RSVPReader {
    constructor() {
        this.words = [];
        this.currentIndex = 0;
        this.wpm = 300;
        this.isPlaying = false;
        this.timer = null;
        this.isDarkMode = true;

        // DOM Elements
        this.wordPrefix = document.getElementById('word-prefix');
        this.wordCenter = document.getElementById('word-center');
        this.wordSuffix = document.getElementById('word-suffix');
        this.btnToggle = document.getElementById('btn-toggle');
        this.btnRestart = document.getElementById('btn-restart');
        this.btnLoad = document.getElementById('btn-load-text');
        this.btnClear = document.getElementById('btn-clear-text');
        this.wpmInput = document.getElementById('wpm-input');
        this.textInput = document.getElementById('text-input');
        this.btnTheme = document.getElementById('btn-theme');
        this.iconMoon = document.getElementById('icon-moon');
        this.iconSun = document.getElementById('icon-sun');
        this.accentTrigger = document.getElementById('accent-trigger');
        this.accentDropdown = document.getElementById('accent-dropdown');
        this.timeEstimate = document.getElementById('time-estimate');

        // Placeholder phrases for carousel
        this.placeholderPhrases = [
            { prefix: "Fo", center: "c", suffix: "us" },
            { prefix: "Th", center: "i", suffix: "nk" },
            { prefix: "Thr", center: "i", suffix: "ve" },
            { prefix: "Gr", center: "o", suffix: "w" },
            { prefix: "Sp", center: "a", suffix: "rk" },
        ];
        this.placeholderIndex = 0;
        this.placeholderTimer = null;

        // Default tutorial text
        this.tutorialText = "Welcome to Speed Reader. This app helps you read faster by showing one word at a time. The highlighted letter in the center is your focus point. Your eyes stay fixed while words flow past. This technique is called RSVP or Rapid Serial Visual Presentation. You can customize the accent color using the color picker in the top right corner. Adjust your reading speed with the WPM control. Paste any text below and click Start to begin. Click anywhere on the screen to replay this tutorial. Happy reading.";

        // Reader display for click to start tutorial
        this.readerDisplay = document.getElementById('reader-display');

        // Initial binding
        this.bindEvents();

        // Start placeholder carousel
        this.startPlaceholderCarousel();
    }

    bindEvents() {
        this.btnToggle.addEventListener('click', () => this.togglePlay());
        this.btnRestart.addEventListener('click', () => this.restart());
        this.btnLoad.addEventListener('click', () => this.loadText());
        this.btnClear.addEventListener('click', () => {
            this.textInput.value = '';
            this.stop();
            this.words = [];
            this.currentIndex = 0;
            this.hideTimeEstimate();
            this.renderPlaceholder();
        });

        this.wpmInput.addEventListener('change', (e) => {
            this.wpm = parseInt(e.target.value);
            if (this.words.length > 0) {
                this.updateTimeEstimate();
            }
        });

        // Theme toggle
        this.btnTheme.addEventListener('click', () => this.toggleTheme());

        // Click on reader display to start tutorial
        this.readerDisplay.addEventListener('click', () => this.startTutorial());

        // Accent color dropdown
        this.currentAccent = '#ff3333';
        this.updateColorDropdown();

        this.accentDropdown.addEventListener('click', (e) => {
            const swatch = e.target.closest('.color-swatch');
            if (!swatch) return;

            const color = swatch.dataset.color;
            document.documentElement.style.setProperty('--highlight-color', color);
            this.accentTrigger.style.background = color;

            // Move to top of dropdown (most recently used)
            this.accentDropdown.prepend(swatch);
            this.currentAccent = color;
            this.updateColorDropdown();
        });
    }

    updateColorDropdown() {
        this.accentDropdown.querySelectorAll('.color-swatch').forEach(s => {
            if (s.dataset.color === this.currentAccent) {
                s.classList.add('hidden');
            } else {
                s.classList.remove('hidden');
            }
        });
    }

    toggleTheme() {
        this.isDarkMode = !this.isDarkMode;
        if (this.isDarkMode) {
            document.documentElement.removeAttribute('data-theme');
            this.iconMoon.style.display = 'block';
            this.iconSun.style.display = 'none';
        } else {
            document.documentElement.setAttribute('data-theme', 'light');
            this.iconMoon.style.display = 'none';
            this.iconSun.style.display = 'block';
        }
    }

    loadText() {
        const text = this.textInput.value.trim();
        if (!text) return;

        // Stop placeholder carousel
        this.stopPlaceholderCarousel();

        // Simple tokenization. Could be improved to handle punctuation better.
        // We want to keep punctuation attached to the word usually.
        this.words = text.split(/\s+/).filter(w => w.length > 0);
        this.currentIndex = 0;

        if (this.words.length > 0) {
            this.renderWord(this.words[0]);
            this.btnToggle.textContent = 'Start';
            this.updateTimeEstimate();
        }
    }

    renderPlaceholder() {
        this.placeholderIndex = 0;
        const phrase = this.placeholderPhrases[0];
        this.wordPrefix.textContent = phrase.prefix;
        this.wordCenter.textContent = phrase.center;
        this.wordSuffix.textContent = phrase.suffix;
        this.startPlaceholderCarousel();
    }

    showPlaceholderPhrase() {
        const phrase = this.placeholderPhrases[this.placeholderIndex];
        const container = document.querySelector('.word-container');

        // Roll out (up and fade)
        container.classList.remove('roll-in', 'roll-in-prepare');
        container.classList.add('roll-out');

        setTimeout(() => {
            // Update text
            this.wordPrefix.textContent = phrase.prefix;
            this.wordCenter.textContent = phrase.center;
            this.wordSuffix.textContent = phrase.suffix;

            // Position below (instant, no transition)
            container.classList.remove('roll-out');
            container.classList.add('roll-in-prepare');

            // Force reflow
            container.offsetHeight;

            // Roll in (up from below)
            container.classList.remove('roll-in-prepare');
            container.classList.add('roll-in');
        }, 400);
    }

    startPlaceholderCarousel() {
        this.placeholderTimer = setInterval(() => {
            if (this.words.length > 0 || this.isPlaying) {
                this.stopPlaceholderCarousel();
                return;
            }
            this.placeholderIndex = (this.placeholderIndex + 1) % this.placeholderPhrases.length;
            this.showPlaceholderPhrase();
        }, 2500);
    }

    stopPlaceholderCarousel() {
        if (this.placeholderTimer) {
            clearInterval(this.placeholderTimer);
            this.placeholderTimer = null;
        }
    }

    updateTimeEstimate() {
        const remainingWords = this.words.length - this.currentIndex;
        if (remainingWords <= 0 || this.words.length === 0) {
            this.timeEstimate.classList.remove('visible');
            return;
        }

        const minutes = remainingWords / this.wpm;
        const totalSeconds = Math.ceil(minutes * 60);

        let timeText;
        if (totalSeconds < 60) {
            timeText = `${totalSeconds}s left`;
        } else {
            const mins = Math.floor(totalSeconds / 60);
            const secs = totalSeconds % 60;
            if (secs === 0) {
                timeText = `${mins}m left`;
            } else {
                timeText = `${mins}m ${secs}s left`;
            }
        }

        this.timeEstimate.textContent = timeText;
        this.timeEstimate.classList.add('visible');
    }

    hideTimeEstimate() {
        this.timeEstimate.classList.remove('visible');
    }

    startTutorial() {
        // Stop any current playback
        this.stop();
        this.stopPlaceholderCarousel();

        // Load tutorial text
        this.words = this.tutorialText.split(/\s+/).filter(w => w.length > 0);
        this.currentIndex = 0;

        if (this.words.length > 0) {
            this.renderWord(this.words[0]);
            this.updateTimeEstimate();
            this.start();
        }
    }

    togglePlay() {
        if (this.words.length === 0) {
            this.loadText(); // Try to load from box if not loaded
            if (this.words.length === 0) return; // Still empty
        }

        if (this.isPlaying) {
            this.stop();
        } else {
            this.start();
        }
    }

    start() {
        if (this.currentIndex >= this.words.length) {
            this.currentIndex = 0;
        }
        this.isPlaying = true;
        this.btnToggle.textContent = 'Pause';
        this.startTimer();
    }

    stop() {
        this.isPlaying = false;
        this.btnToggle.textContent = 'Start';
        this.stopTimer();
    }

    restart() {
        this.stop();
        this.currentIndex = 0;
        if (this.words.length > 0) {
            this.renderWord(this.words[0]);
        }
    }

    startTimer() {
        this.scheduleNextWord();
    }

    scheduleNextWord() {
        const baseInterval = 60000 / this.wpm;
        const currentWord = this.words[this.currentIndex] || '';

        // Check if word ends with sentence-ending punctuation
        let delay = baseInterval;
        if (/[.!?]$/.test(currentWord)) {
            // Pause 2.5x longer after sentences (scales with WPM)
            delay = baseInterval * 2.5;
        } else if (/[,;:]$/.test(currentWord)) {
            // Slight pause after commas/semicolons
            delay = baseInterval * 1.5;
        }

        this.timer = setTimeout(() => {
            this.nextWord();
        }, delay);
    }

    stopTimer() {
        if (this.timer) {
            clearTimeout(this.timer);
            this.timer = null;
        }
    }

    nextWord() {
        this.currentIndex++;
        if (this.currentIndex >= this.words.length) {
            this.stop();
            this.hideTimeEstimate();
            return;
        }
        this.renderWord(this.words[this.currentIndex]);
        this.updateTimeEstimate();

        if (this.isPlaying) {
            this.scheduleNextWord();
        }
    }

    // The Logic for OPTIMAL RECOGNITION POINT (ORP)
    // We want to align the "center" of the word in a fixed position.
    // Usually slightly to the left of the true center for longer words.
    renderWord(word) {
        const container = document.querySelector('.word-container');
        container.classList.remove('roll-out', 'roll-in', 'roll-in-prepare');

        const centerIndex = this.calculateORP(word);

        const prefix = word.substring(0, centerIndex);
        const center = word[centerIndex];
        const suffix = word.substring(centerIndex + 1);

        this.wordPrefix.textContent = prefix;
        this.wordCenter.textContent = center;
        this.wordSuffix.textContent = suffix;
    }

    calculateORP(word) {
        const len = word.length;
        let pos = 0;

        // Algorithm roughly based on common RSVP implementations
        if (len === 1) pos = 0;
        else if (len >= 2 && len <= 5) pos = Math.ceil(len / 2) - 1;
        else if (len >= 6 && len <= 9) pos = Math.ceil(len / 2) - 2;
        else if (len >= 10 && len <= 13) pos = Math.ceil(len / 2) - 2; // Adjustable
        else pos = Math.ceil(len / 2) - 3;

        // Ensure bounds
        if (pos < 0) pos = 0;
        if (pos >= len) pos = len - 1;

        return pos;
    }
}

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    window.rsvpReader = new RSVPReader();
});
