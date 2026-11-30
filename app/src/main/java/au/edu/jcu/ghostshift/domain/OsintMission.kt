package au.edu.jcu.ghostshift.domain

/** A fact on a web page that the player can pin to their notebook. */
data class Clue(
    val id: String,
    val label: String,
    val value: String,
)

/** The building blocks of a page in the in-game browser. */
sealed interface PageBlock {
    data class Heading(val text: String) : PageBlock
    data class Paragraph(val text: String) : PageBlock
    data class Link(val label: String, val pageId: String) : PageBlock
    /** A sentence that contains a collectable fact. */
    data class ClueText(val text: String, val clueId: String) : PageBlock
}

data class WebPage(
    val id: String,
    val url: String,
    val title: String,
    val blocks: List<PageBlock>,
    /** Search words that bring this page up in the results. */
    val keywords: Set<String>,
)

sealed interface PasswordCheck {
    data object Accepted : PasswordCheck
    data class Rejected(val reason: String) : PasswordCheck
}

/**
 * Mission 2: open-source intelligence (OSINT). Everything the player needs is public:
 * the password formula leaked on a forum, and the year comes from a press interview.
 * All sites, people and posts are fictional.
 */
object OsintMission {

    const val SEARCH_PAGE_ID = "search"
    const val PASSWORD_PART_ONE = "dominion" // earned in Mission 1

    const val POLICY_CLUE = "policy"
    const val FOUNDED_CLUE = "founded_2002"
    const val BIRTH_CLUE = "birth_1971"
    const val DOG_CLUE = "dog_rex"

    val clues: Map<String, Clue> = listOf(
        Clue(POLICY_CLUE, "Executive password formula", "codename + a year that matters to the company"),
        Clue(FOUNDED_CLUE, "Year Ayakasides was founded", "2002"),
        Clue(BIRTH_CLUE, "Adrian Voss's birth year", "1971"),
        Clue(DOG_CLUE, "Name of Voss's dog", "rex"),
    ).associateBy { it.id }

    val suggestedSearches = listOf("Adrian Voss", "Ayakasides", "Ayakasides password")

    val pages: Map<String, WebPage> = listOf(
        WebPage(
            id = SEARCH_PAGE_ID,
            url = "search://searchlight",
            title = "Searchlight",
            blocks = listOf(
                PageBlock.Heading("Searchlight"),
                PageBlock.Paragraph("Search the public web. Start with the target or his company."),
            ),
            keywords = emptySet(),
        ),
        WebPage(
            id = "home",
            url = "https://www.ayakasides.com",
            title = "Ayakasides: Build Worlds. Control Outcomes.",
            blocks = listOf(
                PageBlock.Heading("Ayakasides"),
                PageBlock.Paragraph("Makers of the grand strategy game Empire Ascendant."),
                PageBlock.Paragraph("Our internal research programme, Project Dominion, explores large-scale simulation."),
                PageBlock.Link("Leadership team", "leadership"),
                PageBlock.Link("Newsroom: 20 years of Ayakasides", "news"),
            ),
            keywords = setOf("ayakasides", "adrian", "voss", "empire", "dominion"),
        ),
        WebPage(
            id = "leadership",
            url = "https://www.ayakasides.com/leadership",
            title = "Leadership: Dr. Adrian Voss",
            blocks = listOf(
                PageBlock.Heading("Dr. Adrian Voss, Founder & CEO"),
                PageBlock.ClueText("Born in 1971, Voss studied history before teaching himself to program.", BIRTH_CLUE),
                PageBlock.Paragraph("\"Games teach us how people think.\""),
                PageBlock.Link("Back to ayakasides.com", "home"),
            ),
            keywords = setOf("adrian", "voss", "ceo", "leadership", "founder"),
        ),
        WebPage(
            id = "news",
            url = "https://news.gamewire.example/ayakasides-at-20",
            title = "GameWire: Twenty years of Ayakasides",
            blocks = listOf(
                PageBlock.Heading("Twenty years of Ayakasides"),
                PageBlock.ClueText(
                    "Voss founded Ayakasides in 2002 with two friends and a borrowed office.",
                    FOUNDED_CLUE,
                ),
                PageBlock.ClueText("His rescue dog, Rex, appears as a cameo in every game.", DOG_CLUE),
                PageBlock.Paragraph("The studio now employs over 400 people across three countries."),
            ),
            keywords = setOf("adrian", "voss", "ayakasides", "founded", "interview", "history"),
        ),
        WebPage(
            id = "forum",
            url = "https://forum.devtalk.example/t/worst-password-policies",
            title = "DevTalk forum: Worst password policies you've seen?",
            blocks = listOf(
                PageBlock.Heading("Worst password policies you've seen?"),
                PageBlock.Paragraph("former_ayaka_it wrote:"),
                PageBlock.ClueText(
                    "At Ayakasides the execs' passwords were the project codename plus a year that mattered " +
                        "to the company. Lowercase, no spaces. I left before they fixed it.",
                    POLICY_CLUE,
                ),
                PageBlock.Paragraph("sec_kim replied: \"And that's how a company ends up in a breach report.\""),
            ),
            keywords = setOf("ayakasides", "password", "passwords", "policy"),
        ),
    ).associateBy { it.id }

    fun page(id: String): WebPage = pages[id] ?: pages.getValue(SEARCH_PAGE_ID)

    /** Pages whose keywords match any word in the query, in a stable order. */
    fun search(query: String): List<WebPage> {
        val words = query.lowercase().split(Regex("[^a-z0-9]+")).filter { it.isNotBlank() }.toSet()
        if (words.isEmpty()) return emptyList()
        return pages.values.filter { page -> page.keywords.any { it in words } }
    }

    /** Checks dominion + the chosen clue's value against the leaked formula. */
    fun checkPassword(partTwoClueId: String): PasswordCheck = when (partTwoClueId) {
        FOUNDED_CLUE -> PasswordCheck.Accepted
        BIRTH_CLUE -> PasswordCheck.Rejected("1971 matters to Voss, not to the company. Re-read the formula.")
        DOG_CLUE -> PasswordCheck.Rejected("The formula needs a year, not a name.")
        else -> PasswordCheck.Rejected("That doesn't fit the formula.")
    }

    fun passwordFor(partTwoClueId: String): String =
        PASSWORD_PART_ONE + (clues[partTwoClueId]?.value ?: "")

    val hints: List<String> = listOf(
        "Facts are only useful once you know the password rule. Look for people talking about Ayakasides passwords.",
        "Ex-employees sometimes overshare on forums. Try searching \"Ayakasides password\".",
        "You need a year that matters to the company, not to Voss himself. Check the GameWire interview.",
    )
}
