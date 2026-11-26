package cl.ejemplo.tienda;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Lógica de negocio: aplica descuento e IVA a un monto. */
public final class PriceCalculator {

    public static final BigDecimal IVA = new BigDecimal("0.19");

    private PriceCalculator() { }

    /**
     * @param monto     monto neto (>= 0)
     * @param descuento porcentaje de descuento entre 0 y 100
     * @return total con descuento e IVA, redondeado a 2 decimales
     */
    public static BigDecimal total(BigDecimal monto, BigDecimal descuento) {
        if (monto == null || descuento == null) {
            throw new IllegalArgumentException("Los parámetros no pueden ser nulos");
        }
        if (monto.signum() < 0) {
            throw new IllegalArgumentException("El monto no puede ser negativo");
        }
        if (descuento.signum() < 0 || descuento.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 100");
        }
        BigDecimal factor = BigDecimal.ONE.subtract(descuento.divide(BigDecimal.valueOf(100)));
        return monto.multiply(factor).multiply(BigDecimal.ONE.add(IVA))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
