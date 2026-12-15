
package lk.publicLibrary.lk.Library_Management_System.controller;

import lk.publicLibrary.lk.Library_Management_System.repo.BookRepo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import lk.publicLibrary.lk.Library_Management_System.entity.Book;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.junit.jupiter.api.Assertions.assertFalse;
import lk.publicLibrary.lk.Library_Management_System.entity.Member;

import java.time.LocalDate;



@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class BookControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookRepo bookRepo;

    @Test
    void saveBookSuccessfully() throws Exception {

        String bookJson = """
                {
                    "title": "Clean Code",
                    "isbn": "9780132350884",
                    "author": "Robert C. Martin",
                    "quantity": 5,
                    "availableCopies": 5,
                    "description": "A book about clean coding practices",
                    "publisher": "Prentice Hall",
                    "publishedYear": 2008
                }
                """;

        mockMvc.perform(post("/api/v1/book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Clean Code"))
                .andExpect(jsonPath("$.isbn").value("9780132350884"));

        assertTrue(bookRepo.findAll().stream()
                .anyMatch(book -> book.getIsbn().equals("9780132350884")));
    }


    @Test
    void getAllBooksSuccessfully() throws Exception {

        // ARRANGE: Prepare two books in the database

        Book book1 = new Book(
                null,
                "Clean Code",
                "9780132350884",
                "Robert C. Martin",
                5,
                5,
                "A book about clean coding practices",
                "Prentice Hall",
                2008
        );

        Book book2 = new Book(
                null,
                "Effective Java",
                "9780134685991",
                "Joshua Bloch",
                3,
                3,
                "A book about Java programming",
                "Addison-Wesley",
                2018
        );

        bookRepo.save(book1);
        bookRepo.save(book2);

        // ACT: Send GET request

        mockMvc.perform(get("/api/v1/book"))

                // ASSERT: Verify HTTP status

                .andExpect(status().isOk())

                // ASSERT: Verify response contains two books

                .andExpect(jsonPath("$.length()").value(2))

                // ASSERT: Verify book information

                .andExpect(jsonPath("$[0].title").value("Clean Code"))
                .andExpect(jsonPath("$[1].title").value("Effective Java"));
    }

    @Test
    void getBookByIdSuccessfully() throws Exception {

        // ARRANGE: Create and save a book in the database

        Book book = new Book(
                null,
                "Clean Code",
                "9780132350884",
                "Robert C. Martin",
                5,
                5,
                "A book about clean coding practices",
                "Prentice Hall",
                2008
        );

        Book savedBook = bookRepo.save(book);

        // ACT: Send GET request using the saved book ID

        mockMvc.perform(get("/api/v1/book/get_Book_By_Id/" + savedBook.getId()))

                // ASSERT: Verify HTTP status

                .andExpect(status().isOk())

                // ASSERT: Verify returned book information

                .andExpect(jsonPath("$.id").value(savedBook.getId()))
                .andExpect(jsonPath("$.title").value("Clean Code"))
                .andExpect(jsonPath("$.isbn").value("9780132350884"))
                .andExpect(jsonPath("$.author").value("Robert C. Martin"));
    }


    @Test
    void updateBookSuccessfully() throws Exception {

        // ARRANGE: Create and save an existing book

        Book book = new Book(
                null,
                "Clean Code",
                "9780132350884",
                "Robert C. Martin",
                5,
                5,
                "A book about clean coding practices",
                "Prentice Hall",
                2008
        );

        Book savedBook = bookRepo.save(book);

        // Prepare updated book information as JSON

        String updatedBookJson = """
                {
                    "title": "Clean Code Updated",
                    "isbn": "9780132350884",
                    "author": "Robert C. Martin",
                    "quantity": 7,
                    "availableCopies": 7,
                    "description": "Updated description",
                    "publisher": "Prentice Hall",
                    "publishedYear": 2008
                }
                """;

        // ACT: Send PUT request to update the existing book

        mockMvc.perform(put("/api/v1/book/" + savedBook.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedBookJson))

                // ASSERT: Verify HTTP status

                .andExpect(status().isOk())

                // ASSERT: Verify updated response information

                .andExpect(jsonPath("$.id").value(savedBook.getId()))
                .andExpect(jsonPath("$.title").value("Clean Code Updated"))
                .andExpect(jsonPath("$.quantity").value(7))
                .andExpect(jsonPath("$.availableCopies").value(7));

        // VERIFY: Check whether the updated information is stored in the database

        Book updatedBook = bookRepo.findById(savedBook.getId()).orElseThrow();

        assertEquals("Clean Code Updated", updatedBook.getTitle());
        assertEquals(7, updatedBook.getQuantity());
        assertEquals(7, updatedBook.getAvailableCopies());
    }


    @Test
    void deleteBookSuccessfully() throws Exception {

        // ARRANGE: Create and save a book in the database

        Book book = new Book(
                null,
                "Clean Code",
                "9780132350884",
                "Robert C. Martin",
                5,
                5,
                "A book about clean coding practices",
                "Prentice Hall",
                2008
        );

        Book savedBook = bookRepo.save(book);

        // ACT: Send DELETE request using the saved book ID

        mockMvc.perform(delete("/api/v1/book/" + savedBook.getId()))

                // ASSERT: Verify HTTP status

                .andExpect(status().isOk())

                // ASSERT: Verify deleted book information in response

                .andExpect(jsonPath("$.id").value(savedBook.getId()))
                .andExpect(jsonPath("$.title").value("Clean Code"))
                .andExpect(jsonPath("$.isbn").value("9780132350884"));

        // VERIFY: Confirm that the book no longer exists in the database

        assertFalse(bookRepo.findById(savedBook.getId()).isPresent());
    }

}