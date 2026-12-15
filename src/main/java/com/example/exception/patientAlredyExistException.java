package com.example.exception;

public class patientAlredyExistException extends RuntimeException {

    public patientAlredyExistException(String message){
        super(message);
    }

}
