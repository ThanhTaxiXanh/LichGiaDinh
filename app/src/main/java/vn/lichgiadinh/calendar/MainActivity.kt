package vn.lichgiadinh.calendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import vn.lichgiadinh.calendar.events.EventViewModel
import vn.lichgiadinh.calendar.prayers.PrayerViewModel
import vn.lichgiadinh.calendar.settings.SettingsViewModel
import vn.lichgiadinh.calendar.updates.UpdateNotifications
import vn.lichgiadinh.calendar.updates.UpdateScheduler
import vn.lichgiadinh.calendar.updates.UpdateViewModel
import vn.lichgiadinh.calendar.weather.WeatherViewModel
import vn.lichgiadinh.calendar.widget.ACTION_OPEN_DAY
import vn.lichgiadinh.calendar.widget.EXTRA_DAY_EPOCH

class MainActivity : ComponentActivity() {
    private val model by viewModels<CalendarViewModel> {
        viewModelFactory {
            initializer {
                val app = this@MainActivity.application as CalendarApplication
                CalendarViewModel(
                    app.repository,
                    createSavedStateHandle(),
                    app.eventRepository,
                    app.appSettingsStore
                )
            }
        }
    }
    private val eventModel by viewModels<EventViewModel> {
        viewModelFactory {
            initializer {
                val app = this@MainActivity.application as CalendarApplication
                EventViewModel(
                    app.eventRepository,
                    app.reminderScheduler,
                    app.appSettingsStore
                ) { app.widgetUpdater.refresh() }
            }
        }
    }
    private val settingsModel by viewModels<SettingsViewModel> {
        viewModelFactory {
            initializer {
                val app = this@MainActivity.application as CalendarApplication
                SettingsViewModel(
                    app.reminderSettingsStore,
                    app.reminderScheduler,
                    app.appSettingsStore,
                    app.birthProfileStore,
                    app.clock
                ) { app.widgetUpdater.refresh() }
            }
        }
    }
    private val weatherModel by viewModels<WeatherViewModel> {
        viewModelFactory {
            initializer {
                val app = this@MainActivity.application as CalendarApplication
                WeatherViewModel(app.weatherRepository, app.locationProvider)
            }
        }
    }
    private val prayerModel by viewModels<PrayerViewModel> {
        viewModelFactory {
            initializer {
                val app = this@MainActivity.application as CalendarApplication
                PrayerViewModel(app.prayerStore, app.clock)
            }
        }
    }
    private val updateModel by viewModels<UpdateViewModel> {
        viewModelFactory {
            initializer {
                val app = this@MainActivity.application as CalendarApplication
                UpdateViewModel(
                    app.updateRepository,
                    app.appSettingsStore,
                    app.updateInstaller,
                    { enabled -> UpdateScheduler.ensure(app, enabled) },
                    { release -> UpdateNotifications.notifyReady(app, release) }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        model.refresh()
        eventModel.refresh()
        updateModel.onAppForeground()
        val app = application as CalendarApplication
        lifecycleScope.launch(Dispatchers.IO) {
            runCatching { app.widgetUpdater.refresh() }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleWidgetIntent(intent)
        handleUpdateIntent(intent)
    }

    private fun handleWidgetIntent(intent: android.content.Intent?) {
        if (intent?.action != ACTION_OPEN_DAY) return
        val epoch = intent.getLongExtra(EXTRA_DAY_EPOCH, Long.MIN_VALUE)
        if (epoch == Long.MIN_VALUE) return
        runCatching { LocalDate.ofEpochDay(epoch) }.getOrNull()?.let(model::openExternal)
    }

    private fun handleUpdateIntent(intent: android.content.Intent?) {
        if (intent?.action == ACTION_INSTALL_UPDATE) {
            updateModel.installDownloaded()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { CalendarApp(model, weatherModel, eventModel, settingsModel, prayerModel, updateModel) }
        handleWidgetIntent(intent)
        handleUpdateIntent(intent)
        val app = application as CalendarApplication
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                app.reminderScheduler.rescheduleAll()
            } catch (_: Exception) {
                // Reminders will be restored again on boot or the next settings/event change.
            }
            runCatching { app.widgetUpdater.refresh() }
        }
    }

    companion object {
        const val ACTION_INSTALL_UPDATE = "vn.lichgiadinh.calendar.action.INSTALL_UPDATE"
    }
}
