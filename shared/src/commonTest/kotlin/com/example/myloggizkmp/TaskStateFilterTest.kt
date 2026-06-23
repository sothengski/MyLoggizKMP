package com.example.myloggizkmp

import com.example.myloggizkmp.domain.model.Task
import com.example.myloggizkmp.ui.home.task.TaskState
import com.example.myloggizkmp.ui.home.task.TaskStatusFilter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TaskStateFilterTest {

    private val tasks = listOf(
        Task(id = "1", name = "Buy groceries", categoryIds = listOf("cat1")),
        Task(id = "2", name = "Read a book", isComplete = true, categoryIds = listOf("cat2")),
        Task(id = "3", name = "Exercise", categoryIds = listOf("cat1")),
    )

    @Test
    fun `all filter returns all tasks`() {
        val state = TaskState(tasks = tasks, statusFilter = TaskStatusFilter.All)
        assertEquals(3, state.filteredTasks.size)
    }

    @Test
    fun `pending filter excludes completed tasks`() {
        val state = TaskState(tasks = tasks, statusFilter = TaskStatusFilter.Pending)
        assertTrue(state.filteredTasks.all { !it.isComplete })
        assertEquals(2, state.filteredTasks.size)
    }

    @Test
    fun `completed filter returns only completed tasks`() {
        val state = TaskState(tasks = tasks, statusFilter = TaskStatusFilter.Completed)
        assertTrue(state.filteredTasks.all { it.isComplete })
        assertEquals(1, state.filteredTasks.size)
    }

    @Test
    fun `search filters by name`() {
        val state = TaskState(tasks = tasks, searchQuery = "book")
        assertEquals(1, state.filteredTasks.size)
        assertEquals("Read a book", state.filteredTasks.first().name)
    }

    @Test
    fun `search is case insensitive`() {
        val state = TaskState(tasks = tasks, searchQuery = "GROCERIES")
        assertEquals(1, state.filteredTasks.size)
    }

    @Test
    fun `category filter returns only matching tasks`() {
        val state = TaskState(tasks = tasks, selectedCategoryIds = setOf("cat2"))
        assertEquals(1, state.filteredTasks.size)
        assertEquals("Read a book", state.filteredTasks.first().name)
    }

    @Test
    fun `empty category selection means all selected`() {
        val state = TaskState(tasks = tasks, selectedCategoryIds = emptySet())
        assertTrue(state.isAllCategoriesSelected)
        assertEquals(3, state.filteredTasks.size)
    }

    @Test
    fun `combined search and status filter`() {
        val state = TaskState(
            tasks = tasks,
            searchQuery = "e",                       // matches "Exercise", "Read a book" (no 'e'? - actually "Exercise" has 'e')
            statusFilter = TaskStatusFilter.Pending,
        )
        assertTrue(state.filteredTasks.all { !it.isComplete })
    }
}
