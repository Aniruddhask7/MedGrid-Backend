package com.example.exception;

public class DoctorNotAvailableAtClinicException extends RuntimeException {
    public DoctorNotAvailableAtClinicException(String message) {
        super(message);
    }
}
