package com.example

import android.content.Context
import android.content.Intent
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.model.ClockStyle
import com.example.core.model.HomeItemType
import com.example.core.model.ThemeMode
import com.example.data.local.AetherDatabase
import com.example.data.local.AppCustomizationEntity
import com.example.data.local.HomeItemEntity
import com.example.data.local.PreferencesRepository
import com.example.security.SecurityManager
import com.example.weather.WeatherRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AetherLauncherTest {

    private lateinit var context: Context
    private lateinit var database: AetherDatabase

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, AetherDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `pin security hashes and verifies without plaintext`() {
        val security = SecurityManager(context)
        security.clearPin()
        assertFalse(security.hasPinConfigured())

        security.savePin("2580", "Favorite planet?", "Neptune")
        assertTrue(security.hasPinConfigured())
        assertTrue(security.verifyPin("2580"))
        assertFalse(security.verifyPin("1234"))
        assertTrue(security.hasRecoveryCodeConfigured())
        assertTrue(security.verifyRecoveryAnswer("neptune"))
        assertFalse(security.verifyRecoveryAnswer("mars"))
    }

    @Test
    fun `room dao persists home layout dock and app customizations`() = runTest {
        val dao = database.aetherDao()
        val id = dao.insertHomeItem(
            HomeItemEntity(
                type = HomeItemType.APP.name,
                page = 0,
                gridX = 2,
                gridY = 3,
                packageName = "com.test.app",
                activityName = "com.test.app.MainActivity"
            )
        )
        assertTrue(id > 0)

        dao.upsertCustomization(
            AppCustomizationEntity(
                componentKey = "com.test.app/com.test.app.MainActivity",
                packageName = "com.test.app",
                customLabel = "Focus Notes",
                isHidden = true,
                launchCount = 5
            )
        )

        val homeItems = dao.getAllHomeItemsOnce()
        assertEquals(1, homeItems.size)
        assertEquals(2, homeItems.first().gridX)

        val custom = dao.getCustomization("com.test.app/com.test.app.MainActivity")
        assertNotNull(custom)
        assertEquals("Focus Notes", custom?.customLabel)
        assertTrue(custom?.isHidden == true)
        assertEquals(5, custom?.launchCount)
    }

    @Test
    fun `datastore persists launcher preferences`() = runTest {
        val repo = PreferencesRepository(context)
        repo.updateSettings {
            it.copy(
                themeMode = ThemeMode.LIGHT,
                gridColumns = 5,
                drawerColumns = 6,
                clockStyle = ClockStyle.GLASS,
                doubleTapToSleep = false
            )
        }
        val updated = repo.settingsFlow.first()
        assertEquals(ThemeMode.LIGHT, updated.themeMode)
        assertEquals(5, updated.gridColumns)
        assertEquals(6, updated.drawerColumns)
        assertEquals(ClockStyle.GLASS, updated.clockStyle)
        assertFalse(updated.doubleTapToSleep)
    }

    @Test
    fun `manifest declares home launcher category`() {
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            `package` = context.packageName
        }
        val resolved = context.packageManager.queryIntentActivities(homeIntent, 0)
        assertTrue(resolved.any { it.activityInfo.packageName == context.packageName })
    }

    @Test
    fun `weather condition codes map cleanly`() {
        assertEquals("Clear Sky", WeatherRepository.weatherConditionLabel(0))
        assertEquals("Rain", WeatherRepository.weatherConditionLabel(63))
        assertEquals("Thunderstorm", WeatherRepository.weatherConditionLabel(95))
    }
}
