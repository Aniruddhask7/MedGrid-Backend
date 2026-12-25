
package com.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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

@Entity
@Table(name = "appointment")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "appointment_seq")
    @SequenceGenerator(
            name = "appointment_seq",
            sequenceName = "appointment_seq",
            allocationSize = 1
    )
    private Long id;

    @NotNull(message = "Appointment date is required")
    @Column(name = "appointment_date", nullable = false)
    @FutureOrPresent(message = "Appointment date cannot be in the past")
    private LocalDate appointmentDate;

    @NotNull(message = "Appointment time is required")
    @Column(name = "appointment_time", nullable = false)
    private LocalTime appointmentTime;

    // Appointment status options
    public enum AppointmentStatus {
        BOOKED,
        CONFIRMED,
        CANCELLED,
        COMPLETED,
        NO_SHOW
    }

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppointmentStatus status = AppointmentStatus.BOOKED;

    @Size(max = 500, message = "Reason cannot exceed 500 characters")
    private String reason;

    private LocalDateTime createdAt;

    @NotNull(message = "Patient is required")
    @ManyToOne(optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patients patients;

    @NotNull(message = "Doctor is required")
    @ManyToOne(optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @NotNull(message = "Clinic is required")
    @ManyToOne(optional = false)
    @JoinColumn(name = "clinic_id", nullable = false)
    private Clinics clinics;

    @PrePersist
    public void onCreate() {

        createdAt = LocalDateTime.now();

        if (status == null) {
            status = AppointmentStatus.BOOKED;
        }
    }



//    @AssertTrue(message = "Appointment time cannot be in the past")
//    public boolean isAppointmentTimeValid() {
//
//        if (appointmentDate == null || appointmentTime == null) {
//            return true;
//        }
//
//        LocalDateTime appointmentDateTime =
//                LocalDateTime.of(appointmentDate, appointmentTime);
//
//        return !appointmentDateTime.isBefore(LocalDateTime.now());
//    }

}
