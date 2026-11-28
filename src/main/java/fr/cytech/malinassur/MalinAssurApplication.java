package fr.cytech.malinassur;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;

@SpringBootApplication
@ServletComponentScan
public class MalinAssurApplication {

    public static void main(String[] args) {
        SpringApplication.run(MalinAssurApplication.class, args);
    }
}