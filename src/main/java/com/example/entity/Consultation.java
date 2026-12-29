package com.example.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "CONSULTATIONS")
@Getter
@Setter
public class Consultation {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "consultation_generator")
    @SequenceGenerator(name = "consultation_generator", sequenceName = "CONSULTATION_SEQ", allocationSize = 1)
    @Column(name = "CONSULTATION_ID")
    private Long id;

    @NotNull(message = "Appointment is required")
    @OneToOne
    @JoinColumn(
            name = "APPOINTMENT_ID",
            nullable = false,
            unique = true
    )
    private Appointment appointment;



    @NotBlank(message = "Diagnosis is required")
    @Column(name = "DIAGNOSIS", length = 500)
    private String diagnosis;

    @NotBlank(message = "Symptoms are required")
    @Column(name = "SYMPTOMS", length = 500)
    private String symptoms;

    @Lob
    @Column(name = "NOTES")
    private String notes;

    @Column(name = "CONSULTATION_DATE", nullable = false)
    private LocalDate consultationDate;

    @PrePersist
    public void onCreate() {
        if (consultationDate == null) {
            consultationDate = LocalDate.now();
        }
    }
}