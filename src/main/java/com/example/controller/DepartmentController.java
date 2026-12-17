
package com.example.controller;
import com.example.entity.Departments;
import com.example.service.DepartmentServices;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/department")
public class DepartmentController {

    private final DepartmentServices departmentServices;

    public DepartmentController(DepartmentServices departmentServices) {
        this.departmentServices = departmentServices;
    }

    @PostMapping
    public ResponseEntity<String> createDepartment(@RequestBody Departments department) {

        departmentServices.createDepartment(department);

        return ResponseEntity.status(HttpStatus.CREATED).body("Done");
    }


    @GetMapping
    public ResponseEntity<List<Departments>> getAllDepartments() {
        List<Departments> response =departmentServices.getAllDepartments();
        return ResponseEntity.ok(response);
    }


    @GetMapping("/get/{id}")
    public ResponseEntity<Departments> getDepartmentById(@PathVariable Long id) {
          Departments response = departmentServices.getDepartmentById(id);
        return ResponseEntity.ok(response);
    }


    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteDepartment(@PathVariable Long id) {

        departmentServices.deleteDepartment(id);

        return ResponseEntity.ok("Department Deleted Successfully");
    }


    @PutMapping("/put/{id}")
    public ResponseEntity<Departments> updateDepartment(@PathVariable Long id, @RequestBody Departments department) {

        Departments response = departmentServices.updateDepartment(id, department);

        return ResponseEntity.ok(response);
    }
}
