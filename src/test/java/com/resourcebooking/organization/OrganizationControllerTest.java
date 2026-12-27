package com.resourcebooking.organization;

import com.resourcebooking.booking.BookingRepository;
import com.resourcebooking.resource.ResourceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OrganizationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ResourceService resourceService;

    @Autowired
    private OrganizationRepository organizationRepository;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        resourceService.clear();
        organizationRepository.deleteAll();
    }

    @Test
    void listReturnsEmptyArrayWhenNoOrganizations() throws Exception {
        mockMvc.perform(get("/api/organizations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void createReturnsCreatedOrganization() throws Exception {
        mockMvc.perform(post("/api/organizations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"City Salon"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("City Salon"))
                .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    void createRejectsBlankName() throws Exception {
        mockMvc.perform(post("/api/organizations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":""}
                                """))
                .andExpect(status().isBadRequest());
    }
    @Test
void getByIdReturnsOrganization() throws Exception {
    String response = mockMvc.perform(post("/api/organizations")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"name":"City Salon"}
                            """))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    Number organizationId = com.jayway.jsonpath.JsonPath.read(response, "$.id");

    mockMvc.perform(get("/api/organizations/" + organizationId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(organizationId.longValue()))
            .andExpect(jsonPath("$.name").value("City Salon"));
}

@Test
void getByIdReturnsNotFoundWhenMissing() throws Exception {
    mockMvc.perform(get("/api/organizations/99"))
            .andExpect(status().isNotFound());}


            @Test
void listResourcesReturnsOnlyThatOrganizationResources() throws Exception {
    Long clinicId = organizationRepository.save(new Organization("North Clinic")).getId();
    Long salonId = organizationRepository.save(new Organization("City Salon")).getId();

    mockMvc.perform(post("/api/resources")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"organizationId":%d,"name":"Room A","type":"room"}
                            """.formatted(clinicId)))
            .andExpect(status().isCreated());

    mockMvc.perform(post("/api/resources")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"organizationId":%d,"name":"Chair 1","type":"chair"}
                            """.formatted(salonId)))
            .andExpect(status().isCreated());

    mockMvc.perform(get("/api/organizations/" + clinicId + "/resources"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].name").value("Room A"))
            .andExpect(jsonPath("$[0].organizationId").value(clinicId));
}

@Test
void listResourcesReturnsNotFoundWhenOrganizationMissing() throws Exception {
    mockMvc.perform(get("/api/organizations/99/resources"))
            .andExpect(status().isNotFound());}
}