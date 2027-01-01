
package com.example.service;

import com.example.mapper.AppointmentMapper;
import com.example.dto.AppointmentResponseDTO;
import com.example.dto.AppointmentUpdateRequestDTO;
import com.example.entity.Appointment;
import com.example.entity.DoctorClinic;
import com.example.exception.*;
import com.example.exception.IllegalArgumentException;
import com.example.repository.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AppointmentServices {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientsRepository;
    private final DoctorRepository doctorRepository;
    private final ClinicRepository clinicsRepository;
    private final DoctorClinicRepository doctorClinicRepository;
    private final AppointmentMapper appointmentMapper;

    public AppointmentServices(
            AppointmentRepository appointmentRepository,
            PatientRepository patientsRepository,
            DoctorRepository doctorRepository,
            ClinicRepository clinicsRepository,
            DoctorClinicRepository doctorClinicRepository,
            AppointmentMapper appointmentMapper
    ) {
        this.appointmentRepository = appointmentRepository;
        this.patientsRepository = patientsRepository;
        this.doctorRepository = doctorRepository;
        this.clinicsRepository = clinicsRepository;
        this.doctorClinicRepository = doctorClinicRepository;
        this.appointmentMapper = appointmentMapper;
    }

    // CREATE APPOINTMENT
    @Transactional
    public AppointmentResponseDTO createAppointment(Appointment appointment) {

        Long patientId = appointment.getPatients().getId();
        Long doctorId = appointment.getDoctor().getId();
        Long clinicId = appointment.getClinics().getId();

        // Find patient
        var patient = patientsRepository.findById(patientId).orElseThrow(() -> new RuntimeException("Patient not found: " + patientId));


        // Find doctor and acquire pessimistic write lock
        var doctor = doctorRepository.findDoctorByIdForUpdate(doctorId).orElseThrow(() -> new DoctorNotFoundException("Doctor not found: " + doctorId));
        // Find clinic
        var clinic = clinicsRepository.findById(clinicId).orElseThrow(() -> new RuntimeException("Clinic not found: " + clinicId));

        // Find doctor-clinic registration
        DoctorClinic doctorClinic =
                doctorClinicRepository.findDoctorClinic(doctorId, clinicId).orElseThrow(() ->
                                new DoctorNotAvailableAtClinicException("Doctor " + doctorId + " is not registered at clinic " + clinicId));

        // Validate working hours
        validateWorkingHours(doctorClinic);
        validateSlotAlignment(doctorClinic, appointment);
        validateDoctorSlotAcrossClinics(appointment);
        validateOverlappingAppointments(appointment);


        // Check doctor's available day and time
        if (!isDoctorAvailable(doctorClinic, appointment)) {

            throw new DoctorNotAvailableAtClinicException(
                    "Doctor is not available on " + appointment.getAppointmentDate() + " at " + appointment.getAppointmentTime());
        }

        // Check duplicate appointment slot
        boolean slotAlreadyBooked =
                appointmentRepository.countExistingSlot(
                        doctorId, clinicId, appointment.getAppointmentDate(), appointment.getAppointmentTime()) > 0;

        if (slotAlreadyBooked) {

            throw new AppointmentSlotConflictException(
                    "Doctor " + doctorId + " already has an appointment at clinic " + clinicId + " on " + appointment.getAppointmentDate() + " at " + appointment.getAppointmentTime());
        }

        // Set relationships
        appointment.setPatients(patient);
        appointment.setDoctor(doctor);
        appointment.setClinics(clinic);

        // Save appointment
        Appointment savedAppointment = appointmentRepository.save(appointment);

        // Convert entity into DTO
        return appointmentMapper.toDTO(savedAppointment);
    }

    // GET ALL APPOINTMENTS
    @Transactional(readOnly = true)
    public List<AppointmentResponseDTO> getAllAppointments() {

        return appointmentRepository.findAll()
                .stream()
                .map(appointmentMapper::toDTO)
                .toList();
    }




    //Get Appointment By Doctor Id
    @Transactional(readOnly = true)
    public List<AppointmentResponseDTO> getAppointmentsByDoctorId(Long patientId) {

        return appointmentRepository.findByDoctor_IdOrderByAppointmentDateAscAppointmentTimeAsc(patientId)
                .stream().map(appointmentMapper::toDTO).toList();
    }


    // GET APPOINTMENTS BY STATUS
    @Transactional(readOnly = true)
    public List<AppointmentResponseDTO> getAppointmentsByStatus(
            Appointment.AppointmentStatus status) {

        return appointmentRepository.findByStatus(status).stream().map(appointmentMapper::toDTO).toList();
    }



    // GET APPOINTMENTS BY DATE
    @Transactional(readOnly = true)
    public List<AppointmentResponseDTO> getAppointmentsByDate(LocalDate appointmentDate) {

        return appointmentRepository.findByAppointmentDate(appointmentDate)
                .stream().map(appointmentMapper::toDTO).toList();
    }


    //get by clinics id
    public List<AppointmentResponseDTO>findByClinics_Id(Long clinicId){
        return appointmentRepository.findByClinics_IdOrderByAppointmentDateAscAppointmentTimeAsc(clinicId)
                .stream().map(appointmentMapper::toDTO).toList();
    }


    // GET APPOINTMENT BY ID
    @Transactional(readOnly = true)
    public AppointmentResponseDTO getAppointmentById(Long id) {

        Appointment appointment = appointmentRepository.findById(id)
                        .orElseThrow(() -> new AppointmentNotFoundException("Appointment not found with ID: " + id));
        return appointmentMapper.toDTO(appointment);
    }




    @Transactional
    public List<AppointmentResponseDTO> findByPatients_Id(Long patientId) {
        return appointmentRepository.findByPatients_IdOrderByAppointmentDateAscAppointmentTimeAsc(patientId).stream().map(appointmentMapper::toDTO).toList();
    }




    // s   get doctor id and status

    @Transactional
    public List<AppointmentResponseDTO>getDoctorIDStatus(Long doctorId , Appointment.AppointmentStatus status){
     return  appointmentRepository.findByDoctor_IdAndStatusOrderByAppointmentDateAscAppointmentTimeAsc(doctorId , status).stream().map(appointmentMapper::toDTO).toList();
    }


    //get patient id and status
    @Transactional
    public List<AppointmentResponseDTO>findByPatients_IdAndStatus(Long patientId , Appointment.AppointmentStatus status){
        return appointmentRepository.findByPatients_IdAndStatusOrderByAppointmentDateAscAppointmentTimeAsc(patientId , status).stream().map(appointmentMapper::toDTO).toList();
    }


    //get clinic id and status
    @Transactional
    public List<AppointmentResponseDTO>findByClinics_IdAndStatus(Long clinicId , Appointment.AppointmentStatus status){
        return appointmentRepository.findByClinics_IdAndStatusOrderByAppointmentDateAscAppointmentTimeAsc(clinicId , status).stream().map(appointmentMapper::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponseDTO> findByDoctor_IdAndClinics_IdAndAppointmentDate(Long doctorId, Long clinicId, LocalDate appointmentDate) {
        return appointmentRepository.findByDoctor_IdAndClinics_IdAndAppointmentDate(doctorId, clinicId, appointmentDate)
                .stream().map(appointmentMapper::toDTO).toList();
    }



    // DELETE APPOINTMENT
    @Transactional
    public void deleteAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new AppointmentNotFoundException("Appointment not found with ID: " + id));
        appointmentRepository.delete(appointment);
    }

    // UPDATE APPOINTMENT
    @Transactional
    public AppointmentResponseDTO updateAppointment(Long id, AppointmentUpdateRequestDTO request) {

        // 1. Find existing appointment
        Appointment existingAppointment = appointmentRepository.findById(id).orElseThrow(() -> new AppointmentNotFoundException("Appointment not found with ID: " + id));

        Appointment.AppointmentStatus currentStatus = existingAppointment.getStatus();

        Appointment.AppointmentStatus newStatus = request.getStatus();

        // 2. Validate current appointment status
        if (currentStatus == Appointment.AppointmentStatus.CANCELLED) {
            throw new InvalidAppointmentStatusException(
                    "Cancelled appointments cannot be updated");
        }

        if (currentStatus == Appointment.AppointmentStatus.COMPLETED) {
            throw new InvalidAppointmentStatusException(
                    "Completed appointments cannot be updated");
        }

        if (currentStatus == Appointment.AppointmentStatus.NO_SHOW) {
            throw new InvalidAppointmentStatusException(
                    "No-show appointments cannot be updated");
        }

        // 3. Cancellation must use the cancellation API
        if (newStatus == Appointment.AppointmentStatus.CANCELLED) {
            throw new InvalidAppointmentStatusException(
                    "Use the cancellation API to cancel an appointment");
        }

        // 4. Validate status transition
        boolean validTransition = currentStatus == newStatus ||
                (currentStatus == Appointment.AppointmentStatus.BOOKED && newStatus == Appointment.AppointmentStatus.CONFIRMED) ||
                (currentStatus == Appointment.AppointmentStatus.CONFIRMED && (newStatus == Appointment.AppointmentStatus.COMPLETED || newStatus == Appointment.AppointmentStatus.NO_SHOW));

        if (!validTransition) {
            throw new InvalidAppointmentStatusException(
                    "Invalid appointment status transition: "
                            + currentStatus + " to " + newStatus);
        }

        // 5. Check whether appointment date or time has changed
        boolean dateTimeChanged =
                !existingAppointment.getAppointmentDate()
                        .equals(request.getAppointmentDate())
                        ||
                        !existingAppointment.getAppointmentTime()
                                .equals(request.getAppointmentTime());

        if (dateTimeChanged) {

            // Validate future date and time
            LocalDateTime requestedDateTime = LocalDateTime.of(
                    request.getAppointmentDate(),
                    request.getAppointmentTime());

            if (!requestedDateTime.isAfter(LocalDateTime.now())) {
                throw new InvalidAppointmentStatusException(
                        "Appointment date and time must be in the future");
            }

            Long doctorId = existingAppointment.getDoctor().getId();
            Long clinicId = existingAppointment.getClinics().getId();

            // Lock doctor row first
            doctorRepository.findDoctorByIdForUpdate(doctorId).orElseThrow(() -> new DoctorNotFoundException("Doctor not found: " + doctorId));

            // Lock doctor-clinic row second
            DoctorClinic doctorClinic = doctorClinicRepository.findDoctorClinic(doctorId, clinicId).orElseThrow(() -> new DoctorNotAvailableAtClinicException("Doctor is not registered at this clinic"));

            validateWorkingHours(doctorClinic);

            // Prepare proposed appointment for validation
            Appointment availabilityCheck = new Appointment();

            availabilityCheck.setId(existingAppointment.getId());
            availabilityCheck.setDoctor(existingAppointment.getDoctor());
            availabilityCheck.setAppointmentDate(request.getAppointmentDate());
            availabilityCheck.setAppointmentTime(request.getAppointmentTime());

            // Validate 30-minute slot alignment
            validateSlotAlignment(doctorClinic, availabilityCheck);

            // Validate overlapping appointments
            validateOverlappingAppointmentsforUpdate(availabilityCheck);

            // Validate doctor availability
            if (!isDoctorAvailable(doctorClinic, availabilityCheck)) {
                throw new DoctorNotAvailableAtClinicException(
                        "Doctor is not available on "
                                + request.getAppointmentDate()
                                + " at "
                                + request.getAppointmentTime());
            }

            // Validate cross-clinic duplicate booking
            validateDoctorSlotAcrossClinicsForUpdate(availabilityCheck);
        }

        // 6. Update appointment after successful validation
        existingAppointment.setAppointmentDate(request.getAppointmentDate());
        existingAppointment.setAppointmentTime(request.getAppointmentTime());
        existingAppointment.setStatus(newStatus);
        existingAppointment.setReason(request.getReason());

        // 7. Save appointment
        Appointment updatedAppointment =
                appointmentRepository.save(existingAppointment);

        // 8. Convert entity into DTO
        return appointmentMapper.toDTO(updatedAppointment);
    }




    // CANCEL APPOINTMENT
    @Transactional
    public AppointmentResponseDTO cancelAppointment(Long id) {

        Appointment appointment =
                appointmentRepository.findById(id)
                        .orElseThrow(() -> new AppointmentNotFoundException("Appointment not found with ID: " + id));

        if (appointment.getStatus() == Appointment.AppointmentStatus.CANCELLED) {
            throw new InvalidAppointmentStatusException("Appointment is already cancelled");
        }

        if (appointment.getStatus() == Appointment.AppointmentStatus.COMPLETED) {
            throw new InvalidAppointmentStatusException("Completed appointment cannot be cancelled");
        }

        if (appointment.getAppointmentDate().isBefore(LocalDate.now()) ||
           (appointment.getAppointmentDate().isEqual(LocalDate.now()) && appointment.getAppointmentTime().isBefore(LocalTime.now()))) {
            throw new InvalidAppointmentStatusException("Past appointments cannot be cancelled");
        }


        LocalDateTime appointmentDateTime = LocalDateTime.of(appointment.getAppointmentDate(), appointment.getAppointmentTime());
        if (!appointmentDateTime.isAfter(LocalDateTime.now().plusHours(2))) {
            throw new InvalidAppointmentStatusException("Appointments can only be cancelled at least 2 hours in advance");
        }

        appointment.setStatus(Appointment.AppointmentStatus.CANCELLED);

        Appointment cancelledAppointment = appointmentRepository.save(appointment);

        return appointmentMapper.toDTO(cancelledAppointment);
    }



    // VALIDATE WORKING HOURS
    private void validateWorkingHours(DoctorClinic doctorClinic) {

        if (doctorClinic.getStartTime() == null || doctorClinic.getEndTime() == null) {

            throw new DoctorNotAvailableAtClinicException("Doctor working hours are not configured at this clinic");
        }
    }



    // CHECK DOCTOR AVAILABILITY
    private boolean isDoctorAvailable(DoctorClinic doctorClinic, Appointment appointment) {

        LocalTime startTime = doctorClinic.getStartTime().toLocalTime();

        LocalTime endTime = doctorClinic.getEndTime().toLocalTime();

        LocalTime appointmentTime = appointment.getAppointmentTime();

        // End time is exclusive
        if (appointmentTime.isBefore(startTime) || !appointmentTime.isBefore(endTime)) {
            return false;
        }

        // Check available days
        DayOfWeek day = appointment.getAppointmentDate().getDayOfWeek();

        Set<DayOfWeek> availableDays = Set.of(
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY
        );

        return availableDays.contains(day);
    }



    private void validateSlotAlignment(DoctorClinic doctorClinic, Appointment appointment) {

        LocalTime startTime = doctorClinic.getStartTime().toLocalTime();

        LocalTime endTime = doctorClinic.getEndTime().toLocalTime();

        LocalTime appointmentTime = appointment.getAppointmentTime();

        long secondsFromStart = Duration.between(startTime, appointmentTime).getSeconds();

        if (appointmentTime.isBefore(startTime) || !appointmentTime.isBefore(endTime) || secondsFromStart % 1800 != 0 || appointmentTime.getNano() != 0) {
            throw new IllegalArgumentException("Appointment time must align with 30-minute slots");
        }

        if (Duration.between(appointmentTime, endTime).compareTo(Duration.ofMinutes(30)) < 0) {
            throw new IllegalArgumentException("Appointment exceeds doctor's working hours");
        }
    }



    private void validateDoctorSlotAcrossClinics(
            Appointment appointment) {

        Long count = appointmentRepository.countDoctorSlotAcrossClinics(
                appointment.getDoctor().getId(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime()
        );

        if (count > 0) {
            throw new AppointmentSlotConflictException(
                    "Doctor already has an appointment at the requested date and time"
            );
        }
    }


    private void validateDoctorSlotAcrossClinicsForUpdate(
            Appointment appointment) {

        Long count = appointmentRepository.countDoctorSlotAcrossClinicsForUpdate(
                        appointment.getId(), appointment.getDoctor().getId(), appointment.getAppointmentDate(), appointment.getAppointmentTime());

        if (count > 0) {
            throw new AppointmentSlotConflictException("Doctor already has an appointment at the requested date and time");
        }
    }



    private void validateOverlappingAppointments(Appointment appointment) {

        Long doctorId = appointment.getDoctor().getId();

        LocalDate appointmentDate = appointment.getAppointmentDate();

        LocalTime appointmentTime = appointment.getAppointmentTime();

        LocalTime lowerBound = appointmentTime.minusMinutes(30);
        LocalTime upperBound = appointmentTime.plusMinutes(30);

        Long count = appointmentRepository.countOverlappingAppointments(doctorId, appointmentDate, lowerBound, upperBound);

        if (count > 0) {
            throw new AppointmentSlotConflictException(
                    "Doctor already has an overlapping appointment"
            );
        }
    }



    private void validateOverlappingAppointmentsforUpdate(Appointment appointment){
        LocalTime appointmentTime = appointment.getAppointmentTime();

        LocalTime lowerBound = appointmentTime.minusMinutes(30);
        LocalTime upperBound = appointmentTime.plusMinutes(30);

        Long count = appointmentRepository.countOverlappingAppointmentsForUpdate(
                appointment.getId(),
                appointment.getDoctor().getId(),
                appointment.getAppointmentDate(),
                lowerBound,
                upperBound
        );

        if(count>0){
            throw new AppointmentSlotConflictException("Doctor already has an overlapping appointment");
        }
    }


    private boolean isSlotOverlapping(LocalTime requestedTime, Set<LocalTime> bookedSlots) {

        return bookedSlots.stream().anyMatch(bookedTime
           -> Math.abs(Duration.between(bookedTime, requestedTime).toNanos()) < Duration.ofMinutes(30).toNanos()
        );
    }





    //pagination
    @Transactional
    public Page<AppointmentResponseDTO>getAllAppointmentPaginated(int page ,int size ){
        Pageable  pageable = PageRequest.of(page , size);
      return  appointmentRepository.findAllByOrderByAppointmentDateAscAppointmentTimeAsc(pageable).map(appointmentMapper::toDTO);
    }

    //get patient appointment  with pagination

    @Transactional
    public Page<AppointmentResponseDTO>getPatientAppointmentPagination(Long patientId , int page , int size){

        Pageable pagable = PageRequest.of(page, size);

        return appointmentRepository.findByPatients_IdOrderByAppointmentDateAscAppointmentTimeAsc(patientId , pagable).map(appointmentMapper::toDTO);
    }



    //get doctor appointment with pagination
    @Transactional
    public Page<AppointmentResponseDTO>getDoctorAppointmentPagination(Long doctorId , int page , int size){

        Pageable pagable = PageRequest.of(page, size);

        return appointmentRepository.findByDoctor_IdOrderByAppointmentDateAscAppointmentTimeAsc(doctorId , pagable).map(appointmentMapper::toDTO);
    }

    //get clinic appointment with pagination
    @Transactional
    public Page<AppointmentResponseDTO>getClinicAppointmentPagination(Long clinicId , int page , int size){

        Pageable pagable = PageRequest.of(page, size);

        return appointmentRepository.findByClinics_IdOrderByAppointmentDateAscAppointmentTimeAsc(clinicId , pagable).map(appointmentMapper::toDTO);
    }



    @Transactional(readOnly = true)
    public Page<AppointmentResponseDTO> getDoctorAppointmentStatusPagination(Long doctorId, Appointment.AppointmentStatus status, int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        return appointmentRepository.findByDoctor_IdAndStatusOrderByAppointmentDateAscAppointmentTimeAsc(doctorId, status, pageable).map(appointmentMapper::toDTO);
    }


    @Transactional(readOnly = true)
    public Page<AppointmentResponseDTO> getPatientAppointmentStatusPagination(Long patientId, Appointment.AppointmentStatus status, int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        return appointmentRepository.findByPatients_IdAndStatusOrderByAppointmentDateAscAppointmentTimeAsc(patientId, status, pageable).map(appointmentMapper::toDTO);
    }


    @Transactional(readOnly = true)
    public Page<AppointmentResponseDTO> getClinicAppointmentStatusPagination(Long clinicId, Appointment.AppointmentStatus status, int page, int size) {

        Pageable pageable = PageRequest.of(page, size);

        return appointmentRepository.findByClinics_IdAndStatusOrderByAppointmentDateAscAppointmentTimeAsc(clinicId, status, pageable).map(appointmentMapper::toDTO);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponseDTO> getAppointmentsByDateRange(LocalDate startDate, LocalDate endDate) {

        if (startDate.isAfter(endDate)) {throw new IllegalArgumentException("Start date cannot be after end date");}

        return appointmentRepository.findByAppointmentDateBetweenOrderByAppointmentDateAscAppointmentTimeAsc(startDate, endDate)
                .stream().map(appointmentMapper::toDTO).toList();
    }



    @Transactional(readOnly = true)
    public Page<AppointmentResponseDTO> getAppointmentsByDateRangePagination(LocalDate startDate, LocalDate endDate, int page, int size) {

        if (startDate.isAfter(endDate)) {throw new IllegalArgumentException("Start date cannot be after end date");}

        Pageable pageable = PageRequest.of(page, size);

        return appointmentRepository.findByAppointmentDateBetweenOrderByAppointmentDateAscAppointmentTimeAsc(startDate, endDate, pageable).map(appointmentMapper::toDTO);
    }


    @Transactional(readOnly = true)
    public List<AppointmentResponseDTO> getDoctorAppointmentsByDateRange(Long doctorId, LocalDate startDate, LocalDate endDate) {

        if (startDate.isAfter(endDate)) {throw new IllegalArgumentException("Start date cannot be after end date");}

        return appointmentRepository
                .findByDoctor_IdAndAppointmentDateBetweenOrderByAppointmentDateAscAppointmentTimeAsc(doctorId, startDate, endDate).stream().map(appointmentMapper::toDTO).toList();
    }


    @Transactional(readOnly = true)
    public Page<AppointmentResponseDTO> getDoctorAppointmentsByDateRangePagination(
            Long doctorId, LocalDate startDate, LocalDate endDate,
            int page, int size) {

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date");
        }

        Pageable pageable = PageRequest.of(page, size);

        return appointmentRepository
                .findByDoctor_IdAndAppointmentDateBetweenOrderByAppointmentDateAscAppointmentTimeAscIdAsc(
                        doctorId, startDate, endDate, pageable)
                .map(appointmentMapper::toDTO);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponseDTO> getPatientAppointmentsByDateRange(Long patientId, LocalDate startDate, LocalDate endDate) {

        if (startDate.isAfter(endDate)) {throw new IllegalArgumentException("Start date cannot be after end date");}

        return appointmentRepository.findByPatients_IdAndAppointmentDateBetweenOrderByAppointmentDateAscAppointmentTimeAscIdAsc(patientId, startDate, endDate)
                .stream().map(appointmentMapper::toDTO).toList();
    }


    @Transactional(readOnly = true)
    public List<LocalTime> getAvailableSlots(Long doctorId, Long clinicId, LocalDate date) {

        // 1. Validate appointment date
        if (date.isBefore(LocalDate.now())) {throw new IllegalArgumentException("Appointment date cannot be in the past");}

        // 2. Find doctor-clinic registration
        DoctorClinic doctorClinic = doctorClinicRepository.findDoctorClinic(doctorId, clinicId).orElseThrow(() -> new DoctorNotAvailableAtClinicException("Doctor is not registered at this clinic"));

        // 3. Get doctor's working hours
        validateWorkingHours(doctorClinic);

        LocalTime startTime = doctorClinic.getStartTime().toLocalTime();
        LocalTime endTime = doctorClinic.getEndTime().toLocalTime();

        // 4. Get existing appointments except CANCELLED
        List<Appointment> appointments = appointmentRepository.findByDoctor_IdAndAppointmentDateAndStatusNot(doctorId, date, Appointment.AppointmentStatus.CANCELLED);
        // 5. Collect occupied slots
        Set<LocalTime> bookedSlots = appointments.stream().map(Appointment::getAppointmentTime).collect(Collectors.toSet());

        // 6. Generate available slots
        List<LocalTime> availableSlots = new ArrayList<>();

        LocalTime currentSlot = startTime;

        while (currentSlot.isBefore(endTime)) {

            if (currentSlot.plusMinutes(30).isAfter(endTime)) {
                break;
            }

            LocalDateTime slotDateTime =
                    LocalDateTime.of(date, currentSlot);

            Appointment tempAppointment = new Appointment();
            tempAppointment.setAppointmentDate(date);
            tempAppointment.setAppointmentTime(currentSlot);

            if (!isSlotOverlapping(currentSlot, bookedSlots)
                    && slotDateTime.isAfter(LocalDateTime.now())
                    && isDoctorAvailable(doctorClinic, tempAppointment)) {

                availableSlots.add(currentSlot);
            }

            currentSlot = currentSlot.plusMinutes(30);
        }
        return availableSlots;
    }




}
