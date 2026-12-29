package com.resourcebooking.booking;

import com.resourcebooking.organization.Organization;
import com.resourcebooking.organization.OrganizationRepository;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;

@SpringBootTest
@AutoConfigureMockMvc
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ResourceService resourceService;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private OrganizationRepository organizationRepository;

    private Long resourceId;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
        resourceService.clear();
        organizationRepository.deleteAll();
        Long organizationId = organizationRepository.save(new Organization("North Clinic")).getId();
        resourceId = resourceService.create(organizationId, organizationId, "Room A", "room").id();    }

    @Test
    void createReturnsCreatedBooking() throws Exception {
        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"resourceId":%d,"startTime":"2026-12-28T10:00:00","endTime":"2026-12-28T11:00:00"}
                                """.formatted(resourceId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.resourceId").value(resourceId))
                .andExpect(jsonPath("$.id").isNumber());
    }
    @Test
void createReturnsNotFoundWhenResourceMissing() throws Exception {
    mockMvc.perform(post("/api/bookings")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"resourceId":999,"startTime":"2026-12-28T10:00:00","endTime":"2026-12-28T11:00:00"}
                            """))
            .andExpect(status().isNotFound());
}

@Test
void createReturnsConflictWhenResourceAlreadyBooked() throws Exception {
    String body = """
            {"resourceId":%d,"startTime":"2026-12-28T10:00:00","endTime":"2026-12-28T11:00:00"}
            """.formatted(resourceId);

    mockMvc.perform(post("/api/bookings")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body))
            .andExpect(status().isCreated());

    mockMvc.perform(post("/api/bookings")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body))
            .andExpect(status().isConflict());
            }

            @Test
void createReturnsBadRequestWhenStartIsAfterEnd() throws Exception {
    mockMvc.perform(post("/api/bookings")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"resourceId":%d,"startTime":"2026-12-28T11:00:00","endTime":"2026-12-28T10:00:00"}
                            """.formatted(resourceId)))
            .andExpect(status().isBadRequest());
            }

            @Test
void createReturnsCreatedWhenBookingsAreAdjacent() throws Exception {
    mockMvc.perform(post("/api/bookings")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"resourceId":%d,"startTime":"2026-12-28T10:00:00","endTime":"2026-12-28T11:00:00"}
                            """.formatted(resourceId)))
            .andExpect(status().isCreated());

    mockMvc.perform(post("/api/bookings")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"resourceId":%d,"startTime":"2026-12-28T11:00:00","endTime":"2026-12-28T12:00:00"}
                            """.formatted(resourceId)))
            .andExpect(status().isCreated());
            }
            @Test
void listReturnsEmptyArrayWhenNoBookings() throws Exception {
    mockMvc.perform(get("/api/bookings"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isEmpty());
}

@Test
void listReturnsCreatedBooking() throws Exception {
    mockMvc.perform(post("/api/bookings")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"resourceId":%d,"startTime":"2026-12-28T10:00:00","endTime":"2026-12-28T11:00:00"}
                            """.formatted(resourceId)))
            .andExpect(status().isCreated());

    mockMvc.perform(get("/api/bookings"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].resourceId").value(resourceId))
            .andExpect(jsonPath("$[0].startTime").value("2026-12-28T10:00:00"))
            .andExpect(jsonPath("$[0].endTime").value("2026-12-28T11:00:00"));}
            @Test
void getByIdReturnsBooking() throws Exception {
    String response = mockMvc.perform(post("/api/bookings")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"resourceId":%d,"startTime":"2026-12-28T10:00:00","endTime":"2026-12-28T11:00:00"}
                            """.formatted(resourceId)))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    Number bookingId = com.jayway.jsonpath.JsonPath.read(response, "$.id");

    mockMvc.perform(get("/api/bookings/" + bookingId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(bookingId.longValue()))
            .andExpect(jsonPath("$.resourceId").value(resourceId));
}

@Test
void getByIdReturnsNotFoundWhenMissing() throws Exception {
    mockMvc.perform(get("/api/bookings/99"))
            .andExpect(status().isNotFound());}

            @Test
void deleteReturnsNoContentWhenExists() throws Exception {
    String response = mockMvc.perform(post("/api/bookings")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"resourceId":%d,"startTime":"2026-12-28T10:00:00","endTime":"2026-12-28T11:00:00"}
                            """.formatted(resourceId)))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getContentAsString();

    Number bookingId = com.jayway.jsonpath.JsonPath.read(response, "$.id");

    mockMvc.perform(delete("/api/bookings/" + bookingId))
            .andExpect(status().isNoContent());

    mockMvc.perform(get("/api/bookings/" + bookingId))
            .andExpect(status().isNotFound());
}

@Test
void deleteReturnsNotFoundWhenMissing() throws Exception {
    mockMvc.perform(delete("/api/bookings/99"))
            .andExpect(status().isNotFound());}

            @Test
void createReturnsBadRequestWhenStartEqualsEnd() throws Exception {
    mockMvc.perform(post("/api/bookings")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("""
                            {"resourceId":%d,"startTime":"2026-12-28T10:00:00","endTime":"2026-12-28T10:00:00"}
                            """.formatted(resourceId)))
            .andExpect(status().isBadRequest());}
}