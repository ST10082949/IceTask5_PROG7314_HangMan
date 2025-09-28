
package student.projects.hangmangame_st10082949

class HangmanGame {
    private var wordToGuess: String = ""
    private var wordCategory: String = ""
    private var guessedLetters: MutableSet<Char> = mutableSetOf()
    private var wrongGuesses: Int = 0
    private val maxWrongGuesses: Int = 6
    private var hintsUsed: Int = 0
    private val maxHints: Int = 3
    private var hintAvailable: Boolean = true

    // Words with categories and hints
    private val wordDictionary = mapOf(
        "Programming" to listOf(
            WordInfo("KOTLIN", "Modern programming language for Android"),
            WordInfo("JAVA", "Object-oriented language used for Android"),
            WordInfo("PYTHON", "Popular language known for simplicity"),
            WordInfo("JAVASCRIPT", "Web programming language")
        ),
        "Animals" to listOf(
            WordInfo("ELEPHANT", "Large mammal with a trunk"),
            WordInfo("GIRAFFE", "Tall animal with a long neck"),
            WordInfo("KANGAROO", "Australian marsupial that hops"),
            WordInfo("DOLPHIN", "Intelligent marine mammal")
        ),
        "Countries" to listOf(
            WordInfo("CANADA", "North American country with maple leaf flag"),
            WordInfo("BRAZIL", "Largest country in South America"),
            WordInfo("JAPAN", "Island nation known for sushi"),
            WordInfo("EGYPT", "African country with pyramids")
        ),
        "Sports" to listOf(
            WordInfo("BASKETBALL", "Game played with orange ball and hoop"),
            WordInfo("FOOTBALL", "Most popular sport in the world"),
            WordInfo("SWIMMING", "Water sport with different strokes"),
            WordInfo("TENNIS", "Played with racket and net")
        )
    )

    data class WordInfo(val word: String, val hint: String)

    fun startNewGame() {
        val randomCategory = wordDictionary.keys.random()
        val wordInfo = wordDictionary[randomCategory]!!.random()

        wordToGuess = wordInfo.word
        wordCategory = randomCategory
        guessedLetters.clear()
        wrongGuesses = 0
        hintsUsed = 0
        hintAvailable = true

        // Always reveal spaces if word has them
        wordToGuess.forEach { if (it == ' ') guessedLetters.add(it) }
    }

    fun guessLetter(letter: Char): Boolean {
        val upperLetter = letter.uppercaseChar()

        if (upperLetter in guessedLetters) {
            return false // Letter already guessed
        }

        guessedLetters.add(upperLetter)

        if (upperLetter !in wordToGuess) {
            wrongGuesses++
            return false
        }

        return true
    }

    fun getHint(): String? {
        if (!hintAvailable || hintsUsed >= maxHints) {
            return null
        }

        hintsUsed++

        // Find a letter that hasn't been guessed yet
        val unguessedLetters = wordToGuess.filter { it !in guessedLetters && it != ' ' }
        if (unguessedLetters.isNotEmpty()) {
            val randomLetter = unguessedLetters.random()
            guessedLetters.add(randomLetter)
            hintAvailable = hintsUsed < maxHints
            return "Hint: The word contains the letter '$randomLetter'"
        }

        hintAvailable = false
        return null
    }

    fun getCurrentWord(): String {
        return wordToGuess.map { letter ->
            if (letter in guessedLetters || letter == ' ') letter else '_'
        }.joinToString(" ")
    }

    fun getWrongGuesses(): Int = wrongGuesses
    fun getMaxWrongGuesses(): Int = maxWrongGuesses
    fun getHintsUsed(): Int = hintsUsed
    fun getMaxHints(): Int = maxHints
    fun isHintAvailable(): Boolean = hintAvailable && hintsUsed < maxHints

    fun getGuessedLetters(): String {
        return guessedLetters.sorted().joinToString(" ")
    }

    fun getCategory(): String {
        return wordCategory
    }

    fun getWordHint(): String {
        return wordDictionary[wordCategory]?.find { it.word == wordToGuess }?.hint ?: ""
    }

    fun isGameWon(): Boolean {
        return wordToGuess.all { it in guessedLetters || it == ' ' }
    }

    fun isGameLost(): Boolean {
        return wrongGuesses >= maxWrongGuesses
    }

    fun isGameOver(): Boolean {
        return isGameWon() || isGameLost()
    }

    fun getWordToGuess(): String {
        return wordToGuess
    }
}