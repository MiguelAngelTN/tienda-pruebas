package cl.ejemplo.tienda;

import static org.junit.jupiter.api.Assertions.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** PRUEBAS DE INTEGRACIÓN: servidor HTTP real + lógica de negocio (puerto efímero). */
class AppIT {

    private static App app;
    private static final HttpClient http = HttpClient.newHttpClient();

    @BeforeAll
    static void arrancar() throws Exception {
        app = new App(0, "test");
        app.start();
    }

    @AfterAll
    static void detener() { app.stop(); }

    private HttpResponse<String> get(String path) throws Exception {
        return http.send(HttpRequest.newBuilder(
                URI.create("http://localhost:" + app.port() + path)).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void healthResponde200() throws Exception {
        var r = get("/health");
        assertEquals(200, r.statusCode());
        assertEquals("OK", r.body());
    }

    @Test
    void versionExpuesta() throws Exception {
        assertEquals("test", get("/version").body());
    }

    @Test
    void apiCalculaTotal() throws Exception {
        var r = get("/api/total?monto=100&descuento=10");
        assertEquals(200, r.statusCode());
        assertEquals("{\"total\":107.10}", r.body());
    }

    @Test
    void apiRechazaEntradaInvalida() throws Exception {
        assertEquals(400, get("/api/total?monto=abc").statusCode());
        assertEquals(400, get("/api/total?monto=10&descuento=500").statusCode());
    }
}
