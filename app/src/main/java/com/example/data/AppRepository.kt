package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.*

class AppRepository(private val dao: AppDao) {

    // --- Flows ---
    val allJobs: Flow<List<Job>> = dao.getAllJobs()
    val recommendedJobs: Flow<List<Job>> = dao.getRecommendedJobs()
    val allCurrentAffairs: Flow<List<CurrentAffairs>> = dao.getAllCurrentAffairs()
    val allCalendarEvents: Flow<List<CalendarEvent>> = dao.getAllCalendarEvents()
    val allMockTests: Flow<List<MockTest>> = dao.getAllMockTests()
    val userProfile: Flow<UserProfile?> = dao.getUserProfileFlow()

    // --- Job mutations ---
    suspend fun insertJob(job: Job) = dao.insertJob(job)
    suspend fun deleteJobById(jobId: Int) = dao.deleteJobById(jobId)

    // --- Profile mutations ---
    suspend fun saveUserProfile(profile: UserProfile) = dao.saveUserProfile(profile)
    suspend fun getUserProfileDirect(): UserProfile? = dao.getUserProfileDirect()

    // --- Current affairs mutations ---
    suspend fun insertCurrentAffairsItem(item: CurrentAffairs) = dao.insertSingleCurrentAffairs(item)
    suspend fun deleteCurrentAffairsById(id: Int) = dao.deleteCurrentAffairsById(id)

    // --- Calendar mutations ---
    suspend fun insertCalendarEvent(event: CalendarEvent) = dao.insertSingleCalendarEvent(event)
    suspend fun deleteCalendarEventById(id: Int) = dao.deleteCalendarEventById(id)

