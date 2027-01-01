
package com.example.mapper;

import com.example.dto.AppointmentResponseDTO;
import com.example.entity.Appointment;
import org.springframework.stereotype.Component;

@Component
public class AppointmentMapper {

    public AppointmentResponseDTO toDTO(Appointment appointment) {

        AppointmentResponseDTO.PatientSummaryDTO patient = new AppointmentResponseDTO.PatientSummaryDTO(
                        appointment.getPatients().getId(),
                        appointment.getPatients().getUser().getName()
                );

        AppointmentResponseDTO.DoctorSummaryDTO doctor = new AppointmentResponseDTO.DoctorSummaryDTO(
                        appointment.getDoctor().getId(),
                        appointment.getDoctor().getUser().getName(),
                        appointment.getDoctor().getSpecialization()
                );

        AppointmentResponseDTO.ClinicSummaryDTO clinic = new AppointmentResponseDTO.ClinicSummaryDTO(
                        appointment.getClinics().getId(),
                        appointment.getClinics().getClinicName(),
                        appointment.getClinics().getAddress()
                );

        return new AppointmentResponseDTO(
                appointment.getId(),
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime(),
                appointment.getStatus(),
                appointment.getReason(),
                appointment.getCreatedAt(),
                patient,
                doctor,
                clinic
        );
    }
}
