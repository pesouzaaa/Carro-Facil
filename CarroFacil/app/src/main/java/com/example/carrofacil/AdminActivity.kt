package com.example.carrofacil

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/** Painel do administrador: mostra clientes e reservas, e permite remover ou cancelar. */
class AdminActivity : Activity() {
    private lateinit var usuarios: UsuarioStore
    private lateinit var llUsuarios: LinearLayout
    private lateinit var llReservas: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        usuarios = UsuarioStore(this)
        llUsuarios = findViewById(R.id.llUsuarios)
        llReservas = findViewById(R.id.llReservas)

        findViewById<Button>(R.id.btnAtualizar).setOnClickListener { atualizarTudo() }
        findViewById<Button>(R.id.btnSairAdmin).setOnClickListener { sair() }

        atualizarTudo()
    }

    private fun atualizarTudo() {
        mostrarClientes()
        mostrarReservas()
    }

    private fun mostrarClientes() {
        llUsuarios.removeAllViews()
        val clientes = usuarios.listarClientes()
        if (clientes.isEmpty()) {
            llUsuarios.addView(textoVazio(R.string.admin_no_users))
            return
        }
        clientes.forEach { cliente ->
            llUsuarios.addView(linha("${cliente.nome}\n${cliente.email}", R.string.admin_remove) {
                usuarios.remover(cliente.email)
                atualizarTudo()
            })
        }
    }

    private fun mostrarReservas() {
        llReservas.removeAllViews()
        val reservas = ReservaStore.confirmadas
        if (reservas.isEmpty()) {
            llReservas.addView(textoVazio(R.string.admin_no_reservations))
            return
        }
        reservas.forEach { r ->
            val descricao = "${r.codigo} · ${r.veiculo.modelo}\n" +
                "${r.retirada.paraTexto()} a ${r.devolucao.paraTexto()} · ${r.valorTotal.reais()}"
            llReservas.addView(linha(descricao, R.string.admin_cancel) {
                ReservaStore.cancelar(r.codigo)
                atualizarTudo()
            })
        }
    }

    /** Uma linha: texto à esquerda e botão à direita. */
    private fun linha(texto: String, rotuloBotao: Int, acao: () -> Unit): LinearLayout {
        val linha = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundResource(R.drawable.bg_card)
            setPadding(dp(16), dp(12), dp(12), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(10) }
        }
        linha.addView(TextView(this).apply {
            text = texto
            textSize = 14f
            setTextColor(getColor(R.color.ink))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        linha.addView(Button(this).apply {
            text = getString(rotuloBotao)
            isAllCaps = false
            setTextColor(getColor(R.color.white))
            setBackgroundResource(R.drawable.bg_button)
            setOnClickListener { acao() }
        })
        return linha
    }

    private fun textoVazio(mensagem: Int): TextView =
        TextView(this).apply {
            text = getString(mensagem)
            textSize = 14f
            setTextColor(getColor(R.color.muted))
        }

    private fun sair() {
        startActivity(
            Intent(this, LoginActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
    }

    private fun dp(valor: Int): Int = (valor * resources.displayMetrics.density).toInt()
}
