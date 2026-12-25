package vn.lichgiadinh.calendar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import vn.lichgiadinh.calendar.weather.WeatherViewModel

class MainActivity : ComponentActivity() {
    private val model by viewModels<CalendarViewModel> {
        viewModelFactory {
            initializer {
                CalendarViewModel(
                    (this@MainActivity.application as CalendarApplication).repository,
                    createSavedStateHandle()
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

    override fun onResume() {
        super.onResume()
        model.refresh()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { CalendarApp(model, weatherModel) }
    }
}
