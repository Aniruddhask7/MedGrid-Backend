
package com.example.service;

import com.example.entity.Appointment;
import com.example.entity.DoctorClinic;
import com.example.exception.AppointmentNotFoundException;
import com.example.exception.AppointmentSlotConflictException;
import com.example.exception.DoctorNotAvailableAtClinicException;
import com.example.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

@Service
public class AppointmentServices {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientsRepository;
    private final DoctorRepository doctorRepository;
    private final ClinicRepository clinicsRepository;
    private final DoctorClinicRepository doctorClinicRepository;

    public AppointmentServices(
            AppointmentRepository appointmentRepository,
            PatientRepository patientsRepository,
            DoctorRepository doctorRepository,
            ClinicRepository clinicsRepository,
            DoctorClinicRepository doctorClinicRepository
    ) {
        this.appointmentRepository = appointmentRepository;
        this.patientsRepository = patientsRepository;
        this.doctorRepository = doctorRepository;
        this.clinicsRepository = clinicsRepository;
        this.doctorClinicRepository = doctorClinicRepository;
    }

    // CREATE APPOINTMENT

    @Transactional
    public Appointment createAppointment(Appointment appointment) {

        Long patientId = appointment.getPatients().getId();
        Long doctorId = appointment.getDoctor().getId();
        Long clinicId = appointment.getClinics().getId();

        var patient = patientsRepository.findById(patientId)
                .orElseThrow(() ->
                        new RuntimeException("Patient not found: " + patientId));

        var doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() ->
                        new RuntimeException("Doctor not found: " + doctorId));

        var clinic = clinicsRepository.findById(clinicId)
                .orElseThrow(() ->
                        new RuntimeException("Clinic not found: " + clinicId));

        // Find doctor-clinic registration
        DoctorClinic doctorClinic =
                doctorClinicRepository.findDoctorClinic(doctorId, clinicId)
                        .orElseThrow(() ->
                                new DoctorNotAvailableAtClinicException(
                                        "Doctor " + doctorId
                                                + " is not registered at clinic " + clinicId
                                )
                        );

        // Debug working hours
        System.out.println("===== WORKING HOURS DEBUG =====");
        System.out.println("DoctorClinic ID: " + doctorClinic.getId());
        System.out.println("Start Time: " + doctorClinic.getStartTime());
        System.out.println("End Time: " + doctorClinic.getEndTime());
        System.out.println("================================");


        Object dbStartTime = doctorClinicRepository.testStartTime(1L);

        System.out.println("===== NATIVE QUERY DEBUG =====");
        System.out.println("Native Start Time: " + dbStartTime);
        System.out.println("Native Java Type: " +
                (dbStartTime == null ? "null" : dbStartTime.getClass().getName()));
        System.out.println("==============================");

        // Validate working hours
        validateWorkingHours(doctorClinic);

        // Check doctor's available day and time
        if (!isDoctorAvailable(doctorClinic, appointment)) {
            throw new DoctorNotAvailableAtClinicException(
                    "Doctor is not available on "
                            + appointment.getAppointmentDate()
                            + " at "
                            + appointment.getAppointmentTime()
            );
        }

        // Check duplicate appointment slot
        boolean slotAlreadyBooked =
                appointmentRepository.countExistingSlot(
                        doctorId,
                        clinicId,
                        appointment.getAppointmentDate(),
                        appointment.getAppointmentTime()
                ) > 0;

        if (slotAlreadyBooked) {
            throw new AppointmentSlotConflictException(
                    "Doctor " + doctorId
                            + " already has an appointment at clinic " + clinicId
                            + " on " + appointment.getAppointmentDate()
                            + " at " + appointment.getAppointmentTime()
            );
        }

        appointment.setPatients(patient);
        appointment.setDoctor(doctor);
        appointment.setClinics(clinic);

