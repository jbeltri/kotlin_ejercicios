import java.awt.BasicStroke
import java.awt.BorderLayout
import java.awt.Color
import java.awt.Cursor
import java.awt.Dimension
import java.awt.Font
import java.awt.FlowLayout
import java.awt.GradientPaint
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import java.awt.GridLayout
import java.awt.Insets
import java.awt.LinearGradientPaint
import java.awt.RenderingHints
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import java.awt.geom.RoundRectangle2D
import javax.swing.BorderFactory
import javax.swing.Box
import javax.swing.BoxLayout
import javax.swing.JButton
import javax.swing.JComboBox
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JTextArea
import javax.swing.JTextField
import javax.swing.SwingUtilities
import javax.swing.UIManager
import javax.swing.border.EmptyBorder
import kotlin.random.Random

private data class TarotCard(
    val name: String,
    val arcana: String,
    val suit: String?,
    val upright: String,
    val reversed: String,
    val keywords: List<String>,
    val accent: Color
)

private data class DrawnCard(
    val card: TarotCard,
    val position: ReadingPosition,
    val reversed: Boolean
) {
    val meaning: String
        get() = if (reversed) card.reversed else card.upright

    val orientation: String
        get() = if (reversed) "Reversed" else "Upright"
}

private data class ReadingPosition(
    val title: String,
    val prompt: String
)

private data class Spread(
    val name: String,
    val positions: List<ReadingPosition>
) {
    override fun toString(): String = name
}

private object Palette {
    val ink = Color(28, 24, 33)
    val night = Color(21, 25, 43)
    val plum = Color(76, 47, 86)
    val teal = Color(42, 98, 105)
    val blue = Color(46, 82, 125)
    val wine = Color(132, 50, 72)
    val gold = Color(217, 176, 92)
    val parchment = Color(244, 233, 211)
    val softPaper = Color(252, 247, 235)
    val muted = Color(104, 93, 101)
}

private object TarotLibrary {
    val spreads = listOf(
        Spread(
            "One Card - Daily Insight",
            listOf(ReadingPosition("The Card", "The clearest message for this moment."))
        ),
        Spread(
            "Three Cards - Path Reading",
            listOf(
                ReadingPosition("Past", "What shaped the situation."),
                ReadingPosition("Present", "What is active now."),
                ReadingPosition("Future", "Where the current path is leading.")
            )
        ),
        Spread(
            "Five Cards - Lantern",
            listOf(
                ReadingPosition("Situation", "The heart of the matter."),
                ReadingPosition("Challenge", "The pressure or friction to address."),
                ReadingPosition("Hidden Influence", "What is not obvious yet."),
                ReadingPosition("Guidance", "The wisest next move."),
                ReadingPosition("Outcome", "The likely result if you follow the guidance.")
            )
        ),
        Spread(
            "Ten Cards - Celtic Cross",
            listOf(
                ReadingPosition("Present", "The current energy around the question."),
                ReadingPosition("Crossing", "The main obstacle or tension."),
                ReadingPosition("Foundation", "The root cause beneath the surface."),
                ReadingPosition("Recent Past", "What is fading but still influential."),
                ReadingPosition("Crowning", "The visible goal, hope, or mental focus."),
                ReadingPosition("Near Future", "What is approaching."),
                ReadingPosition("Self", "Your stance and inner weather."),
                ReadingPosition("Environment", "Outside people, systems, and conditions."),
                ReadingPosition("Hopes and Fears", "The expectation that pulls on the reading."),
                ReadingPosition("Outcome", "The most likely direction from here.")
            )
        )
    )

    val deck: List<TarotCard> = buildList {
        addMajorArcana()
        addMinorArcana()
    }

