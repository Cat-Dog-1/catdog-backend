package cl.duoc.catdog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

/** Punto de entrada del backend de CatDog. */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class CatdogApplication {

    public static void main(String[] args) {
        SpringApplication.run(CatdogApplication.class, args);
    }
}
