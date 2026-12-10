package duoc.eventogamer.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CrearUsuarioRequestTest {

    @Test
    @DisplayName("CrearUsuarioRequest guarda username, password, roles y activo")
    void constructorYGetters() {
        CrearUsuarioRequest req = new CrearUsuarioRequest("nuevo_admin", "ClaveSegura2026!", Set.of("ADMIN"), true);
        assertEquals("nuevo_admin", req.getUsername());
        assertEquals("ClaveSegura2026!", req.getPassword());
        assertEquals(Set.of("ADMIN"), req.getRoles());
        assertTrue(req.getActivo());
    }

    @Test
    @DisplayName("CrearUsuarioRequest vacío deja activo en true y permite usar setters")
    void constructorVacioYSetters() {
        CrearUsuarioRequest req = new CrearUsuarioRequest();
        assertTrue(req.getActivo());

        req.setUsername("nuevo_user");
        req.setPassword("ClaveSegura2026!");
        req.setRoles(Set.of("USER"));
        req.setActivo(false);

        assertEquals("nuevo_user", req.getUsername());
        assertEquals("ClaveSegura2026!", req.getPassword());
        assertEquals(Set.of("USER"), req.getRoles());
        assertFalse(req.getActivo());
    }
}
