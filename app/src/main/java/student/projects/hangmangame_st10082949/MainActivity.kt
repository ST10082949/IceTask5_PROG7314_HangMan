package student.projects.hangmangame_st10082949

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible

class MainActivity : AppCompatActivity() {

    private lateinit var hangmanGame: HangmanGame
    private lateinit var wordTextView: TextView
    private lateinit var wrongGuessesTextView: TextView
    private lateinit var hintsTextView: TextView
    private lateinit var guessedLettersTextView: TextView
    private lateinit var messageTextView: TextView
    private lateinit var hintMessageTextView: TextView
    private lateinit var wordHintTextView: TextView
    private lateinit var categoryTextView: TextView
    private lateinit var hangmanImageView: ImageView
    private lateinit var keyboardGridLayout: GridLayout
    private lateinit var newGameButton: Button
    private lateinit var hintButton: Button

    private val hangmanDrawables = listOf(
        R.drawable.hangman_0,
        R.drawable.hangman_1,
        R.drawable.hangman_2,
        R.drawable.hangman_3,
        R.drawable.hangman_4,
        R.drawable.hangman_5,
        R.drawable.hangman_6
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initializeViews()
        initializeGame()
        setupKeyboard()
        setupButtons()
    }

    private fun initializeViews() {
        wordTextView = findViewById(R.id.wordTextView)
        wrongGuessesTextView = findViewById(R.id.wrongGuessesTextView)
        hintsTextView = findViewById(R.id.hintsTextView)
        guessedLettersTextView = findViewById(R.id.guessedLettersTextView)
        messageTextView = findViewById(R.id.messageTextView)
        hintMessageTextView = findViewById(R.id.hintMessageTextView)
        wordHintTextView = findViewById(R.id.wordHintTextView)
        categoryTextView = findViewById(R.id.categoryTextView)
        hangmanImageView = findViewById(R.id.hangmanImageView)
        keyboardGridLayout = findViewById(R.id.keyboardGridLayout)
        newGameButton = findViewById(R.id.newGameButton)
        hintButton = findViewById(R.id.hintButton)
    }

    private fun initializeGame() {
        hangmanGame = HangmanGame()
        startNewGame()
    }

