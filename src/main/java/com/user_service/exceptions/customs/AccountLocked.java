package com.user_service.exceptions.customs;

public class AccountLocked extends RuntimeException {

    public AccountLocked(String message){
        super(message);
    }
}
