package entidad;

import java.util.Locale;

/**
 * Cuenta de ahorros: gana un interés (en porcentaje) sobre su saldo
 * y no permite quedar en negativo.
 */
public class Ahorros extends Cuenta {

    private double interes; // porcentaje, por ejemplo 5 = 5 %

    public Ahorros(int numero, double saldoInicial, Titular titular, double interes) {
        super(numero, saldoInicial, titular);
        setInteres(interes);
    }

    public double getInteres() {
        return interes;
    }

    public final void setInteres(double interes) {
        if (Double.isNaN(interes) || interes <= 0 || interes > 100) {
            throw new IllegalArgumentException("El interés debe ser mayor a 0 y máximo 100.");
        }
        this.interes = interes;
    }

    @Override
    public String getTipo() {
        return "Ahorros";
    }

    @Override
    public String getConceptoPorcentaje() {
        return "Interés";
    }

    @Override
    public double calcularPorcentaje() {
        double ganancia = getSaldo() * interes / 100;
        ajustarSaldo(ganancia);
        return ganancia;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(Locale.US, " | Interés: %.2f%%", interes);
    }
}
