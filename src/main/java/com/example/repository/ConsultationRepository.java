package com.example.repository;

import com.example.entity.Consultation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

public interface ConsultationRepository extends JpaRepository<Consultation, Long> {

    Long countByAppointment_Id(Long appointmentId);

    Optional<Consultation> findByAppointment_Id(Long appointmentId);
}