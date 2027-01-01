
package com.example.repository;

import com.example.entity.Appointment;

import com.example.entity.Doctor;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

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

    // Get all appointments for a particular patient
    @Query("""
        SELECT a
        FROM Appointment a
        WHERE a.patients.id = :patientId
        ORDER BY a.appointmentDate DESC, a.appointmentTime DESC
    """)
    List<Appointment> findAppointmentsByPatientId(
            @Param("patientId") Long patientId
    );

    // Get all appointments for a particular doctor
    @Query("""
        SELECT a
        FROM Appointment a
        WHERE a.doctor.id = :doctorId
        ORDER BY a.appointmentDate DESC, a.appointmentTime DESC
    """)
    List<Appointment> findAppointmentsByDoctorId(
            @Param("doctorId") Long doctorId
    );

    // Get appointments by doctor ID (ascending order)
    List<Appointment> findByDoctor_IdOrderByAppointmentDateAscAppointmentTimeAsc(
            Long doctorId
    );

    // Get appointments by status
    List<Appointment> findByStatus(
            Appointment.AppointmentStatus status
    );

    // Get appointments by appointment date
    List<Appointment> findByAppointmentDate(LocalDate appointmentDate);

    // Get appointments by clinic ID (ascending order)
    List<Appointment> findByClinics_IdOrderByAppointmentDateAscAppointmentTimeAsc(
            Long clinicId
    );

    // Get appointments between two dates
    List<Appointment> findByAppointmentDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );

    // Get appointments by doctor ID and status (ascending order)
    List<Appointment> findByDoctor_IdAndStatusOrderByAppointmentDateAscAppointmentTimeAsc(
            Long doctorId,
            Appointment.AppointmentStatus status
    );

    // Get appointments by patient ID and status (ascending order)
    List<Appointment> findByPatients_IdAndStatusOrderByAppointmentDateAscAppointmentTimeAsc(
            Long patientId,
            Appointment.AppointmentStatus status
    );

    // Get appointments by clinic ID and status (ascending order)
    List<Appointment> findByClinics_IdAndStatusOrderByAppointmentDateAscAppointmentTimeAsc(
            Long clinicId,
            Appointment.AppointmentStatus status
    );

    // Get appointments by doctor, clinic and date
    List<Appointment> findByDoctor_IdAndClinics_IdAndAppointmentDate(
            Long doctorId,
            Long clinicId,
            LocalDate appointmentDate
    );

    // Get all appointments for a particular patient (ascending order)
    List<Appointment> findByPatients_IdOrderByAppointmentDateAscAppointmentTimeAsc(
            Long patientId
    );


    Page<Appointment> findAllByOrderByAppointmentDateAscAppointmentTimeAsc(Pageable pageable);

    Page<Appointment> findByPatients_IdOrderByAppointmentDateAscAppointmentTimeAsc(Long patientId, Pageable pageable);

    Page<Appointment> findByDoctor_IdOrderByAppointmentDateAscAppointmentTimeAsc(Long doctorId, Pageable pageable);

    Page<Appointment> findByClinics_IdOrderByAppointmentDateAscAppointmentTimeAsc(Long clinicId, Pageable pageable);


    Page<Appointment> findByDoctor_IdAndStatusOrderByAppointmentDateAscAppointmentTimeAsc(Long doctorId, Appointment.AppointmentStatus status, Pageable pageable);

    Page<Appointment> findByPatients_IdAndStatusOrderByAppointmentDateAscAppointmentTimeAsc(Long patientId, Appointment.AppointmentStatus status, Pageable pageable);


    Page<Appointment> findByClinics_IdAndStatusOrderByAppointmentDateAscAppointmentTimeAsc(Long clinicId, Appointment.AppointmentStatus status, Pageable pageable);

    List<Appointment> findByAppointmentDateBetweenOrderByAppointmentDateAscAppointmentTimeAsc(LocalDate startDate, LocalDate endDate);

    Page<Appointment> findByAppointmentDateBetweenOrderByAppointmentDateAscAppointmentTimeAsc(LocalDate startDate, LocalDate endDate, Pageable pageable);

    List<Appointment> findByDoctor_IdAndAppointmentDateBetweenOrderByAppointmentDateAscAppointmentTimeAsc(Long doctorId, LocalDate startDate, LocalDate endDate);


    Page<Appointment>
    findByDoctor_IdAndAppointmentDateBetweenOrderByAppointmentDateAscAppointmentTimeAscIdAsc(
            Long doctorId,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable
    );

    List<Appointment>
    findByPatients_IdAndAppointmentDateBetweenOrderByAppointmentDateAscAppointmentTimeAscIdAsc(
            Long patientId,
            LocalDate startDate,
            LocalDate endDate
    );


    List<Appointment> findByDoctor_IdAndClinics_IdAndAppointmentDateAndStatusNot(
            Long doctorId,
            Long clinicId,
            LocalDate appointmentDate,
            Appointment.AppointmentStatus status
    );



    //Cross-clinic double-booking test failed  solve using this query
    @Query("""
    SELECT COUNT(a)
    FROM Appointment a
    WHERE a.doctor.id = :doctorId
      AND a.appointmentDate = :appointmentDate
      AND a.appointmentTime = :appointmentTime
      AND a.status <> com.example.entity.Appointment.AppointmentStatus.CANCELLED
    """)
    Long countDoctorSlotAcrossClinics(
            @Param("doctorId") Long doctorId,
            @Param("appointmentDate") LocalDate appointmentDate,
            @Param("appointmentTime") LocalTime appointmentTime
    );


