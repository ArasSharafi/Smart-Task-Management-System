package com.taskflow;

import com.taskflow.controller.TaskController;
import com.taskflow.service.TaskService;
import com.taskflow.util.ReminderThread;
import com.taskflow.view.ConsoleView;
import com.taskflow.view.InputHandling;

public class Main {

    public static void main(String[] args) {

        TaskService service = new TaskService();

        ReminderThread reminder = new ReminderThread(service);

        Thread reminderThread = new Thread(reminder);

        reminderThread.setDaemon(true);

        reminderThread.start();

        try {
            TaskController controller = new TaskController(service);
            InputHandling input = new InputHandling();
            ConsoleView view = new ConsoleView(controller, input);
            view.start();
        } finally {
            reminder.stopReminder();
        }
    }
}