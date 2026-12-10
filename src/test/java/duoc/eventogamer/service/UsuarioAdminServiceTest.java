package duoc.eventogamer.service;

import duoc.eventogamer.dto.ActualizarUsuarioRequest;
import duoc.eventogamer.dto.CrearUsuarioRequest;
import duoc.eventogamer.dto.UsuarioAdminDTO;
import duoc.eventogamer.model.Usuario;
import duoc.eventogamer.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UsuarioAdminServiceTest {

    private UsuarioRepository usuarioRepository;
    private UsuarioAdminService service;
    private Usuario admin;
    private Usuario fernando;

    @BeforeEach
    void setUp() {
        usuarioRepository = mock(UsuarioRepository.class);
        service = new UsuarioAdminService(usuarioRepository, new BCryptPasswordEncoder());

        admin = new Usuario("admin", "hash", Set.of("USER", "ADMIN"));
        admin.setId(1L);
        fernando = new Usuario("fernando", "hash", Set.of("USER"));
        fernando.setId(2L);
    }

    @Test
    @DisplayName("crearUsuario cifra contraseña con BCrypt y valida roles permitidos")
    void crearUsuarioConRolesValidos() {
        when(usuarioRepository.existsByUsername("mod_cl")).thenReturn(false);
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setId(3L);
            return u;
        });

        UsuarioAdminDTO creado = service.crearUsuario(
                new CrearUsuarioRequest("mod_cl", "ClaveSegura2026!", Set.of("ADMIN"), true));

        assertEquals(3L, creado.getId());
        assertEquals("mod_cl", creado.getUsername());
        assertTrue(creado.isAdministrador());
        assertTrue(creado.getRoles().contains("USER"));
        assertTrue(creado.getRoles().contains("ADMIN"));
    }

    @Test
    @DisplayName("impide desactivar la propia cuenta admin y permite actualizar otros usuarios")
    void protegeCuentaPropiaYActualizaOtros() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(fernando));
        when(usuarioRepository.findAllByOrderByIdAsc()).thenReturn(List.of(admin, fernando));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.cambiarEstado(1L, false, "admin"));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());

        UsuarioAdminDTO actualizado = service.actualizarUsuario(
                2L, new ActualizarUsuarioRequest(Set.of("USER", "ADMIN"), true, null), "admin");
        assertTrue(actualizado.isAdministrador());
        assertEquals(2, service.listarTodos().size());
    }

    private void guardarDevuelveArgumento() {
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private static HttpStatusCode estadoDe(Executable accion) {
        return assertThrows(ResponseStatusException.class, accion).getStatusCode();
    }

    @Test
    @DisplayName("obtenerPorId retorna el usuario o lanza 404 si no existe")
    void obtenerPorIdEncontradoYNoEncontrado() {
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(fernando));
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertEquals("fernando", service.obtenerPorId(2L).getUsername());
        assertEquals(HttpStatus.NOT_FOUND, estadoDe(() -> service.obtenerPorId(99L)));
    }

    @Test
    @DisplayName("crearUsuario rechaza usuario inválido, contraseña inválida y usuario duplicado")
    void crearUsuarioRechazaDatosInvalidos() {
        when(usuarioRepository.existsByUsername("fernando")).thenReturn(true);
        CrearUsuarioRequest sinUsername = new CrearUsuarioRequest(null, "ClaveSegura2026!", null, true);
        CrearUsuarioRequest usernameInvalido = new CrearUsuarioRequest("a!", "ClaveSegura2026!", null, true);
        CrearUsuarioRequest sinPassword = new CrearUsuarioRequest("valido", null, null, true);
        CrearUsuarioRequest passwordCorta = new CrearUsuarioRequest("valido", "corta", null, true);
        CrearUsuarioRequest passwordLarga = new CrearUsuarioRequest("valido", "x".repeat(65), null, true);
        CrearUsuarioRequest duplicado = new CrearUsuarioRequest("fernando", "ClaveSegura2026!", null, true);

        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> service.crearUsuario(sinUsername)));
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> service.crearUsuario(usernameInvalido)));
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> service.crearUsuario(sinPassword)));
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> service.crearUsuario(passwordCorta)));
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> service.crearUsuario(passwordLarga)));
        assertEquals(HttpStatus.CONFLICT, estadoDe(() -> service.crearUsuario(duplicado)));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("crearUsuario normaliza roles con prefijo ROLE_, ignora vacíos y activa por defecto")
    void crearUsuarioNormalizaRoles() {
        guardarDevuelveArgumento();
        Set<String> roles = new HashSet<>(Arrays.asList(" role_admin ", "", null));

        UsuarioAdminDTO creado = service.crearUsuario(
                new CrearUsuarioRequest("  nuevo_mod  ", "ClaveSegura2026!", roles, null));

        assertEquals("nuevo_mod", creado.getUsername());
        assertEquals(List.of("ADMIN", "USER"), creado.getRoles());
        assertTrue(creado.isActivo());
    }

    @Test
    @DisplayName("crearUsuario sin roles asigna solo USER y rechaza roles no permitidos")
    void crearUsuarioRolesPorDefectoYNoPermitidos() {
        guardarDevuelveArgumento();

        UsuarioAdminDTO creado = service.crearUsuario(
                new CrearUsuarioRequest("solo_user", "ClaveSegura2026!", Set.of(), false));

        assertEquals(List.of("USER"), creado.getRoles());
        assertFalse(creado.isActivo());
        CrearUsuarioRequest rolInvalido = new CrearUsuarioRequest("otro_user", "ClaveSegura2026!", Set.of("SUPERUSER"), true);
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> service.crearUsuario(rolInvalido)));
    }

    @Test
    @DisplayName("actualizarUsuario cambia estado y contraseña, y valida el largo de la nueva contraseña")
    void actualizarUsuarioEstadoYPassword() {
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(fernando));
        guardarDevuelveArgumento();

        UsuarioAdminDTO actualizado = service.actualizarUsuario(
                2L, new ActualizarUsuarioRequest(null, false, "NuevaClave2026!"), "admin");

        assertFalse(actualizado.isActivo());
        assertNotEquals("hash", fernando.getPassword());
        ActualizarUsuarioRequest corta = new ActualizarUsuarioRequest(null, null, "corta");
        ActualizarUsuarioRequest larga = new ActualizarUsuarioRequest(null, null, "x".repeat(65));
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> service.actualizarUsuario(2L, corta, "admin")));
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> service.actualizarUsuario(2L, larga, "admin")));
    }

    @Test
    @DisplayName("actualizarUsuario ignora una contraseña en blanco")
    void actualizarUsuarioIgnoraPasswordEnBlanco() {
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(fernando));
        guardarDevuelveArgumento();

        service.actualizarUsuario(2L, new ActualizarUsuarioRequest(null, null, "   "), "admin");

        assertEquals("hash", fernando.getPassword());
    }

    @Test
    @DisplayName("cambiarEstado activa usuarios e impide desactivar al último administrador activo")
    void cambiarEstadoActivaYProtegeUltimoAdmin() {
        Usuario otroAdmin = new Usuario("admin2", "hash", Set.of("USER", "ADMIN"));
        otroAdmin.setId(3L);
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(fernando));
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(otroAdmin));
        when(usuarioRepository.contarActivosConRol("ADMIN")).thenReturn(1L);
        guardarDevuelveArgumento();
        fernando.setActivo(false);

        assertTrue(service.cambiarEstado(2L, true, "admin").isActivo());
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> service.cambiarEstado(3L, false, "admin")));
    }

    @Test
    @DisplayName("cambiarEstado desactiva a un administrador cuando quedan otros activos")
    void cambiarEstadoDesactivaAdminSiHayOtros() {
        Usuario otroAdmin = new Usuario("admin2", "hash", Set.of("USER", "ADMIN"));
        otroAdmin.setId(3L);
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(otroAdmin));
        when(usuarioRepository.contarActivosConRol("ADMIN")).thenReturn(2L);
        guardarDevuelveArgumento();

        assertFalse(service.cambiarEstado(3L, false, "admin").isActivo());
    }

    @Test
    @DisplayName("cambiarRolAdmin otorga y quita el rol ADMIN conservando siempre USER")
    void cambiarRolAdminOtorgaYQuita() {
        Usuario otroAdmin = new Usuario("admin2", "hash", Set.of("ADMIN"));
        otroAdmin.setId(3L);
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(fernando));
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(otroAdmin));
        when(usuarioRepository.contarActivosConRol("ADMIN")).thenReturn(2L);
        guardarDevuelveArgumento();

        assertTrue(service.cambiarRolAdmin(2L, true, "admin").isAdministrador());
        UsuarioAdminDTO sinAdmin = service.cambiarRolAdmin(3L, false, "admin");
        assertFalse(sinAdmin.isAdministrador());
        assertEquals(List.of("USER"), sinAdmin.getRoles());
    }

    @Test
    @DisplayName("cambiarRolAdmin impide quitarse el rol a sí mismo y quitarlo al último admin")
    void cambiarRolAdminProtegeAdmins() {
        Usuario otroAdmin = new Usuario("admin2", "hash", Set.of("USER", "ADMIN"));
        otroAdmin.setId(3L);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(otroAdmin));
        when(usuarioRepository.contarActivosConRol("ADMIN")).thenReturn(1L);

        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> service.cambiarRolAdmin(1L, false, "admin")));
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> service.cambiarRolAdmin(3L, false, "admin")));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    @DisplayName("eliminarUsuario elimina usuarios y valida cuenta propia, último admin y actividad asociada")
    void eliminarUsuarioCasos() {
        Usuario otroAdmin = new Usuario("admin2", "hash", Set.of("USER", "ADMIN"));
        otroAdmin.setId(3L);
        Usuario conActividad = new Usuario("gina", "hash", Set.of("USER"));
        conActividad.setId(4L);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(fernando));
        when(usuarioRepository.findById(3L)).thenReturn(Optional.of(otroAdmin));
        when(usuarioRepository.findById(4L)).thenReturn(Optional.of(conActividad));
        when(usuarioRepository.contarActivosConRol("ADMIN")).thenReturn(1L);
        doThrow(new DataIntegrityViolationException("FK")).when(usuarioRepository).delete(conActividad);

        service.eliminarUsuario(2L, "admin");

        verify(usuarioRepository).delete(fernando);
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> service.eliminarUsuario(1L, "admin")));
        assertEquals(HttpStatus.BAD_REQUEST, estadoDe(() -> service.eliminarUsuario(3L, "admin")));
        assertEquals(HttpStatus.CONFLICT, estadoDe(() -> service.eliminarUsuario(4L, "admin")));
    }
}
