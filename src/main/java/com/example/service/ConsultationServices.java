package com.example.service;

import com.example.dto.ConsultationRequestDTO;
import com.example.dto.ConsultationResponseDTO;
import com.example.dto.ConsultationUpdateRequestDTO;
import com.example.entity.Appointment;
import com.example.entity.Consultation;
import com.example.exception.AppointmentNotFoundException;
import com.example.exception.ConsultationAlreadyExistsException;
import com.example.exception.InvalidAppointmentStatusException;
import com.example.mapper.ConsultationMapper;
import com.example.repository.AppointmentRepository;
import com.example.repository.ConsultationRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.List;

@Service
public class ConsultationServices {

    private final ConsultationRepository consultationRepository;
    private final AppointmentRepository appointmentRepository;
    private final ConsultationMapper consultationMapper;

    public ConsultationServices(
            ConsultationRepository consultationRepository,
            AppointmentRepository appointmentRepository,
            ConsultationMapper consultationMapper) {

        this.consultationRepository = consultationRepository;
        this.appointmentRepository = appointmentRepository;
        this.consultationMapper = consultationMapper;
    }

    // 1. Create consultation
    @Transactional
    public ConsultationResponseDTO createConsultation(
            ConsultationRequestDTO request) {

        Long appointmentId = request.getAppointmentId();

        // 1. Fetch appointment with pessimistic write lock
        Appointment appointment = appointmentRepository
                .findAppointmentByIdForUpdate(appointmentId)
                .orElseThrow(() -> new AppointmentNotFoundException(
                        "Appointment not found: " + appointmentId
                ));

        // 2. Validate appointment status
        if (appointment.getStatus() != Appointment.AppointmentStatus.COMPLETED) {
            throw new InvalidAppointmentStatusException("Consultation requires a completed appointment");
        }

        // 3. Prevent duplicate consultation
        if (consultationRepository.countByAppointment_Id(appointmentId) > 0) {
            throw new ConsultationAlreadyExistsException("Consultation already exists for this appointment");
        }

        // 4. Create consultation entity
        Consultation consultation = new Consultation();

        consultation.setAppointment(appointment);
        consultation.setDiagnosis(request.getDiagnosis());
        consultation.setSymptoms(request.getSymptoms());
        consultation.setNotes(request.getNotes());

        // 5. Save consultation
        Consultation savedConsultation =
                consultationRepository.save(consultation);

        // 6. Convert entity into response DTO
        return consultationMapper.toDTO(savedConsultation);
    }

    // 2. Get all consultations
    @Transactional(readOnly = true)
    public List<ConsultationResponseDTO> getAllConsultations() {

        return consultationRepository.findAll().stream().map(consultationMapper::toDTO).toList();
    }

    // 3. Get consultation by ID
    @Transactional(readOnly = true)
    public ConsultationResponseDTO getConsultationById(Long id) {

        Consultation consultation = consultationRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Consultation not found: " + id
                ));

        return consultationMapper.toDTO(consultation);
    }

    // 4. Get consultation by appointment ID
    @Transactional(readOnly = true)
    public ConsultationResponseDTO getConsultationByAppointmentId(Long appointmentId) {

        Consultation consultation = consultationRepository.findByAppointment_Id(appointmentId).orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Consultation not found for appointment: " + appointmentId));

        return consultationMapper.toDTO(consultation);
    }

    // 5. Update consultation
    @Transactional
    public ConsultationResponseDTO updateConsultation(Long id, ConsultationUpdateRequestDTO request) {

        Consultation existingConsultation = consultationRepository.findById(id).orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Consultation not found: " + id));

        existingConsultation.setDiagnosis(request.getDiagnosis());
        existingConsultation.setSymptoms(request.getSymptoms());
        existingConsultation.setNotes(request.getNotes());

        Consultation updatedConsultation = consultationRepository.save(existingConsultation);

        return consultationMapper.toDTO(updatedConsultation);
    }


    //get patient wise

    @Transactional(readOnly = true)
    public List<ConsultationResponseDTO> getConsultationsByPatientId(Long patientId) {

        return consultationRepository.findByAppointment_Patients_IdOrderByConsultationDateDescIdDesc(patientId)
                .stream().map(consultationMapper::toDTO).toList();
    }

    //get doctor wise

    @Transactional(readOnly = true)
    public List<ConsultationResponseDTO>getConsultationsByDoctorId(Long doctorId){
        return consultationRepository.findByAppointment_Doctor_IdOrderByConsultationDateDescIdDesc(doctorId)
                .stream().map(consultationMapper::toDTO).toList();
    }


    //get clinic wise

    @Transactional(readOnly = true)
    public List<ConsultationResponseDTO>getConsultationsByClinicId(Long clinicId){
        return consultationRepository.findByAppointment_Clinics_IdOrderByConsultationDateDescIdDesc(clinicId)
                .stream().map(consultationMapper::toDTO).toList();
    }


    //Pagination

    @Transactional(readOnly = true)
    public Page<ConsultationResponseDTO> getAllConsultationsPagination(int page, int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Page must be non-negative and size must be between 1 and 100");
        }

        Pageable pageable = PageRequest.of(page, size);

        return consultationRepository.findAllByOrderByConsultationDateDescIdDesc(pageable).map(consultationMapper::toDTO);
    }


    //date filtering
    @Transactional(readOnly = true)
    public List<ConsultationResponseDTO> getConsultationsByDateRange(LocalDate startDate, LocalDate endDate) {

        if (startDate.isAfter(endDate)) {
            throw new java.lang.IllegalArgumentException("Start date cannot be after end date");
        }

        return consultationRepository.findByConsultationDateBetweenOrderByConsultationDateDescIdDesc(startDate, endDate)
                .stream().map(consultationMapper::toDTO).toList();
    }



}