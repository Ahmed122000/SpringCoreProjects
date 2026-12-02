# Spring Core – Understanding Annotations

## 📌 Project Overview

The main purpose of this project is to dive deeper into Spring Core annotations, understand how they work, and learn how to use and manage them in a Spring application.

Instead of building a complete functional application, this project focuses on experimenting with different annotations, understanding their purposes, and observing how Spring handles beans and dependencies inside the IoC container.

Throughout this project, we explored several annotations and discovered the following:

---

## 1. Stereotype Annotations

Stereotype annotations are used to identify classes that Spring should manage as beans through component scanning.

The main stereotype annotations are:

### `@Component`

- The general-purpose stereotype annotation.
- It marks a class as a Spring-managed component.
- It is the base annotation (meta-annotation) for the other common stereotype annotations.

### `@Service`

- Used to identify classes belonging to the service layer.
- It does not introduce additional core bean-management behavior compared to `@Component`.
- Its main advantage is providing better readability and making the application's architecture clearer.

### `@Repository`

- Used to identify classes belonging to the persistence or data-access layer.
- In addition to being a stereotype annotation, it supports persistence exception translation.
- Spring can translate technology-specific persistence exceptions into Spring's common `DataAccessException` hierarchy, making database-related exception handling more consistent.

### `@Controller`

- Used to identify classes belonging to the presentation or web controller layer.
- It is intended for handling incoming web requests.
- When combined with annotations such as `@RequestMapping`, `@GetMapping`, and `@PostMapping`, it allows Spring MVC to map HTTP requests to specific methods.

**Important:** All these annotations are specialized forms of `@Component`. They register classes as Spring-managed beans while communicating their intended responsibility within the application.

---

## 2. `@Autowired` – Dependency Injection

`@Autowired` is used to tell Spring to resolve and inject the required dependencies into a bean.

There are three common approaches to dependency injection:

### 1. Constructor Injection

The dependency is provided through the class constructor.

```java
@Service
public class StudentService {

    private final StudentRepository repository;

    @Autowired
    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }
}
```

**Why is it recommended?**

- Makes dependencies explicit.
- Allows dependencies to be declared as `final`.
- Makes unit testing easier because dependencies can be provided directly.
- Ensures that required dependencies are available when the object is created.

Constructor injection is generally the recommended approach.

**Note:** Since Spring 4.3, `@Autowired` is optional when a class has only one constructor. Spring automatically uses that constructor for dependency injection.

If a class has multiple constructors, you may need `@Autowired` to indicate which constructor Spring should use.

### 2. Setter Injection

The dependency is provided through a setter method.

```java
@Service
public class StudentService {

    private StudentRepository repository;

    @Autowired
    public void setRepository(StudentRepository repository) {
        this.repository = repository;
    }
}
```

Useful when a dependency is optional or when it needs to be configurable after object construction.

Unlike constructor injection, the dependency can be changed after the object has been created.

### 3. Field Injection

The dependency is injected directly into the class field.

```java
@Service
public class StudentService {

    @Autowired
    private StudentRepository repository;
}
```

Although it is easy to write, field injection is generally discouraged.

Reasons include:

- Makes unit testing harder because dependencies cannot be provided through the constructor.
- Dependencies cannot be declared `final`.
- Hides the dependencies required by the class.
- Makes the class more dependent on Spring's injection mechanism.

**Conclusion:** Constructor injection is the preferred approach for required dependencies.

---

## 3. `@Primary` and `@Qualifier`

Sometimes we inject an interface that has multiple implementations registered as Spring beans.

For example:

```java
public interface PaymentMethod {
    void pay();
}
```

We have two implementations:

```java
@Component
public class CreditCardPayment implements PaymentMethod {

    @Override
    public void pay() {
        System.out.println("Paying using credit card");
    }
}
```

```java
@Component
public class CashPayment implements PaymentMethod {

    @Override
    public void pay() {
        System.out.println("Paying using cash");
    }
}
```

Now consider:

```java
@Service
public class PaymentService {

    private final PaymentMethod paymentMethod;

    public PaymentService(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}
```

Spring finds two implementations of `PaymentMethod` and cannot determine which one should be injected.

This results in a `NoUniqueBeanDefinitionException`.

We can solve this problem using `@Primary` or `@Qualifier`.

### `@Primary`

We can mark one implementation as the default choice:

```java
@Primary
@Component
public class CreditCardPayment implements PaymentMethod {
}
```

Now Spring prefers `CreditCardPayment` when resolving an injection point of type `PaymentMethod`, unless a more specific qualifier is provided.

### `@Qualifier`

Alternatively, we can explicitly select the required bean:

```java
@Service
public class PaymentService {

    private final PaymentMethod paymentMethod;

    public PaymentService(
            @Qualifier("cashPayment") PaymentMethod paymentMethod) {

        this.paymentMethod = paymentMethod;
    }
}
```

The qualifier value normally matches the bean name.

We can also define a custom bean name:

```java
@Component("creditCard")
public class CreditCardPayment implements PaymentMethod {
}
```

Then inject it using:

```java
public PaymentService(
        @Qualifier("creditCard") PaymentMethod paymentMethod) {
    this.paymentMethod = paymentMethod;
}
```

### What is the difference?

Both annotations help Spring resolve multiple candidates:

- `@Primary`: Defines the preferred implementation when multiple candidates exist.
- `@Qualifier`: Explicitly identifies which bean should be injected.

A qualifier takes precedence over the primary designation when selecting a matching bean.

### Why inject an interface instead of its implementation?

An important question is:

**Why should we inject an interface if we already know which implementation we need?**

The answer is abstraction and loose coupling.

Instead of making `PaymentService` directly dependent on `CreditCardPayment`, we make it depend on the `PaymentMethod` contract.

This provides several advantages:

- Easier replacement of implementations.
- Better maintainability.
- Easier unit testing and mocking.
- Less coupling between classes.
- More flexibility when adding new implementations.

Even if we currently have only one implementation, depending on an interface can still be beneficial because it separates what a class needs from how that functionality is implemented.

---

## 4. `@Configuration`, `@Bean`, and `@ComponentScan`

These annotations are essential for understanding how Spring registers and manages beans.

### `@Configuration`

A class-level annotation that identifies a Java class as a source of bean definitions.

```java
@Configuration
public class AppConfig {

}
```

Spring processes this configuration class when initializing the application context.

It checks its configuration metadata, processes component scanning instructions, and registers the beans defined through its `@Bean` methods.

### `@Bean`

A method-level annotation used to explicitly register an object as a Spring-managed bean.

It is particularly useful when:

- We don't have access to the source code of the class.
- We need to register a third-party library class as a bean.
- We want more control over object creation and configuration.

Example:

```java
@Configuration
public class AppConfig {

    @Bean
    public Student student() {
        return new Student(
                "Ahmed",
                "Hesham",
                "Graduated",
                "Male"
        );
    }
}
```

Spring executes the method and registers its returned object inside the application context.

By default, the bean name is the method name (`student`), and its scope is singleton.

### `@ComponentScan`

Used to define the packages Spring should scan to discover components and register them as beans.

```java
@Configuration
@ComponentScan(basePackages = "org.example")
public class AppConfig {
}
```

Spring scans the specified package and its subpackages.

We can also customize component scanning using filters.

#### `excludeFilters`

Used to exclude specific classes from component scanning based on certain criteria.

For example:

```java
@ComponentScan(
    basePackages = "org.example",
    excludeFilters = @ComponentScan.Filter(
        type = FilterType.ANNOTATION,
        classes = DeprecatedComponent.class
    )
)
```

This excludes classes annotated with `@DeprecatedComponent` from being discovered through this component scan.

#### `includeFilters`

Used to include components that match specific criteria.

For example, we can create a custom annotation:

```java
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Helper {
}
```

Then:

```java
@ComponentScan(
    basePackages = "org.example",
    includeFilters = @ComponentScan.Filter(
        type = FilterType.ANNOTATION,
        classes = Helper.class
    )
)
```

