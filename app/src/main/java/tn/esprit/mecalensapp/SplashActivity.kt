package tn.esprit.mecalensapp

import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import tn.esprit.MecaLensApp2.R
import network.ApiService
import DataClass.LoginRequest
import DataClass.LoginResponse
import android.content.Context
import android.content.Intent
import android.util.Log
import network.ApiServiceInstance

class SplashActivity : AppCompatActivity() {

    private var mediaPlayer: MediaPlayer? = null
    private val apiService = ApiServiceInstance.api
    private val TAG = "SplashActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val videoView = findViewById<VideoView>(R.id.videoView)
        val loginOverlay = findViewById<ScrollView>(R.id.loginOverlay)

        val emailInput = findViewById<EditText>(R.id.emailInput)
        val passwordInput = findViewById<EditText>(R.id.passwordInput)
        val loginButton = findViewById<Button>(R.id.loginButton)
        val registerText = findViewById<TextView>(R.id.registerText)
        val forgotPassword = findViewById<TextView>(R.id.forgotPassword)

        // Vérifier si un email est passé depuis RegisterActivity
        val emailFromRegister = intent.getStringExtra("EMAIL")
        if (!emailFromRegister.isNullOrEmpty()) {
            emailInput.setText(emailFromRegister)
        }

        // 🎬 Lecture vidéo
        val videoUri = Uri.parse("android.resource://${packageName}/${R.raw.intro}")
        videoView.setVideoURI(videoUri)
        videoView.start()

        mediaPlayer = MediaPlayer.create(this, R.raw.car_sound)
        mediaPlayer?.start()
        videoView.setOnCompletionListener { videoView.start() }

        // Afficher login après 5 secondes
        Handler(Looper.getMainLooper()).postDelayed({
            loginOverlay.visibility = ScrollView.VISIBLE
            loginOverlay.animate().alpha(1f).setDuration(1000).start()
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }, 5000)

        loginButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
            } else {
                loginUser(email, password)
            }
        }

        registerText.setOnClickListener {
            // 🔹 Ouvre l'activité d'inscription dédiée
            val intent = Intent(this@SplashActivity, RegisterActivity::class.java)
            startActivity(intent)
        }

        forgotPassword.setOnClickListener {
            val email = emailInput.text.toString().trim()
            if (email.isEmpty()) {
                // Si pas d'email, aller directement à l'écran mot de passe oublié
                val intent = Intent(this@SplashActivity, ForgotPasswordActivity::class.java)
                startActivity(intent)
            } else {
                // Si email déjà saisi, pré-remplir l'écran suivant
                val intent = Intent(this@SplashActivity, ForgotPasswordActivity::class.java)
                intent.putExtra("EMAIL", email)
                startActivity(intent)
            }
        }
    }

    private fun loginUser(email: String, password: String) {
        Log.d(TAG, "🔐 Connexion: $email")

        // Simulation de vérification
        Handler(Looper.getMainLooper()).postDelayed({
            // Vérifier si l'utilisateur existe localement
            val sharedPref = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
            val savedEmail = sharedPref.getString("user_email", "")

            if (savedEmail == email) {
                Toast.makeText(this, "Connexion réussie !", Toast.LENGTH_SHORT).show()
                // Rediriger vers MainActivity
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Nouveau compte créé avec succès !", Toast.LENGTH_SHORT).show()
                saveUserLocally(email, "Utilisateur")
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()
            }
        }, 1500)
    }

    private fun saveUserLocally(email: String, fullName: String) {
        val sharedPref = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            putString("user_email", email)
            putString("user_name", fullName)
            putBoolean("is_logged_in", true)
            apply()
        }
        Log.d(TAG, "💾 Utilisateur sauvegardé: $email")
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
    }
}