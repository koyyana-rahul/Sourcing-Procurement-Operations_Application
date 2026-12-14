package com.spo.core_app.exceptions;

public class NotRegisteredUser extends RuntimeException{
    public NotRegisteredUser(String message){
        super(message);
    }
}
