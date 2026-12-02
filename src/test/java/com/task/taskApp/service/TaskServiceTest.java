
package com.task.taskApp.service;

import com.task.taskApp.dto.TaskRequestDTO;
import com.task.taskApp.dto.TaskResponseDTO;
import com.task.taskApp.entity.Task;
import com.task.taskApp.enums.TaskStatus;
import com.task.taskApp.exception.BusinessException;
import com.task.taskApp.exception.ResourceNotFoundException;
import com.task.taskApp.repository.TaskRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private TaskRequestDTO createRequest() {
        TaskRequestDTO request = new TaskRequestDTO();
        request.setTitle("Aprender testing");
        request.setDescription("Practicar JUnit y Mockito");
        request.setResponsible("Jordan");
        return request;
    }

    private Task createTask(Long id, TaskStatus status) {
        Task task = new Task();
        task.setId(id);
        task.setTitle("Aprender testing");
        task.setDescription("Practicar JUnit y Mockito");
        task.setResponsible("Jordan");
        task.setStatus(status);
        return task;
    }

    private void mockSaveReturnsArgument() {
        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void shouldCreateTask() {

        mockSaveReturnsArgument();

        TaskRequestDTO request = createRequest();

        TaskResponseDTO response = taskService.createTask(request);

        assertNotNull(response);
        assertEquals("Aprender testing", response.getTitle());
        assertEquals("Jordan", response.getResponsible());
        assertEquals(TaskStatus.PENDING, response.getStatus());

        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void shouldGetTaskById() {

        Task task = createTask(1L, TaskStatus.PENDING);

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        TaskResponseDTO response = taskService.getTaskById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Aprender testing", response.getTitle());
    }

    @Test
    void shouldThrowExceptionWhenTaskDoesNotExist() {

        when(taskRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.getTaskById(999L)
        );
    }

    @Test
    void shouldGetAllTasks() {

        List<Task> tasks = List.of(
                createTask(1L, TaskStatus.PENDING),
                createTask(2L, TaskStatus.IN_PROGRESS)
        );

        when(taskRepository.findAll()).thenReturn(tasks);

        List<TaskResponseDTO> response = taskService.getAllTasks();

        assertEquals(2, response.size());
    }

    @Test
    void shouldUpdateTask() {

        mockSaveReturnsArgument();

        Task task = createTask(1L, TaskStatus.PENDING);

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        TaskRequestDTO request = createRequest();
        request.setTitle("Título actualizado");

        TaskResponseDTO response = taskService.updateTask(1L, request);

        assertEquals("Título actualizado", response.getTitle());
        verify(taskRepository).save(task);
    }

    @Test
    void shouldNotUpdateCompletedTask() {

        Task task = createTask(1L, TaskStatus.COMPLETED);

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        assertThrows(
                BusinessException.class,
                () -> taskService.updateTask(1L, createRequest())
        );

        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void shouldChangeTaskStatus() {

        mockSaveReturnsArgument();

        Task task = createTask(1L, TaskStatus.PENDING);

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        TaskResponseDTO response =
                taskService.changeTaskStatus(1L, TaskStatus.IN_PROGRESS);

        assertEquals(TaskStatus.IN_PROGRESS, response.getStatus());
        verify(taskRepository).save(task);
    }

    @Test
    void shouldNotAllowSkippingTaskStatus() {

        Task task = createTask(1L, TaskStatus.PENDING);

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        assertThrows(
                BusinessException.class,
                () -> taskService.changeTaskStatus(1L, TaskStatus.COMPLETED)
        );

        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void shouldDeletePendingTask() {

        Task task = createTask(1L, TaskStatus.PENDING);

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        taskService.deleteTask(1L);

        verify(taskRepository).delete(task);
    }

    @Test
    void shouldNotDeleteCompletedTask() {

        Task task = createTask(1L, TaskStatus.COMPLETED);

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        assertThrows(
                BusinessException.class,
                () -> taskService.deleteTask(1L)
        );

        verify(taskRepository, never()).delete(any(Task.class));
    }
}
