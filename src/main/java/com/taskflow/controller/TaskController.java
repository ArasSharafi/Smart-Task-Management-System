package com.taskflow.controller;

import com.taskflow.model.*;
import com.taskflow.service.TaskService;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    //متد ثبت کاربر
    public boolean registerUser(String username, String password, String role) {
        return service.registerUser(username, password, role);
    }

    // متد ورود به حساب کاربری
    public boolean login(String username, String password) {
        return service.login(username, password);
    }

    //متد خروج از حساب کاربری
    public void logout() {
        service.logout();
    }

    //متد کار بر فعلی
    public User getCurrentUser() {
        return service.getCurrentUser();
    }

    // متد ایجاد وظیفه
    public String addTask(String title, String description, LocalDate dueDate, int priority) {
        return service.addTask(title, description, dueDate, priority);
    }

    //متد وجودیت وظیفه
    public boolean existsTask(String id) {
        return service.existsTask(id);
    }

    //متد تغیر اطلاعات وظیفه
    public boolean editTask(String id, String title, String description, LocalDate dueDate, int priority) {
        return service.editTask(id, title, description , dueDate, priority);
    }

    //متد نمایش وظایف
    public List<Task> getUserTasks() {
        return service.getUserTasks();
    }

    //متد تغیر وضعیت وظیفه
    public boolean updateTaskStatus(String id, TaskStatus status) {
        return service.updateTaskStatus(id, status);
    }

    //متد حذف وظیفه
    public boolean deleteTask(String id) {
        return service.deleteTask(id);
    }

    public Task getTaskById(String id) {
        return service.getTaskById(id);
    }

    //متد  نمایش بر اساس اولویت
    public List<Task> showPrioritizedTasks() {
        return service.showPrioritizedTasks();
    }

    //متد نمایش وظایف انجام نشده
    public List<Task> getIncompleteTasks() {
        return service.getIncompleteTasks();
    }

    //متد نمایش وظایف سررسید انجام نشده
    public List<Task> getOverdueTasks() {
        return service.getOverdueTasks();
    }

    //متد نمایش وظایف بر اساس گروه بندی
    public Map<TaskStatus, List<Task>> groupTasksByStatus() {
        return service.groupTasksByStatus();
    }

    // متد نمایش درصد انجام وضایف
    public double getPercentageOfTasks() {
        return service.getPercentageOfTasks();
    }

    // متد استاد ها
    public Map<User, List<Task>> getAllUsersTasks() {
        return service.getAllUsersTasks();
    }
    // متد برسی دسترسی استاد و TA
    public boolean hasAccess() {
        return service.hasAccess();
    }

    // متد ذخیره ی فایل
    public void saveData() throws IOException {
        service.saveData();
    }

    // متد خواندن فایل
    public void loadData() throws IOException {
        service.loadData();
    }
}