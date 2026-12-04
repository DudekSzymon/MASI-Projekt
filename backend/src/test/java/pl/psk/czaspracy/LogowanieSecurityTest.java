package pl.psk.czaspracy;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import pl.psk.czaspracy.model.Rola;
import pl.psk.czaspracy.model.Uzytkownik;
import pl.psk.czaspracy.repository.UzytkownikRepository;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
class LogowanieSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UzytkownikRepository uzytkownicy;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void statusJestDostepnyBezTokenu() throws Exception {
        mockMvc.perform(get("/api/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OK"));
    }

    @Test
    void zadanieBezTokenuZwraca401() throws Exception {
        mockMvc.perform(get("/api/sesje/status"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.blad").exists());
    }

    @Test
    void logowanieZeZlymHaslemZwraca401() throws Exception {
        String tresc = objectMapper.writeValueAsString(
                Map.of("email", "pracownik@firma.pl", "haslo", "zlehaslo"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tresc))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.blad").exists());
    }

    @Test
    void zablokowaneKontoNieMozeSieZalogowac() throws Exception {
        Uzytkownik zablokowany = new Uzytkownik(
                "Zablokowany", "Test", "zablokowany@firma.pl", passwordEncoder.encode("haslo123"), Rola.PRACOWNIK);
        zablokowany.dezaktywuj();
        uzytkownicy.save(zablokowany);

        String tresc = objectMapper.writeValueAsString(
                Map.of("email", "zablokowany@firma.pl", "haslo", "haslo123"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tresc))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.blad").exists());
    }

    @Test
    void poprawneLogowanieZwracaTokenIDajeDostepDoApi() throws Exception {
        String token = zaloguj("pracownik@firma.pl", "pracownik123");

        mockMvc.perform(get("/api/sesje/status")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stan").value("POZA_PRACA"));
    }

    @Test
    void pracownikNieMozeTworzycDzialuPrzezApi() throws Exception {
        String token = zaloguj("pracownik@firma.pl", "pracownik123");
        String dzial = objectMapper.writeValueAsString(Map.of("nazwa", "Tajny dział"));

        mockMvc.perform(post("/api/dzialy")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(dzial))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.blad").exists());
    }

    private String zaloguj(String email, String haslo) throws Exception {
        String tresc = objectMapper.writeValueAsString(Map.of("email", email, "haslo", haslo));
        String odpowiedz = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tresc))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(odpowiedz).get("token").asText();
    }
}