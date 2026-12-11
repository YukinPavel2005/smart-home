package com.smarthome.api;

import jakarta.servlet.http.Cookie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// общий код для тестов API: поднимаем приложение на H2 и входим нужным пользователем
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class ApiTestBase {

    @Autowired
    protected MockMvc mvc;

    protected MvcResult login(String username, String password) throws Exception {
        return mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
    }

    // cookie с access-токеном после входа
    protected Cookie loginAs(String username, String password) throws Exception {
        return login(username, password).getResponse().getCookie("access_token");
    }

    protected Cookie admin() throws Exception {
        return loginAs("admin", "admin123");
    }

    protected Cookie manager() throws Exception {
        return loginAs("manager", "manager123");
    }

    protected Cookie user() throws Exception {
        return loginAs("user", "user1234");
    }
}
