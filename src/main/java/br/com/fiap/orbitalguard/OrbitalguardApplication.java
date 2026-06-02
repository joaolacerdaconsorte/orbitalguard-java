package br.com.fiap.orbitalguard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class OrbitalguardApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrbitalguardApplication.class, args);
    }
}
