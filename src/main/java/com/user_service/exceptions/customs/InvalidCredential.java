package com.user_service.exceptions.customs;

public class InvalidCredential extends  RuntimeException{

    public InvalidCredential(String message){
        super((message));
    }
}
