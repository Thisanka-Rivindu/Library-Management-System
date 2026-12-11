
package lk.publicLibrary.lk.Library_Management_System.service.impl;

import lk.publicLibrary.lk.Library_Management_System.repo.BookRepo;
import lk.publicLibrary.lk.Library_Management_System.repo.BorrowingRepo;
import lk.publicLibrary.lk.Library_Management_System.repo.MemberRepo;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import lk.publicLibrary.lk.Library_Management_System.dto.BorrowingDto;
import lk.publicLibrary.lk.Library_Management_System.entity.Book;
import lk.publicLibrary.lk.Library_Management_System.entity.Borrowing;
import lk.publicLibrary.lk.Library_Management_System.entity.Member;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import lk.publicLibrary.lk.Library_Management_System.exceptions.ResourceNotFoundException;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)


class BorrowingServiceImplTest {

    @Mock
    private BorrowingRepo borrowingRepo;

    @Mock
    private MemberRepo memberRepo;

    @Mock
    private BookRepo bookRepo;

    @InjectMocks
    private BorrowingServiceImpl borrowingService;



    @Test
    void saveBorrowing_shouldCreateBorrowing_whenMemberIsActiveAndBookIsAvailable() {

        // STEP 1: Create a Member object
        Member member = new Member();
        member.setId(10);
        member.setActive(true);

        // STEP 2: Create a Book object
        Book book = new Book();
        book.setId(5);
        book.setAvailableCopies(4);

        // STEP 3: Create BorrowingDto
        BorrowingDto borrowingDto = new BorrowingDto(
                null,
                10,
                5,
                LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 24),
                null
        );

        // STEP 4: Configure mocked repository responses
        when(memberRepo.findById(10))
                .thenReturn(Optional.of(member));

        when(bookRepo.findById(5))
                .thenReturn(Optional.of(book));

        when(borrowingRepo.save(any(Borrowing.class)))
                .thenAnswer(invocation -> {
                    Borrowing saved = invocation.getArgument(0);
                    saved.setId(101);
                    return saved;
                });

        // STEP 5: Execute the actual service method
        BorrowingDto result =
                borrowingService.saveBorrowing(borrowingDto);

        // STEP 6: Verify the results
        assertNotNull(result);
        assertEquals(101, result.getId());
        assertEquals(10, result.getMemberId());
        assertEquals(5, result.getBookId());

        // Available copies should decrease from 4 to 3
        assertEquals(3, book.getAvailableCopies());

