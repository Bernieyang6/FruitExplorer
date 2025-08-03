package com.example.fruitexplorer

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.view.animation.BounceInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2

// 数据类定义
data class Fruit(
    val id: Int,
    val nameEn: String,
    val nameZh: String,
    val imageName: String,
    val level: Level
)

enum class Level {
    LEVEL2, LEVEL3, LEVEL4
}

enum class WordCategory {
    FRUIT, ANIMAL, COLOR, NUMBER
}

class MainActivity : AppCompatActivity() {

    // 欢迎界面
    private lateinit var welcomeScreen: View
    private var isWelcomeScreenShown = false

    // UI 布局
    private lateinit var languageSelectionLayout: View
    private lateinit var levelSelectionLayout: View
    private lateinit var categorySelectionLayout: View
    private lateinit var modeSelectionLayout: View
    private lateinit var quantitySelectionLayout: View
    private lateinit var manualSelectionLayout: View
    private lateinit var learningLayout: View
    private lateinit var completionLayout: View

    // 语言选择界面
    private lateinit var btnChinese: Button
    private lateinit var btnEnglish: Button

    // 难度选择界面
    private lateinit var tvLevelTitle: TextView
    private lateinit var btnLevel2: Button
    private lateinit var btnLevel3: Button
    private lateinit var btnLevel4: Button
    private lateinit var btnBackToLanguage: Button

    // 单词类型选择界面
    private lateinit var tvCategoryTitle: TextView
    private lateinit var btnFruit: Button
    private lateinit var btnAnimal: Button
    private lateinit var btnColor: Button
    private lateinit var btnNumber: Button
    private lateinit var btnBackToLevel: Button

    // 学习模式选择界面
    private lateinit var tvModeTitle: TextView
    private lateinit var btnRandomMode: Button
    private lateinit var btnManualMode: Button
    private lateinit var btnBackToCategory: Button

    // 数量选择界面
    private lateinit var tvQuantityTitle: TextView
    private lateinit var btn10Words: Button
    private lateinit var btn20Words: Button
    private lateinit var btn30Words: Button
    private lateinit var btnAllWords: Button
    private lateinit var btnBackToMode: Button

    // 手动选择界面
    private lateinit var tvManualTitle: TextView
    private lateinit var recyclerViewWords: RecyclerView
    private lateinit var btnConfirmSelection: Button
    private lateinit var btnBackToModeFromManual: Button

    // 学习界面
    private lateinit var viewPager: ViewPager2
    private lateinit var btnKnow: Button
    private lateinit var btnDontKnow: Button
    private lateinit var btnBackToMenu: Button
    private lateinit var tvProgress: TextView
    private lateinit var tvMistakes: TextView
    private lateinit var tvLevelInfo: TextView

    // 完成界面
    private lateinit var btnRestart: Button
    private lateinit var btnBackToHome: Button
    private lateinit var btnPracticeWrong: Button
    private lateinit var tvFinalScore: TextView
    private lateinit var tvFinalMistakes: TextView

    // 应用状态
    private var selectedLanguage = ""
    private var selectedLevel: Level? = null
    private var selectedCategory: WordCategory? = null
    private var selectedMode = "" // "random" or "manual"
    private var selectedQuantity = 0
    private var selectedWords = mutableListOf<Fruit>()
    private var currentFruits = listOf<Fruit>()
    private var currentPosition = 0
    private var mistakeCount = 0

    // 追踪错误的水果
    private var wrongFruits = mutableListOf<Fruit>()
    private var isPracticingWrong = false

