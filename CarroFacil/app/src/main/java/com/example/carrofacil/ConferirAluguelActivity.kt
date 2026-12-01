package com.example.carrofacil

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import java.time.LocalDate
import java.time.Period

/** Conferência do aluguel e dados do condutor, antes do pagamento (RF05, RN06). */
class ConferirAluguelActivity : Activity() {
    companion object {
        const val EXTRA_VEICULO_ID = "veiculo_id"
        const val EXTRA_RETIRADA = "retirada"
        const val EXTRA_DEVOLUCAO = "devolucao"
        const val EXTRA_NOME = "nome"
    }

    private lateinit var veiculo: Veiculo
    private lateinit var retirada: LocalDate
    private lateinit var devolucao: LocalDate
    private var nascimento: LocalDate? = null
    private var validadeCnh: LocalDate? = null

    private lateinit var etNome: EditText
    private lateinit var etCpf: EditText
    private lateinit var etNascimento: EditText
    private lateinit var etTelefone: EditText
    private lateinit var etCnhNumero: EditText
    private lateinit var etValidadeCnh: EditText
    private lateinit var spLocalRetirada: Spinner
    private lateinit var spLocalDevolucao: Spinner
    private lateinit var spCategoriaCnh: Spinner
    private lateinit var tvAviso: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_conferir)

        val encontrado = Catalogo.porId(intent.getIntExtra(EXTRA_VEICULO_ID, -1))
        if (encontrado == null) {
            finish()
            return
        }
        veiculo = encontrado
        retirada = LocalDate.ofEpochDay(intent.getLongExtra(EXTRA_RETIRADA, 0L))
        devolucao = LocalDate.ofEpochDay(intent.getLongExtra(EXTRA_DEVOLUCAO, 0L))

        etNome = findViewById(R.id.etNome)
        etCpf = findViewById(R.id.etCpf)
        etNascimento = findViewById(R.id.etNascimento)
        etTelefone = findViewById(R.id.etTelefone)
        etCnhNumero = findViewById(R.id.etCnhNumero)
        etValidadeCnh = findViewById(R.id.etValidadeCnh)
        spLocalRetirada = findViewById(R.id.spLocalRetirada)
        spLocalDevolucao = findViewById(R.id.spLocalDevolucao)
        spCategoriaCnh = findViewById(R.id.spCategoriaCnh)
        tvAviso = findViewById(R.id.tvAviso)

        etNome.setText(intent.getStringExtra(EXTRA_NOME).orEmpty())
        spLocalRetirada.adapter = adaptador(Catalogo.locais)
        spLocalDevolucao.adapter = adaptador(Catalogo.locais)
        spCategoriaCnh.adapter = adaptador(listOf("A", "B", "AB", "C", "D", "E"))
        spCategoriaCnh.setSelection(1)

        val dias = diasDeLocacao(retirada, devolucao)
        findViewById<TextView>(R.id.tvResumoVeiculo).text = "${veiculo.modelo} · ${veiculo.categoria}"
        findViewById<TextView>(R.id.tvResumoPeriodo).text =
            getString(R.string.summary_period, retirada.paraTexto(), devolucao.paraTexto())
        findViewById<TextView>(R.id.tvResumoDias).text = getString(R.string.days_count, dias.toInt())
        findViewById<TextView>(R.id.tvResumoTotal).text =
            getString(R.string.label_total_valor, (veiculo.diaria * dias).reais())

        etNascimento.setOnClickListener {
            selecionarData(nascimento, maximo = LocalDate.now()) { data ->
                nascimento = data
                etNascimento.setText(data.paraTexto())
            }
        }
        etValidadeCnh.setOnClickListener {
            selecionarData(validadeCnh, minimo = devolucao) { data ->
                validadeCnh = data
                etValidadeCnh.setText(data.paraTexto())
            }
        }

        findViewById<Button>(R.id.btnContinuar).setOnClickListener { continuar() }
        findViewById<Button>(R.id.btnVoltar).setOnClickListener { finish() }
    }

    private fun adaptador(itens: List<String>): ArrayAdapter<String> =
        ArrayAdapter(this, android.R.layout.simple_spinner_item, itens).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

    private fun continuar() {
        tvAviso.text = ""
        val nome = etNome.text.toString().trim()
        val cpf = etCpf.text.toString().filter { it.isDigit() }
        val telefone = etTelefone.text.toString().filter { it.isDigit() }
        val cnh = etCnhNumero.text.toString().filter { it.isDigit() }
        val idade = nascimento?.let { Period.between(it, LocalDate.now()).years } ?: -1
        val validade = validadeCnh

        when {
            nome.split(Regex("\\s+")).size < 2 -> {
                erro(etNome, getString(R.string.required_name))
            }
            !Validacao.cpfValido(cpf) -> {
                erro(etCpf, getString(R.string.invalid_cpf))
            }
            idade !in 18..120 -> {
                erro(etNascimento, getString(R.string.error_birth))
            }
            telefone.length !in 10..11 -> {
                erro(etTelefone, getString(R.string.invalid_phone))
            }
            cnh.length != 11 -> {
                erro(etCnhNumero, getString(R.string.error_cnh_number))
            }
            validade == null || validade.isBefore(devolucao) -> {
                erro(etValidadeCnh, getString(R.string.error_cnh_expired, devolucao.paraTexto()))
            }
            !ReservaStore.disponivel(veiculo, retirada, devolucao) -> {
                tvAviso.text = getString(R.string.error_unavailable)
            }
            else -> {
                // CPF, telefone e data de nascimento são validados aqui, mas não são guardados.
                ReservaStore.rascunho = Reserva(
                    codigo = "CF" + (100000..999999).random(),
                    veiculo = veiculo,
                    retirada = retirada,
                    devolucao = devolucao,
                    localRetirada = spLocalRetirada.selectedItem as String,
                    localDevolucao = spLocalDevolucao.selectedItem as String,
                    condutor = nome,
                    cnhCategoria = spCategoriaCnh.selectedItem as String,
                    cnhValidade = validade ?: devolucao,
                    valorTotal = veiculo.diaria * diasDeLocacao(retirada, devolucao),
                )
                startActivity(Intent(this, PagamentoActivity::class.java))
            }
        }
    }

    private fun erro(campo: EditText, mensagem: String) {
        campo.error = mensagem
        campo.requestFocus()
    }
}
