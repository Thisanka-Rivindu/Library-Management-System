package lk.publicLibrary.lk.Library_Management_System.controller;
import lk.publicLibrary.lk.Library_Management_System.entity.Book;
import lk.publicLibrary.lk.Library_Management_System.entity.Member;
import lk.publicLibrary.lk.Library_Management_System.repo.BookRepo;
import lk.publicLibrary.lk.Library_Management_System.repo.MemberRepo;
import lk.publicLibrary.lk.Library_Management_System.repo.BorrowingRepo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.hamcrest.Matchers.nullValue;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import lk.publicLibrary.lk.Library_Management_System.entity.Borrowing;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
@Transactional

public class BorrowingControllerIntegration {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MemberRepo memberRepo;

    @Autowired
    private BookRepo bookRepo;

    @Autowired
    private BorrowingRepo borrowingRepo;

    @Test
    void saveBorrowingSuccessfully() throws Exception {

        // STEP 1: Arrange - Create an active member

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


        // STEP 2: Arrange - Create a book

        Book book = new Book(
                null,
                "Spring Boot Fundamentals",
                "ISBN123456",
                "John Smith",
                5,
                5,
                "Spring Boot learning guide",
                "ABC Publishers",
                2025
        );

        Book savedBook = bookRepo.save(book);


        // STEP 3: Prepare the borrowing request

        String borrowingJson = """
            {
                "memberId": %d,
                "bookId": %d,
                "borrowDate": "2026-12-15",
                "dueDate": "2026-12-29",
                "returnDate": null
            }
            """.formatted(savedMember.getId(), savedBook.getId());


        // STEP 4: Act - Send POST request

        mockMvc.perform(post("/api/v1/borrowings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(borrowingJson))

                // STEP 5: Assert - Verify HTTP response

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.memberId").value(savedMember.getId()))
                .andExpect(jsonPath("$.bookId").value(savedBook.getId()))
                .andExpect(jsonPath("$.borrowDate").value("2026-12-15"))
                .andExpect(jsonPath("$.dueDate").value("2026-12-29"))
                .andExpect(jsonPath("$.returnDate").value(nullValue()));


        // STEP 6: Verify - Check database changes

        assertEquals(1, borrowingRepo.count());

        Book updatedBook = bookRepo.findById(savedBook.getId())
                .orElseThrow();

        assertEquals(4, updatedBook.getAvailableCopies());
    }

    @Test
    void returnBookSuccessfully() throws Exception {

        // STEP 1: ARRANGE

        // Create and save a member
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


        // Create and save a book
        // Initially, only 4 copies are available because one copy is borrowed.
        Book book = new Book(
                null,
                "Spring Boot Fundamentals",
                "ISBN123456",
                "John Smith",
                5,
                4,
                "Spring Boot learning guide",
                "ABC Publishers",
                2025
        );

        Book savedBook = bookRepo.save(book);


        // Create and save a borrowing record
        Borrowing borrowing = new Borrowing(
                null,
                savedMember,
                savedBook,
                LocalDate.of(2026, 12, 15),
                LocalDate.of(2026, 12, 29),
                null
        );

        Borrowing savedBorrowing = borrowingRepo.save(borrowing);


        // STEP 2: ACT

        mockMvc.perform(put("/api/v1/borrowings/{borrowingId}/return",
                        savedBorrowing.getId()))


                // STEP 3: VERIFY HTTP RESPONSE

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedBorrowing.getId()))
                .andExpect(jsonPath("$.memberId").value(savedMember.getId()))
                .andExpect(jsonPath("$.bookId").value(savedBook.getId()))
                .andExpect(jsonPath("$.borrowDate").value("2026-12-15"))
                .andExpect(jsonPath("$.dueDate").value("2026-12-29"))
                .andExpect(jsonPath("$.returnDate").isNotEmpty());


        // STEP 4: VERIFY DATABASE CHANGES

        // Check whether the returnDate has been updated
        Borrowing updatedBorrowing = borrowingRepo.findById(savedBorrowing.getId())
                .orElseThrow();

        assertNotNull(updatedBorrowing.getReturnDate());


        // Check whether availableCopies has increased from 4 to 5
        Book updatedBook = bookRepo.findById(savedBook.getId())
                .orElseThrow();

        assertEquals(5, updatedBook.getAvailableCopies());
    }