    private fun MutableList<TarotCard>.addMajorArcana() {
        val majorAccent = Palette.gold
        add(TarotCard("The Fool", "Major Arcana", null, "A fresh beginning asks for trust, curiosity, and a lighter grip on certainty.", "Pause before leaping; innocence becomes risky when it ignores practical signals.", listOf("beginning", "trust", "journey"), majorAccent))
        add(TarotCard("The Magician", "Major Arcana", null, "You have the tools, timing, and focus to turn intention into action.", "Scattered energy or over-control is weakening what could become real.", listOf("skill", "focus", "action"), majorAccent))
        add(TarotCard("The High Priestess", "Major Arcana", null, "Listen to the quiet facts, your intuition, and what has not yet been spoken.", "Something is hidden by avoidance, secrecy, or refusal to trust inner knowledge.", listOf("intuition", "mystery", "silence"), majorAccent))
        add(TarotCard("The Empress", "Major Arcana", null, "Growth comes through care, patience, beauty, and embodied attention.", "Nurture has become depletion, delay, or attachment to comfort over change.", listOf("growth", "care", "abundance"), majorAccent))
        add(TarotCard("The Emperor", "Major Arcana", null, "Structure, boundaries, and steady leadership create the container for progress.", "Control has become rigid, defensive, or too dependent on old rules.", listOf("order", "authority", "boundary"), majorAccent))
        add(TarotCard("The Hierophant", "Major Arcana", null, "Tradition, mentorship, and shared values can guide the next decision.", "Inherited rules may be limiting truth; examine what you obey and why.", listOf("tradition", "teaching", "values"), majorAccent))
        add(TarotCard("The Lovers", "Major Arcana", null, "A meaningful choice requires alignment between desire, values, and commitment.", "Mixed motives, avoidance, or imbalance are clouding connection and choice.", listOf("choice", "union", "values"), majorAccent))
        add(TarotCard("The Chariot", "Major Arcana", null, "Determination wins when emotion and will move in the same direction.", "Pushing harder will not help until the goal and method are brought back into alignment.", listOf("drive", "discipline", "victory"), majorAccent))
        add(TarotCard("Strength", "Major Arcana", null, "Gentle courage, patience, and self-command are stronger than force.", "Confidence is being drained by impatience, shame, or trying to dominate the situation.", listOf("courage", "patience", "heart"), majorAccent))
        add(TarotCard("The Hermit", "Major Arcana", null, "Step back, simplify, and let solitude reveal the honest answer.", "Isolation or overthinking may be keeping useful guidance at a distance.", listOf("reflection", "truth", "solitude"), majorAccent))
        add(TarotCard("Wheel of Fortune", "Major Arcana", null, "A turn in the cycle opens a chance to adapt and move with change.", "Resistance to change or repeating patterns can make the wheel feel stuck.", listOf("cycle", "change", "timing"), majorAccent))
        add(TarotCard("Justice", "Major Arcana", null, "Clarity, accountability, and fair judgment are the medicine now.", "An imbalance, denial, or delayed consequence needs direct correction.", listOf("truth", "balance", "accountability"), majorAccent))
        add(TarotCard("The Hanged Man", "Major Arcana", null, "A new perspective arrives when you stop forcing the old route.", "Waiting has become avoidance; surrender should create insight, not numbness.", listOf("pause", "surrender", "perspective"), majorAccent))
        add(TarotCard("Death", "Major Arcana", null, "A necessary ending clears space for renewal and a cleaner future.", "Clinging to what has ended is slowing the transformation already underway.", listOf("ending", "release", "rebirth"), majorAccent))
        add(TarotCard("Temperance", "Major Arcana", null, "Blend opposites slowly; balance and moderation will restore flow.", "Extremes, rushing, or poor boundaries are disrupting natural harmony.", listOf("balance", "healing", "patience"), majorAccent))
        add(TarotCard("The Devil", "Major Arcana", null, "Name the attachment, fear, or habit honestly so it can lose power.", "Freedom begins as the spell breaks; a binding pattern is ready to loosen.", listOf("attachment", "shadow", "choice"), majorAccent))
        add(TarotCard("The Tower", "Major Arcana", null, "A false structure breaks so truth can stand without decoration.", "The shake-up may be internal or delayed, but the unstable part still needs attention.", listOf("revelation", "breakthrough", "reset"), majorAccent))
        add(TarotCard("The Star", "Major Arcana", null, "Hope returns through honesty, renewal, and a future worth trusting.", "Healing is possible, but faith may need small evidence before it can expand.", listOf("hope", "renewal", "faith"), majorAccent))
        add(TarotCard("The Moon", "Major Arcana", null, "Move gently through uncertainty; dreams and fears are speaking in symbols.", "Confusion is clearing, but do not rush past the lesson it revealed.", listOf("dream", "fear", "intuition"), majorAccent))
        add(TarotCard("The Sun", "Major Arcana", null, "Joy, vitality, and open truth bring warmth to the path ahead.", "Optimism is available, though something may still need confidence or visibility.", listOf("joy", "clarity", "success"), majorAccent))
        add(TarotCard("Judgement", "Major Arcana", null, "A call to rise, review, and choose from a more awake version of yourself.", "Self-doubt or old guilt is delaying a decision that wants release.", listOf("calling", "review", "awakening"), majorAccent))
        add(TarotCard("The World", "Major Arcana", null, "Completion, integration, and earned perspective mark a meaningful threshold.", "A cycle is nearly complete, but loose ends or fear of arrival remain.", listOf("completion", "integration", "arrival"), majorAccent))
    }

