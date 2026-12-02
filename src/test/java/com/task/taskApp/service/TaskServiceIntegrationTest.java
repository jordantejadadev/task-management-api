
package com.task.taskApp.service;

import com.task.taskApp.dto.TaskRequestDTO;
import com.task.taskApp.dto.TaskResponseDTO;
import com.task.taskApp.enums.TaskStatus;
import com.task.taskApp.exception.BusinessException;
import com.task.taskApp.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TaskServiceIntegrationTest {

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskRepository taskRepository;

    @Test
    void shouldCreateAndRetrieveTask() {

        TaskRequestDTO request = new TaskRequestDTO();
        request.setTitle("Prueba de integración");
        request.setDescription("Probando Spring Boot con H2");
        request.setResponsible("Jordan");

        TaskResponseDTO created = taskService.createTask(request);

        assertNotNull(created.getId());
        assertEquals("Prueba de integración", created.getTitle());
        assertEquals(TaskStatus.PENDING, created.getStatus());

        TaskResponseDTO found =
                taskService.getTaskById(created.getId());

        assertEquals(created.getId(), found.getId());
        assertEquals(created.getTitle(), found.getTitle());

        assertTrue(taskRepository.existsById(created.getId()));
    }

    @Test
    void shouldUpdateTask() {

        TaskRequestDTO request = new TaskRequestDTO();
        request.setTitle("Título original");
        request.setDescription("Descripción original");
        request.setResponsible("Jordan");

        TaskResponseDTO created = taskService.createTask(request);

        request.setTitle("Título actualizado");

        TaskResponseDTO updated =
                taskService.updateTask(created.getId(), request);

        assertEquals("Título actualizado", updated.getTitle());
    }

    @Test
    void shouldNotUpdateCompletedTask() {

        TaskRequestDTO request = new TaskRequestDTO();
        request.setTitle("Tarea completada");
        request.setDescription("Prueba");
        request.setResponsible("Jordan");

        TaskResponseDTO created = taskService.createTask(request);

        taskService.changeTaskStatus(
                created.getId(), TaskStatus.IN_PROGRESS);

        taskService.changeTaskStatus(
                created.getId(), TaskStatus.COMPLETED);

        assertThrows(BusinessException.class,
                () -> taskService.updateTask(created.getId(), request));
    }

    @Test
    void shouldNotDeleteCompletedTask() {

        TaskRequestDTO request = new TaskRequestDTO();
        request.setTitle("Tarea completada");
        request.setDescription("Prueba");
        request.setResponsible("Jordan");

        TaskResponseDTO created = taskService.createTask(request);

        taskService.changeTaskStatus(
                created.getId(), TaskStatus.IN_PROGRESS);

        taskService.changeTaskStatus(
                created.getId(), TaskStatus.COMPLETED);

        assertThrows(BusinessException.class,
                () -> taskService.deleteTask(created.getId()));
    }

}
