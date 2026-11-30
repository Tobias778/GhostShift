package au.edu.jcu.ghostshift.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OsintMissionTest {

    @Test
    fun search_matchesKeywords_caseInsensitive() {
        val ids = OsintMission.search("ADRIAN Voss").map { it.id }
        assertTrue("leadership" in ids)
        assertTrue("news" in ids)
        assertTrue("forum" !in ids) // the forum post never names Voss
    }

    @Test
    fun search_findsLeakedPolicy_whenAskingAboutPasswords() {
        assertTrue("forum" in OsintMission.search("ayakasides password").map { it.id })
    }

    @Test
    fun search_blankOrUnrelated_returnsNothing() {
        assertTrue(OsintMission.search("   ").isEmpty())
        assertTrue(OsintMission.search("weather tomorrow").isEmpty())
    }

    @Test
    fun search_neverReturnsTheSearchPageItself() {
        assertTrue(OsintMission.search("ayakasides").none { it.id == OsintMission.SEARCH_PAGE_ID })
    }

    @Test
    fun onlyFoundingYear_isAccepted() {
        assertEquals(PasswordCheck.Accepted, OsintMission.checkPassword(OsintMission.FOUNDED_CLUE))
        assertTrue(OsintMission.checkPassword(OsintMission.BIRTH_CLUE) is PasswordCheck.Rejected)
        assertTrue(OsintMission.checkPassword(OsintMission.DOG_CLUE) is PasswordCheck.Rejected)
        assertEquals("dominion2002", OsintMission.passwordFor(OsintMission.FOUNDED_CLUE))
    }

    @Test
    fun everyClue_appearsOnSomePage_andEveryLinkResolves() {
        val blocks = OsintMission.pages.values.flatMap { it.blocks }
        val clueIdsOnPages = blocks.filterIsInstance<PageBlock.ClueText>().map { it.clueId }.toSet()
        assertEquals(OsintMission.clues.keys, clueIdsOnPages)
        blocks.filterIsInstance<PageBlock.Link>().forEach { link ->
            assertTrue("Broken link to ${link.pageId}", link.pageId in OsintMission.pages)
        }
    }
}
