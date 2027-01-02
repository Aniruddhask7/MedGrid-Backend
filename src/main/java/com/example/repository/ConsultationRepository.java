package com.example.repository;


import com.example.entity.Consultation;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;


import java.time.LocalDate;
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


    //Pagination

    Page<Consultation> findAllByOrderByConsultationDateDescIdDesc(Pageable pageable);


    //date filtering

    List<Consultation> findByConsultationDateBetweenOrderByConsultationDateDescIdDesc(LocalDate startDate, LocalDate endDate);

}