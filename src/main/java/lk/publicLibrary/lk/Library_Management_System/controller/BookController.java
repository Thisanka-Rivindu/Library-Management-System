package lk.publicLibrary.lk.Library_Management_System.controller;

import jdk.jshell.Snippet;
import lk.publicLibrary.lk.Library_Management_System.dto.BookDto;
import lk.publicLibrary.lk.Library_Management_System.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/book")
public class BookController {

    private BookService bookService;
    @Autowired
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @PostMapping
    public ResponseEntity<BookDto> saveBook(@RequestBody BookDto bookDto)
    {
        BookDto newBook = bookService.saveBook(bookDto);
        return new  ResponseEntity<>(newBook, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<BookDto> deleteBook(@PathVariable Integer id)
    {
        BookDto deleBook = bookService.deleteBook(id);
        return new ResponseEntity<>(deleBook,HttpStatus.OK);
    }
    @PutMapping("/{id}")
    public ResponseEntity<BookDto> updateBook(@PathVariable Integer id, @RequestBody  BookDto bookDto )
    {   bookDto.setId(id);
        BookDto upBook = bookService.updateBook(bookDto);
        return new ResponseEntity<>(upBook,HttpStatus.OK);
    }
    @GetMapping
    public ResponseEntity<List<BookDto>> getAllBooks()
    {
        List<BookDto>  allBooks = bookService.getAllBooks();
        return new ResponseEntity<>(allBooks,HttpStatus.OK);
    }
    @GetMapping("/get_Book_By_Id/{id}")
    public ResponseEntity<BookDto> getBookById(@PathVariable Integer id)
    {
        BookDto getBook = bookService.getBookById(id);
        return new ResponseEntity<>(getBook,HttpStatus.OK);
    }
}
