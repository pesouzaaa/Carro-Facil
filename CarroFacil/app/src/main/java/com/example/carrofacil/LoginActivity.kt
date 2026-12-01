package com.example.carrofacil

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText

class LoginActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val email = findViewById<EditText>(R.id.etEmail)
        val senha = findViewById<EditText>(R.id.etSenha)
        val usuarios = UsuarioStore(this)
        usuarios.garantirAdmin()

        findViewById<Button>(R.id.btnCadastro).setOnClickListener {
            startActivity(Intent(this, CadastroActivity::class.java))
        }

        findViewById<Button>(R.id.btnEntrar).setOnClickListener {
            val emailDigitado = email.text.toString().trim()
            val senhaDigitada = senha.text.toString()

            if (!Patterns.EMAIL_ADDRESS.matcher(emailDigitado).matches()) {
                email.error = getString(R.string.invalid_email)
                email.requestFocus()
                return@setOnClickListener
            }
            if (senhaDigitada.isEmpty()) {
                senha.error = getString(R.string.password_required)
                senha.requestFocus()
                return@setOnClickListener
            }

            val nome = try {
                usuarios.autenticar(emailDigitado, senhaDigitada)
            } catch (e: Exception) {
                senha.error = getString(R.string.storage_error)
                return@setOnClickListener
            }

            if (nome == null) {
                senha.error = getString(R.string.login_error)
                senha.requestFocus()
                return@setOnClickListener
            }

            senha.text.clear()
            if (usuarios.ehAdmin(emailDigitado)) {
                startActivity(Intent(this, AdminActivity::class.java))
            } else {
                startActivity(Intent(this, PesquisaActivity::class.java).putExtra(PesquisaActivity.EXTRA_NOME, nome))
            }
        }
    }
}
