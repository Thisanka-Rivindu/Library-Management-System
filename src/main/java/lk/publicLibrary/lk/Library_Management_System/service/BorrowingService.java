package lk.publicLibrary.lk.Library_Management_System.service;

import lk.publicLibrary.lk.Library_Management_System.dto.BorrowingDto;

import java.util.List;

public interface BorrowingService {

    BorrowingDto saveBorrowing(BorrowingDto borrowingDto);

    BorrowingDto returnBook(Integer borrowingId);

    List<BorrowingDto> getAllBorrowings();

    BorrowingDto getBorrowingById(Integer id);
}
