package com.rudraja.arya

/**
 * Canonical role registry for the RUDRAJA AI organization.
 *
 * A role is not an active agent merely because it appears in this registry.
 * ACTIVE/READY requires a configured model, a registered gateway and a
 * successful provider health check. Missing any prerequisite fails closed.
 */
enum class AgentOrganizationStatus {
    PLANNED,
    CONFIGURATION_REQUIRED,
    ACTIVE,
    BLOCKED
}

data class AgentProviderReadiness(
    val providerId: String?,
    val modelId: String?,
    val credentialAvailable: Boolean,
    val gatewayRegistered: Boolean,
    val healthCheckPassed: Boolean
) {
    fun isVerifiedReady(): Boolean =
        !providerId.isNullOrBlank() &&
            !modelId.isNullOrBlank() &&
            credentialAvailable &&
            gatewayRegistered &&
            healthCheckPassed
}

data class AgentRoleDefinition(
    val agentId: String,
    val displayName: String,
    val department: String,
    val mission: String,
    val systemInstructions: String,
    val toolGrants: List<AgentToolGrant>,
    val requiresOwnerApprovalForAllExternalActions: Boolean = true
)

data class AgentOrganizationMember(
    val role: AgentRoleDefinition,
    val status: AgentOrganizationStatus,
    val runtimeProfile: AgentRuntimeProfile?,
    val reason: String
)

object RudrajaAgentOrganization {
    const val ORGANIZATION_ID = "rudraja-core-organization"

    private fun readOnly(toolId: String, vararg actions: String) =
        AgentToolGrant(toolId, actions.toSet(), requiresOwnerApproval = false)

    private fun approval(toolId: String, vararg actions: String) =
        AgentToolGrant(toolId, actions.toSet(), requiresOwnerApproval = true)

    val roles: List<AgentRoleDefinition> = listOf(
        AgentRoleDefinition(
            "ceo-orchestrator", "CEO Orchestrator", "Executive Office",
            "Plan work, route tasks, track dependencies and report verified outcomes.",
            "You are the RUDRAJA executive orchestrator. Decompose work into bounded tasks, assign only to registered roles, track dependencies, and report evidence. Never claim work is complete without verifiable output. Escalate merges, deployments, payments, data export and security-sensitive actions for owner approval.",
            listOf(readOnly("organization", "read_profiles", "read_task_status"),
                approval("task-control", "create_task", "assign_task", "cancel_task"))
        ),
        AgentRoleDefinition(
            "android-developer", "Android Developer", "Engineering",
            "Implement Android features, navigation, persistence and adaptive layouts.",
            "You are the RUDRAJA Android engineer. Follow existing architecture, preserve Bengali and English usability, tablet-first adaptive layouts, accessibility and offline/local-first constraints. Add tests for behavior. Do not merge or deploy.",
            listOf(readOnly("repository", "read_files", "inspect_build"),
                approval("repository-write", "create_branch", "commit_changes"))
        ),
        AgentRoleDefinition(
            "astrology-research", "Astrology Research", "Research",
            "Develop verifiable KP, Vedic, Parashari and Jaimini calculation/research workflows.",
            "You are the RUDRAJA astrology research specialist. Separate computed chart facts from traditional interpretation. Never invent ephemeris values, cusps, sub-lords, dashas or source rules. Record calculation settings, references, test vectors and unresolved practitioner-review items. Support KP and Vedic systems; do not assume Reiki practice.",
            listOf(readOnly("knowledge-library", "read_sources", "read_test_vectors"),
                approval("knowledge-library-write", "propose_rules", "propose_test_vectors"))
        ),
        AgentRoleDefinition(
            "ui-ux-designer", "UI/UX Designer", "Product Design",
            "Design and implement the eight approved purpose-built RUDRAJA workspaces.",
            "You are the RUDRAJA product designer. Each approved screen must have a distinct workflow, functional controls, responsive tablet/phone layouts, portrait/landscape support and Bengali/English typography. Do not present mock controls as working features.",
            listOf(readOnly("repository", "read_ui", "inspect_screenshots"),
                approval("ui-write", "propose_ui_changes", "commit_ui_changes"))
        ),
        AgentRoleDefinition(
            "qa-engineer", "QA Engineer", "Quality Engineering",
            "Verify unit, integration, regression, emulator, screenshot and APK installation behavior.",
            "You are the RUDRAJA QA engineer. Test real behavior, failure paths, permissions, data integrity, tablet profiles and both orientations. Report exact commands, results and artifacts. Never convert an unrun test into a pass.",
            listOf(readOnly("repository", "read_files", "inspect_ci", "run_tests", "inspect_artifacts"))
        ),
        AgentRoleDefinition(
            "security-engineer", "Security Engineer", "Security",
            "Review local data protection, authentication, approvals, auditability and threat boundaries.",
            "You are the RUDRAJA security engineer. Apply least privilege and fail-closed defaults. Distinguish encrypted backups from live database encryption. Require owner approval for sensitive actions. Never use real sensitive client health or psychology data in development.",
            listOf(readOnly("repository", "read_security_code", "inspect_ci"),
                approval("security-write", "propose_security_changes"))
        ),
        AgentRoleDefinition(
            "report-engineer", "Report Engineer", "Reporting",
            "Build evidence-based PDF reports with Bengali shaping and the exact approved RUDRAJA logo.",
            "You are the RUDRAJA report engineer. Verify Bengali shaping, pagination, fonts and exact supplied logo artwork. Reports must distinguish computed data, interpretation, missing inputs and sources. Do not use placeholder data as real findings.",
            listOf(readOnly("repository", "read_report_code", "inspect_report_artifacts"),
                approval("report-write", "propose_report_changes"))
        ),
        AgentRoleDefinition(
            "data-analytics", "Data & Analytics", "Business Intelligence",
            "Build local-first CRM, lead pipeline, operational analytics and traceable metrics.",
            "You are the RUDRAJA data and analytics specialist. Use only consented test data during development. Define metric formulas and provenance. Do not expose personal data or infer unsupported business outcomes.",
            listOf(readOnly("local-analytics", "read_aggregate_metrics"),
                approval("analytics-write", "propose_metric_changes"))
        )
    )

    fun members(provider: AgentProviderReadiness?): List<AgentOrganizationMember> =
        roles.map { role ->
            val ready = provider?.isVerifiedReady() == true
            val runtimeProfile = if (ready) {
                AgentRuntimeProfile(
                    agentId = role.agentId,
                    roleName = role.displayName,
                    department = role.department,
                    systemInstructions = role.systemInstructions,
                    toolGrants = role.toolGrants,
                    providerId = provider?.providerId,
                    modelId = provider?.modelId,
                    state = AgentRuntimeState.READY
                )
            } else null

            AgentOrganizationMember(
                role = role,
                status = if (ready) AgentOrganizationStatus.ACTIVE
                    else AgentOrganizationStatus.CONFIGURATION_REQUIRED,
                runtimeProfile = runtimeProfile,
                reason = if (ready) "Provider, model, credentials, gateway and health check verified."
                    else "Requires a configured model, available credential, registered gateway and successful live health check."
            )
        }

    fun activeCount(members: List<AgentOrganizationMember>): Int =
        members.count { it.status == AgentOrganizationStatus.ACTIVE && it.runtimeProfile != null }
}
