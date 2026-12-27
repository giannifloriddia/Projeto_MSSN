package game

import processing.core.PApplet
import setup.IProcessingApp
import java.awt.BorderLayout
import java.awt.Canvas
import java.awt.Color
import java.awt.Component
import java.awt.Dimension
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import java.awt.Insets
import javax.swing.BorderFactory
import javax.swing.BoxLayout
import javax.swing.JButton
import javax.swing.JCheckBox
import javax.swing.JColorChooser
import javax.swing.JComboBox
import javax.swing.JComponent
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JSlider
import javax.swing.JSpinner
import javax.swing.JTabbedPane
import javax.swing.SpinnerNumberModel
import javax.swing.SwingUtilities
import javax.swing.UIManager

/**
 * Embedded Processing sketch: delegates to an IProcessingApp like the old
 * ProcessingSetup, but never calls System.exit so the Swing window survives.
 */
private class EmbeddedSketch(private val app: IProcessingApp) : PApplet() {
    private var lastUpdate = 0

    override fun settings() { size(800, 600) }

    override fun setup() {
        app.setup(this)
        lastUpdate = millis()
    }

    override fun draw() {
        val now = millis()
        val dt = (now - lastUpdate) / 1000f
        lastUpdate = now
        app.draw(this, dt)
    }

    override fun mousePressed() { app.mousePressed(this) }

    override fun keyPressed() { app.keyPressed(this) }

    override fun exit() { noLoop() }

    override fun exitActual() { /* embedded: never System.exit */ }
}

class SimulatorGUI(title: String) {

    interface Ctl {
        fun numValue(): Double
        fun setNum(v: Double)
    }

    private val controls = ArrayList<JComponent>()
    private val ctls = ArrayList<Ctl>()

    private inner class NumCtl(value: Number, min: Number, max: Number, step: Number) : Ctl {
        private val isInt = step is Int
        private val minV = min
        private val maxV = max
        private fun coerced(v: Number): Number =
            if (isInt) v.toInt().coerceIn(minV.toInt(), maxV.toInt())
            else v.toDouble().coerceIn(minV.toDouble(), maxV.toDouble())
        val spinner = JSpinner(
            if (step is Int)
                SpinnerNumberModel(coerced(value).toInt(), min.toInt(), max.toInt(), step)
            else
                SpinnerNumberModel(coerced(value).toDouble(), min.toDouble(), max.toDouble(), step.toDouble())
        )
        val value: Double get() = (spinner.value as Number).toDouble()
        override fun numValue() = value
        override fun setNum(v: Double) { spinner.value = if (isInt) v.toInt() else v }
        init { controls.add(spinner); ctls.add(this) }
    }

    private inner class BoolCtl(initial: Boolean) : Ctl {
        val box = JCheckBox("", initial)
        val value: Boolean get() = box.isSelected
        override fun numValue() = if (value) 1.0 else 0.0
        override fun setNum(v: Double) { box.isSelected = v > 0.5 }
        init { controls.add(box); ctls.add(this) }
    }

