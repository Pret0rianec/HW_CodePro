package ru.hogwarts.school.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.StudentRepository;

import java.util.*;

@Service
public class StudentService {
    private static final Logger logger = LoggerFactory.getLogger(StudentService.class);

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student addStudent(Student student) {
        logger.info("Was invoked method for add student");
        logger.debug("Saving student: {}", student);
        return studentRepository.save(student);
    }

    public Student getByIdStudent(Long id) {
        logger.info("Was invoked method for get student by id = {}", id);
        return studentRepository.findById(id).orElseGet(() -> {
            logger.error("There is no student with id = {}", id);
            return null;
        });
    }

    public List<Student> getAllStudent() {
        logger.info("Was invoked method for get all students");
        return studentRepository.findAll();
    }

    public Student updateStud(Long id, Student updateStudent) {
        logger.info("Was invoked method for update student with id = {}", id);
        if (!studentRepository.existsById(id)) {
            logger.error("Cannot update: student with id = {} not found", id);
            return null;
        }
        updateStudent.setId(id);
        logger.debug("Updating student data: {}", updateStudent);
        return studentRepository.save(updateStudent);
    }

    public boolean removeByIdStudent(Long id) {
        logger.info("Was invoked method for remove student with id = {}", id);
        if (studentRepository.existsById(id)) {
            studentRepository.deleteById(id);
            logger.debug("Student with id = {} was successfully deleted", id);
            return true;
        }
        logger.warn("Attempted to delete non-existent student with id = {}", id);
        return false;
    }

    public List<Student> filterByAge(int age) {
        logger.info("Was invoked method for filter students by age = {}", age);
        if (age <= 0) {
            logger.warn("Requested filtering with non-positive age: {}", age);
        }
        return studentRepository.findById(age);
    }

    public Collection<Student> findByAgeBetween(int min, int max) {
        logger.info("Was invoked method for find students by age between {} and {}", min, max);
        if (min > max) {
            logger.warn("Minimum age ({}) is greater than maximum age ({})", min, max);
        }
        ;
        return studentRepository.findByAgeBetween(min, max);
    }

    public Integer getTotalCountOfStudents() {
        logger.info("Was invoked method for get total count of students");
        return studentRepository.getTotalCountOfStudents();
    }

    public Double getAverageAgeOfStudents() {
//        Double averageAge = studentRepository.getAverageAgeOfStudents();
//        return averageAge != null ? averageAge : 0.0;
        return studentRepository.findAll().stream()
                .mapToInt(Student::getAge)
                .average()
                .orElse(0.0);
    }

    public List<Student> getLastFiveStudents() {
        logger.info("Was invoked method for get last five students");
        return studentRepository.getLastFiveStudents();
    }

    public List<String> getStudentNameStartsWithH() {
        return studentRepository.findAll().stream()
                .map(Student::getName)
                .filter(name -> name != null && (name.startsWith("H")))
                .map(String::toUpperCase)
                .sorted()
                .toList();
    }

    public void printStudentsParallel() {
        List<Student> students = studentRepository.findAll();
        if (students.size() < 6) {
            System.out.println("There are fewer than 6 students in the database.");
            return;
        }
        System.out.println(students.get(0).getName());
        System.out.println(students.get(1).getName());

        Thread thread1 = new Thread(() -> {
            System.out.println(students.get(2).getName());
            System.out.println(students.get(3).getName());
        });
        Thread thread2 = new Thread(() -> {
            System.out.println(students.get(4).getName());
            System.out.println(students.get(5).getName());
        });
        thread1.start();
        thread2.start();
    }

    public void printStudentsSynchronized() {
        List<Student> students = studentRepository.findAll();
        if (students.size() < 6) {
            System.out.println("There are fewer than 6 students in the database.");
            return;
        }
        printName(students.get(0).getName());
        printName(students.get(1).getName());

        Thread thread1 = new Thread(() -> {
            printName(students.get(2).getName());
            printName(students.get(3).getName());
        });
        Thread thread2 = new Thread(() -> {
            printName(students.get(4).getName());
            printName(students.get(5).getName());
        });
        thread1.start();
        thread2.start();
    }

    private synchronized void printName(String name) {
        System.out.println(name);
    }
}
