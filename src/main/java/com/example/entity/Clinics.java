package com.example.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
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
@Table(name = "clinic")
public class Clinics {

    @Id
    private Long id;

    @Column(name = "clinic_name")
    private String clinicName;

    private String address;

    private String city;

    private String phone;

    @JsonIgnore
    @OneToMany(mappedBy = "clinic")
    private List<Departments>departments = new ArrayList<>();


    @JsonIgnore
    @OneToMany(mappedBy = "clinic")
    private  List<DoctorClinic>doctorClinics = new ArrayList<>();

}
