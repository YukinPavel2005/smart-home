package com.smarthome.api;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class RoomApiTest extends ApiTestBase {

    @Test
    void statusShowsDevicesOfRoom() throws Exception {
        mvc.perform(get("/api/room/status").param("roomId", "1").cookie(user()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location").value("Кухня-гостиная"))
                .andExpect(jsonPath("$.devices.length()").value(6));
    }

    @Test
    void unknownRoomIs404() throws Exception {
        mvc.perform(get("/api/room/999").cookie(user()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Не найдено: комната с id=999"));
    }

    @Test
    void createUpdateDeleteRoom() throws Exception {
        Cookie admin = admin();
        String created = mvc.perform(post("/api/room").cookie(admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"location\":\"Гараж\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.location").value("Гараж"))
                .andReturn().getResponse().getContentAsString();
        String id = created.replaceAll(".*\"id\":(\\d+).*", "$1");

        mvc.perform(put("/api/room/" + id).cookie(admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"location\":\"Гараж и мастерская\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.location").value("Гараж и мастерская"));

        mvc.perform(delete("/api/room/" + id).cookie(admin)).andExpect(status().isNoContent());
        mvc.perform(get("/api/room/" + id).cookie(admin)).andExpect(status().isNotFound());
    }

    @Test
    void emptyLocationIsValidationError() throws Exception {
        mvc.perform(post("/api/room").cookie(admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"location\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.location").value("Расположение комнаты обязательно"));
    }

    @Test
    void energyHasCost() throws Exception {
        mvc.perform(get("/api/room/1/energy").cookie(user()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(6.5))
                .andExpect(jsonPath("$.cost").isNumber());
    }
}
