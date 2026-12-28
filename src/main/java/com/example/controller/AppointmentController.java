
package com.example.controller;

import com.example.dto.AppointmentResponseDTO;
import com.example.dto.AppointmentUpdateRequestDTO;
import com.example.entity.Appointment;
import com.example.service.AppointmentServices;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/appointment")
public class AppointmentController {

    private final AppointmentServices appointmentServices;

    public AppointmentController(AppointmentServices appointmentServices) {
        this.appointmentServices = appointmentServices;
    }



    // Create Appointment
    @PostMapping("/post")
    public ResponseEntity<AppointmentResponseDTO> createAppointment(
            @Valid @RequestBody Appointment appointment) {

        AppointmentResponseDTO response =
                appointmentServices.createAppointment(appointment);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }





    //Get Appointment History by Doctor id
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<AppointmentResponseDTO>>getAppointmentsByDoctorId(@PathVariable Long doctorId){
        List<AppointmentResponseDTO>response = appointmentServices.getAppointmentsByDoctorId(doctorId);

        return ResponseEntity.ok(response);
    }

    // Get All Appointments
    @GetMapping("/get")
    public ResponseEntity<List<AppointmentResponseDTO>> getAllAppointments() {
        List<AppointmentResponseDTO> response = appointmentServices.getAllAppointments();
        return ResponseEntity.ok(response);
    }


    // GET APPOINTMENTS BY STATUS
    @GetMapping("/status/{status}")
    public ResponseEntity<List<AppointmentResponseDTO>> getAppointmentsByStatus(@PathVariable Appointment.AppointmentStatus status) {

        List<AppointmentResponseDTO> response = appointmentServices.getAppointmentsByStatus(status);

        return ResponseEntity.ok(response);
    }


    // Get Appointment By ID
    @GetMapping("/get/{id}")
    public ResponseEntity<AppointmentResponseDTO> getAppointmentById(@PathVariable Long id) {
        AppointmentResponseDTO response = appointmentServices.getAppointmentById(id);
        return ResponseEntity.ok(response);
    }


    // GET APPOINTMENTS BY DATE
    @GetMapping("/date/{appointmentDate}")
    public ResponseEntity<List<AppointmentResponseDTO>> getAppointmentsByDate(@PathVariable LocalDate appointmentDate) {

        List<AppointmentResponseDTO> response = appointmentServices.getAppointmentsByDate(appointmentDate);
        return ResponseEntity.ok(response);
    }


