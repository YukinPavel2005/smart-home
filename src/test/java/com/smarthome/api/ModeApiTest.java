package com.smarthome.api;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ModeApiTest extends ApiTestBase {

    @Test
    void updateSettings() throws Exception {
        mvc.perform(put("/api/mode/1/settings").cookie(manager())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[{\"deviceType\":\"LIGHT\",\"value\":70},{\"deviceType\":\"SPEAKERS\",\"value\":0}]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.settings.length()").value(2));
    }

    @Test
    void duplicateTypeAndValueOver100() throws Exception {
        mvc.perform(put("/api/mode/1/settings").cookie(manager())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[{\"deviceType\":\"LIGHT\",\"value\":150},{\"deviceType\":\"LIGHT\",\"value\":10}]"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.settings").exists());
    }

    @Test
    void importYaml() throws Exception {
        String yaml = """
                modes:
                  - type: study
                    settings:
                      light: 90
                      speakers: 0
                """;
        MockMultipartFile file = new MockMultipartFile("file", "modes.yaml", "application/x-yaml", yaml.getBytes());
        mvc.perform(multipart("/api/mode/import").file(file).cookie(manager()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.updated").value(1));
    }

    @Test
    void brokenYaml() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "modes.yaml", "application/x-yaml",
                "modes:\n  - type: party\n".getBytes());
        mvc.perform(multipart("/api/mode/import").file(file).cookie(manager()))
                .andExpect(status().isBadRequest());
    }
}