    /**
     * Six patch-probability sliders constrained to always sum to 100:
     * moving one redistributes the difference proportionally across the others.
     */
    private inner class ProbSliders(initials: IntArray) {
        private val sliders = Array(initials.size) { JSlider(0, 100, initials[it]) }
        private val labels = Array(initials.size) { JLabel(initials[it].toString()) }
        private val probs = IntArray(initials.size)
        private var updating = false

        val values: IntArray get() = probs.clone()

        fun row(i: Int): JComponent =
            JPanel(BorderLayout(6, 0)).apply {
                add(sliders[i], BorderLayout.CENTER)
                add(labels[i], BorderLayout.EAST)
                controls.add(sliders[i])
            }

        init {
            sliders.forEachIndexed { i, s ->
                s.addChangeListener {
                    if (updating || s.value == probs[i]) return@addChangeListener
                    userChange(i, s.value)
                }
            }
            set(initials)
        }

        private fun userChange(i: Int, newValue: Int) {
            val n = probs.size
            val others = (0 until n).filter { it != i }
            val othersSum = others.sumOf { probs[it] }
            val target = othersSum - (newValue - probs[i])   // what the others must sum to
            val newProbs = IntArray(n)
            newProbs[i] = newValue
            if (othersSum > 0) {
                // scale the others proportionally, then fix rounding with largest remainder
                val scale = target.toDouble() / othersSum
                val floors = IntArray(others.size)
                val frac = DoubleArray(others.size)
                others.forEachIndexed { k, j ->
                    val v = probs[j] * scale
                    floors[k] = v.toInt()
                    frac[k] = v - floors[k]
                }
                var rem = target - floors.sum()
                val order = frac.indices.sortedByDescending { frac[it] }
                var k = 0
                while (rem > 0) { floors[order[k % order.size]]++; rem--; k++ }
                others.forEachIndexed { k2, j -> newProbs[j] = floors[k2] }
            } else {
                // others are all zero: spread the difference evenly
                val base = target / others.size
                var extra = target % others.size
                others.forEach { j ->
                    newProbs[j] = base
                    if (extra > 0) { newProbs[j]++; extra-- }
                }
            }
            push(newProbs)
        }

        private fun push(newProbs: IntArray) {
            updating = true
            for (j in newProbs.indices) {
                probs[j] = newProbs[j]
                sliders[j].value = newProbs[j]
                labels[j].text = newProbs[j].toString()
            }
            updating = false
        }

        fun set(vals: IntArray) {
            val sum = vals.sum().coerceAtLeast(1)
            val exact = DoubleArray(vals.size) { vals[it].toDouble() * 100 / sum }
            val newProbs = IntArray(vals.size) { exact[it].toInt() }
            var rem = 100 - newProbs.sum()
            val order = exact.indices.sortedByDescending { exact[it] - newProbs[it] }
            var k = 0
            while (rem > 0) { newProbs[order[k % order.size]]++; rem--; k++ }
            push(newProbs)
        }
    }

    private inner class ColorCtl(private val rgb: IntArray) : JButton() {
        init {
            background = Color(rgb[0], rgb[1], rgb[2])
            toolTipText = "Click to change color"
            addActionListener {
                val c = JColorChooser.showDialog(this, "Choose color", background) ?: return@addActionListener
                background = c
                rgb[0] = c.red
                rgb[1] = c.green
                rgb[2] = c.blue
            }
            controls.add(this)
        }
    }

    private class Form(title: String) : JPanel(GridBagLayout()) {
        private var y = 0
        init { border = BorderFactory.createTitledBorder(title) }
        fun row(label: String, comp: JComponent) {
            add(JLabel(label), GridBagConstraints().apply {
                gridx = 0; gridy = y; anchor = GridBagConstraints.WEST; insets = Insets(2, 4, 2, 4)
            })
            add(comp, GridBagConstraints().apply {
                gridx = 1; gridy = y; fill = GridBagConstraints.HORIZONTAL; weightx = 1.0; insets = Insets(2, 4, 2, 4)
            })
            y++
        }
    }

