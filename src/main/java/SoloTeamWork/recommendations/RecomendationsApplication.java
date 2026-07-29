package SoloTeamWork.recommendations;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RecomendationsApplication {

    public static void main(String[] args) {
        try {
            SpringApplication.run(RecomendationsApplication.class, args);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
