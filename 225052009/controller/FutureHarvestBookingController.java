
package sarurasoko.controller;

import sarurasoko.entity.FutureHarvestBooking;
import sarurasoko.service.FutureHarvestBookingService;
import sarurasoko.repository.FutureHarvestBookingRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class FutureHarvestBookingController {

    private final FutureHarvestBookingService bookingService;
    private final FutureHarvestBookingRepository bookingRepository;

    public FutureHarvestBookingController(
            FutureHarvestBookingService bookingService,
            FutureHarvestBookingRepository bookingRepository) {

        this.bookingService = bookingService;
        this.bookingRepository = bookingRepository;
    }

    // BUYER: Submit a future harvest booking.
    @PostMapping("/buyer/product/{id}/future-booking")
    public String submitFutureBooking(
            @PathVariable Long id,
            @RequestParam BigDecimal requestedQuantity,
            @RequestParam String buyerUnit,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            bookingService.createBooking(
                    id,
                    requestedQuantity,
                    buyerUnit,
                    authentication.getName()
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your future harvest booking request has been submitted successfully!"
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/buyer/product/" + id;
    }

    // BUYER: View submitted future harvest bookings.
    @GetMapping("/buyer/my-future-bookings")
    public String buyerFutureBookings(
            Authentication authentication,
            Model model) {

        List<FutureHarvestBooking> bookings =
                bookingRepository.findByBuyer_EmailOrderByCreatedAtDesc(
                        authentication.getName());

        model.addAttribute("bookings", bookings);

        return "buyer/my-future-bookings";
    }

    // BUYER: View an individual booking.
    @GetMapping("/buyer/my-future-bookings/{id}")
    public String buyerFutureBookingDetails(
            @PathVariable Long id,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        FutureHarvestBooking booking =
                bookingRepository.findWithDetailsById(id).orElse(null);

        if (booking == null ||
                !booking.getBuyer().getEmail()
                        .equals(authentication.getName())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Booking not found or access denied."
            );

            return "redirect:/buyer/my-future-bookings";
        }

        model.addAttribute("booking", booking);

        boolean contactUnlocked =
                booking.getStatus() == FutureHarvestBooking.BookingStatus.ACCEPTED ||
                booking.getStatus() == FutureHarvestBooking.BookingStatus.FULFILLED;

        model.addAttribute("contactUnlocked", contactUnlocked);

        if (contactUnlocked) {

            model.addAttribute(
                    "otherPartyName",
                    booking.getProduce().getFarmer().getFullName()
            );

            model.addAttribute(
                    "otherPartyPhone",
                    booking.getProduce().getFarmer().getPhone()
            );
        }

        return "buyer/future-booking-details";
    }

    // FARMER: View incoming future harvest bookings.
    @GetMapping("/farmer/future-bookings")
    public String farmerFutureBookings(
            Authentication authentication,
            Model model) {

        List<FutureHarvestBooking> bookings =
                bookingRepository
                        .findByProduce_Farmer_EmailOrderByCreatedAtDesc(
                                authentication.getName());

        model.addAttribute("bookings", bookings);

        return "farmer/future-bookings";
    }

    // FARMER: View an individual booking.
    @GetMapping("/farmer/future-bookings/{id}")
    public String farmerFutureBookingDetails(
            @PathVariable Long id,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {

        FutureHarvestBooking booking =
                bookingRepository.findWithDetailsById(id).orElse(null);

        if (booking == null ||
                !booking.getProduce().getFarmer().getEmail()
                        .equals(authentication.getName())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Booking not found or access denied."
            );

            return "redirect:/farmer/future-bookings";
        }

        model.addAttribute("booking", booking);

        boolean contactUnlocked =
                booking.getStatus() == FutureHarvestBooking.BookingStatus.ACCEPTED ||
                booking.getStatus() == FutureHarvestBooking.BookingStatus.FULFILLED;

        model.addAttribute("contactUnlocked", contactUnlocked);

        if (contactUnlocked) {

            model.addAttribute(
                    "otherPartyName",
                    booking.getBuyer().getFullName()
            );

            model.addAttribute(
                    "otherPartyPhone",
                    booking.getBuyer().getPhone()
            );
        }

        return "farmer/future-booking-details";
    }

    // FARMER: Accept a future harvest booking.
    @PostMapping("/farmer/future-bookings/{id}/accept")
    public String acceptFutureBooking(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            bookingService.acceptBooking(id, authentication.getName());

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Future harvest booking accepted successfully!"
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/farmer/future-bookings";
    }

    // FARMER: Reject a future harvest booking.
    @PostMapping("/farmer/future-bookings/{id}/reject")
    public String rejectFutureBooking(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            bookingService.rejectBooking(id, authentication.getName());

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Future harvest booking rejected successfully!"
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/farmer/future-bookings";
    }

    // FARMER: Mark an accepted booking as fulfilled.
    @PostMapping("/farmer/future-bookings/{id}/fulfill")
    public String fulfillFutureBooking(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            bookingService.fulfillBooking(id, authentication.getName());

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Future harvest booking marked as fulfilled!"
            );

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    exception.getMessage()
            );
        }

        return "redirect:/farmer/future-bookings";
    }
}
