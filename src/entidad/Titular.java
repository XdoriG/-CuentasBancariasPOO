package entidad;

/**
 * Persona dueña de una cuenta. Valida sus propios datos para que
 * nunca exista un titular con cédula o nombre inválidos.
 */
public class Titular {

    private String cedula;
    private String nombre;

    public Titular(String cedula, String nombre) {
        setCedula(cedula);
        setNombre(nombre);
    }

    /** La cédula debe tener exactamente 10 dígitos numéricos. */
    public static boolean cedulaValida(String cedula) {
        return cedula != null && cedula.matches("\\d{10}");
    }

    public String getCedula() {
        return cedula;
    }

    public final void setCedula(String cedula) {
        if (!cedulaValida(cedula)) {
            throw new IllegalArgumentException("La cédula debe tener exactamente 10 dígitos numéricos.");
        }
        this.cedula = cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public final void setNombre(String nombre) {
        if (nombre == null || nombre.trim().length() < 2) {
            throw new IllegalArgumentException("El nombre debe tener al menos 2 caracteres.");
        }
        this.nombre = nombre.trim();
    }

    @Override
    public String toString() {
        return nombre + " (CI " + cedula + ")";
    }
}
