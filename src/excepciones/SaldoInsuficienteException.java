package excepciones;

import java.util.Locale;

/**
 * Excepción verificada que se lanza cuando se intenta retirar más dinero
 * del que la cuenta permite (saldo disponible o saldo + sobregiro).
 */
public class SaldoInsuficienteException extends Exception {

    private static final long serialVersionUID = 1L;

    private final double disponible;
    private final double solicitado;

    public SaldoInsuficienteException(double disponible, double solicitado) {
        super(String.format(Locale.US,
                "Fondos insuficientes: disponible $%.2f, solicitado $%.2f",
                disponible, solicitado));
        this.disponible = disponible;
        this.solicitado = solicitado;
    }

    public double getDisponible() {
        return disponible;
    }

    public double getSolicitado() {
        return solicitado;
    }
}
