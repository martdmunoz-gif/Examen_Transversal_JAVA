package cl.duoc.ecostock.model;

/**
 * Local de la sede (casino, cafetería o kiosco) que tiene lotes asociados (C4).
 * Un LocalConcesion puede tener muchos AlimentoRescatado (relación 1 a muchos).
 */
public class LocalConcesion {

    public static final int PABELLON_MINIMO = 1;
    public static final int PABELLON_MAXIMO = 10;

    private int id;
    private String rut;
    private String nombre;
    private int pabellon;
    private String correo;

    public LocalConcesion(String rut, String nombre, int pabellon, String correo) {
        setRut(rut);
        setNombre(nombre);
        setPabellon(pabellon);
        setCorreo(correo);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT del concesionario no puede estar vacío.");
        }
        String limpio = rut.trim().toUpperCase();
        if (!rutValido(limpio)) {
            throw new IllegalArgumentException("El RUT debe tener el formato XX.XXX.XXX-X (ej: 76.543.210-K).");
        }
        this.rut = limpio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del local no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public int getPabellon() {
        return pabellon;
    }

    public void setPabellon(int pabellon) {
        if (pabellon < PABELLON_MINIMO || pabellon > PABELLON_MAXIMO) {
            throw new IllegalArgumentException("El pabellón debe estar entre 1 y 10.");
        }
        this.pabellon = pabellon;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new IllegalArgumentException("El correo de contacto no puede estar vacío.");
        }
        if (!correo.contains("@")) {
            throw new IllegalArgumentException("El correo debe contener @ (ej: casino@duocuc.cl).");
        }
        this.correo = correo.trim();
    }

    // Revisa carácter por carácter el formato XX.XXX.XXX-X
    private boolean rutValido(String rut) {
        if (rut.length() != 12) {
            return false;
        }
        for (int i = 0; i < rut.length(); i++) {
            char c = rut.charAt(i);
            if (i == 2 || i == 6) {
                if (c != '.') {
                    return false;
                }
            } else if (i == 10) {
                if (c != '-') {
                    return false;
                }
            } else if (i == 11) {
                if (!((c >= '0' && c <= '9') || c == 'K')) {
                    return false;
                }
            } else {
                if (c < '0' || c > '9') {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
