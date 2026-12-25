package com.taskflow.view;

import com.taskflow.controller.TaskController;
import com.taskflow.exception.InvalidTaskException;
import com.taskflow.exception.InvalidUserException;
import com.taskflow.model.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ConsoleView {
    private final TaskController controller;
    private final InputHandling input;

    //ساخت کنترلر
    public ConsoleView(TaskController controller, InputHandling input) {
        this.controller = controller;
        this.input = input;
    }

    //شروع رابط کاربری
    public void start() {
        System.out.println("##### Welcome To Smart Task Management System #####");
        loadData();
        boolean isRunning = true;
        while (isRunning) {
            if (controller.getCurrentUser() == null) {
                isRunning = showAuthMenu();
            } else {
                isRunning = showMainMenu();
            }
        }
    }

    //بارگزاری اطلاعات
    private void loadData() {
        try {
            controller.loadData();
        } catch (IOException e) {
            System.out.println("Some thing went wrong while loading. Restarting.");
        }
    }

    //ذخیره ی اطلاعات
    private void saveData() {
        try {
            controller.saveData();
        } catch (IOException e) {
            System.out.println("Some thing wen wrong will saveing .Starting again.");
        }
    }

    //نمایش منوی احراز هویت قبل از ورود به حساب کاربری
    private boolean showAuthMenu() {
        System.out.println("\n**********First Menu**********");
        System.out.println("""
                
                1_ Register\
                
                2_ Login\
                
                3_ Exit""");

        int choice = input.readInteger("Enter your choice: ");
        switch (choice) {
            case 1 -> register();
            case 2 -> login();
            case 3 -> {
                saveData();
                return false;
            }
            default -> System.out.println("Invalid choice. Try again.");
        }
        return true;
    }

    //نمایش منوی اصلی بعد از ورود به حساب کاربری
    private boolean showMainMenu() {
        System.out.println("\n**********Main Menu**********");
        System.out.println("""
                
                1_ View My Tasks\
                
                2_ Add Task\
                
                3_ Edit Task\
                
                4_ Update Task Status\
                
                5_ Delete Task\
                
                6_ Show Tasks by Priority\
                
                7_Mark Task as Completed\
                
                8_ Show Incomplete Tasks\
                
                9_ Completion Statistics\
                
                10_ Group Tasks by Status\
                
                11_ Show Overdue Tasks\
                
                12_ Access to User Stations [only Professors And TA]\
                
                13_ Logout\
                
                14_ Exit""");

        int choice = input.readInteger("Choice: ");
        switch (choice) {
            case 1 -> listTasks();
            case 2 -> addTask();
            case 3 -> editTask();
            case 4 -> updateTask();
            case 5 -> deleteTask();
            case 6 -> showPrioritizedTasks();
            case 7 -> markTaskAsCompleted();
            case 8 -> listIncompleteTasks();
            case 9 -> showPercentageOfTasks();
            case 10 -> groupTasksByStatus();
            case 11 -> showOverdueTasks();
            case 12 -> professorsAccess();
            case 13 -> controller.logout();
            case 14 -> {
                saveData();
                return false;
            }
            default -> System.out.println("Invalid option. Please try again.");
        }
        return true;
    }

    //1 : منوی احراز هویت
    //ثبت نام
    private void register() {
        boolean isRunning = true;
        while (isRunning) {
            String username = input.readString("Username: ");
            String password = input.readString("Password: ");
            String role = input.readRole("Enter your role (1: STUDENT , 2: TA , 3: PROFESSOR): ");
            try {

            if (controller.registerUser(username, password, role)) {
                System.out.println("Registration was successful!");
                return;
            }} catch (InvalidUserException e){
            System.out.println("Invalid username or password OR Role OR Username is already in use. Try again.");
            isRunning = input.running("Do you want to try again?: ");
        }}
    }

    //2 : احراز هویت
    //ورود به حساب کاربری
    private void login() {
        boolean isRunning = true;
        while (isRunning) {
            String username = input.readString("Username: ");
            String password = input.readString("Password: ");
            if (controller.login(username, password)) {
                System.out.println("Login was successful! Welcome, " + username);
                return;
            }
            System.out.println("Invalid USERNAME OR PASSWORD. [HAVE YOU SIGNED UP IF NOT , PLEASE DO IT BEFORE LOGGING IN] Try again.");
            isRunning = input.running("Do you want to try again?: ");
        }
    }

    //1
    //نمایش وضایف
    private void listTasks() {
        List<Task> tasks = controller.getUserTasks();
        if (tasks.isEmpty()) System.out.println("\n\tNo tasks found.");
        else tasks.forEach(System.out::println);
    }

    //2
    //متد اضافه کردن وظایف
    private void addTask() {
        String title = input.readString("Title: ");
        String description = input.readString("Description: ");
        LocalDate dueDate = input.readLocalDate("Date of Due (yyyy-MM-dd): ");
        int priority = input.readPriority("Priority: ");
        try {
            String id = controller.addTask(title, description, dueDate, priority);
            System.out.println("Task added successfully.");
            System.out.println("Task ID: " + id);
        } catch (InvalidTaskException e) {
            System.out.println(e.getMessage());
        } catch (Exception e) {
            System.out.println("!ERROR SOMETHING WENT WRONG!");
        }
    }

    //3
    //تغیر اطلاعات وظیفه
    private void editTask() {
        String id = input.readString("ID: ");
        if (!controller.existsTask(id)) {
            System.out.println("Task not found.");
            return;
        }
        Task task = controller.getTaskById(id);
        String title, description;
        LocalDate dueDate;
        int priority;
        if (input.running("Do you want to change title?: ")) {
            title = input.readString("New Title: ");
        } else {
            title = task.getTitle();
        }
        if (input.running("Do you want to change Description: ")) {
            description = input.readString("New Description: ");
        } else {
            description = task.getDescription();
        }
        if (input.running("Do you want to change due: ")) {
            dueDate = input.readLocalDate("New Date of Due (yyyy-MM-dd): ");
        } else {
            dueDate = task.getDueDate();
        }
        if (input.running("Do you want to change priority: ")) {
            priority = input.readPriority("New Priority: ");
        } else {
            priority = task.getPriority();
        }
        //جواب پایانی
        if (controller.editTask(id, title, description, dueDate, priority)) {
            System.out.println("Task edited successfully.");
        } else {
            System.out.println("Task could not be edited.");
        }

    }

    //4
    //تغیر وضعیت وظیفه
    private void updateTask() {
        String id = input.readString("Task ID: ");
        TaskStatus status = null;
        while (status == null) {
            String userInput = input.readString("Status (TO_DO, IN_PROGRESS, COMPLETED):");
            try {
                status = TaskStatus.valueOf(userInput.toUpperCase());
            } catch (IllegalArgumentException e1) {
                System.out.println("Invalid status. Please enter valid status.");
            } catch (Exception e) {
                System.out.println("!ERROR SOMETHING WENT WRONG!");
            }
        }
        if (controller.updateTaskStatus(id, status)) {
            System.out.println("Task updated successfully!");
        } else {
            System.out.println("\n\tTask not found.");
        }
    }

    //5
    //حذف وظیفه
    private void deleteTask() {
        String id = input.readString("Task ID: ");
        if (controller.existsTask(id)) {
            if (input.running("Task was found. Are you sure you want to delete it:")) {
                if (controller.deleteTask(id)) {
                    System.out.println("Task deleted successfully!");
                }
            }
        } else {
            System.out.println("\n\tTask not found.");
        }
    }

    //6
    //نمایش وظایف بر اساس اولویت
    private void showPrioritizedTasks() {
        List<Task> tasks = controller.showPrioritizedTasks();
        System.out.println("\n**********High Priority Tasks**********");
        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
        }
        tasks.forEach(System.out::println);
    }

    //7
    //علامت زدن به عنوان انجام شده
    private void markTaskAsCompleted() {
        String id = input.readString("Task ID: ");
        if (controller.updateTaskStatus(id, TaskStatus.COMPLETED)) {
            System.out.println("Task marked as completed successfully.");
        } else {
            System.out.println("\n\tTask not found.");
        }
    }

    //8
    //نمایش وظایف انجام نشده
    private void listIncompleteTasks() {
        List<Task> tasks = controller.getIncompleteTasks();
        System.out.println("\n*****Incomplete Tasks*****");
        if (tasks.isEmpty()) {
            System.out.println("\n\tNo incomplete tasks found.");
        } else {
            tasks.forEach(System.out::println);
        }
    }

    //9
    //نمایش درصد تکمیل
    private void showPercentageOfTasks() {
        double percentage = controller.getPercentageOfTasks();
        System.out.println("\n**********Completion Statistics**********");
        System.out.println("\n\tCompleted Tasks: " + percentage + "%");
    }

    //10
    // نمایش وظایف بر اساس گروه بندی
    private void groupTasksByStatus() {
        Map<TaskStatus, List<Task>> groupedTasks = controller.groupTasksByStatus();
        System.out.println("\n**********Tasks Grouped By Status***********");
        if (groupedTasks.isEmpty()) {
            System.out.println("\n\tNo tasks found.");
            return;
        }
        groupedTasks.forEach((status, tasks) -> {
            System.out.println("\n[" + status + "]");
            tasks.forEach(System.out::println);
        });
    }

    //11
    //نمایش وظایف انجام نشده سررسیده
    private void showOverdueTasks() {
        System.out.println("\n**********Overdue Tasks**********");
        List<Task> tasks = controller.getOverdueTasks();
        if (tasks.isEmpty()) {
            System.out.println("\n\tNo overdue tasks found. Well done.");
        } else {
            tasks.forEach(System.out::println);
        }
    }

    //12
    //نمایش کاربران و وظایف آنها برای اساتید
    private void professorsAccess() {
        if (!(controller.hasAccess())) {
            System.out.println("\n\tAccess Denied. only TA and Professors can access this section.");
            return;
        }
        Map<User, List<Task>> userTasks = controller.getAllUsersTasks();
        System.out.println("**********Users Statistics**********");
        userTasks.forEach((user, tasks) -> {
            long completed = tasks.stream().filter(task -> task.getStatus() == TaskStatus.COMPLETED).count();
            long incompleted = tasks.size() - completed;
            System.out.println("\n\tStudents: " + user.getUsername());
            System.out.println("\n\tTotal completed: " + completed);
            System.out.println("\n\tTotal incomplete: " + incompleted);
            if (tasks.isEmpty()) {
                System.out.println("\n\tNo tasks found.");
            } else {
                System.out.println("\n\tTasks: ");
                tasks.forEach(System.out::println);
            }
        });
    }
}