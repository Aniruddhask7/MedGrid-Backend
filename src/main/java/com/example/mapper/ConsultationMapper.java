package com.example.mapper;

import com.example.dto.ConsultationResponseDTO;
import com.example.entity.Appointment;
import com.example.entity.Consultation;
import org.springframework.stereotype.Component;

@Component
public class ConsultationMapper {

    public ConsultationResponseDTO toDTO(
            Consultation consultation) {

        ConsultationResponseDTO dto =
                new ConsultationResponseDTO();

        dto.setId(consultation.getId());
        dto.setDiagnosis(consultation.getDiagnosis());
        dto.setSymptoms(consultation.getSymptoms());
        dto.setNotes(consultation.getNotes());
        dto.setConsultationDate(consultation.getConsultationDate());

        Appointment appointment = consultation.getAppointment();

        dto.setAppointmentId(appointment.getId());

        // Patient details
        ConsultationResponseDTO.PatientDTO patientDTO = new ConsultationResponseDTO.PatientDTO();

        patientDTO.setId(appointment.getPatients().getId());

        patientDTO.setName(appointment.getPatients().getUser().getName());

        dto.setPatient(patientDTO);

        // Doctor details
        ConsultationResponseDTO.DoctorDTO doctorDTO = new ConsultationResponseDTO.DoctorDTO();

        doctorDTO.setId(appointment.getDoctor().getId());

        doctorDTO.setName(appointment.getDoctor().getUser().getName());

        doctorDTO.setSpecialization(appointment.getDoctor().getSpecialization());

        dto.setDoctor(doctorDTO);

        // Clinic details
        ConsultationResponseDTO.ClinicDTO clinicDTO = new ConsultationResponseDTO.ClinicDTO();

        clinicDTO.setId(appointment.getClinics().getId());

        clinicDTO.setClinicName(appointment.getClinics().getClinicName());

        dto.setClinic(clinicDTO);

        return dto;
    }
}