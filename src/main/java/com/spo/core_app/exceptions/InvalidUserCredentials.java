package com.spo.core_app.exceptions;

public class InvalidUserCredentials extends RuntimeException{

    public InvalidUserCredentials(String message){
        super(message);
    }
}