    @Test
    void getAllBorrowingsSuccessfully() throws Exception {

        // STEP 1: ARRANGE

        // Create first member
        Member member1 = new Member(
                null,
                "John Silva",
                "john@gmail.com",
                "0771234567",
                "Colombo",
                true,
                LocalDate.of(2026, 12, 14)
        );

        Member savedMember1 = memberRepo.save(member1);


        // Create second member
        Member member2 = new Member(
                null,
                "David Perera",
                "david@gmail.com",
                "0711234567",
                "Kalutara",
                true,
                LocalDate.of(2026, 12, 14)
        );

        Member savedMember2 = memberRepo.save(member2);


        // Create first book
        Book book1 = new Book(
                null,
                "Spring Boot Fundamentals",
                "ISBN123456",
                "John Smith",
                5,
                5,
                "Spring Boot learning guide",
                "ABC Publishers",
                2025
        );

        Book savedBook1 = bookRepo.save(book1);


        // Create second book
        Book book2 = new Book(
                null,
                "Java Programming",
                "ISBN789012",
                "James Gosling",
                10,
                10,
                "Java programming guide",
                "XYZ Publishers",
                2024
        );

        Book savedBook2 = bookRepo.save(book2);


        // Create first borrowing record
        Borrowing borrowing1 = new Borrowing(
                null,
                savedMember1,
                savedBook1,
                LocalDate.of(2026, 12, 15),
                LocalDate.of(2026, 12, 29),
                null
        );

        borrowingRepo.save(borrowing1);


        // Create second borrowing record
        Borrowing borrowing2 = new Borrowing(
                null,
                savedMember2,
                savedBook2,
                LocalDate.of(2026, 12, 15),
                LocalDate.of(2026, 12, 29),
                null
        );

        borrowingRepo.save(borrowing2);


        // STEP 2: ACT

        mockMvc.perform(get("/api/v1/borrowings"))


                // STEP 3: ASSERT HTTP RESPONSE

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].memberId").value(savedMember1.getId()))
                .andExpect(jsonPath("$[0].bookId").value(savedBook1.getId()))
                .andExpect(jsonPath("$[1].memberId").value(savedMember2.getId()))
                .andExpect(jsonPath("$[1].bookId").value(savedBook2.getId()));


        // STEP 4: VERIFY DATABASE

        assertEquals(2, borrowingRepo.count());
    }

    @Test
    void getBorrowingByIdSuccessfully() throws Exception {

        // STEP 1: ARRANGE

        // Create and save a member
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


        // Create and save a book
        Book book = new Book(
                null,
                "Spring Boot Fundamentals",
                "ISBN123456",
                "John Smith",
                5,
                4,
                "Spring Boot learning guide",
                "ABC Publishers",
                2025
        );

        Book savedBook = bookRepo.save(book);


        // Create and save a borrowing record
        Borrowing borrowing = new Borrowing(
                null,
                savedMember,
                savedBook,
                LocalDate.of(2026, 12, 15),
                LocalDate.of(2026, 12, 29),
                null
        );

        Borrowing savedBorrowing = borrowingRepo.save(borrowing);


        // STEP 2: ACT

        mockMvc.perform(get("/api/v1/borrowings/{borrowingId}",
                        savedBorrowing.getId()))


                // STEP 3: ASSERT HTTP RESPONSE

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedBorrowing.getId()))
                .andExpect(jsonPath("$.memberId").value(savedMember.getId()))
                .andExpect(jsonPath("$.bookId").value(savedBook.getId()))
                .andExpect(jsonPath("$.borrowDate").value("2026-12-15"))
                .andExpect(jsonPath("$.dueDate").value("2026-12-29"))
                .andExpect(jsonPath("$.returnDate").value(nullValue()));


        // STEP 4: VERIFY DATABASE

        Borrowing existingBorrowing = borrowingRepo.findById(savedBorrowing.getId())
                .orElseThrow();

        assertEquals(savedBorrowing.getId(), existingBorrowing.getId());

        assertEquals(savedMember.getId(), existingBorrowing.getMember().getId());

        assertEquals(savedBook.getId(), existingBorrowing.getBook().getId());
    }


}
