package org.example.bankproject.exception;

public class InsufficientBalanceException extends RuntimeException{
    public InsufficientBalanceException (String message){
        super(message);
    }
}
