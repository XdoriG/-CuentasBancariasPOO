package app;

import banco.Banco;
import entidad.Ahorros;
import entidad.Corriente;
import entidad.Cuenta;
import entidad.Titular;
import excepciones.SaldoInsuficienteException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Scanner;

/**
 * Programa principal con menú por consola.
 * Usa un solo Scanner para toda la aplicación y lee siempre líneas completas,
 * así se evitan los problemas de saltos de línea que tenía la versión anterior.
 */
public class Main {

    private static final Scanner SC = new Scanner(System.in);
    private static final Banco BANCO = new Banco();

    public static void main(String[] args) {
        try {
            ejecutar();
        } catch (NoSuchElementException e) {
            System.out.println("\nSe terminó la entrada de datos. Programa finalizado.");
        }
    }

    private static void ejecutar() {
        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Ingrese la opción: ", 0, 8);
            System.out.println();
            switch (opcion) {
                case 1: crearAhorros(); break;
                case 2: crearCorriente(); break;
                case 3: depositar(); break;
                case 4: retirar(); break;
                case 5: consultar(); break;
                case 6: aplicarAUna(); break;
                case 7: aplicarATodas(); break;
                case 8: listar(); break;
                default: break;
            }
        } while (opcion != 0);
        System.out.println("Gracias por usar el sistema bancario.");
    }

    private static void mostrarMenu() {
        System.out.println("\n========== MENÚ BANCO ==========");
        System.out.println("1. Crear cuenta de ahorros");
        System.out.println("2. Crear cuenta corriente");
        System.out.println("3. Depositar");
        System.out.println("4. Retirar");
        System.out.println("5. Consultar una cuenta");
        System.out.println("6. Aplicar interés/costo a una cuenta");
        System.out.println("7. Aplicar interés/costo a todas las cuentas");
        System.out.println("8. Listar todas las cuentas");
        System.out.println("0. Salir");
    }

    // ---------------- Opciones del menú ----------------

    private static void crearAhorros() {
        System.out.println("--- Nueva cuenta de ahorros ---");
        Titular titular = leerTitular();
        int numero = leerNumeroCuentaNuevo();
        double saldo = leerDecimal("Saldo inicial: ", 0, Double.MAX_VALUE, false);
        double interes = leerDecimal("Interés (%, mayor a 0 y máximo 100): ", 0, 100, true);
        BANCO.agregar(new Ahorros(numero, saldo, titular, interes));
        System.out.println("Cuenta de ahorros creada correctamente.");
    }

    private static void crearCorriente() {
        System.out.println("--- Nueva cuenta corriente ---");
        Titular titular = leerTitular();
        int numero = leerNumeroCuentaNuevo();
        double saldo = leerDecimal("Saldo inicial: ", 0, Double.MAX_VALUE, false);
        double costo = leerDecimal("Costo de operaciones (%, de 0 a 100): ", 0, 100, false);
        double sobregiro = leerDecimal("Límite de sobregiro ($, 0 si no tiene): ", 0, Double.MAX_VALUE, false);
        BANCO.agregar(new Corriente(numero, saldo, titular, costo, sobregiro));
        System.out.println("Cuenta corriente creada correctamente.");
    }

    private static void depositar() {
        Cuenta cuenta = pedirCuentaExistente();
        if (cuenta == null) {
            return;
        }
        double monto = leerDecimal("Monto a depositar: ", 0, Double.MAX_VALUE, true);
        cuenta.depositar(monto);
        System.out.printf("Depósito realizado. Nuevo saldo: $%.2f%n", cuenta.getSaldo());
    }

    private static void retirar() {
        Cuenta cuenta = pedirCuentaExistente();
        if (cuenta == null) {
            return;
        }
        double monto = leerDecimal("Monto a retirar: ", 0, Double.MAX_VALUE, true);
        try {
            cuenta.retirar(monto);
            System.out.printf("Retiro realizado. Nuevo saldo: $%.2f%n", cuenta.getSaldo());
        } catch (SaldoInsuficienteException e) {
            System.out.println("Operación rechazada: " + e.getMessage());
        }
    }

    private static void consultar() {
        Cuenta cuenta = pedirCuentaExistente();
        if (cuenta != null) {
            System.out.println(cuenta);
            System.out.printf("Disponible para retiro: $%.2f%n", cuenta.getDisponible());
        }
    }

    private static void aplicarAUna() {
        Cuenta cuenta = pedirCuentaExistente();
        if (cuenta != null) {
            imprimirMovimiento(cuenta);
        }
    }

    /** Aquí se ve el polimorfismo: la misma llamada hace cosas distintas según la cuenta. */
    private static void aplicarATodas() {
        if (BANCO.getCuentas().isEmpty()) {
            System.out.println("No hay cuentas registradas.");
            return;
        }
        for (Cuenta cuenta : BANCO.getCuentas()) {
            imprimirMovimiento(cuenta);
        }
    }

    private static void imprimirMovimiento(Cuenta cuenta) {
        double movimiento = cuenta.calcularPorcentaje();
        System.out.printf("Cuenta #%d (%s) - %s aplicado: %+.2f"
                + " | Nuevo saldo: $%.2f%n",
                cuenta.getNumero(), cuenta.getTipo(),
                cuenta.getConceptoPorcentaje(), movimiento, cuenta.getSaldo());
    }

    private static void listar() {
        List<Cuenta> cuentas = BANCO.getCuentas();
        if (cuentas.isEmpty()) {
            System.out.println("No hay cuentas registradas.");
            return;
        }
        for (Cuenta cuenta : cuentas) {
            System.out.println(cuenta);
        }
        System.out.printf("Total de cuentas: %d | Saldo total: $%.2f%n", cuentas.size(), BANCO.getSaldoTotal());
    }

    // ---------------- Lectura de datos con validación ----------------

    private static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return SC.nextLine().trim();
    }

    private static int leerEntero(String mensaje, int min, int max) {
        while (true) {
            String texto = leerTexto(mensaje);
            try {
                int valor = Integer.parseInt(texto);
                if (valor >= min && valor <= max) {
                    return valor;
                }
                System.out.println("Error: ingrese un número entre " + min + " y " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Error: ingrese un número entero válido.");
            }
        }
    }

    /**
     * Lee un número decimal (acepta coma o punto) dentro de un rango.
     * @param minExclusivo true si el mínimo no está permitido (mayor a min).
     */
    private static double leerDecimal(String mensaje, double min, double max, boolean minExclusivo) {
        while (true) {
            String texto = leerTexto(mensaje).replace(',', '.');
            try {
                double valor = Double.parseDouble(texto);
                boolean sobreMinimo = minExclusivo ? valor > min : valor >= min;
                if (!Double.isNaN(valor) && !Double.isInfinite(valor) && sobreMinimo && valor <= max) {
                    return valor;
                }
                System.out.println(mensajeRango(min, max, minExclusivo));
            } catch (NumberFormatException e) {
                System.out.println("Error: ingrese un número válido.");
            }
        }
    }

    /** Arma un mensaje de error que explica el rango permitido. */
    private static String mensajeRango(double min, double max, boolean minExclusivo) {
        String inferior = (minExclusivo ? "mayor a " : "mayor o igual a ") + formatear(min);
        if (max == Double.MAX_VALUE) {
            return "Error: el valor debe ser " + inferior + ".";
        }
        return "Error: el valor debe ser " + inferior + " y menor o igual a " + formatear(max) + ".";
    }

    private static String formatear(double valor) {
        return valor == Math.rint(valor) ? String.valueOf((long) valor) : String.valueOf(valor);
    }

    private static Titular leerTitular() {
        String cedula = leerTexto("Cédula del titular (10 dígitos): ");
        while (!Titular.cedulaValida(cedula)) {
            System.out.println("Error: la cédula debe tener exactamente 10 dígitos numéricos.");
            cedula = leerTexto("Cédula del titular (10 dígitos): ");
        }
        String nombre = leerTexto("Nombre del titular: ");
        while (nombre.length() < 2) {
            System.out.println("Error: el nombre debe tener al menos 2 caracteres.");
            nombre = leerTexto("Nombre del titular: ");
        }
        return new Titular(cedula, nombre);
    }

    private static int leerNumeroCuentaNuevo() {
        while (true) {
            int numero = leerEntero("Número de cuenta (mayor a 0): ", 1, Integer.MAX_VALUE);
            if (BANCO.buscar(numero).isPresent()) {
                System.out.println("Error: ya existe una cuenta con ese número.");
            } else {
                return numero;
            }
        }
    }

    /** Pide un número de cuenta y la busca; devuelve null si no hay cuentas o no existe. */
    private static Cuenta pedirCuentaExistente() {
        if (BANCO.getCuentas().isEmpty()) {
            System.out.println("No hay cuentas registradas. Cree una primero.");
            return null;
        }
        int numero = leerEntero("Número de cuenta: ", 1, Integer.MAX_VALUE);
        Optional<Cuenta> cuenta = BANCO.buscar(numero);
        if (!cuenta.isPresent()) {
            System.out.println("Error: no existe la cuenta #" + numero + ".");
            return null;
        }
        return cuenta.get();
    }
}
