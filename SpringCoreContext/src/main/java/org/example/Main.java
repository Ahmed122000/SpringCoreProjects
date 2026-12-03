package org.example;

import org.example.controller.StudentController;
import org.example.entity.Student;
import org.example.repository.StudentRepository;
import org.example.service.StudentService;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.context.support.GenericApplicationContext;



import static org.springframework.beans.factory.config.BeanDefinition.SCOPE_PROTOTYPE;
import static org.springframework.beans.factory.config.BeanDefinition.SCOPE_SINGLETON;

public class Main {
    static final Student S = new Student("Ahmed", "Hesham", "Graduated", "Male");

    //this method discuss only the injection but not beans so there is no scope in this area
    public static void buildContextManually (){
        //building the object graph (manually inject each object)
        StudentRepository studentRepository= new StudentRepository();
        StudentService studentService = new StudentService(studentRepository);
        StudentController studentController = new StudentController(studentService);
        System.out.println(studentRepository);
        System.out.println(studentService);
        System.out.println(studentController);

        studentController.saveStudent(S);
    }

    public static void buildXMLContext() {
        try(var context = new ClassPathXmlApplicationContext("ApplicationContext.xml"))
        {
            //test prototype scope
            StudentRepository studentRepository1 = context.getBean("studentRepository", StudentRepository.class);
            StudentRepository studentRepository2 = context.getBean("studentRepository", StudentRepository.class);

            //test singleton scope
            StudentService studentService1 = context.getBean("studentService", StudentService.class);
            StudentService studentService2 = context.getBean("studentService", StudentService.class);

            //test injecting prototype in singleton
            StudentController studentController = context.getBean("studentController", StudentController.class);
            System.out.println("student repository1: " + studentRepository1);
            System.out.println("student repository2: " + studentRepository2);
            System.out.println("are they equal: " + (studentRepository1 == studentRepository2));
            System.out.println("student service1: " + studentService1);
            System.out.println("student service2: " + studentService2);
            System.out.println("are they equal: " + (studentService1 == studentService2));
            System.out.println("does injection the same: " + (studentService1.getRepository() == studentService2.getRepository()));

            System.out.println("does injection = new one: " +
                    (studentService1.getRepository() == context.getBean("studentRepository", StudentRepository.class)));

            System.out.println("student controller: " + studentController);

            studentController.saveStudent(S);
        }
    }

    public static void buildGenericContext(){
        try(var context = new GenericApplicationContext()) {
            context.registerBean("studentRepository", StudentRepository.class, repo -> repo.setScope(SCOPE_PROTOTYPE));
            context.registerBean("studentService", StudentService.class, service -> service.setScope(SCOPE_SINGLETON));
            context.registerBean("studentController", StudentController.class);
            context.refresh();

            StudentRepository repo1 = (StudentRepository) context.getBean("studentRepository");
            StudentRepository repo2 = (StudentRepository) context.getBean("studentRepository");
            System.out.println("Repository1: " + repo1);
            System.out.println("Repository2: " + repo2);
            System.out.println("are they equal: " + (repo1 == repo2));

            StudentService service1 = (StudentService) context.getBean("studentService");
            StudentService service2 = (StudentService) context.getBean("studentService");
            System.out.println("Service1: " + service1);
            System.out.println("Service2: " + service2);
            System.out.println("are they equal: " + (service1 == service2));
            System.out.println("does injection the same: " + (service1.getRepository() == service2.getRepository()));

            System.out.println("does injection = new one: " +
                    (service1.getRepository() == context.getBean("studentRepository", StudentRepository.class)));

            StudentController controller = (StudentController) context.getBean("studentController");
            controller.saveStudent(S);
        }
    }
    public static void main(String[] args) {

        System.out.println("Building the context manually...");
        buildContextManually();
        System.out.println("----------------------------------");

        //Inject objects based on XML file
        System.out.println("Building the context with XML file...");
        buildXMLContext();
        System.out.println("----------------------------------");


        //Control the context to add objects
        System.out.println("Building the context with Generic...");
        buildGenericContext();
        System.out.println("----------------------------------");
    }

}
