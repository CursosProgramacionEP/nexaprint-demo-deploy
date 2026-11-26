package com.nexaprint.backend;

import com.nexaprint.backend.exception.PasswordRecoveryException;
import com.nexaprint.backend.service.PasswordRecoveryMailSender;
import jakarta.mail.*;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.Properties;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PasswordRecoveryMailSenderTest {
    @Test void mailContainsHtmlButtonAndPlainTextAlternativeWithoutSendingNetworkRequest() throws Exception {
        JavaMailSender transport = mock(JavaMailSender.class);
        var message = new MimeMessage(Session.getInstance(new Properties()));
        when(transport.createMimeMessage()).thenReturn(message);
        var service = new PasswordRecoveryMailSender(transport);
        ReflectionTestUtils.setField(service, "from", "remitente@example.test");
        ReflectionTestUtils.setField(service, "template", new ClassPathResource("mail/password-reset.html"));
        String link = "http://localhost:5173/restablecer-contrasena#token=" + "a".repeat(43);
        service.sendLink("cliente@example.test", link);
        var captured = ArgumentCaptor.forClass(MimeMessage.class);
        verify(transport).send(captured.capture());
        captured.getValue().saveChanges();
        assertEquals("NexaPrint · Restablezca su contraseña", message.getSubject());
        assertEquals("cliente@example.test", message.getAllRecipients()[0].toString());
        String html = content(message, "text/html"), plain = content(message, "text/plain");
        assertTrue(html.contains("ACTUALIZAR CONTRASEÑA"));
        assertTrue(html.contains("href=\"" + link + "\""));
        assertTrue(html.contains("10 minutos"));
        assertFalse(html.contains("{{RESET_URL}}"));
        assertTrue(plain.contains(link));
    }
    @Test void disabledMailReturnsServiceUnavailableBeforeSending() {
        var transport = mock(JavaMailSender.class);
        var service = new PasswordRecoveryMailSender(transport);
        ReflectionTestUtils.setField(service, "from", "");
        ReflectionTestUtils.setField(service, "username", "");
        ReflectionTestUtils.setField(service, "password", "");
        var failure = assertThrows(PasswordRecoveryException.class, service::requireConfiguration);
        assertEquals(503, failure.getStatus().value());
        verifyNoInteractions(transport);
    }
    private String content(Part part, String type) throws Exception {
        if (part.isMimeType(type)) return (String) part.getContent();
        if (part.getContent() instanceof Multipart multipart) {
            for (int i = 0; i < multipart.getCount(); i++) {
                String found = content(multipart.getBodyPart(i), type);
                if (!found.isEmpty()) return found;
            }
        }
        return "";
    }
}
