package com.taskflow.service;

import com.taskflow.Data.DatabaseManager;
import com.taskflow.exception.*;
import com.taskflow.model.*;

import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class TaskService {

    private final Map<String, User> users;
    private final List<Task> tasks;
    private final DatabaseManager databaseManager;
    private User currentUser;

    public TaskService() {
        users = new HashMap<>();
        tasks = new ArrayList<>();
        databaseManager = DatabaseManager.getInstance();

        //استاد ها
        //البته من این هارو به عنوان مثال گذاشتم
        users.put("Professor_Parvin", new User("Professor_Parvin", "404", UserRole.PROFESSOR));
        users.put("TA_Kazanfarpor", new User("TA_Kazanfarpor", "170", UserRole.TA));
        users.put("TA_Hasani", new User("TA_Hasani", "23137", UserRole.TA));
    }

    //متد کمکی گردش توی لیست
    private Optional<Task> findTaskById(String id) {
        if (currentUser == null) {
            return Optional.empty();
        }
        return tasks.stream().filter(task -> task.getId().equals(id)).filter(task -> task.getOwnerUsername().equals(currentUser.getUsername())).findFirst();
    }

    //==================== setters ====================
    //ثبت نام
    public synchronized boolean registerUser(String username, String password, String role) {
        if ( username == null || password == null || role == null || username.isBlank() || password.isBlank() || role.isBlank() ||users.containsKey(username)) {
            return false;
        }
        UserRole userRole;
        try {
            userRole = UserRole.valueOf(role.toUpperCase());
        } catch (InvalidUserException e) {
            throw new InvalidUserException("Role must be (STUDENT , TA , PROFESSOR)");
        }
        User user = new User(username, password, userRole);
        users.put(username, user);
        saveChanges();
        return true;
    }

    //ورود
    public synchronized boolean login(String username, String password) {
        User user = users.get(username);
        if (user == null) {
            return false;
        }
        if (!user.getPassword().equals(password)) {
            return false;
        }
        currentUser = user;
        return true;
    }

    //خروج
    public synchronized void logout() {
        currentUser = null;
    }

    //ایجاد وظایف
    public synchronized String addTask(String title, String description, LocalDate dueDate, int priority) {
        if (currentUser == null) {
            throw new InvalidUserException("User not found.");
        }
        String id = UUID.randomUUID().toString().substring(0, 16);
        Task task = new Task(id, title, description, dueDate, priority, currentUser.getUsername());
        tasks.add(task);

        saveChanges();
        return id;
    }

    //وجود وظیفه
    public synchronized boolean existsTask(String id) {
        if (currentUser == null) {
            return false;
        }
        return findTaskById(id).isPresent();
    }

    //تغیر وظیفه
    public synchronized boolean editTask(String id, String title, String description, LocalDate dueDate, int priority) {
        Optional<Task> task = findTaskById(id);
        if (task.isEmpty()) {
            return false;
        }
        Task currentTask = task.get();
        currentTask.setTitle(title);
        currentTask.setDescription(description);
        currentTask.setDueDate(dueDate);
        currentTask.setPriority(priority);

        saveChanges();
        return true;
    }

    // تغیر وضعیت وظیفه
    public synchronized boolean updateTaskStatus(String id, TaskStatus status) {
        Optional<Task> task = findTaskById(id);

        if (task.isEmpty()) {
            return false;
        }

        task.get().setStatus(status);
        saveChanges();

        return true;
    }

    //حذف وظیفه
    public synchronized boolean deleteTask(String id) {
        Optional<Task> task = findTaskById(id);
        if (task.isEmpty()) {
            return false;
        }
        tasks.remove(task.get());
        saveChanges();
        return true;
    }

    public synchronized Task getTaskById(String id) {
        return findTaskById(id).orElse(null);
    }

    //==================== getters ====================
    //فرستادن اطلاعات کاربر جاری
    public synchronized User getCurrentUser() {
        return currentUser;
    }

    //فرستادن اطلاعات وظیفه
    public synchronized List<Task> getUserTasks() {
        if (currentUser == null) return Collections.emptyList();
        return tasks.stream().filter(task -> task.getOwnerUsername().equals(currentUser.getUsername())).sorted().toList();
    }

    //فرستادن وظایف براساس اولویت
    public List<Task> showPrioritizedTasks() {
        PriorityQueue<Task> queue = new PriorityQueue<>(getUserTasks());
        return Stream.generate(queue::poll).takeWhile(Objects::nonNull).toList();
    }

    //فرستادن وظایف تکمیل نشده
    public List<Task> getIncompleteTasks() {
        return getUserTasks().stream().filter(task -> task.getStatus() != TaskStatus.COMPLETED).toList();
    }

    // فرستادن وظایفی که وقتشان تمام شده
    public List<Task> getOverdueTasks() {
        return getUserTasks().stream().filter(task -> task.getDueDate().isBefore(LocalDate.now()) && task.getStatus() != TaskStatus.COMPLETED).toList();
    }

    //فرستادن وظایف براساس گروه بندی
    public Map<TaskStatus, List<Task>> groupTasksByStatus() {
        return getUserTasks().stream().collect(Collectors.groupingBy(Task::getStatus));
    }

    //فرستادن درصد وظایف انجام شده
    public double getPercentageOfTasks() {
        List<Task> myTasks = getUserTasks();
        if (myTasks.isEmpty()) {
            return 0;
        }
        long completed = myTasks.stream().filter(task -> task.getStatus() == TaskStatus.COMPLETED).count();
        return completed * 100.0 / myTasks.size();
    }

    //استاد
    public synchronized Map<User, List<Task>> getAllUsersTasks() {
        if (!hasAccess()) {
            throw new SecurityException("Access denied. Only professors can use this service.");
        }
        return users.values().stream().filter(user -> user.getRole() != UserRole.PROFESSOR).collect(Collectors.toMap(user -> user, user -> tasks.stream().filter(task -> task.getOwnerUsername().equals(user.getUsername())).toList()));
    }

    public synchronized boolean hasAccess() {
        return currentUser != null && (currentUser.getRole() == UserRole.PROFESSOR || currentUser.getRole() == UserRole.TA);
    }


    //فرستادن اطلاعلت کاربران به DatabaseManager
    public synchronized void saveData() throws IOException {
        databaseManager.saveAll(users, tasks);
    }

    // ااطلاعات کاربران را از DatabaseManager می خواند
    public synchronized void loadData() throws IOException {
        databaseManager.loadAll(users, tasks);
    }

    //متد کمکی ذخیره ی اطلاعات
    private void saveChanges() {
        try {
            saveData();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    //متد کمکی رمایندر
    public synchronized List<Task> getImportantTasksForReminder() {
        return getUserTasks().stream().filter(task -> task.getStatus() != TaskStatus.COMPLETED).filter(task -> task.getPriority() > 3).toList();
    }
}