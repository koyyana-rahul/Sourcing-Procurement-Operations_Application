package com.spo.core_app.exceptions;

public class UnauthorisedUser extends RuntimeException{

    public UnauthorisedUser(String message){
        super(message);
    }

}
