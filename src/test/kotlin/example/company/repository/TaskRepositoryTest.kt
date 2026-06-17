package example.company.repository

import excellent.solution.be.model.TaskEntity
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest

@DataJpaTest
class TaskRepositoryTest {

    @Autowired
    private lateinit var taskRepository: TaskRepository

    @Test
    fun `should save and find tasks`() {
        val task = TaskEntity(
            title = "Test Repository",
            description = "Verify DB persistence",
            completed = false
        )

        val saved = taskRepository.save(task)
        assertThat(saved.id).isNotNull()

        val found = taskRepository.findById(saved.id!!).orElse(null)
        assertThat(found).isNotNull()
        assertThat(found.title).isEqualTo("Test Repository")
        assertThat(found.completed).isFalse()
    }
}
