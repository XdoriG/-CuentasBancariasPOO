package app;

import banco.Banco;
import entidad.Ahorros;
import entidad.Corriente;
import entidad.Cuenta;
import entidad.Titular;
import excepciones.SaldoInsuficienteException;

/**
 * Pruebas automáticas sencillas (sin librerías externas).
 * Cada prueba imprime OK o FALLO y al final se muestra el resumen.
 */
public class PruebasAutomaticas {

    private static int correctas = 0;
    private static int fallidas = 0;

    private static void verificar(String descripcion, boolean condicion) {
        if (condicion) {
            correctas++;
            System.out.println("[OK]    " + descripcion);
        } else {
            fallidas++;
            System.out.println("[FALLO] " + descripcion);
        }
    }

    private static boolean igual(double a, double b) {
        return Math.abs(a - b) < 0.0001;
    }

    public static void main(String[] args) throws Exception {
        Titular t = new Titular("1234567890", "Jhair Imbaquingo");

        System.out.println("=== Cuenta de ahorros ===");
        Ahorros ah = new Ahorros(1, 1000, t, 5);
        ah.calcularPorcentaje();
        verificar("Interés del 5% sobre 1000 deja el saldo en 1050", igual(ah.getSaldo(), 1050));
        ah.depositar(200);
        verificar("Depositar 200 deja el saldo en 1250", igual(ah.getSaldo(), 1250));
        ah.retirar(300);
        verificar("Retirar 300 deja el saldo en 950", igual(ah.getSaldo(), 950));
        boolean rechazo = false;
        try {
            ah.retirar(5000);
        } catch (SaldoInsuficienteException e) {
            rechazo = true;
        }
        verificar("Retirar más del saldo lanza SaldoInsuficienteException", rechazo);
        verificar("Tras el retiro rechazado el saldo no cambia", igual(ah.getSaldo(), 950));
        verificar("Depositar un monto negativo es rechazado", lanzaIAE(() -> ah.depositar(-10)));

        System.out.println("\n=== Cuenta corriente ===");
        Corriente co = new Corriente(2, 1000, t, 10, 0);
        co.calcularPorcentaje();
        verificar("Costo del 10% sobre 1000 deja el saldo en 900", igual(co.getSaldo(), 900));

        Corriente sob = new Corriente(3, 100, t, 2, 200);
        verificar("Con saldo 100 y sobregiro 200 se puede disponer de 300", igual(sob.getDisponible(), 300));
        sob.retirar(250);
        verificar("Retirar 250 con sobregiro deja saldo en -150", igual(sob.getSaldo(), -150));
        verificar("Con saldo negativo el costo de operaciones no cobra nada", igual(sob.calcularPorcentaje(), 0));
        boolean pasoLimite = false;
        try {
            sob.retirar(100);
        } catch (SaldoInsuficienteException e) {
            pasoLimite = true;
        }
        verificar("No se puede superar el límite de sobregiro", pasoLimite);

        System.out.println("\n=== Titular y banco ===");
        verificar("Cédula con letras o menos de 10 dígitos es rechazada",
                lanzaIAE(() -> new Titular("12345", "Ana")) && lanzaIAE(() -> new Titular("12345abcde", "Ana")));
        verificar("Nombre vacío es rechazado", lanzaIAE(() -> new Titular("1234567890", " ")));
        verificar("Saldo inicial negativo es rechazado", lanzaIAE(() -> new Ahorros(9, -1, t, 5)));

        Banco banco = new Banco();
        banco.agregar(new Ahorros(10, 1000, t, 5));
        banco.agregar(new Corriente(20, 1000, t, 10, 100));
        verificar("No se permiten dos cuentas con el mismo número",
                lanzaIAE(() -> banco.agregar(new Ahorros(10, 1, t, 5))));
        verificar("Buscar una cuenta existente la encuentra", banco.buscar(20).isPresent());
        verificar("Buscar una cuenta inexistente devuelve vacío", !banco.buscar(99).isPresent());

        System.out.println("\n=== Polimorfismo ===");
        for (Cuenta c : banco.getCuentas()) {
            c.calcularPorcentaje();
        }
        verificar("La misma llamada sube la de ahorros (1050) ...", igual(banco.buscar(10).get().getSaldo(), 1050));
        verificar("... y baja la corriente (900)", igual(banco.buscar(20).get().getSaldo(), 900));

        System.out.println("\nResumen: " + correctas + " correctas, " + fallidas + " fallidas.");
        if (fallidas > 0) {
            System.exit(1);
        }
    }

    private interface Accion {
        void ejecutar();
    }

    private static boolean lanzaIAE(Accion accion) {
        try {
            accion.ejecutar();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }
}
