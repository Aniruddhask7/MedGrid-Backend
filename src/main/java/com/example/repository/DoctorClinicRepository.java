package com.example.repository;

import com.example.entity.DoctorClinic;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorClinicRepository extends JpaRepository<DoctorClinic , Long> {
}
