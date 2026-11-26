package com.nexaprint.backend;

import com.nexaprint.backend.entity.Usuario;
import com.nexaprint.backend.enums.Rol;
import com.nexaprint.backend.repository.*;
import com.nexaprint.backend.service.*;
import com.nexaprint.backend.util.JwtUtil;
import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mail.MailAuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest @AutoConfigureMockMvc @ActiveProfiles("test")
@Tag("postgres")
class PasswordRecoveryIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired UsuarioRepository users;
    @Autowired PasswordRecoveryRepository recoveries;
    @Autowired PasswordEncoder encoder;
    @Autowired JwtUtil jwt;
    @MockitoBean PasswordRecoveryMailSender mail;
    @MockitoBean PasswordRecoveryRateLimiter limiter;
    Usuario user;

    @BeforeEach void prepare() {
        recoveries.deleteAll();
        user = users.save(Usuario.builder().nombreCompleto("Juan Pérez")
            .email("recovery-" + UUID.randomUUID() + "@test.com")
            .passwordHash(encoder.encode("Anterior2026!")).rol(Rol.CLIENTE).build());
    }
    void requestLink(String email) throws Exception {
        mvc.perform(post("/api/auth/password/request").contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"" + email + "\"}")).andExpect(status().isOk())
            .andExpect(jsonPath("$.mensaje").value(PasswordRecoveryService.REQUEST_MESSAGE));
    }
    String issue() throws Exception {
        requestLink(user.getEmail());
        var link = ArgumentCaptor.forClass(String.class);
        verify(mail).sendLink(eq(user.getEmail()), link.capture());
        assertTrue(link.getValue().startsWith("http://localhost:5173/restablecer-contrasena#token="));
        assertFalse(link.getValue().contains(user.getEmail()));
        String token = link.getValue().substring(link.getValue().indexOf("#token=") + 7);
        assertTrue(token.matches("[A-Za-z0-9_-]{43}"));
        var stored = recoveries.findById(user.getEmail()).orElseThrow();
        assertNotEquals(token, stored.getCodeHash());
        assertEquals(64, stored.getCodeHash().length());
        return token;
    }
    org.springframework.test.web.servlet.ResultActions reset(String token) throws Exception {
        return reset(token, "NuevaClave2026!");
    }
    org.springframework.test.web.servlet.ResultActions reset(String token, String password) throws Exception {
        return mvc.perform(post("/api/auth/password/reset").contentType(MediaType.APPLICATION_JSON)
            .content("{\"token\":\"" + token + "\",\"password\":\"" + password + "\"}"));
    }
    org.springframework.test.web.servlet.ResultActions validate(String token) throws Exception {
        return mvc.perform(post("/api/auth/password/validate").contentType(MediaType.APPLICATION_JSON)
            .content("{\"token\":\"" + token + "\"}"));
    }

    @Test void resetChangesHashAndRevokesOldSessionsAndRejectsReuse() throws Exception {
        String old = jwt.generateToken(user.getEmail(), user.getRol().name());
        String token = issue();
        reset(token).andExpect(status().isOk());
        var changed = users.findById(user.getId()).orElseThrow();
        assertTrue(encoder.matches("NuevaClave2026!", changed.getPasswordHash()));
        assertFalse(encoder.matches("Anterior2026!", changed.getPasswordHash()));
        assertFalse(jwt.isTokenValid(old, user.getEmail()));
        String fresh = jwt.generateToken(user.getEmail(), user.getRol().name());
        assertTrue(jwt.isTokenValid(fresh, user.getEmail()));
        mvc.perform(get("/api/usuarios/me").header("Authorization", "Bearer " + old))
            .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/usuarios/me").header("Authorization", "Bearer " + fresh))
            .andExpect(status().isOk());
        reset(token).andExpect(status().isBadRequest());
        validate(token).andExpect(status().isBadRequest());
    }
    @Test void tamperedLinkCannotChangePasswordOrConsumeValidLink() throws Exception {
        String correct = issue();
        String wrong = (correct.startsWith("A") ? "B" : "A") + correct.substring(1);
        reset(wrong).andExpect(status().isBadRequest());
        validate(wrong).andExpect(status().isBadRequest());
        assertTrue(encoder.matches("Anterior2026!", users.findById(user.getId()).orElseThrow().getPasswordHash()));
        reset(correct).andExpect(status().isOk());
    }
    @Test void validationAndMailLinkPreviewDoNotConsumeToken() throws Exception {
        String token = issue();
        validate(token).andExpect(status().isOk());
        validate(token).andExpect(status().isOk());
        reset(token).andExpect(status().isOk());
    }
    @Test void expiredLinkCannotChangePassword() throws Exception {
        String token = issue();
        var record = recoveries.findById(user.getEmail()).orElseThrow();
        record.setExpiresAt(Instant.now().minusSeconds(1)); recoveries.save(record);
        validate(token).andExpect(status().isBadRequest());
        reset(token).andExpect(status().isBadRequest());
    }
    @Test void unknownEmailGetsSameMessageAndNoMail() throws Exception {
        requestLink("unknown-" + UUID.randomUUID() + "@test.com");
        verify(mail, never()).sendLink(anyString(), anyString());
    }
    @Test void inactiveAccountCannotRequestValidateOrReset() throws Exception {
        String token = issue();
        user.setActivo(false); users.save(user);
        clearInvocations(mail);
        requestLink(user.getEmail());
        verify(mail, never()).sendLink(anyString(), anyString());
        validate(token).andExpect(status().isBadRequest());
        reset(token).andExpect(status().isBadRequest());
    }
    @Test void resendInsideMinuteDoesNotSendAnotherMail() throws Exception {
        issue();
        requestLink(user.getEmail());
        verify(mail, times(1)).sendLink(anyString(), anyString());
    }
    @Test void replacementInvalidatesPriorLink() throws Exception {
        String previous = issue();
        var record = recoveries.findById(user.getEmail()).orElseThrow();
        record.setLastSentAt(Instant.now().minusSeconds(61)); recoveries.save(record);
        clearInvocations(mail);
        String next = issue();
        assertNotEquals(previous, next);
        reset(previous).andExpect(status().isBadRequest());
        reset(next).andExpect(status().isOk());
    }
    @Test void malformedLinkOrShortPasswordIsRejected() throws Exception {
        reset("abc").andExpect(status().isBadRequest());
        reset(issue(), "abc").andExpect(status().isBadRequest());
    }
    @Test void longUtf8PasswordIsRejectedWithoutConsumingLink() throws Exception {
        String token = issue();
        reset(token, "é".repeat(40)).andExpect(status().isBadRequest());
        reset(token).andExpect(status().isOk());
    }
    @Test void failedMailDoesNotLeaveUsableLinkOrRevealAccount() throws Exception {
        doThrow(new MailAuthenticationException("SMTP test")).when(mail).sendLink(anyString(), anyString());
        requestLink(user.getEmail());
        assertNull(recoveries.findById(user.getEmail()).orElseThrow().getCodeHash());
    }
    @Test void simultaneousResetsConsumeLinkOnlyOnce() throws Exception {
        String token = issue();
        CountDownLatch start = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            Callable<Integer> action = () -> { start.await(); return reset(token).andReturn().getResponse().getStatus(); };
            Future<Integer> first = executor.submit(action), second = executor.submit(action);
            start.countDown();
            var statuses = new ArrayList<>(List.of(first.get(15, TimeUnit.SECONDS), second.get(15, TimeUnit.SECONDS)));
            Collections.sort(statuses);
            assertEquals(List.of(200, 400), statuses);
        }
    }
}
