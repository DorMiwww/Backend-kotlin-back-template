package example.company.integration

import excellent.solution.be.model.CreateTaskRequest
import excellent.solution.be.model.Task
import excellent.solution.be.repository.TaskRepository
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.resttestclient.TestRestTemplate
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.HttpStatus
import org.springframework.test.context.ActiveProfiles

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
class TaskIntegrationTest {

    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Autowired
    private lateinit var taskRepository: TaskRepository

    @BeforeEach
    fun setUp() {
        taskRepository.deleteAll()
    }

    @Test
    fun `should perform end-to-end task creation and retrieval`() {
        // 1. Verify initially empty list of tasks
        val getResponseBefore = restTemplate.getForEntity(
            "http://localhost:$port/api/tasks",
            Array<Task>::class.java
        )
        assertThat(getResponseBefore.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(getResponseBefore.body).isEmpty()

        // 2. Create a new task
        val createTaskRequest = CreateTaskRequest(
            title = "Integration Task",
            description = "E2E Integration Test Description"
        )
        val postResponse = restTemplate.postForEntity(
            "http://localhost:$port/api/tasks",
            createTaskRequest,
            Task::class.java
        )
        assertThat(postResponse.statusCode).isEqualTo(HttpStatus.CREATED)
        val createdTask = postResponse.body!!
        assertThat(createdTask.id).isNotNull()
        assertThat(createdTask.title).isEqualTo("Integration Task")
        assertThat(createdTask.completed).isFalse()

        // 3. Verify task is listed
        val getResponseAfter = restTemplate.getForEntity(
            "http://localhost:$port/api/tasks",
            Array<Task>::class.java
        )
        assertThat(getResponseAfter.statusCode).isEqualTo(HttpStatus.OK)
        val tasks = getResponseAfter.body!!
        assertThat(tasks).hasSize(1)
        assertThat(tasks[0].id).isEqualTo(createdTask.id)
        assertThat(tasks[0].title).isEqualTo("Integration Task")
    }
}
