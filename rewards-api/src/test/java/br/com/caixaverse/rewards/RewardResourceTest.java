package br.com.caixaverse.rewards;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
public class RewardResourceTest {
    @Test
    void hello() {
        given().when().get("/hello")
                .then().statusCode(200).body(is("Hello from Quarkus REST"));
    }

    @Test
    void createAndFindById() {
        String name = uniqueName("Caneca");
        var created = given().contentType(ContentType.JSON)
                .body(payload(name, 150))
                .when().post("/rewards")
                .then().statusCode(201)
                .body("id", notNullValue())
                .body("name", is(name)).body("points", is(150))
                .extract().response();
        long id = created.jsonPath().getLong("id");
        assertTrue(id > 0);
        assertTrue(created.header("Location").endsWith("/rewards/" + id));
        given().pathParam("id", id).when().get("/rewards/{id}")
                .then().statusCode(200).body("name", is(name)).body("points", is(150));
    }

    @Test
    void missingRewardReturns404() {
        given().when().get("/rewards/-1").then().statusCode(404);
    }

    @Test
    void rejectBlankName() {
        given().contentType(ContentType.JSON).body(payload("   ", 150))
                .when().post("/rewards").then().statusCode(400);
    }

    @Test
    void rejectNonPositivePointsWithoutPersisting() {
        String name = uniqueName("invalida");
        given().contentType(ContentType.JSON).body(payload(name, 0))
                .when().post("/rewards").then().statusCode(400);
        given().queryParam("name", name).when().get("/rewards")
                .then().statusCode(200).body("size()", is(0));
    }

    @Test
    void rejectOversizedName() {
        given().contentType(ContentType.JSON).body(payload("a".repeat(256), 10))
                .when().post("/rewards").then().statusCode(400);
    }

    @Test
    void rejectNullName() {
        given().contentType(ContentType.JSON).body("{\"name\":null,\"points\":10}")
                .when().post("/rewards").then().statusCode(400);
    }

    @Test
    void searchByPartialNameIgnoringCase() {
        String token = UUID.randomUUID().toString();
        String name = "Caneca CaixaVerse " + token;
        create(name, 200);
        given().queryParam("name", "CANECA CAIXAVERSE " + token)
                .when().get("/rewards").then().statusCode(200)
                .body("size()", is(1)).body("[0].name", is(name));
    }

    @Test
    void searchWithoutResultsReturnsEmptyList() {
        given().queryParam("name", uniqueName("inexistente"))
                .when().get("/rewards").then().statusCode(200).body("size()", is(0));
    }

    @Test
    void listCatalogAndTrimName() {
        String name = uniqueName("Camiseta");
        create("  " + name + "  ", 90);
        given().when().get("/rewards").then().statusCode(200)
                .body("name", hasItem(name));
    }

    private static String uniqueName(String prefix) {
        return prefix + "-" + UUID.randomUUID();
    }

    private static String payload(String name, int points) {
        // Todos os nomes de teste são strings controladas, sem aspas ou escapes.
        return "{\"name\":\"%s\",\"points\":%d}".formatted(name, points);
    }

    private static void create(String name, int points) {
        given().contentType(ContentType.JSON).body(payload(name, points))
                .when().post("/rewards").then().statusCode(201);
    }
}
