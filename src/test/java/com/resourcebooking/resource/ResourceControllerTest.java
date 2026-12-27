package com.resourcebooking.resource;

import com.resourcebooking.booking.BookingRepository;
import com.resourcebooking.organization.Organization;
import com.resourcebooking.organization.OrganizationRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ResourceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ResourceService resourceService;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private OrganizationRepository organizationRepository;

    private Long organizationId;

    @BeforeEach
    void resetResources() {
        bookingRepository.deleteAll();
        resourceService.clear();
        organizationRepository.deleteAll();
        organizationId = organizationRepository.save(new Organization("North Clinic")).getId();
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
                                {"organizationId":%d,"name":"Room A","type":"room"}
                                """.formatted(organizationId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.organizationId").value(organizationId))
                .andExpect(jsonPath("$.name").value("Room A"))
                .andExpect(jsonPath("$.type").value("room"))
                .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    void createRejectsBlankName() throws Exception {
        mockMvc.perform(post("/api/resources")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"organizationId":%d,"name":"","type":"room"}
                                """.formatted(organizationId)))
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
                                {"organizationId":%d,"name":"Room A","type":"room"}
                                """.formatted(organizationId)))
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
                                {"organizationId":%d,"name":"Room A","type":"room"}
                                """.formatted(organizationId)))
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
                                {"organizationId":%d,"name":"Room A","type":"room"}
                                """.formatted(organizationId)))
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

    @Test
void createReturnsNotFoundWhenOrganizationMissing() throws Exception {
    mockMvc.perform(post("/api/resources")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"organizationId":999,"name":"Room A","type":"room"}
                            """))
            .andExpect(status().isNotFound());}
}
