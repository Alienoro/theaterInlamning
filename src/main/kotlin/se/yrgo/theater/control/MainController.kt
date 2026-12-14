package se.yrgo.theater.control

import org.springframework.stereotype.Controller
import org.springframework.ui.Model
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PostMapping
import se.yrgo.theater.beans.CheckAvailabilityBackingBean
import se.yrgo.theater.data.SeatRepository
import se.yrgo.theater.services.BookingService
import se.yrgo.theater.services.TheaterService

@Controller
class MainController(
    private val theaterService: TheaterService,
    private val bookingService: BookingService,
    private val seatRepository: SeatRepository
) {

    @GetMapping("/helloworld")
    fun helloWorld(): String {
        return "helloworld"
    }

    @GetMapping("/")
    fun homePage(model: Model): String {
        val bean = CheckAvailabilityBackingBean()
        model.addAttribute("bean", bean)
        return "seatBooking"
    }

    @PostMapping("/checkAvailability")
    fun checkAvailability(
        @ModelAttribute("bean") bean: CheckAvailabilityBackingBean,
        model: Model
    ): String {
        val selectedSeat = theaterService.find(bean.selectedSeatNum, bean.selectedSeatRow)

        if (selectedSeat == null) {
            bean.result = "Seat ${bean.selectedSeatRow}-${bean.selectedSeatNum} does not exist."
        } else {
            val isFree = bookingService.isSeatFree(selectedSeat)
            bean.result = if (isFree) {
                "$selectedSeat is available."
            } else {
                "Sorry, $selectedSeat is already booked."
            }
        }

        model.addAttribute("bean", bean)
        return "seatBooking"
    }

    @GetMapping("/bootstrap")
    fun createInitialData(model: Model): String {
        val seats = theaterService.getAllSeats()
        seatRepository.saveAll(seats)
        return homePage(model)
    }
}