
package com.example.service;

import com.example.entity.Departments;
import com.example.entity.Clinics;
import com.example.repository.DepartmentRepository;
import com.example.repository.ClinicRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentServices {

    private final DepartmentRepository departmentRepository;
    private final ClinicRepository clinicRepository;

    public DepartmentServices(
            DepartmentRepository departmentRepository,
            ClinicRepository clinicRepository) {

        this.departmentRepository = departmentRepository;
        this.clinicRepository = clinicRepository;
    }

    @Transactional
    public Departments createDepartment(Departments department) {

        Long clinicId = department.getClinic().getId();

        Clinics clinic = clinicRepository.findById(clinicId).orElseThrow(() -> new RuntimeException("Clinic Not Found With ID: " + clinicId));

        department.setClinic(clinic);

        return departmentRepository.save(department);
    }

    @Transactional
    public List<Departments> getAllDepartments() {
        return departmentRepository.findAll();
    }

    @Transactional
    public Departments getDepartmentById(Long id) {

        return departmentRepository.findById(id).orElseThrow(() -> new RuntimeException("Department Not Found With ID: " + id));
    }

     @Transactional
    public void deleteDepartment(Long id) {
        Departments department = getDepartmentById(id);
        departmentRepository.delete(department);
    }


    @Transactional
    public Departments updateDepartment(Long id, Departments department) {

        Departments existingDepartment = getDepartmentById(id);

        Long clinicId = department.getClinic().getId();

        Clinics clinic = clinicRepository.findById(clinicId).orElseThrow(() -> new RuntimeException("Clinic Not Found With ID: " + clinicId));

        existingDepartment.setDepartmentName(department.getDepartmentName());

        existingDepartment.setClinic(clinic);

        return departmentRepository.save(existingDepartment);
    }
}
