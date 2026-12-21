package ru.alexender.waterwatch

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

data class Place(val name: String, val lat: Double, val lon: Double)

class MainActivity : Activity() {
    private val places = listOf(
        Place("Воронежское водохранилище", 51.72, 39.19),
        Place("Дон · район Семилук", 51.69, 39.03),
        Place("Река Воронеж · север города", 51.78, 39.22)
    )
    private var selected = 0
    private var weatherCall: Call<WeatherResponse>? = null
    private var riverCall: Call<RiverResponse>? = null
    private lateinit var placeText: TextView
    private lateinit var weatherText: TextView
    private lateinit var riverText: TextView
    private lateinit var authText: TextView
    private lateinit var analyticsText: TextView
    private lateinit var analyticsButton: Button
    private var auth: FirebaseAuth? = null
    private val waterApp get() = application as WaterWatchApp

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        selected = savedInstanceState?.getInt("selected") ?: 0
        placeText = findViewById(R.id.placeText)
        weatherText = findViewById(R.id.weatherText)
        riverText = findViewById(R.id.riverText)
        authText = findViewById(R.id.authText)
        analyticsText = findViewById(R.id.analyticsText)
        analyticsButton = findViewById(R.id.analyticsButton)

        if (FirebaseApp.getApps(this).isNotEmpty()) {
            auth = FirebaseAuth.getInstance()
        }

        findViewById<Button>(R.id.placeButton).setOnClickListener { choosePlace() }
        findViewById<Button>(R.id.refreshButton).setOnClickListener {
            loadWeather()
            waterApp.event("refresh")
        }
        findViewById<Button>(R.id.loginButton).setOnClickListener { showLogin() }
        findViewById<Button>(R.id.logoutButton).setOnClickListener {
            auth?.signOut()
            updateAccount()
        }
        analyticsButton.setOnClickListener {
            waterApp.setAnalytics(!waterApp.hasConsent())
            updateAnalytics()
        }
        findViewById<Button>(R.id.eventButton).setOnClickListener {
            if (waterApp.event("waterwatch_demo")) {
                toast("Событие передано SDK")
            } else {
                toast("Сначала подключите и включите AppMetrica")
            }
        }

        placeText.text = places[selected].name
        updateAccount()
        updateAnalytics()
        loadWeather()
    }

    private fun choosePlace() {
        AlertDialog.Builder(this)
            .setTitle("Точка наблюдения")
            .setItems(places.map { it.name }.toTypedArray()) { _, index ->
                selected = index
                placeText.text = places[index].name
                loadWeather()
            }
            .show()
    }

    private fun loadWeather() {
        weatherCall?.cancel()
        riverCall?.cancel()
        weatherText.text = "Загрузка…"
        riverText.text = "Загрузка…"
        val place = places[selected]

        weatherCall = Api.weather.current(place.lat, place.lon)
        weatherCall!!.enqueue(object : Callback<WeatherResponse> {
            override fun onResponse(call: Call<WeatherResponse>, response: Response<WeatherResponse>) {
                if (call.isCanceled || isDestroyed) return
                val current = response.body()?.current
                if (response.isSuccessful && current?.temperature != null) {
                    weatherText.text = "${current.temperature} °C, ${description(current.code)}\nВетер: ${current.wind ?: "—"} км/ч"
                } else {
                    weatherText.text = "Нет данных о погоде"
                }
            }

            override fun onFailure(call: Call<WeatherResponse>, t: Throwable) {
                if (!call.isCanceled && !isDestroyed) weatherText.text = "Ошибка сети"
            }
        })

        riverCall = Api.river.daily(place.lat, place.lon)
        riverCall!!.enqueue(object : Callback<RiverResponse> {
            override fun onResponse(call: Call<RiverResponse>, response: Response<RiverResponse>) {
                if (call.isCanceled || isDestroyed) return
                val flow = response.body()?.daily?.discharge?.firstOrNull()
                riverText.text = if (response.isSuccessful && flow != null) {
                    "$flow м³/с"
                } else {
                    "Нет данных для точки"
                }
            }

            override fun onFailure(call: Call<RiverResponse>, t: Throwable) {
                if (!call.isCanceled && !isDestroyed) riverText.text = "Ошибка сети"
            }
        })
    }

    private fun description(code: Int?) = when (code) {
        0 -> "Ясно"
        1, 2, 3 -> "Облачно"
        45, 48 -> "Туман"
        51, 53, 55, 56, 57 -> "Морось"
        61, 63, 65, 66, 67, 80, 81, 82 -> "Дождь"
        71, 73, 75, 77, 85, 86 -> "Снег"
        95, 96, 99 -> "Гроза"
        else -> "Нет описания"
    }

    private fun showLogin() {
        val firebase = auth
        if (firebase == null) {
            toast("Добавьте google-services.json")
            return
        }
        val fields = LinearLayout(this)
        fields.orientation = LinearLayout.VERTICAL
        val email = EditText(this)
        email.hint = "Email"
        email.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        val password = EditText(this)
        password.hint = "Пароль"
        password.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        fields.addView(email)
        fields.addView(password)

        AlertDialog.Builder(this)
            .setTitle("Firebase Authentication")
            .setView(fields)
            .setPositiveButton("Войти") { _, _ ->
                login(firebase, email.text.toString().trim(), password.text.toString(), false)
            }
            .setNegativeButton("Регистрация") { _, _ ->
                login(firebase, email.text.toString().trim(), password.text.toString(), true)
            }
            .setNeutralButton("Отмена", null)
            .show()
    }

    private fun login(firebase: FirebaseAuth, email: String, password: String, register: Boolean) {
        if (email.isBlank() || password.length < 6) {
            toast("Введите email и пароль от 6 символов")
            return
        }
        val task = if (register) {
            firebase.createUserWithEmailAndPassword(email, password)
        } else {
            firebase.signInWithEmailAndPassword(email, password)
        }
        authText.text = "Загрузка…"
        task.addOnCompleteListener(this) {
            updateAccount()
            if (it.isSuccessful) {
                waterApp.event(if (register) "register" else "login")
            } else {
                toast(it.exception?.localizedMessage ?: "Ошибка входа")
            }
        }
    }

    private fun updateAccount() {
        authText.text = if (auth == null) {
            "Добавьте app/google-services.json"
        } else {
            auth?.currentUser?.email ?: "Гостевой режим"
        }
    }

    private fun updateAnalytics() {
        val configured = BuildConfig.APPMETRICA_KEY.isNotBlank()
        analyticsButton.isEnabled = configured
        analyticsText.text = if (!configured) {
            "Укажите appmetrica.apiKey в local.properties"
        } else if (waterApp.hasConsent()) {
            "Аналитика включена"
        } else {
            "Аналитика выключена"
        }
        analyticsButton.text = if (waterApp.hasConsent()) "Выключить аналитику" else "Включить аналитику"
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("selected", selected)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        weatherCall?.cancel()
        riverCall?.cancel()
        super.onDestroy()
    }
}
