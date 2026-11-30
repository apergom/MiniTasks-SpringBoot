package es.daw2a.minitasks.web;

import es.daw2a.minitasks.domain.exceptions.TaskNotFoundException;
import es.daw2a.minitasks.dto.CreateTaskDTO;
import es.daw2a.minitasks.dto.TaskResponseDTO;
import es.daw2a.minitasks.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskControllerV2.class)
class TaskControllerV2Test {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    TaskService service;

    @Test
    void createsTaskWithLocation() throws Exception {
        when(service.createTask(new CreateTaskDTO("  Repasar Spring Boot  ")))
                .thenReturn(new TaskResponseDTO(17L, "Repasar Spring Boot", false));

        mvc.perform(post("/v2/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"  Repasar Spring Boot  \"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/v2/tasks/17"))
                .andExpect(jsonPath("$.id").value(17))
                .andExpect(jsonPath("$.title").value("Repasar Spring Boot"))
                .andExpect(jsonPath("$.done").value(false));
    }

    @Test
    void getsExistingTask() throws Exception {
        when(service.getTask(17L))
                .thenReturn(new TaskResponseDTO(17L, "Comprar leche", false));

        mvc.perform(get("/v2/tasks/17"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(17))
                .andExpect(jsonPath("$.title").value("Comprar leche"))
                .andExpect(jsonPath("$.done").value(false));
    }

    @Test
    void missingTaskReturns404() throws Exception {
        when(service.getTask(999L)).thenThrow(new TaskNotFoundException(999L));

        mvc.perform(get("/v2/tasks/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(""));
    }
}
