package entidad;

import excepciones.SaldoInsuficienteException;
import java.util.Locale;

/**
 * Clase abstracta base de todas las cuentas bancarias.
 *
 * Aquí vive lo que es común a cualquier cuenta (número, saldo, titular,
 * depositar y retirar). Lo que cambia según el tipo de cuenta queda como
 * método abstracto o sobrescribible en las clases hijas (polimorfismo).
 */
public abstract class Cuenta {

    private final int numero;
    private double saldo;
    private final Titular titular;

    protected Cuenta(int numero, double saldoInicial, Titular titular) {
        if (numero <= 0) {
            throw new IllegalArgumentException("El número de cuenta debe ser mayor a cero.");
        }
        if (saldoInicial < 0) {
            throw new IllegalArgumentException("El saldo inicial no puede ser negativo.");
        }
        if (titular == null) {
            throw new IllegalArgumentException("La cuenta debe tener un titular.");
        }
        this.numero = numero;
        this.saldo = saldoInicial;
        this.titular = titular;
    }

    // ----- Métodos que cada tipo de cuenta implementa a su manera -----

    /** Nombre del tipo de cuenta ("Ahorros", "Corriente"). */
    public abstract String getTipo();

    /** Nombre del concepto que aplica la cuenta ("Interés", "Costo de operaciones"). */
    public abstract String getConceptoPorcentaje();

    /**
     * Aplica el porcentaje propio de la cuenta (interés o costo) al saldo.
     * @return el movimiento realizado: positivo si acredita, negativo si debita.
     */
    public abstract double calcularPorcentaje();

    // ----- Operaciones comunes -----

    public void depositar(double monto) {
        validarMonto(monto);
        saldo += monto;
    }

    public void retirar(double monto) throws SaldoInsuficienteException {
        validarMonto(monto);
        if (monto > getDisponible()) {
            throw new SaldoInsuficienteException(getDisponible(), monto);
        }
        saldo -= monto;
    }

    /** Dinero que realmente se puede retirar. Las cuentas hijas pueden ampliarlo. */
    public double getDisponible() {
        return saldo;
    }

    /** Solo las cuentas hijas pueden modificar el saldo por intereses o costos. */
    protected void ajustarSaldo(double variacion) {
        saldo += variacion;
    }

    private static void validarMonto(double monto) {
        if (Double.isNaN(monto) || Double.isInfinite(monto) || monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a cero.");
        }
    }

    public int getNumero() {
        return numero;
    }

    public double getSaldo() {
        return saldo;
    }

    public Titular getTitular() {
        return titular;
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s #%d | Titular: %s | Saldo: $%.2f",
                getTipo(), numero, titular, saldo);
    }
}
