package se.yrgo.theater.services

import org.springframework.stereotype.Service
import se.yrgo.theater.domain.Seat
import java.math.BigDecimal

@Service
class TheaterService {

    private val hiddenSeats = mutableListOf<Seat>()

    val seats: List<Seat>
        get() = hiddenSeats.toList()

    init {
        fun getPrice(row: Int, num: Int): BigDecimal {
            return when {
                row >= 14 -> BigDecimal(14.50)
                num <= 3 || num >= 34 -> BigDecimal(16.50)
                row == 1 -> BigDecimal(21)
                else -> BigDecimal(18)
            }
        }

        fun getDescription(row: Int, num: Int): String {
            return when {
                row == 15 -> "Back Row"
                row == 14 -> "Cheaper Seat"
                num <= 3 || num >= 34 -> "Restricted View"
                row <= 2 -> "Best View"
                else -> "Standard Seat"
            }
        }

        for (row in 1..15) {
            for (num in 1..36) {
                hiddenSeats.add(
                    Seat(
                        row = (row + 64).toChar(),
                        num = num,
                        price = getPrice(row, num),
                        description = getDescription(row, num)
                    )
                )
            }
        }
    }

    fun getAllSeats(): List<Seat> = seats

    fun find(num: Int, row: Char): Seat? {
        return seats.find { it.row == row && it.num == num }
    }
}