package com.picktrick.lectureproject;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class LectureProjectApplication {

    public static void main(String[] args) {
        SpringApplication.run(LectureProjectApplication.class, args);
    }

}
