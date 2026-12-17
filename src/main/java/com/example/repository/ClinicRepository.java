package com.example.repository;

import com.example.entity.Clinics;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClinicRepository extends JpaRepository<Clinics , Long> {
}
