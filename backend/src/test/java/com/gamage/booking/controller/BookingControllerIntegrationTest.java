package com.gamage.booking.controller;

import com.gamage.booking.repository.BookingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BookingControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookingRepository bookingRepository;

    @BeforeEach
    void setUp() {
        bookingRepository.deleteAll();
    }

    @Test
    @DisplayName("1. Successful booking creates slot and returns daily schedule in start-time order")
    void successfulBookingAndScheduleOrder() throws Exception {
        String afternoonPayload = """
                {
                  "title": "Architecture Sync",
                  "type": "Meeting",
                  "date": "2026-12-14",
                  "startTime": "14:00",
                  "endTime": "14:30"
                }
                """;
        String morningPayload = """
                {
                  "title": "Backend Engineer Interview",
                  "type": "Interview",
                  "date": "2026-12-14",
                  "startTime": "10:00",
                  "endTime": "10:30"
                }
                """;

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(afternoonPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Architecture Sync"))
                .andExpect(jsonPath("$.type").value("Meeting"));

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(morningPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Backend Engineer Interview"))
                .andExpect(jsonPath("$.type").value("Interview"));

        mockMvc.perform(get("/api/bookings").param("date", "2026-12-14"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title").value("Backend Engineer Interview"))
                .andExpect(jsonPath("$[0].startTime").value("10:00:00"))
                .andExpect(jsonPath("$[1].title").value("Architecture Sync"))
                .andExpect(jsonPath("$[1].startTime").value("14:00:00"));
    }

    @Test
    @DisplayName("2. Overlapping booking (10:15-10:45 over 10:00-10:30) is rejected with 409 Conflict")
    void overlappingBookingIsRejected() throws Exception {
        String initial = """
                {
                  "title": "Frontend Interview",
                  "type": "Interview",
                  "date": "2026-12-14",
                  "startTime": "10:00",
                  "endTime": "10:30"
                }
                """;
        String overlap = """
                {
                  "title": "Team Standup",
                  "type": "Meeting",
                  "date": "2026-12-14",
                  "startTime": "10:15",
                  "endTime": "10:45"
                }
                """;

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(initial))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(overlap))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value(containsString("overlaps")));
    }

    @Test
    @DisplayName("3. Back-to-back booking (10:30-11:00 after 10:00-10:30) is allowed")
    void backToBackBookingIsAllowed() throws Exception {
        String first = """
                {
                  "title": "Screening Call",
                  "type": "Interview",
                  "date": "2026-12-14",
                  "startTime": "10:00",
                  "endTime": "10:30"
                }
                """;
        String backToBack = """
                {
                  "title": "Hiring Manager Sync",
                  "type": "Meeting",
                  "date": "2026-12-14",
                  "startTime": "10:30",
                  "endTime": "11:00"
                }
                """;

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(first))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(backToBack))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.startTime").value("10:30:00"))
                .andExpect(jsonPath("$.endTime").value("11:00:00"));

        mockMvc.perform(get("/api/bookings").param("date", "2026-12-14"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @DisplayName("4. Invalid time range (endTime <= startTime) is rejected with 400 Bad Request")
    void invalidTimeRangeIsRejected() throws Exception {
        String endBeforeStart = """
                {
                  "title": "Invalid Range Slot",
                  "type": "Interview",
                  "date": "2026-12-14",
                  "startTime": "11:30",
                  "endTime": "11:00"
                }
                """;
        String equalTimes = """
                {
                  "title": "Zero Duration Slot",
                  "type": "Meeting",
                  "date": "2026-12-14",
                  "startTime": "11:00",
                  "endTime": "11:00"
                }
                """;

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(endBeforeStart))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("End time must be later than start time")));

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(equalTimes))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("5. Missing required fields are rejected with 400 Bad Request")
    void missingRequiredFieldsAreRejected() throws Exception {
        String missingFields = """
                {
                  "title": "",
                  "type": null,
                  "date": null
                }
                """;

        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(missingFields))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.title").exists())
                .andExpect(jsonPath("$.fieldErrors.type").exists())
                .andExpect(jsonPath("$.fieldErrors.date").exists());
    }

    @Test
    @DisplayName("6. Empty schedule day returns empty array")
    void emptyDayReturnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/bookings").param("date", "2026-12-25"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
