package com.example.repository;

import com.example.entity.MedicalRecord;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MedicalRecordRepository
        extends JpaRepository<MedicalRecord, Long> {

    // Get all records in descending order
    List<MedicalRecord> findAllByOrderByRecordDateDescIdDesc();

    // Patient-wise medical records
    List<MedicalRecord> findByPatient_IdOrderByRecordDateDescIdDesc(Long patientId);

    // Consultation-wise medical records
    List<MedicalRecord> findByConsultation_IdOrderByRecordDateDescIdDesc(Long consultationId);

    // Doctor-wise medical records
    List<MedicalRecord> findByConsultation_Appointment_Doctor_IdOrderByRecordDateDescIdDesc(Long doctorId);

    // Clinic-wise medical records
    List<MedicalRecord>
    findByConsultation_Appointment_Clinics_IdOrderByRecordDateDescIdDesc(
            Long clinicId
    );

    // Record type filtering
    List<MedicalRecord>
    findByRecordTypeIgnoreCaseOrderByRecordDateDescIdDesc(
            String recordType
    );

    // Pagination
    Page<MedicalRecord>
    findAllByOrderByRecordDateDescIdDesc(
            Pageable pageable
    );

    // Date range filtering
    List<MedicalRecord>
    findByRecordDateBetweenOrderByRecordDateDescIdDesc(
            LocalDate startDate,
            LocalDate endDate
    );

    // Patient-wise pagination
    Page<MedicalRecord>
    findByPatient_IdOrderByRecordDateDescIdDesc(
            Long patientId,
            Pageable pageable
    );
}