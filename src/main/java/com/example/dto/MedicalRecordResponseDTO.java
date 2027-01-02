package com.example.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class MedicalRecordResponseDTO {

    private Long id;

    private String recordType;

    private String description;

    private LocalDate recordDate;

    private PatientDTO patient;

    private ConsultationDTO consultation;

    private DoctorDTO doctor;

    private ClinicDTO clinic;

    @Getter
    @Setter
    public static class PatientDTO {

        private Long id;

        private String name;
    }

    @Getter
    @Setter
    public static class ConsultationDTO {

        private Long id;

        private Long appointmentId;

        private String diagnosis;

        private LocalDate consultationDate;
    }

    @Getter
    @Setter
    public static class DoctorDTO {

        private Long id;

        private String name;

        private String specialization;
    }

    @Getter
    @Setter
    public static class ClinicDTO {

        private Long id;

        private String clinicName;
    }
}