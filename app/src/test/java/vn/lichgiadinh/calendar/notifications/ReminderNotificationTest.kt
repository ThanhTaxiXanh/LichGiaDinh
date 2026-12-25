package vn.lichgiadinh.calendar.notifications

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ReminderNotificationTest {
    private val context get() = RuntimeEnvironment.getApplication()
    private val application get() = context as Application
    private val notificationManager get() =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    @Before
    fun setUp() {
        Shadows.shadowOf(application).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        notificationManager.cancelAll()
    }

    @Test
    fun deniedNotificationPermissionSkipsPostingWithoutCrashing() {
        assertFalse(hasNotificationPermission(context))
        assertFalse(ReminderNotifications.notify(context, 1001, "Nhắc sự kiện", "Hôm nay"))
        assertTrue(Shadows.shadowOf(notificationManager).allNotifications.isEmpty())
    }

    @Test
    fun grantedNotificationPermissionPostsNotificationToReminderChannel() {
        Shadows.shadowOf(application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertTrue(hasNotificationPermission(context))
        assertTrue(ReminderNotifications.notify(context, 1002, "Nhắc sự kiện", "Hôm nay"))
        val notifications = Shadows.shadowOf(notificationManager).allNotifications
        assertEquals(1, notifications.size)
        val extras = notifications.single().extras
        assertEquals("Nhắc sự kiện", extras.getString(Notification.EXTRA_TITLE))
        assertEquals("Hôm nay", extras.getString(Notification.EXTRA_TEXT))
    }
}
