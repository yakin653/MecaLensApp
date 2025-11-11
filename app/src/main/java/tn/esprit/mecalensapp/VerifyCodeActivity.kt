package tn.esprit.mecalensapp

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import tn.esprit.MecaLensApp2.R
import kotlin.random.Random

class VerifyCodeActivity : AppCompatActivity() {

    private lateinit var userEmail: String
    private var verificationCode = ""
    private var resendEnabled = false
    private lateinit var countDownTimer: CountDownTimer

    private lateinit var codeEditText: EditText
    private lateinit var newPasswordEditText: EditText
    private lateinit var resetButton: Button
    private lateinit var resendCodeText: TextView
    private lateinit var timerText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verify_code)

        // Récupérer les données
        userEmail = intent.getStringExtra("EMAIL") ?: ""
        verificationCode = intent.getStringExtra("CODE") ?: ""

        // Initialiser les vues
        initViews()
        startResendTimer()

        // Afficher le code pour le test (à enlever en production)
        Toast.makeText(this, "Code test: $verificationCode", Toast.LENGTH_LONG).show()
    }

    private fun initViews() {
        codeEditText = findViewById(R.id.codeEditText)
        newPasswordEditText = findViewById(R.id.newPasswordEditText)
        resetButton = findViewById(R.id.resetButton)
        resendCodeText = findViewById(R.id.resendCodeText)
        timerText = findViewById(R.id.timerText)

        resetButton.setOnClickListener {
            verifyAndResetPassword()
        }

        resendCodeText.setOnClickListener {
            if (resendEnabled) {
                resendVerificationCode()
            }
        }

        // Retour au login
        findViewById<TextView>(R.id.backToLoginText).setOnClickListener {
            finish()
        }
    }

    private fun verifyAndResetPassword() {
        val enteredCode = codeEditText.text.toString().trim()
        val newPassword = newPasswordEditText.text.toString().trim()

        when {
            enteredCode.isEmpty() -> {
                Toast.makeText(this, "Veuillez entrer le code", Toast.LENGTH_SHORT).show()
                codeEditText.requestFocus()
            }
            enteredCode != verificationCode -> {
                Toast.makeText(this, "Code incorrect", Toast.LENGTH_SHORT).show()
                codeEditText.error = "Code invalide"
            }
            newPassword.length < 6 -> {
                Toast.makeText(this, "Le mot de passe doit contenir au moins 6 caractères", Toast.LENGTH_SHORT).show()
                newPasswordEditText.requestFocus()
            }
            else -> {
                // Réinitialisation réussie
                Toast.makeText(this, "✅ Mot de passe réinitialisé avec succès!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun resendVerificationCode() {
        // Générer nouveau code
        verificationCode = String.format("%06d", Random.nextInt(0, 999999))

        // Simuler renvoi d'email
        Toast.makeText(this, "🔄 Nouveau code envoyé à $userEmail", Toast.LENGTH_LONG).show()
        println("🔑 NOUVEAU CODE: $verificationCode")

        // Redémarrer le timer
        startResendTimer()

        // Vider le champ code
        codeEditText.text.clear()
    }

    private fun startResendTimer() {
        resendEnabled = false
        resendCodeText.setTextColor(getColor(android.R.color.darker_gray))

        countDownTimer = object : CountDownTimer(60000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000
                timerText.text = "Renvoyer le code dans $seconds s"
            }

            override fun onFinish() {
                resendEnabled = true
                resendCodeText.setTextColor(getColor(android.R.color.holo_blue_light))
                timerText.text = "Vous n'avez pas reçu le code ?"
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer.cancel()
    }
}