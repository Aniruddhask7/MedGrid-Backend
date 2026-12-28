
package com.example.repository;

import com.example.entity.Doctor;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    @Query("SELECT COUNT(d) FROM Doctor d WHERE d.user.id = :userId")
    long countByUserId(@Param("userId") Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Doctor d WHERE d.id = :doctorId")
    Optional<Doctor> findDoctorByIdForUpdate(
            @Param("doctorId") Long doctorId
    );

}
