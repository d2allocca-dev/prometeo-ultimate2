package it.prometeo.core

/** Deterministic on-device helper: useful offline, but not a sentient or generative model. */
object LocalIntelligence {
    fun respond(input: String, assistantName: String, memories: List<String>, tasks: List<Pair<String, Boolean>>): String {
        val q = normalize(input)
        val asksAboutAi = Regex("\\bai\\b", RegexOption.IGNORE_CASE).containsMatchIn(input) ||
            containsAny(q, "intelligenza", "come funzioni")
        if (q.isBlank() && !asksAboutAi) return "Scrivi una richiesta e ti aiuterò con le funzioni disponibili sul dispositivo."
        val recalled = memories.map { it to score(q, normalize(it)) }
            .filter { it.second > 0 }.sortedByDescending { it.second }.take(3).map { it.first }

        // Specific commands take precedence over greetings and general conversation.
        return when {
            containsAny(q, "cosa ricordi", "cosa sai", "ricordi", "cerca nei ricordi", "cerca nelle note") ->
                if (recalled.isEmpty()) "Non ho trovato appunti pertinenti. Puoi aggiungere informazioni nella sezione Note." else "Ho trovato queste informazioni salvate:\n" + recalled.joinToString("\n• ", prefix = "• ")
            containsAny(q, "attività", "compiti", "cose da fare", "todo") -> {
                val open = tasks.filterNot { it.second }
                if (open.isEmpty()) "Non risultano attività aperte." else "Attività ancora aperte:\n" + open.take(8).joinToString("\n• ", prefix = "• ") { it.first }
            }
            containsAny(q, "verifica parola", "controlla parola", "cerca parola", "parola esiste") -> {
                val term = input.trim().substringAfterLast(' ').trim().trim { it in ".,?!'\"()[]" }
                if (term.length < 2) "Indica la parola da verificare, per esempio: verifica parola casa."
                else {
                    val matches = PlatformStore.searchLexicon(term)
                    if (matches.isEmpty()) "Non trovo parole che iniziano con '$term'. Se il lessico non è ancora stato scaricato, apri Impostazioni > Biblioteca di conoscenza."
                    else "Nel lessico italiano ho trovato: " + matches.joinToString(", ")
                }
            }
            containsAny(q, "offline", "senza internet", "senza rete") -> "Le funzioni locali (note, attività e ricerca negli appunti) funzionano senza rete. Le risposte generative avanzate richiedono un modello AI installato o un servizio remoto configurato."
            asksAboutAi -> "Sono $assistantName. In questa modalità uso funzioni locali deterministiche e i dati che hai salvato. Non dichiaro di essere senziente; un modello generativo richiede un motore AI dedicato."
            isGreeting(q) -> "Ciao, sono $assistantName. Posso organizzare attività, conservare appunti e ritrovare informazioni salvate."
            recalled.isNotEmpty() -> "Questi appunti potrebbero essere pertinenti:\n" + recalled.joinToString("\n• ", prefix = "• ") + "\n\nSe vuoi, posso aiutarti a organizzarli nelle Note."
            else -> "Ho compreso la richiesta, ma in modalità locale non dispongo ancora di un modello generativo per ragionare liberamente. Posso cercare nelle Note, riepilogare le attività e aiutarti a organizzare le informazioni."
        }
    }

    private fun isGreeting(value: String): Boolean =
        value in setOf("ciao", "buongiorno", "buonasera", "salve") ||
            listOf("ciao ", "buongiorno ", "buonasera ", "salve ").any { value.startsWith(it) }

    private fun normalize(value: String): String = value.lowercase()
        .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
        .split(Regex("\\s+"))
        .filter { it.length > 2 }
        .distinct()
        .joinToString(" ")

    private fun score(query: String, memory: String): Int {
        val terms = query.split(' ').filter { it.length > 2 }
        if (terms.isEmpty()) return 0
        val memoryTerms = memory.split(' ').toSet()
        return terms.count { it in memoryTerms }
    }

    private fun containsAny(value: String, vararg terms: String): Boolean = terms.any { value.contains(it) }
}
