package tn.esprit.mecalensapp

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import tn.esprit.MecaLensApp2.R
import kotlin.random.Random

class ForgotPasswordActivity : AppCompatActivity() {

    private var generatedCode = ""
    private var userEmail = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        val emailEditText = findViewById<EditText>(R.id.emailInput)
        val sendCodeButton = findViewById<Button>(R.id.sendButton)
        val backToLoginText = findViewById<TextView>(R.id.backToLoginText)

        sendCodeButton.setOnClickListener {
            val email = emailEditText.text.toString().trim()

            if (email.isNotEmpty() && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                userEmail = email
                generateAndSendCode(email)
            } else {
                Toast.makeText(this, "Veuillez entrer un email valide", Toast.LENGTH_SHORT).show()
            }
        }

        backToLoginText.setOnClickListener {
            finish()
        }
    }

    private fun generateAndSendCode(email: String) {
        // Générer un code à 6 chiffres
        generatedCode = String.format("%06d", Random.nextInt(0, 999999))

        // Simuler l'envoi d'email (à remplacer par ton API)
        Toast.makeText(this, "📧 Code envoyé à $email", Toast.LENGTH_LONG).show()

        // Afficher le code dans les logs pour le test
        println("🔑 CODE DE RÉINITIALISATION: $generatedCode")

        // Aller à l'écran de vérification
        val intent = Intent(this, VerifyCodeActivity::class.java)
        intent.putExtra("EMAIL", email)
        intent.putExtra("CODE", generatedCode)
        startActivity(intent)
    }
}