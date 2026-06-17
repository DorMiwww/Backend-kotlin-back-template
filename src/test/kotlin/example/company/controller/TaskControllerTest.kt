package example.company.controller

import excellent.solution.be.model.TaskEntity
import excellent.solution.be.repository.TaskRepository
import org.junit.jupiter.api.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.`when`
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import excellent.solution.be.config.SecurityConfig
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@WebMvcTest(TaskController::class)
@Import(SecurityConfig::class)
class TaskControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var taskRepository: TaskRepository

    @Test
    fun `should return all tasks`() {
        val task1 = TaskEntity(1L, "Task 1", "Description 1", false)
        val task2 = TaskEntity(2L, "Task 2", "Description 2", true)
        `when`(taskRepository.findAll()).thenReturn(listOf(task1, task2))

        mockMvc.perform(get("/api/tasks"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].title").value("Task 1"))
            .andExpect(jsonPath("$[0].completed").value(false))
            .andExpect(jsonPath("$[1].id").value(2))
            .andExpect(jsonPath("$[1].title").value("Task 2"))
            .andExpect(jsonPath("$[1].completed").value(true))
    }

    @Test
    fun `should create task`() {
        val createdTask = TaskEntity(3L, "New Task", "Description 3", false)
        `when`(taskRepository.save(any(TaskEntity::class.java))).thenReturn(createdTask)

        mockMvc.perform(
            post("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"title": "New Task", "description": "Description 3"}""")
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.id").value(3))
            .andExpect(jsonPath("$.title").value("New Task"))
            .andExpect(jsonPath("$.completed").value(false))
    }
}
