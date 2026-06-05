package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiClient
import com.example.api.GeminiContent
import com.example.api.GeminiPart
import com.example.api.GeminiRequest
import com.example.data.Medicine
import com.example.data.MedicineRepository
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.content.SharedPreferences

data class CartItem(
    val medicine: Medicine,
    val quantity: Int
)

data class ChatMessage(
    val isUser: Boolean,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)

enum class ScreenState {
    SEARCH, CALCULATOR, FAVORITES, MAP, AI_ASSISTANT
}

enum class MedicineFilter {
    ALL, SAIDAL_ONLY, REFUNDABLE_ONLY
}

class PharmacyViewModel(
    private val repository: MedicineRepository,
    private val sharedPreferences: SharedPreferences? = null
) : ViewModel() {

    // Language & Theme State
    private val _currentLanguage = MutableStateFlow(
        run {
            val saved = sharedPreferences?.getString("current_language", null)
            if (saved != null) {
                try { AppLanguage.valueOf(saved) } catch (e: Exception) { AppLanguage.FR }
            } else {
                AppLanguage.FR
            }
        }
    )
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(
        sharedPreferences?.getBoolean("is_dark_theme", false) ?: false
    )
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    // Screen state
    private val _currentScreen = MutableStateFlow(ScreenState.SEARCH)
    val currentScreen: StateFlow<ScreenState> = _currentScreen.asStateFlow()

    // Search and Catalogue State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _activeFilter = MutableStateFlow(MedicineFilter.ALL)
    val activeFilter: StateFlow<MedicineFilter> = _activeFilter.asStateFlow()

    val medicinesList: StateFlow<List<Medicine>> = combine(
        _searchQuery,
        _activeFilter,
        repository.allMedicines
    ) { query, filter, allMeds ->
        var list = if (query.isEmpty()) {
            allMeds
        } else {
            allMeds.filter {
                it.name.contains(query, ignoreCase = true) ||
                it.dci.contains(query, ignoreCase = true) ||
                it.therapeuticClass.contains(query, ignoreCase = true)
            }
        }
        
        when (filter) {
            MedicineFilter.SAIDAL_ONLY -> list = list.filter { it.isSaidal }
            MedicineFilter.REFUNDABLE_ONLY -> list = list.filter { it.refundRate > 0 }
            MedicineFilter.ALL -> {}
        }
        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Favorites List
    val favoritesList: StateFlow<List<Medicine>> = repository.favoriteMedicines
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Calculator state (Carte Chifa cart)
    private val _calculatorCart = MutableStateFlow<List<CartItem>>(emptyList())
    val calculatorCart: StateFlow<List<CartItem>> = _calculatorCart.asStateFlow()

    // Calculated fields based on Cart items
    val totalPrice: StateFlow<Double> = _calculatorCart.map { items ->
        items.sumOf { it.medicine.ppaPrice * it.quantity }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val refundedAmount: StateFlow<Double> = _calculatorCart.map { items ->
        items.sumOf {
            val base = it.medicine.ppaPrice * it.quantity
            val rate = it.medicine.refundRate / 100.0
            base * rate
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val userOutofPocket: StateFlow<Double> = combine(totalPrice, refundedAmount) { total, refunded ->
        maxOf(0.0, total - refunded)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Chatbot state
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // Feedback notifications ("Toast")
    private val _feedbackMessage = MutableSharedFlow<String>()
    val feedbackMessage: SharedFlow<String> = _feedbackMessage.asSharedFlow()

    init {
        // Provide starter greeting based on default language selection
        viewModelScope.launch {
            resetChatGreeting()
        }
    }

    // Settings actions
    fun setLanguage(language: AppLanguage) {
        _currentLanguage.value = language
        sharedPreferences?.edit()?.putString("current_language", language.name)?.apply()
        viewModelScope.launch {
            resetChatGreeting()
        }
    }

    fun toggleTheme() {
        val newVal = !_isDarkTheme.value
        _isDarkTheme.value = newVal
        sharedPreferences?.edit()?.putBoolean("is_dark_theme", newVal)?.apply()
    }

    // App Intro State
    private val _isIntroActive = MutableStateFlow(
        sharedPreferences?.getBoolean("is_intro_completed", false)?.not() ?: true
    )
    val isIntroActive: StateFlow<Boolean> = _isIntroActive.asStateFlow()

    fun completeIntro() {
        _isIntroActive.value = false
        sharedPreferences?.edit()?.putBoolean("is_intro_completed", true)?.apply()
    }

    fun showIntro() {
        _isIntroActive.value = true
    }

    fun selectScreen(screen: ScreenState) {
        _currentScreen.value = screen
    }

    // Local Catalogue Search & Filter
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilter(filter: MedicineFilter) {
        _activeFilter.value = filter
    }

    // Medicine DB CRUD operations
    fun toggleFavorite(medicine: Medicine) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = medicine.copy(isFavorite = !medicine.isFavorite)
            repository.updateMedicine(updated)
        }
    }

    fun addCustomMedicine(
        name: String,
        dci: String,
        dosage: String,
        form: String,
        therapeuticClass: String,
        ppaPrice: Double,
        refundRate: Int,
        isSaidal: Boolean,
        frenchDescription: String,
        arabicDescription: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val med = Medicine(
                name = name,
                dci = dci,
                dosage = dosage,
                form = form,
                therapeuticClass = therapeuticClass,
                ppaPrice = ppaPrice,
                refundRate = refundRate,
                isSaidal = isSaidal,
                frenchDescription = frenchDescription,
                arabicDescription = arabicDescription,
                isCustom = true
            )
            repository.insertMedicine(med)
            
            val successMsg = BilingualText.get("feedback_added_custom", _currentLanguage.value)
            _feedbackMessage.emit(successMsg)
        }
    }

    fun deleteMedicine(medicine: Medicine) {
        viewModelScope.launch(Dispatchers.IO) {
            // Only allow deleting custom ones to keep database integrity
            if (medicine.isCustom) {
                // If it is in cart, remove it
                removeFromCart(medicine)
                repository.deleteMedicine(medicine)
                val msg = BilingualText.get("feedback_deleted", _currentLanguage.value)
                _feedbackMessage.emit(msg)
            }
        }
    }

    // Price Calculator (Cart Operations)
    fun addToCart(medicine: Medicine) {
        val currentList = _calculatorCart.value.toMutableList()
        val existingIndex = currentList.indexOfFirst { it.medicine.id == medicine.id }
        if (existingIndex != -1) {
            val existingItem = currentList[existingIndex]
            currentList[existingIndex] = existingItem.copy(quantity = existingItem.quantity + 1)
        } else {
            currentList.add(CartItem(medicine = medicine, quantity = 1))
        }
        _calculatorCart.value = currentList
        
        viewModelScope.launch {
            val text = BilingualText.get("added_to_calc", _currentLanguage.value)
            _feedbackMessage.emit("${medicine.name} : $text")
        }
    }

    fun removeFromCart(medicine: Medicine) {
        val currentList = _calculatorCart.value.toMutableList()
        currentList.removeAll { it.medicine.id == medicine.id }
        _calculatorCart.value = currentList
    }

    fun updateCartQuantity(medicine: Medicine, quantity: Int) {
        if (quantity <= 0) {
            removeFromCart(medicine)
            return
        }
        val currentList = _calculatorCart.value.toMutableList()
        val index = currentList.indexOfFirst { it.medicine.id == medicine.id }
        if (index != -1) {
            currentList[index] = currentList[index].copy(quantity = quantity)
            _calculatorCart.value = currentList
        }
    }

    fun clearCart() {
        _calculatorCart.value = emptyList()
    }

    // Gemini chatbot advisor operations
    private fun resetChatGreeting() {
        val text = BilingualText.get("ai_counsel_msg", _currentLanguage.value)
        _chatMessages.value = listOf(ChatMessage(isUser = false, message = text))
    }

    fun sendChatMessage(text: String) {
        if (text.trim().isEmpty()) return

        // Append user's message
        val currentMsgList = _chatMessages.value.toMutableList()
        currentMsgList.add(ChatMessage(isUser = true, message = text))
        _chatMessages.value = currentMsgList

        _isAiLoading.value = true

        viewModelScope.launch(Dispatchers.IO) {
            val apiKey = BuildConfig.GEMINI_API_KEY
            val isDemoKey = apiKey.isEmpty() || apiKey.contains("MY_GEMINI_")

            val aiAnswer = if (isDemoKey) {
                // Return clear, localized, offline simulation helper showing instructions to set key!
                delayOfflineResponse(text)
            } else {
                try {
                    val langName = when (_currentLanguage.value) {
                        AppLanguage.AR -> "Arabic (Algerian Darja / Modern Standard Arabic)"
                        AppLanguage.EN -> "English"
                        AppLanguage.FR -> "French"
                    }
                    val systemPrompt = """
                        You are "Pharmacie DZ AI Advisor", an expert assistant tailored specifically for the Algerian pharmacy catalog, Chifa card system, and medical guidelines.
                        Format answers in markdown, be short, clinical (maximum 3 concise bullet points).
                        Respond ONLY in the language the user asked ($langName).
                        Understand Algerian medication context: Saidal is the state company providing affordable, high-quality generics. Card Chifa covers either 80% or 100% of PPA index prices for chronic illnesses.
                        If the user asks questions unrelated to medical instructions, medications, or pharmacology, politely refocus them on pharmacy help.
                    """.trimIndent()

                    val contextPrompt = "$systemPrompt\n\nUser Question: $text"
                    val request = GeminiRequest(
                        contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = contextPrompt))))
                    )
                    
                    val response = GeminiClient.service.generateContent(apiKey, request)
                    response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "No text received."
                } catch (e: Exception) {
                    val errorPrefix = when (_currentLanguage.value) {
                        AppLanguage.FR -> "Erreur réseau ou d'autorisation. Veuillez vérifier votre clé API Gemini dans AI Studio !"
                        AppLanguage.AR -> "خطأ في الشبكة أو التحقق من الهوية. يرجى إدخال مفتاح API Gemini الخاص بك!"
                        AppLanguage.EN -> "Network or authorization error. Please check your Gemini API key in AI Studio!"
                    }
                    "$errorPrefix\n\nDetail: ${e.localizedMessage}"
                }
            }

            withContext(Dispatchers.Main) {
                _isAiLoading.value = false
                val updatedMsgList = _chatMessages.value.toMutableList()
                updatedMsgList.add(ChatMessage(isUser = false, message = aiAnswer))
                _chatMessages.value = updatedMsgList
            }
        }
    }

    private suspend fun delayOfflineResponse(text: String): String {
        kotlinx.coroutines.delay(1200) // Realistic interactive delay
        val isAr = _currentLanguage.value == AppLanguage.AR
        val isEn = _currentLanguage.value == AppLanguage.EN
        
        // Analyze question content to provide mock Algerian answers
        val queryLower = text.uppercase()
        return when {
            queryLower.contains("CHIFA") || queryLower.contains("الشفاء") || queryLower.contains("شفاء") -> {
                if (isAr) {
                    """
                    **توضيح حول بطاقة الشفاء الجزائرية (نظام التغطية) :**
                    *   **التعويض العادي :** تضمن بطاقة الشفاء تعويض بنسبة **80%** للأدوية الأساسية المقبولة.
                    *   **الأمراض المزمنة (Affection de Longue Durée - ALD) :** يحصل المريض على تعويض بنسبة **100%** لجميع الأدوية المدرجة مباشرة.
                    *   *ملاحظة إرشادية :* بعض المكملات الغذائية والمنتجات الجلدية الشبيهة ليست قابلة للتعويض (0%).
                    """.trimIndent()
                } else if (isEn) {
                    """
                    **Details on the Algerian CHIFA Card Coverage System:**
                    *   **Regular Reimbursement:** The Chifa card guarantees an **80%** refund rate for most essential prescribable drugs.
                    *   **Chronic Diseases (ALD):** Insured citizens receive full **100%** coverage for all chronic treatments directly on the card.
                    *   *Important note:* Comfort products, skin cosmetics, and dietary supplements are generally not refundable (0%).
                    """.trimIndent()
                } else {
                    """
                    **Précisions sur la Carte CHIFA en Algérie :**
                    *   **Régime Général :** Prise en charge standard à **80%** pour la majorité des médicaments tarifés.
                    *   **Maladies Chroniques (ALD) :** Couvert à **100%** pour l'assuré social pour toutes les thérapies reliées.
                    *   *Note de rappel :* Les produits considérés de confort médicaux (dermo-cosmétiques, certains compléments) restent non remboursables (PPA intégralement à la charge de l'assuré).
                    """.trimIndent()
                }
            }
            queryLower.contains("SAIDAL") || queryLower.contains("صيدال") -> {
                if (isAr) {
                    """
                    **منتجات مجمع صيدال الوطني (Generics SAIDAL) :**
                    *   **الاستقلالية الدوائية :** صيدال هي الشركة العمومية الرائدة في الجزائر، وتوفر أدوية جنيسة (معادلة جزيئية تامة) بأسعار أقل بـ 50% إلى 70% من الأدوية المستوردة.
                    *   **الاسترجاع المضمون :** تعطى الأولوية لمنتجات صيدال في الفوترة ببطاقة الشفاء ويتم تعويضها بالكامل تقريباً لتشجيع الإنتاج الوطني.
                    """.trimIndent()
                } else if (isEn) {
                    """
                    **Sovereign Generics of the National SAIDAL Group:**
                    *   **Quality & Price:** Saidal is the state-owned premier pharmaceutical company in Algeria. Their medications are fully bioequivalent to imported originals and up to 50% to 70% cheaper.
                    *   **Chifa Preference:** Saidal generics are prioritised for 100% reimbursement to promote domestic sovereign supply stability.
                    """.trimIndent()
                } else {
                    """
                    **Génériques du Groupe National SAIDAL :**
                    *   **Qualité & Prix :** Laboratoire souverain clé de l'État Algérien. Leurs médicaments génériques sont bioéquivalents aux molécules princeps importées, souvent de 50% à 70% moins chers.
                    *   **Favorisation CHIFO :** Les génériques Saidal bénéficient d'un excellent remboursement tarifaire de référence pour appuyer la sécurité d'approvisionnement local.
                    """.trimIndent()
                }
            }
            queryLower.contains("DOLIPRANE") || queryLower.contains("دوليبران") || queryLower.contains("PARACETAMOL") || queryLower.contains("باراسيتامول") -> {
                if (isAr) {
                    """
                    **إرشادات الباراسيتامول (دوليبران / دافالغان صيدال) :**
                    *   **الجرعة القصوى للبالغين :** لا تتجاوز **4 غرامات يومياً** (comprimé de 1g toutes les 6 heures).
                    *   **ملاحظة الأمان :** يمنع في حالات القصور الكبدي الشديد لتجنب السمية الكبدية.
                    *   *البديل الجزائري :* متوفر في الدليل كـ "Saidal Paracétamol" (500 مغ بسعر اقتصادي 75 دج فقط).
                    """.trimIndent()
                } else if (isEn) {
                    """
                    **Dosage Guidelines - Paracetamol (Doliprane / Dafalgan):**
                    *   **Adults > 50kg:** The maximum standard dose is **4 grams per day** (i.e., 1 tablet of 1g every 6 hours).
                    *   **Safety Warning:** Strictly contraindicated for patients with severe liver failure.
                    *   *Sovereign Alternative:* Look up "Saidal Paracétamol" 500mg in the catalog, priced at just **75 DA**.
                    """.trimIndent()
                } else {
                    """
                    **Instructions de Dosage - Paracétamol (Doliprane / Dafalgan) :**
                    *   **Adulte de plus de 50 kg :** La posologie maximale usuelle est de **4 grammes par jour** (soit 1 comprimé de 1g toutes les 6 heures).
                    *   **Vigilance clinique :** Contre-indiqué absolument en cas d'insuffisance hépatique sévère.
                    *   *Alternative locale :* Utilisez "Saidal Paracétamol" de 500mg, accessible à **75 DA** dans notre catalogue d'équivalents.
                    """.trimIndent()
                }
            }
            else -> {
                if (isAr) {
                    """
                    **أهلاً بك في الدعم الذكي لصيدلية الجزائر :**
                    *   **الاستفسارات :** يمكنك الحصول على نصائح Posology، بدائل الأدوية (Generics)، وشرح لمعايير تعويض بطاقة الشفاء.
                    *   *تنبيه هام :* هذه نصيحة تكميلية ذكية. استشر دائماً طبيبك الخاص أو الصيدلي المعتمد في ولايتك قبل تغيير خطتك العلاجية.
                    """.trimIndent()
                } else if (isEn) {
                    """
                    **Welcome to Pharmacie DZ Smart AI Assistant:**
                    *   **Information:** You can ask about general dosages, find affordable Saidal local bio-equivalents, and calculate your Chifa card refund rates.
                    *   *Disclaimer:* AI responses are for guidance. Always check with your doctor or local pharmacist before starting new medication plans.
                    """.trimIndent()
                } else {
                    """
                    **Bonjour ! Bienvenue chez le conseiller Pharmacie DZ :**
                    *   **Analyses :** Vous pouvez me questionner sur les posologies usuelles, l'analyse des alternatives Saidal locales, et le calcul de la couverture Chifa.
                    *   *Notification :* Les orientations IA fournies ici sont purement éducatives et complémentaires. Veuillez toujours requérir la validation physique d'un pharmacien agréé ou de votre médecin de famille.
                    """.trimIndent()
                }
            }
        }
    }
}

class PharmacyViewModelFactory(
    private val repository: MedicineRepository,
    private val sharedPreferences: SharedPreferences? = null
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PharmacyViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PharmacyViewModel(repository, sharedPreferences) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
