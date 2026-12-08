package cl.duoc.ecostock.model;

/**
 * Tipo 1: comida elaborada del día en el casino.
 */
public class PlatoPreparado extends AlimentoRescatado implements Liquidable {

    public static final String TIPO = "Plato preparado";
    public static final String[] DIETAS = {"Tradicional", "Vegetariana", "Vegana", "Hipocalórica"};
    private static final double DESCUENTO_CIERRE = 0.50;
    private static final double DESCUENTO_NORMAL = 0.25;
    private static final int HORAS_CIERRE = 2;
    private static final int REBAJA_SIN_CALENTADO = 300;

    private String tipoDieta;
    private boolean requiereCalentado;

    public PlatoPreparado(String codigo, String nombre, int precioBase, int cantidad, int horasRestantes,
                          LocalConcesion local, String tipoDieta, boolean requiereCalentado) {
        super(codigo, nombre, precioBase, cantidad, horasRestantes, local);
        setTipoDieta(tipoDieta);
        this.requiereCalentado = requiereCalentado;
    }

    public String getTipoDieta() {
        return tipoDieta;
    }

    public void setTipoDieta(String tipoDieta) {
        if (!estaEnLista(tipoDieta, DIETAS)) {
            throw new IllegalArgumentException("El tipo de dieta debe ser Tradicional, Vegetariana, Vegana o Hipocalórica.");
        }
        this.tipoDieta = tipoDieta;
    }

    public boolean isRequiereCalentado() {
        return requiereCalentado;
    }

    public void setRequiereCalentado(boolean requiereCalentado) {
        this.requiereCalentado = requiereCalentado;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPorcentajeDescuento() {
        if (getHorasRestantes() <= HORAS_CIERRE) {
            return DESCUENTO_CIERRE;
        }
        return DESCUENTO_NORMAL;
    }

    @Override
    public boolean esStockCritico() {
        return getCantidad() <= STOCK_CRITICO;
    }

    @Override
    public double calcularPrecioFinal() {
        double precio = getPrecioBase() * (1 - calcularPorcentajeDescuento());
        if (!requiereCalentado) {
            precio -= REBAJA_SIN_CALENTADO;
        }
        if (precio < 0) {
            precio = 0;
        }
        return precio;
    }
}