package org.example;

import org.example.controller.StudentController;
import org.example.entity.LazyStudent;
import org.example.entity.Student;
import org.springframework.beans.factory.NoUniqueBeanDefinitionException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;

//@Configuration
public class Main {

    public static void main(String[] args) {

        ApplicationContext context =
                new AnnotationConfigApplicationContext(AppConfig.class);

        StudentController controller =
                context.getBean(StudentController.class);

        Student student = new Student(
                "Ahmed",
                "Hesham",
                "Graduated",
                "Male"
        );
        System.out.println("Trying to use the system......");
        System.out.println("Saving a new student...");
        System.out.println("==========================================");
        controller.saveStudent(student);
        System.out.println("------------------------------------------");

        System.out.println("Go through all Beans in the Context: ");
        System.out.println("==========================================");
        String[] beanNames = context.getBeanDefinitionNames();
        for (String beanName : beanNames) {
            Object bean = context.getBean(beanName);
            System.out.println(beanName + " -> " + bean.getClass().getName());
        }
        System.out.println("--------------------------------------------");
        System.out.println("Check Class Student (is was registered many times)");
        System.out.println("==========================================");
        try {
            Student tempStudent = context.getBean(Student.class);
        }catch(NoUniqueBeanDefinitionException ex){
            System.out.println("this class is registered in different ways as beans");
        }
        System.out.println("--------------------------------------------");
        System.out.println("get the object by name instead of Class");
        System.out.println("==========================================");
        try {
            Student tempStudent = context.getBean("student", Student.class);
            System.out.println("Object is injected successfully!!");
        }catch(NoUniqueBeanDefinitionException ex){
            System.out.println("There is a problem with Bean Injection...");
        }

        System.out.println("------------------------------------------------");

        LazyStudent lzstudent = context.getBean(LazyStudent.class);
        System.out.println(lzstudent);
    }

}
