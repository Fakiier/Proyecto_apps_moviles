package cl.cloro.api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Prueba los endpoints con una base H2 en memoria (ver src/test/resources/application.properties)
@SpringBootTest
@AutoConfigureMockMvc
class MedicionApiTests {

    @Autowired
    MockMvc mvc;

    @Test
    void cargaLosDocePuntos() throws Exception {
        mvc.perform(get("/api/puntos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(12)))
                .andExpect(jsonPath("$[0].codigo").value("GN-01"));
    }

    @Test
    void crudDeMedicion() throws Exception {
        String json = "[{\"puntoId\":1,\"nivelCloro\":4.2,\"fechaMillis\":1000,\"registradoPor\":\"Cata\"}]";

        // POST (lo que hace la app) y reintento: no se duplica
        mvc.perform(post("/api/mediciones").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").exists());
        mvc.perform(post("/api/mediciones").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk());
        mvc.perform(get("/api/mediciones/punto/1"))
                .andExpect(jsonPath("$", hasSize(1)));

        // GET con desde
        mvc.perform(get("/api/mediciones?desde=0"))
                .andExpect(jsonPath("$[0].nivelCloro").value(4.2));

        // PUT
        mvc.perform(put("/api/mediciones/1").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"puntoId\":1,\"nivelCloro\":5.5,\"fechaMillis\":1000,\"registradoPor\":\"Cata\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nivelCloro").value(5.5));

        // DELETE
        mvc.perform(delete("/api/mediciones/1")).andExpect(status().isNoContent());
        mvc.perform(get("/api/mediciones/1")).andExpect(status().isNotFound());
    }

    @Test
    void rechazaMedicionInvalida() throws Exception {
        mvc.perform(post("/api/mediciones").contentType(MediaType.APPLICATION_JSON)
                        .content("[{\"puntoId\":99,\"nivelCloro\":4,\"fechaMillis\":1,\"registradoPor\":\"x\"}]"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/mediciones").contentType(MediaType.APPLICATION_JSON)
                        .content("[{\"puntoId\":1,\"nivelCloro\":15,\"fechaMillis\":1,\"registradoPor\":\"x\"}]"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void alertaYAccion() throws Exception {
        mvc.perform(post("/api/alertas").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"puntoId\":2,\"medicionId\":7,\"gravedad\":\"CRITICO\",\"tipo\":\"INSUFICIENTE\",\"fechaMillis\":5}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.abierta").value(true));

        mvc.perform(post("/api/acciones").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"alertaId\":1,\"puntoId\":2,\"medicionId\":7,\"descripcion\":\"Se agrego cloro al tanque\","
                                + "\"responsable\":\"Javier\",\"fecha\":\"28-11-2026 10:00\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"));

        mvc.perform(get("/api/acciones?alertaId=1")).andExpect(jsonPath("$", hasSize(1)));

        mvc.perform(put("/api/alertas/1/cerrar?por=Javier"))
                .andExpect(jsonPath("$.abierta").value(false))
                .andExpect(jsonPath("$.cerradaPor").value("Javier"));

        // Descripción muy corta -> 400 por @Size
        mvc.perform(post("/api/acciones").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"alertaId\":1,\"puntoId\":2,\"medicionId\":7,\"descripcion\":\"corta\","
                                + "\"responsable\":\"Javier\",\"fecha\":\"28-11-2026 10:00\"}"))
                .andExpect(status().isBadRequest());
    }
}