    // --- Seeding logic on App Startup ---
    suspend fun prepopulateIfEmpty() {
        // Collect current list to check if database is seeded
        val existingProfile = dao.getUserProfileDirect()
        if (existingProfile == null) {
            // Setup default user profile
            dao.saveUserProfile(
                UserProfile(
                    id = 1,
                    age = 23,
                    education = "Graduation",
                    state = "Gujarat",
                    category = "OBC",
                    gender = "Male",
                    isPremium = false,
                    onboardingCompleted = false
                )
            )
        }

        val existingJobs = dao.getAllJobs().firstOrNull() ?: emptyList()
        if (existingJobs.isEmpty()) {
            // Seed beautiful and informative Jobs representation from SSC, UPSC, Railway, etc.
            val initialJobs = listOf(
                Job(
                    title = "SSC CGL Executive Assistant & Inspector",
                    department = "Staff Selection Commission (SSC)",
                    jobTypeCategory = "SSC",
                    vacancyCount = 17727,
                    qualification = "Graduation",
                    ageLimitMin = 18,
                    ageLimitMax = 30,
                    lastDate = "2026-06-28",
                    examDate = "2026-09-12",
                    applyUrl = "https://ssc.gov.in/",
                    pdfUrl = "https://ssc.gov.in/portal/notification/cgl_2026.pdf",
                    state = "All India",
                    isRecommended = true,
                    description = "Top government administrative profiles including Income Tax Inspector, Central Excise Assistant Commissioner, Sub-Inspectors."
                ),
                Job(
                    title = "Civil Services Examination 2026 (IAS/IPS)",
                    department = "Union Public Service Commission (UPSC)",
                    jobTypeCategory = "UPSC",
                    vacancyCount = 1056,
                    qualification = "Graduation",
                    ageLimitMin = 21,
                    ageLimitMax = 32,
                    lastDate = "2026-06-15",
                    examDate = "2026-08-23",
                    applyUrl = "https://upsconline.nic.in/",
                    pdfUrl = "https://upsc.gov.in/sites/default/files/Notification-CSPE-2026.pdf",
                    state = "All India",
                    isRecommended = true,
                    description = "Prime Civil Service credentials in executive administrative frameworks in Indian Government."
                ),
                Job(
                    title = "RRB Non-Technical Popular Categories (NTPC)",
                    department = "Railway Recruitment Boards (RRB)",
                    jobTypeCategory = "Railway",
                    vacancyCount = 11558,
                    qualification = "12th Pass",
                    ageLimitMin = 18,
                    ageLimitMax = 33,
                    lastDate = "2026-07-02",
                    examDate = "2026-10-15",
                    applyUrl = "https://indianrailways.gov.in/",
                    pdfUrl = "https://rrbsecunderabad.gov.in/notifications/rrb_ntpc_2026.pdf",
                    state = "All India",
                    isRecommended = false,
                    description = "Railway department openings for Goods Guard, Commercial Apprentice, Station Master, Senior Clerk."
                ),
                Job(
                    title = "IBPS Probationary Officers (PO) recruitment",
                    department = "Institute of Banking Personnel Selection (IBPS)",
                    jobTypeCategory = "Banking",
                    vacancyCount = 4455,
                    qualification = "Graduation",
                    ageLimitMin = 20,
                    ageLimitMax = 30,
                    lastDate = "2026-06-30",
                    examDate = "2026-08-16",
                    applyUrl = "https://ibps.in/",
                    pdfUrl = "https://ibps.in/crp-po-xvi-notification.pdf",
                    state = "All India",
                    isRecommended = true,
                    description = "Nationalized commercial banks Assistant Manager trainee profiles."
                ),
                Job(
                    title = "Gujarat Talati cum Mantri (Panchayat Sahayak)",
                    department = "Gujarat Panchayat Service Selection Board (GPSSB)",
                    jobTypeCategory = "Talati",
                    vacancyCount = 4500,
                    qualification = "12th Pass",
                    ageLimitMin = 18,
                    ageLimitMax = 33,
                    lastDate = "2026-06-12",
                    examDate = "2026-07-26",
                    applyUrl = "https://ojas.gujarat.gov.in/",
                    pdfUrl = "https://gpssb.gujarat.gov.in/web/notification/talati_2026.pdf",
                    state = "Gujarat",
                    isRecommended = true,
                    description = "Village administration coordinator for public registry, local funds ledger."
                ),
                Job(
                    title = "Senior Clerk Cum Typist (State Cadre)",
                    department = "GSSSB State Services department",
                    jobTypeCategory = "Clerk",
                    vacancyCount = 2018,
                    qualification = "Graduation",
                    ageLimitMin = 18,
                    ageLimitMax = 35,
                    lastDate = "2026-06-20",
                    examDate = "2026-08-05",
                    applyUrl = "https://ojas.gujarat.gov.in/",
                    pdfUrl = "https://gsssb.gujarat.gov.in/advt_clerk_2026.pdf",
                    state = "Gujarat",
                    isRecommended = false,
                    description = "State secretariat registry assistant operations, drafting, and typist core services."
                ),
                Job(
                    title = "Gujarat Forest Guard (Van Rakshak)",
                    department = "Gujarat Forest Department",
                    jobTypeCategory = "Forest",
                    vacancyCount = 823,
                    qualification = "12th Pass",
                    ageLimitMin = 18,
                    ageLimitMax = 33,
                    lastDate = "2026-06-25",
                    examDate = "2026-08-30",
                    applyUrl = "https://ojas.gujarat.gov.in/",
                    pdfUrl = "https://forests.gujarat.gov.in/forestguard_2026.pdf",
                    state = "Gujarat",
                    isRecommended = false,
                    description = "Wild conservation patrolling, forest resources protection, custom boundaries vigilance."
                ),
                Job(
                    title = "UPSC GPSC Class 1 & 2 Administration Officers",
                    department = "Gujarat Public Service Commission (GPSC)",
                    jobTypeCategory = "GPSC",
                    vacancyCount = 340,
                    qualification = "Graduation",
                    ageLimitMin = 20,
                    ageLimitMax = 35,
                    lastDate = "2026-07-10",
                    examDate = "2026-11-23",
                    applyUrl = "https://gpsc-ojas.gujarat.gov.in/",
                    pdfUrl = "https://gpsc.gujarat.gov.in/advertisement/class1-2-gpsc-2026.pdf",
                    state = "Gujarat",
                    isRecommended = true,
                    description = "Gujarat State civil administration cadres including Deputy Collector, DySP, District Registrar."
                ),
                Job(
                    title = "Delhi & Ahmedabad Police Assistant Sub-Inspectors",
                    department = "State Home Department Services",
                    jobTypeCategory = "Police",
                    vacancyCount = 5400,
                    qualification = "12th Pass",
                    ageLimitMin = 18,
                    ageLimitMax = 25,
                    lastDate = "2026-07-15",
                    examDate = "2026-09-20",
                    applyUrl = "https://ojas.gujarat.gov.in/",
                    pdfUrl = "https://home.gujarat.gov.in/police_asi_recruitment_2026.pdf",
                    state = "Gujarat",
                    isRecommended = false,
                    description = "Public safety, criminal intelligence cataloging, regulatory field deployments."
                ),
                Job(
                    title = "Indian Army Agniveer General Duty (GD)",
                    department = "Indian Defense Services (Ministry of Defense)",
                    jobTypeCategory = "Defence",
                    vacancyCount = 25000,
                    qualification = "10th Pass",
                    ageLimitMin = 17,
                    ageLimitMax = 21,
                    lastDate = "2026-06-10",
                    examDate = "2026-07-15",
                    applyUrl = "https://joinindianarmy.nic.in/",
                    pdfUrl = "https://joinindianarmy.nic.in/agniveer_gd_2026.pdf",
                    state = "All India",
                    isRecommended = false,
                    description = "Active military tactical duties across various regiments in All India zones."
                )
            )
            dao.insertJobs(initialJobs)
        }

        val existingEvents = dao.getAllCalendarEvents().firstOrNull() ?: emptyList()
        if (existingEvents.isEmpty()) {
            val initialEvents = listOf(
                CalendarEvent(
                    jobTitle = "UPSC Civil Services Prelims 2026",
                    eventType = "Exam Date",
                    date = "2026-08-23",
                    department = "UPSC"
                ),
                CalendarEvent(
                    jobTitle = "SSC CGL Register Application Deadline",
                    eventType = "Deadline",
                    date = "2026-06-28",
                    department = "SSC"
                ),
                CalendarEvent(
                    jobTitle = "IBPS PO Prelims Examination",
                    eventType = "Exam Date",
                    date = "2026-08-16",
                    department = "Banking"
                ),
                CalendarEvent(
                    jobTitle = "Gujarat Talati Panchayat Sahayak Admit Card Release",
                    eventType = "Admit Card Out",
                    date = "2026-07-10",
                    department = "Talati"
                ),
                CalendarEvent(
                    jobTitle = "SSC MTS & Havaldar Final Merit List & Result",
                    eventType = "Result Declared",
                    date = "2026-06-05",
                    department = "SSC"
                ),
                CalendarEvent(
                    jobTitle = "Indian Army Agniveer Physical Screening Test",
                    eventType = "Exam Date",
                    date = "2026-07-15",
                    department = "Defence"
                )
            )
            dao.insertCalendarEvents(initialEvents)
        }

        val existingAffairs = dao.getAllCurrentAffairs().firstOrNull() ?: emptyList()
        if (existingAffairs.isEmpty()) {
            val initialAffairs = listOf(
                CurrentAffairs(
                    title = "India Successfully Deploys GSAT-32 Navigation Spacecraft",
                    summary = "ISRO launched GSAT-32 augmenting sovereign telemetry coordinates and civilian aviation tracking bounds.",
                    category = "Science",
                    date = "2026-05-28",
                    content = "The Indian Space Research Organisation (ISRO) has safely deployed its state-of-the-art GSAT-32 communications and navigation payload aboard GSLV-MkIII. This satellite will specifically elevate civilian aviation tracking capabilities and supply high-precision GPS augmentation bounds across secondary rural zones, serving as a critical question segment in the UPSC science & technology syllabus."
                ),
                CurrentAffairs(
                    title = "Sovereign Bond Yields Adjust Following RBI Repo Strategy",
                    summary = "The Reserve Bank of India retained repo ratios at 6.5% focusing on commodity price alignments and macro prudence.",
                    category = "Economy",
                    date = "2026-05-27",
                    content = "The monetary policy committee of the RBI announced structured alignments, maintaining lending benchmarks at 6.5%. Yield curves on 10-year secondary government securities adjusted slightly by 4 basis points. Banking and civil services economics domains frequently emphasize sovereign yields, liquidity metrics, and dynamic inflationary bands."
                ),
                CurrentAffairs(
                    title = "India Claims Golden Double in SAF Athletics Championship",
                    summary = "Sprints and Javelin athletes clinched maximum gold medals in the South Asian Athletics Games.",
                    category = "Sports",
                    date = "2026-05-26",
                    content = "Outstanding track athletic triumphs marked India's position at the header of SAF tournaments. General Knowledge segments across SSC CGL, Railway, and State PCS frequently catalog sports trophies, hosts, and individual records."
                )
            )
            dao.insertCurrentAffairs(initialAffairs)
        }

        val existingMockTests = dao.getAllMockTests().firstOrNull() ?: emptyList()
        if (existingMockTests.isEmpty()) {
            val initialMockTests = listOf(
                MockTest(
                    examName = "SSC CGL",
                    title = "SSC CGL General Intelligence & Reasoning Full Mock Test",
                    totalQuestions = 25,
                    durationMinutes = 20,
                    isPremium = false
                ),
                MockTest(
                    examName = "Banking",
                    title = "IBPS PO Quantitative Aptitude Speed Test",
                    totalQuestions = 35,
                    durationMinutes = 20,
                    isPremium = false
                ),
                MockTest(
                    examName = "GPSC",
                    title = "GPSC Administrative Cadres GS Paper 1 Premium Test",
                    totalQuestions = 100,
                    durationMinutes = 120,
                    isPremium = true
                ),
                MockTest(
                    examName = "UPSC",
                    title = "UPSC Civil Services CSAT Logical Reasoning Masterclass",
                    totalQuestions = 50,
                    durationMinutes = 60,
                    isPremium = true
                )
            )
            dao.insertMockTests(initialMockTests)
        }
    }
}
