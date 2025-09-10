package com.nmbz.gwenyaplus;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class GwenyaplusApplicationTests {

    private static final Logger log = LoggerFactory.getLogger(GwenyaplusApplicationTests.class);

    @Test
    void contextLoads() {
        log.info("Context is loading...");
    }

}
