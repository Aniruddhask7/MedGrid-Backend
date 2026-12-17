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
@Table(name = "department")
public class Departments {

    @Id
    private Long id;

    private String departmentName;


    @ManyToOne
    @JoinColumn(name = "clinic_id")

    private Clinics clinic;


    @JsonIgnore
    @OneToMany(mappedBy = "department")
    private List<Doctor> doctors = new ArrayList<>();


}
