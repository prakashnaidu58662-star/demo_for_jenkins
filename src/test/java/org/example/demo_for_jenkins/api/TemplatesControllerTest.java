package org.example.demo_for_jenkins.api;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TemplatesControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new TemplatesController()).build();
    }

    @Test
    void testListTemplates() throws Exception {
        mockMvc.perform(get("/templates"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", Matchers.hasSize(8)))
                .andExpect(jsonPath("$[0].fileName", Matchers.notNullValue()))
                .andExpect(jsonPath("$[0].downloadUrl", Matchers.notNullValue()));
    }

    @Test
    void testDownloadAllAsZip() throws Exception {
        mockMvc.perform(get("/templates/zip"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_OCTET_STREAM))
                .andExpect(header().string("Content-Disposition", Matchers.containsString("templates.zip")));
    }

    @Test
    void testGetSingleTemplateFile() throws Exception {
        mockMvc.perform(get("/templates/Investment+Outturn+Template.docx"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_OCTET_STREAM))
                .andExpect(header().string("Content-Disposition", Matchers.containsString("Investment+Outturn+Template.docx")));
    }
}
