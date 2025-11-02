package com.enc.danCompute.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.enc.danCompute.Model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;


@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByHost(String instanceIp);
    Optional<Reservation> findByPaymentId(String paymentId);
}
