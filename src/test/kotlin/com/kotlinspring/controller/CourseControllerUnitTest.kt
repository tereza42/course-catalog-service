package com.kotlinspring.controller

import com.kotlinspring.dto.CourseDto
import com.kotlinspring.service.CourseService
import com.kotlinspring.util.courseDTO
import com.ninjasquad.springmockk.MockkBean
import io.mockk.every
import io.mockk.just
import io.mockk.runs
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient
import org.springframework.test.web.reactive.server.WebTestClient
import kotlin.test.assertEquals

@WebMvcTest(controllers = [CourseController::class])
@AutoConfigureWebTestClient
class CourseControllerUnitTest {
    @Autowired
    lateinit var webTestClient: WebTestClient

    @MockkBean
    lateinit var courseServiceMockk: CourseService

    @Test
    fun addCourse() {

        val course = CourseDto(null, "Build Restful APIs using SpringBoot and Kotlin", "teacher", 1)

        every { courseServiceMockk.addCourse(any()) } returns courseDTO(id = 1)

        val savedCourseDto = webTestClient
            .post()
            .uri("/v1/courses")
            .bodyValue(course)
            .exchange()
            .expectStatus().isCreated
            .expectBody(CourseDto::class.java)
            .returnResult()
            .responseBody

        Assertions.assertTrue {
            savedCourseDto!!.id != null
        }
    }

    @Test
    fun addCourse_validation() {

        val course = CourseDto(null, "", "", 1)

        every { courseServiceMockk.addCourse(any()) } returns courseDTO(id = 1)

        val responseError = webTestClient
            .post()
            .uri("/v1/courses")
            .bodyValue(course)
            .exchange()
            .expectStatus().isBadRequest
            .expectBody(String::class.java)
            .returnResult()
            .responseBody

        assertEquals("courseDto.category must not be blank, courseDto.name must not be blank", responseError)
    }

    @Test
    fun addCourse_runtimeException() {

        val course = CourseDto(null, "name", "category", 1)

        val errorMessage = "Unexpected error occurred"
        every { courseServiceMockk.addCourse(any()) } throws RuntimeException(errorMessage)

        val responseError = webTestClient
            .post()
            .uri("/v1/courses")
            .bodyValue(course)
            .exchange()
            .expectStatus().is5xxServerError
            .expectBody(String::class.java)
            .returnResult()
            .responseBody

        assertEquals(errorMessage, responseError)
    }

    @Test
    fun retrieveAllCourses() {
        every { courseServiceMockk.retrieveAllCourses(any())}.returnsMany(
            listOf(
                courseDTO(id = 1),
                courseDTO(id = 2, name = "Build RestFul APis using SpringBoot and Kotlin")
            )
        )

        val courseDtos = webTestClient
            .get()
            .uri("/v1/courses")
            .exchange()
            .expectStatus().isOk
            .expectBodyList(CourseDto::class.java)
            .returnResult()
            .responseBody

        println(courseDtos)
        assertEquals(2, courseDtos!!.size)
    }

    @Test
    fun updateCourse() {
        every { courseServiceMockk.updateCourse(any(), any()) } returns courseDTO(id = 100,
            name = "Build RestFul APis using SpringBoot and Kotlin1")

        val updateDto = CourseDto(
            null,
            "Build RestFul APis using SpringBoot and Kotlin1", "Development"
        )

        val updatedCourse = webTestClient
            .put()
            .uri("/v1/courses/{courseId}", 100)
            .bodyValue(updateDto)
            .exchange()
            .expectStatus().isOk
            .expectBody(CourseDto::class.java)
            .returnResult()
            .responseBody

        assertEquals("Build RestFul APis using SpringBoot and Kotlin1", updatedCourse!!.name)
    }

    @Test
    fun deleteCourse() {
        every { courseServiceMockk.deleteCourse(any()) } just runs

        webTestClient
            .delete()
            .uri("/v1/courses/{courseId}", 100)
            .exchange()
            .expectStatus().isNoContent
    }
}