    // ---------------- widgets: Simulation tab ----------------
    private val ctlHerons = NumCtl(GameConstants.INIT_HERON_POPULATION, 0, 500, 1)
    private val ctlVipers = NumCtl(GameConstants.INIT_VIPER_POPULATION, 0, 500, 1)
    private val ctlRats = NumCtl(GameConstants.INIT_RAT_POPULATION, 0, 500, 1)
    private val ctlMutationOn = BoolCtl(GameConstants.MUTATION_ON)
    private val ctlCrossover = BoolCtl(GameConstants.CROSSOVER)
    private val ctlMutationRate = NumCtl(GameConstants.MUTATION_RATE.toDouble(), 0.0, 1.0, 0.05)
    private val ctlMutationStd = NumCtl(GameConstants.MUTATION_STD.toDouble(), 0.0, 1.0, 0.05)
    private val ctlInitEnergy = NumCtl(GameConstants.INIT_OBJECT_ENERGY.toDouble(), 0.0, 2000.0, 50.0)
    private val ctlMaxObjects = NumCtl(GameConstants.MAX_NUM_OBJECTS, 10, 1000, 10)
    private val ctlDamageOn = BoolCtl(GameConstants.DAMAGE_ON)
    private val ctlMinSpeed = NumCtl(GameConstants.MIN_SPEED.toDouble(), 0.1, 10.0, 0.1)
    private val ctlMaxSpeed = NumCtl(GameConstants.MAX_SPEED.toDouble(), 0.1, 10.0, 0.1)
    private val ctlMinVisionDist = NumCtl(GameConstants.MIN_VISION_DIST.toDouble(), 0.1, 10.0, 0.1)
    private val ctlMaxVisionDist = NumCtl(GameConstants.MAX_VISION_DIST.toDouble(), 0.1, 10.0, 0.1)
    private val ctlMinVisionAngle = NumCtl(GameConstants.MIN_VISION_ANGLE.toDouble(), 0.05, Math.PI, 0.05)
    private val ctlMaxVisionAngle = NumCtl(GameConstants.MAX_VISION_ANGLE.toDouble(), 0.05, Math.PI, 0.05)
    private val ctlTolerancePenalty = NumCtl(GameConstants.TOLERANCE_SPEED_PENALTY.toDouble(), 0.0, 0.9, 0.05)
    private val ctlMinBehaviorWeight = NumCtl(GameConstants.MIN_BEHAVIOR_WEIGHT.toDouble(), 0.05, 50.0, 0.5)
    private val ctlMaxBehaviorWeight = NumCtl(GameConstants.MAX_BEHAVIOR_WEIGHT.toDouble(), 1.0, 200.0, 5.0)

    // ---------------- widgets: Terrain tab ----------------
    private val probGroup = ProbSliders(intArrayOf(19, 15, 0, 23, 20, 23))
    private val ctlRegenMin = NumCtl(GameConstants.REGENERATION_TIME[0].toDouble(), 1.0, 300.0, 1.0)
    private val ctlRegenMax = NumCtl(GameConstants.REGENERATION_TIME[1].toDouble(), 1.0, 300.0, 1.0)
    private val ctlNRows = NumCtl(GameConstants.NROWS, 20, 200, 5)
    private val ctlNCols = NumCtl(GameConstants.NCOLS, 20, 250, 5)
    private val ctlRadius = NumCtl(GameConstants.radius, 1, 5, 1)

