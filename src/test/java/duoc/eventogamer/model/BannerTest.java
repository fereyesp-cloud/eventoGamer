package duoc.eventogamer.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BannerTest {

    @Test
    @DisplayName("Banner almacena texto, orden y estado activo")
    void constructorYGettersSetters() {
        Banner banner = new Banner("Promo HyperGear", 2);
        banner.setId(5L);
        assertEquals(5L, banner.getId());
        assertEquals("Promo HyperGear", banner.getTexto());
        assertEquals(2, banner.getOrden());
        assertTrue(banner.isActivo());

        banner.setActivo(false);
        assertFalse(banner.isActivo());
    }

    @Test
    @DisplayName("Banner vacío permite asignar texto y orden con setters")
    void constructorVacioYSetters() {
        Banner banner = new Banner();
        banner.setTexto("Nuevo torneo disponible");
        banner.setOrden(3);

        assertEquals("Nuevo torneo disponible", banner.getTexto());
        assertEquals(3, banner.getOrden());
        assertTrue(banner.isActivo());
    }
}