    private fun setupKeyboard() {
        val letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"

        keyboardGridLayout.removeAllViews()

        letters.forEach { letter ->
            val button = Button(this).apply {
                text = letter.toString()
                textSize = 12f
                setOnClickListener { onLetterClicked(letter) }
                setPadding(4, 8, 4, 8)
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = GridLayout.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(2, 2, 2, 2)
                }
            }
            keyboardGridLayout.addView(button)
        }
    }

    private fun setupButtons() {
        newGameButton.setOnClickListener {
            startNewGame()
        }

        hintButton.setOnClickListener {
            onHintClicked()
        }
    }

    private fun startNewGame() {
        hangmanGame.startNewGame()
        updateUI()
        messageTextView.text = ""
        messageTextView.setBackgroundColor(Color.TRANSPARENT)
        hintMessageTextView.visibility = TextView.GONE
        wordHintTextView.visibility = TextView.GONE
        enableAllKeyboardButtons(true)

        // Show word hint at the start of the game
        showTemporaryMessage("Hint: ${hangmanGame.getWordHint()}", Color.parseColor("#E3F2FD"), 3000)
    }

    private fun onLetterClicked(letter: Char) {
        if (hangmanGame.isGameOver()) {
            return
        }

        val button = findKeyboardButton(letter)
        button?.isEnabled = false
        button?.setBackgroundColor(Color.LTGRAY)

        val isCorrect = hangmanGame.guessLetter(letter)

        if (!isCorrect) {
            Toast.makeText(this, "Wrong guess!", Toast.LENGTH_SHORT).show()
        }

        updateUI()
        checkGameState()
    }

    private fun onHintClicked() {
        if (hangmanGame.isGameOver()) {
            Toast.makeText(this, "Game is over! Start a new game.", Toast.LENGTH_SHORT).show()
            return
        }

        if (!hangmanGame.isHintAvailable()) {
            Toast.makeText(this, "No hints available!", Toast.LENGTH_SHORT).show()
            return
        }

        val hintResult = hangmanGame.getHint()
        if (hintResult != null) {
            showTemporaryMessage(hintResult, Color.parseColor("#FFF3E0"), 2000)
            updateUI()
            checkGameState()
        } else {
            Toast.makeText(this, "No more hints available!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showTemporaryMessage(message: String, backgroundColor: Int, duration: Long) {
        hintMessageTextView.text = message
        hintMessageTextView.setBackgroundColor(backgroundColor)
        hintMessageTextView.visibility = TextView.VISIBLE

        Handler(Looper.getMainLooper()).postDelayed({
            hintMessageTextView.visibility = TextView.GONE
        }, duration)
    }

    private fun checkGameState() {
        if (hangmanGame.isGameWon()) {
            messageTextView.text = "Congratulations! You won!"
            messageTextView.setBackgroundColor(Color.parseColor("#E8F5E8"))
            messageTextView.setTextColor(Color.GREEN)
            enableAllKeyboardButtons(false)
            hintButton.isEnabled = false
        } else if (hangmanGame.isGameLost()) {
            messageTextView.text = "Game over! The word was: ${hangmanGame.getWordToGuess()}"
            messageTextView.setBackgroundColor(Color.parseColor("#FFEBEE"))
            messageTextView.setTextColor(Color.RED)
            enableAllKeyboardButtons(false)
            hintButton.isEnabled = false

            // Show the word hint when game is lost
            wordHintTextView.text = "Hint: ${hangmanGame.getWordHint()}"
            wordHintTextView.visibility = TextView.VISIBLE
        }
    }

    private fun findKeyboardButton(letter: Char): Button? {
        for (i in 0 until keyboardGridLayout.childCount) {
            val button = keyboardGridLayout.getChildAt(i) as? Button
            if (button?.text?.toString() == letter.toString()) {
                return button
            }
        }
        return null
    }

    private fun enableAllKeyboardButtons(enable: Boolean) {
        for (i in 0 until keyboardGridLayout.childCount) {
            val button = keyboardGridLayout.getChildAt(i) as? Button
            button?.isEnabled = enable
            button?.setBackgroundColor(if (enable) Color.WHITE else Color.LTGRAY)
        }
        hintButton.isEnabled = enable && hangmanGame.isHintAvailable()
    }

    private fun updateUI() {
        // Update word display
        wordTextView.text = hangmanGame.getCurrentWord()

        // Update category
        categoryTextView.text = "Category: ${hangmanGame.getCategory()}"

        // Update wrong guesses count
        wrongGuessesTextView.text =
            "Wrong guesses: ${hangmanGame.getWrongGuesses()}/${hangmanGame.getMaxWrongGuesses()}"

        // Update hints count
        hintsTextView.text =
            "Hints used: ${hangmanGame.getHintsUsed()}/${hangmanGame.getMaxHints()}"

        // Update guessed letters
        val guessedLetters = hangmanGame.getGuessedLetters()
        guessedLettersTextView.text = "Guessed letters: $guessedLetters"

        // Update hangman image
        updateHangmanImage()

        // Update hint button state
        hintButton.isEnabled = hangmanGame.isHintAvailable() && !hangmanGame.isGameOver()
        hintButton.setBackgroundColor(
            if (hintButton.isEnabled) Color.parseColor("#FF9800") else Color.GRAY
        )
    }

    private fun updateHangmanImage() {
        val wrongGuesses = hangmanGame.getWrongGuesses()
        val drawableId = if (wrongGuesses < hangmanDrawables.size) {
            hangmanDrawables[wrongGuesses]
        } else {
            hangmanDrawables.last()
        }
        hangmanImageView.setImageResource(drawableId)
    }
}