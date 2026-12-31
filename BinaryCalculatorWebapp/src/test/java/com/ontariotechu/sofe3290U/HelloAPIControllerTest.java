package com.ontariotechu.sofe3290U;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HelloAPIController.class)
public class HelloAPIControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    public void helloAPINoParameter() throws Exception {
        this.mvc.perform(get("/helloAPI"))
            .andExpect(status().isOk())
            .andExpect(content().string("Hello World!"));
    }

    @Test
    public void helloAPIWithName() throws Exception {
        this.mvc.perform(get("/helloAPI").param("name", "John"))
            .andExpect(status().isOk())
            .andExpect(content().string("Hello John!"));
    }

    @Test
    public void emailAPINoParameters() throws Exception {
        this.mvc.perform(get("/emailAPI"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("John Doe"))
            .andExpect(jsonPath("$.suggestedEmail").value("John.Doe@OntarioTechU.net"));
    }

    @Test
    public void emailAPIWithFirstName() throws Exception {
        this.mvc.perform(get("/emailAPI").param("fname", "Jack"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Jack Doe"))
            .andExpect(jsonPath("$.suggestedEmail").value("Jack.Doe@OntarioTechU.net"));
    }

    @Test
    public void emailAPIWithLastName() throws Exception {
        this.mvc.perform(get("/emailAPI").param("lname", "Sparrow"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("John Sparrow"))
            .andExpect(jsonPath("$.suggestedEmail").value("John.Sparrow@OntarioTechU.net"));
    }

    @Test
    public void emailAPIWithFullName() throws Exception {
        this.mvc.perform(get("/emailAPI").param("fname", "Jack").param("lname", "Sparrow"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Jack Sparrow"))
            .andExpect(jsonPath("$.suggestedEmail").value("Jack.Sparrow@OntarioTechU.net"));
    }
}
