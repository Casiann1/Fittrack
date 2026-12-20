package com.fittrack.exception;

public class FitnessDomainException extends RuntimeException{

    public FitnessDomainException(String message){
        super(message);
    }

    public FitnessDomainException(String message,Throwable cause){
        super(message,cause);
    }
}