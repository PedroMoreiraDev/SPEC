package com.englishplatform;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class EnglishPlatformApplicationTests {

    @Test
    void contextLoads() {
        // Verifica que o Spring ApplicationContext inicializa sem falhas
    }
}