    private fun MutableList<TarotCard>.addMinorArcana() {
        addSuit(
            "Wands",
            Palette.wine,
            listOf(
                "creative spark" to "burnout",
                "bold planning" to "hesitation",
                "momentum" to "delays",
                "celebration" to "unstable roots",
                "healthy conflict" to "drama",
                "recognition" to "private doubt",
                "defense" to "fatigue",
                "swift movement" to "misfires",
                "resilience" to "exhaustion",
                "heavy responsibility" to "overload",
                "curious enthusiasm" to "restless energy",
                "brave pursuit" to "reckless speed",
                "confident creation" to "jealousy or insecurity",
                "visionary leadership" to "dominating ambition"
            )
        )
        addSuit(
            "Cups",
            Palette.teal,
            listOf(
                "new feeling" to "closed heart",
                "mutual care" to "emotional mismatch",
                "friendship and joy" to "overindulgence",
                "emotional pause" to "missed offer",
                "grief and regret" to "acceptance",
                "memory and kindness" to "living in the past",
                "many dreams" to "wishful fog",
                "walking away" to "fear of leaving",
                "deep satisfaction" to "surface pleasure",
                "emotional fulfillment" to "family tension",
                "sensitive message" to "immature feeling",
                "romantic movement" to "mixed signals",
                "compassionate depth" to "emotional overwhelm",
                "steady emotional wisdom" to "mood control"
            )
        )
        addSuit(
            "Swords",
            Palette.blue,
            listOf(
                "clear idea" to "confusion",
                "hard choice" to "avoidance",
                "heartache" to "healing begins",
                "rest and recovery" to "mental unrest",
                "hollow victory" to "repair needed",
                "transition" to "resistance",
                "strategy" to "self-deception",
                "mental restriction" to "new perspective",
                "anxiety" to "release from worry",
                "painful ending" to "survival",
                "sharp curiosity" to "gossip or haste",
                "direct action" to "impulsiveness",
                "clear perception" to "cold criticism",
                "disciplined truth" to "rigid judgment"
            )
        )
        addSuit(
            "Pentacles",
            Palette.plum,
            listOf(
                "practical seed" to "missed opportunity",
                "juggling priorities" to "imbalance",
                "skilled collaboration" to "poor teamwork",
                "security" to "scarcity grip",
                "material hardship" to "help arrives",
                "generosity" to "unequal exchange",
                "patient investment" to "impatience",
                "dedicated craft" to "low effort",
                "earned independence" to "self-worth doubts",
                "legacy and stability" to "family strain",
                "student mindset" to "unfocused study",
                "steady progress" to "stagnation",
                "resourceful care" to "work-life imbalance",
                "long-term mastery" to "stubborn materialism"
            )
        )
    }

    private fun MutableList<TarotCard>.addSuit(
        suit: String,
        accent: Color,
        phrases: List<Pair<String, String>>
    ) {
        val ranks = listOf("Ace", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten", "Page", "Knight", "Queen", "King")
        val suitDomain = when (suit) {
            "Wands" -> "energy, desire, courage, and creative fire"
            "Cups" -> "emotion, intuition, relationships, and the heart"
            "Swords" -> "thought, truth, conflict, and communication"
            else -> "work, money, body, resources, and steady growth"
        }

        ranks.zip(phrases).forEach { (rank, meaningPair) ->
            val name = "$rank of $suit"
            add(
                TarotCard(
                    name = name,
                    arcana = "Minor Arcana",
                    suit = suit,
                    upright = "This card highlights ${meaningPair.first} in the realm of $suitDomain.",
                    reversed = "This card asks you to notice ${meaningPair.second} in the realm of $suitDomain.",
                    keywords = meaningPair.first.split(" ").take(3),
                    accent = accent
                )
            )
        }
    }
}

private class TarotFrame : JFrame("Tarot Reader") {
    private val spreadPicker = JComboBox(TarotLibrary.spreads.toTypedArray())
    private val questionField = JTextField()
    private val cardsPanel = JPanel()
    private val readingArea = JTextArea()
    private val statusLabel = JLabel("Choose a spread, ask a question if you like, then draw.")
    private var currentDraw: List<DrawnCard> = emptyList()

