package com.taskflow.service;

import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TaskServiceTest {

    private TaskService service;

    @BeforeEach
    void setUp() {
        service = new TaskService();
    }

    // 1
    @Test
    void registerUserShouldWork() {

        assertTrue(service.registerUser("Aras", "1234" , "1"));
    }

    // 2
    @Test
    void registerDuplicateUserShouldFail() {

        service.registerUser("Aras", "1234" , "1");

        assertFalse(service.registerUser("Aras", "5678" , "1"));
    }

    // 3
    @Test
    void registerBlankUsernameShouldFail() {

        assertFalse(service.registerUser("   ", "1234" , " "));
    }

    // 4
    @Test
    void loginShouldWork() {

        service.registerUser("Sharafi", "1234" , "1");

        assertTrue(service.login("Sharafi", "1234"));
    }

    // 6
    @Test
    void professorLoginShouldWork() {

        assertTrue(service.login("Professor_Parvin", "404"));

        assertTrue(service.hasAccess());
    }

    // 7
    @Test
    void studentShouldNotBeProfessor() {

        service.registerUser("Student", "1234" , "2");

        service.login("Student", "1234");

        assertFalse(service.hasAccess());
    }

    // 8
    @Test
    void addTaskShouldWork() {

        service.registerUser("Sharafi", "1234" , "3");
        service.login("Sharafi", "1234");

        service.addTask("Math", "Exercise", LocalDate.now().plusDays(1), 5);

        assertEquals(1, service.getUserTasks().size());
    }

    // 9
    @Test
    void deleteTaskShouldWork() {

        service.registerUser("Sharafi", "1234" ,"1");
        service.login("Sharafi", "1234");

        String id = service.addTask("Math", "Exercise", LocalDate.now(), 5);

        assertTrue(service.deleteTask(id));

        assertTrue(service.getUserTasks().isEmpty());
    }

    // 10
    @Test
    void deleteInvalidTaskShouldFail() {

        service.registerUser("Sharafi", "1234", "3");
        service.login("Sharafi", "1234");

        assertFalse(service.deleteTask("invalid-id"));
    }

    // 11
    @Test
    void updateTaskStatusShouldWork() {

        service.registerUser("Sharafi", "1234" ,"6");
        service.login("Sharafi", "1234");

        String id = service.addTask("Math", "Exercise", LocalDate.now(), 5);

        service.updateTaskStatus(id, TaskStatus.COMPLETED);

        assertEquals(TaskStatus.COMPLETED, service.getUserTasks().get(0).getStatus());
    }

    // 12
    @Test
    void percentageShouldBeZeroForEmptyList() {

        service.registerUser("Sharafi", "1234" , "3");

        service.login("Sharafi", "1234");

        assertEquals(0.0, service.getPercentageOfTasks());
    }

    // 13
    @Test
    void overdueTasksShouldBeFound() {

        service.registerUser("Sharafi", "1234" , "3");
        service.login("Sharafi", "1234");

        service.addTask("Old task", "Test", LocalDate.now().minusDays(2), 5);

        assertEquals(1, service.getOverdueTasks().size());
    }

    // 14
    @Test
    void tasksShouldBeGroupedByStatus() {

        service.registerUser("Sharafi", "1234" , "2");
        service.login("Sharafi", "1234");

        String id = service.addTask("Math", "Exercise", LocalDate.now(), 5);

        service.updateTaskStatus(id, TaskStatus.COMPLETED);

        Map<TaskStatus, List<Task>> map = service.groupTasksByStatus();

        assertTrue(map.containsKey(TaskStatus.COMPLETED));
    }

    // 15
    @Test
    void tasksWithSamePriorityShouldBeSortedByDate() {

        service.registerUser("Sharafi", "1234" , "3");
        service.login("Sharafi", "1234");

        service.addTask("Task 1", "Test", LocalDate.now().plusDays(5), 5);

        service.addTask("Task 2", "Test", LocalDate.now().plusDays(1), 5);

        List<Task> tasks = service.showPrioritizedTasks();

        assertEquals("Task 2", tasks.get(0).getTitle());
    }
}