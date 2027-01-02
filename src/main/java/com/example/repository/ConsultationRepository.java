package com.example.repository;

import com.example.entity.Appointment;
import com.example.entity.Consultation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

public interface ConsultationRepository extends JpaRepository<Consultation, Long> {

    Long countByAppointment_Id(Long appointmentId);

    Optional<Consultation> findByAppointment_Id(Long appointmentId);


    //patient wise
    List<Consultation> findByAppointment_Patients_IdOrderByConsultationDateDescIdDesc(Long patientId);


    //doctor wise
    List<Consultation> findByAppointment_Doctor_IdOrderByConsultationDateDescIdDesc(Long doctorId);

    //clinic wise
    List<Consultation> findByAppointment_Clinics_IdOrderByConsultationDateDescIdDesc(Long clinicId);

}