    // 完整的水果数据库
    private val allFruits = listOf(
        // 2阶 (10种)
        Fruit(1, "Apple", "苹果", "apple", Level.LEVEL2),
        Fruit(2, "Banana", "香蕉", "banana", Level.LEVEL2),
        Fruit(3, "Orange", "橙子", "orange", Level.LEVEL2),
        Fruit(4, "Grape", "葡萄", "grape", Level.LEVEL2),
        Fruit(5, "Watermelon", "西瓜", "watermelon", Level.LEVEL2),
        Fruit(6, "Strawberry", "草莓", "strawberry", Level.LEVEL2),
        Fruit(7, "Pineapple", "菠萝", "pineapple", Level.LEVEL2),
        Fruit(8, "Pear", "梨", "pear", Level.LEVEL2),
        Fruit(9, "Mango", "芒果", "mango", Level.LEVEL2),
        Fruit(10, "Peach", "桃子", "peach", Level.LEVEL2),

        // 3阶 (6种)
        Fruit(11, "Kiwi", "猕猴桃", "kiwi", Level.LEVEL3),
        Fruit(12, "Coconut", "椰子", "coconut", Level.LEVEL3),
        Fruit(13, "Lemon", "柠檬", "lemon", Level.LEVEL3),
        Fruit(14, "Papaya", "木瓜", "papaya", Level.LEVEL3),
        Fruit(15, "Dragon Fruit", "火龙果", "dragonfruit", Level.LEVEL3),
        Fruit(16, "Pomegranate", "石榴", "pomegranate", Level.LEVEL3),

        // 4阶 (8种)
        Fruit(17, "Durian", "榴莲", "durian", Level.LEVEL4),
        Fruit(18, "Starfruit", "杨桃", "starfruit", Level.LEVEL4),
        Fruit(19, "Rambutan", "红毛丹", "rambutan", Level.LEVEL4),
        Fruit(20, "Persimmon", "柿子", "persimmon", Level.LEVEL4),
        Fruit(21, "Jackfruit", "菠萝蜜", "jackfruit", Level.LEVEL4),
        Fruit(22, "Longan", "龙眼", "longan", Level.LEVEL4),
        Fruit(23, "Lychee", "荔枝", "lychee", Level.LEVEL4),
        Fruit(24, "Passion Fruit", "百香果", "passionfruit", Level.LEVEL4)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setupFullScreenMode()
        initViews()
        setupListeners()

        // 显示欢迎界面
        showWelcomeScreen()
    }