        // STEP 7: Verify repository interactions
        verify(bookRepo).save(book);
        verify(borrowingRepo).save(any(Borrowing.class));
    }

    @Test
    void saveBorrowing_shouldThrowException_whenMemberIsInactive() {

        // Arrange
        Member member = new Member();
        member.setId(10);
        member.setActive(false);

        BorrowingDto borrowingDto = new BorrowingDto(
                null,
                10,
                5,
                LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 24),
                null
        );

        when(memberRepo.findById(10))
                .thenReturn(Optional.of(member));

        // Act & Assert
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> borrowingService.saveBorrowing(borrowingDto)
        );

        // Verify
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(memberRepo).findById(10);

        // These repositories should not be called
        verifyNoInteractions(bookRepo, borrowingRepo);
    }

    @Test
    void saveBorrowing_shouldThrowException_whenMemberDoesNotExist() {

        // Arrange
        BorrowingDto borrowingDto = new BorrowingDto(
                null,
                999,  // Invalid member ID
                5,    // Book ID
                LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 24),
                null
        );

        when(memberRepo.findById(999))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                ResourceNotFoundException.class,
                () -> borrowingService.saveBorrowing(borrowingDto)
        );

        // Verify
        verify(memberRepo).findById(999);

        // These repositories should not be called
        verifyNoInteractions(bookRepo, borrowingRepo);
    }

    @Test
    void saveBorrowing_shouldThrowException_whenBookDoesNotExist() {

        // Arrange
        Member member = new Member();
        member.setId(10);
        member.setActive(true);

        BorrowingDto borrowingDto = new BorrowingDto(
                null,
                10,  // Valid member ID
                999, // Invalid book ID
                LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 24),
                null
        );

        when(memberRepo.findById(10))
                .thenReturn(Optional.of(member));

        when(bookRepo.findById(999))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                ResourceNotFoundException.class,
                () -> borrowingService.saveBorrowing(borrowingDto)
        );

        // Verify
        verify(memberRepo).findById(10);
        verify(bookRepo).findById(999);

        // Borrowing should not be saved
        verifyNoInteractions(borrowingRepo);
    }


    @Test
    void saveBorrowing_shouldThrowException_whenNoCopiesAvailable() {

        // Arrange
        Member member = new Member();
        member.setId(10);
        member.setActive(true);

        Book book = new Book();
        book.setId(5);
        book.setAvailableCopies(0);

        BorrowingDto borrowingDto = new BorrowingDto(
                null,
                10,
                5,
                LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 24),
                null
        );

        when(memberRepo.findById(10))
                .thenReturn(Optional.of(member));

        when(bookRepo.findById(5))
                .thenReturn(Optional.of(book));

        // Act & Assert
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> borrowingService.saveBorrowing(borrowingDto)
        );

        // Assert HTTP status
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        // Verify repository calls
        verify(memberRepo).findById(10);
        verify(bookRepo).findById(5);

        // Verify that no data is saved
        verifyNoInteractions(borrowingRepo);
        verify(bookRepo, never()).save(any(Book.class));
    }



    @Test
    void returnBook_shouldReturnBookSuccessfully_whenBorrowingExists() {

        // STEP 1: Arrange - Create a Member object
        Member member = new Member();
        member.setId(10);
        member.setActive(true);

        // STEP 2: Arrange - Create a Book object
        Book book = new Book();
        book.setId(5);
        book.setAvailableCopies(3);

        // STEP 3: Arrange - Create a Borrowing object
        Borrowing borrowing = new Borrowing();
        borrowing.setId(101);
        borrowing.setMember(member);
        borrowing.setBook(book);
        borrowing.setBorrowDate(LocalDate.of(2026, 12, 10));
        borrowing.setDueDate(LocalDate.of(2026, 12, 24));
        borrowing.setReturnDate(null);

        // STEP 4: Arrange - Configure the mock repository
        when(borrowingRepo.findById(101))
                .thenReturn(Optional.of(borrowing));

        when(borrowingRepo.save(any(Borrowing.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // STEP 5: Act - Execute the method we want to test
        BorrowingDto result = borrowingService.returnBook(101);

        // STEP 6: Assert - Check the returned DTO
        assertNotNull(result);
        assertEquals(101, result.getId());
        assertEquals(10, result.getMemberId());
        assertEquals(5, result.getBookId());
        assertEquals(LocalDate.now(), result.getReturnDate());

        // STEP 7: Assert - Check the book's available copies
        assertEquals(4, book.getAvailableCopies());

        // STEP 8: Verify - Check repository interactions
        verify(borrowingRepo).findById(101);
        verify(bookRepo).save(book);
        verify(borrowingRepo).save(borrowing);
    }


    @Test
    void returnBook_shouldThrowException_whenBorrowingDoesNotExist() {

        // STEP 1: Arrange
        Integer borrowingId = 999;

        // STEP 2: Configure mock repository
        when(borrowingRepo.findById(borrowingId))
                .thenReturn(Optional.empty());

        // STEP 3: Act & Assert
        assertThrows(
                ResourceNotFoundException.class,
                () -> borrowingService.returnBook(borrowingId)
        );

        // STEP 4: Verify repository interactions
        verify(borrowingRepo).findById(borrowingId);

        // STEP 5: Verify that no records are saved
        verifyNoInteractions(bookRepo);

        verify(borrowingRepo, never())
                .save(any(Borrowing.class));
    }


    @Test
    void returnBook_shouldThrowException_whenBookAlreadyReturned() {

        // STEP 1: Arrange - Create a Member
        Member member = new Member();
        member.setId(10);
        member.setActive(true);

        // STEP 2: Arrange - Create a Book
        Book book = new Book();
        book.setId(5);
        book.setAvailableCopies(4);

        // STEP 3: Arrange - Create a Borrowing
        Borrowing borrowing = new Borrowing();
        borrowing.setId(101);
        borrowing.setMember(member);
        borrowing.setBook(book);
        borrowing.setBorrowDate(LocalDate.of(2026, 12, 10));
        borrowing.setDueDate(LocalDate.of(2026, 12, 24));

        // The book has already been returned
        borrowing.setReturnDate(LocalDate.of(2026, 12, 11));

        // STEP 4: Configure mock repository
        when(borrowingRepo.findById(101))
                .thenReturn(Optional.of(borrowing));

        // STEP 5: Act & Assert
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> borrowingService.returnBook(101)
        );

        // STEP 6: Verify HTTP status
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        // STEP 7: Verify available copies haven't changed
        assertEquals(4, book.getAvailableCopies());

        // STEP 8: Verify repository interactions
        verify(borrowingRepo).findById(101);

        verify(bookRepo, never()).save(any(Book.class));

        verify(borrowingRepo, never()).save(any(Borrowing.class));
    }



    @Test
    void getAllBorrowings_shouldReturnAllBorrowingsSuccessfully() {

        // STEP 1: Arrange - Create first Member
        Member member1 = new Member();
        member1.setId(10);

        // STEP 2: Arrange - Create first Book
        Book book1 = new Book();
        book1.setId(5);

        // STEP 3: Arrange - Create first Borrowing
        Borrowing borrowing1 = new Borrowing();
        borrowing1.setId(101);
        borrowing1.setMember(member1);
        borrowing1.setBook(book1);
        borrowing1.setBorrowDate(LocalDate.of(2026, 12, 10));
        borrowing1.setDueDate(LocalDate.of(2026, 12, 24));
        borrowing1.setReturnDate(null);


        // STEP 4: Arrange - Create second Member
        Member member2 = new Member();
        member2.setId(11);

        // STEP 5: Arrange - Create second Book
        Book book2 = new Book();
        book2.setId(6);

        // STEP 6: Arrange - Create second Borrowing
        Borrowing borrowing2 = new Borrowing();
        borrowing2.setId(102);
        borrowing2.setMember(member2);
        borrowing2.setBook(book2);
        borrowing2.setBorrowDate(LocalDate.of(2026, 12, 11));
        borrowing2.setDueDate(LocalDate.of(2026, 12, 25));
        borrowing2.setReturnDate(LocalDate.of(2026, 12, 12));


        // STEP 7: Arrange - Create a list of Borrowing entities
        List<Borrowing> borrowings = Arrays.asList(borrowing1, borrowing2);

        // STEP 8: Configure Mockito
        when(borrowingRepo.findAll()).thenReturn(borrowings);


        // STEP 9: Act - Call the actual service method
        List<BorrowingDto> result = borrowingService.getAllBorrowings();


        // STEP 10: Assert - Check the returned list
        assertNotNull(result);
        assertEquals(2, result.size());

        // STEP 11: Assert - Check first DTO
        assertEquals(101, result.get(0).getId());
        assertEquals(10, result.get(0).getMemberId());
        assertEquals(5, result.get(0).getBookId());
        assertEquals(LocalDate.of(2026, 12, 10), result.get(0).getBorrowDate());
        assertEquals(LocalDate.of(2026, 12, 24), result.get(0).getDueDate());
        assertNull(result.get(0).getReturnDate());

        // STEP 12: Assert - Check second DTO
        assertEquals(102, result.get(1).getId());
        assertEquals(11, result.get(1).getMemberId());
        assertEquals(6, result.get(1).getBookId());
        assertEquals(LocalDate.of(2026, 12, 11), result.get(1).getBorrowDate());
        assertEquals(LocalDate.of(2026, 12, 25), result.get(1).getDueDate());
        assertEquals(LocalDate.of(2026, 12, 12), result.get(1).getReturnDate());

        // STEP 13: Verify repository interaction
        verify(borrowingRepo).findAll();
    }


    @Test
    void getAllBorrowings_shouldReturnEmptyList_whenNoBorrowingsExist() {

        // STEP 1: Arrange - Configure mock repository
        when(borrowingRepo.findAll())
                .thenReturn(Collections.emptyList());

        // STEP 2: Act - Call the service method
        List<BorrowingDto> result = borrowingService.getAllBorrowings();

        // STEP 3: Assert - Check the result
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // STEP 4: Verify repository interaction
        verify(borrowingRepo).findAll();
    }


    @Test
    void getBorrowingById_shouldReturnBorrowing_whenBorrowingExists() {

        // STEP 1: Arrange - Create a Member
        Member member = new Member();
        member.setId(10);

        // STEP 2: Arrange - Create a Book
        Book book = new Book();
        book.setId(5);

        // STEP 3: Arrange - Create a Borrowing
        Borrowing borrowing = new Borrowing();
        borrowing.setId(101);
        borrowing.setMember(member);
        borrowing.setBook(book);
        borrowing.setBorrowDate(LocalDate.of(2026, 12, 10));
        borrowing.setDueDate(LocalDate.of(2026, 12, 24));
        borrowing.setReturnDate(null);

        // STEP 4: Configure Mockito
        when(borrowingRepo.findById(101))
                .thenReturn(Optional.of(borrowing));

        // STEP 5: Act - Call the service method
        BorrowingDto result = borrowingService.getBorrowingById(101);

        // STEP 6: Assert - Check the returned DTO
        assertNotNull(result);
        assertEquals(101, result.getId());
        assertEquals(10, result.getMemberId());
        assertEquals(5, result.getBookId());
        assertEquals(LocalDate.of(2026, 12, 10), result.getBorrowDate());
        assertEquals(LocalDate.of(2026, 12, 24), result.getDueDate());
        assertNull(result.getReturnDate());

        // STEP 7: Verify repository interaction
        verify(borrowingRepo).findById(101);
    }


    @Test
    void getBorrowingById_shouldThrowException_whenBorrowingDoesNotExist() {

        // STEP 1: Arrange - Define an invalid borrowing ID
        Integer borrowingId = 999;

        // STEP 2: Configure Mockito
        when(borrowingRepo.findById(borrowingId))
                .thenReturn(Optional.empty());

        // STEP 3: Act and Assert - Expect an exception
        assertThrows(
                ResourceNotFoundException.class,
                () -> borrowingService.getBorrowingById(borrowingId)
        );

        // STEP 4: Verify repository interaction
        verify(borrowingRepo).findById(borrowingId);
    }


}
