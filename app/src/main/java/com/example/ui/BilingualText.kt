package com.example.ui

enum class AppLanguage {
    FR, AR, EN
}

object BilingualText {
    private val translations = mapOf(
        "app_title" to Triple("Pharmacie DZ", "صيدلية الجزائر", "Pharmacie DZ"),
        "search_hint" to Triple("Rechercher par marque, DCI, classe...", "البحث حسب الماركة، الاسم العلمي، أو الصنف...", "Search by brand, DCI, class..."),
        "tab_search" to Triple("Catalogue", "الدليل", "Catalog"),
        "tab_calculator" to Triple("Calculateur CHIFA", "حاسبة الشفاء", "Chifa Calculator"),
        "tab_favorites" to Triple("Favoris", "المفضلة", "Favorites"),
        "tab_map" to Triple("Pharmacies", "الصيدليات المجاورة", "Nearby Pharmacies"),
        "tab_ai" to Triple("Conseiller IA", "مستشار الذكاء الاصطناعي", "AI Assistant"),
        "title_calculator" to Triple("Calculateur de Prescription (PPA)", "حاسبة الوصفة الطبية (PPA)", "Prescription Calculator (PPA)"),
        "price" to Triple("Prix", "السعر", "Price"),
        "da" to Triple("DA", "د.ج", "DA"),
        "refund_rate" to Triple("Remboursement Chifa", "استرجاع الشفاء", "Chifa Refund"),
        "saidal_tag" to Triple("Local / Saidal", "منتج محلي / صيدال", "Local / Saidal"),
        "non_refundable" to Triple("Non remboursable", "غير قابل للاسترجاع", "Non-refundable"),
        "add_to_calc" to Triple("Ajouter à la prescription", "إضافة إلى الوصفة", "Add to prescription"),
        "added_to_calc" to Triple("Ajouté !", "تمت الإضافة !", "Added!"),
        "remove" to Triple("Retirer", "سحب", "Remove"),
        "equivalents_title" to Triple("Alternatives équivalentes (génériques)", "البدائل الجنيسة المتاحة", "Equivalent Alternatives (Generics)"),
        "no_equivalents" to Triple("Aucun autre équivalent trouvé par même DCI.", "لم يتم العثور على بدائل أخرى بنفس الاسم العلمي DCI.", "No other equivalents found for this DCI."),
        "clear_cart" to Triple("Vider la liste", "تفريغ القائمة", "Clear list"),
        "total_price" to Triple("Total PPA", "الإجمالي العام", "Total PPA"),
        "refunded_part" to Triple("Pris en charge (Card Chifa)", "مبلغ تعويض بطاقة الشفاء", "Chifa Card Coverage"),
        "user_part" to Triple("Reste à payer", "المبلغ المتبقي للدفع", "Out of pocket"),
        "add_custom_title" to Triple("Ajouter un médicament", "إضافة دواء جديد", "Add Medicine"),
        "brand_name" to Triple("Nom de marque", "الاسم التجاري الدواء", "Brand Name"),
        "dci_name" to Triple("Nom générique (DCI)", "الاسم العلمي (DCI)", "Generic Name (DCI)"),
        "dosage" to Triple("Dosage (ex: 500mg, 1g)", "الجرعة (مثال: 500 مغ، 1 غ)", "Dosage (e.g., 500mg, 1g)"),
        "form" to Triple("Forme (ex: Comprimé, Sirop)", "الشكل (أقراص، شراب، حقن)", "Form (e.g., Tablet, Syrup)"),
        "therapeutic_class" to Triple("Classe thérapeutique", "الفئة العلاجية", "Therapeutic Class"),
        "price_ppa" to Triple("Saisir prix PPA (DA)", "سعر الدواء بالدينار", "Enter PPA Price (DA)"),
        "refund_rate_percent" to Triple("Taux de remboursement CHIFO (%)", "نسبة الاسترجاع من الشفاء (%)", "Chifa Refund Rate (%)"),
        "is_local_saidal" to Triple("Fabrication locale Algérienne ou Saidal", "صناعة وطنية جزائرية أو صيدال", "Local Algerian / Saidal Manufacturing"),
        "french_desc" to Triple("Indications / Utilisation (FR)", "دواعي الاستعمال بالفرنسية", "Indications / Usage (FR)"),
        "arabic_desc" to Triple("Indications / Utilisation (AR)", "دواعي الاستعمال بالعربية", "Indications / Usage (AR)"),
        "save" to Triple("Enregistrer dans la base", "حفظ في قاعدة البيانات", "Save to database"),
        "cancel" to Triple("Annuler", "إلغاء", "Cancel"),
        "error_fields" to Triple("Veuillez remplir correctement les champs !", "يرجى ملء جميع الحقول الإلزامية بشكل صحيح!", "Please fill in all details correctly!"),
        "ai_counsel_msg" to Triple(
            "Je suis votre assistant IA Pharmacie DZ. Posez des questions sur l'équivalence des médicaments, la carte Chifa, les posologies, ou les laboratoires Saidal.",
            "أنا مساعدك الذكائي صيدلية الجزائر. اطرح أسئلتك حول بدائل الأدوية، بطاقة الشفاء، الجرعات، أو منتجات صيدال الوطنية.",
            "I am your Pharmacie DZ AI Assistant. Ask questions about medicine equivalence, Chifa card, dosages, or Saidal laboratories."
        ),
        "ai_send_hint" to Triple("Posez votre question médicale...", "اطرح سؤالك الصيدلاني هنا...", "Ask your pharma question..."),
        "ai_sending" to Triple("L'IA examine et formule une réponse...", "يجري الآن الفحص وصياغة الرد الطبي من الذكاء الاصطناعي...", "AI is drafting a medical response..."),
        "empty_cart" to Triple("Votre prescription est vide. Ajoutez des médicaments depuis le catalogue !", "الوصفة الطبية فارغة. أضف أدوية من الدليل لحساب تكلفتها!", "Your prescription is empty. Add medicines from the catalog!"),
        "empty_search" to Triple("Aucun médicament trouvé.", "لم يتم العثور على أي دواء.", "No medicines found."),
        "custom_label" to Triple("Créé", "مضاف يدويًا", "Created"),
        "details_title" to Triple("Fiche de Détail", "تفاصيل الدواء", "Medicine Details"),
        "filter_all" to Triple("Tout", "الكل", "All"),
        "filter_saidal" to Triple("Local (Saidal)", "صيدال / محلي", "Local (Saidal)"),
        "filter_refundable" to Triple("Remboursable", "مسترجع", "Refundable"),
        "favorites_title" to Triple("Vos Médicaments Favoris", "أدويتك المفضلة", "Your Favorite Medicines"),
        "no_favorites" to Triple("Aucun favori ajouté. Cliquez sur l'icône coeur pour en ajouter !", "لم تقم بإضافة أي دواء للمفضلة بعد. انقر على رمز القلب لإضافته!", "No favorites added yet. Tap the heart icon to add some!"),
        "suggested_questions" to Triple("Questions suggérées :", "الأسئلة المقترحة :", "Suggested questions:"),
        "q1" to Triple("Quels sont les avantages des génériques Saidal ?", "ما هي مزايا الأدوية الجنيسة من صيدال؟", "What are the benefits of Saidal generics?"),
        "q2" to Triple("Comment fonctionne le tiers-payant avec la carte Chifa ?", "كيف يعمل نظام الدفع من قبل الغير ببطاقة الشفاء؟", "How does third-party Chifa card system work?"),
        "q3" to Triple("Doliprane 1g: posologie max par jour ?", "دوليبران 1غ: ما هي الجرعة اليومية القصوى؟", "Doliprane 1g: maximum daily dosage?"),
        "feedback_added_custom" to Triple("Médicament ajouté localement avec succès !", "تم إضافة الدواء بنجاح في قاعدة البيانات المحلية !", "Medicine successfully added to local database!"),
        "feedback_deleted" to Triple("Médicament supprimé !", "تم حذف الدواء بنجاح!", "Medicine deleted successfully!"),
        
        // Map elements
        "map_title" to Triple("Pharmacies Proches", "بحث وتحديد الصيدليات", "Nearby Pharmacies"),
        "search_pharmacy_hint" to Triple("Rechercher pharmacie, quartier...", "البحث عن صيدلية، حي...", "Search pharmacy, neighborhood..."),
        "filter_map_all" to Triple("Toutes", "الكل", "All"),
        "filter_map_chifa" to Triple("Avec Chifa", "تقبل الشفاء", "Accepts Chifa"),
        "filter_map_duty" to Triple("De Garde 24h", "صيدلية المناوبة", "On Duty 24h"),
        "distance" to Triple("Distance", "المسافة", "Distance"),
        "open" to Triple("Ouvert", "مفتوح", "Open"),
        "closed" to Triple("Fermé", "مغلق", "Closed"),
        "accept_chifa" to Triple("Accepte Chifa", "مسترجع بالشفاء", "Accepts Chifa"),
        "no_chifa" to Triple("Ne prend pas Chifa", "لا يعمل بالشفاء", "No Chifa"),
        "navigate" to Triple("Y Aller (GPS)", "الملاحة بالخريطة", "Navigate"),
        "call" to Triple("Appeler", "اتصال هاتفي", "Call"),
        "rating" to Triple("Note", "التقييم", "Rating"),
        "address" to Triple("Adresse", "العنوان", "Address"),
        
        // Onboarding / Intro strings
        "intro_skip" to Triple("Passer", "تخطي", "Skip"),
        "intro_next" to Triple("Suivant", "التالي", "Next"),
        "intro_start" to Triple("Démarrer", "ابدأ الآن", "Get Started"),
        "intro_slide1_title" to Triple("4800+ Médicaments Réels", "دليل شامل بأكثر من 4800 دواء", "4800+ Medicines Database"),
        "intro_slide1_desc" to Triple("Accédez instantanément à une base de données de milliers de médicaments. Filtrez par marque, DCI ou laboratoires nationaux comme Saidal.", "تصفح فوراً قاعدة بيانات تحتوي على آلاف الأدوية والمواد الصيدلانية. ابحث بمرونة كبيرة وسرعة البرق بالاسم التجاري أو الاسم العلمي.", "Browse instantly through thousands of medicines. Filter by brand, generic DCI, or local national laboratories like Saidal."),
        "intro_slide2_title" to Triple("Calculateur Chifa Intelligent", "حساب فوري بميزة الشفاء", "Smart Chifa Calculator"),
        "intro_slide2_desc" to Triple("Estimez précisément le remboursement de votre Carte Chifa, les taux de couverture et votre reste à payer en temps réel.", "احسب فوريًا تغطية بطاقة الشفاء للوصفة، نسب التعويض المتعددة، والمبلغ المتبقي للوصفة الطبية بدقة تامة.", "Accurately compute code-compliant Chifa card coverage, dynamic refund rates, and your out-of-pocket remaining balance."),
        "intro_slide3_title" to Triple("Conseiller IA Médical", "مساعد صيدلي ذكي (Gemini)", "Medical AI Companion"),
        "intro_slide3_desc" to Triple("Posez vos questions de santé en Arabe, Français ou Anglais à notre IA. Obtenez des informations claires sur les dosages et contre-indications.", "اطرح استفساراتك الدوائية بالعربية، الفرنسية أو الإنجليزية على مساعدنا الذكي المدعوم بـ Gemini للحصول على نصائح فورية دقيقة.", "Consult your healthcare doubts with our Gemini-powered companion in Arabic, French, or English to learn about forms, dosages, and generics."),
        "tab_view_intro" to Triple("Tutoriel d'accueil", "عرض دليل الاستخدام", "Replay Onboarding")
    )

    fun get(key: String, lang: AppLanguage): String {
        val triple = translations[key] ?: return key
        return when (lang) {
            AppLanguage.FR -> triple.first
            AppLanguage.AR -> triple.second
            AppLanguage.EN -> triple.third
        }
    }
}
