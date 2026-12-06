package it.prometeo.core

/**
 * Guardrail for proposed self-repair/self-evolution changes.
 * This is a local policy gate, not a cryptographic authorization system.
 */
enum class EvolutionCommand(val code: String) {
    ANALYZE("PMT.EVO.001"),
    DIAGNOSE("PMT.EVO.002"),
    PROPOSE_PATCH("PMT.EVO.003"),
    RUN_STATIC_CHECKS("PMT.EVO.004"),
    APPLY_APPROVED_PATCH("PMT.EVO.005"),
    ROLLBACK("PMT.EVO.006"),
    UPDATE_VISUAL_PROFILE("PMT.UI.001"),
    SAVE_BACKGROUND("PMT.UI.002"),
    ENABLE_ANIMATION("PMT.UI.003"),
    REVIEW_MEMORY_RULES("PMT.COG.001"),
    UPDATE_KNOWLEDGE_PROFILE("PMT.COG.002")
}

enum class EvolutionDecision {
    ALLOW, REQUIRE_OWNER_APPROVAL, REQUIRE_TESTS, REQUIRE_ROLLBACK_SNAPSHOT, DENY
}

data class SourcePatchRequest(
    val command: EvolutionCommand,
    val targetPath: String,
    val ownerApproved: Boolean,
    val testsPassed: Boolean,
    val rollbackSnapshotAvailable: Boolean
)

object SelfEvolutionGuard {
    private val editableRoots = listOf(
        "pom 0.12.0/shared/src/commonMain/kotlin/it/prometeo/core/",
        "pom 0.12.0/androidApp/src/main/java/it/prometeo/ultimate/",
        "pom 0.12.0/evolutionApp/src/main/java/it/prometeo/evolution/"
    )
    private val protectedFragments = listOf(
        "/Security.kt", "/AccessPolicy.kt", "/PlatformStore.kt", "/SelfEvolution.kt",
        "/AndroidManifest.xml", "/build.gradle", "/settings.gradle",
        "/gradle.properties", "/.github/", "/backend/", "local.properties"
    )

    /**
     * Priority: deny invalid/protected targets; require ZEUS approval; require
     * passing checks; require a rollback snapshot; only then permit the patch.
     * This gate does not itself execute or install code.
     */
    fun evaluate(request: SourcePatchRequest): EvolutionDecision {
        if (request.command != EvolutionCommand.APPLY_APPROVED_PATCH) return EvolutionDecision.DENY
        val path = request.targetPath.replace('\\', '/')
        if (path.startsWith("/") || path.split('/').any { it == ".." || it == "." }) return EvolutionDecision.DENY
        if (protectedFragments.any { path.contains(it, ignoreCase = true) }) return EvolutionDecision.DENY
        if (!editableRoots.any { path.startsWith(it) } || !path.endsWith(".kt")) return EvolutionDecision.DENY
        if (!request.ownerApproved) return EvolutionDecision.REQUIRE_OWNER_APPROVAL
        if (!request.testsPassed) return EvolutionDecision.REQUIRE_TESTS
        if (!request.rollbackSnapshotAvailable) return EvolutionDecision.REQUIRE_ROLLBACK_SNAPSHOT
        return EvolutionDecision.ALLOW
    }
}

enum class BackgroundKind { PRESET, STATIC_IMAGE, ANIMATED_IMAGE }

data class VisualProfile(
    val presetId: String = "cosmic-blue",
    val backgroundReference: String = "",
    val backgroundKind: BackgroundKind = BackgroundKind.PRESET,
    val animationEnabled: Boolean = false,
    val reduceMotion: Boolean = false
) {
    fun isValid(): Boolean {
        if (presetId.length > 48 || backgroundReference.length > 2048) return false
        if (backgroundKind == BackgroundKind.PRESET) return backgroundReference.isBlank() && !animationEnabled
        if (backgroundReference.isBlank()) return false
        if (backgroundKind == BackgroundKind.ANIMATED_IMAGE && reduceMotion && animationEnabled) return false
        return backgroundReference.startsWith("content://") ||
            backgroundReference.startsWith("https://", ignoreCase = true) ||
            backgroundReference.startsWith("app-resource://")
    }

    fun effectiveAnimationEnabled(): Boolean =
        animationEnabled && !reduceMotion && backgroundKind == BackgroundKind.ANIMATED_IMAGE
}
