package duoc.eventogamer.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InicioDTOTest {

    @Test
    @DisplayName("InicioDTO almacena recientes, populares, banners y loginUrl")
    void constructorYGetters() {
        InicioDTO dto = new InicioDTO(List.of(), List.of(), List.of("HyperGear"), "/api/auth/login");
        assertEquals(List.of("HyperGear"), dto.getBannersAvisosComerciales());
        assertEquals("/api/auth/login", dto.getLoginUrl());
    }

    @Test
    @DisplayName("InicioDTO permite asignar listas y URL de login con setters")
    void constructorVacioYSetters() {
        List<EventoResumenDTO> recientes = List.of(new EventoResumenDTO());
        List<EventoResumenDTO> populares = List.of(new EventoResumenDTO(), new EventoResumenDTO());
        InicioDTO dto = new InicioDTO();
        dto.setEventosRecientes(recientes);
        dto.setEventosPopulares(populares);
        dto.setBannersAvisosComerciales(List.of("Aviso"));
        dto.setLoginUrl("/api/auth/login");

        assertEquals(recientes, dto.getEventosRecientes());
        assertEquals(populares, dto.getEventosPopulares());
        assertEquals(List.of("Aviso"), dto.getBannersAvisosComerciales());
        assertEquals("/api/auth/login", dto.getLoginUrl());
    }
}