    init {
        defaultCloseOperation = EXIT_ON_CLOSE
        minimumSize = Dimension(1040, 720)
        preferredSize = Dimension(1180, 780)
        contentPane = buildContent()
        pack()
        setLocationRelativeTo(null)
        drawReading()
    }

    private fun buildContent(): JPanel {
        val root = JPanel(BorderLayout(18, 18))
        root.border = EmptyBorder(18, 18, 18, 18)
        root.background = Palette.ink

        root.add(HeaderPanel(spreadPicker, questionField, ::drawReading, ::clearReading), BorderLayout.NORTH)
        root.add(buildCenterPanel(), BorderLayout.CENTER)
        root.add(statusLabel.apply {
            foreground = Palette.parchment
            font = Font("Serif", Font.PLAIN, 14)
            border = EmptyBorder(2, 8, 2, 8)
        }, BorderLayout.SOUTH)

        return root
    }

    private fun buildCenterPanel(): JPanel {
        cardsPanel.layout = WrapLayout(FlowLayout.LEFT, 14, 14)
        cardsPanel.background = Palette.ink

        val cardScroller = JScrollPane(cardsPanel)
        cardScroller.border = BorderFactory.createLineBorder(Color(73, 62, 79), 1)
        cardScroller.viewport.background = Palette.ink
        cardScroller.verticalScrollBar.unitIncrement = 18

        readingArea.isEditable = false
        readingArea.lineWrap = true
        readingArea.wrapStyleWord = true
        readingArea.background = Palette.softPaper
        readingArea.foreground = Palette.ink
        readingArea.font = Font("Serif", Font.PLAIN, 17)
        readingArea.margin = Insets(18, 18, 18, 18)

        val readingScroller = JScrollPane(readingArea)
        readingScroller.border = BorderFactory.createLineBorder(Palette.gold, 1)

        val split = JPanel(GridLayout(1, 2, 18, 0))
        split.background = Palette.ink
        split.add(cardScroller)
        split.add(readingScroller)
        return split
    }

    private fun drawReading() {
        val spread = spreadPicker.selectedItem as Spread
        val shuffled = TarotLibrary.deck.shuffled(Random(System.nanoTime()))
        currentDraw = spread.positions.mapIndexed { index, position ->
            DrawnCard(
                card = shuffled[index],
                position = position,
                reversed = Random.nextBoolean()
            )
        }

        cardsPanel.removeAll()
        currentDraw.forEach { drawn ->
            cardsPanel.add(CardView(drawn) {
                readingArea.text = buildCardDetail(it)
                readingArea.caretPosition = 0
            })
        }
        cardsPanel.revalidate()
        cardsPanel.repaint()

        readingArea.text = buildReading(currentDraw, questionField.text.trim())
        readingArea.caretPosition = 0
        statusLabel.text = "Drawn ${currentDraw.size} card${if (currentDraw.size == 1) "" else "s"} from a full 78-card deck."
    }

    private fun clearReading() {
        questionField.text = ""
        cardsPanel.removeAll()
        currentDraw = emptyList()
        readingArea.text = "The table is clear. Choose a spread and draw when ready."
        cardsPanel.revalidate()
        cardsPanel.repaint()
        statusLabel.text = "Cleared."
    }

    private fun buildReading(drawnCards: List<DrawnCard>, question: String): String {
        val builder = StringBuilder()
        builder.appendLine("Tarot Reading")
        builder.appendLine()
        if (question.isNotBlank()) {
            builder.appendLine("Question")
            builder.appendLine(question)
            builder.appendLine()
        }

        drawnCards.forEachIndexed { index, drawn ->
            builder.appendLine("${index + 1}. ${drawn.position.title}: ${drawn.card.name} (${drawn.orientation})")
            builder.appendLine(drawn.position.prompt)
            builder.appendLine(drawn.meaning)
            builder.appendLine("Keywords: ${drawn.card.keywords.joinToString(", ")}")
            builder.appendLine()
        }

        builder.appendLine("Reading Thread")
        builder.appendLine(summarizeReading(drawnCards))
        builder.appendLine()
        builder.appendLine("Practical Advice")
        builder.appendLine(buildAdvice(drawnCards))
        return builder.toString()
    }

