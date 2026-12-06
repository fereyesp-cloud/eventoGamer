package duoc.eventogamer.controller;

import duoc.eventogamer.model.Perfil;
import duoc.eventogamer.model.PerfilForm;
import duoc.eventogamer.service.PerfilService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.ui.ConcurrentModel;
import org.springframework.validation.BeanPropertyBindingResult;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class PerfilControllerTest {

    @Test
    @DisplayName("verPerfil y guardarPerfil muestran y guardan el perfil autenticado")
    void verYGuardarPerfil() {
        PerfilService service = new PerfilService();
        PerfilController controller = new PerfilController(service);
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("fernando");

        ConcurrentModel model = new ConcurrentModel();
        assertEquals("perfil", controller.verPerfil(auth, model));

        PerfilForm form = PerfilForm.desde(new Perfil("fernando"));
        form.setGamertag("Fer_Pro");
        form.setAvatar("🎮");
        form.setJuegos(List.of("Valorant"));

        BeanPropertyBindingResult result = new BeanPropertyBindingResult(form, "perfilForm");
        assertEquals("redirect:/perfil?guardado", controller.guardarPerfil(form, result, auth, new ConcurrentModel()));
    }

    @Test
    @DisplayName("guardarPerfil rechaza avatar y juegos fuera de las listas permitidas")
    void guardarPerfilRechazaValoresNoPermitidos() {
        PerfilService service = new PerfilService();
        PerfilController controller = new PerfilController(service);
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("fernando");

        // Simula un POST manipulado: valores que no existen en el formulario
        PerfilForm form = PerfilForm.desde(new Perfil("fernando"));
        form.setGamertag("Fer_Pro");
        form.setAvatar("<script>alert(1)</script>");
        form.setJuegos(List.of("JuegoInexistente"));

        BeanPropertyBindingResult result = new BeanPropertyBindingResult(form, "perfilForm");
        ConcurrentModel model = new ConcurrentModel();

        assertEquals("perfil", controller.guardarPerfil(form, result, auth, model));
        assertTrue(result.hasFieldErrors("avatar"));
        assertTrue(result.hasFieldErrors("juegos"));
        // El perfil guardado no debe haber cambiado
        assertEquals("🎮", service.obtener("fernando").getAvatar());
    }
}
