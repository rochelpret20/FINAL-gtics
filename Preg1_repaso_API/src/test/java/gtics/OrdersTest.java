package gtics;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class OrdersTest {

    private static final String BASE = "/api/orders";
    private static final String JUEGO = """
        {
          "nombre": "Órbita Azul",
          "descripcion": "Exploración espacial",
          "precio": 69.9,
          "image": "orbita.png",
          "idgenero": 1,
          "idplataforma": 1,
          "ideditora": 1,
          "iddistribuidora": 1
        }
        """;

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @Test
    void listaLosJuegosConNombresDeCatalogoYConservaRelacionesNulas() throws Exception {
        mvc.perform(get(BASE))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result").value("success"))
            .andExpect(jsonPath("$.data.length()").value(2))
            .andExpect(jsonPath("$.data[0].genero").value("Aventura"))
            .andExpect(jsonPath("$.data[0].plataforma").value("PC"))
            .andExpect(jsonPath("$.data[0].editora").value("Estudio Azul"))
            .andExpect(jsonPath("$.data[0].distribuidora").value("Costa Digital"))
            .andExpect(jsonPath("$.data[1].editora").value(nullValue()))
            .andExpect(jsonPath("$.data[*].idjuego").isEmpty())
            .andExpect(jsonPath("$.data[*].idgenero").isEmpty())
            .andExpect(jsonPath("$.data[*].idplataforma").isEmpty())
            .andExpect(jsonPath("$.data[*].ideditora").isEmpty())
            .andExpect(jsonPath("$.data[*].iddistribuidora").isEmpty());
    }

    @Test
    void devuelveElJuegoSolicitadoYRechazaIdsQueFaltanONoExisten() throws Exception {
        mvc.perform(get(BASE + "/game").param("id", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.nombre").value("Ciudad Nube"))
            .andExpect(jsonPath("$.data.descripcion").value("Juego de exploración"))
            .andExpect(jsonPath("$.data.precio").value(59.9))
            .andExpect(jsonPath("$.data.image").value("ciudad-nube.png"))
            .andExpect(jsonPath("$.data.idjuego").doesNotHaveJsonPath());
        for (String id : new String[]{"", "texto", "99999"}) {
            mvc.perform(get(BASE + "/game").param("id", id))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.result").value("error"))
                .andExpect(jsonPath("$.msg").value("parámetros incorrectos"));
        }
        mvc.perform(get(BASE + "/game")).andExpect(status().isBadRequest());
    }

    @Test
    void creaYActualizaElJuegoCompleto() throws Exception {
        var response = mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(JUEGO))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.result").value("success"))
            .andExpect(jsonPath("$.data.new_id").isNumber())
            .andReturn().getResponse();
        int id = json.readTree(response.getContentAsByteArray()).at("/data/new_id").asInt();

        String nuevoJuego = JUEGO.replace("Órbita Azul", "Órbita Dos")
            .replace("69.9", "75.9")
            .replace("orbita.png", "orbita-dos.png")
            .replace("\"ideditora\": 1", "\"ideditora\": 2");

        mvc.perform(put(BASE + "/{id}", id).contentType(MediaType.APPLICATION_JSON).content(nuevoJuego))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.result").value("success"))
            .andExpect(jsonPath("$.data.updated_id").value(id));

        mvc.perform(get(BASE + "/game").param("id", String.valueOf(id)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.nombre").value("Órbita Dos"))
            .andExpect(jsonPath("$.data.precio").value(75.9))
            .andExpect(jsonPath("$.data.image").value("orbita-dos.png"))
            .andExpect(jsonPath("$.data.editora").value("Estudio Sur"));
    }

    @Test
    void rechazaJsonIncompletoIdsInvalidosYReferenciasInexistentes() throws Exception {
        String incompleto = """
            {"nombre":"Ejemplo","descripcion":"Detalle","image":"demo.png",
             "idgenero":1,"idplataforma":1,"ideditora":1,"iddistribuidora":1}
            """;
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(incompleto))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.result").value("error"));
        mvc.perform(put(BASE + "/1").contentType(MediaType.APPLICATION_JSON).content(incompleto))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.msg").value("parámetros incorrectos"));
        mvc.perform(put(BASE).contentType(MediaType.APPLICATION_JSON).content(JUEGO))
            .andExpect(status().isBadRequest());
        mvc.perform(put(BASE + "/99999").contentType(MediaType.APPLICATION_JSON).content(JUEGO))
            .andExpect(status().isBadRequest());
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON)
                    .content(JUEGO.replace("\"idgenero\": 1", "\"idgenero\": 99999")))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.msg").value("parámetros incorrectos"));
        mvc.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content("{"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.msg").value("parámetros incorrectos"));
    }
}
