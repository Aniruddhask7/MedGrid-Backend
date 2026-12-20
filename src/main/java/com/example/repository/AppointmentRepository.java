
package com.example.repository;

import com.example.entity.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // Check duplicate slot while creating an appointment
    @Query("""
        SELECT COUNT(a)
        FROM Appointment a
        WHERE a.doctor.id = :doctorId
          AND a.clinics.id = :clinicId
          AND a.appointmentDate = :appointmentDate
          AND a.appointmentTime = :appointmentTime
          AND a.status <> com.example.entity.Appointment.AppointmentStatus.CANCELLED
    """)
    Long countExistingSlot(
            @Param("doctorId") Long doctorId,
            @Param("clinicId") Long clinicId,
            @Param("appointmentDate") LocalDate appointmentDate,
            @Param("appointmentTime") LocalTime appointmentTime
    );

    // Check duplicate slot while updating an appointment
    @Query("""
        SELECT COUNT(a)
        FROM Appointment a
        WHERE a.id <> :appointmentId
          AND a.doctor.id = :doctorId
          AND a.clinics.id = :clinicId
          AND a.appointmentDate = :appointmentDate
          AND a.appointmentTime = :appointmentTime
          AND a.status <> com.example.entity.Appointment.AppointmentStatus.CANCELLED
    """)
    Long countExistingSlotForUpdate(
            @Param("appointmentId") Long appointmentId,
            @Param("doctorId") Long doctorId,
            @Param("clinicId") Long clinicId,
            @Param("appointmentDate") LocalDate appointmentDate,
            @Param("appointmentTime") LocalTime appointmentTime
    );
}
