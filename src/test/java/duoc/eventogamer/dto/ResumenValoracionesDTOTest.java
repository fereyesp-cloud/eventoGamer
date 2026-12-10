package duoc.eventogamer.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ResumenValoracionesDTOTest {

    @Test
    @DisplayName("ResumenValoracionesDTO almacena promedio, total y miValoracion")
    void constructorYGetters() {
        ResumenValoracionesDTO dto = new ResumenValoracionesDTO(1L, 4.5, 2L, 5, List.of());
        assertEquals(1L, dto.getEventoId());
        assertEquals(4.5, dto.getPromedio());
        assertEquals(2L, dto.getTotalValoraciones());
        assertEquals(5, dto.getMiValoracion());
    }

    @Test
    @DisplayName("ResumenValoracionesDTO permite asignar sus campos con setters")
    void constructorVacioYSetters() {
        List<ValoracionDTO> lista = List.of(new ValoracionDTO());
        ResumenValoracionesDTO dto = new ResumenValoracionesDTO();
        dto.setEventoId(2L);
        dto.setPromedio(3.5);
        dto.setTotalValoraciones(4L);
        dto.setMiValoracion(3);
        dto.setValoraciones(lista);

        assertEquals(2L, dto.getEventoId());
        assertEquals(3.5, dto.getPromedio());
        assertEquals(4L, dto.getTotalValoraciones());
        assertEquals(3, dto.getMiValoracion());
        assertEquals(lista, dto.getValoraciones());
    }
}
