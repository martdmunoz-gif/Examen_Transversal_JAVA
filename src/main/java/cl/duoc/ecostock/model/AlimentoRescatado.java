package cl.duoc.ecostock.model;

/*
 * Diferencias entre Java (orientado a objetos) y Python (IE 1.1.1 y 1.1.2):
 *
 * 1. Tipado: Java es de tipado estático; cada variable declara su tipo
 *    (int cantidad, String nombre) y no puede cambiarlo. En Python el tipo
 *    se decide al ejecutar y una variable puede pasar de número a texto.
 * 2. Declaración de variables: en Java toda variable se declara con su tipo
 *    antes de usarse; en Python basta con asignarle un valor.
 * 3. Ciclo de ejecución: Java se compila primero (javac) y luego se ejecuta;
 *    Python se interpreta línea por línea mientras corre.
 *
 * Gracias al tipado estático, si escribo cantidad = "diez" el compilador
 * marca el error ANTES de ejecutar el programa. En Python ese error
 * recién aparecería cuando el programa llega a esa línea.
 */

/**
 * Lote de alimento rescatado (C1). Es abstracta: no existe un "alimento"
 * genérico, solo PlatoPreparado o ProductoEnvasado.
 */
public abstract class AlimentoRescatado {

    public static final int PRECIO_MINIMO = 500;
    public static final int PRECIO_MAXIMO = 15000;
    public static final int CANTIDAD_MINIMA = 1;
    public static final int CANTIDAD_MAXIMA = 50;
    public static final int HORAS_MINIMAS = 1;
    public static final int HORAS_MAXIMAS = 12;
    public static final int STOCK_CRITICO = 3;
    public static final String[] ESTADOS = {"Disponible", "Últimas unidades", "Agotado", "Retirado"};

    private int id;
    private final String codigo;
    private String nombre;
    private int precioBase;
    private int cantidad;
    private int horasRestantes;
    private String estado;
    private LocalConcesion local;

    protected AlimentoRescatado(String codigo, String nombre, int precioBase, int cantidad,
                                int horasRestantes, LocalConcesion local) {
        this.codigo = validarCodigo(codigo);
        setNombre(nombre);
        setPrecioBase(precioBase);
        setCantidad(cantidad);
        setHorasRestantes(horasRestantes);
        setLocal(local);
        this.estado = ESTADOS[0];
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

    // El código no tiene setter: no puede modificarse una vez registrado (C5).
    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public int getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(int precioBase) {
        if (precioBase < PRECIO_MINIMO || precioBase > PRECIO_MAXIMO) {
            throw new IllegalArgumentException("El precio base debe estar entre $500 y $15.000.");
        }
        this.precioBase = precioBase;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        if (cantidad < CANTIDAD_MINIMA || cantidad > CANTIDAD_MAXIMA) {
            throw new IllegalArgumentException("La cantidad de unidades debe estar entre 1 y 50.");
        }
        this.cantidad = cantidad;
    }

    public int getHorasRestantes() {
        return horasRestantes;
    }

    public void setHorasRestantes(int horasRestantes) {
        if (horasRestantes < HORAS_MINIMAS || horasRestantes > HORAS_MAXIMAS) {
            throw new IllegalArgumentException("Las horas restantes para el cierre deben estar entre 1 y 12.");
        }
        this.horasRestantes = horasRestantes;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (!estaEnLista(estado, ESTADOS)) {
            throw new IllegalArgumentException("Estado no válido: debe ser Disponible, Últimas unidades, Agotado o Retirado.");
        }
        this.estado = estado;
    }

    public LocalConcesion getLocal() {
        return local;
    }

    public void setLocal(LocalConcesion local) {
        if (local == null) {
            throw new IllegalArgumentException("Debe seleccionar el local al que pertenece el lote.");
        }
        this.local = local;
    }

    // Pasa al siguiente estado del orden (C6). Desde Retirado ya no se puede avanzar.
    public void avanzarEstado() {
        for (int i = 0; i < ESTADOS.length; i++) {
            if (ESTADOS[i].equals(estado)) {
                if (i == ESTADOS.length - 1) {
                    throw new IllegalStateException("El lote ya está retirado y no puede avanzar de estado.");
                }
                estado = ESTADOS[i + 1];
                return;
            }
        }
    }

    public boolean estaRetirado() {
        return estado.equals(ESTADOS[ESTADOS.length - 1]);
    }

    // Sobrecarga (IE 1.2.3): mismo nombre que el método abstracto, pero recibe
    // la cantidad de unidades y devuelve el precio total de esas unidades.
    public double calcularPrecioFinal(int unidades) {
        if (unidades < 1 || unidades > cantidad) {
            throw new IllegalArgumentException("Las unidades deben estar entre 1 y " + cantidad + ".");
        }
        return calcularPrecioFinal() * unidades;
    }

    // Revisa que una opción pertenezca a una lista cerrada (C7).
    protected static boolean estaEnLista(String valor, String[] opciones) {
        if (valor == null) {
            return false;
        }
        for (String opcion : opciones) {
            if (opcion.equals(valor)) {
                return true;
            }
        }
        return false;
    }

    // Valida el formato AAA-0000: tres letras mayúsculas, guion y cuatro dígitos (C5).
    private String validarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código del lote no puede estar vacío.");
        }
        String limpio = codigo.trim().toUpperCase();
        boolean valido = limpio.length() == 8;
        for (int i = 0; valido && i < limpio.length(); i++) {
            char c = limpio.charAt(i);
            if (i < 3) {
                valido = c >= 'A' && c <= 'Z';
            } else if (i == 3) {
                valido = c == '-';
            } else {
                valido = c >= '0' && c <= '9';
            }
        }
        if (!valido) {
            throw new IllegalArgumentException("El código debe tener el formato AAA-0000 (ej: CAS-1024).");
        }
        return limpio;
    }

    public abstract String getTipo();

    // Valor calculado (C2): precio final por unidad. Cada tipo lo calcula a su manera.
    public abstract double calcularPrecioFinal();
}
