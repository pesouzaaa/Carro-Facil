package com.example.carrofacil

import android.app.Activity
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.Toast

class CadastroActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cadastro)

        val nome = findViewById<EditText>(R.id.etNome)
        val cpf = findViewById<EditText>(R.id.etCpf)
        val telefone = findViewById<EditText>(R.id.etTelefone)
        val email = findViewById<EditText>(R.id.etEmail)
        val senha = findViewById<EditText>(R.id.etSenha)
        val confirmar = findViewById<EditText>(R.id.etConfirmarSenha)
        val usuarios = UsuarioStore(this)

        findViewById<Button>(R.id.btnVoltar).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnCriarConta).setOnClickListener {
            val nomeDigitado = nome.text.toString().trim()
            val cpfDigitado = cpf.text.toString().filter { it in '0'..'9' }
            val telefoneDigitado = telefone.text.toString().filter { it in '0'..'9' }
            val emailDigitado = email.text.toString().trim()
            val senhaDigitada = senha.text.toString()

            when {
                nomeDigitado.split(Regex("\\s+")).size < 2 -> erro(nome, R.string.required_name)
                !Validacao.cpfValido(cpfDigitado) -> erro(cpf, R.string.invalid_cpf)
                telefoneDigitado.length !in 10..11 -> erro(telefone, R.string.invalid_phone)
                !Patterns.EMAIL_ADDRESS.matcher(emailDigitado).matches() -> erro(email, R.string.invalid_email)
                senhaDigitada.length < 8 -> erro(senha, R.string.invalid_password)
                senhaDigitada != confirmar.text.toString() -> erro(confirmar, R.string.password_mismatch)
                usuarios.existe(emailDigitado) -> erro(email, R.string.duplicate_email)
                else -> {
                    try {
                        usuarios.cadastrar(nomeDigitado, emailDigitado, senhaDigitada)
                        Toast.makeText(this, R.string.register_success, Toast.LENGTH_SHORT).show()
                        finish()
                    } catch (e: Exception) {
                        Toast.makeText(this, R.string.storage_error, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun erro(campo: EditText, mensagem: Int) {
        campo.error = getString(mensagem)
        campo.requestFocus()
    }
}
