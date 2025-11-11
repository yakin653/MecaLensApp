package tn.esprit.mecalensapp

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import DataClass.RegisterRequest
import DataClass.RegisterResponse
import android.content.Context
import network.ApiServiceInstance
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import tn.esprit.MecaLensApp2.R

class RegisterActivity : AppCompatActivity() {

    private val apiService = ApiServiceInstance.api
    private val TAG = "RegisterActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        Log.d(TAG, "RegisterActivity créé")
        testConnection()

        val fullNameInput = findViewById<EditText>(R.id.fullNameInput)
        val emailInput = findViewById<EditText>(R.id.emailInput)
        val passwordInput = findViewById<EditText>(R.id.passwordInput)
        val confirmPasswordInput = findViewById<EditText>(R.id.confirmPasswordInput)
        val registerButton = findViewById<Button>(R.id.registerButton)
        val loginText = findViewById<TextView>(R.id.loginText)

        // ✅ TESTE LA CONNEXION AU DÉMARRAGE


        registerButton.setOnClickListener {
            Log.d(TAG, "Bouton d'inscription cliqué")

            val fullName = fullNameInput.text.toString().trim()
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()
            val confirmPassword = confirmPasswordInput.text.toString().trim()

            Log.d(TAG, "Données: fullName=$fullName, email=$email, password=${password.length} chars")

            if (validateInputs(fullName, email, password, confirmPassword)) {
                registerUser(fullName, email, password)
            }
        }

        loginText.setOnClickListener {
            Log.d(TAG, "Retour à la connexion")
            val intent = Intent(this, SplashActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun validateInputs(fullName: String, email: String, password: String, confirmPassword: String): Boolean {
        // ... ton code existant ...
        return true
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        Log.e(TAG, "Erreur validation: $message")
    }

    private fun registerUser(fullName: String, email: String, password: String) {
        Log.d(TAG, "🎯 Tentative d'inscription: $email")

        val registerButton = findViewById<Button>(R.id.registerButton)
        registerButton.text = "Création du compte..."
        registerButton.isEnabled = false

        val registerRequest = RegisterRequest(
            email = email,
            password = password,
            username = fullName
        )

        apiService.register(registerRequest).enqueue(object : Callback<RegisterResponse> {
            override fun onResponse(call: Call<RegisterResponse>, response: Response<RegisterResponse>) {
                Log.d(TAG, "📡 Réponse reçue: ${response.code()}")

                if (response.isSuccessful && response.body() != null) {
                    val registerResponse = response.body()!!

                    if (registerResponse.success) {
                        Log.d(TAG, "✅ Inscription réussie: ${registerResponse.message}")
                        saveUserLocally(email, fullName)
                        Toast.makeText(this@RegisterActivity, "Bienvenue $fullName !", Toast.LENGTH_SHORT).show()

                        val intent = Intent(this@RegisterActivity, SplashActivity::class.java)
                        intent.putExtra("EMAIL", email)
                        startActivity(intent)
                        finish()
                    } else {
                        // ✅ CORRECTION: Utilise message au lieu de error
                        val errorMsg = registerResponse.message ?: "Erreur d'inscription"
                        Log.e(TAG, "❌ Erreur inscription: $errorMsg")
                        Toast.makeText(this@RegisterActivity, errorMsg, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Log.e(TAG, "❌ Réponse échouée: ${response.code()} - ${response.message()}")
                    Toast.makeText(this@RegisterActivity, "Erreur serveur: ${response.code()}", Toast.LENGTH_SHORT).show()
                }

                registerButton.text = "Créer mon compte"
                registerButton.isEnabled = true
            }

            override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                Log.e(TAG, "❌ Échec de l'appel API: ${t.message}")
                Toast.makeText(this@RegisterActivity, "Erreur réseau: ${t.message}", Toast.LENGTH_SHORT).show()

                registerButton.text = "Créer mon compte"
                registerButton.isEnabled = true
            }
        })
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
    private fun testConnection() {
        Log.d(TAG, "🔌 Test connexion: http://10.0.2.2:3000/")

        // Assure-toi d'avoir cette méthode dans ApiService
        // @GET("auth/test-connection")
        // fun testConnection(): Call<Map<String, Any>>

        ApiServiceInstance.api.testConnection().enqueue(object : Callback<Map<String, Any>> {
            override fun onResponse(call: Call<Map<String, Any>>, response: Response<Map<String, Any>>) {
                Log.d(TAG, "✅ CONNEXION RÉUSSIE! Code: ${response.code()}")
                Toast.makeText(this@RegisterActivity, "✅ Backend connecté!", Toast.LENGTH_SHORT).show()
            }

            override fun onFailure(call: Call<Map<String, Any>>, t: Throwable) {
                Log.e(TAG, "❌ ÉCHEC: ${t.message}")
                Toast.makeText(this@RegisterActivity, "❌ Échec: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

}