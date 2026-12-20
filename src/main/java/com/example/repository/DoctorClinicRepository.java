
package com.example.repository;

import com.example.entity.DoctorClinic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DoctorClinicRepository
        extends JpaRepository<DoctorClinic, Long> {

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

    @Query(value = """
        SELECT start_time
        FROM doctor_clinics
        WHERE doctor_clinic_id = :id
        """, nativeQuery = true)
    Object testStartTime(@Param("id") Long id);

    @Query(value = """
        SELECT
            SYS_CONTEXT('USERENV', 'DB_NAME') || ' | ' ||
            SYS_CONTEXT('USERENV', 'SERVICE_NAME') || ' | ' ||
            SYS_CONTEXT('USERENV', 'INSTANCE_NAME') || ' | ' ||
            SYS_CONTEXT('USERENV', 'CURRENT_SCHEMA') || ' | ' ||
            SYS_CONTEXT('USERENV', 'SESSION_USER') || ' | ' ||
            SYS_CONTEXT('USERENV', 'SERVER_HOST')
        FROM DUAL
        """, nativeQuery = true)
    String checkDatabaseIdentity();
}
