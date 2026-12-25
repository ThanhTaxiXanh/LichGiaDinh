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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import vn.lichgiadinh.calendar.events.EventViewModel
import vn.lichgiadinh.calendar.prayers.PrayerViewModel
import vn.lichgiadinh.calendar.settings.SettingsViewModel
import vn.lichgiadinh.calendar.weather.WeatherViewModel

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
                EventViewModel(app.eventRepository, app.reminderScheduler, app.appSettingsStore)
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
                )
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

    override fun onResume() {
        super.onResume()
        model.refresh()
        eventModel.refresh()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { CalendarApp(model, weatherModel, eventModel, settingsModel, prayerModel) }
        val app = application as CalendarApplication
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                app.reminderScheduler.rescheduleAll()
            } catch (_: Exception) {
                // Reminders will be restored again on boot or the next settings/event change.
            }
        }
    }
}
