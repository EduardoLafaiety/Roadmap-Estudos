package br.com.roadmap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
// Os repositorios estao agrupados como interfaces aninhadas em Repositorios.java (didatico)
@EnableJpaRepositories(considerNestedRepositories = true)
public class RoadmapApplication {
    public static void main(String[] args) {
        SpringApplication.run(RoadmapApplication.class, args);
    }
}