    private fun setupFullScreenMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            val controller = window.insetsController
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_FULLSCREEN or
                            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            setupFullScreenMode()
        }
    }

    private fun initViews() {
        // 欢迎界面
        welcomeScreen = findViewById(R.id.welcome_screen)

        // 布局
        languageSelectionLayout = findViewById(R.id.language_selection_layout)
        levelSelectionLayout = findViewById(R.id.level_selection_layout)
        categorySelectionLayout = findViewById(R.id.category_selection_layout)
        modeSelectionLayout = findViewById(R.id.mode_selection_layout)
        quantitySelectionLayout = findViewById(R.id.quantity_selection_layout)
        manualSelectionLayout = findViewById(R.id.manual_selection_layout)
        learningLayout = findViewById(R.id.learning_layout)
        completionLayout = findViewById(R.id.completion_layout)

        // 语言选择
        btnChinese = findViewById(R.id.btn_chinese)
        btnEnglish = findViewById(R.id.btn_english)

        // 难度选择
        tvLevelTitle = findViewById(R.id.tv_level_title)
        btnLevel2 = findViewById(R.id.btn_level2)
        btnLevel3 = findViewById(R.id.btn_level3)
        btnLevel4 = findViewById(R.id.btn_level4)
        btnBackToLanguage = findViewById(R.id.btn_back_to_language)

        // 单词类型选择
        tvCategoryTitle = findViewById(R.id.tv_category_title)
        btnFruit = findViewById(R.id.btn_fruit)
        btnAnimal = findViewById(R.id.btn_animal)
        btnColor = findViewById(R.id.btn_color)
        btnNumber = findViewById(R.id.btn_number)
        btnBackToLevel = findViewById(R.id.btn_back_to_level)

        // 学习模式选择
        tvModeTitle = findViewById(R.id.tv_mode_title)
        btnRandomMode = findViewById(R.id.btn_random_mode)
        btnManualMode = findViewById(R.id.btn_manual_mode)
        btnBackToCategory = findViewById(R.id.btn_back_to_category)

        // 数量选择
        tvQuantityTitle = findViewById(R.id.tv_quantity_title)
        btn10Words = findViewById(R.id.btn_10_words)
        btn20Words = findViewById(R.id.btn_20_words)
        btn30Words = findViewById(R.id.btn_30_words)
        btnAllWords = findViewById(R.id.btn_all_words)
        btnBackToMode = findViewById(R.id.btn_back_to_mode)

        // 手动选择
        tvManualTitle = findViewById(R.id.tv_manual_title)
        recyclerViewWords = findViewById(R.id.recycler_view_words)
        btnConfirmSelection = findViewById(R.id.btn_confirm_selection)
        btnBackToModeFromManual = findViewById(R.id.btn_back_to_mode_from_manual)

        // 学习界面
        viewPager = findViewById(R.id.view_pager)
        btnKnow = findViewById(R.id.btn_know)
        btnDontKnow = findViewById(R.id.btn_dont_know)
        btnBackToMenu = findViewById(R.id.btn_back_to_menu)
        tvProgress = findViewById(R.id.tv_progress)
        tvMistakes = findViewById(R.id.tv_mistakes)
        tvLevelInfo = findViewById(R.id.tv_level_info)

        // 完成界面
        btnRestart = findViewById(R.id.btn_restart)
        btnBackToHome = findViewById(R.id.btn_back_to_home)
        btnPracticeWrong = findViewById(R.id.btn_practice_wrong)
        tvFinalScore = findViewById(R.id.tv_final_score)
        tvFinalMistakes = findViewById(R.id.tv_final_mistakes)
    }

    private fun setupListeners() {
        // 欢迎界面进入按钮
        val enterButton = findViewById<View>(R.id.enter_button_card)
        enterButton.setOnClickListener {
            hideWelcomeScreen()
        }

        // 语言选择
        btnChinese.setOnClickListener {
            selectedLanguage = "zh"
            showLevelSelection()
        }

        btnEnglish.setOnClickListener {
            selectedLanguage = "en"
            showLevelSelection()
        }

        // 难度选择
        btnLevel2.setOnClickListener {
            selectedLevel = Level.LEVEL2
            showCategorySelection()
        }

        btnLevel3.setOnClickListener {
            selectedLevel = Level.LEVEL3
            showCategorySelection()
        }

        btnLevel4.setOnClickListener {
            selectedLevel = Level.LEVEL4
            showCategorySelection()
        }

        btnBackToLanguage.setOnClickListener {
            showLanguageSelection()
        }

        // 单词类型选择
        btnFruit.setOnClickListener {
            selectedCategory = WordCategory.FRUIT
            showModeSelection()
        }

        btnAnimal.setOnClickListener {
            // 暂未实现
        }

        btnColor.setOnClickListener {
            // 暂未实现
        }

        btnNumber.setOnClickListener {
            // 暂未实现
        }

        btnBackToLevel.setOnClickListener {
            showLevelSelection()
        }

        // 学习模式选择
        btnRandomMode.setOnClickListener {
            selectedMode = "random"
            showQuantitySelection()
        }

        btnManualMode.setOnClickListener {
            selectedMode = "manual"
            showManualSelection()
        }

        btnBackToCategory.setOnClickListener {
            showCategorySelection()
        }

        // 数量选择
        btn10Words.setOnClickListener {
            selectedQuantity = 10
            startRandomLearning()
        }

        btn20Words.setOnClickListener {
            selectedQuantity = 20
            startRandomLearning()
        }

        btn30Words.setOnClickListener {
            selectedQuantity = 30
            startRandomLearning()
        }

        btnAllWords.setOnClickListener {
            selectedQuantity = -1 // 表示全部
            startRandomLearning()
        }

        btnBackToMode.setOnClickListener {
            showModeSelection()
        }

        // 手动选择
        btnConfirmSelection.setOnClickListener {
            startManualLearning()
        }

        btnBackToModeFromManual.setOnClickListener {
            showModeSelection()
        }

        // 学习界面
        btnKnow.setOnClickListener {
            nextCard()
        }

        btnDontKnow.setOnClickListener {
            val currentFruit = currentFruits[currentPosition]
            if (!wrongFruits.contains(currentFruit)) {
                wrongFruits.add(currentFruit)
            }

            mistakeCount++
            updateMistakesDisplay()
            nextCard()
        }

        btnBackToMenu.setOnClickListener {
            showLanguageSelection()
        }

        // 完成界面按钮
        btnRestart.setOnClickListener {
            resetApp()
            showLanguageSelection()
        }

        btnBackToHome.setOnClickListener {
            resetApp()
            showLanguageSelection()
        }

        btnPracticeWrong.setOnClickListener {
            startPracticeWrong()
        }
    }

    private fun showWelcomeScreen() {
        welcomeScreen.visibility = View.VISIBLE
        hideAllLayouts()
        playWelcomeAnimation()
    }

    private fun hideWelcomeScreen() {
        welcomeScreen.animate()
            .alpha(0f)
            .setDuration(500)
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    welcomeScreen.visibility = View.GONE
                    showLanguageSelection()
                }
            })
            .start()
    }

    private fun playWelcomeAnimation() {
        val logoContainer = findViewById<View>(R.id.logo_container)
        val taglineContainer = findViewById<View>(R.id.tagline_container)
        val enterButton = findViewById<View>(R.id.enter_button_card)
        val copyrightText = findViewById<View>(R.id.copyright_text)

        // 重置所有元素的alpha值和位置
        logoContainer.alpha = 0f
        logoContainer.scaleX = 0.5f
        logoContainer.scaleY = 0.5f

        taglineContainer.alpha = 0f
        taglineContainer.translationY = 50f

        enterButton.alpha = 0f
        enterButton.scaleX = 0.8f
        enterButton.scaleY = 0.8f

        copyrightText.alpha = 0f

        // 序列动画
        logoContainer.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(800)
            .setStartDelay(300)
            .setInterpolator(OvershootInterpolator())
            .start()

        taglineContainer.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(600)
            .setStartDelay(800)
            .start()

        enterButton.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(400)
            .setStartDelay(1200)
            .setInterpolator(BounceInterpolator())
            .start()

        copyrightText.animate()
            .alpha(1f)
            .setDuration(400)
            .setStartDelay(1500)
            .start()
    }

    private fun hideAllLayouts() {
        languageSelectionLayout.visibility = View.GONE
        levelSelectionLayout.visibility = View.GONE
        categorySelectionLayout.visibility = View.GONE
        modeSelectionLayout.visibility = View.GONE
        quantitySelectionLayout.visibility = View.GONE
        manualSelectionLayout.visibility = View.GONE
        learningLayout.visibility = View.GONE
        completionLayout.visibility = View.GONE
    }

    private fun showLanguageSelection() {
        hideAllLayouts()
        languageSelectionLayout.visibility = View.VISIBLE
        languageSelectionLayout.alpha = 0f
        languageSelectionLayout.animate().alpha(1f).setDuration(400).start()
    }

    private fun showLevelSelection() {
        hideAllLayouts()
        levelSelectionLayout.visibility = View.VISIBLE
        updateLevelSelectionText()
        levelSelectionLayout.alpha = 0f
        levelSelectionLayout.animate().alpha(1f).setDuration(400).start()
    }

    private fun showCategorySelection() {
        hideAllLayouts()
        categorySelectionLayout.visibility = View.VISIBLE
        updateCategorySelectionText()
        categorySelectionLayout.alpha = 0f
        categorySelectionLayout.animate().alpha(1f).setDuration(400).start()
    }

    private fun showModeSelection() {
        hideAllLayouts()
        modeSelectionLayout.visibility = View.VISIBLE
        updateModeSelectionText()
        modeSelectionLayout.alpha = 0f
        modeSelectionLayout.animate().alpha(1f).setDuration(400).start()
    }

    private fun showQuantitySelection() {
        hideAllLayouts()
        quantitySelectionLayout.visibility = View.VISIBLE
        updateQuantitySelectionText()
        quantitySelectionLayout.alpha = 0f
        quantitySelectionLayout.animate().alpha(1f).setDuration(400).start()
    }

    private fun showManualSelection() {
        hideAllLayouts()
        manualSelectionLayout.visibility = View.VISIBLE
        updateManualSelectionText()
        setupManualSelectionRecyclerView()
        manualSelectionLayout.alpha = 0f
        manualSelectionLayout.animate().alpha(1f).setDuration(400).start()
    }

    private fun updateLevelSelectionText() {
        if (selectedLanguage == "zh") {
            tvLevelTitle.text = "选择难度等级"
            btnLevel2.text = "🌱 2阶 (10种水果)"
            btnLevel3.text = "🌿 3阶 (16种水果)"
            btnLevel4.text = "🌳 4阶 (24种水果)"
            btnBackToLanguage.text = "返回"
        } else {
            tvLevelTitle.text = "Choose Level"
            btnLevel2.text = "🌱 Level 2 (10 fruits)"
            btnLevel3.text = "🌿 Level 3 (16 fruits)"
            btnLevel4.text = "🌳 Level 4 (24 fruits)"
            btnBackToLanguage.text = "Back"
        }
    }

    private fun updateCategorySelectionText() {
        if (selectedLanguage == "zh") {
            tvCategoryTitle.text = "选择单词类型"
            btnFruit.text = "🍎 水果"
            btnAnimal.text = "🐱 动物 (敬请期待)"
            btnColor.text = "🌈 颜色 (敬请期待)"
            btnNumber.text = "🔢 数字 (敬请期待)"
            btnBackToLevel.text = "返回"
        } else {
            tvCategoryTitle.text = "Choose Word Category"
            btnFruit.text = "🍎 Fruits"
            btnAnimal.text = "🐱 Animals (Coming Soon)"
            btnColor.text = "🌈 Colors (Coming Soon)"
            btnNumber.text = "🔢 Numbers (Coming Soon)"
            btnBackToLevel.text = "Back"
        }
    }

    private fun updateModeSelectionText() {
        if (selectedLanguage == "zh") {
            tvModeTitle.text = "选择学习模式"
            btnRandomMode.text = "🎲 随机练习"
            btnManualMode.text = "📝 手动选择"
            btnBackToCategory.text = "返回"
        } else {
            tvModeTitle.text = "Choose Learning Mode"
            btnRandomMode.text = "🎲 Random Practice"
            btnManualMode.text = "📝 Manual Selection"
            btnBackToCategory.text = "Back"
        }
    }

    private fun updateQuantitySelectionText() {
        val availableWords = getAvailableWords()
        if (selectedLanguage == "zh") {
            tvQuantityTitle.text = "选择练习数量"
            btn10Words.text = "10 个单词"
            btn20Words.text = "20 个单词"
            btn30Words.text = "30 个单词"
            btnAllWords.text = "全部 (${availableWords.size} 个)"
            btnBackToMode.text = "返回"
        } else {
            tvQuantityTitle.text = "Choose Quantity"
            btn10Words.text = "10 Words"
            btn20Words.text = "20 Words"
            btn30Words.text = "30 Words"
            btnAllWords.text = "All (${availableWords.size} words)"
            btnBackToMode.text = "Back"
        }
    }

    private fun updateManualSelectionText() {
        if (selectedLanguage == "zh") {
            tvManualTitle.text = "手动选择单词"
            btnConfirmSelection.text = "开始学习"
            btnBackToModeFromManual.text = "返回"
        } else {
            tvManualTitle.text = "Manual Word Selection"
            btnConfirmSelection.text = "Start Learning"
            btnBackToModeFromManual.text = "Back"
        }
    }

    private fun getAvailableWords(): List<Fruit> {
        return when (selectedLevel) {
            Level.LEVEL2 -> allFruits.filter { it.level == Level.LEVEL2 }
            Level.LEVEL3 -> allFruits.filter { it.level == Level.LEVEL2 || it.level == Level.LEVEL3 }
            Level.LEVEL4 -> allFruits
            else -> allFruits
        }
    }

    private fun setupManualSelectionRecyclerView() {
        val availableWords = getAvailableWords()
        val adapter = WordSelectionAdapter(availableWords, selectedLanguage) { selectedWords ->
            this.selectedWords = selectedWords.toMutableList()
            btnConfirmSelection.isEnabled = selectedWords.isNotEmpty()
        }
        recyclerViewWords.layoutManager = LinearLayoutManager(this)
        recyclerViewWords.adapter = adapter
    }

    private fun startRandomLearning() {
        val availableWords = getAvailableWords().shuffled()
        currentFruits = if (selectedQuantity == -1) {
            availableWords
        } else {
            availableWords.take(selectedQuantity)
        }
        startLearning()
    }

    private fun startManualLearning() {
        if (selectedWords.isEmpty()) return
        currentFruits = selectedWords.shuffled()
        startLearning()
    }

    private fun startLearning() {
        isPracticingWrong = false
        currentPosition = 0
        mistakeCount = 0
        wrongFruits.clear()

        setupViewPager()
        showLearningScreen()
        updateProgress()
        updateMistakesDisplay()
        updateLevelInfo()
    }

    private fun startPracticeWrong() {
        if (wrongFruits.isEmpty()) return

        isPracticingWrong = true
        currentFruits = wrongFruits.shuffled()
        currentPosition = 0
        mistakeCount = 0
        wrongFruits.clear()

        setupViewPager()
        showLearningScreen()
        updateProgress()
        updateMistakesDisplay()
        updateLevelInfoForWrongPractice()
    }

    private fun setupViewPager() {
        val adapter = FruitCardAdapter(this, currentFruits, selectedLanguage)
        viewPager.adapter = adapter

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                currentPosition = position
                updateProgress()
            }
        })
    }

    private fun showLearningScreen() {
        hideAllLayouts()
        learningLayout.visibility = View.VISIBLE
        updateLearningScreenText()
        learningLayout.alpha = 0f
        learningLayout.animate().alpha(1f).setDuration(400).start()
    }

    private fun updateLearningScreenText() {
        if (selectedLanguage == "zh") {
            btnKnow.text = "✅ 认识"
            btnDontKnow.text = "❌ 不认识"
            btnBackToMenu.text = "返回"
        } else {
            btnKnow.text = "✅ Know"
            btnDontKnow.text = "❌ Don't Know"
            btnBackToMenu.text = "Back"
        }
    }

    private fun updateLevelInfo() {
        val levelText = when (selectedLevel) {
            Level.LEVEL2 -> if (selectedLanguage == "zh") "🌱 2阶难度" else "🌱 Level 2"
            Level.LEVEL3 -> if (selectedLanguage == "zh") "🌿 3阶难度" else "🌿 Level 3"
            Level.LEVEL4 -> if (selectedLanguage == "zh") "🌳 4阶难度" else "🌳 Level 4"
            else -> ""
        }
        tvLevelInfo.text = levelText
    }

    private fun updateLevelInfoForWrongPractice() {
        val practiceText = if (selectedLanguage == "zh") "🔄 练习错误" else "🔄 Practice Wrong"
        tvLevelInfo.text = practiceText
    }

    private fun nextCard() {
        if (currentPosition < currentFruits.size - 1) {
            currentPosition++
            viewPager.setCurrentItem(currentPosition, true)
        } else {
            showCompletionScreen()
        }
    }

    private fun updateProgress() {
        tvProgress.text = "${currentPosition + 1} / ${currentFruits.size}"
    }

    private fun updateMistakesDisplay() {
        val mistakeText = if (selectedLanguage == "zh") "❌ 错误: $mistakeCount" else "❌ Mistakes: $mistakeCount"
        tvMistakes.text = mistakeText
    }

    private fun showCompletionScreen() {
        hideAllLayouts()
        completionLayout.visibility = View.VISIBLE
        updateCompletionScreenTexts()
        completionLayout.alpha = 0f
        completionLayout.animate().alpha(1f).setDuration(400).start()
    }

    private fun updateCompletionScreenTexts() {
        val scoreText = if (isPracticingWrong) {
            if (selectedLanguage == "zh") "🎯 练习完成！" else "🎯 Practice Complete!"
        } else {
            if (selectedLanguage == "zh") "🏆 完成！" else "🏆 Well Done!"
        }
        tvFinalScore.text = scoreText

        val mistakeText = if (selectedLanguage == "zh")
            "❌ 错误数量: $mistakeCount" else "❌ Mistakes: $mistakeCount"
        tvFinalMistakes.text = mistakeText

        if (selectedLanguage == "zh") {
            btnRestart.text = "🔄 重新开始"
            btnBackToHome.text = "🏠 返回主页"
            btnPracticeWrong.text = "📚 练错的 (${wrongFruits.size})"
        } else {
            btnRestart.text = "🔄 Restart"
            btnBackToHome.text = "🏠 Back to Home"
            btnPracticeWrong.text = "📚 Practice Wrong (${wrongFruits.size})"
        }

        // 控制"练错的"按钮的可见性
        if (wrongFruits.isEmpty()) {
            btnPracticeWrong.visibility = View.GONE
        } else {
            btnPracticeWrong.visibility = View.VISIBLE
        }
    }

    private fun resetApp() {
        selectedLanguage = ""
        selectedLevel = null
        selectedCategory = null
        selectedMode = ""
        selectedQuantity = 0
        selectedWords.clear()
        currentPosition = 0
        mistakeCount = 0
        wrongFruits.clear()
        isPracticingWrong = false
    }

    // 手动选择单词的适配器
    inner class WordSelectionAdapter(
        private val words: List<Fruit>,
        private val language: String,
        private val onSelectionChanged: (List<Fruit>) -> Unit
    ) : RecyclerView.Adapter<WordSelectionAdapter.WordViewHolder>() {

        private val selectedWords = mutableSetOf<Fruit>()

        inner class WordViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val checkBox: CheckBox = itemView.findViewById(R.id.checkbox_word)
            val wordText: TextView = itemView.findViewById(R.id.tv_word_name)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WordViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.word_selection_item, parent, false)
            return WordViewHolder(view)
        }

        override fun onBindViewHolder(holder: WordViewHolder, position: Int) {
            val word = words[position]

            holder.wordText.text = if (language == "zh") word.nameZh else word.nameEn
            holder.checkBox.isChecked = selectedWords.contains(word)

            holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    selectedWords.add(word)
                } else {
                    selectedWords.remove(word)
                }
                onSelectionChanged(selectedWords.toList())
            }

            holder.itemView.setOnClickListener {
                holder.checkBox.isChecked = !holder.checkBox.isChecked
            }
        }

        override fun getItemCount(): Int = words.size
    }

    // 水果卡片适配器
    inner class FruitCardAdapter(
        private val context: Context,
        private val fruits: List<Fruit>,
        private val language: String
    ) : RecyclerView.Adapter<FruitCardAdapter.FruitViewHolder>() {

        inner class FruitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val fruitImage: ImageView = itemView.findViewById(R.id.fruit_image)
            val fruitName: TextView = itemView.findViewById(R.id.fruit_name)
            val imageContainer: View = itemView.findViewById(R.id.image_container)
            val textContainer: View = itemView.findViewById(R.id.text_container)

            init {
                itemView.setOnClickListener {
                    toggleCard()
                }
            }

            private fun toggleCard() {
                if (imageContainer.visibility == View.VISIBLE) {
                    imageContainer.visibility = View.GONE
                    textContainer.visibility = View.VISIBLE
                } else {
                    imageContainer.visibility = View.VISIBLE
                    textContainer.visibility = View.GONE
                }
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FruitViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.fruit_card_item, parent, false)
            return FruitViewHolder(view)
        }

        override fun onBindViewHolder(holder: FruitViewHolder, position: Int) {
            val fruit = fruits[position]

            holder.fruitName.text = if (language == "zh") fruit.nameZh else fruit.nameEn

            val imageResId = context.resources.getIdentifier(
                fruit.imageName, "drawable", context.packageName
            )
            if (imageResId != 0) {
                holder.fruitImage.setImageResource(imageResId)
            } else {
                holder.fruitImage.setImageResource(android.R.drawable.ic_menu_gallery)
            }

            // 重置卡片状态
            holder.imageContainer.visibility = View.VISIBLE
            holder.textContainer.visibility = View.GONE
        }

        override fun getItemCount(): Int = fruits.size
    }
}
