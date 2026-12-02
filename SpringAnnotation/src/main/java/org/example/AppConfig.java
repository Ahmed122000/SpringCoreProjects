package org.example;

import org.example.annotations.SkipFromScanning;
import org.example.annotations.Helper;
import org.example.entity.Student;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;

@Configuration
@ComponentScan(
        basePackageClasses = Main.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = {SkipFromScanning.class}),
        includeFilters = @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = {Helper.class})
)
public class AppConfig {

    @Bean
    public Student getMaleStudent(){
        return new Student("ahmed", "Hesham", "graduated", "Male");
    }

    @Bean
    public Student getFemalStudent(){
        return new Student("mona", "Hesham", "12th", "Female");
    }



}
