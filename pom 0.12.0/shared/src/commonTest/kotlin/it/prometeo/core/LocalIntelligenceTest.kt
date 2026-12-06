package it.prometeo.core

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class LocalIntelligenceTest {
    @Test fun greetingsUseChosenAssistantName() {
        assertContains(LocalIntelligence.respond("Ciao", "Atena", emptyList(), emptyList()), "Atena")
    }
    @Test fun memorySearchReturnsRelevantNotes() {
        val result = LocalIntelligence.respond("cerca nelle note drone", "Prometeo", listOf("Pianificare volo drone sabato", "Comprare pane"), emptyList())
        assertContains(result, "drone")
    }
    @Test fun taskSummaryOnlyShowsOpenItems() {
        val result = LocalIntelligence.respond("elenca attività", "Prometeo", emptyList(), listOf("Aperta" to false, "Chiusa" to true))
        assertContains(result, "Aperta")
        kotlin.test.assertFalse(result.contains("Chiusa"))
    }
    @Test fun actionIntentHasPriorityOverGreeting() {
        val result = LocalIntelligence.respond("Ciao, elenca attività", "Prometeo", emptyList(), listOf("Verificare build" to false))
        assertContains(result, "Verificare build")
        kotlin.test.assertFalse(result.contains("Ciao, sono Prometeo"))
    }
    @Test fun shortAiAcronymIsRecognized() {
        assertContains(
            LocalIntelligence.respond("AI?", "Prometeo", emptyList(), emptyList()),
            "Non dichiaro di essere senziente"
        )
    }
    @Test fun dictionaryCommandIsRecognizedWhenNoLexiconIsInstalled() {
        assertContains(
            LocalIntelligence.respond("verifica parola casa", "Prometeo", emptyList(), emptyList()),
            "Biblioteca di conoscenza"
        )
    }
    @Test fun emptyInputDoesNotCrash() {
        assertContains(LocalIntelligence.respond("   ", "Prometeo", emptyList(), emptyList()), "Scrivi")
    }
    @Test fun endpointRejectsPlainHttp() {
        assertEquals(false, isSecureAiEndpoint("http://example.com"))
        assertEquals(true, isSecureAiEndpoint("https://example.com/api"))
    }
}
