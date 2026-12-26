package com.challenge.alura.AluraFlix;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {"JWT_KEY=test-only-key", "DB_URI=mongodb://localhost:27017/boolflix_test"})
class AluraFlixApplicationTests {
    @Test
    void contextLoads() {
    }
}