    // ---------------- widgets: Species tab ----------------
    private val ctlObjectSize = NumCtl(GameConstants.OBJECT_SIZE.toDouble(), 0.05, 1.0, 0.05)
    private val ctlObjectMass = NumCtl(GameConstants.OBJECT_MASS.toDouble(), 0.1, 10.0, 0.1)
    private val ctlEatGrass = NumCtl(GameConstants.ENERGY_EAT_GRASS.toDouble(), 0.0, 500.0, 5.0)
    private val ctlEatEgg = NumCtl(GameConstants.ENERGY_EAT_EGG.toDouble(), 0.0, 500.0, 5.0)
    private val ctlEatRat = NumCtl(GameConstants.ENERGY_EAT_RAT.toDouble(), 0.0, 500.0, 5.0)
    private val ctlEatViper = NumCtl(GameConstants.ENERGY_EAT_VIPER.toDouble(), 0.0, 500.0, 5.0)
    private val ctlReproThreshold = NumCtl(GameConstants.REPRO_ENERGY_THRESHOLD.toDouble(), 0.0, 2000.0, 25.0)
    private val ctlReproCost = NumCtl(GameConstants.REPRO_ENERGY_COST.toDouble(), 0.0, 1000.0, 25.0)
    private val ctlReproCooldown = NumCtl(GameConstants.REPRO_COOLDOWN.toDouble(), 0.0, 60.0, 1.0)
    private val ctlProbLayEgg = NumCtl(GameConstants.PROB_LAY_EGG.toDouble(), 0.0, 1.0, 0.05)
    private val ctlMaxEggs = NumCtl(GameConstants.MAX_NUM_EGGS, 0, 500, 10)
    private val ctlTimeToHatch = NumCtl(GameConstants.TIME_TO_HATCH / 1000.0, 0.5, 120.0, 0.5)
    private val ctlMatingRadius = NumCtl(GameConstants.MATING_RADIUS.toDouble(), 0.2, 10.0, 0.2)
    private val ctlHeronWaterDrain = NumCtl(GameConstants.HERON_WATER_DRAIN.toDouble(), 0.0, 100.0, 1.0)
    private val ctlViperGrassDrain = NumCtl(GameConstants.VIPER_GRASS_DRAIN.toDouble(), 0.0, 100.0, 1.0)
    private val ctlViperBaskingGain = NumCtl(GameConstants.VIPER_ROCK_BASKING_GAIN.toDouble(), 0.0, 100.0, 1.0)
    private val ctlViperBaskingCap = NumCtl(GameConstants.VIPER_BASKING_CAP.toDouble(), 0.0, 900.0, 50.0)
    private val ctlRatRockDrain = NumCtl(GameConstants.RAT_ROCK_DRAIN.toDouble(), 0.0, 100.0, 1.0)
    private val ctlHazardDrain = NumCtl(GameConstants.HAZARD_NONLETHAL_DRAIN.toDouble(), 0.0, 200.0, 5.0)
    private val ctlBaseMetabolic = NumCtl(GameConstants.BASE_METABOLIC_COST.toDouble(), 0.0, 50.0, 0.5)
    private val ctlSpeedWeight = NumCtl(GameConstants.SPEED_ENERGY_WEIGHT.toDouble(), 0.0, 50.0, 0.5)
    private val ctlVisionWeight = NumCtl(GameConstants.VISION_ENERGY_WEIGHT.toDouble(), 0.0, 50.0, 0.5)
    private val ctlWeightWander = NumCtl(GameConstants.WEIGHT_WANDER.toDouble(), 0.0, 100.0, 1.0)
    private val ctlWeightPursuit = NumCtl(GameConstants.WEIGHT_PURSUIT.toDouble(), 0.0, 100.0, 1.0)
    private val ctlWeightSeek = NumCtl(GameConstants.WEIGHT_SEEK.toDouble(), 0.0, 100.0, 1.0)
    private val ctlWeightEvade = NumCtl(GameConstants.WEIGHT_EVADE.toDouble(), 0.0, 100.0, 1.0)
    private val ctlWeightAvoid = NumCtl(GameConstants.WEIGHT_AVOID_OBSTACLE.toDouble(), 0.0, 100.0, 1.0)

    // ---------------- presets ----------------
    private var defaults: List<Double> = emptyList()
    private var defaultProbs: IntArray = IntArray(6)

    private fun restoreDefaults() {
        ctls.forEachIndexed { i, c -> c.setNum(defaults[i]) }
        probGroup.set(defaultProbs)
    }

    private val presets: Map<String, () -> Unit> = linkedMapOf(
        "Default" to { restoreDefaults() },
        "Baseline (no mutation, no damage)" to {
            restoreDefaults(); ctlMutationOn.setNum(0.0); ctlDamageOn.setNum(0.0)
        },
        "High predation" to {
            restoreDefaults()
            ctlEatRat.setNum(300.0); ctlEatViper.setNum(360.0); ctlWeightPursuit.setNum(12.0)
        },
        "Islands" to {
            restoreDefaults()
            probGroup.set(intArrayOf(40, 10, 0, 25, 15, 10))
        }
    )

