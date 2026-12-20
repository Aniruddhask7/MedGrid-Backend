
package com.example.dto;

import com.example.entity.Appointment;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentResponseDTO {

    private Long id;

    private LocalDate appointmentDate;

    private LocalTime appointmentTime;

    private Appointment.AppointmentStatus status;

    private String reason;

    private LocalDateTime createdAt;

    private PatientSummaryDTO patient;

    private DoctorSummaryDTO doctor;

    private ClinicSummaryDTO clinic;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PatientSummaryDTO {
        private Long id;
        private String name;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DoctorSummaryDTO {
        private Long id;
        private String name;
        private String specialization;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClinicSummaryDTO {
        private Long id;
        private String clinicName;
        private String address;
    }
}
