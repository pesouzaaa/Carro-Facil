package com.example.carrofacil

import android.content.Context
import android.util.Base64
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Cliente exibido no painel do administrador. */
data class Usuario(val email: String, val nome: String)

/**
 * Guarda contas no SharedPreferences, só para demonstração acadêmica.
 * A senha nunca é guardada: guarda-se um hash PBKDF2 com salt aleatório.
 */
class UsuarioStore(context: Context) {
    companion object {
        const val ADMIN_EMAIL = "admin@carrofacil.com"
        const val ADMIN_SENHA = "Admin1234"
        private const val ADMIN_NOME = "Administrador"
    }

    private val prefs = context.getSharedPreferences("carrofacil_usuarios", Context.MODE_PRIVATE)

    private fun chave(email: String) = email.trim().lowercase(Locale.ROOT)

    fun existe(email: String): Boolean = prefs.contains(chave(email))

    fun cadastrar(nome: String, email: String, senha: String) {
        check(!existe(email))
        gravar(nome, email, senha, "cliente")
    }

    /** Cria a conta de administrador na primeira vez que o app abre. */
    fun garantirAdmin() {
        if (!existe(ADMIN_EMAIL)) gravar(ADMIN_NOME, ADMIN_EMAIL, ADMIN_SENHA, "admin")
    }

    /** Devolve o nome se e-mail e senha conferem; senão, null. */
    fun autenticar(email: String, senha: String): String? {
        val registro = prefs.getString(chave(email), null) ?: return null
        val usuario = JSONObject(registro)
        val salt = Base64.decode(usuario.getString("salt"), Base64.NO_WRAP)
        val esperado = Base64.decode(usuario.getString("hash"), Base64.NO_WRAP)
        return if (MessageDigest.isEqual(esperado, hash(senha, salt))) usuario.getString("nome") else null
    }

    fun ehAdmin(email: String): Boolean {
        val registro = prefs.getString(chave(email), null) ?: return false
        return JSONObject(registro).optString("papel", "cliente") == "admin"
    }

    /** Todos os clientes (sem o administrador), em ordem alfabética. */
    fun listarClientes(): List<Usuario> =
        prefs.all.mapNotNull { (emailChave, valor) ->
            val json = JSONObject(valor as? String ?: return@mapNotNull null)
            if (json.optString("papel", "cliente") == "cliente") {
                Usuario(emailChave, json.getString("nome"))
            } else {
                null
            }
        }.sortedBy { it.nome }

    fun remover(email: String) {
        prefs.edit().remove(chave(email)).commit()
    }

    private fun gravar(nome: String, email: String, senha: String, papel: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val registro = JSONObject()
            .put("nome", nome)
            .put("papel", papel)
            .put("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
            .put("hash", Base64.encodeToString(hash(senha, salt), Base64.NO_WRAP))
        check(prefs.edit().putString(chave(email), registro.toString()).commit())
    }

    private fun hash(senha: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(senha.toCharArray(), salt, 210_000, 256)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