    // ---------------- frame pieces ----------------
    private val frame = JFrame(title)
    private val viewPanel = JPanel(GridBagLayout()).apply { background = Color(220, 220, 220) }
    private val placeholder = JLabel("Start a simulation to view the world", JLabel.CENTER).apply { foreground = Color(30, 30, 30) }
    private val startBtn = JButton("Start")
    private val stopBtn = JButton("Stop").apply { isEnabled = false }
    private val speedOptions = arrayOf("Paused (0x)", "1x", "2x", "4x", "8x")
    private val speedValues = intArrayOf(0, 1, 2, 4, 8)
    private val speedCombo = JComboBox(speedOptions).apply { selectedIndex = 1 }
    private var syncingSpeed = false
    private val statusLabel = JLabel("Configure the parameters and press Start.", JLabel.CENTER)
    private val debugHintLabel = JLabel(
        "Debug & Controls (click map first):  [V] Vision targets  |  [B] Mating radius  |  [Space] Pause  |  [1/2/4/8] Speed",
        JLabel.CENTER
    ).apply {
        border = BorderFactory.createEmptyBorder(6, 8, 6, 8)
        foreground = Color(55, 55, 55)
    }
    private val presetCombo = JComboBox(presets.keys.toTypedArray()).also { controls.add(it) }
    private var sketch: EmbeddedSketch? = null

