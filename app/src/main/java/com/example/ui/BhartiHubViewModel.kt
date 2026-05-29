package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface EligibilityUiState {
    object Idle : EligibilityUiState
    object Loading : EligibilityUiState
    data class Success(
        val matchedJobs: List<Job>,
        val aiReport: String? = null
    ) : EligibilityUiState
    data class Error(val message: String) : EligibilityUiState
}

class BhartiHubViewModel(application: Application) : AndroidViewModel(application) {
    private val TAG = "BhartiHubViewModel"
    private val database = AppDatabase.getDatabase(application)
    private val repository = AppRepository(database.appDao())

    // --- Database Data Flows ---
    val allJobs: StateFlow<List<Job>> = repository.allJobs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recommendedJobs: StateFlow<List<Job>> = repository.recommendedJobs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCurrentAffairs: StateFlow<List<CurrentAffairs>> = repository.allCurrentAffairs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCalendarEvents: StateFlow<List<CalendarEvent>> = repository.allCalendarEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMockTests: StateFlow<List<MockTest>> = repository.allMockTests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // --- Search State ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredJobs: StateFlow<List<Job>> = combine(allJobs, _searchQuery) { jobs, query ->
        if (query.isBlank()) {
            jobs
        } else {
            jobs.filter {
                it.title.contains(query, ignoreCase = true) ||
                it.department.contains(query, ignoreCase = true) ||
                it.jobTypeCategory.contains(query, ignoreCase = true) ||
                it.qualification.contains(query, ignoreCase = true) ||
                it.state.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Smart Eligibility Checker State ---
    private val _eligibilityUiState = MutableStateFlow<EligibilityUiState>(EligibilityUiState.Idle)
    val eligibilityUiState: StateFlow<EligibilityUiState> = _eligibilityUiState.asStateFlow()

    // Form Temporary Profile State (for the Eligibility Checker form)
    val formAge = MutableStateFlow("23")
    val formEducation = MutableStateFlow("Graduation")
    val formState = MutableStateFlow("Gujarat")
    val formCategory = MutableStateFlow("OBC")
    val formGender = MutableStateFlow("Male")

    // --- AI Chatbot Assistant State ---
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                id = UUID.randomUUID().toString(),
                sender = "AI",
                text = "Namaste! Welcome to BhartiHub Career Assistant. Ask me anything about upcoming competitive exams, syllabus, eligibility, or preparation tips! (e.g. \"I am 24 years old, B.Com graduate from Gujarat, suggest me banking exams\")"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    // --- System Status Banner ---
    val isApiKeyConfigured = MutableStateFlow(false)

    init {
        // Pre-populate database with realistic Indian Sarkari jobs & calendar items on boot
        viewModelScope.launch {
            try {
                repository.prepopulateIfEmpty()
                checkApiKeyPresence()
            } catch (e: Exception) {
                Log.e(TAG, "Initialization error", e)
            }
        }
    }

    private fun checkApiKeyPresence() {
        // Check if Gemini Key is available
        val apiKey = com.example.BuildConfig.GEMINI_API_KEY
        isApiKeyConfigured.value = !(apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "GEMINI_API_KEY")
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // --- Admin Operations ---
    fun addJob(
        title: String,
        department: String,
        category: String,
        vacancy: Int,
        qualification: String,
        maxAge: Int,
        lastDate: String,
        examDate: String,
        state: String,
        applyUrl: String,
        pdfUrl: String,
        description: String
    ) {
        viewModelScope.launch {
            val job = Job(
                title = title,
                department = department,
                jobTypeCategory = category,
                vacancyCount = vacancy,
                qualification = qualification,
                ageLimitMax = maxAge,
                lastDate = lastDate,
                examDate = examDate,
                state = state,
                applyUrl = applyUrl,
                pdfUrl = pdfUrl,
                description = description,
                isRecommended = vacancy > 1000
            )
            repository.insertJob(job)
            
            // Add a corresponding exam calendar event automatically for high completeness
            if (examDate.isNotBlank()) {
                repository.insertCalendarEvent(
                    CalendarEvent(
                        jobTitle = "$title Examination",
                        eventType = "Exam Date",
                        date = examDate,
                        department = category
                    )
                )
            }
            if (lastDate.isNotBlank()) {
                repository.insertCalendarEvent(
                    CalendarEvent(
                        jobTitle = "$title Last Date to Apply",
                        eventType = "Deadline",
                        date = lastDate,
                        department = category
                    )
                )
            }
        }
    }

    fun deleteJob(jobId: Int) {
        viewModelScope.launch {
            repository.deleteJobById(jobId)
        }
    }

    // --- Premium Subscription ---
    fun togglePremiumSubscription() {
        viewModelScope.launch {
            val current = userProfile.value ?: return@launch
            val updated = current.copy(isPremium = !current.isPremium)
            repository.saveUserProfile(updated)
        }
    }

    // --- Smart Match eligibility checker logic ---
    fun runEligibilityCheck() {
        viewModelScope.launch {
            _eligibilityUiState.value = EligibilityUiState.Loading
            
            val ageVal = formAge.value.toIntOrNull() ?: 23
            val eduVal = formEducation.value
            val stateVal = formState.value
            val catVal = formCategory.value
            val genderVal = formGender.value

            // 1. Save profile to local state and DB so the recommendations automatically coordinate
            val existing = repository.getUserProfileDirect() ?: UserProfile()
            repository.saveUserProfile(
                existing.copy(
                    age = ageVal,
                    education = eduVal,
                    state = stateVal,
                    category = catVal,
                    gender = genderVal,
                    onboardingCompleted = true
                )
            )

            // 2. Perform authentic local match-making
            val jobs = allJobs.value
            val matchedJobs = jobs.filter { job ->
                // Check age limit with authentic Indian reservation relaxations
                var maxAgeLimit = job.ageLimitMax
                if (catVal.equals("OBC", ignoreCase = true)) {
                    maxAgeLimit += 3   // +3 years OBC relaxation limit
                } else if (catVal.equals("SC", ignoreCase = true) || catVal.equals("ST", ignoreCase = true)) {
                    maxAgeLimit += 5   // +5 years SC/ST relaxation limit
                }
                
                val isAgeQualified = ageVal in job.ageLimitMin..maxAgeLimit
                
                // Check qualification
                val isEduQualified = when (job.qualification.lowercase()) {
                    "10th pass" -> true // everyone who completed graduation/12th also has 10th
                    "12th pass" -> eduVal.lowercase() != "10th pass"
                    "graduation" -> eduVal.lowercase() == "graduation" || eduVal.lowercase() == "post-graduation" || eduVal.lowercase() == "b.com"
                    "b.com" -> eduVal.lowercase() == "graduation" && job.jobTypeCategory.lowercase() == "banking" || eduVal.lowercase() == "b.com"
                    else -> eduVal.lowercase() == job.qualification.lowercase()
                }

                // Check state: either All India job OR match specific state
                val isStateQualified = job.state.equals("All India", ignoreCase = true) || 
                                       job.state.equals(stateVal, ignoreCase = true)

                isAgeQualified && isEduQualified && isStateQualified
            }

            // 3. Initiate Gemini report if API key configured, otherwise generate locally
            if (isApiKeyConfigured.value) {
                val prompt = """
                    You are BhartiHub, an expert Indian Government Jobs assistant.
                    Generate a personalized eligibility matching report for a student based in India with the following profile:
                    - Age: $ageVal years old
                    - Education Qualification: $eduVal
                    - State: $stateVal
                    - Reserved Category: $catVal
                    - Gender: $genderVal

                    The local matching algorithm matched these jobs in our catalog:
                    ${matchedJobs.joinToString("\n") { "- ${it.title} (${it.department}) Vacancy Count: ${it.vacancyCount}, Age Limit: ${it.ageLimitMin}-${it.ageLimitMax}" }}

                    Please generate a concise, encouraging recruitment report.
                    Include:
                    1. Direct assessment of their eligibility for SSC, Civil Services, Banking, State PSC, and Railway jobs.
                    2. Clear feedback on how reservation parameters ($catVal) affect their maximum age ceiling.
                    3. Actionable preparation guidance and next steps.
                    Keep the tone professional, motivating, and in Hindi/English (Hinglish represents friendly guidance). Avoid listing any file-paths, directories or internals.
                """.trimIndent()

                val result = GeminiClient.generateContent(prompt)
                if (result.startsWith("Error:") || result == "API_KEY_MISSING") {
                    _eligibilityUiState.value = EligibilityUiState.Success(matchedJobs, getLocalMockReport(ageVal, eduVal, stateVal, catVal, matchedJobs))
                } else {
                    _eligibilityUiState.value = EligibilityUiState.Success(matchedJobs, result)
                }
            } else {
                // Return Success with beautifully formulated local mock report (so it always delivers outstanding UX!)
                _eligibilityUiState.value = EligibilityUiState.Success(
                    matchedJobs = matchedJobs,
                    aiReport = getLocalMockReport(ageVal, eduVal, stateVal, catVal, matchedJobs)
                )
            }
        }
    }

    private fun getLocalMockReport(age: Int, edu: String, state: String, cat: String, matches: List<Job>): String {
        val count = matches.size
        var ageRelaxMessage = ""
        if (cat.equals("OBC", ignoreCase = true)) {
            ageRelaxMessage = "As an *OBC candidate*, you receive *+3 years of age relaxation*, pushing your eligibility ceilings to 33-38 years for major jobs!"
        } else if (cat.equals("SC", ignoreCase = true) || cat.equals("ST", ignoreCase = true)) {
            ageRelaxMessage = "As a *SC/ST candidate*, you receive *+5 years of age relaxation*, extending your eligibility age barriers for major central and state exams!"
        } else {
            ageRelaxMessage = "For General Category, age limits range from 18 to 30-32 years depending on explicit SSC, Banking, or State UPSC structures."
        }

        return """
            🏆 **BhartiHub Smart Match Report**
            
            Based on your profile, you are eligible for **$count Government Service Openings**!
            
            **Profile Assessment:**
            - **Age**: $age years
            - **Education**: $edu ($state cadre)
            - **Category**: $cat ($ageRelaxMessage)
            
            📊 **Matched Recruitment Streams:**
            ${if (matches.isEmpty()) "- *No direct catalog matches found.* Update your age or qualifications to discover upcoming job alerts." else matches.joinToString("\n") { "✅ **${it.title}** (${it.department})\n  • Vacancies: **${it.vacancyCount} posts**\n  • Apply before: **${it.lastDate}**" }}
            
            💡 **Sarkari Exam Preparation Advice:**
            1. **SSC & Core Aptitude**: For $edu, prepare Quantitative Aptitude, English grammar and general intelligence. Practice daily speed test papers.
            2. **Exam Deadlines**: Monitor the Exam Calendar sections. Ensure you start registration 7 days prior to avoid server congestion.
            3. *Note*: To unlock detailed AI Career Coach analysis and structured daily schedules, consider setting up the **Gemini API Key** in the platform Secrets panel!
        """.trimIndent()
    }

    // --- AI Chat Assistant sending logic ---
    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        
        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            sender = "USER",
            text = text
        )

        // Append user response
        _chatMessages.value = _chatMessages.value + userMsg

        viewModelScope.launch {
            _isChatLoading.value = true
            
            val stateVal = userProfile.value?.state ?: "Gujarat"
            val eduVal = userProfile.value?.education ?: "Graduation"
            val ageVal = userProfile.value?.age ?: 23
            val catVal = userProfile.value?.category ?: "OBC"

            val sysInstruction = """
                You are BhartiHub Career Assistant, a coaching bot designed for Indian competitive examinations.
                The user has the ongoing profile: Age $ageVal, Education $eduVal, State $stateVal, Category $catVal.
                Use this context to draft precise, highly motivating answers.
                Cover syllabi, salary scales, daily current affairs tips, or specific advice on SSC CGL, RRB NTPC, UPSC IAS/IPS, Banking PO, GPSC, and Bihar/UP state services.
                Format your answers using Material Markdown. Under no circumstance list database internals, file folders, or code structures.
            """.trimIndent()

            if (isApiKeyConfigured.value) {
                // Generate genuine AI reply
                val response = GeminiClient.generateContent(text, sysInstruction)
                val cleanResponse = if (response.startsWith("Error:") || response == "API_KEY_MISSING") {
                    getFallbackChatAnswer(text)
                } else {
                    response
                }
                _chatMessages.value = _chatMessages.value + ChatMessage(
                    id = UUID.randomUUID().toString(),
                    sender = "AI",
                    text = cleanResponse
                )
            } else {
                // Falling back to beautiful local response mocks
                _chatMessages.value = _chatMessages.value + ChatMessage(
                    id = UUID.randomUUID().toString(),
                    sender = "AI",
                    text = getFallbackChatAnswer(text)
                )
            }
            _isChatLoading.value = false
        }
    }

    private fun getFallbackChatAnswer(userQuery: String): String {
        return when {
            userQuery.contains("bank", ignoreCase = true) || userQuery.contains("clerk", ignoreCase = true) -> {
                "Based on Banking inquiries, major nationalized banking services recruit via **IBPS PO, IBPS Clerk, and SBI PO** annually. \n\n" +
                "• **Eligibility**: Graduation state degree. \n" +
                "• **Exam Phases**: 1. Prelims (English, Quant, Reasoning) -> 2. Mains (GS, Computers, English) -> 3. Interview. \n" +
                "• **Salary Package**: Starting package ₹45,500 - ₹58,000 monthly.\n\n" +
                "Practice full-length papers under our *Premium Mock Tests* tab to accelerate speed!"
            }
            userQuery.contains("ssc", ignoreCase = true) || userQuery.contains("cgl", ignoreCase = true) -> {
                "Staff Selection Commission (SSC) handles major clerical and ministerial recruitment, primarily: \n\n" +
                "1. **SSC CGL** (Graduation, age limit 18-30/32), covering Income Tax, Excise, Sub Inspector.\n" +
                "2. **SSC CHSL** (12th Pass), cover Data Entry Operators (DEO) and clerks.\n" +
                "3. **SSC MTS** (10th Pass), covering multi-tasking administrative staff.\n\n" +
                "Syllabus heavily tracks General Intelligence & Reasoning (25 Qs), Maths/Quantitative Aptitude (25 Qs), English (25 Qs), and General Studies (25 Qs)."
            }
            userQuery.contains("railway", ignoreCase = true) || userQuery.contains("rrb", ignoreCase = true) -> {
                "Railway Recruitment Board (RRB) offers massive recruitment alerts such as **RRB NTPC, RRB Group D, and RRB ALP**.\n\n" +
                "• Age limits are usually broad: **18-33 years** with standard OBC (+3) and SC/ST (+5) age ease.\n" +
                "• Focus areas: General Science (very heavy emphasis!), General Awareness, and Basic Arithmetic."
            }
            userQuery.contains("gpsc", ignoreCase = true) || userQuery.contains("state", ignoreCase = true) -> {
                "For Gujarat Public Service Commission (GPSC) class 1 & 2 administration recruitments:\n" +
                "• **Stage 1**: Prelims GS 1 & GS 2 (GS 2 includes logical/analytical reasoning).\n" +
                "• **Stage 2**: Written Mains (6 descriptive papers including Gujarati Language paper!).\n" +
                "• **Stage 3**: Interview Panel.\n\n" +
                "BhartiHub features specific *GPSC class 1 & 2 Mock papers* available to Premium Subscribers!"
            }
            else -> {
                "Thank you for sharing your concern! Preparing for Indian Government exams requires a disciplined approach:\n\n" +
                "1. **Aptitude Core**: Dedicate 2-3 hours daily to Mathematics/Quant algorithms and Logical Reasoning.\n" +
                "2. **Current Affairs**: Track our *Daily Current Affairs* cards regularly. GS represents 25-50% score margins in UPSC/SSC exams.\n" +
                "3. **Mock tests**: Regular mock exams are crucial. Try to score 75% percentile.\n\n" +
                "*(Note: Setup your Gemini API Key in AI Studio secrets panel to activate real-time cognitive coaching queries!)*"
            }
        }
    }
}
