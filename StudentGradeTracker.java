/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.first;

/**
 *
 * @author The Ghost
 */
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class StudentGradeTracker {

    static class Student {
        private final String name;
        private final List<Double> grades;

        Student(String name) {
            this.name = name;
            this.grades = new ArrayList<>();
        }

        String getName() {
            return name;
        }

        List<Double> getGrades() {
            return grades;
        }

        void addGrade(double grade) {
            grades.add(grade);
        }

        double getAverage() {
            if (grades.isEmpty()) return 0.0;
            double sum = 0;
            for (double g : grades) sum += g;
            return sum / grades.size();
        }

        double getHighest() {
            if (grades.isEmpty()) return 0.0;
            double max = grades.get(0);
            for (double g : grades) if (g > max) max = g;
            return max;
        }

        double getLowest() {
            if (grades.isEmpty()) return 0.0;
            double min = grades.get(0);
            for (double g : grades) if (g < min) min = g;
            return min;
        }

        String getLetterGrade() {
            double avg = getAverage();
            if (avg >= 90) return "A";
            if (avg >= 80) return "B";
            if (avg >= 70) return "C";
            if (avg >= 60) return "D";
            return "F";
        }
    }

    private static final Scanner scanner = new Scanner(System.in);
    private static final List<Student> students = new ArrayList<>();

    public static void main(String[] args) {
        boolean running = true;
        printBanner();

        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ", 1, 6);

            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    addGradeToStudent();
                    break;
                case 3:
                    viewStudentReport();
                    break;
                case 4:
                    viewAllStudents();
                    break;
                case 5:
                    viewClassSummary();
                    break;
                case 6:
                    running = false;
                    System.out.println("\nThank you for using Student Grade Tracker. Goodbye!\n");
                    break;
            }
        }

        scanner.close();
    }

    private static void printBanner() {
        System.out.println("=======================================");
        System.out.println("        STUDENT GRADE TRACKER");
        System.out.println("=======================================");
    }

    private static void printMenu() {
        System.out.println("\n---------------------------------------");
        System.out.println("1. Add New Student");
        System.out.println("2. Add Grade to Student");
        System.out.println("3. View Individual Student Report");
        System.out.println("4. View All Students");
        System.out.println("5. View Class Summary");
        System.out.println("6. Exit");
        System.out.println("---------------------------------------");
    }

    private static void addStudent() {
        System.out.print("\nEnter student name: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Student name cannot be empty. Operation cancelled.");
            return;
        }

        if (findStudent(name) != null) {
            System.out.println("A student named \"" + name + "\" already exists.");
            return;
        }

        students.add(new Student(name));
        System.out.println("Student \"" + name + "\" added successfully.");
    }

    private static void addGradeToStudent() {
        if (students.isEmpty()) {
            System.out.println("\nNo students available. Please add a student first.");
            return;
        }

        Student student = selectStudent();
        if (student == null) return;

        double grade = readDouble("Enter grade for " + student.getName() + " (0-100): ", 0, 100);
        student.addGrade(grade);
        System.out.println("Grade " + grade + " added to " + student.getName() + ".");
    }

    private static void viewStudentReport() {
        if (students.isEmpty()) {
            System.out.println("\nNo students available. Please add a student first.");
            return;
        }

        Student student = selectStudent();
        if (student == null) return;

        System.out.println("\n---------------------------------------");
        System.out.println("Report for: " + student.getName());
        System.out.println("---------------------------------------");

        if (student.getGrades().isEmpty()) {
            System.out.println("No grades recorded yet.");
            return;
        }

        System.out.print("Grades: ");
        List<Double> grades = student.getGrades();
        for (int i = 0; i < grades.size(); i++) {
            System.out.print(grades.get(i));
            if (i < grades.size() - 1) System.out.print(", ");
        }

        System.out.printf("%nAverage : %.2f%n", student.getAverage());
        System.out.printf("Highest : %.2f%n", student.getHighest());
        System.out.printf("Lowest  : %.2f%n", student.getLowest());
        System.out.println("Letter Grade : " + student.getLetterGrade());
    }

    private static void viewAllStudents() {
        if (students.isEmpty()) {
            System.out.println("\nNo students available. Please add a student first.");
            return;
        }

        System.out.println("\n==========================================================");
        System.out.printf("%-20s %-10s %-10s %-10s %-6s%n", "Name", "Average", "Highest", "Lowest", "Grade");
        System.out.println("==========================================================");

        for (Student s : students) {
            if (s.getGrades().isEmpty()) {
                System.out.printf("%-20s %-10s %-10s %-10s %-6s%n", s.getName(), "N/A", "N/A", "N/A", "N/A");
            } else {
                System.out.printf("%-20s %-10.2f %-10.2f %-10.2f %-6s%n",
                        s.getName(), s.getAverage(), s.getHighest(), s.getLowest(), s.getLetterGrade());
            }
        }

        System.out.println("==========================================================");
    }

    private static void viewClassSummary() {
        List<Double> allGrades = new ArrayList<>();
        for (Student s : students) allGrades.addAll(s.getGrades());

        if (allGrades.isEmpty()) {
            System.out.println("\nNo grades recorded yet across any students.");
            return;
        }

        double sum = 0, max = allGrades.get(0), min = allGrades.get(0);
        for (double g : allGrades) {
            sum += g;
            if (g > max) max = g;
            if (g < min) min = g;
        }
        double classAverage = sum / allGrades.size();

        System.out.println("\n---------------------------------------");
        System.out.println("             CLASS SUMMARY");
        System.out.println("---------------------------------------");
        System.out.println("Total Students     : " + students.size());
        System.out.println("Total Grades Logged: " + allGrades.size());
        System.out.printf("Class Average      : %.2f%n", classAverage);
        System.out.printf("Highest Grade      : %.2f%n", max);
        System.out.printf("Lowest Grade       : %.2f%n", min);
        System.out.println("---------------------------------------");
    }

    private static Student selectStudent() {
        System.out.println("\nStudents:");
        for (int i = 0; i < students.size(); i++) {
            System.out.println((i + 1) + ". " + students.get(i).getName());
        }

        int choice = readInt("Select a student (1-" + students.size() + "): ", 1, students.size());
        return students.get(choice - 1);
    }

    private static Student findStudent(String name) {
        for (Student s : students) {
            if (s.getName().equalsIgnoreCase(name)) return s;
        }
        return null;
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                if (value < min || value > max) {
                    System.out.println("Please enter a number between " + min + " and " + max + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    private static double readDouble(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = Double.parseDouble(scanner.nextLine().trim());
                if (value < min || value > max) {
                    System.out.println("Please enter a value between " + min + " and " + max + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a numeric value.");
            }
        }
    }
}