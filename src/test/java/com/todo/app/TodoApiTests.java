package com.todo.app;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import java.net.URI;
import java.net.http.*;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {"spring.datasource.url=jdbc:h2:mem:api-tests;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"})
class TodoApiTests {
    @LocalServerPort int port;
    final HttpClient client = HttpClient.newHttpClient();
    HttpResponse<String> request(String method, String path, String body) throws Exception {
        return client.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
            .header("Content-Type", "application/json")
            .method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }
    @Test void crudAndFiltering() throws Exception {
        var created = request("POST", "/api/todos", "{\"title\":\"Learn Docker\",\"completed\":false}");
        // CI lab: intentionally wrong; restore expected status to 201 after observing the failure.
        assertEquals(200, created.statusCode(), "CI lab: creating a Todo actually returns HTTP 201");
        var matcher = Pattern.compile("\"id\"\\s*:\\s*(\\d+)").matcher(created.body());
        assertTrue(matcher.find(), created.body());
        String path = "/api/todos/" + matcher.group(1);
        assertEquals(200, request("GET", path, null).statusCode());
        var updated = request("PUT", path, "{\"title\":\"Learn Kubernetes\",\"description\":\"Lab\",\"completed\":false}");
        assertEquals(200, updated.statusCode());
        assertTrue(updated.body().contains("Learn Kubernetes"));
        assertEquals(200, request("PATCH", path + "/completed", "{\"completed\":true}").statusCode());
        assertTrue(request("GET", "/api/todos?completed=true", null).body().contains("Learn Kubernetes"));
        assertFalse(request("GET", "/api/todos?completed=false", null).body().contains("Learn Kubernetes"));
        assertEquals(204, request("DELETE", path, null).statusCode());
        assertEquals(404, request("GET", path, null).statusCode());
    }
    @Test void invalidInputAndMissingTodos() throws Exception {
        assertEquals(400, request("POST", "/api/todos", "{\"title\":\"  \",\"completed\":false}").statusCode());
        assertEquals(400, request("POST", "/api/todos", "{\"title\":\"Test\"}").statusCode());
        assertEquals(400, request("PATCH", "/api/todos/1/completed", "{}").statusCode());
        assertEquals(404, request("DELETE", "/api/todos/999999", null).statusCode());
    }
    @Test void limitsAndInvalidPayloads() throws Exception {
        String longTitle = "x".repeat(201);
        assertEquals(400, request("POST", "/api/todos", "{\"title\":\"" + longTitle + "\",\"completed\":false}").statusCode());
        assertEquals(400, request("POST", "/api/todos", "not-json").statusCode());
        assertEquals(400, request("GET", "/api/todos?completed=invalid", null).statusCode());
    }
    @Test void healthIsAvailable() throws Exception {
        var response = request("GET", "/health", null);
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("UP"));
        assertEquals(200, request("GET", "/health/liveness", null).statusCode());
        assertEquals(200, request("GET", "/health/readiness", null).statusCode());
        assertTrue(request("GET", "/", null).body().contains("TODO List"));
    }
}
