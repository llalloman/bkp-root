package ec.com.smx.bkp.controller;

import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.com.smx.bkp.BkpRootSpringBootApplication;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@ActiveProfiles("CONSOLA")

@SpringBootTest(properties = {"SFTP_PRIVATE_KEY=", "SFTP_HOST=localhost", "SFTP_USER=user"})

class BkpRootSpringBootApplicationTest {


    @Test
    @Order(1)
    void contextLoads() {
    }

    @Test
    @Order(2)
    void testApplicationError() {
        String[] args = {"arg1", "arg2"};
        BkpRootSpringBootApplication.main(args);
        assertTrue(true);

    }

}