    init {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName())
        } catch (_: Exception) { }
        viewPanel.add(placeholder)
        viewPanel.preferredSize = Dimension(830, 620)
        startBtn.addActionListener { if (sketch == null) onStart() }
        stopBtn.addActionListener { if (sketch != null) onStop() }
        speedCombo.addActionListener {
            if (!syncingSpeed) {
                GameConstants.SIM_SPEED = speedValues[speedCombo.selectedIndex]
            }
        }
        presetCombo.addActionListener { applyPreset(presetCombo.selectedItem as String) }
        frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        frame.contentPane.add(buildLeft(), BorderLayout.WEST)
        val rightPanel = JPanel(BorderLayout()).apply {
            add(viewPanel, BorderLayout.CENTER)
            add(debugHintLabel, BorderLayout.SOUTH)
        }
        frame.contentPane.add(rightPanel, BorderLayout.CENTER)
    }

    fun show() {
        defaults = ctls.map { it.numValue() }  // snapshot code defaults before any user edit
        defaultProbs = probGroup.values
        frame.pack()
        frame.setLocationRelativeTo(null)
        frame.isVisible = true
    }

    // ---------------- layout ----------------

    private fun stack(vararg parts: JComponent): JComponent {
        val p = JPanel()
        p.layout = BoxLayout(p, BoxLayout.Y_AXIS)
        parts.forEach { it.alignmentX = Component.LEFT_ALIGNMENT; p.add(it) }
        return p
    }

    private fun tab(basic: JComponent, advanced: JComponent): JComponent {
        val toggle = JCheckBox("Show advanced settings").apply { controls.add(this) }
        advanced.isVisible = false
        toggle.addActionListener { advanced.isVisible = toggle.isSelected }
        return JScrollPane(stack(basic, toggle, advanced))
    }

    private fun simulationBasic() = stack(
        Form("Initial populations").apply {
            row("Herons", ctlHerons.spinner)
            row("Vipers", ctlVipers.spinner)
            row("Rats", ctlRats.spinner)
        },
        Form("Mutation & Crossover").apply {
            row("Mutation enabled", ctlMutationOn.box)
            row("Crossover enabled", ctlCrossover.box)
            row("Rate per gene", ctlMutationRate.spinner)
            row("Gaussian std (sigma)", ctlMutationStd.spinner)
        },
        Form("Energy & capacity").apply {
            row("Initial object energy", ctlInitEnergy.spinner)
            row("Max objects", ctlMaxObjects.spinner)
            row("Terrain damage enabled", ctlDamageOn.box)
        }
    )

    private fun simulationAdvanced() = stack(
        Form("Genome limits (clamping)").apply {
            row("Min speed", ctlMinSpeed.spinner)
            row("Max speed", ctlMaxSpeed.spinner)
            row("Min vision distance", ctlMinVisionDist.spinner)
            row("Max vision distance", ctlMaxVisionDist.spinner)
            row("Min vision angle (rad)", ctlMinVisionAngle.spinner)
            row("Max vision angle (rad)", ctlMaxVisionAngle.spinner)
            row("Tolerance speed penalty", ctlTolerancePenalty.spinner)
            row("Min behavior weight", ctlMinBehaviorWeight.spinner)
            row("Max behavior weight", ctlMaxBehaviorWeight.spinner)
        }
    )

    private fun terrainBasic() = stack(
        Form("Patch probabilities (%) - always sum to 100").apply {
            row("Water", probGroup.row(0))
            row("Obstacles", probGroup.row(1))
            row("Fertile", probGroup.row(2))
            row("Grass", probGroup.row(3))
            row("Rocks", probGroup.row(4))
            row("Unfertile", probGroup.row(5))
        },
        Form("Grass regeneration (seconds)").apply {
            row("Min", ctlRegenMin.spinner)
            row("Max", ctlRegenMax.spinner)
        }
    )

    private fun terrainAdvanced() = stack(
        Form("Grid").apply {
            row("Rows", ctlNRows.spinner)
            row("Columns", ctlNCols.spinner)
            row("Smoothing radius", ctlRadius.spinner)
        },
        Form("Terrain colors").apply {
            row("Water", ColorCtl(GameConstants.TERRAIN_COLORS[0]))
            row("Obstacles", ColorCtl(GameConstants.TERRAIN_COLORS[1]))
            row("Fertile", ColorCtl(GameConstants.TERRAIN_COLORS[2]))
            row("Grass", ColorCtl(GameConstants.TERRAIN_COLORS[3]))
            row("Rocks", ColorCtl(GameConstants.TERRAIN_COLORS[4]))
            row("Unfertile", ColorCtl(GameConstants.TERRAIN_COLORS[5]))
        }
    )

    private fun speciesBasic() = stack(
        Form("Appearance").apply {
            row("Object size", ctlObjectSize.spinner)
            row("Object mass", ctlObjectMass.spinner)
        }
    )

    private fun speciesAdvanced() = stack(
        Form("Energy gains (feeding / predation)").apply {
            row("Eat grass", ctlEatGrass.spinner)
            row("Eat egg", ctlEatEgg.spinner)
            row("Eat rat", ctlEatRat.spinner)
            row("Eat viper", ctlEatViper.spinner)
        },
        Form("Reproduction").apply {
            row("Energy threshold", ctlReproThreshold.spinner)
            row("Energy cost", ctlReproCost.spinner)
            row("Cooldown (s)", ctlReproCooldown.spinner)
            row("Mating radius", ctlMatingRadius.spinner)
            row("Prob. lay egg / s", ctlProbLayEgg.spinner)
            row("Max eggs", ctlMaxEggs.spinner)
            row("Time to hatch (s)", ctlTimeToHatch.spinner)
        },
        Form("Terrain effects per second").apply {
            row("Heron water drain", ctlHeronWaterDrain.spinner)
            row("Viper grass drain", ctlViperGrassDrain.spinner)
            row("Viper rock basking gain", ctlViperBaskingGain.spinner)
            row("Viper basking cap", ctlViperBaskingCap.spinner)
            row("Rat rock drain", ctlRatRockDrain.spinner)
            row("Hazard drain", ctlHazardDrain.spinner)
        },
        Form("Metabolism").apply {
            row("Base cost / s", ctlBaseMetabolic.spinner)
            row("Speed weight (w_v)", ctlSpeedWeight.spinner)
            row("Vision weight (w_s)", ctlVisionWeight.spinner)
        },
        Form("Steering weights").apply {
            row("Wander", ctlWeightWander.spinner)
            row("Pursuit", ctlWeightPursuit.spinner)
            row("Seek", ctlWeightSeek.spinner)
            row("Evade", ctlWeightEvade.spinner)
            row("Avoid obstacle", ctlWeightAvoid.spinner)
        }
    )

    private fun buildLeft(): JComponent {
        val tabs = JTabbedPane().apply {
            addTab("Simulation", tab(simulationBasic(), simulationAdvanced()))
            addTab("Terrain", tab(terrainBasic(), terrainAdvanced()))
            addTab("Species", tab(speciesBasic(), speciesAdvanced()))
        }
        val top = JPanel().apply {
            add(JLabel("Preset:"))
            add(presetCombo)
        }
        val bottom = JPanel(BorderLayout())
        bottom.add(JPanel().apply {
            add(startBtn); add(stopBtn); add(JLabel("Speed:")); add(speedCombo)
        }, BorderLayout.CENTER)
        bottom.add(statusLabel, BorderLayout.SOUTH)
        val left = JPanel(BorderLayout(8, 8))
        left.add(top, BorderLayout.NORTH)
        left.add(tabs, BorderLayout.CENTER)
        left.add(bottom, BorderLayout.SOUTH)
        left.preferredSize = Dimension(430, 640)
        return left
    }

    // ---------------- behaviour ----------------

    private fun applyPreset(name: String) { presets[name]?.invoke() }

    private fun applyConfig() {
        GameConstants.INIT_HERON_POPULATION = ctlHerons.value.toInt()
        GameConstants.INIT_VIPER_POPULATION = ctlVipers.value.toInt()
        GameConstants.INIT_RAT_POPULATION = ctlRats.value.toInt()
        GameConstants.MUTATION_ON = ctlMutationOn.value
        GameConstants.CROSSOVER = ctlCrossover.value
        GameConstants.MUTATION_RATE = ctlMutationRate.value.toFloat()
        GameConstants.MUTATION_STD = ctlMutationStd.value.toFloat()
        GameConstants.INIT_OBJECT_ENERGY = ctlInitEnergy.value.toFloat()
        GameConstants.MAX_NUM_OBJECTS = ctlMaxObjects.value.toInt()
        GameConstants.DAMAGE_ON = ctlDamageOn.value
        GameConstants.MIN_SPEED = ctlMinSpeed.value.toFloat()
        GameConstants.MAX_SPEED = ctlMaxSpeed.value.toFloat()
        GameConstants.MIN_VISION_DIST = ctlMinVisionDist.value.toFloat()
        GameConstants.MAX_VISION_DIST = ctlMaxVisionDist.value.toFloat()
        GameConstants.MIN_VISION_ANGLE = ctlMinVisionAngle.value.toFloat()
        GameConstants.MAX_VISION_ANGLE = ctlMaxVisionAngle.value.toFloat()
        GameConstants.TOLERANCE_SPEED_PENALTY = ctlTolerancePenalty.value.toFloat()
        GameConstants.MIN_BEHAVIOR_WEIGHT = ctlMinBehaviorWeight.value.toFloat()
        GameConstants.MAX_BEHAVIOR_WEIGHT = ctlMaxBehaviorWeight.value.toFloat()

        val probs = probGroup.values
        for (i in probs.indices) GameConstants.PATCH_TYPE_PROB[i] = probs[i] / 100.0
        GameConstants.REGENERATION_TIME[0] = ctlRegenMin.value.toFloat()
        GameConstants.REGENERATION_TIME[1] = ctlRegenMax.value.toFloat()
        GameConstants.NROWS = ctlNRows.value.toInt()
        GameConstants.NCOLS = ctlNCols.value.toInt()
        GameConstants.radius = ctlRadius.value.toInt()

        GameConstants.OBJECT_SIZE = ctlObjectSize.value.toFloat()
        GameConstants.OBJECT_MASS = ctlObjectMass.value.toFloat()
        GameConstants.ENERGY_EAT_GRASS = ctlEatGrass.value.toFloat()
        GameConstants.ENERGY_EAT_EGG = ctlEatEgg.value.toFloat()
        GameConstants.ENERGY_EAT_RAT = ctlEatRat.value.toFloat()
        GameConstants.ENERGY_EAT_VIPER = ctlEatViper.value.toFloat()
        GameConstants.REPRO_ENERGY_THRESHOLD = ctlReproThreshold.value.toFloat()
        GameConstants.REPRO_ENERGY_COST = ctlReproCost.value.toFloat()
        GameConstants.REPRO_COOLDOWN = ctlReproCooldown.value.toFloat()
        GameConstants.PROB_LAY_EGG = ctlProbLayEgg.value.toFloat()
        GameConstants.MAX_NUM_EGGS = ctlMaxEggs.value.toInt()
        GameConstants.TIME_TO_HATCH = (ctlTimeToHatch.value * 1000).toLong()
        GameConstants.MATING_RADIUS = ctlMatingRadius.value.toFloat()
        GameConstants.HERON_WATER_DRAIN = ctlHeronWaterDrain.value.toFloat()
        GameConstants.VIPER_GRASS_DRAIN = ctlViperGrassDrain.value.toFloat()
        GameConstants.VIPER_ROCK_BASKING_GAIN = ctlViperBaskingGain.value.toFloat()
        GameConstants.VIPER_BASKING_CAP = ctlViperBaskingCap.value.toFloat()
        GameConstants.RAT_ROCK_DRAIN = ctlRatRockDrain.value.toFloat()
        GameConstants.HAZARD_NONLETHAL_DRAIN = ctlHazardDrain.value.toFloat()
        GameConstants.BASE_METABOLIC_COST = ctlBaseMetabolic.value.toFloat()
        GameConstants.SPEED_ENERGY_WEIGHT = ctlSpeedWeight.value.toFloat()
        GameConstants.VISION_ENERGY_WEIGHT = ctlVisionWeight.value.toFloat()
        GameConstants.WEIGHT_WANDER = ctlWeightWander.value.toFloat()
        GameConstants.WEIGHT_PURSUIT = ctlWeightPursuit.value.toFloat()
        GameConstants.WEIGHT_SEEK = ctlWeightSeek.value.toFloat()
        GameConstants.WEIGHT_EVADE = ctlWeightEvade.value.toFloat()
        GameConstants.WEIGHT_AVOID_OBSTACLE = ctlWeightAvoid.value.toFloat()
    }

    private fun setRunning(running: Boolean) {
        controls.forEach { it.isEnabled = !running }
        startBtn.isEnabled = !running
        stopBtn.isEnabled = running
    }

    private fun stopSimulation() {
        sketch?.let { runCatching { it.noLoop(); it.dispose() } }
        sketch = null
        viewPanel.removeAll()
        viewPanel.add(placeholder)
        viewPanel.revalidate()
        viewPanel.repaint()
    }

    private fun syncSpeedCombo() {
        SwingUtilities.invokeLater {
            val idx = speedValues.indexOf(GameConstants.SIM_SPEED)
            if (idx >= 0) {
                syncingSpeed = true
                speedCombo.selectedIndex = idx
                syncingSpeed = false
            }
        }
    }

    private fun onStart() {
        applyConfig()
        if (speedCombo.selectedIndex == 0) {
            syncingSpeed = true
            speedCombo.selectedIndex = 1
            syncingSpeed = false
        }
        GameConstants.SIM_SPEED = speedValues[speedCombo.selectedIndex]
        setRunning(true)
        statusLabel.text = "Simulation running - press Stop to reconfigure."
        val gameApp = GameApp().apply { setOnSpeedChanged { syncSpeedCombo() } }
        val sk = EmbeddedSketch(gameApp)
        sketch = sk
        Thread({
            PApplet.runSketch(arrayOf("EmbeddedSketch"), sk)
            var canvas: Canvas? = null
            val deadline = System.currentTimeMillis() + 20000
            while (System.currentTimeMillis() < deadline) {
                val native = sk.surface?.native
                if (native is Canvas) { canvas = native; break }
                Thread.sleep(50)
            }
            val c = canvas
            if (c == null) {
                SwingUtilities.invokeLater {
                    stopSimulation()
                    statusLabel.text = "Failed to start the simulation."
                }
                return@Thread
            }
            SwingUtilities.invokeLater {
                val stray = SwingUtilities.getWindowAncestor(c)
                viewPanel.removeAll()
                viewPanel.add(c)
                viewPanel.revalidate()
                viewPanel.repaint()
                stray?.dispose()
                c.requestFocusInWindow()
            }
        }, "sim-launcher").apply { isDaemon = true }.start()
    }

    private fun onStop() {
        stopSimulation()
        setRunning(false)
        statusLabel.text = "Simulation stopped."
    }
}
