package org.koko.mymalldemo1;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import springfox.documentation.oas.annotations.EnableOpenApi;

@SpringBootApplication
@EnableOpenApi
public class Mymalldemo1Application {


    public static void main(String[] args) {
        SpringApplication.run(Mymalldemo1Application.class, args);
    }

}
