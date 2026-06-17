package example.company.controller

import excellent.solution.be.api.TasksApi
import excellent.solution.be.model.CreateTaskRequest
import excellent.solution.be.model.Task
import example.company.model.TaskEntity
import example.company.repository.TaskRepository
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RestController

@RestController
class TaskController(private val taskRepository: TaskRepository) : TasksApi {

    override fun getTasks(): ResponseEntity<List<Task>> {
        val taskEntities = taskRepository.findAll()
        val tasks = taskEntities.map { entity ->
            Task(
                id = entity.id ?: 0L,
                title = entity.title,
                description = entity.description,
                completed = entity.completed
            )
        }
        return ResponseEntity.ok(tasks)
    }

    override fun createTask(createTaskRequest: CreateTaskRequest): ResponseEntity<Task> {
        val entity = TaskEntity(
            title = createTaskRequest.title,
            description = createTaskRequest.description,
            completed = false
        )
        val savedEntity = taskRepository.save(entity)
        val taskDto = Task(
            id = savedEntity.id ?: 0L,
            title = savedEntity.title,
            description = savedEntity.description,
            completed = savedEntity.completed
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(taskDto)
    }
}