    private fun buildCardDetail(drawn: DrawnCard): String {
        return buildString {
            appendLine("${drawn.position.title}: ${drawn.card.name}")
            appendLine(drawn.orientation)
            appendLine()
            appendLine(drawn.position.prompt)
            appendLine()
            appendLine(drawn.meaning)
            appendLine()
            appendLine("Arcana: ${drawn.card.arcana}")
            drawn.card.suit?.let { appendLine("Suit: $it") }
            appendLine("Keywords: ${drawn.card.keywords.joinToString(", ")}")
        }
    }

    private fun summarizeReading(drawnCards: List<DrawnCard>): String {
        if (drawnCards.isEmpty()) {
            return "No cards are on the table yet."
        }

        val majorCount = drawnCards.count { it.card.arcana == "Major Arcana" }
        val reversedCount = drawnCards.count { it.reversed }
        val first = drawnCards.first()
        val last = drawnCards.last()
        val majorPhrase = when {
            majorCount == 0 -> "This reading is practical and close to everyday choices."
            majorCount == drawnCards.size -> "This reading carries a strong turning-point quality."
            else -> "The reading blends daily choices with larger life patterns."
        }
        val reversalPhrase = when {
            reversedCount == 0 -> "The energy is outward and ready to move."
            reversedCount > drawnCards.size / 2 -> "Much of the work is internal, delayed, or asking for adjustment."
            else -> "There is movement available, with a few places that need gentler handling."
        }

        return "$majorPhrase $reversalPhrase The path begins with ${first.card.name.lowercase()} and resolves through ${last.card.name.lowercase()}, so treat the reading as a movement from ${first.card.keywords.first()} toward ${last.card.keywords.first()}."
    }

    private fun buildAdvice(drawnCards: List<DrawnCard>): String {
        val guidanceCard = drawnCards.find { it.position.title.equals("Guidance", ignoreCase = true) }
            ?: drawnCards.find { it.position.title.equals("Outcome", ignoreCase = true) }
            ?: drawnCards.lastOrNull()
            ?: return "Draw cards to receive guidance."

        val action = when (guidanceCard.card.suit) {
            "Wands" -> "Act with courage, but keep your aim specific."
            "Cups" -> "Choose the response that protects emotional honesty."
            "Swords" -> "Name the truth clearly before making the next move."
            "Pentacles" -> "Make the decision concrete: time, money, body, and follow-through matter."
            else -> "Let the larger lesson shape the next practical step."
        }

        val orientation = if (guidanceCard.reversed) {
            "Because the card is reversed, start by correcting the imbalance before forcing progress."
        } else {
            "Because the card is upright, the signal is direct enough to act on."
        }

        return "$action $orientation"
    }
}

private class HeaderPanel(
    private val spreadPicker: JComboBox<Spread>,
    private val questionField: JTextField,
    private val onDraw: () -> Unit,
    private val onClear: () -> Unit
) : JPanel(GridBagLayout()) {
    init {
        border = EmptyBorder(22, 24, 22, 24)
        isOpaque = false

        val title = JLabel("Tarot Reader")
        title.foreground = Palette.parchment
        title.font = Font("Serif", Font.BOLD, 34)

        val subtitle = JLabel("Draw from a full 78-card deck and read the spread.")
        subtitle.foreground = Color(220, 204, 176)
        subtitle.font = Font("SansSerif", Font.PLAIN, 15)

        val drawButton = JButton("Draw Reading")
        drawButton.font = Font("SansSerif", Font.BOLD, 14)
        drawButton.background = Palette.gold
        drawButton.foreground = Palette.ink
        drawButton.cursor = Cursor(Cursor.HAND_CURSOR)
        drawButton.addActionListener { onDraw() }

        val clearButton = JButton("Clear")
        clearButton.font = Font("SansSerif", Font.PLAIN, 14)
        clearButton.background = Color(56, 49, 62)
        clearButton.foreground = Palette.parchment
        clearButton.cursor = Cursor(Cursor.HAND_CURSOR)
        clearButton.addActionListener { onClear() }

        spreadPicker.font = Font("SansSerif", Font.PLAIN, 14)
        spreadPicker.background = Palette.softPaper

        questionField.font = Font("SansSerif", Font.PLAIN, 14)
        questionField.background = Palette.softPaper
        questionField.foreground = Palette.ink
        questionField.caretColor = Palette.ink
        questionField.border = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Palette.gold, 1),
            EmptyBorder(8, 10, 8, 10)
        )

