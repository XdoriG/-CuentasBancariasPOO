package banco;

import entidad.Cuenta;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Administra la colección de cuentas. Trabaja siempre con el tipo
 * abstracto Cuenta, así que sirve para ahorros, corrientes o cualquier
 * tipo nuevo que se agregue después.
 */
public class Banco {

    private final List<Cuenta> cuentas = new ArrayList<Cuenta>();

    /** Agrega una cuenta; no permite números de cuenta repetidos. */
    public void agregar(Cuenta cuenta) {
        if (buscar(cuenta.getNumero()).isPresent()) {
            throw new IllegalArgumentException(
                    "Ya existe una cuenta con el número " + cuenta.getNumero() + ".");
        }
        cuentas.add(cuenta);
    }

    public Optional<Cuenta> buscar(int numero) {
        for (Cuenta c : cuentas) {
            if (c.getNumero() == numero) {
                return Optional.of(c);
            }
        }
        return Optional.empty();
    }

    public List<Cuenta> getCuentas() {
        return Collections.unmodifiableList(cuentas);
    }

    public double getSaldoTotal() {
        double total = 0;
        for (Cuenta c : cuentas) {
            total += c.getSaldo();
        }
        return total;
    }
}
