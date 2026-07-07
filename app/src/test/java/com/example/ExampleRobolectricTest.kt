package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ui.GeofenceAlertEvent
import com.example.ui.MainViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Familia", appName)
  }

  @Test
  fun `test geofence alert dismissed correctly`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = MainViewModel(app)
    
    assertNull(viewModel.currentGeofenceAlert.value)
    
    // Check that we can clear a toast or alert state
    viewModel.dismissGeofenceAlert()
    assertNull(viewModel.currentGeofenceAlert.value)
  }

  @Test
  fun `test main view model post toast message`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = MainViewModel(app)
    
    // Simulate posting a warning message
    viewModel.postToastMessage("Value")
    assertEquals("Value", viewModel.toastMessage.value)
  }

  @Test
  fun `test geofencing system safe zone triggers and status`() = runBlocking {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = MainViewModel(app)
    
    // Force wait for geofences to load from pre-population
    val currentGfs = viewModel.geofences.first { it.isNotEmpty() }
    org.junit.Assert.assertTrue(currentGfs.isNotEmpty())
    
    // Verify first signal locks state without false-positive alert
    viewModel.updateSimulatedChildLocation(37.7749, -122.4194) // Safe Home
    
    // Let's run pending tasks on the main dispatcher if any
    org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
    
    assertNull(viewModel.currentGeofenceAlert.value)
    
    // Move outside safe zone into unprotected neutral area
    viewModel.updateSimulatedChildLocation(37.7600, -122.4350)
    
    // Wait for the alert flow to emit the transition event
    val alert = viewModel.currentGeofenceAlert.first { it != null }
    
    assertNotNull(alert)
    assertEquals("Safe Home", alert?.geofenceName)
    assertEquals(false, alert?.isEntry) // Left safe zone!
    assertEquals(true, alert?.isSafeZone)
  }

  @Test
  fun `test multi device child profile switching and responsive states`() = runBlocking {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = MainViewModel(app)
    
    // Force wait for Room database emission on childProfiles flow
    val profiles = viewModel.childProfiles.first { it.isNotEmpty() }
    
    org.junit.Assert.assertTrue(profiles.size >= 4)
    assertEquals("Leonardo", profiles[0].name)
    assertEquals("Sofia", profiles[1].name)
    
    // Switch active child to ID 2 (Sofia)
    viewModel.selectChildProfile(2)
    
    // Force wait for Sofia to be selected
    val activeChild = viewModel.childProfile.first { it?.id == 2 }
    
    assertEquals(2, viewModel.selectedChildId.value)
    assertEquals("Sofia", activeChild?.name)
    org.junit.Assert.assertTrue(viewModel.toastMessage.value?.contains("Monitoring active device") == true)
  }
}
