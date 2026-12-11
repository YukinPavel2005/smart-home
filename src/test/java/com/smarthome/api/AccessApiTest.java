package com.smarthome.api;

import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// права ролей: USER только смотрит, MANAGER без пользователей, ADMIN всё
class AccessApiTest extends ApiTestBase {

    @Test
    void userCanReadRooms() throws Exception {
        mvc.perform(get("/api/room").cookie(user())).andExpect(status().isOk());
    }

    @Test
    void userCanNotDeleteRoom() throws Exception {
        mvc.perform(delete("/api/room/1").cookie(user()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Недостаточно прав"));
    }

    @Test
    void userCanNotDownloadReports() throws Exception {
        mvc.perform(get("/api/reports/devices").cookie(user())).andExpect(status().isForbidden());
    }

    @Test
    void managerCanDownloadReport() throws Exception {
        mvc.perform(get("/api/reports/rooms").param("format", "csv").cookie(manager()))
                .andExpect(status().isOk());
    }

    @Test
    void managerCanNotSeeUsers() throws Exception {
        mvc.perform(get("/api/users").cookie(manager())).andExpect(status().isForbidden());
    }

    @Test
    void adminCanNotDeleteHimself() throws Exception {
        mvc.perform(delete("/api/users/1").cookie(admin()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Нельзя удалить самого себя"));
    }
}