        val controls = JPanel()
        controls.isOpaque = false
        controls.layout = BoxLayout(controls, BoxLayout.X_AXIS)
        controls.add(spreadPicker)
        controls.add(Box.createHorizontalStrut(10))
        controls.add(drawButton)
        controls.add(Box.createHorizontalStrut(8))
        controls.add(clearButton)

        val constraints = GridBagConstraints()
        constraints.gridx = 0
        constraints.gridy = 0
        constraints.weightx = 1.0
        constraints.fill = GridBagConstraints.HORIZONTAL
        constraints.insets = Insets(0, 0, 6, 18)
        add(title, constraints)

        constraints.gridy = 1
        constraints.insets = Insets(0, 0, 16, 18)
        add(subtitle, constraints)

        constraints.gridy = 2
        constraints.insets = Insets(0, 0, 0, 18)
        add(questionField, constraints)

        constraints.gridx = 1
        constraints.gridy = 0
        constraints.gridheight = 3
        constraints.weightx = 0.0
        constraints.fill = GridBagConstraints.NONE
        constraints.anchor = GridBagConstraints.EAST
        constraints.insets = Insets(0, 0, 0, 0)
        add(controls, constraints)
    }

    override fun paintComponent(g: Graphics) {
        val g2 = g.create() as Graphics2D
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g2.paint = LinearGradientPaint(
            0f,
            0f,
            width.toFloat(),
            height.toFloat(),
            floatArrayOf(0f, 0.55f, 1f),
            arrayOf(Color(34, 34, 57), Palette.plum, Color(30, 85, 89))
        )
        g2.fillRoundRect(0, 0, width, height, 18, 18)
        g2.color = Color(255, 232, 171, 70)
        g2.stroke = BasicStroke(2f)
        g2.drawRoundRect(7, 7, width - 15, height - 15, 14, 14)
        g2.dispose()
        super.paintComponent(g)
    }
}

private class CardView(
    private val drawn: DrawnCard,
    private val onSelect: (DrawnCard) -> Unit
) : JPanel() {
    init {
        preferredSize = Dimension(166, 254)
        minimumSize = preferredSize
        maximumSize = preferredSize
        cursor = Cursor(Cursor.HAND_CURSOR)
        toolTipText = "${drawn.position.title}: ${drawn.card.name} (${drawn.orientation})"
        isOpaque = false
        addMouseListener(object : MouseAdapter() {
            override fun mouseClicked(e: MouseEvent) {
                onSelect(drawn)
            }
        })
    }

    override fun paintComponent(g: Graphics) {
        super.paintComponent(g)
        val g2 = g.create() as Graphics2D
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)

        val shadow = RoundRectangle2D.Float(9f, 11f, width - 18f, height - 20f, 22f, 22f)
        g2.color = Color(0, 0, 0, 88)
        g2.fill(shadow)

        val card = RoundRectangle2D.Float(6f, 4f, width - 18f, height - 18f, 22f, 22f)
        g2.paint = GradientPaint(0f, 0f, drawn.card.accent.darker(), width.toFloat(), height.toFloat(), Palette.softPaper)
        g2.fill(card)
        g2.color = Palette.gold
        g2.stroke = BasicStroke(2.2f)
        g2.draw(card)

        val inner = RoundRectangle2D.Float(18f, 18f, width - 42f, height - 46f, 15f, 15f)
        g2.color = Color(255, 250, 232, 205)
        g2.fill(inner)
        g2.color = Color(92, 71, 77, 130)
        g2.stroke = BasicStroke(1.2f)
        g2.draw(inner)

        g2.font = Font("SansSerif", Font.BOLD, 11)
        g2.color = Color(255, 248, 222)
        drawCentered(g2, drawn.position.title.uppercase(), 23)

        g2.font = Font("Serif", Font.BOLD, 19)
        g2.color = Palette.ink
        drawWrappedCentered(g2, drawn.card.name, 52, width - 44, 24)

        g2.font = Font("SansSerif", Font.PLAIN, 12)
        g2.color = Palette.muted
        drawCentered(g2, drawn.orientation, 124)

        drawCardMark(g2)

        g2.font = Font("SansSerif", Font.BOLD, 11)
        g2.color = Palette.ink
        val keywordText = drawn.card.keywords.joinToString(" / ")
        drawWrappedCentered(g2, keywordText, height - 67, width - 44, 16)

        g2.dispose()
    }

    private fun drawCardMark(g2: Graphics2D) {
        val centerX = width / 2
        val centerY = 154
        g2.color = Color(drawn.card.accent.red, drawn.card.accent.green, drawn.card.accent.blue, 185)
        g2.stroke = BasicStroke(2.5f)
        g2.drawOval(centerX - 24, centerY - 24, 48, 48)
        g2.drawLine(centerX - 34, centerY, centerX + 34, centerY)
        g2.drawLine(centerX, centerY - 34, centerX, centerY + 34)
        g2.color = drawn.card.accent.darker()
        g2.fillOval(centerX - 6, centerY - 6, 12, 12)

        val suit = drawn.card.suit ?: "Major"
        g2.font = Font("Serif", Font.BOLD, 14)
        g2.color = Palette.ink
        drawCentered(g2, suit.take(1), centerY + 5)
    }

    private fun drawCentered(g2: Graphics2D, text: String, y: Int) {
        val fm = g2.fontMetrics
        val x = (width - fm.stringWidth(text)) / 2
        g2.drawString(text, x, y)
    }

    private fun drawWrappedCentered(g2: Graphics2D, text: String, top: Int, maxWidth: Int, lineHeight: Int) {
        val fm = g2.fontMetrics
        val lines = wrapText(text, fm, maxWidth)
        lines.forEachIndexed { index, line ->
            val x = (width - fm.stringWidth(line)) / 2
            g2.drawString(line, x, top + index * lineHeight)
        }
    }
}

