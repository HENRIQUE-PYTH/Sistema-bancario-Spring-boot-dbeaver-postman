package br.com.bank.api.exceptions;

import java.math.BigDecimal;

public class SaldoInsuficienteException extends RuntimeException{
    public SaldoInsuficienteException(BigDecimal saldo, BigDecimal valor) {
        super("Saldo insuficiente. Saldo atual: " + saldo + ", valor solicitado: " + valor);
    }
}

