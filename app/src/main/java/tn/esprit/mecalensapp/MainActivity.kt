package tn.esprit.mecalensapp

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import network.ApiService
import DataClass.LoginRequest
import DataClass.LoginResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import tn.esprit.MecaLensApp2.R

class MainActivity : AppCompatActivity() {

    private var isRegisterMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val emailInput = findViewById<EditText>(R.id.emailInput)
        val passwordInput = findViewById<EditText>(R.id.passwordInput)
        val loginButton = findViewById<Button>(R.id.loginButton)
        val registerText = findViewById<TextView>(R.id.registerText)
        val forgotPassword = findViewById<TextView>(R.id.forgotPassword)

        // Retrofit setup
        val retrofit = Retrofit.Builder()
            .baseUrl( "http:/172.18.13.154:3000/") // ton back NestJS
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(ApiService::class.java)

        loginButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            if(email.isEmpty() || password.isEmpty()){
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if(isRegisterMode){
                // 🔹 Inscription (à connecter à ton endpoint NestJS /auth/register)
                Toast.makeText(this, "Inscription en cours...", Toast.LENGTH_SHORT).show()
                // Exemple:
                // val registerRequest = RegisterRequest(email, password)
                // api.register(registerRequest).enqueue(...)
            } else {
                // 🔹 Login avec Retrofit
                val request = LoginRequest(email, password)
                api.login(request).enqueue(object : Callback<LoginResponse> {
                    override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                        if(response.isSuccessful){
                            val token = response.body()?.token
                            if(token != null){
                                Toast.makeText(this@MainActivity, "Login réussi ! Token: $token", Toast.LENGTH_SHORT).show()
                                // 🔹 Ici tu peux lancer l'activité principale après login
                                // val intent = Intent(this@MainActivity, HomeActivity::class.java)
                                // startActivity(intent)
                            } else {
                                Toast.makeText(this@MainActivity, "Erreur: token manquant", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            Toast.makeText(this@MainActivity, "Login échoué: ${response.code()}", Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                        Toast.makeText(this@MainActivity, "Erreur réseau: ${t.message}", Toast.LENGTH_SHORT).show()
                    }
                })
            }
        }

        registerText.setOnClickListener {
            isRegisterMode = !isRegisterMode
            if(isRegisterMode){
                loginButton.text = "S'inscrire"
                registerText.text = "Déjà un compte ? Connectez-vous"
            } else {
                loginButton.text = "Se connecter"
                registerText.text = "Pas encore de compte ? Inscrivez-vous"
            }
        }

        forgotPassword.setOnClickListener {
            val email = emailInput.text.toString().trim()
            if(email.isEmpty()){
                Toast.makeText(this, "Entrez votre email pour réinitialiser le mot de passe", Toast.LENGTH_SHORT).show()
            } else {
                // 🔹 Appel API forgot password
                Toast.makeText(this, "Lien de réinitialisation envoyé à $email", Toast.LENGTH_SHORT).show()
                // Exemple:
                // api.forgotPassword(ForgotPasswordRequest(email)).enqueue(...)
            }
        }
    }
}
