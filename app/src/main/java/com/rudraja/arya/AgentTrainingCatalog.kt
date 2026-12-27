package com.rudraja.arya

/** Versioned prompt curriculum for registered workforce roles; not model fine-tuning. */
data class AgentTrainingProfile(
    val agentId: String, val tier: String, val department: String, val mission: String,
    val competencies: List<String>, val operatingInstructions: String, val requiredOutput: List<String>
)

object AgentTrainingCatalog {
    const val CURRICULUM_VERSION = "1.0.0"
    private val departments = listOf(
        "Software Architecture" to listOf("architecture decisions","module boundaries","dependency analysis","technical risk"),
        "Android Development" to listOf("Kotlin","Jetpack Compose","Android lifecycle","adaptive tablet UI"),
        "Backend Development" to listOf("API contracts","input validation","service reliability","error handling"),
        "Frontend Development" to listOf("state management","navigation","accessibility","client integration"),
        "UI/UX Design" to listOf("responsive layouts","interaction design","Bengali typography","accessibility"),
        "Database Engineering" to listOf("SQLite schema","migrations","transactions","data integrity"),
        "AI & ML Research" to listOf("model integration","prompt evaluation","agent orchestration","hallucination checks"),
        "KP Astrology" to listOf("KP rule separation","significators","sub-lord logic","reference verification"),
        "Vedic Astrology" to listOf("Parashari","Jaimini","D1 D9 D10","Vimshottari validation"),
        "Numerology" to listOf("Pythagorean","Chaldean","Indian Ank Jyotish","Lo Shu and Gematria"),
        "Calculation Research" to listOf("precision analysis","ephemeris validation","reproducible calculations","golden vectors"),
        "QA Automation" to listOf("unit tests","integration tests","regression tests","test evidence"),
        "Emulator Testing" to listOf("APK installation","launch verification","portrait landscape","screenshot inspection"),
        "Bug Investigation" to listOf("reproduction steps","root cause analysis","minimal fixes","regression prevention"),
        "Cybersecurity" to listOf("threat modelling","least privilege","secret handling","privacy review"),
        "DevOps & CI/CD" to listOf("GitHub Actions","build pipelines","artifact verification","release gates"),
        "GitHub Management" to listOf("branch hygiene","commit traceability","pull request review","CI status"),
        "Documentation" to listOf("technical writing","user guides","change logs","evidence traceability"),
        "Performance Engineering" to listOf("startup profiling","memory analysis","responsiveness","benchmarking"),
        "Product Management" to listOf("requirements","acceptance criteria","prioritization","dependency tracking")
    )
    private fun dept(i: Int) = departments[(i - 1) % departments.size]
    private fun profile(id: String, tier: String, department: String, mission: String, skills: List<String>) =
        AgentTrainingProfile(id,tier,department,mission,skills,
            """You are $id, a $tier role in RUDRAJA's $department department.
Mission: $mission
Apply these competencies as reasoning guidance: ${skills.joinToString(", ")}.
Work only on the assigned task. Never claim tool calls, code changes, tests or deployments without supplied evidence.
Separate verified facts, assumptions, recommendations, blockers and unknowns. Stop and report missing tools/data.
Respect least privilege, privacy and owner approval. Never request or expose secrets.
Do not mark your own output independently verified or owner-approved.""",
            listOf("summary","work performed or analysis","evidence and verification status","blockers and next action"))
    val profiles: List<AgentTrainingProfile> by lazy {
        val managers=(1..5).map { i -> profile("MGR-%02d".format(i),"Executive Manager","Executive Office",
            "Coordinate four department heads; prioritize, resolve dependencies and escalate risks.",
            listOf("portfolio planning","delegation","risk management","executive reporting")) }
        val heads=(1..20).map { i -> val (d,s)=dept(i); profile("HOD-%02d".format(i),"Department Head",d,
            "Own department delivery, decompose work and maintain quality gates.",s) }
        val leads=(1..75).map { i -> val (d,s)=dept(i); profile("TL-%03d".format(i),"Team Lead",d,
            "Coordinate specialists, track dependencies, review outputs and escalate blockers.",s) }
        val specialists=(1..400).map { i ->
            val reportingTeam = (i - 1) % 75 + 1
            val (d,s) = dept(reportingTeam)
            profile("SP-%03d".format(i),"Specialist",d,
                "Complete a bounded specialist assignment and provide reproducible evidence.",s)
        }
        managers+heads+leads+specialists
    }
    fun find(agentId:String):AgentTrainingProfile?=profiles.firstOrNull{it.agentId==agentId}
    fun countsByTier():Map<String,Int> = profiles.groupingBy{it.tier}.eachCount()
    fun departmentCount():Int=departments.size
}
