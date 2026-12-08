package cl.duoc.ecostock.model;

/**
 * Tipo 2: producto sellado de cafetería (sándwich, lácteo, snack o repostería).
 */
public class ProductoEnvasado extends AlimentoRescatado implements Liquidable {

    public static final String TIPO = "Producto envasado";
    public static final String[] CATEGORIAS = {"Sándwich", "Repostería", "Lácteo", "Bebestible"};
    public static final int DIAS_MINIMOS = 0;
    public static final int DIAS_MAXIMOS = 5;
    private static final double DESCUENTO_VENCE_HOY = 0.60;
    private static final double DESCUENTO_VENCE_PRONTO = 0.35;
    private static final double DESCUENTO_NORMAL = 0.15;

    private String categoria;
    private int diasMargen;

    public ProductoEnvasado(String codigo, String nombre, int precioBase, int cantidad, int horasRestantes,
                            LocalConcesion local, String categoria, int diasMargen) {
        super(codigo, nombre, precioBase, cantidad, horasRestantes, local);
        setCategoria(categoria);
        setDiasMargen(diasMargen);
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        if (!estaEnLista(categoria, CATEGORIAS)) {
            throw new IllegalArgumentException("La categoría debe ser Sándwich, Repostería, Lácteo o Bebestible.");
        }
        this.categoria = categoria;
    }

    public int getDiasMargen() {
        return diasMargen;
    }

    public void setDiasMargen(int diasMargen) {
        if (diasMargen < DIAS_MINIMOS || diasMargen > DIAS_MAXIMOS) {
            throw new IllegalArgumentException("Los días de margen antes del vencimiento deben estar entre 0 y 5.");
        }
        this.diasMargen = diasMargen;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPorcentajeDescuento() {
        if (diasMargen == 0) {
            return DESCUENTO_VENCE_HOY;
        } else if (diasMargen <= 2) {
            return DESCUENTO_VENCE_PRONTO;
        } else {
            return DESCUENTO_NORMAL;
        }
    }

    @Override
    public boolean esStockCritico() {
        return getCantidad() <= STOCK_CRITICO;
    }

    @Override
    public double calcularPrecioFinal() {
        return getPrecioBase() * (1 - calcularPorcentajeDescuento());
    }
}