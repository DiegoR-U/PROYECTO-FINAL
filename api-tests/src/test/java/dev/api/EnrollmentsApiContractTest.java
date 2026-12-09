package dev.api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.lessThan;

/**
 * Pruebas de contrato de API del módulo de inscripciones.
 * Endpoints: POST /enrollments y GET /students/{id}/enrollments.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class EnrollmentsApiContractTest {

    private static final long MAX_RESPONSE_TIME_MS = 2000L;

    private static String existingCourseId;
    private static String unknownCourseId;
    private static String unknownStudentId;

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = System.getenv().getOrDefault("APP_URL", "http://localhost:8030");
        existingCourseId = UUID.randomUUID().toString();
        unknownCourseId  = UUID.randomUUID().toString();
        unknownStudentId = UUID.randomUUID().toString();
    }

    @Test
    @Order(1)
    void enr01_createCourseForEnrollmentTests() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"name\":\"Curso API Inscripciones\",\"duration\":\"5 hours\"}")
        .when()
            .put("/courses/{id}", existingCourseId)
        .then()
            .statusCode(201)
            .time(lessThan(MAX_RESPONSE_TIME_MS));
    }

    @Test
    @Order(2)
    void enr02_postEnrollmentWithInvalidCourseIdShouldReturn400() {
        given()
            .contentType(ContentType.JSON)
            .body(enrollmentPayload(unknownStudentId, "no-es-un-uuid"))
        .when()
            .post("/enrollments")
        .then()
            .statusCode(400)
            .time(lessThan(MAX_RESPONSE_TIME_MS))
            .body(equalTo("Invalid studentId or courseId"));
    }

    @Test
    @Order(3)
    void enr03_postEnrollmentWithInvalidStudentIdShouldReturn400() {
        given()
            .contentType(ContentType.JSON)
            .body(enrollmentPayload("no-es-un-uuid", existingCourseId))
        .when()
            .post("/enrollments")
        .then()
            .statusCode(400)
            .time(lessThan(MAX_RESPONSE_TIME_MS));
    }

    @Test
    @Order(4)
    void enr04_postEnrollmentToUnknownCourseShouldReturn404() {
        given()
            .contentType(ContentType.JSON)
            .body(enrollmentPayload(unknownStudentId, unknownCourseId))
        .when()
            .post("/enrollments")
        .then()
            .statusCode(404)
            .time(lessThan(MAX_RESPONSE_TIME_MS))
            .body(containsString("course"))
            .body(containsString(unknownCourseId));
    }

    @Test
    @Order(5)
    void enr05_postEnrollmentOfUnknownStudentShouldReturn404() {
        given()
            .contentType(ContentType.JSON)
            .body(enrollmentPayload(unknownStudentId, existingCourseId))
        .when()
            .post("/enrollments")
        .then()
            .statusCode(404)
            .time(lessThan(MAX_RESPONSE_TIME_MS))
            .body(containsString("student"))
            .body(containsString(unknownStudentId));
    }

    @Test
    @Order(6)
    void enr06_getEnrollmentsOfStudentWithoutEnrollmentsShouldReturnEmptyList() {
        given()
            .accept(ContentType.JSON)
        .when()
            .get("/students/{id}/enrollments", unknownStudentId)
        .then()
            .statusCode(200)
            .time(lessThan(MAX_RESPONSE_TIME_MS))
            .contentType(ContentType.JSON)
            .body("$", hasSize(0));
    }

    @Test
    @Order(7)
    void enr07_getEnrollmentsWithInvalidStudentIdShouldReturn400() {
        given()
            .accept(ContentType.JSON)
        .when()
            .get("/students/{id}/enrollments", "no-es-un-uuid")
        .then()
            .statusCode(400)
            .time(lessThan(MAX_RESPONSE_TIME_MS));
    }

    private static String enrollmentPayload(String studentId, String courseId) {
        return String.format("{\"studentId\":\"%s\",\"courseId\":\"%s\"}", studentId, courseId);
    }
}
