package cl.ejemplo.tienda;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** PRUEBAS UNITARIAS: lógica aislada, sin red ni servidor. */
class PriceCalculatorTest {

    @ParameterizedTest
    @CsvSource({"100,0,119.00", "100,10,107.10", "200,50,119.00", "0,20,0.00", "100,100,0.00"})
    void calculaTotalConDescuentoEIva(String monto, String desc, String esperado) {
        assertEquals(new BigDecimal(esperado),
                PriceCalculator.total(new BigDecimal(monto), new BigDecimal(desc)));
    }

    @Test
    void montoNegativoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> PriceCalculator.total(new BigDecimal("-1"), BigDecimal.ZERO));
    }

    @Test
    void descuentoFueraDeRangoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> PriceCalculator.total(BigDecimal.TEN, new BigDecimal("101")));
        assertThrows(IllegalArgumentException.class,
                () -> PriceCalculator.total(BigDecimal.TEN, new BigDecimal("-1")));
    }

    @Test
    void nulosLanzanExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> PriceCalculator.total(null, BigDecimal.ZERO));
    }
}
