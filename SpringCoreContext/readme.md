# Spring Core: IoC Container, Dependency Injection & Bean Scopes

## 1. Introduction

This project is a collection of small experiments designed to understand the fundamentals of Spring Core, particularly:

- Inversion of Control (IoC).
- Dependency Injection (DI).
- Spring IoC Container and ApplicationContext.
- Bean registration and retrieval.
- Bean Scopes (Singleton and Prototype).
- Different approaches to configuring and managing Spring beans.

The goal is not to build a fully functional application, but to experiment with Spring's behavior and understand what happens behind the scenes.

---

## 2. Dependency Injection (DI)

In traditional Java development, we create objects manually using the `new` keyword and inject them into other objects whenever they are needed.

For example:

```java
StudentRepository repository = new StudentRepository();
StudentService service = new StudentService(repository);
StudentController controller = new StudentController(service);
```

Here, we are responsible for:
- Creating the objects.
- Managing their dependencies.
- Injecting each dependency into the appropriate object.

Spring simplifies this process through **Inversion of Control (IoC)** and **Dependency Injection (DI)**.

Instead of creating and connecting objects manually, we tell Spring which objects (beans) are needed and what their dependencies are.

Spring's IoC Container takes responsibility for:
- Creating and managing beans.
- Resolving their dependencies.
- Injecting dependencies automatically.
- Managing their lifecycle and scopes.

The container maintains bean definitions and manages the resulting objects. Singleton beans are cached and reused, while Prototype beans are created when requested.

**The main difference:** Instead of controlling object creation and dependency injection ourselves, we delegate this responsibility to Spring.

---

## 3. Bean Scopes

A bean scope defines the lifecycle and instance-sharing behavior of a bean managed by Spring.

Spring provides several scopes, but this project focuses on the two main scopes used in a standard standalone Spring application:

### 3.1 Singleton (Default)

Singleton is the default scope in Spring.

It means that Spring creates one instance per bean definition per IoC container and reuses that instance whenever the bean is requested.

For example:

```java
StudentService service1 =
    context.getBean("studentService", StudentService.class);

StudentService service2 =
    context.getBean("studentService", StudentService.class);

System.out.println(service1 == service2); // true
```

Both references point to the same object.

**Important:** Spring Singleton scope is not exactly the same as the Singleton Design Pattern.

The Singleton Design Pattern restricts a class to one instance according to its implementation.

Spring Singleton scope means one managed instance per bean definition within a particular container. The same Java class can have multiple bean definitions, each with its own Singleton instance.

### 3.2 Prototype

Prototype scope tells Spring to create a new instance whenever that bean is requested from the container.

For example:

```java
StudentRepository repository1 =
    context.getBean("studentRepository", StudentRepository.class);

StudentRepository repository2 =
    context.getBean("studentRepository", StudentRepository.class);

System.out.println(repository1 == repository2); // false
```

Each request returns a different object.

**Important:** Prototype scope does not mean Spring creates a new object every time the dependency is accessed. It creates a new instance whenever the bean is requested from the container.

---

## 4. Dependency Injection and Scope Combinations

What happens when we inject beans with different scopes into each other?

To understand this, we need to distinguish between the scope of the dependent bean and the scope of its dependency.

The following experiments demonstrate the behavior.

### 4.1 Singleton into Singleton

```text
Singleton Service
       |
       v
Singleton Repository
```

- Spring creates one instance of the Service.
- Spring creates one instance of the Repository.
- The same Repository instance is injected into the Service.

**Result:** Both beans are shared instances.

### 4.2 Prototype into Singleton

```text
Singleton Service
       |
       v
Prototype Repository
```

This behavior is particularly interesting.

- Spring creates one instance of the Singleton Service.
- During its creation, Spring requests a Repository.
- Spring creates a new Prototype Repository and injects it into the Service.
- The Service keeps that repository reference.

Even if we retrieve the Service multiple times, we get the same Service instance with the same Repository reference.

**Result:** The injected Prototype dependency behaves like a shared dependency in this scenario.

Requesting another Repository directly from the context will create a different instance, but it will not replace the Repository already injected into the Service.

### 4.3 Singleton into Prototype

```text
Prototype Service 1 ----\
                         \
Prototype Service 2 ------> Singleton Repository
                         /
Prototype Service 3 ----/
```

- Every request for the Prototype Service creates a new Service instance.
- Each new Service requires a Repository.
- Spring injects the same Singleton Repository instance into every Service.

**Result:** Different Service instances share the same Repository instance.

### 4.4 Prototype into Prototype

```text
Prototype Service 1 --> Prototype Repository 1

Prototype Service 2 --> Prototype Repository 2

Prototype Service 3 --> Prototype Repository 3
```

- Every request creates a new Service instance.
- Every Service creation requests a Repository.
- Spring creates a new Prototype Repository for each Service creation.

**Result:** Each Service instance receives a different Repository instance.

### Summary

