package com.example.service;

import com.example.entity.Appointment;
import com.example.entity.Consultation;
import com.example.exception.ConsultationAlreadyExistsException;
import com.example.repository.AppointmentRepository;
import com.example.repository.ConsultationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
public class ConsultationServices {

    private final ConsultationRepository consultationRepository;
    private final AppointmentRepository appointmentRepository;

    public ConsultationServices(
            ConsultationRepository consultationRepository,
            AppointmentRepository appointmentRepository) {

        this.consultationRepository = consultationRepository;
        this.appointmentRepository = appointmentRepository;
    }

    // Create consultation
    @Transactional
    public Consultation createConsultation(Consultation consultation) {

        Long appointmentId = consultation.getAppointment().getId();

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found: " + appointmentId));

        if (appointment.getStatus() != Appointment.AppointmentStatus.COMPLETED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Consultation requires a completed appointment");
        }

        if (consultationRepository.countByAppointment_Id(appointmentId) > 0) {
            throw new ConsultationAlreadyExistsException("Consultation already exists for this appointment");
        }

        consultation.setId(null);
        consultation.setAppointment(appointment);

        return consultationRepository.save(consultation);
    }

    // Get all consultations
    @Transactional(readOnly = true)
    public List<Consultation> getAllConsultations() {

        return consultationRepository.findAll();
    }

    // Get consultation by ID
    @Transactional(readOnly = true)
    public Consultation getConsultationById(Long id) {

        return consultationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Consultation not found: " + id));
    }

    // Get consultation by appointment ID
    @Transactional(readOnly = true)
    public Consultation getConsultationByAppointmentId(Long appointmentId) {

        return consultationRepository.findByAppointment_Id(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Consultation not found for appointment: " + appointmentId));
    }

    // Update consultation
    @Transactional
    public Consultation updateConsultation(
            Long id, Consultation request) {

        Consultation existingConsultation = getConsultationById(id);

        existingConsultation.setDiagnosis(request.getDiagnosis());

        existingConsultation.setSymptoms(request.getSymptoms());

        existingConsultation.setNotes(request.getNotes());

        return consultationRepository.save(existingConsultation);
    }
}