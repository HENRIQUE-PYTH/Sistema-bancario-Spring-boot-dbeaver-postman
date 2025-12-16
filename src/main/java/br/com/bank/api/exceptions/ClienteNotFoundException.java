package br.com.bank.api.exceptions;

public class ClienteNotFoundException extends RuntimeException{
    public ClienteNotFoundException(String msg){
        super(msg);
    }
}
