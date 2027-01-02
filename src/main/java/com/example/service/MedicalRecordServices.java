package com.example.service;

import com.example.dto.MedicalRecordRequestDTO;
import com.example.dto.MedicalRecordResponseDTO;
import com.example.dto.MedicalRecordUpdateRequestDTO;
import com.example.entity.Consultation;
import com.example.entity.MedicalRecord;
import com.example.entity.Patients;
import com.example.exception.PatientNotFoundException;
import com.example.exception.MedicalRecordNotFoundException;
import com.example.mapper.MedicalRecordMapper;
import com.example.repository.ConsultationRepository;
import com.example.repository.MedicalRecordRepository;
import com.example.repository.PatientRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class MedicalRecordServices {

    private final MedicalRecordRepository medicalRecordRepository;

    private final PatientRepository patientRepository;

    private final ConsultationRepository consultationRepository;

    private final MedicalRecordMapper medicalRecordMapper;

    public MedicalRecordServices(
            MedicalRecordRepository medicalRecordRepository,
            PatientRepository patientRepository,
            ConsultationRepository consultationRepository,
            MedicalRecordMapper medicalRecordMapper) {

        this.medicalRecordRepository = medicalRecordRepository;
        this.patientRepository = patientRepository;
        this.consultationRepository = consultationRepository;
        this.medicalRecordMapper = medicalRecordMapper;
    }

    // 1. CREATE MEDICAL RECORD

    @Transactional
    public MedicalRecordResponseDTO createMedicalRecord(
            MedicalRecordRequestDTO request) {

        Patients patient = patientRepository
                .findById(request.getPatientId())
                .orElseThrow(() ->
                        new PatientNotFoundException(
                                "Patient not found: "
                                        + request.getPatientId()
                        )
                );

        Consultation consultation = consultationRepository
                .findById(request.getConsultationId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Consultation not found: "
                                        + request.getConsultationId()
                        )
                );

        // Validate patient-consultation relationship

        Long consultationPatientId = consultation
                .getAppointment()
                .getPatients()
                .getId();

        if (!patient.getId().equals(consultationPatientId)) {

            throw new java.lang.IllegalArgumentException(
                    "Consultation does not belong to this patient"
            );
        }

        MedicalRecord medicalRecord = new MedicalRecord();

        medicalRecord.setPatient(patient);
        medicalRecord.setConsultation(consultation);
        medicalRecord.setRecordType(request.getRecordType());
        medicalRecord.setDescription(request.getDescription());

        MedicalRecord savedRecord =
                medicalRecordRepository.save(medicalRecord);

        return medicalRecordMapper.toDTO(savedRecord);
    }


    // 2. GET ALL MEDICAL RECORDS

    @Transactional(readOnly = true)
    public List<MedicalRecordResponseDTO> getAllMedicalRecords() {

        return medicalRecordRepository
                .findAllByOrderByRecordDateDescIdDesc()
                .stream()
                .map(medicalRecordMapper::toDTO)
                .toList();
    }


    // 3. GET MEDICAL RECORD BY ID

    @Transactional(readOnly = true)
    public MedicalRecordResponseDTO getMedicalRecordById(Long id) {

        MedicalRecord medicalRecord = findMedicalRecord(id);

        return medicalRecordMapper.toDTO(medicalRecord);
    }


    // 4. UPDATE MEDICAL RECORD

    @Transactional
    public MedicalRecordResponseDTO updateMedicalRecord(
            Long id,
            MedicalRecordUpdateRequestDTO request) {

        MedicalRecord existingRecord = findMedicalRecord(id);

        existingRecord.setRecordType(request.getRecordType());

        existingRecord.setDescription(request.getDescription());

        MedicalRecord updatedRecord =
                medicalRecordRepository.save(existingRecord);

        return medicalRecordMapper.toDTO(updatedRecord);
    }


    // 5. DELETE MEDICAL RECORD
    // For local development and testing only

    @Transactional
    public void deleteMedicalRecord(Long id) {

        MedicalRecord medicalRecord = findMedicalRecord(id);

        medicalRecordRepository.delete(medicalRecord);
    }


    // 6. GET MEDICAL RECORDS BY PATIENT ID

    @Transactional(readOnly = true)
    public List<MedicalRecordResponseDTO> getMedicalRecordsByPatientId(
            Long patientId) {

        return medicalRecordRepository
                .findByPatient_IdOrderByRecordDateDescIdDesc(patientId)
                .stream()
                .map(medicalRecordMapper::toDTO)
                .toList();
    }


    // 7. GET MEDICAL RECORDS BY CONSULTATION ID

    @Transactional(readOnly = true)
    public List<MedicalRecordResponseDTO> getMedicalRecordsByConsultationId(
            Long consultationId) {

        return medicalRecordRepository
                .findByConsultation_IdOrderByRecordDateDescIdDesc(
                        consultationId
                )
                .stream()
                .map(medicalRecordMapper::toDTO)
                .toList();
    }


    // 8. GET MEDICAL RECORDS BY DOCTOR ID

    @Transactional(readOnly = true)
    public List<MedicalRecordResponseDTO> getMedicalRecordsByDoctorId(
            Long doctorId) {

        return medicalRecordRepository
                .findByConsultation_Appointment_Doctor_IdOrderByRecordDateDescIdDesc(
                        doctorId
                )
                .stream()
                .map(medicalRecordMapper::toDTO)
                .toList();
    }


    // 9. GET MEDICAL RECORDS BY CLINIC ID

    @Transactional(readOnly = true)
    public List<MedicalRecordResponseDTO> getMedicalRecordsByClinicId(
            Long clinicId) {

        return medicalRecordRepository
                .findByConsultation_Appointment_Clinics_IdOrderByRecordDateDescIdDesc(
                        clinicId
                )
                .stream()
                .map(medicalRecordMapper::toDTO)
                .toList();
    }


    // 10. GET MEDICAL RECORDS BY RECORD TYPE

    @Transactional(readOnly = true)
    public List<MedicalRecordResponseDTO> getMedicalRecordsByRecordType(
            String recordType) {

        return medicalRecordRepository
                .findByRecordTypeIgnoreCaseOrderByRecordDateDescIdDesc(
                        recordType
                )
                .stream()
                .map(medicalRecordMapper::toDTO)
                .toList();
    }


    // 11. GET ALL MEDICAL RECORDS WITH PAGINATION

    @Transactional(readOnly = true)
    public Page<MedicalRecordResponseDTO> getAllMedicalRecordsPagination(
            int page,
            int size) {

        validatePagination(page, size);

        Pageable pageable = PageRequest.of(page, size);

        return medicalRecordRepository
                .findAllByOrderByRecordDateDescIdDesc(pageable)
                .map(medicalRecordMapper::toDTO);
    }


    // 12. GET MEDICAL RECORDS BY DATE RANGE

    @Transactional(readOnly = true)
    public List<MedicalRecordResponseDTO> getMedicalRecordsByDateRange(
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate == null || endDate == null) {

            throw new java.lang.IllegalArgumentException(
                    "Start date and end date are required"
            );
        }

        if (startDate.isAfter(endDate)) {

            throw new java.lang.IllegalArgumentException(
                    "Start date cannot be after end date"
            );
        }

        return medicalRecordRepository
                .findByRecordDateBetweenOrderByRecordDateDescIdDesc(
                        startDate,
                        endDate
                )
                .stream()
                .map(medicalRecordMapper::toDTO)
                .toList();
    }


    // 13. PATIENT-WISE MEDICAL RECORD PAGINATION

    @Transactional(readOnly = true)
    public Page<MedicalRecordResponseDTO> getMedicalRecordsByPatientPagination(
            Long patientId,
            int page,
            int size) {

        validatePagination(page, size);

        Pageable pageable = PageRequest.of(page, size);

        return medicalRecordRepository
                .findByPatient_IdOrderByRecordDateDescIdDesc(
                        patientId,
                        pageable
                )
                .map(medicalRecordMapper::toDTO);
    }


    // COMMON HELPER METHOD: FIND MEDICAL RECORD

    private MedicalRecord findMedicalRecord(Long id) {

        return medicalRecordRepository
                .findById(id)
                .orElseThrow(() ->
                        new MedicalRecordNotFoundException(
                                "Medical record not found: " + id
                        )
                );
    }


    // COMMON HELPER METHOD: VALIDATE PAGINATION

    private void validatePagination(int page, int size) {

        if (page < 0 || size < 1 || size > 100) {

            throw new java.lang.IllegalArgumentException(
                    "Page must be non-negative and size must be between 1 and 100"
            );
        }
    }
}