package com.enc.danCompute.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.enc.danCompute.Service.ReservationService;
import com.enc.danCompute.dto.InstanceCreationForm;

@Controller
public class CreationController {

    private final ReservationService reservationService;

    public CreationController(
            ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping("/create-instance") // contrary to the name, this actually creates a RESERVATION and not an
                                     // instance!
    public ResponseEntity<?> postCreateInstance(@RequestBody InstanceCreationForm form) {
        ResponseEntity<?> newReservation = reservationService.createReservation(form);
        return newReservation;
    }

}
