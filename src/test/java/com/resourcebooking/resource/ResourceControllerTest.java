package com.resourcebooking.resource;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.BeforeEach;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import com.jayway.jsonpath.JsonPath;
import com.resourcebooking.booking.BookingRepository;


@SpringBootTest
@AutoConfigureMockMvc
class ResourceControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ResourceService resourceService;
    @Autowired
    private BookingRepository bookingRepository;

    @BeforeEach
    void resetResources() {
    bookingRepository.deleteAll();
    resourceService.clear();
    }

    @Test
void listReturnsEmptyArrayWhenNoResources() throws Exception {
    mockMvc.perform(get("/api/resources"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isEmpty());
            }
            @Test
void createReturnsCreatedResource() throws Exception {
    mockMvc.perform(post("/api/resources")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"name":"Room A","type":"room"}
                            """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("Room A"))
            .andExpect(jsonPath("$.type").value("room"))
            .andExpect(jsonPath("$.id").isNumber());
            }
            @Test
void createRejectsBlankName() throws Exception {
    mockMvc.perform(post("/api/resources")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"name":"","type":"room"}
                            """))
            .andExpect(status().isBadRequest());
            }
            @Test
void getByIdReturnsNotFoundWhenMissing() throws Exception {
    mockMvc.perform(get("/api/resources/99"))
            .andExpect(status().isNotFound());
            }

            @Test
void getByIdReturnsResourceWhenExists() throws Exception {
    String body = mockMvc.perform(post("/api/resources")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"name":"Room A","type":"room"}
                            """))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    Number id = JsonPath.read(body, "$.id");

    mockMvc.perform(get("/api/resources/" + id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.name").value("Room A"))
            .andExpect(jsonPath("$.type").value("room"));
}

@Test
void updateReturnsUpdatedResource() throws Exception {
    String body = mockMvc.perform(post("/api/resources")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"name":"Room A","type":"room"}
                            """))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    Number id = JsonPath.read(body, "$.id");

    mockMvc.perform(put("/api/resources/" + id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"name":"Room B","type":"room"}
                            """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id))
            .andExpect(jsonPath("$.name").value("Room B"))
            .andExpect(jsonPath("$.type").value("room"));
}

@Test
void updateReturnsNotFoundWhenMissing() throws Exception {
    mockMvc.perform(put("/api/resources/99")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"name":"Room B","type":"room"}
                            """))
            .andExpect(status().isNotFound());
}

@Test
void deleteReturnsNoContentWhenExists() throws Exception {
    String body = mockMvc.perform(post("/api/resources")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"name":"Room A","type":"room"}
                            """))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    Number id = JsonPath.read(body, "$.id");

    mockMvc.perform(delete("/api/resources/" + id))
            .andExpect(status().isNoContent());

    mockMvc.perform(get("/api/resources/" + id))
            .andExpect(status().isNotFound());
}

            @Test
void deleteReturnsNotFoundWhenMissing() throws Exception {
    mockMvc.perform(delete("/api/resources/99"))
            .andExpect(status().isNotFound());
            }

}