This adds classes annotated with `@Helper` as candidates for component scanning.

#### `useDefaultFilters`

- `true` by default.
- Controls whether Spring uses its default component scanning filters.
- Setting it to `false` disables the default filters, allowing us to rely on our custom include filters.

For example:

```java
@ComponentScan(
    basePackages = "org.example",
    useDefaultFilters = false,
    includeFilters = @ComponentScan.Filter(
        type = FilterType.ANNOTATION,
        classes = Helper.class
    )
)
```

Now Spring will discover components matching the custom `@Helper` filter rather than automatically discovering the usual stereotype annotations.

#### Available Filter Types

Spring provides several filter types:

| Filter Type | Purpose |
|---|---|
| `ANNOTATION` | Matches classes based on annotations. |
| `ASSIGNABLE_TYPE` | Matches a specific class or its subtypes. |
| `ASPECTJ` | Matches classes using AspectJ type patterns. |
| `REGEX` | Matches classes using regular expressions. |
| `CUSTOM` | Uses a custom `TypeFilter` implementation. |

---

## 5. `@Lazy` – Lazy Initialization

By default, Spring eagerly initializes singleton beans during application context initialization.

However, sometimes we want to delay bean creation until the bean is actually requested.

This is where `@Lazy` comes in.

```java
@Component
@Lazy
public class LazyStudent {

    public LazyStudent() {
        System.out.println("LazyStudent Created!");
    }
}
```

When Spring discovers this class during component scanning, it registers its bean definition but delays creating the actual object.

The object is instantiated when it is first requested.

For example:

```java
ApplicationContext context =
        new AnnotationConfigApplicationContext(AppConfig.class);

System.out.println("Context initialized!");

LazyStudent student =
        context.getBean(LazyStudent.class);
```

Expected output:

```text
Context initialized!
LazyStudent Created!
```

### Important Experiment: `@Lazy` and `getBean()`

During our experiment, we noticed something interesting.

We used the following code to inspect all registered beans:

```java
String[] beanNames = context.getBeanDefinitionNames();

for (String beanName : beanNames) {

    Object bean = context.getBean(beanName);

    System.out.println(
        beanName + " -> " + bean.getClass().getName()
    );
}
```

Initially, we expected the lazy bean to be created only when explicitly requested.

However, we discovered that it was created while iterating through the beans.

**Why?**

Because `getBean()` does not simply retrieve bean metadata. It requests the actual bean instance.

If the bean has not been instantiated yet, Spring creates it when requested.

Therefore:

- `getBeanDefinitionNames()` retrieves the registered bean names.
- `getBean()` retrieves the actual bean instance and may trigger its creation.
- `getBeanDefinition()` retrieves metadata about a bean definition without requesting the bean instance.

This experiment helped us understand the difference between registering a bean definition and instantiating the actual bean.

**Important:** A lazy singleton can also be instantiated during startup if an eagerly initialized bean requires it as a dependency.

---

## 6. General Observations and Conclusions

Throughout this project, we explored how Spring manages objects and dependencies through annotations.

Some important observations:

1. Spring manages objects through its IoC container rather than requiring us to instantiate every dependency manually.
2. Component scanning allows Spring to discover and register components automatically.
3. `@Bean` provides another way to register objects, especially when working with third-party classes.
4. Dependency Injection reduces coupling between classes and makes the application easier to maintain and test.
5. `@Primary` and `@Qualifier` help Spring resolve ambiguity when multiple beans share the same type.
6. Bean definitions and bean instances are different concepts. Registering a bean does not necessarily mean that its object has already been created.
7. Lazy initialization allows us to control when certain beans are instantiated.

---

## 🎯 Project Goal

This project is an ongoing learning experiment.

The goal is not to build a complete application but to understand Spring Core concepts by implementing small examples, testing different scenarios, and observing the behavior of the Spring container.

The best way to understand a Spring annotation is not just to know what it does, but to experiment with it, remove it, change its configuration, and observe how Spring reacts.