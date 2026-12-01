import javax.print.attribute.DateTimeSyntax;
import javax.print.attribute.standard.DateTimeAtCompleted;
import java.sql.Time;
import java.time.LocalDate;
import java.util.*;
import java.util.function.*;
import java.io.*;

public class Main {
    public static void main (String[] args) throws IOException {
//        File f1 = new File("D:\\code\\java\\javaone\\src\\abc.txt");
//        f1.createNewFile();
//        FileWriter f2 = new FileWriter(".\\src\\abc.txt");
//        f2.write("Welcome to File Handling \n");
//        f2.append("Stored in another folder");
//        f2.close();
//        FileReader f3 = new FileReader(".\\src\\abc.txt");
//        System.out.println((char)f3.read());
//
//        System.out.println(f1.exists());
//        System.out.println(f1.getName());
//        System.out.println(f1.getAbsolutePath());
//        System.out.println(f1.getPath());
//        System.out.println(f1.length());


//        Predicate<Integer> isEven = n -> n % 2 == 0;
//        System.out.println(isEven.test(4));
//
//        Predicate<Integer> isOdd = isEven.negate();
//
//        Predicate<Double> isElligible = n -> n >= 60;
//        System.out.println(isElligible.test(75.5));
//        System.out.println(isElligible.test(45.5));
//
//        Predicate<Integer> p1 = n -> n > 10;
//        Predicate<Integer> result = isEven.and(p1);
//
//        System.out.println(result.test(15));
//
//        List<Integer> list = Arrays.asList(10, 15, 20, 25, 30, 35);
//
//        list.stream()
//                .filter(isEven)
//                .forEach(System.out::println);




//        Function<Integer, Integer> square = num -> num * num;
//        Function<Integer, Integer> add10 = num -> num += 10;
//
//        Function<Integer, Integer> andThen = square.andThen(add10);
//        Function<Integer, Integer> compose = square.compose(add10);
//
//        Function<Integer, Integer> prevFunc = square;
//
//        System.out.println(andThen.apply((6)));
//        System.out.println(compose.apply((6)));




//        Student student = new Student("Ravi", 22);
//
//        Consumer<Student> display = student1 -> {
//            System.out.println("Name: " + student.name);
//            System.out.println("Age: " + student.age);
//        };
//
//        display.accept(student);



//        Supplier<Integer> randomNumber = () -> new Random().nextInt(100);
//        System.out.println(randomNumber.get());
//
//        Supplier<LocalDate> dateAtCompletedSupplier = () -> new LocalDate();
//        System.out.println(dateAtCompletedSupplier.get());
//
//        Supplier<Time> TimeAtCompletedSupplier = () -> new Time();
//        System.out.println(TimeAtCompletedSupplier.get());



//------------Method reference
//--------------------Reference to a static method(ClassName::methodName)
        Function<String, Integer> parsing = Integer::parseInt;
        System.out.println(parsing.apply("100"));

        List<String> list = Arrays.asList("Ravi", "Adarsh", "Ishaan", "Bhanu", "Dev");

        list.sort(String::compareToIgnoreCase);

        System.out.println(list);
    }
}

class Student {
    String name;
    int age;

    Student (String name, int age) {
        this.name = name;
        this.age = age;
    }
}