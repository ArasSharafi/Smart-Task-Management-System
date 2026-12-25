package com.taskflow.Data;

import com.taskflow.model.*;
import java.util.regex.Pattern;
import java.io.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class DatabaseManager {

    private static final String SEPARATOR = " ;;; ";
    private static final String USERS_FILE = "users.database";
    private static final String TASKS_FILE = "tasks.database";

    private DatabaseManager() {
    }

    private static final class Holder {
        private static final DatabaseManager INSTANCE = new DatabaseManager();
    }

    //صدا زدن تنها مدیر فایل‌ها
    public static DatabaseManager getInstance() {
        return Holder.INSTANCE;
    }

    //ذخیرهٔ همهٔ داده‌ها
    public void saveAll(Map<String, User> users, List<Task> tasks) throws IOException {
        saveUsers(users);
        saveTasks(tasks);
    }

    //بارگذاری همهٔ داده‌ها
    public void loadAll(Map<String, User> users, List<Task> tasks) throws IOException {
        users.clear();
        tasks.clear();
        loadUsers(users);
        loadTasks(tasks);
    }

    //Users
    private void saveUsers(Map<String, User> users) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE))) {
            for (User user : users.values()) {
                StringBuilder builder = new StringBuilder();
                builder.append(user.getUsername())
                        .append(SEPARATOR)
                        .append(user.getPassword())
                        .append(SEPARATOR)
                        .append(user.getRole());
                writer.write(builder.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new IOException("Could not save users.", e);
        }
    }

    private void loadUsers(Map<String, User> users) throws IOException {
        File file = new File(USERS_FILE);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(Pattern.quote(SEPARATOR));
                if (parts.length != 3) {
                    continue;
                }
                String username = parts[0];
                String password = parts[1];
                UserRole role = UserRole.valueOf(parts[2]);
                User user = new User(username, password, role);
                users.put(username, user);
            }
        } catch (IOException e) {
            throw new IOException("Error reading users file.", e);
        }
    }

    //Tasks
    private void saveTasks(List<Task> tasks) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TASKS_FILE))) {
            for (Task task : tasks) {
                StringBuilder builder = new StringBuilder();
                builder.append(task.getId())
                        .append(SEPARATOR)
                        .append(task.getTitle())
                        .append(SEPARATOR)
                        .append(task.getDescription())
                        .append(SEPARATOR)
                        .append(task.getDueDate())
                        .append(SEPARATOR)
                        .append(task.getPriority())
                        .append(SEPARATOR)
                        .append(task.getStatus())
                        .append(SEPARATOR)
                        .append(task.getOwnerUsername());
                writer.write(builder.toString());
                writer.newLine();
            }

        } catch (IOException e) {
            throw new IOException("Error while writing tasks file.", e);
        }
    }

    private void loadTasks(List<Task> tasks) throws IOException {
        File file = new File(TASKS_FILE);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(Pattern.quote(SEPARATOR));
                if (parts.length != 7) {
                    continue;
                }
                String id = parts[0];
                String title = parts[1];
                String description = parts[2];
                LocalDate dueDate = LocalDate.parse(parts[3]);
                int priority = Integer.parseInt(parts[4]);
                TaskStatus status = TaskStatus.valueOf(parts[5]);
                String ownerUsername = parts[6];
                Task task = new Task(id, title, description, dueDate, priority, ownerUsername);
                task.setStatus(status);
                tasks.add(task);
            }
        } catch (IOException e) {
            throw new IOException("Error while reading tasks file.", e);
        }
    }
}