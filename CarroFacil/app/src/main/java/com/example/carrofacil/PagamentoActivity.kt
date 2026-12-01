package com.example.carrofacil

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import java.time.YearMonth

/**
 * Pagamento (RF06) e confirmação (RN01, RN07).
 * O gateway é simulado: cartão com final 0000 é recusado; Pix é sempre aprovado.
 * Os dados do cartão nunca são guardados (RNF01).
 */
class PagamentoActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private var reserva: Reserva? = null

    private lateinit var tvResumo: TextView
    private lateinit var tvTotal: TextView
    private lateinit var rgMetodo: RadioGroup
    private lateinit var rbPix: RadioButton
    private lateinit var tvPixInfo: TextView
    private lateinit var layoutCartao: View
    private lateinit var etTitular: EditText
    private lateinit var etNumeroCartao: EditText
    private lateinit var etValidade: EditText
    private lateinit var etCvv: EditText
    private lateinit var tvAviso: TextView
    private lateinit var progress: ProgressBar
    private lateinit var btnPagar: Button
    private lateinit var layoutPagamento: View
    private lateinit var layoutSucesso: View
    private lateinit var tvCodigo: TextView
    private lateinit var tvFatura: TextView
    private lateinit var tvResumoFinal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pagamento)

        val atual = ReservaStore.rascunho
        if (atual == null) {
            finish()
            return
        }
        reserva = atual

        tvResumo = findViewById(R.id.tvResumo)
        tvTotal = findViewById(R.id.tvTotal)
        rgMetodo = findViewById(R.id.rgMetodo)
        rbPix = findViewById(R.id.rbPix)
        tvPixInfo = findViewById(R.id.tvPixInfo)
        layoutCartao = findViewById(R.id.layoutCartao)
        etTitular = findViewById(R.id.etTitular)
        etNumeroCartao = findViewById(R.id.etNumeroCartao)
        etValidade = findViewById(R.id.etValidade)
        etCvv = findViewById(R.id.etCvv)
        tvAviso = findViewById(R.id.tvAviso)
        progress = findViewById(R.id.progress)
        btnPagar = findViewById(R.id.btnPagar)
        layoutPagamento = findViewById(R.id.layoutPagamento)
        layoutSucesso = findViewById(R.id.layoutSucesso)
        tvCodigo = findViewById(R.id.tvCodigo)
        tvFatura = findViewById(R.id.tvFatura)
        tvResumoFinal = findViewById(R.id.tvResumoFinal)

        tvResumo.text = resumoDaReserva(atual)
        tvTotal.text = atual.valorTotal.reais()
        setCarregando(false)

        rgMetodo.setOnCheckedChangeListener { _, _ -> atualizarCampos() }
        atualizarCampos()

        btnPagar.setOnClickListener { pagar() }
        findViewById<Button>(R.id.btnCancelar).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnConcluir).setOnClickListener { voltarParaPesquisa() }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun resumoDaReserva(r: Reserva): String =
        "${r.veiculo.modelo}\n" +
            getString(R.string.summary_period, r.retirada.paraTexto(), r.devolucao.paraTexto()) + "\n" +
            getString(R.string.summary_places, r.localRetirada, r.localDevolucao)

    private fun atualizarCampos() {
        val pix = rbPix.isChecked
        layoutCartao.visibility = if (pix) View.GONE else View.VISIBLE
        tvPixInfo.visibility = if (pix) View.VISIBLE else View.GONE
    }

    private fun pagar() {
        val r = reserva ?: return
        tvAviso.text = ""

        // RN05: revalida a disponibilidade antes de cobrar.
        if (!ReservaStore.disponivel(r.veiculo, r.retirada, r.devolucao)) {
            tvAviso.text = getString(R.string.error_unavailable)
            return
        }
        val pix = rbPix.isChecked
        if (!pix && !cartaoPreenchidoCorretamente()) {
            tvAviso.text = getString(R.string.invalid_card)
            return
        }

        val aprovado = pix || !numeroCartao().endsWith("0000")
        setCarregando(true)
        handler.postDelayed({ concluirTransacao(aprovado) }, 1500L)
    }

    private fun concluirTransacao(aprovado: Boolean) {
        val r = reserva ?: return
        setCarregando(false)

        if (!aprovado) {
            // RN01: sem aprovação, a reserva não é confirmada e o veículo continua livre.
            tvAviso.text = getString(R.string.payment_declined)
            return
        }
        if (!ReservaStore.disponivel(r.veiculo, r.retirada, r.devolucao)) {
            tvAviso.text = getString(R.string.error_unavailable)
            return
        }

        // RN07: fatura emitida após a aprovação.
        val confirmada = r.copy(faturaNumero = "FAT-" + (100000..999999).random())
        ReservaStore.confirmadas.add(confirmada)
        ReservaStore.rascunho = null
        reserva = confirmada
        mostrarConfirmacao(confirmada)
    }

    private fun mostrarConfirmacao(r: Reserva) {
        etTitular.text.clear()
        etNumeroCartao.text.clear()
        etValidade.text.clear()
        etCvv.text.clear()

        layoutPagamento.visibility = View.GONE
        layoutSucesso.visibility = View.VISIBLE
        tvCodigo.text = getString(R.string.label_codigo, r.codigo)
        tvFatura.text = getString(R.string.label_fatura, r.faturaNumero.orEmpty())
        tvResumoFinal.text = resumoDaReserva(r)
    }

    private fun setCarregando(ativo: Boolean) {
        progress.visibility = if (ativo) View.VISIBLE else View.GONE
        btnPagar.isEnabled = !ativo
        val total = reserva?.valorTotal ?: 0.0
        btnPagar.text = if (ativo) getString(R.string.processing) else getString(R.string.btn_pagar, total.reais())
    }

    private fun numeroCartao(): String = etNumeroCartao.text.toString().filter { it.isDigit() }

    private fun cartaoPreenchidoCorretamente(): Boolean {
        val numero = numeroCartao()
        val validade = etValidade.text.toString().filter { it.isDigit() }
        val cvv = etCvv.text.toString()
        if (etTitular.text.toString().trim().length < 3) return false
        if (numero.length !in 13..19) return false
        if (validade.length != 4) return false
        val mes = validade.substring(0, 2).toInt()
        val ano = 2000 + validade.substring(2).toInt()
        if (mes !in 1..12) return false
        if (YearMonth.of(ano, mes).isBefore(YearMonth.now())) return false
        return cvv.length in 3..4 && cvv.all { it.isDigit() }
    }

    private fun voltarParaPesquisa() {
        val nome = reserva?.condutor.orEmpty()
        startActivity(
            Intent(this, PesquisaActivity::class.java)
                .putExtra(PesquisaActivity.EXTRA_NOME, nome)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        )
    }
}
