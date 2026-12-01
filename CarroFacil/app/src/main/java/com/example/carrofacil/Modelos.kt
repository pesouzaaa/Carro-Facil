package com.example.carrofacil

import android.app.DatePickerDialog
import android.content.Context
import java.text.NumberFormat
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

private val FORMATO_DATA: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

fun LocalDate.paraTexto(): String = format(FORMATO_DATA)

fun Double.reais(): String = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(this)

/** Número de diárias: mesmo dia conta como 1 diária (RF05). */
fun diasDeLocacao(retirada: LocalDate, devolucao: LocalDate): Long =
    ChronoUnit.DAYS.between(retirada, devolucao).coerceAtLeast(1L)

private fun LocalDate.emMillis(): Long = atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

/** Abre o calendário nativo, respeitando limites mínimo e máximo. */
fun Context.selecionarData(
    atual: LocalDate?,
    minimo: LocalDate? = null,
    maximo: LocalDate? = null,
    aoEscolher: (LocalDate) -> Unit,
) {
    val base = atual ?: LocalDate.now()
    DatePickerDialog(
        this,
        { _, ano, mes, dia -> aoEscolher(LocalDate.of(ano, mes + 1, dia)) },
        base.year, base.monthValue - 1, base.dayOfMonth,
    ).apply {
        minimo?.let { datePicker.minDate = it.emMillis() }
        maximo?.let { datePicker.maxDate = it.emMillis() }
    }.show()
}

data class Veiculo(
    val id: Int,
    val modelo: String,
    val categoria: String,
    val diaria: Double,
    val localizacao: String,
    val placa: String,
)

/**
 * Reserva em memória. Não guarda CPF, telefone, data de nascimento nem dados de cartão:
 * esses são validados na tela, mas não persistidos (RNF01).
 */
data class Reserva(
    val codigo: String,
    val veiculo: Veiculo,
    val retirada: LocalDate,
    val devolucao: LocalDate,
    val localRetirada: String,
    val localDevolucao: String,
    val condutor: String,
    val cnhCategoria: String,
    val cnhValidade: LocalDate,
    val valorTotal: Double,
    val faturaNumero: String? = null,
)

object Catalogo {
    val veiculos = listOf(
        Veiculo(1, "Fiat Mobi", "Econômico", 89.90, "Unidade Centro", "EFM-1A23"),
        Veiculo(2, "Chevrolet Onix", "Econômico", 99.90, "Unidade Zona Sul", "EOX-2B45"),
        Veiculo(3, "Hyundai HB20", "Econômico", 109.90, "Unidade Aeroporto", "EHB-3C67"),
        Veiculo(4, "Hyundai Creta", "SUV", 239.90, "Unidade Centro", "SCR-4D89"),
        Veiculo(5, "Jeep Renegade", "SUV", 219.90, "Unidade Zona Sul", "SRN-5E01"),
        Veiculo(6, "Toyota Corolla Cross", "SUV", 259.90, "Unidade Aeroporto", "SCC-6F23"),
        Veiculo(7, "BMW X1", "Luxo", 489.90, "Unidade Centro", "LBX-7G45"),
        Veiculo(8, "Volvo XC60", "Luxo", 459.90, "Unidade Zona Sul", "LVX-8H67"),
        Veiculo(9, "Mercedes-Benz C200", "Luxo", 529.90, "Unidade Aeroporto", "LMC-9J89"),
    )
    val locais = listOf("Unidade Centro", "Unidade Zona Sul", "Unidade Aeroporto")

    fun porId(id: Int): Veiculo? = veiculos.firstOrNull { it.id == id }
}

object ReservaStore {
    /** Reservas confirmadas nesta sessão do app. */
    val confirmadas = mutableListOf<Reserva>()

    /** Reserva em andamento, entre a conferência e o pagamento. */
    var rascunho: Reserva? = null

    /** Cancela uma reserva confirmada (uso do administrador). */
    fun cancelar(codigo: String) {
        confirmadas.removeAll { it.codigo == codigo }
    }

    /** RN05: não pode haver sobreposição com reserva já confirmada. */
    fun disponivel(veiculo: Veiculo, retirada: LocalDate, devolucao: LocalDate): Boolean =
        confirmadas.none { it.veiculo.id == veiculo.id && retirada <= it.devolucao && devolucao >= it.retirada }
}

object Validacao {
    fun cpfValido(cpf: String): Boolean {
        if (cpf.length != 11 || cpf.toSet().size == 1) return false
        fun digito(tamanho: Int): Int {
            val soma = (0 until tamanho).sumOf { i -> (cpf[i] - '0') * (tamanho + 1 - i) }
            val resto = (soma * 10) % 11
            return if (resto == 10) 0 else resto
        }
        return digito(9) == cpf[9] - '0' && digito(10) == cpf[10] - '0'
    }
}
