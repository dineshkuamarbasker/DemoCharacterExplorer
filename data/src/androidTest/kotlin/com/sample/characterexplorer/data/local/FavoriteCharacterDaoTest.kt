package com.sample.characterexplorer.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.sample.characterexplorer.data.mapper.toEntity
import com.sample.characterexplorer.domain.testing.TestCharacters
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FavoriteCharacterDaoTest {

    private lateinit var database: CharacterExplorerDatabase
    private lateinit var dao: FavoriteCharacterDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, CharacterExplorerDatabase::class.java).build()
        dao = database.favoriteCharacterDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun favorites_are_sorted_by_name_ignoring_case() = runTest {
        dao.upsert(TestCharacters.character(id = 1, name = "morty").toEntity())
        dao.upsert(TestCharacters.character(id = 2, name = "Beth").toEntity())
        dao.upsert(TestCharacters.character(id = 3, name = "Summer").toEntity())

        dao.observeAll().test {
            assertEquals(listOf("Beth", "morty", "Summer"), awaitItem().map { it.name })
        }
    }

    @Test
    fun exists_reflects_inserts_and_deletes() = runTest {
        dao.upsert(TestCharacters.character(id = 1).toEntity())
        assertTrue(dao.exists(1))

        dao.deleteById(1)
        assertFalse(dao.exists(1))
    }
}
