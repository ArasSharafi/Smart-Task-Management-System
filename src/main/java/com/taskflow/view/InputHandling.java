package com.taskflow.view;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class InputHandling {
    private final Scanner scanner;
    private final DateTimeFormatter formatter;

    public InputHandling() {
        this.scanner = new Scanner(System.in);
        this.formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    }

    //گرفتن عدد صحیح از کاربر
    public int readInteger(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine();

            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e1) {
                System.out.println("Input must be a NUMBER.");
            }
        }
    }

    //گرفتن رشته از کاربر
    public String readString(String message) {
        System.out.print(message);
        return scanner.nextLine();
    }

    //گرفتن نقش لز کاربر
    public String readRole(String message) {
        while (true){
        int role = readInteger(message);
        if (role == 1) {
            return "STUDENT";
        }
        if(role == 2) {
            return "TA";
        }
        if(role == 3) {
            return  "PROFESSOR";
        }
            System.out.println("Must be between 1 , 2 , 3 :");
    }}

    //گرفتن زمان ار کاربر
    public LocalDate readLocalDate(String message) {
        while (true) {
            String dueDate = readString(message);
            try {
                return LocalDate.parse(dueDate, formatter);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date format. Use (yyyy-MM-dd)");
            }
        }
    }

    //گرفتن اولویت از کاربر
    public int readPriority(String message) {
        while (true) {
            int priority = readInteger(message);
            if (priority > 0 && priority < 6) {
                return priority;
            }
            System.out.println("Priority must be between 1 and 5.");
        }
    }

    //گرفتن آره یا نه از کاربر
    public boolean running(String message) {
        while (true) {
            String input = readString(message);
            if (input.equalsIgnoreCase("YES")) {
                return true;
            }
            if(input.equalsIgnoreCase("NO")) {
                return false;
            }
            System.out.println("Please enter only YES or NO.");
        }
    }
}