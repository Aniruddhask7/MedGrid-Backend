package com.example.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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


}
