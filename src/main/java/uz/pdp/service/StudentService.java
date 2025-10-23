package uz.pdp.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import uz.pdp.entity.Group;
import uz.pdp.entity.Student;


import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static uz.pdp.utill.AppUtills.intScanner;
import static uz.pdp.utill.AppUtills.strScanner;

public class StudentService {

    public static void run() throws URISyntaxException, IOException, InterruptedException {

        w:
        while (true) {
            showStudentMenu();
            switch (intScanner.nextInt()) {

                case 1 -> showAllStudent();
                case 2 -> showSingleStudentById();
                case 3 -> createdNewStudent();
                case 4 -> updateStudent();
                case 5 -> deleteStudent();
                case 6 -> {
                    break w;
                }
                default -> {
                    System.out.println("Enter valid command..");
                }
            }
        }
    }

    private static void deleteStudent() throws URISyntaxException, IOException, InterruptedException {
        System.out.print("Enter student id: ");
        long studentId = intScanner.nextLong();

        String url = "http://localhost:8080/api/students/" + studentId;

        HttpClient client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_2)
                .build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(url))
                .DELETE()
                .build();

        HttpResponse<String> response = client
                .send(request, HttpResponse.BodyHandlers.ofString());

        int statusCode = response.statusCode();
        if (statusCode == 204) {
            System.out.println("Student is deleted..🎉");
        } else {
            System.out.println("Something went wrong..❌");
        }
        System.out.println("---------------------");
    }

    private static void updateStudent() throws URISyntaxException, IOException, InterruptedException {
        System.out.print("Enter student id: ");
        long id = intScanner.nextLong();
        System.out.print("Enter student new name: ");
        String name = strScanner.nextLine();
        System.out.print("Enter student get age: ");
        Integer age = intScanner.nextInt();
        System.out.print("Enter student get gpa: ");
        Double gpa = intScanner.nextDouble();
        System.out.println("New student group id: ");
        Group groupId = Group.builder()
                .id(intScanner.nextLong())
                .build();
        Student newStudent = Student.builder()
                .id(id)
                .name(name)
                .age(age)
                .gpa(gpa)
                .group(groupId)
                .build();

        Gson gson = new GsonBuilder().create();
        String jsonBody = gson.toJson(newStudent);


        String url = "http://localhost:8080/api/students/" + id;


        HttpClient client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_2)
                //.connectTimeout(Duration.of(1000, TimeUnit.MILLISECONDS.toChronoUnit()))
                .build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(url))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        HttpResponse<String> response = client
                .send(request, HttpResponse.BodyHandlers.ofString());

        String body = response.body();
        if (response.statusCode() == 204) {
            Group group = gson.fromJson(body, Group.class);
            System.out.println(group);
            System.out.println("Group is updated...🎉");
        } else {
            System.out.println(body);
        }
        System.out.println("---------------------");
    }

    private static void createdNewStudent() throws URISyntaxException, IOException, InterruptedException {
        System.out.print("Enter student full name: ");
        String fullName = strScanner.nextLine();
        System.out.print("Enter student age: ");
        int age = intScanner.nextInt();
        System.out.print("Enter student GPA: ");
        double gpa = intScanner.nextDouble();
        System.out.print("New student group id: ");
        Group groupId = Group.builder()
                .id(intScanner.nextLong())
                .build();


        Student student = Student.builder()
                .name(fullName)
                .age(age)
                .gpa(gpa)
                .group(groupId)
                .build();

        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String json = gson.toJson(student);

        String url = "http://localhost:8080/api/students";

        HttpClient client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_2)
                .build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 204) {
            Student createdStudent = gson.fromJson(response.body(), Student.class);
            System.out.println("New student is created... ");
        } else {
            System.err.println("Error: " + response.statusCode());
            System.err.println(response.body());
        }

        System.out.println("----------------------------------------------");
    }


    private static void showSingleStudentById() throws URISyntaxException, IOException, InterruptedException {
        System.out.print("Enter Student id (int): ");
        long studentId = intScanner.nextLong();

        String url = "http://localhost:8080/api/students/" + studentId;

        HttpClient client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_2)
                .build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(url))
                .GET()
                .build();

        HttpResponse<String> response = client
                .send(request, HttpResponse.BodyHandlers.ofString());

        String body = response.body();

        if (body == null || body.isEmpty()) {
            System.out.printf("Id=%d li student mavjud emas❌%n", studentId);
        } else {
            Gson gson = new GsonBuilder().create();
            Student students = gson.fromJson(body, Student.class);
            System.out.println(students);
        }
        System.out.println("---------------------");
    }

    private static void showAllStudent() throws URISyntaxException, IOException, InterruptedException {
        String url = "http://localhost:8080/api/students";


        HttpClient client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_2)
                //.connectTimeout(Duration.of(1000, TimeUnit.MILLISECONDS.toChronoUnit()))
                .build();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(new URI(url))
                .GET()
                .build();

        HttpResponse<String> response = client
                .send(request, HttpResponse.BodyHandlers.ofString());

        String body = response.body();
        Gson gson = new GsonBuilder().create();
        Student[] st = gson.fromJson(body, Student[].class);
        for (Student students : st) {
            System.out.println(students);
        }
        System.out.println("---------------------");
//      System.out.println(body);
    }

    private static void showStudentMenu() {
        System.out.println("""
                1. Show all students
                2. Show single student by id
                3. Create new student
                4. Update student
                5. Delete student
                6. Back to menu
                """);
    }
}
