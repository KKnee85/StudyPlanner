package com.swe.studyplanner.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.gson.GsonBuilder

import com.kizitonwose.calendar.core.minusDays
import com.kizitonwose.calendar.core.now
import com.kizitonwose.calendar.core.plusDays
import com.swe.studyplanner.theme.Gruvbox
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import java.io.File

class PlannerData(private val accountId: Int) {
    val today: LocalDate = LocalDate.now()

    private val studyPlannerDB = File(System.getProperty("user.home"), ".studyplanner_user_$accountId.json")

    private val gson =
        GsonBuilder()
            .registerTypeAdapter(LocalDate::class.java, DateAdapter())
            .setPrettyPrinting()
            .create()

    var courses: List<Course> by mutableStateOf(emptyList())
        private set

    var tasks: List<TaskItem> by mutableStateOf(emptyList())
        private set

    var blocks: List<StudyBlock> by mutableStateOf(emptyList())
        private set

    var resources: List<ResourceLink> by mutableStateOf(emptyList())
        private set

    init {
        readFromJson()
    }

    fun course(id: Int?): Course? = courses.firstOrNull { it.id == id }

    fun tasksDueOn(date: LocalDate): List<TaskItem> = tasks.filter { it.dueDate == date }

    fun blocksOn(date: LocalDate): List<StudyBlock> = blocks.filter { it.date == date }.sortedBy { it.start }

    fun classesOn(date: LocalDate): List<Pair<Course, ClassMeeting>> =
        courses
            .flatMap { course ->
                course.schedule
                    .filter { it.dayOfWeek == date.dayOfWeek }
                    .map { course to it }
            }
            .sortedBy { (_, meeting) -> meeting.start }

    fun addCourse(
        name: String,
        code: String,
        instructor: String,
        schedule: List<ClassMeeting>,
    ) {
        courses = courses + Course(
            id = (courses.maxOfOrNull { it.id } ?: 0) + 1,
            name = name,
            code = code,
            instructor = instructor,
            schedule = schedule,
            color = Gruvbox.CourseColors[courses.size % Gruvbox.CourseColors.size],

        )
        saveToJson()
    }

    fun addTask(
        // Adds task to TaskItem (will have to update with final data storage)
        title: String,
        courseId: Int?,
        dueDate: LocalDate,
        dueTime: String,
        priority: Priority,
        notes: String,
    ) {
        tasks = tasks +
                TaskItem(
                    id = (tasks.maxOfOrNull { it.id } ?: 0) + 1,
                    title = title,
                    courseId = courseId,
                    dueDate = dueDate,
                    dueTime = dueTime,
                    priority = priority,
                    notes = notes,
                )
        saveToJson()
    }

    fun addBlock(
        // Adds block to StudyBlock (will have to update)
        title: String,
        courseId: Int?,
        date: LocalDate,
        start: String,
        end: String,
        repeat: String,
        notes: String,
    ) {
        blocks = blocks +
                StudyBlock(
                    id = (blocks.maxOfOrNull { it.id } ?: 0) + 1,
                    title = title,
                    courseId = courseId,
                    date = date,
                    start = start,
                    end = end,
                    repeat = repeat,
                    notes = notes,
                )
        saveToJson()
    }

    fun updateBlock(updatedBlock: StudyBlock) {
        blocks = blocks.map { block ->
            if (block.id == updatedBlock.id) updatedBlock else block
        }
        saveToJson()
    }

    fun deleteTask(id: Int) {
        tasks = tasks.filterNot { it.id == id }
        saveToJson()
    }

    fun deleteBlock(id: Int) {
        blocks = blocks.filterNot { it.id == id }
        saveToJson()
    }

    fun saveToJson() {
        try {
            val dbValues =
                PlannerDatabase(
                    courses,
                    tasks,
                    blocks,
                    resources,
                )
            studyPlannerDB.parentFile?.mkdirs()
            studyPlannerDB.writeText(gson.toJson(dbValues))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun readFromJson() {
        if (!studyPlannerDB.exists()) return

        try {
            val dbValues = gson.fromJson(studyPlannerDB.readText(), PlannerDatabase::class.java)
            if (dbValues != null) {
                courses = dbValues.courses
                tasks = dbValues.tasks
                blocks = dbValues.blocks
                resources = dbValues.resources
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    fun updateTask(updatedTask: TaskItem) {
        tasks = tasks.map { task ->
            if (task.id == updatedTask.id) updatedTask else task
        }
        saveToJson()
    }

    fun updateCourse(updatedCourse: Course) {
        courses = courses.map { course ->
            if (course.id == updatedCourse.id) updatedCourse else course
        }
        saveToJson()
    }

    fun deleteCourse(courseId: Int) {
        courses = courses.filter { it.id != courseId }
        tasks = tasks.filter { it.courseId != courseId }
        blocks = blocks.filter { it.courseId != courseId }

        resources = resources.map { resource ->
            resource.copy(
                courseIds = resource.courseIds.filter { it != courseId }
            )
        }

        saveToJson()
    }

    fun addResource(resource: ResourceLink) {
        resources = resources + resource
        saveToJson()
    }

    fun updateResource(updatedResource: ResourceLink) {
        resources = resources.map { resource ->
            if (resource.id == updatedResource.id) updatedResource
            else resource
        }
        saveToJson()
    }


    fun deleteResource(resourceId: Int) {
        resources = resources.filter { it.id != resourceId }
        saveToJson()
    }

    fun conflictsFor(
        date: LocalDate, start: String, end: String, repeat: String, ignoreBlockId: Int? = null,
    ): List<String> {
        val stepDays = when (repeat) {
            "Weekly" -> 7; "Bi-weekly" -> 14; else -> 0
        }
        val dates = if (stepDays == 0) listOf(date)
        else (0 until 16).map { date.plus(it * stepDays, DateTimeUnit.DAY) }
        val found = linkedSetOf<String>()
        for (date in dates) {
            blocksOn(date)
                .filter { it.id != ignoreBlockId && overlaps(start, end, it.start, it.end) }
                .forEach {
                    found += "Overlaps with study block \"${it.title\" (${it.start}-{it.end})}"}
                    classesOn(date)
                        .filter { (_, m) -> overlaps(start, end, m.start, m.end) }
                        .forEach { (c, m) -> found += "Overlaps ${c.code} class (${m.start}-${m.end}" }
                }
            }
        return found.toList()
        }

    fun conflictsOn(date: LocalDate): List<String> {
        val timeSlots = blocksOn(date).map { TimeSlot(it.title, it.start, it.end) } + classesOn(date).map { (c, m) -> TimeSlot(c.code, m.start, m.end) }
        return buildList {
            for (i in timeSlots.indices) for (j in i + 1 until timeSlots.size) {
                if (overlaps(timeSlots[i].start, timeSlots[i].end, timeSlots[j].start, timeSlots[j].end))
                    add("${timeSlots[i].label} overlaps with ${timeSlots[j].label}")
            }
        }
    }
}



