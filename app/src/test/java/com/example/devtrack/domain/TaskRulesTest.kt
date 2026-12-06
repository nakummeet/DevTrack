package com.example.devtrack.domain

import com.example.devtrack.data.model.*
import org.junit.Assert.*
import org.junit.Test

class TaskRulesTest {
    @Test fun blankAndShortTitlesAreRejected() {
        assertNotNull(validateTask("   ", ""))
        assertNotNull(validateTask("ab", ""))
        assertNull(validateTask(" Fix ", ""))
    }
    @Test fun longFieldsAreRejected() {
        assertNotNull(validateTask("a".repeat(101), ""))
        assertNotNull(validateTask("Fix", "a".repeat(1001)))
    }
    @Test fun filtersCombineAndIgnoreCase() {
        val tasks = listOf(
            Task(1, "Fix login", "Auth", Priority.HIGH),
            Task(2, "Write docs", "Login notes", Priority.LOW, TaskStatus.COMPLETED)
        )
        assertEquals(listOf(1L, 2L), filterTasks(tasks, " LOGIN ", null, null).map { it.id })
        assertEquals(listOf(2L), filterTasks(tasks, "login", TaskStatus.COMPLETED, Priority.LOW).map { it.id })
        assertTrue(filterTasks(tasks, "login", TaskStatus.COMPLETED, Priority.HIGH).isEmpty())
        assertEquals(2, tasks.size)
    }
}