private class WrapLayout(
    align: Int,
    private val horizontalGap: Int,
    private val verticalGap: Int
) : java.awt.FlowLayout(align, horizontalGap, verticalGap) {
    override fun preferredLayoutSize(target: java.awt.Container): Dimension {
        return layoutSize(target)
    }

    override fun minimumLayoutSize(target: java.awt.Container): Dimension {
        val minimum = layoutSize(target)
        minimum.width -= horizontalGap + 1
        return minimum
    }

    private fun layoutSize(target: java.awt.Container): Dimension {
        synchronized(target.treeLock) {
            val targetWidth = if (target.width > 0) target.width else 520
            val insets = target.insets
            val horizontalInsetsAndGap = insets.left + insets.right + horizontalGap * 2
            val maxWidth = targetWidth - horizontalInsetsAndGap
            val dimension = Dimension(0, 0)
            var rowWidth = 0
            var rowHeight = 0

            for (i in 0 until target.componentCount) {
                val component = target.getComponent(i)
                if (!component.isVisible) {
                    continue
                }

                val size = component.preferredSize
                if (rowWidth + size.width > maxWidth && rowWidth > 0) {
                    addRow(dimension, rowWidth, rowHeight)
                    rowWidth = 0
                    rowHeight = 0
                }

                if (rowWidth != 0) {
                    rowWidth += horizontalGap
                }
                rowWidth += size.width
                rowHeight = maxOf(rowHeight, size.height)
            }
            addRow(dimension, rowWidth, rowHeight)

            dimension.width += horizontalInsetsAndGap
            dimension.height += insets.top + insets.bottom + verticalGap * 2
            return dimension
        }
    }

    private fun addRow(dimension: Dimension, rowWidth: Int, rowHeight: Int) {
        dimension.width = maxOf(dimension.width, rowWidth)
        if (dimension.height > 0) {
            dimension.height += verticalGap
        }
        dimension.height += rowHeight
    }
}

private fun wrapText(text: String, metrics: java.awt.FontMetrics, maxWidth: Int): List<String> {
    val words = text.split(" ")
    val lines = mutableListOf<String>()
    var current = ""

    for (word in words) {
        val candidate = if (current.isEmpty()) word else "$current $word"
        if (metrics.stringWidth(candidate) <= maxWidth) {
            current = candidate
        } else {
            if (current.isNotEmpty()) {
                lines.add(current)
            }
            current = word
        }
    }
    if (current.isNotEmpty()) {
        lines.add(current)
    }
    return lines
}

fun main() {
    SwingUtilities.invokeLater {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName())
        } catch (_: Exception) {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName())
        }
        TarotFrame().isVisible = true
    }
}
