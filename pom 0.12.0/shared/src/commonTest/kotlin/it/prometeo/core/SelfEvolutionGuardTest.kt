package it.prometeo.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SelfEvolutionGuardTest {
    private fun request(
        path: String = "pom 0.12.0/shared/src/commonMain/kotlin/it/prometeo/core/ui/Dashboard.kt",
        approved: Boolean = true,
        tested: Boolean = true,
        rollback: Boolean = true
    ) = SourcePatchRequest(EvolutionCommand.APPLY_APPROVED_PATCH, path, approved, tested, rollback)

    @Test fun sourcePatchNeedsOwnerApproval() {
        assertEquals(EvolutionDecision.REQUIRE_OWNER_APPROVAL, SelfEvolutionGuard.evaluate(request(approved = false)))
    }
    @Test fun sourcePatchNeedsPassingTestsAndRollback() {
        assertEquals(EvolutionDecision.REQUIRE_TESTS, SelfEvolutionGuard.evaluate(request(tested = false)))
        assertEquals(EvolutionDecision.REQUIRE_ROLLBACK_SNAPSHOT, SelfEvolutionGuard.evaluate(request(rollback = false)))
        assertEquals(
            EvolutionDecision.REQUIRE_TESTS,
            SelfEvolutionGuard.evaluate(request(tested = false, rollback = false)),
            "Test non superati hanno priorità rispetto alla richiesta di snapshot"
        )
    }
    @Test fun securityAndBuildFilesAreNeverSelfEditable() {
        assertEquals(EvolutionDecision.DENY, SelfEvolutionGuard.evaluate(request(
            path = "pom 0.12.0/shared/src/commonMain/kotlin/it/prometeo/core/AccessPolicy.kt"
        )))
        assertEquals(EvolutionDecision.DENY, SelfEvolutionGuard.evaluate(request(path = "settings.gradle.kts")))
        assertEquals(EvolutionDecision.DENY, SelfEvolutionGuard.evaluate(request(
            path = "pom 0.12.0/shared/src/commonMain/kotlin/it/prometeo/core/SelfEvolution.kt"
        )))
    }
    @Test fun traversalAndNonKotlinFilesAreRejected() {
        assertEquals(EvolutionDecision.DENY, SelfEvolutionGuard.evaluate(request(
            path = "pom 0.12.0/shared/src/commonMain/kotlin/it/prometeo/core/../../secrets.kt"
        )))
        assertEquals(EvolutionDecision.DENY, SelfEvolutionGuard.evaluate(request(path = "README.md")))
    }
    @Test fun approvedTestedPatchWithRollbackIsAllowed() {
        assertEquals(EvolutionDecision.ALLOW, SelfEvolutionGuard.evaluate(request()))
    }
    @Test fun staticImageProfileAcceptsPersistedContentUri() {
        val profile = VisualProfile(backgroundReference = "content://media/background/1", backgroundKind = BackgroundKind.STATIC_IMAGE)
        assertTrue(profile.isValid())
    }
    @Test fun animatedBackgroundRespectsReducedMotion() {
        val profile = VisualProfile(
            backgroundReference = "content://media/background/2",
            backgroundKind = BackgroundKind.ANIMATED_IMAGE,
            animationEnabled = true,
            reduceMotion = true
        )
        assertFalse(profile.isValid())
        assertFalse(profile.effectiveAnimationEnabled())
    }
    @Test fun arbitrarySchemesAreRejectedForBackgrounds() {
        assertFalse(VisualProfile(backgroundReference = "javascript:alert(1)", backgroundKind = BackgroundKind.STATIC_IMAGE).isValid())
    }
}
