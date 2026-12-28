package io.manyu.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ScreenStateTest {
    @Test
    fun readingKeepsTheCategoryAndDetailInTheBackStack() {
        val tab = MainTab.Categories
        val list = Screen.Browse.Main
        val detail = Screen.Detail(comic.summary.id, list, continueWhenReady = true, openChapterId = chapter.id)
        val reader = Screen.Reader(
            comic, chapter, ReadingPosition(),
            detail.copy(continueWhenReady = false, openChapterId = null),
        )

        assertEquals(list.stateKeys(tab), detail.stateKeys(tab).dropLast(1))
        assertEquals(detail.stateKeys(tab), reader.stateKeys(tab).dropLast(1))
        assertNotEquals(list.stateKeys(MainTab.Home), list.stateKeys(tab))
    }

    @Test
    fun commentListKeepsDetailAndFavoritePositionsInTheBackStack() {
        val tab = MainTab.Profile
        val detail = Screen.Detail(comic.summary.id, Screen.Browse.Favorites)
        val comments = Screen.Comments(detail, comic.summary)
        assertEquals(detail.stateKeys(tab), comments.stateKeys(tab).dropLast(1))
        assertEquals(Screen.Browse.Favorites.stateKeys(tab), comments.stateKeys(tab).dropLast(2))
    }

    @Test
    fun searchesAndComicDetailsKeepSeparateStateAtEachDepth() {
        val tab = MainTab.Home
        val firstSearch = Screen.Browse.Search()
        val firstDetail = Screen.Detail(comic.summary.id, firstSearch)
        val nextSearch = Screen.Browse.Search(SearchReturn(firstDetail, SearchState()))
        val nextDetail = Screen.Detail(comic.summary.id, nextSearch)
        val reader = Screen.Reader(comic, chapter, ReadingPosition(), nextDetail)

        assertEquals(firstDetail.stateKeys(tab), nextSearch.stateKeys(tab).dropLast(1))
        assertEquals(nextSearch.stateKeys(tab), nextDetail.stateKeys(tab).dropLast(1))
        assertEquals(nextDetail.stateKeys(tab), reader.stateKeys(tab).dropLast(1))
        val keys = reader.stateKeys(tab)
        assertEquals(keys.size, keys.toSet().size)
    }

    @Test
    fun openingDetailFromDownloadsPreservesDownloadBackStack() {
        val tab = MainTab.Profile
        val folder = Screen.Browse.DownloadFolder(comic.summary)
        val fromList = Screen.Detail(comic.summary.id, Screen.Browse.Downloads, refresh = true)
        val fromFolder = Screen.Detail(comic.summary.id, folder, refresh = true)

        assertEquals(Screen.Browse.Downloads.stateKeys(tab), fromList.stateKeys(tab).dropLast(1))
        assertEquals(folder.stateKeys(tab), fromFolder.stateKeys(tab).dropLast(1))
        assertEquals(Screen.Browse.Downloads.stateKeys(tab), fromFolder.stateKeys(tab).dropLast(2))
        assertNotEquals(fromList.stateKeys(tab), fromFolder.stateKeys(tab))
    }

    private val chapter = Chapter("456", "测试章节")
    private val comic = ComicDetail(
        ComicSummary("123", "测试漫画", "测试作者", cover = null),
        description = "", tags = emptyList(), chapters = listOf(chapter), needsPurchase = false,
    )
}