| Dependent Bean | Dependency Bean | Expected Behavior |
|---|---|---|
| Singleton | Singleton | Same dependency instance |
| Singleton | Prototype | Same injected dependency instance |
| Prototype | Singleton | Same dependency instance across all dependent instances |
| Prototype | Prototype | Different dependency instance for each dependent instance |

**Important Note:** These results describe normal constructor injection. Spring does not automatically resolve a new Prototype dependency every time an already-created Singleton accesses its dependency.

To obtain a fresh Prototype instance whenever needed, we can investigate `ObjectProvider<T>` or other lookup mechanisms.

---

## 5. Managing the Spring ApplicationContext

The ApplicationContext represents the Spring IoC Container and provides functionality for registering, managing, and retrieving beans.

There are several ways to configure and initialize the container.

This project explores three approaches before moving further into annotation-based configuration.

### 5.1 GenericApplicationContext (Programmatic Registration)

We can create a `GenericApplicationContext` and register beans programmatically.

Example:

```java
var context = new GenericApplicationContext();

context.registerBean(
    "studentRepository",
    StudentRepository.class,
    repo -> repo.setScope(SCOPE_PROTOTYPE)
);

context.registerBean(
    "studentService",
    StudentService.class,
    service -> service.setScope(SCOPE_SINGLETON)
);

context.registerBean(
    "studentController",
    StudentController.class
);

context.refresh();
```

We can register beans by providing:
- Bean name (ID).
- Bean class.
- Additional configuration, such as scope.

If no scope is specified, the default is Singleton.

**Important: Refreshing the Context**

We must call:

```java
context.refresh();
```

before retrieving beans.

The `refresh()` operation initializes the application context, processes its bean definitions, and creates non-lazy Singleton beans.

It is not simply flushing the context. It is an important lifecycle operation that prepares the container for use.

### 5.2 ClassPathXmlApplicationContext (XML Configuration)

Another approach is to define beans and their configurations in an XML file.

Example:

```xml
<bean id="studentRepository"
      class="org.example.repository.StudentRepository"
      scope="prototype">
</bean>

<bean id="studentService"
      class="org.example.service.StudentService"
      scope="singleton">
    <constructor-arg ref="studentRepository"/>
</bean>

<bean id="studentController"
      class="org.example.controller.StudentController">
    <constructor-arg ref="studentService"/>
</bean>
```

Then initialize the context:

```java
ApplicationContext context =
    new ClassPathXmlApplicationContext("ApplicationContext.xml");
```

Spring reads the XML configuration, registers the bean definitions, resolves dependencies, and manages the beans.

We can retrieve beans using:

```java
StudentService service =
    context.getBean("studentService", StudentService.class);
```

The dependency injection is handled automatically by Spring.

### 5.3 Annotation-Based Configuration

Spring also supports Java-based configuration using annotations.

For example:

```java
@Configuration
public class AppConfig {

    @Bean
    @Scope("prototype")
    public StudentRepository studentRepository() {
        return new StudentRepository();
    }

    @Bean
    @Scope("singleton")
    public StudentService studentService(Repo repository) {
        return new StudentService(repository);
    }

    @Bean
    public StudentController studentController(StudentService service) {
        return new StudentController(service);
    }
}
```

We initialize the context using:

```java
var context =
    new AnnotationConfigApplicationContext(AppConfig.class);
```

Some important annotations to investigate:

| Annotation | Purpose |
|---|---|
| `@Configuration` | Marks a class as a source of bean definitions. |
| `@Bean` | Registers the object returned by a configuration method as a Spring bean. |
| `@Scope` | Defines the scope of a bean. |
| `@Component` | Marks a class as a Spring-managed component. |
| `@Service` | Stereotype annotation for service-layer components. |
| `@Repository` | Stereotype annotation for persistence-layer components. |
| `@ComponentScan` | Tells Spring where to search for annotated components. |
| `@Autowired` | Supports automatic dependency injection. |

---

## 6. Project Experiments

The project uses the same Student application structure to compare different approaches to dependency injection and bean management.

The experiments include:

1. Creating and injecting objects manually using Java.
2. Registering beans using XML configuration.
3. Registering beans programmatically using `GenericApplicationContext`.
4. Comparing Singleton and Prototype behavior.
5. Injecting Prototype beans into Singleton beans.
6. Comparing injected dependencies with objects retrieved directly from the context.
7. Investigating how different bean scopes interact.

The main testing technique is comparing object references using the `==` operator.

This allows us to determine whether two references point to the same object or different objects.

---

## 7. Learning Objectives

By completing these experiments, the goal is to understand:

- How Spring manages object creation.
- What the IoC Container actually does.
- How Dependency Injection works.
- The difference between manual DI and Spring-managed DI.
- How bean scopes affect object creation and reuse.
- How dependency scopes interact with each other.
- How to register and retrieve beans using different configuration approaches.
- How to investigate Spring behavior through practical experiments.

---

**Note:** This is a learning project, not a production application. Its purpose is to understand Spring Core concepts through small, isolated experiments rather than implement complete business functionality.
