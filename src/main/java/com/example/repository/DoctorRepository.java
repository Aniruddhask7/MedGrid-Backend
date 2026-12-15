
package com.example.repository;

import com.example.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    @Query("SELECT COUNT(d) FROM Doctor d WHERE d.user.id = :userId")
    long countByUserId(@Param("userId") Long userId);
}
