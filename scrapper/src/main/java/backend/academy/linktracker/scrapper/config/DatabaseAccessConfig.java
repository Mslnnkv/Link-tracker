package backend.academy.linktracker.scrapper.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DatabaseAccessConfig {

    private final ApplicationConfig applicationConfig;

    @PostConstruct
    public void init() {
        log.info("Database access configuration loaded: {}", applicationConfig.accessType());
    }
}
