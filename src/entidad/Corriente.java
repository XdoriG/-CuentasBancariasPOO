package entidad;

import java.util.Locale;

/**
 * Cuenta corriente: cobra un costo de operaciones (en porcentaje sobre el
 * saldo positivo) y permite un sobregiro hasta un límite definido.
 */
public class Corriente extends Cuenta {

    private double costoOperaciones; // porcentaje
    private double limiteSobregiro;  // dinero extra que se puede retirar por encima del saldo

    public Corriente(int numero, double saldoInicial, Titular titular,
                     double costoOperaciones, double limiteSobregiro) {
        super(numero, saldoInicial, titular);
        setCostoOperaciones(costoOperaciones);
        setLimiteSobregiro(limiteSobregiro);
    }

    public double getCostoOperaciones() {
        return costoOperaciones;
    }

    public final void setCostoOperaciones(double costoOperaciones) {
        if (Double.isNaN(costoOperaciones) || costoOperaciones < 0 || costoOperaciones > 100) {
            throw new IllegalArgumentException("El costo de operaciones debe estar entre 0 y 100.");
        }
        this.costoOperaciones = costoOperaciones;
    }

    public double getLimiteSobregiro() {
        return limiteSobregiro;
    }

    public final void setLimiteSobregiro(double limiteSobregiro) {
        if (Double.isNaN(limiteSobregiro) || limiteSobregiro < 0) {
            throw new IllegalArgumentException("El límite de sobregiro no puede ser negativo.");
        }
        this.limiteSobregiro = limiteSobregiro;
    }

    /** En la corriente se puede retirar el saldo más el sobregiro autorizado. */
    @Override
    public double getDisponible() {
        return getSaldo() + limiteSobregiro;
    }

    @Override
    public String getTipo() {
        return "Corriente";
    }

    @Override
    public String getConceptoPorcentaje() {
        return "Costo de operaciones";
    }

    @Override
    public double calcularPorcentaje() {
        if (getSaldo() <= 0) {
            return 0; // si no hay saldo positivo no hay nada que cobrar
        }
        double cargo = getSaldo() * costoOperaciones / 100;
        ajustarSaldo(-cargo);
        return -cargo;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(Locale.US,
                " | Costo operaciones: %.2f%% | Sobregiro permitido: $%.2f",
                costoOperaciones, limiteSobregiro);
    }
}
