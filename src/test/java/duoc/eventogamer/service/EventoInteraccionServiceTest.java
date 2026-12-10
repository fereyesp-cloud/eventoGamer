package duoc.eventogamer.service;

import duoc.eventogamer.dto.*;
import duoc.eventogamer.model.*;
import duoc.eventogamer.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EventoInteraccionServiceTest {

    @TempDir
    Path tempDir;

    private EventoRepository eventoRepository;
    private UsuarioRepository usuarioRepository;
    private EventoMediaRepository mediaRepository;
    private EventoCompartidoRepository compartidoRepository;
    private ComentarioRepository comentarioRepository;
    private ValoracionRepository valoracionRepository;
    private EventoInteraccionService service;
    private Evento evento;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        eventoRepository = mock(EventoRepository.class);
        usuarioRepository = mock(UsuarioRepository.class);
        mediaRepository = mock(EventoMediaRepository.class);
        compartidoRepository = mock(EventoCompartidoRepository.class);
        comentarioRepository = mock(ComentarioRepository.class);
        valoracionRepository = mock(ValoracionRepository.class);
        service = new EventoInteraccionService(
                eventoRepository, usuarioRepository, mediaRepository, compartidoRepository,
                comentarioRepository, valoracionRepository, new MediaStorageService(tempDir.toString()),
                "http://localhost:8080"
        );

        usuario = new Usuario("fernando", "hash", Set.of("USER"));
        usuario.setId(1L);
        evento = new Evento(1L, "Torneo Valorant", "Desc", "Valorant", "Torneo",
                "Chile", "Santiago", "Presencial", LocalDate.of(2026, 11, 14), LocalTime.of(10, 0),
                "Santiago", "Dir", null, "Org", List.of(), List.of(), "Req", "Insc",
                List.of(), "/img/a.jpg", true, true, true, false, true, true, LocalDate.of(2026, 10, 20));
    }

    @Test
    @DisplayName("agregarMediaPorUrl y agregarComentario persisten correctamente en repositorios")
    void agregarMediaYComentario() {
        when(eventoRepository.findById(1L)).thenReturn(Optional.of(evento));
        when(usuarioRepository.findByUsername("fernando")).thenReturn(Optional.of(usuario));
        when(mediaRepository.save(any(EventoMedia.class))).thenAnswer(inv -> {
            EventoMedia m = inv.getArgument(0);
            m.setId(11L);
            return m;
        });
        when(comentarioRepository.save(any(Comentario.class))).thenAnswer(inv -> {
            Comentario c = inv.getArgument(0);
            c.setId(22L);
            return c;
        });

        EventoMediaDTO media = service.agregarMediaPorUrl(
                1L, "fernando", new EventoMediaRequest(TipoMedia.FOTO, "https://cdn.ejemplo.com/arena.jpg", "Arena"));
        ComentarioDTO comentario = service.agregarComentario(
                1L, "fernando", new ComentarioRequest("¡Muy buen torneo!"));

        assertEquals(11L, media.getId());
        assertEquals(TipoMedia.FOTO, media.getTipo());
        assertEquals(22L, comentario.getId());
        assertEquals("fernando", comentario.getUsuario());
    }

    private static HttpStatusCode estadoDe(Executable accion) {
        return assertThrows(ResponseStatusException.class, accion).getStatusCode();
    }

    private void prepararEventoYUsuario() {
        when(eventoRepository.findById(1L)).thenReturn(Optional.of(evento));
        when(usuarioRepository.findByUsername("fernando")).thenReturn(Optional.of(usuario));
    }

    @Test
    @DisplayName("subirMediaArchivo guarda el archivo y limpia el título opcional")
    void subirMediaArchivoGuardaYLimpiaTitulo() {
        prepararEventoYUsuario();
        when(mediaRepository.save(any(EventoMedia.class))).thenAnswer(inv -> inv.getArgument(0));
        MockMultipartFile foto = new MockMultipartFile("archivo", "arena.png", "image/png", new byte[]{1, 2});

        EventoMediaDTO conTitulo = service.subirMediaArchivo(1L, "fernando", TipoMedia.FOTO, foto, "  Arena  ");
        EventoMediaDTO sinTitulo = service.subirMediaArchivo(1L, "fernando", TipoMedia.FOTO, foto, "   ");

        assertEquals("Arena", conTitulo.getTitulo());
        assertTrue(conTitulo.getUrl().startsWith("/uploads/"));
        assertNull(sinTitulo.getTitulo());
    }

    @Test
    @DisplayName("eliminarMedia permite al autor y al admin, y rechaza a otros usuarios o eventos distintos")
    void eliminarMediaPermisos() {
        EventoMedia media = new EventoMedia(evento, usuario, TipoMedia.FOTO, "/uploads/a.png", null);
        media.setId(5L);
        when(mediaRepository.findById(5L)).thenReturn(Optional.of(media));

        service.eliminarMedia(1L, 5L, "fernando", false);
        service.eliminarMedia(1L, 5L, "admin", true);

        verify(mediaRepository, times(2)).delete(media);
        assertEquals(HttpStatus.FORBIDDEN, estadoDe(() -> service.eliminarMedia(1L, 5L, "gina", false)));
        assertEquals(HttpStatus.NOT_FOUND, estadoDe(() -> service.eliminarMedia(2L, 5L, "fernando", false)));
    }

    @Test
    @DisplayName("agregarComentario rechaza comentarios con menos de 2 caracteres")
    void agregarComentarioMuyCorto() {
        prepararEventoYUsuario();
        ComentarioRequest corto = new ComentarioRequest(" a ");
        ComentarioRequest nulo = new ComentarioRequest(null);

        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> service.agregarComentario(1L, "fernando", corto)));
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> service.agregarComentario(1L, "fernando", nulo)));
        verify(comentarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("valorarEvento crea una nueva valoración cuando el usuario aún no ha valorado")
    void valorarEventoNuevaValoracion() {
        prepararEventoYUsuario();
        when(eventoRepository.existsById(1L)).thenReturn(true);
        when(valoracionRepository.findByEventoIdAndUsuarioId(1L, 1L)).thenReturn(Optional.empty());
        Valoracion valoracion = new Valoracion(evento, usuario, 4);
        when(valoracionRepository.findByEventoIdOrderByFechaActualizacionDesc(1L)).thenReturn(List.of(valoracion));
        when(valoracionRepository.obtenerPromedioPorEventoId(1L)).thenReturn(4.0);

        ResumenValoracionesDTO resumen = service.valorarEvento(1L, "fernando", new ValoracionRequest(4));

        verify(valoracionRepository).save(any(Valoracion.class));
        assertEquals(4.0, resumen.getPromedio());
        assertEquals(4, resumen.getMiValoracion());
    }

    @Test
    @DisplayName("listarMedia lanza 404 cuando el evento no existe")
    void listarMediaEventoInexistente() {
        when(eventoRepository.existsById(99L)).thenReturn(false);

        assertEquals(HttpStatus.NOT_FOUND, estadoDe(() -> service.listarMedia(99L)));
    }

    @Test
    @DisplayName("compartirEvento guarda el enlace correcto para Twitter, Facebook y LinkedIn")
    void compartirEventoEnRedesSociales() {
        prepararEventoYUsuario();
        when(compartidoRepository.save(any(EventoCompartido.class))).thenAnswer(inv -> inv.getArgument(0));

        EventoCompartidoDTO twitter = service.compartirEvento(1L, "fernando",
                new CompartirEventoRequest(CanalCompartido.TWITTER, "Vamos"));
        EventoCompartidoDTO facebook = service.compartirEvento(1L, "fernando",
                new CompartirEventoRequest(CanalCompartido.FACEBOOK, null));
        EventoCompartidoDTO linkedin = service.compartirEvento(1L, "fernando",
                new CompartirEventoRequest(CanalCompartido.LINKEDIN, "Evento"));

        assertTrue(twitter.getEnlaceCompartido().startsWith("https://twitter.com/intent/tweet"));
        assertTrue(facebook.getEnlaceCompartido().startsWith("https://www.facebook.com/sharer"));
        assertTrue(linkedin.getEnlaceCompartido().startsWith("https://www.linkedin.com/sharing"));
    }
}
