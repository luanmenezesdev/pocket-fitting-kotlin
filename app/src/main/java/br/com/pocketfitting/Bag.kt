package br.com.pocketfitting

import java.text.NumberFormat
import java.util.Locale

internal data class Bag(
    val id: Int, val name: String, val cents: Int, val photo: Int,
    val scale: String, val ambient: Double = 1.5, val directional: Double = 1.2
) {
    val price: String get() = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(cents / 100.0)
}

internal val catalog = listOf(
    Bag(5, "Bolsa Vermelho Sangue", 14975, R.drawable.purse_5, "1 0.5 1.25"),
    Bag(6, "Bolsa Rosé com Corrente", 18725, R.drawable.purse_6, "10 4.5 12.5", 0.9, 0.9),
    Bag(7, "Mochila Caramelo", 15500, R.drawable.purse_7, "8 4 10", 0.9, 0.9),
    Bag(8, "Bolsa Preta com Detalhes Prateados", 12000, R.drawable.purse_8, "10 4 12.5", 3.5, 3.0),
    Bag(9, "Bolsa Retrô", 16850, R.drawable.purse_9, "10 4.5 8")
)
