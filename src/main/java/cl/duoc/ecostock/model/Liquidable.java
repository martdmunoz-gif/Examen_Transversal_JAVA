package cl.duoc.ecostock.model;

/**
 * Comportamiento común de los lotes que se venden con descuento (C3).
 * La implementan PlatoPreparado y ProductoEnvasado.
 */
public interface Liquidable {

    double calcularPorcentajeDescuento();

    boolean esStockCritico();
}