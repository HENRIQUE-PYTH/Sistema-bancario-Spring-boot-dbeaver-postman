package br.com.bank.api.exceptions;

import java.math.BigDecimal;

public class ValorInvalidoException extends RuntimeException{
    public ValorInvalidoException(String msg){
        super("Valor inválido, o valor "
                + msg + " e negativo, os valores em Saque ou Depósito tem que ser positivo");
    }
}
