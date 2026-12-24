
package com.example.repository;

import com.example.entity.DoctorClinic;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DoctorClinicRepository
        extends JpaRepository<DoctorClinic, Long> {

    // CHECK DOCTOR REGISTRATION AT CLINIC
    @Query("""
        SELECT COUNT(dc)
        FROM DoctorClinic dc
        WHERE dc.doctor.id = :doctorId
        AND dc.clinic.id = :clinicId
    """)
    Long countDoctorClinic(
            @Param("doctorId") Long doctorId,
            @Param("clinicId") Long clinicId
    );

    // FIND DOCTOR-CLINIC REGISTRATION
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT dc
    FROM DoctorClinic dc
    WHERE dc.doctor.id = :doctorId
    AND dc.clinic.id = :clinicId
""")
    Optional<DoctorClinic> findDoctorClinic(
            @Param("doctorId") Long doctorId,
            @Param("clinicId") Long clinicId
    );
}
