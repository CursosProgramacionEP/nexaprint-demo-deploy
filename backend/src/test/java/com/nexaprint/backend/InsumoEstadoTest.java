package com.nexaprint.backend;

import com.nexaprint.backend.entity.Insumo;
import com.nexaprint.backend.enums.EstadoInsumo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.assertEquals;

class InsumoEstadoTest {
    @ParameterizedTest(name = "Stock {0}, minimo {1}: {2}")
    @CsvSource({
        "0, 20, SIN_STOCK",
        "0, 0, SIN_STOCK",
        "19.5, 20, STOCK_BAJO",
        "20, 20, STOCK_BAJO",
        "20.01, 20, DISPONIBLE",
        "100, 20, DISPONIBLE"
    })
    void alertaDeReposicionIncluyeElMinimo(double stock, double minimo, EstadoInsumo esperado) {
        var insumo = Insumo.builder().stockActual(stock).stockMinimo(minimo).build();
        insumo.calcularEstado();
        assertEquals(esperado, insumo.getEstado());
    }
}
