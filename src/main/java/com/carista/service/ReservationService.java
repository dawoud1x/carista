package com.carista.service;

import com.carista.model.*;
import com.carista.repository.ReservationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class ReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    public Reservation rentCar(User user, Car car, LocalDate startDate, LocalDate endDate) {
        long days = ChronoUnit.DAYS.between(startDate, endDate);
        double totalPrice = days * car.getPricePerDay();

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setCar(car);
        reservation.setType(ReservationType.RENT);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setStartDate(startDate);
        reservation.setEndDate(endDate);
        reservation.setTotalPrice(totalPrice);

        return reservationRepository.save(reservation);
    }

    public Reservation purchaseCar(User user, Car car) {
        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setCar(car);
        reservation.setType(ReservationType.PURCHASE);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservation.setTotalPrice(car.getPurchasePrice());

        return reservationRepository.save(reservation);
    }

    public List<Reservation> getUserHistory(User user) {
        return reservationRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Reservation> findById(Long id) {
        return reservationRepository.findById(id);
    }

    public void updateStatus(Long id, ReservationStatus status) {
        reservationRepository.findById(id).ifPresent(r -> {
            r.setStatus(status);
            reservationRepository.save(r);
        });
    }
}
