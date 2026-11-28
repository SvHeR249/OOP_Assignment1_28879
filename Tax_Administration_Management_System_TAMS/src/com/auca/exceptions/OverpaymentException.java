package com.auca.exceptions;

public class OverpaymentException extends Exception{
    public OverpaymentException(String message){
        super(message);
    }
}
