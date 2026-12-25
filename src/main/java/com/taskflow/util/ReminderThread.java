package com.taskflow.util;

import com.taskflow.model.Task;
import com.taskflow.service.TaskService;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ReminderThread implements Runnable {

    private final TaskService service;
    private final Set<String> notifiedTasks = new HashSet<>();
    private volatile boolean running = true;

    public ReminderThread(TaskService service) {
        this.service = service;
    }

    @Override
    public void run() {
        while (running) {
            try {
                LocalDate today = LocalDate.now();
                List<Task> importantTasks;
                synchronized (service) {
                    importantTasks = service.getImportantTasksForReminder();
                }
                importantTasks.forEach(task -> {
                    if (task.getDueDate().isEqual(today)) {

                        if (!notifiedTasks.contains(task.getId())) {

                            System.out.println("\n**********REMINDER**********");
                            System.out.println("Task \"" + task.getTitle() + "\" is due today.");

                            notifiedTasks.add(task.getId());
                        }

                    } else if (task.getDueDate().isBefore(today)) {

                        if (!notifiedTasks.contains(task.getId())) {

                            System.out.println("\n**********WARNING**********");
                            System.out.println("Task \"" + task.getTitle() + "\" is overdue.");

                            notifiedTasks.add(task.getId());
                        }
                    }
                });
                Thread.sleep(600000);
            } catch (InterruptedException e) {
                running = false;
                Thread.currentThread().interrupt();
            }
        }
    }

    public void stopReminder() {
        running = false;
    }
}