package com.carista.repository;

import com.carista.model.Reservation;
import com.carista.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserOrderByCreatedAtDesc(User user);
    List<Reservation> findAllByOrderByCreatedAtDesc();
    void deleteByUser(User user);
}
