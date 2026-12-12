package lk.publicLibrary.lk.Library_Management_System.service.impl;

import lk.publicLibrary.lk.Library_Management_System.dto.BookDto;
import lk.publicLibrary.lk.Library_Management_System.entity.Book;
import lk.publicLibrary.lk.Library_Management_System.exceptions.ResourceNotFoundException;
import lk.publicLibrary.lk.Library_Management_System.repo.BookRepo;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock
    private BookRepo bookRepo;

    @InjectMocks
    private BookServiceImpl bookService;


    @Test
    void saveBook_shouldSaveBookSuccessfully() {

        // STEP 1: Arrange - Create BookDto
        BookDto bookDto = new BookDto(
                null,
                "Clean Code",
                "9780132350884",
                "Robert C. Martin",
                5,
                5,
                "A handbook of agile software craftsmanship",
                "Prentice Hall",
                2008
        );

        // STEP 2: Configure Mockito
        when(bookRepo.save(any(Book.class)))
                .thenAnswer(invocation -> {
                    Book savedBook = invocation.getArgument(0);
                    savedBook.setId(101);
                    return savedBook;
                });

        // STEP 3: Act - Call the actual service method
        BookDto result = bookService.saveBook(bookDto);

        // STEP 4: Assert - Check the returned DTO
        assertNotNull(result);
        assertEquals(101, result.getId());
        assertEquals("Clean Code", result.getTitle());
        assertEquals("9780132350884", result.getIsbn());
        assertEquals("Robert C. Martin", result.getAuthor());
        assertEquals(5, result.getQuantity());
        assertEquals(5, result.getAvailableCopies());
        assertEquals("A handbook of agile software craftsmanship", result.getDescription());
        assertEquals("Prentice Hall", result.getPublisher());
        assertEquals(2008, result.getPublishedYear());

        // STEP 5: Verify repository interaction
        verify(bookRepo).save(any(Book.class));
    }

    @Test
    void getAllBooks_shouldReturnAllBooksSuccessfully() {

        // STEP 1: Arrange - Create first Book entity
        Book book1 = new Book();
        book1.setId(101);
        book1.setTitle("Clean Code");
        book1.setIsbn("9780132350884");
        book1.setAuthor("Robert C. Martin");
        book1.setQuantity(5);
        book1.setAvailableCopies(5);
        book1.setDescription("A handbook of agile software craftsmanship");
        book1.setPublisher("Prentice Hall");
        book1.setPublishedYear(2008);

        // STEP 2: Arrange - Create second Book entity
        Book book2 = new Book();
        book2.setId(102);
        book2.setTitle("Effective Java");
        book2.setIsbn("9780134685991");
        book2.setAuthor("Joshua Bloch");
        book2.setQuantity(3);
        book2.setAvailableCopies(2);
        book2.setDescription("Best practices for Java programming");
        book2.setPublisher("Addison-Wesley");
        book2.setPublishedYear(2017);

        // STEP 3: Configure mocked repository
        when(bookRepo.findAll()).thenReturn(List.of(book1, book2));

        // STEP 4: Act - Call the actual service method
        List<BookDto> result = bookService.getAllBooks();

        // STEP 5: Assert - Check returned list
        assertNotNull(result);
        assertEquals(2, result.size());

        // Check first book
        assertEquals(101, result.get(0).getId());
        assertEquals("Clean Code", result.get(0).getTitle());
        assertEquals("Robert C. Martin", result.get(0).getAuthor());

        // Check second book
        assertEquals(102, result.get(1).getId());
        assertEquals("Effective Java", result.get(1).getTitle());
        assertEquals("Joshua Bloch", result.get(1).getAuthor());

        // STEP 6: Verify repository interaction
        verify(bookRepo).findAll();
    }

    @Test
    void getAllBooks_shouldReturnEmptyList_whenNoBooksExist() {

        // STEP 1: Arrange
        when(bookRepo.findAll()).thenReturn(List.of());

        // STEP 2: Act
        List<BookDto> result = bookService.getAllBooks();

        // STEP 3: Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // STEP 4: Verify
        verify(bookRepo).findAll();
    }

    @Test
    void getBookById_shouldReturnBook_whenBookExists() {

        // STEP 1: Arrange - Create a Book entity
        Book book = new Book();
        book.setId(101);
        book.setTitle("Clean Code");
        book.setIsbn("9780132350884");
        book.setAuthor("Robert C. Martin");
        book.setQuantity(5);
        book.setAvailableCopies(5);
        book.setDescription("A handbook of agile software craftsmanship");
        book.setPublisher("Prentice Hall");
        book.setPublishedYear(2008);

        // STEP 2: Configure Mockito
        when(bookRepo.findById(101))
                .thenReturn(Optional.of(book));

        // STEP 3: Act - Call the actual service method
        BookDto result = bookService.getBookById(101);

        // STEP 4: Assert - Check the returned DTO
        assertNotNull(result);
        assertEquals(101, result.getId());
        assertEquals("Clean Code", result.getTitle());
        assertEquals("9780132350884", result.getIsbn());
        assertEquals("Robert C. Martin", result.getAuthor());
        assertEquals(5, result.getQuantity());
        assertEquals(5, result.getAvailableCopies());
        assertEquals("A handbook of agile software craftsmanship", result.getDescription());
        assertEquals("Prentice Hall", result.getPublisher());
        assertEquals(2008, result.getPublishedYear());

        // STEP 5: Verify repository interaction
        verify(bookRepo).findById(101);
    }

    @Test
    void getBookById_shouldThrowException_whenBookDoesNotExist() {

        // STEP 1: Arrange - Configure mocked repository
        when(bookRepo.findById(999))
                .thenReturn(Optional.empty());

        // STEP 2: Act and Assert - Check expected exception
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> bookService.getBookById(999)
        );

        // STEP 3: Assert - Check exception message
        assertEquals("Book not found with ID: 999", exception.getMessage());

        // STEP 4: Verify repository interaction
        verify(bookRepo).findById(999);


    }


    @Test
    void updateBook_shouldUpdateBookSuccessfully() {

        // STEP 1: Arrange - Create an existing Book entity
        Book existingBook = new Book();
        existingBook.setId(101);
        existingBook.setTitle("Clean Code");
        existingBook.setIsbn("9780132350884");
        existingBook.setAuthor("Robert C. Martin");
        existingBook.setQuantity(5);
        existingBook.setAvailableCopies(5);
        existingBook.setDescription("Old description");
        existingBook.setPublisher("Prentice Hall");
        existingBook.setPublishedYear(2008);

        // STEP 2: Arrange - Create a DTO with updated details
        BookDto updatedBookDto = new BookDto(
                101,
                "Clean Code - Updated Edition",
                "9780132350884",
                "Robert C. Martin",
                10,
                8,
                "Updated description",
                "Pearson",
                2025
        );

        // STEP 3: Configure mocked repository methods
        when(bookRepo.findById(101))
                .thenReturn(Optional.of(existingBook));

        when(bookRepo.save(any(Book.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // STEP 4: Act - Call the actual service method
        BookDto result = bookService.updateBook(updatedBookDto);

        // STEP 5: Assert - Check returned DTO
        assertNotNull(result);
        assertEquals(101, result.getId());
        assertEquals("Clean Code - Updated Edition", result.getTitle());
        assertEquals("9780132350884", result.getIsbn());
        assertEquals("Robert C. Martin", result.getAuthor());
        assertEquals(10, result.getQuantity());
        assertEquals(8, result.getAvailableCopies());
        assertEquals("Updated description", result.getDescription());
        assertEquals("Pearson", result.getPublisher());
        assertEquals(2025, result.getPublishedYear());

        // STEP 6: Verify repository interactions
        verify(bookRepo).findById(101);
        verify(bookRepo).save(existingBook);
    }

    @Test
    void updateBook_shouldThrowException_whenBookDoesNotExist() {

        // STEP 1: Arrange - Create DTO with invalid book ID
        BookDto updatedBookDto = new BookDto(
                999,
                "Clean Code",
                "9780132350884",
                "Robert C. Martin",
                10,
                8,
                "Updated description",
                "Pearson",
                2025
        );

        // STEP 2: Configure repository to return empty Optional
        when(bookRepo.findById(999))
                .thenReturn(Optional.empty());

        // STEP 3: Act and Assert - Check expected exception
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> bookService.updateBook(updatedBookDto)
        );

        // STEP 4: Assert exception message
        assertEquals("Book not found with ID: 999", exception.getMessage());

        // STEP 5: Verify repository interaction
        verify(bookRepo).findById(999);

        // STEP 6: Verify save was never called
        verify(bookRepo, never()).save(any(Book.class));
    }

    @Test
    void deleteBook_shouldDeleteBookSuccessfully() {

        // STEP 1: Arrange - Create an existing Book entity
        Book existingBook = new Book();
        existingBook.setId(101);
        existingBook.setTitle("Clean Code");
        existingBook.setIsbn("9780132350884");
        existingBook.setAuthor("Robert C. Martin");
        existingBook.setQuantity(5);
        existingBook.setAvailableCopies(5);
        existingBook.setDescription("A handbook of agile software craftsmanship");
        existingBook.setPublisher("Prentice Hall");
        existingBook.setPublishedYear(2008);

        // STEP 2: Configure mocked repository
        when(bookRepo.findById(101))
                .thenReturn(Optional.of(existingBook));

        // STEP 3: Act - Call the actual service method
        BookDto result = bookService.deleteBook(101);

        // STEP 4: Assert - Check returned DTO
        assertNotNull(result);
        assertEquals(101, result.getId());
        assertEquals("Clean Code", result.getTitle());
        assertEquals("9780132350884", result.getIsbn());
        assertEquals("Robert C. Martin", result.getAuthor());
        assertEquals(5, result.getQuantity());
        assertEquals(5, result.getAvailableCopies());
        assertEquals("A handbook of agile software craftsmanship", result.getDescription());
        assertEquals("Prentice Hall", result.getPublisher());
        assertEquals(2008, result.getPublishedYear());

        // STEP 5: Verify repository interactions
        verify(bookRepo).findById(101);
        verify(bookRepo).delete(existingBook);
    }

    @Test
    void deleteBook_shouldThrowException_whenBookDoesNotExist() {

        // STEP 1: Arrange - Configure repository to return empty Optional
        when(bookRepo.findById(999))
                .thenReturn(Optional.empty());

        // STEP 2: Act and Assert - Check expected exception
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> bookService.deleteBook(999)
        );

        // STEP 3: Assert exception message
        assertEquals("Book not found with ID: 999", exception.getMessage());

        // STEP 4: Verify repository interaction
        verify(bookRepo).findById(999);

        // STEP 5: Verify delete was never called
        verify(bookRepo, never()).delete(any(Book.class));
    }


}