    //get by clinic id
    @GetMapping("/clinic/{clinicId}")
    public ResponseEntity<List<AppointmentResponseDTO>> findByClinics_Id(@PathVariable Long clinicId) {

        List<AppointmentResponseDTO> response = appointmentServices.findByClinics_Id(clinicId);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/doctor/{doctorId}/status/{status}")
    public ResponseEntity <List<AppointmentResponseDTO>>getDoctorIDStatus(@PathVariable Long doctorId , @PathVariable  Appointment.AppointmentStatus status){
        List<AppointmentResponseDTO> response = appointmentServices.getDoctorIDStatus(doctorId, status);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/patient/{patientId}/status/{status}")
    public ResponseEntity <List<AppointmentResponseDTO>>findByPatients_IdAndStatus(@PathVariable Long patientId , @PathVariable  Appointment.AppointmentStatus status){
        List<AppointmentResponseDTO> response = appointmentServices.findByPatients_IdAndStatus(patientId, status);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/clinics/{clinicId}/status/{status}")
    public ResponseEntity <List<AppointmentResponseDTO>>findByClinics_IdAndStatus(@PathVariable Long clinicId , @PathVariable  Appointment.AppointmentStatus status){
        List<AppointmentResponseDTO> response = appointmentServices.findByClinics_IdAndStatus(clinicId, status);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/doctor/{doctorId}/clinic/{clinicId}/date/{appointmentDate}")
    public ResponseEntity <List<AppointmentResponseDTO>>findByDoctor_IdAndClinics_IdAndAppointmentDate(@PathVariable Long  doctorId , @PathVariable Long clinicId , @PathVariable LocalDate appointmentDate){
        List<AppointmentResponseDTO> response = appointmentServices.findByDoctor_IdAndClinics_IdAndAppointmentDate(doctorId, clinicId, appointmentDate);
        return ResponseEntity.ok(response);
    }


    //get patient by assending order
    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<AppointmentResponseDTO>>findByPatients_Id(@PathVariable Long patientId){
        List<AppointmentResponseDTO>response = appointmentServices.findByPatients_Id(patientId);

        return ResponseEntity.ok(response);
    }



    // Delete Appointment
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Appointment> deleteAppointment(@PathVariable Long id) {
        appointmentServices.deleteAppointment(id);
        return ResponseEntity.noContent().build();
    }



    @PutMapping("/put/{id}")
    public ResponseEntity<AppointmentResponseDTO> updateAppointment(@PathVariable Long id, @Valid @RequestBody AppointmentUpdateRequestDTO request) {

        AppointmentResponseDTO response = appointmentServices.updateAppointment(id, request);

        return ResponseEntity.ok(response);
    }



    @PutMapping("/cancle/{id}")
    public ResponseEntity<AppointmentResponseDTO> appointmentCancelation(@PathVariable Long id) {

        AppointmentResponseDTO response = appointmentServices.cancelAppointment(id);

        return ResponseEntity.ok(response);
    }



    //pagination
    @GetMapping("/Appointmentpagination")
    public ResponseEntity<Page<AppointmentResponseDTO>>getAllAppointmentPagination(@RequestParam (defaultValue = "0")int page , @RequestParam(defaultValue = "5")int size ){
        Page<AppointmentResponseDTO> response = appointmentServices.getAllAppointmentPaginated(page , size);
        return ResponseEntity.ok(response);
    }

    // get patient appointment with pagination
    @GetMapping("/patient/{patientId}/pagination")
    public ResponseEntity<Page<AppointmentResponseDTO>>getPatientAppointmentPagination( @PathVariable Long patientId  , @RequestParam(defaultValue = "0") int page ,@RequestParam(defaultValue = "5") int size ){
        Page<AppointmentResponseDTO> response = appointmentServices.getPatientAppointmentPagination(patientId,  page , size );
        return ResponseEntity.ok(response);
    }


    @GetMapping("/doctor/{doctorId}/pagination")
    public ResponseEntity<Page<AppointmentResponseDTO>>getDoctorAppointmentPagination( @PathVariable Long doctorId  , @RequestParam(defaultValue = "0") int page ,@RequestParam(defaultValue = "5") int size ){
        Page<AppointmentResponseDTO> response = appointmentServices.getDoctorAppointmentPagination(doctorId,  page , size );
        return ResponseEntity.ok(response);
    }


    @GetMapping("/clinic/{clinicId}/pagination")
    public ResponseEntity<Page<AppointmentResponseDTO>>getClinicAppointmentPagination( @PathVariable Long clinicId  , @RequestParam(defaultValue = "0") int page ,@RequestParam(defaultValue = "5") int size ){
        Page<AppointmentResponseDTO> response = appointmentServices.getClinicAppointmentPagination(clinicId,  page , size );
        return ResponseEntity.ok(response);
    }


    @GetMapping("/doctor/{doctorId}/status/{status}/pagination")
    public ResponseEntity<Page<AppointmentResponseDTO>> getDoctorAppointmentStatusPagination(@PathVariable Long doctorId, @PathVariable Appointment.AppointmentStatus status,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size) {

        Page<AppointmentResponseDTO> response = appointmentServices.getDoctorAppointmentStatusPagination(doctorId, status, page, size);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/patient/{patientId}/status/{status}/pagination")
    public ResponseEntity<Page<AppointmentResponseDTO>> getPatientAppointmentStatusPagination(@PathVariable Long patientId, @PathVariable Appointment.AppointmentStatus status, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size) {

        Page<AppointmentResponseDTO> response = appointmentServices.getPatientAppointmentStatusPagination(patientId, status, page, size);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/clinic/{clinicId}/status/{status}/pagination")
    public ResponseEntity<Page<AppointmentResponseDTO>> getClinicAppointmentStatusPagination(@PathVariable Long clinicId, @PathVariable Appointment.AppointmentStatus status, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size) {

        Page<AppointmentResponseDTO> response = appointmentServices.getClinicAppointmentStatusPagination(clinicId, status, page, size);

        return ResponseEntity.ok(response);
    }



    @GetMapping("/date-range")
    public ResponseEntity<List<AppointmentResponseDTO>> getAppointmentsByDateRange(@RequestParam LocalDate startDate, @RequestParam LocalDate endDate) {

        List<AppointmentResponseDTO> response = appointmentServices.getAppointmentsByDateRange(startDate, endDate);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/date-range/pagination")
    public ResponseEntity<Page<AppointmentResponseDTO>>
    getAppointmentsByDateRangePagination(@RequestParam LocalDate startDate, @RequestParam LocalDate endDate, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size) {

        Page<AppointmentResponseDTO> response = appointmentServices.getAppointmentsByDateRangePagination(startDate, endDate, page, size);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/doctor/{doctorId}/date-range")
    public ResponseEntity<List<AppointmentResponseDTO>> getDoctorAppointmentsByDateRange(@PathVariable Long doctorId, @RequestParam LocalDate startDate, @RequestParam LocalDate endDate) {

        List<AppointmentResponseDTO> response = appointmentServices.getDoctorAppointmentsByDateRange(doctorId, startDate, endDate);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/doctor/{doctorId}/date-range/pagination")
    public ResponseEntity<Page<AppointmentResponseDTO>>
    getDoctorAppointmentsByDateRangePagination(
            @PathVariable Long doctorId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        Page<AppointmentResponseDTO> response =
                appointmentServices.getDoctorAppointmentsByDateRangePagination(
                        doctorId, startDate, endDate, page, size);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/patient/{patientId}/date-range")
    public ResponseEntity<List<AppointmentResponseDTO>>
    getPatientAppointmentsByDateRange(@PathVariable Long patientId, @RequestParam LocalDate startDate, @RequestParam LocalDate endDate) {

        List<AppointmentResponseDTO> response = appointmentServices.getPatientAppointmentsByDateRange(patientId, startDate, endDate);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/available-slots")
    public ResponseEntity<List<LocalTime>> getAvailableSlots(@RequestParam Long doctorId, @RequestParam Long clinicId, @RequestParam LocalDate date) {

        List<LocalTime> response = appointmentServices.getAvailableSlots(doctorId, clinicId, date);
        return ResponseEntity.ok(response);
    }




}
