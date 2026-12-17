package br.com.maduviana.compensa.transferencias;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class TransferenciasApplication {

    public static void main(String[] args) {
        SpringApplication.run(TransferenciasApplication.class, args);
    }
}
