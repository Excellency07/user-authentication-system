package com.backend.account_management_system.exception;

public class AppAccountNotFoundException extends RuntimeException{

    public AppAccountNotFoundException(String message) {
        super(message);
    }

}
