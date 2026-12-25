package vn.lichgiadinh.engine

import java.time.LocalDate
import kotlin.math.floor
import kotlin.math.sin

/** Meeus, Astronomical Algorithms (2nd ed.), chapters 25 and 49. */
internal object Astronomy {
    private const val epoch = 2451550.09765
    private const val synodic = 29.530588853
    private const val offset = 7.0 / 24.0
    private const val unixNoon = 2440588L
    private fun sine(degrees: Double) = sin(Math.toRadians(degrees))

    // Approximate TT − UT in seconds, based on Espenak/Meeus piecewise polynomials.
    private fun deltaT(year: Double): Double {
        val u = year - 2000
        return when {
            year < 1900 -> 0.0
            year < 1920 -> (year - 1900).let { t ->
                -2.79 + t * (1.494119 + t * (-0.0598939 + t * (0.0061966 - 0.000197 * t)))
            }
            year < 1941 -> (year - 1920).let { t -> 21.20 + t * (0.84493 + t * (-0.076100 + 0.0020936 * t)) }
            year < 1961 -> (year - 1950).let { t -> 29.07 + t * (0.407 + t * (-1.0 / 233 + t / 2547)) }
            year < 1986 -> (year - 1975).let { t -> 45.45 + t * (1.067 + t * (-1.0 / 260 - t / 718)) }
            year < 2005 -> 63.86 + u * (0.3345 + u * (-0.060374 + u * (0.0017275 + u * (0.000651814 + u * 0.00002373599))))
            year < 2050 -> 62.92 + u * (0.32217 + 0.005589 * u)
            else -> -20 + 0.0032 * (year - 1820) * (year - 1820) - 0.5628 * (2150 - year)
        }
    }

    private fun newMoon(index: Int): LocalDate {
        val k = index.toDouble()
        val t = k / 1236.85
        val t2 = t * t
        val e = 1 - 0.002516 * t - 0.0000074 * t2
        val sun = 2.5534 + 29.10535670 * k - t2 * (0.0000014 + 0.00000011 * t)
        val moon = 201.5643 + 385.81693528 * k + t2 * (0.0107582 + t * (0.00001238 - 0.000000058 * t))
        val f = 160.7108 + 390.67050284 * k + t2 * (-0.0016118 + t * (-0.00000227 + 0.000000011 * t))
        val node = 124.7746 - 1.56375580 * k + t2 * (0.0020672 + 0.00000215 * t)
        val correction = -0.40720 * sine(moon) + 0.17241 * e * sine(sun) +
            0.01608 * sine(2 * moon) + 0.01039 * sine(2 * f) +
            0.00739 * e * sine(moon - sun) - 0.00514 * e * sine(moon + sun) +
            0.00208 * e * e * sine(2 * sun) - 0.00111 * sine(moon - 2 * f) -
            0.00057 * sine(moon + 2 * f) + 0.00056 * e * sine(2 * moon + sun) -
            0.00042 * sine(3 * moon) + 0.00042 * e * sine(sun + 2 * f) +
            0.00038 * e * sine(sun - 2 * f) - 0.00024 * e * sine(2 * moon - sun) -
            0.00017 * sine(node) - 0.00007 * sine(moon + 2 * sun) +
            0.00004 * (sine(2 * moon - 2 * f) + sine(3 * sun)) +
            0.00003 * (sine(moon + sun - 2 * f) + sine(2 * moon + 2 * f) -
                sine(moon + sun + 2 * f) + sine(moon - sun + 2 * f)) +
            0.00002 * (sine(moon - sun - 2 * f) - sine(3 * moon + sun) + sine(4 * moon))
        val planets = 0.000325 * sine(299.77 + 0.107408 * k - 0.009173 * t2) +
            0.000165 * sine(251.88 + 0.016321 * k) + 0.000164 * sine(251.83 + 26.651886 * k) +
            0.000126 * sine(349.42 + 36.412478 * k) + 0.000110 * sine(84.66 + 18.206239 * k) +
            0.000062 * sine(141.74 + 53.303771 * k) + 0.000060 * sine(207.14 + 2.453732 * k) +
            0.000056 * sine(154.84 + 7.306860 * k) + 0.000047 * sine(34.52 + 27.261239 * k) +
            0.000042 * sine(207.19 + 0.121824 * k) + 0.000040 * sine(291.34 + 1.844379 * k) +
            0.000037 * sine(161.72 + 24.198154 * k) + 0.000035 * sine(239.56 + 25.513099 * k) +
            0.000023 * sine(331.55 + 3.592518 * k)
        val jde = epoch + synodic * k + t2 * (0.0001337 + t * (-0.000000150 + t * 0.00000000073)) + correction + planets
        val local = jde - deltaT(2000 + 100 * t) / 86400 + offset
        return LocalDate.ofEpochDay(floor(local + 0.5).toLong() - unixNoon)
    }

    // Apparent solar longitude in 30-degree sectors at the start of a Vietnamese day.
    private fun sector(day: LocalDate) = floor(solarLongitude(day, 0) / 30).toInt()

    fun solarLongitude(day: LocalDate, minuteOfDay: Int): Double {
        val tt = day.toEpochDay() + unixNoon - 0.5 - offset + deltaT(day.year.toDouble()) / 86400 + minuteOfDay / 1440.0
        val t = (tt - 2451545.0) / 36525
        val mean = 280.46646 + t * (36000.76983 + 0.0003032 * t)
        val m = 357.52911 + t * (35999.05029 - 0.0001537 * t)
        val center = (1.914602 - t * (0.004817 + 0.000014 * t)) * sine(m) +
            (0.019993 - 0.000101 * t) * sine(2 * m) + 0.000289 * sine(3 * m)
        val longitude = mean + center - 0.00569 - 0.00478 * sine(125.04 - 1934.136 * t)
        return (longitude % 360 + 360) % 360
    }

    // Find the first new moon after the winter solstice in local calendar days.
    private fun monthEleven(year: Int): Int {
        val december = LocalDate.of(year, 12, 1).toEpochDay() + unixNoon
        val estimate = floor((december - epoch) / synodic).toInt()
        return (estimate..estimate + 3).first { sector(newMoon(it)) >= 9 } - 1
    }

    fun solsticeCycle(year: Int): List<LunarMonth> {
        val first = monthEleven(year)
        val last = monthEleven(year + 1)
        val starts = (first..last).map(::newMoon)
        val leapIndex = if (last - first == 13) {
            (1 until 13).first { sector(starts[it]) == sector(starts[it + 1]) }
        } else Int.MAX_VALUE
        return List(last - first) { i ->
            val number = 11 + i - (if (i >= leapIndex) 1 else 0)
            LunarMonth(
                year + (number - 1) / 12, (number - 1) % 12 + 1, i == leapIndex,
                starts[i], (starts[i + 1].toEpochDay() - starts[i].toEpochDay()).toInt()
            )
        }
    }
}
