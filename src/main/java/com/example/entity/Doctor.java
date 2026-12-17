
package com.example.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "doctor")
public class Doctor {

    @Id
    private Long id;

    @NotBlank(message = "Specialization is required")
    private String specialization;

    @NotBlank(message = "Qualification is required")
    private String qualification;

    @NotBlank(message = "Experience is required")
    private String experience;

    @NotBlank(message = "Consultation fee is required")
    private String consultation_fee;

    @NotBlank(message = "Licence number is required")
    private String licence_number;

    @NotNull(message = "User is required")

    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", unique = true)
    private User user;


    @JsonIgnore
    @OneToMany(mappedBy = "doctor")
    private List<DoctorClinic> doctorClinicList = new ArrayList<>();



    @ManyToOne
    @JoinColumn(name = "department_id")
    private Departments department;
}