        return appointmentRepository.save(appointment);
    }


    // GET ALL APPOINTMENTS
    @Transactional(readOnly = true)
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    // GET APPOINTMENT BY ID
    @Transactional(readOnly = true)
    public Appointment getAppointmentById(Long id) {

        return appointmentRepository.findById(id)
                .orElseThrow(() ->
                        new AppointmentNotFoundException(
                                "Appointment not found with ID: " + id
                        ));
    }

    // DELETE APPOINTMENT
    @Transactional
    public void deleteAppointment(Long id) {

        Appointment appointment = getAppointmentById(id);

        appointmentRepository.delete(appointment);
    }

    // UPDATE APPOINTMENT
    @Transactional
    public Appointment updateAppointment(Long id, Appointment appointment) {

        Appointment existingAppointment =
                appointmentRepository.findById(id)
                        .orElseThrow(() ->
                                new AppointmentNotFoundException(
                                        "Appointment not found with ID: " + id
                                ));

        Long doctorId = existingAppointment.getDoctor().getId();
        Long clinicId = existingAppointment.getClinics().getId();

        // Check availability only when appointment is not cancelled
        if (appointment.getStatus()
                != Appointment.AppointmentStatus.CANCELLED) {

            DoctorClinic doctorClinic =
                    doctorClinicRepository.findDoctorClinic(doctorId, clinicId)
                            .orElseThrow(() ->
                                    new DoctorNotAvailableAtClinicException(
                                            "Doctor is not registered at this clinic"
                                    )
                            );

            validateWorkingHours(doctorClinic);

            if (!isDoctorAvailable(doctorClinic, appointment)) {
                throw new DoctorNotAvailableAtClinicException(
                        "Doctor is not available on "
                                + appointment.getAppointmentDate()
                                + " at "
                                + appointment.getAppointmentTime()
                );
            }

            // Check duplicate slot excluding current appointment
            boolean slotAlreadyBooked =
                    appointmentRepository.countExistingSlotForUpdate(
                            id,
                            doctorId,
                            clinicId,
                            appointment.getAppointmentDate(),
                            appointment.getAppointmentTime()
                    ) > 0;

            if (slotAlreadyBooked) {
                throw new AppointmentSlotConflictException(
                        "Doctor " + doctorId
                                + " already has an appointment at clinic " + clinicId
                                + " on " + appointment.getAppointmentDate()
                                + " at " + appointment.getAppointmentTime()
                );
            }
        }

        existingAppointment.setAppointmentDate(
                appointment.getAppointmentDate());

        existingAppointment.setAppointmentTime(
                appointment.getAppointmentTime());

        existingAppointment.setStatus(
                appointment.getStatus());

        existingAppointment.setReason(
                appointment.getReason());

        return appointmentRepository.save(existingAppointment);
    }

    // VALIDATE WORKING HOURS
    private void validateWorkingHours(DoctorClinic doctorClinic) {

        if (doctorClinic.getStartTime() == null
                || doctorClinic.getEndTime() == null) {

            throw new DoctorNotAvailableAtClinicException(
                    "Doctor working hours are not configured at this clinic"
            );
        }
    }

    // CHECK DOCTOR AVAILABILITY
    private boolean isDoctorAvailable(
            DoctorClinic doctorClinic,
            Appointment appointment) {

        // Convert Oracle TIMESTAMP (LocalDateTime) to LocalTime
        LocalTime startTime =
                doctorClinic.getStartTime().toLocalTime();

        LocalTime endTime =
                doctorClinic.getEndTime().toLocalTime();

        LocalTime appointmentTime =
                appointment.getAppointmentTime();

        // Check working hours (end time is exclusive)
        if (appointmentTime.isBefore(startTime)
                || !appointmentTime.isBefore(endTime)) {

            return false;
        }

        // Check available days
        DayOfWeek day =
                appointment.getAppointmentDate().getDayOfWeek();

        Set<DayOfWeek> availableDays = Set.of(
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY
        );

        return availableDays.contains(day);
    }
}
