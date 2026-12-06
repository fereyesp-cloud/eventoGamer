package duoc.eventogamer.controller;

import duoc.eventogamer.model.RegistroForm;
import duoc.eventogamer.repository.UsuarioRepository;
import duoc.eventogamer.service.PerfilService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.BeanPropertyBindingResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RegistroControllerValidacionTest {

    private RegistroForm formularioValido() {
        RegistroForm form = new RegistroForm();
        form.setNombre("Nuevo Jugador");
        form.setCorreo("nuevo@correo.cl");
        form.setUsuario("nuevo_jugador");
        form.setContrasena("ClaveSegura2026!");
        form.setRepetirContrasena("ClaveSegura2026!");
        return form;
    }

    @Test
    @DisplayName("registrar rechaza contraseñas que no coinciden y no crea el usuario")
    void registrarRechazaContrasenasDistintas() {
        UsuarioRepository repo = mock(UsuarioRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        RegistroController controller = new RegistroController(repo, encoder, new PerfilService());

        RegistroForm form = formularioValido();
        form.setRepetirContrasena("OtraClave2026!");
        BeanPropertyBindingResult result = new BeanPropertyBindingResult(form, "registroForm");

        assertEquals("registro", controller.registrar(form, result));
        assertTrue(result.hasFieldErrors("repetirContrasena"));
        verify(repo, never()).save(any());
    }

    @Test
    @DisplayName("registrar rechaza un nombre de usuario que ya existe y no crea el usuario")
    void registrarRechazaUsuarioDuplicado() {
        UsuarioRepository repo = mock(UsuarioRepository.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        when(repo.existsByUsername("fernando")).thenReturn(true);
        RegistroController controller = new RegistroController(repo, encoder, new PerfilService());

        RegistroForm form = formularioValido();
        form.setUsuario("fernando");
        BeanPropertyBindingResult result = new BeanPropertyBindingResult(form, "registroForm");

        assertEquals("registro", controller.registrar(form, result));
        assertTrue(result.hasFieldErrors("usuario"));
        verify(repo, never()).save(any());
    }
}