//cross clinic validation during appointment update
    @Query("""
    SELECT COUNT(a)
    FROM Appointment a
    WHERE a.id <> :appointmentId
      AND a.doctor.id = :doctorId
      AND a.appointmentDate = :appointmentDate
      AND a.appointmentTime = :appointmentTime
      AND a.status <> com.example.entity.Appointment.AppointmentStatus.CANCELLED
    """)
    Long countDoctorSlotAcrossClinicsForUpdate(
            @Param("appointmentId") Long appointmentId,
            @Param("doctorId") Long doctorId,
            @Param("appointmentDate") LocalDate appointmentDate,
            @Param("appointmentTime") LocalTime appointmentTime
    );


    List<Appointment> findByDoctor_IdAndAppointmentDateAndStatusNot(Long doctorId, LocalDate appointmentDate, Appointment.AppointmentStatus status);


    @Query("""
    SELECT COUNT(a)
    FROM Appointment a
    WHERE a.doctor.id = :doctorId
      AND a.appointmentDate = :appointmentDate
      AND a.appointmentTime > :lowerBound
      AND a.appointmentTime < :upperBound
      AND a.status <> com.example.entity.Appointment.AppointmentStatus.CANCELLED
    """)
    Long countOverlappingAppointments(
            @Param("doctorId") Long doctorId,
            @Param("appointmentDate") LocalDate appointmentDate,
            @Param("lowerBound") LocalTime lowerBound,
            @Param("upperBound") LocalTime upperBound
    );



    @Query("""
    SELECT COUNT(a)
    FROM Appointment a
    WHERE a.id <> :appointmentId
      AND a.doctor.id = :doctorId
      AND a.appointmentDate = :appointmentDate
      AND a.appointmentTime > :lowerBound
      AND a.appointmentTime < :upperBound
      AND a.status <> com.example.entity.Appointment.AppointmentStatus.CANCELLED
    """)
    Long countOverlappingAppointmentsForUpdate(
            @Param("appointmentId") Long appointmentId,
            @Param("doctorId") Long doctorId,
            @Param("appointmentDate") LocalDate appointmentDate,
            @Param("lowerBound") LocalTime lowerBound,
            @Param("upperBound") LocalTime upperBound
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Appointment a WHERE a.id = :id")
    Optional<Appointment> findAppointmentByIdForUpdate(
            @Param("id") Long id
    );



}
