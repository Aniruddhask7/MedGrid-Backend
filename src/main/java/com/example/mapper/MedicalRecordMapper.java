package com.example.mapper;

import com.example.dto.MedicalRecordResponseDTO;
import com.example.entity.Appointment;
import com.example.entity.Consultation;
import com.example.entity.MedicalRecord;
import org.springframework.stereotype.Component;

@Component
public class MedicalRecordMapper {

    public MedicalRecordResponseDTO toDTO(MedicalRecord medicalRecord) {

        MedicalRecordResponseDTO dto = new MedicalRecordResponseDTO();

        // Medical record details
        dto.setId(medicalRecord.getId());
        dto.setRecordType(medicalRecord.getRecordType());
        dto.setDescription(medicalRecord.getDescription());
        dto.setRecordDate(medicalRecord.getRecordDate());

        // Patient details
        MedicalRecordResponseDTO.PatientDTO patientDTO = new MedicalRecordResponseDTO.PatientDTO();

        patientDTO.setId(medicalRecord.getPatient().getId());

        patientDTO.setName(medicalRecord.getPatient().getUser().getName());

        dto.setPatient(patientDTO);

        // Retrieve consultation and appointment
        Consultation consultation = medicalRecord.getConsultation();

        Appointment appointment = consultation.getAppointment();

        // Consultation details
        MedicalRecordResponseDTO.ConsultationDTO consultationDTO = new MedicalRecordResponseDTO.ConsultationDTO();

        consultationDTO.setId(consultation.getId());
        consultationDTO.setAppointmentId(appointment.getId());
        consultationDTO.setDiagnosis(consultation.getDiagnosis());
        consultationDTO.setConsultationDate(consultation.getConsultationDate());

        dto.setConsultation(consultationDTO);

        // Doctor details
        MedicalRecordResponseDTO.DoctorDTO doctorDTO = new MedicalRecordResponseDTO.DoctorDTO();

        doctorDTO.setId(appointment.getDoctor().getId());

        doctorDTO.setName(appointment.getDoctor().getUser().getName());

        doctorDTO.setSpecialization(appointment.getDoctor().getSpecialization());

        dto.setDoctor(doctorDTO);

        // Clinic details
        MedicalRecordResponseDTO.ClinicDTO clinicDTO = new MedicalRecordResponseDTO.ClinicDTO();

        clinicDTO.setId(appointment.getClinics().getId());

        clinicDTO.setClinicName(appointment.getClinics().getClinicName());

        dto.setClinic(clinicDTO);

        return dto;
    }
}