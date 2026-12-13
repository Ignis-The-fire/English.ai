package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.AlphabetCatalog
import com.example.model.HelperLanguage
import com.example.model.LessonTopic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read app name from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("English.ai", appName)
  }

  @Test
  fun `alphabet catalog has complete A to Z items`() {
    assertEquals(26, AlphabetCatalog.items.size)
    assertEquals('A', AlphabetCatalog.items.first().uppercase)
    assertEquals('Z', AlphabetCatalog.items.last().uppercase)
  }

  @Test
  fun `offline starter flashcards exist for every topic in default Uzbek`() {
    LessonTopic.entries.forEach { topic ->
      val cards = AlphabetCatalog.starterCardsForOffline(topic, HelperLanguage.UZBEK)
      assertEquals(5, cards.size)
      assertTrue(cards.all { it.word.isNotBlank() && it.translation.isNotBlank() })
    }
  }
}
