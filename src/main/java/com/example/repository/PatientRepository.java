package com.example.repository;

import com.example.entity.Patients;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PatientRepository extends JpaRepository<Patients, Long> {

 //boolean existsByUser_Id(Long userId);

    @Query("SELECT COUNT(p) FROM Patients p WHERE p.user.id = :userId")
    long countByUserId(@Param("userId") Long userId);
}
