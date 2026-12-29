package com.leavemanagement;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class LeaveApiTest {
    @Autowired MockMvc mvc;
    @Autowired EmployeeRepository employees;

    @Test
    void submitsListsAndValidates() throws Exception {
        Long id = employees.save(new Employee("Asha", "asha@example.com", "IT")).getId();
        String url = "/api/employees/" + id + "/leave-requests";
        LocalDate day = LocalDate.now().plusDays(5);

        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body(day, day)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("PENDING"));
        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body(day, day)))
                .andExpect(status().isConflict());
        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body(day.plusDays(9), day.plusDays(8))))
                .andExpect(status().isBadRequest());
        mvc.perform(get(url)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/employees/999/leave-requests")).andExpect(status().isNotFound());
    }

    private String body(LocalDate start, LocalDate end) {
        return """
            {"type":"CASUAL","startDate":"%s","endDate":"%s","reason":"Family function"}
            """.formatted(start, end);
    }
}
