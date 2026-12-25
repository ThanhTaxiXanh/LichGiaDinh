package vn.lichgiadinh.calendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import vn.lichgiadinh.calendar.events.EventViewModel
import vn.lichgiadinh.calendar.weather.WeatherViewModel

class MainActivity : ComponentActivity() {
    private val model by viewModels<CalendarViewModel> {
        viewModelFactory {
            initializer {
                val app = this@MainActivity.application as CalendarApplication
                CalendarViewModel(
                    app.repository,
                    createSavedStateHandle(),
                    app.eventRepository
                )
            }
        }
    }
    private val eventModel by viewModels<EventViewModel> {
        viewModelFactory {
            initializer {
                val app = this@MainActivity.application as CalendarApplication
                EventViewModel(app.eventRepository)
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

    override fun onResume() {
        super.onResume()
        model.refresh()
        eventModel.refresh()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { CalendarApp(model, weatherModel, eventModel) }
    }
}
