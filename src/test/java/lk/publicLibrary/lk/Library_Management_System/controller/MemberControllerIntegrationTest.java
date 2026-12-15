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
import lk.publicLibrary.lk.Library_Management_System.entity.Member;
import java.time.LocalDate;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.hamcrest.Matchers.containsInAnyOrder;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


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


    @Test
    void deleteMemberSuccessfully() throws Exception {
        Member member = new Member(
                null,
                "John Silva",
                "john@gmail.com",
                "0771234567",
                "Colombo",
                true,
                LocalDate.of(2026, 12, 14)
        );

        Member savedMember = memberRepo.save(member);

        mockMvc.perform(delete("/api/v1/member/" + savedMember.getId()))
                .andExpect(status().isOk())
         .andExpect(jsonPath("$.id").value(savedMember.getId()))
                .andExpect(jsonPath("$.name").value("John Silva"))
                .andExpect(jsonPath("$.email").value("john@gmail.com"))
                .andExpect(jsonPath("$.phoneNumber").value("0771234567"));

        assertFalse(memberRepo.findById(savedMember.getId()).isPresent());

    }

    @Test
    void getAllMembersSuccessfully() throws Exception {


        // ARRANGE: Create two members

        Member member1 = new Member(
                null,
                "John Silva",
                "john@gmail.com",
                "0771234567",
                "Colombo",
                true,
                LocalDate.of(2026, 12, 14)
        );

        Member member2 = new Member(
                null,
                "David Perera",
                "david@gmail.com",
                "0711234567",
                "Kalutara",
                true,
                LocalDate.of(2026, 12, 15)
        );

        // Save members into the database

        memberRepo.save(member1);
        memberRepo.save(member2);

        mockMvc.perform(get("/api/v1/member"))

                // ASSERT: Verify HTTP response

                .andExpect(status().isOk())

                // Verify the number of returned members

                .andExpect(jsonPath("$.length()").value(2))

                // Verify member names regardless of response order

                .andExpect(jsonPath("$[*].name",
                        containsInAnyOrder("John Silva", "David Perera")))

                // Verify member emails regardless of response order

                .andExpect(jsonPath("$[*].email",
                        containsInAnyOrder("john@gmail.com", "david@gmail.com")));

    }


    @Test
    void getMemberByIdSuccessfully() throws Exception {

        // ARRANGE: Create a member

        Member member = new Member(
                null,
                "John Silva",
                "john@gmail.com",
                "0771234567",
                "Colombo",
                true,
                LocalDate.of(2026, 12, 14)
        );

        // Save member into the database

        Member savedMember = memberRepo.save(member);

        // ACT: Send GET request using the saved member ID

        mockMvc.perform(get("/api/v1/member/" + savedMember.getId()))

                // ASSERT: Verify HTTP response

                .andExpect(status().isOk())

                // Verify returned member details

                .andExpect(jsonPath("$.id").value(savedMember.getId()))
                .andExpect(jsonPath("$.name").value("John Silva"))
                .andExpect(jsonPath("$.email").value("john@gmail.com"))
                .andExpect(jsonPath("$.phoneNumber").value("0771234567"))
                .andExpect(jsonPath("$.address").value("Colombo"))
                .andExpect(jsonPath("$.active").value(true));
    }


}
