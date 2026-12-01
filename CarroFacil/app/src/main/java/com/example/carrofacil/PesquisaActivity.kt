package com.example.carrofacil

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import java.time.LocalDate

/** Tela 01 (Inicial): pesquisa de veículos por período, modelo e categoria (RF03, RF04). */
class PesquisaActivity : Activity() {
    companion object {
        const val EXTRA_NOME = "nome"
    }

    private var retirada: LocalDate? = null
    private var devolucao: LocalDate? = null
    private var categoria: String? = null
    private var nomeUsuario = ""

    private lateinit var etRetirada: EditText
    private lateinit var etDevolucao: EditText
    private lateinit var etModelo: EditText
    private lateinit var tvAviso: TextView
    private lateinit var llResultados: LinearLayout
    private val chips = linkedMapOf<String?, Button>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pesquisa)

        nomeUsuario = intent.getStringExtra(EXTRA_NOME).orEmpty()
        findViewById<TextView>(R.id.tvBoasVindas).text = getString(R.string.search_greeting, nomeUsuario)
        etRetirada = findViewById(R.id.etRetirada)
        etDevolucao = findViewById(R.id.etDevolucao)
        etModelo = findViewById(R.id.etModelo)
        tvAviso = findViewById(R.id.tvAviso)
        llResultados = findViewById(R.id.llResultados)

        etRetirada.setOnClickListener {
            selecionarData(retirada, minimo = LocalDate.now()) { data ->
                retirada = data
                etRetirada.setText(data.paraTexto())
            }
        }
        etDevolucao.setOnClickListener {
            selecionarData(devolucao, minimo = LocalDate.now()) { data ->
                devolucao = data
                etDevolucao.setText(data.paraTexto())
            }
        }

        chips[null] = findViewById(R.id.chipTodas)
        chips["Econômico"] = findViewById(R.id.chipEconomico)
        chips["SUV"] = findViewById(R.id.chipSuv)
        chips["Luxo"] = findViewById(R.id.chipLuxo)
        chips.forEach { (cat, botao) ->
            botao.setOnClickListener {
                selecionarCategoria(cat)
                if (retirada != null && devolucao != null) pesquisar()
            }
        }

        findViewById<Button>(R.id.btnPesquisar).setOnClickListener { pesquisar() }
        findViewById<Button>(R.id.btnSair).setOnClickListener { sair() }

        selecionarCategoria(null)
        tvAviso.text = getString(R.string.search_pick_period)
    }

    private fun selecionarCategoria(nova: String?) {
        categoria = nova
        chips.forEach { (cat, botao) ->
            val ativo = cat == nova
            botao.setBackgroundResource(if (ativo) R.drawable.bg_chip_on else R.drawable.bg_chip_off)
            botao.setTextColor(getColor(if (ativo) R.color.white else R.color.ink))
        }
    }

    private fun pesquisar() {
        llResultados.removeAllViews()
        val ret = retirada
        val dev = devolucao
        if (ret == null || dev == null) {
            tvAviso.text = getString(R.string.search_pick_period)
            return
        }
        if (ret.isBefore(LocalDate.now())) {
            tvAviso.text = getString(R.string.error_past_date)
            return
        }
        if (dev.isBefore(ret)) {
            tvAviso.text = getString(R.string.error_period)
            return
        }

        val termo = etModelo.text.toString().trim().lowercase()
        val encontrados = Catalogo.veiculos.filter { v ->
            (categoria == null || v.categoria == categoria) &&
                (termo.isEmpty() || v.modelo.lowercase().contains(termo)) &&
                ReservaStore.disponivel(v, ret, dev)
        }

        if (encontrados.isEmpty()) {
            tvAviso.text = getString(R.string.search_empty)
            return
        }
        tvAviso.text = getString(R.string.search_results_count, encontrados.size)
        encontrados.forEach { llResultados.addView(cardVeiculo(it, ret, dev)) }
    }

    private fun cardVeiculo(veiculo: Veiculo, ret: LocalDate, dev: LocalDate): LinearLayout {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(R.drawable.bg_card)
            setPadding(dp(16), dp(16), dp(16), dp(16))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(16) }
        }
        card.addView(ImageView(this).apply {
            setImageResource(R.drawable.ic_car)
            scaleType = ImageView.ScaleType.FIT_CENTER
            contentDescription = getString(R.string.car_image_description, veiculo.modelo)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(120))
        })
        card.addView(texto(veiculo.modelo, 18f, R.color.ink, negrito = true, topoDp = 12))
        card.addView(texto("${veiculo.categoria} · ${veiculo.localizacao} · ${veiculo.placa}", 14f, R.color.muted))
        card.addView(texto(getString(R.string.daily_price, veiculo.diaria.reais()), 20f, R.color.blue, negrito = true, topoDp = 8))
        card.addView(Button(this).apply {
            text = getString(R.string.btn_alugar)
            setTextColor(getColor(R.color.white))
            setBackgroundResource(R.drawable.bg_button)
            isAllCaps = false
            textSize = 16f
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54)).apply {
                topMargin = dp(12)
            }
            setOnClickListener { alugar(veiculo, ret, dev) }
        })
        return card
    }

    private fun alugar(veiculo: Veiculo, ret: LocalDate, dev: LocalDate) {
        startActivity(
            Intent(this, ConferirAluguelActivity::class.java)
                .putExtra(ConferirAluguelActivity.EXTRA_VEICULO_ID, veiculo.id)
                .putExtra(ConferirAluguelActivity.EXTRA_RETIRADA, ret.toEpochDay())
                .putExtra(ConferirAluguelActivity.EXTRA_DEVOLUCAO, dev.toEpochDay())
                .putExtra(ConferirAluguelActivity.EXTRA_NOME, nomeUsuario)
        )
    }

    private fun sair() {
        ReservaStore.rascunho = null
        startActivity(
            Intent(this, LoginActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
    }

    private fun dp(valor: Int): Int = (valor * resources.displayMetrics.density).toInt()

    private fun texto(
        conteudo: String,
        tamanho: Float,
        cor: Int,
        negrito: Boolean = false,
        topoDp: Int = 0,
    ): TextView {
        val corResolvida = getColor(cor)
        return TextView(this).apply {
            text = conteudo
            textSize = tamanho
            setTextColor(corResolvida)
            if (negrito) typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(topoDp) }
        }
    }
}
