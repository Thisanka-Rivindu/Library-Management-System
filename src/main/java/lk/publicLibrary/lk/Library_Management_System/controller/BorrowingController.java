package lk.publicLibrary.lk.Library_Management_System.controller;

import lk.publicLibrary.lk.Library_Management_System.dto.BorrowingDto;
import lk.publicLibrary.lk.Library_Management_System.service.BorrowingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/borrowings")
public class BorrowingController {

    private final BorrowingService borrowingService;

    public BorrowingController(BorrowingService borrowingService) {
        this.borrowingService = borrowingService;
    }

    @PostMapping
    public ResponseEntity<BorrowingDto> saveBorrowing(
            @RequestBody BorrowingDto borrowingDto) {

        BorrowingDto savedBorrowing =
                borrowingService.saveBorrowing(borrowingDto);

        return new ResponseEntity<>(savedBorrowing, HttpStatus.CREATED);
    }

    @PutMapping("/{borrowingId}/return")
    public ResponseEntity<BorrowingDto> returnBook(
            @PathVariable Integer borrowingId) {

        BorrowingDto returnedBorrowing =
                borrowingService.returnBook(borrowingId);

        return ResponseEntity.ok(returnedBorrowing);
    }

    @GetMapping
    public ResponseEntity<List<BorrowingDto>> getAllBorrowings() {
        List<BorrowingDto> borrowings = borrowingService.getAllBorrowings();

        return ResponseEntity.ok(borrowings);
    }

    @GetMapping("/{borrowingId}")
    public ResponseEntity<BorrowingDto> getBorrowingById(
            @PathVariable Integer borrowingId) {

        BorrowingDto borrowing =
                borrowingService.getBorrowingById(borrowingId);

        return ResponseEntity.ok(borrowing);
    }
}