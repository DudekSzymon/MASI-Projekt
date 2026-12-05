package pl.psk.czaspracy.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/** Czas pracy bierzemy tylko z serwera, zeby pracownik nie mogl go zmienic zegarem w komputerze. */
@Configuration
public class ZegarConfig {

    @Bean
    public Clock zegar() {
        return Clock.system(ZoneId.of("Europe/Warsaw"));
    }
}
