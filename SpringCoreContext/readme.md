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
    context.getBean("studentService", Student
