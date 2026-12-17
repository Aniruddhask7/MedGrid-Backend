
package com.example.service;

import com.example.dto.DoctorMapper;
import com.example.dto.DoctorResponseDTO;
import com.example.entity.Departments;
import com.example.entity.Doctor;
import com.example.entity.User;
import com.example.exception.DepartmentNotFoundException;
import com.example.exception.DoctorAlreadyExistException;
import com.example.exception.DoctorNotFoundException;
import com.example.exception.UserNotFoundException;
import com.example.repository.DepartmentRepository;
import com.example.repository.DoctorRepository;
import com.example.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DoctorServices {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;

    public DoctorServices(
            DoctorRepository doctorRepository, UserRepository userRepository , DepartmentRepository departmentRepository, DepartmentRepository departmentRepository1) {

        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository1;
    }

    // Create Doctor
    @Transactional
    public void createDoctor(Doctor doctor) {

        if (doctor.getUser() == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        Long userId = doctor.getUser().getId();

        if (doctorRepository.existsById(doctor.getId())) {
            throw new DoctorAlreadyExistException("Doctor Already Exists With ID: " + doctor.getId());
        }

        if (doctorRepository.countByUserId(userId) > 0) {throw new DoctorAlreadyExistException("Doctor Profile Already Exist For UserId " + userId);}

        // Check whether User exists
        var user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("User Not Found With ID: " + userId));

        doctor.setUser(user);

        doctorRepository.save(doctor);
    }

    // Get All Doctors
    @Transactional
    public List<DoctorResponseDTO> getAllDoctor() {

        return doctorRepository.findAll().stream().map(DoctorMapper::toDTO).collect(Collectors.toList());
    }


    // Get Doctor By ID
    @Transactional
    public DoctorResponseDTO doctorGetById(Long id) {

        Doctor doctor = doctorRepository.findById(id).orElseThrow(() -> new DoctorNotFoundException("Doctor Not Found With ID: " + id));

        return DoctorMapper.toDTO(doctor);
    }


    // Delete Doctor
    @Transactional
    public DoctorResponseDTO deleteById(Long id) {

        Doctor existingDoctor = doctorRepository.findById(id)
                .orElseThrow(() -> new DoctorNotFoundException("Doctor Not Found With ID: " + id));

        DoctorResponseDTO response = DoctorMapper.toDTO(existingDoctor);

        User user = existingDoctor.getUser();
        user.setDoctor(null);

        doctorRepository.delete(existingDoctor);

        return response;
    }

    // Update Doctor
    @Transactional
    public DoctorResponseDTO updateInfo(Long id, Doctor doctor) {

        Doctor existingDoctor = doctorRepository.findById(id).orElseThrow(() -> new DoctorNotFoundException("Doctor Not Found With ID: " + id));

        existingDoctor.setLicence_number(doctor.getLicence_number());
        existingDoctor.setConsultation_fee(doctor.getConsultation_fee());
        existingDoctor.setExperience(doctor.getExperience());
        existingDoctor.setQualification(doctor.getQualification());
        existingDoctor.setSpecialization(doctor.getSpecialization());

        // Update Department
        if (doctor.getDepartment() != null) {

            Long departmentId = doctor.getDepartment().getId();

            Departments department = departmentRepository.findById(departmentId).orElseThrow(() -> new DepartmentNotFoundException("Department Not Found With ID: " + departmentId));

            existingDoctor.setDepartment(department);
        }

        Doctor updatedDoctor = doctorRepository.save(existingDoctor);

        return DoctorMapper.toDTO(updatedDoctor);
    }
}
