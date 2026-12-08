package lk.publicLibrary.lk.Library_Management_System.service.impl;

import lk.publicLibrary.lk.Library_Management_System.dto.BookDto;
import lk.publicLibrary.lk.Library_Management_System.entity.Book;
import lk.publicLibrary.lk.Library_Management_System.exceptions.ResourceNotFoundException;
import lk.publicLibrary.lk.Library_Management_System.repo.BookRepo;
import lk.publicLibrary.lk.Library_Management_System.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

import java.util.List;
@Service

public class BookServiceImpl implements BookService {
    private BookRepo bookRepo;
    @Autowired
    public BookServiceImpl(BookRepo bookRepo) {
        this.bookRepo = bookRepo;
    }

    @Override
    public BookDto saveBook(BookDto bookDto) {
        Book save = bookRepo.save(new Book(bookDto.getId(),bookDto.getTitle(),bookDto.getIsbn(),bookDto.getAuthor(),bookDto.getQuantity(),bookDto.getAvailableCopies(),bookDto.getDescription(),bookDto.getPublisher(),bookDto.getPublishedYear()));
return new BookDto(save.getId(), save.getTitle(),save.getIsbn(),save.getAuthor(),save.getQuantity(),save.getAvailableCopies(),save.getDescription(),save.getPublisher(), save.getPublishedYear());
    }

    @Override
    public BookDto deleteBook(Integer id) {
        // Step 1: Find the book using its ID
        Book book = bookRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + id));

        // Step 2: Convert the Book entity into BookDto
        BookDto deletedBook = new BookDto(
                book.getId(),
                book.getTitle(),
                book.getIsbn(),
                book.getAuthor(),
                book.getQuantity(),
                book.getAvailableCopies(),
                book.getDescription(),
                book.getPublisher(),
                book.getPublishedYear()
        );

        // Step 3: Delete the book from the database
        bookRepo.delete(book);

        // Step 4: Return the deleted book details
        return deletedBook;
    }

    @Override
    public BookDto updateBook(BookDto bookDto) {
        // Step 1: Find the existing book using its ID
        Book book = bookRepo.findById(bookDto.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Book not found with ID: " + bookDto.getId()
                ));

        // Step 2: Update the existing book information
        book.setTitle(bookDto.getTitle());
        book.setIsbn(bookDto.getIsbn());
        book.setAuthor(bookDto.getAuthor());
        book.setQuantity(bookDto.getQuantity());
        book.setAvailableCopies(bookDto.getAvailableCopies());
        book.setDescription(bookDto.getDescription());
        book.setPublisher(bookDto.getPublisher());
        book.setPublishedYear(bookDto.getPublishedYear());

        // Step 3: Save the updated book
        Book updatedBook = bookRepo.save(book);

        // Step 4: Convert the updated Book entity into BookDto
        BookDto updatedBookDto = new BookDto(
                updatedBook.getId(),
                updatedBook.getTitle(),
                updatedBook.getIsbn(),
                updatedBook.getAuthor(),
                updatedBook.getQuantity(),
                updatedBook.getAvailableCopies(),
                updatedBook.getDescription(),
                updatedBook.getPublisher(),
                updatedBook.getPublishedYear()
        );

        return updatedBookDto;
    }

    @Override
    public List<BookDto> getAllBooks() {



            // Step 1: Retrieve all books from the database
            List<Book> books = bookRepo.findAll();

            // Step 2: Create an empty list to store BookDto objects
            List<BookDto> bookDtos = new ArrayList<>();

            // Step 3: Convert each Book entity into a BookDto
            for (Book book : books) {

                BookDto bookDto = new BookDto(
                        book.getId(),
                        book.getTitle(),
                        book.getIsbn(),
                        book.getAuthor(),
                        book.getQuantity(),
                        book.getAvailableCopies(),
                        book.getDescription(),
                        book.getPublisher(),
                        book.getPublishedYear()
                );

                // Step 4: Add the DTO to the list
                bookDtos.add(bookDto);
            }

            // Step 5: Return the complete list
            return bookDtos;
        }



    @Override
    public BookDto getBookById(Integer id) {
        // Step 1: Find the book using its ID
        Book book = bookRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + id));

        // Step 2: Convert Book entity into BookDto
        BookDto bookDto = new BookDto(
                book.getId(),
                book.getTitle(),
                book.getIsbn(),
                book.getAuthor(),
                book.getQuantity(),
                book.getAvailableCopies(),
                book.getDescription(),
                book.getPublisher(),
                book.getPublishedYear()
        );

        // Step 3: Return the DTO
        return bookDto;
    }
}
