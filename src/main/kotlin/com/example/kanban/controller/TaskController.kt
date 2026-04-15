package com.example.kanban.controller

import com.example.kanban.entity.Task
import com.example.kanban.repository.TaskRepository
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(
    origins = ["http://localhost:3000"],
    allowedHeaders = ["*"],
    maxAge = 3600,

)
class TaskController(private val taskRepository: TaskRepository) {

    @GetMapping
    fun getAllTasks(): List<Task> = taskRepository.findAll()

    @PostMapping
    fun createTask(@RequestBody task: Task): Task = taskRepository.save(task)

    @PutMapping("/{id}")
    fun updateTask(@PathVariable id: Long, @RequestBody taskDetails: Task): Task {
        val task = taskRepository.findById(id)
            .orElseThrow { RuntimeException("Task not found") }
        
        task.title = taskDetails.title
        task.content = taskDetails.content
        task.priority = taskDetails.priority
        task.columnId = taskDetails.columnId
        
        return taskRepository.save(task)
    }

    @PatchMapping("/{id}/move")
    fun moveTask(@PathVariable id: Long, @RequestParam columnId: String): Task {
        val task = taskRepository.findById(id)
            .orElseThrow { RuntimeException("Task not found") }
        task.columnId = columnId
        return taskRepository.save(task)
    }

    @DeleteMapping("/{id}")
    fun deleteTask(@PathVariable id: Long) {
        taskRepository.deleteById(id)
    }
}
