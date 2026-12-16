package dz.quiz;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class QuizApp {

    public static void main(String[] args) {
        SpringApplication.run(QuizApp.class, args);
    }

}
