package duts.modelo;

import duts.excepciones.SaldoInsuficienteException;

/** Contrato de toda entidad que maneja un saldo en DUTS. */
public interface CuentaDuts {
    long getSaldo();
    void acreditar(long monto);
    void debitar(long monto) throws SaldoInsuficienteException;
}
