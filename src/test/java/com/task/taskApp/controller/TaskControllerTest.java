
package com.task.taskApp.controller;

import com.task.taskApp.dto.TaskResponseDTO;
import com.task.taskApp.enums.TaskStatus;
import com.task.taskApp.exception.ResourceNotFoundException;
import com.task.taskApp.service.TaskService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @Test
    void shouldCreateTask() throws Exception {

        TaskResponseDTO response = new TaskResponseDTO();
        response.setId(1L);
        response.setTitle("Aprender testing");
        response.setDescription("Practicar MockMvc");
        response.setResponsible("Jordan");
        response.setStatus(TaskStatus.PENDING);

        when(taskService.createTask(any()))
                .thenReturn(response);

        String requestJson = """
                {
                    "title": "Aprender testing",
                    "description": "Practicar MockMvc",
                    "responsible": "Jordan"
                }
                """;

        mockMvc.perform(post("/api/tasks")
                        .contentType("application/json")
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Aprender testing"))
                .andExpect(jsonPath("$.responsible").value("Jordan"))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(taskService).createTask(any());
    }

    @Test
    void shouldReturnBadRequestWhenResponsibleIsMissing() throws Exception {

        String requestJson = """
            {
                "title": "Aprender testing",
                "description": "Practicar MockMvc"
            }
            """;

        mockMvc.perform(post("/api/tasks")
                        .contentType("application/json")
                        .content(requestJson))
                .andExpect(status().isBadRequest());

        verify(taskService, never()).createTask(any());
    }

    @Test
    void shouldReturnNotFoundWhenTaskDoesNotExist() throws Exception {

        when(taskService.getTaskById(999L))
                .thenThrow(new ResourceNotFoundException("Tarea no encontrada"));

        mockMvc.perform(get("/api/tasks/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Tarea no encontrada"));
    }

    @Test
    void shouldReturnBadRequestWhenStatusIsInvalid() throws Exception {

        mockMvc.perform(patch("/api/tasks/1/status")
                        .param("status", "INVALID"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("El valor enviado para el parámetro 'status' no es válido"));

        verify(taskService, never()).changeTaskStatus(any(), any());
    }

    @Test
    void shouldReturnTaskWhenTaskExists() throws Exception {

        TaskResponseDTO response = new TaskResponseDTO();
        response.setId(1L);
        response.setTitle("Aprender testing");
        response.setDescription("Practicar MockMvc");
        response.setResponsible("Jordan");
        response.setStatus(TaskStatus.PENDING);

        when(taskService.getTaskById(1L))
                .thenReturn(response);

        mockMvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Aprender testing"))
                .andExpect(jsonPath("$.responsible").value("Jordan"))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(taskService).getTaskById(1L);
    }

    @Test
    void shouldReturnAllTasks() throws Exception {

        TaskResponseDTO task1 = new TaskResponseDTO();
        task1.setId(1L);
        task1.setTitle("Aprender testing");
        task1.setResponsible("Jordan");
        task1.setStatus(TaskStatus.PENDING);

        TaskResponseDTO task2 = new TaskResponseDTO();
        task2.setId(2L);
        task2.setTitle("Practicar Java");
        task2.setResponsible("Carlos");
        task2.setStatus(TaskStatus.IN_PROGRESS);

        when(taskService.getAllTasks())
                .thenReturn(List.of(task1, task2));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Aprender testing"))
                .andExpect(jsonPath("$[1].title").value("Practicar Java"));

        verify(taskService).getAllTasks();
    }

    @Test
    void shouldUpdateTask() throws Exception {

        TaskResponseDTO response = new TaskResponseDTO();
        response.setId(1L);
        response.setTitle("Título actualizado");
        response.setDescription("Descripción actualizada");
        response.setResponsible("Jordan");
        response.setStatus(TaskStatus.PENDING);

        when(taskService.updateTask(any(), any()))
                .thenReturn(response);

        String requestJson = """
            {
                "title": "Título actualizado",
                "description": "Descripción actualizada",
                "responsible": "Jordan"
            }
            """;

        mockMvc.perform(put("/api/tasks/1")
                        .contentType("application/json")
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Título actualizado"))
                .andExpect(jsonPath("$.description").value("Descripción actualizada"))
                .andExpect(jsonPath("$.responsible").value("Jordan"));

        verify(taskService).updateTask(any(), any());
    }

    @Test
    void shouldChangeTaskStatus() throws Exception {

        TaskResponseDTO response = new TaskResponseDTO();
        response.setId(1L);
        response.setTitle("Aprender testing");
        response.setResponsible("Jordan");
        response.setStatus(TaskStatus.IN_PROGRESS);

        when(taskService.changeTaskStatus(1L, TaskStatus.IN_PROGRESS))
                .thenReturn(response);

        mockMvc.perform(patch("/api/tasks/1/status")
                        .param("status", "IN_PROGRESS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        verify(taskService).changeTaskStatus(1L, TaskStatus.IN_PROGRESS);
    }

    @Test
    void shouldDeleteTask() throws Exception {

        mockMvc.perform(delete("/api/tasks/1"))
                .andExpect(status().isNoContent());

        verify(taskService).deleteTask(1L);
    }

    @Test
    void shouldReturnEmptyListWhenNoTasksExist() throws Exception {

        when(taskService.getAllTasks())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(taskService).getAllTasks();
    }
}
