package lk.publicLibrary.lk.Library_Management_System.service;

import lk.publicLibrary.lk.Library_Management_System.dto.BookDto;

import java.util.List;

public interface BookService {

        BookDto saveBook(BookDto bookDto);
        BookDto deleteBook(Integer id);
        BookDto updateBook(BookDto bookDto);
        List<BookDto>getAllBooks();
        BookDto getBookById(Integer id);

}
