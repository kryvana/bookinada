package com.bookinada.flight_service.controller;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(
        classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD
)
class FlightControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String VALID_RESERVATION = """
            {
                "passengers": [
                    {
                        "firstName": "Jane",
                        "lastName": "Doe"
                    },
                    {
                        "firstName": "Jon",
                        "lastName": "Doe"
                    }
                ]
            }
            """;

    @Test
    void searchFlights_returns200AndMatchingFlights()
            throws Exception {

        mockMvc.perform(
                get("/api/flights")
                        .param("origin", "MUC")
                        .param("destination", "LIS")
                        .param("departureDate", "2026-12-20")
                        .param("numPassengers", "2")
        )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("FL123"))
                .andExpect(jsonPath("$[1].id").value("FL234"));
    }

    @Test
    void searchFlights_returnsEmptyArrayWhenNoResults()
            throws Exception {

        mockMvc.perform(
                get("/api/flights")
                        .param("origin", "MUC")
                        .param("destination", "LIS")
                        .param("departureDate", "2026-12-20")
                        .param("numPassengers", "100")
        )
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void searchFlights_returns400ForMissingParameter()
            throws Exception {

        mockMvc.perform(
                get("/api/flights")
                        .param("origin", "MUC")
                        .param("departureDate", "2026-12-20")
                        .param("numPassengers", "2")
        )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").isString());
    }

    @Test
    void searchFlights_returns400ForMalformedDate()
            throws Exception {

        mockMvc.perform(
                get("/api/flights")
                        .param("origin", "MUC")
                        .param("destination", "LIS")
                        .param("departureDate", "invalid")
                        .param("numPassengers", "2")
        )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }

    @Test
    void searchFlights_returns422ForInvalidPassengerCount()
            throws Exception {

        mockMvc.perform(
                get("/api/flights")
                        .param("origin", "MUC")
                        .param("destination", "LIS")
                        .param("departureDate", "2026-12-20")
                        .param("numPassengers", "0")
        )
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.code")
                        .value("INVALID_REQUEST"));
    }

    @Test
    void getFlightDetails_returns200AndFlight()
            throws Exception {

        mockMvc.perform(get("/api/flights/FL123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("FL123"))
                .andExpect(jsonPath("$.flightNumber").value("LH1790"))
                .andExpect(jsonPath("$.origin").value("MUC"))
                .andExpect(jsonPath("$.destination").value("LIS"))
                .andExpect(jsonPath("$.departureTime").isString())
                .andExpect(jsonPath("$.arrivalTime").isString())
                .andExpect(jsonPath("$.price").value(400.0))
                .andExpect(jsonPath("$.availableSeats").value(5));
    }

    @Test
    void getFlightDetails_returns404ForUnknownFlight()
            throws Exception {

        mockMvc.perform(get("/api/flights/FL999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code")
                        .value("FLIGHT_NOT_FOUND"))
                .andExpect(jsonPath("$.message").isString());
    }

    @Test
    void createReservation_returns201AndReservation()
            throws Exception {

        mockMvc.perform(
                post("/api/flights/FL123/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_RESERVATION)
        )
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.reservationId").isString())
                .andExpect(jsonPath("$.flightId").value("FL123"))
                .andExpect(jsonPath("$.totalPrice").value(800.0))
                .andExpect(jsonPath("$.passengers.length()").value(2))
                .andExpect(jsonPath("$.passengers[0].passengerId")
                        .isNumber())
                .andExpect(jsonPath("$.passengers[0].firstName")
                        .value("Jane"))
                .andExpect(jsonPath("$.passengers[0].lastName")
                        .value("Doe"))
                .andExpect(jsonPath("$.passengers[0].seat")
                        .isString());
    }

    @Test
    void createReservation_updatesAvailableSeats()
            throws Exception {

        mockMvc.perform(
                post("/api/flights/FL123/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_RESERVATION)
        )
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/flights/FL123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableSeats").value(3));
    }

    @Test
    void createReservation_returns404ForUnknownFlight()
            throws Exception {

        mockMvc.perform(
                post("/api/flights/FL999/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_RESERVATION)
        )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code")
                        .value("FLIGHT_NOT_FOUND"));
    }

    @Test
    void createReservation_returns409ForSoldOutFlight()
            throws Exception {

        mockMvc.perform(
                post("/api/flights/FL567/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_RESERVATION)
        )
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code")
                        .value("INSUFFICIENT_SEATS"));
    }

    @Test
    void createReservation_returns400ForMissingPassengers()
            throws Exception {

        mockMvc.perform(
                post("/api/flights/FL123/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}")
        )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }

    @Test
    void createReservation_returns400ForMalformedJson()
            throws Exception {

        mockMvc.perform(
                post("/api/flights/FL123/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json")
        )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }

    @Test
    void createReservation_returns422ForEmptyPassengers()
            throws Exception {

        mockMvc.perform(
                post("/api/flights/FL123/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "passengers": []
                                }
                                """)
        )
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.code")
                        .value("INVALID_REQUEST"));
    }

    @Test
    void createReservation_returns400ForMissingName()
            throws Exception {

        mockMvc.perform(
                post("/api/flights/FL123/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "passengers": [
                                        {"firstName": "Jane"}
                                    ]
                                }
                                """)
        )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"));
    }

    @Test
    void createReservation_returns422ForBlankName()
            throws Exception {

        mockMvc.perform(
                post("/api/flights/FL123/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "passengers": [
                                        {
                                            "firstName": "",
                                            "lastName": "Doe"
                                        }
                                    ]
                                }
                                """)
        )
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.code")
                        .value("INVALID_REQUEST"));
    }

    @Test
    void searchFlights_returns422ForInvalidAirportCode() throws Exception {
        mockMvc.perform(get("/api/flights")
                        .param("origin", "MUNICH")
                        .param("destination", "LIS")
                        .param("departureDate", "2026-12-20")
                        .param("numPassengers", "1"))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void createReservation_invalidRequestDoesNotTakeSeats() throws Exception {
        mockMvc.perform(post("/api/flights/FL123/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"passengers": [
                                    {"firstName": "Jane", "lastName": "Doe"},
                                    {"firstName": "", "lastName": "Smith"}
                                ]}
                                """))
                .andExpect(status().is(422));

        mockMvc.perform(get("/api/flights/FL123"))
                .andExpect(jsonPath("$.availableSeats").value(5));
    }

}