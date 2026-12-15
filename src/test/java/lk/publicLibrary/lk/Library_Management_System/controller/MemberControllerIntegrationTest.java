package lk.publicLibrary.lk.Library_Management_System.controller;

import lk.publicLibrary.lk.Library_Management_System.repo.MemberRepo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;


@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class MemberControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MemberRepo memberRepo;

    @Test
    void saveMemberSuccessfully() throws Exception {
        // stage 1 arrange test data
        String memberJson = """
        {
            "name": "John Silva",
            "email": "john@gmail.com",
            "phoneNumber": "0771234567",
            "address": "Colombo",
            "active": true,
            "membershipDate": "2026-12-14"
        }
        """;

        mockMvc.perform((org.springframework.test.web.servlet.RequestBuilder) post("/api/v1/member")
                .contentType(MediaType.APPLICATION_JSON)
                .content(memberJson))
                .andExpect(status().isCreated())
        // ASSERT: Verify response data

                .andExpect(jsonPath("$.name").value("John Silva"))
                .andExpect(jsonPath("$.email").value("john@gmail.com"))
                .andExpect(jsonPath("$.phoneNumber").value("0771234567"))
                .andExpect(jsonPath("$.active").value(true));

        assertTrue(memberRepo.findAll().stream()
                .anyMatch(member -> member.getEmail().equals("john@gmail.com")));

    }
}
