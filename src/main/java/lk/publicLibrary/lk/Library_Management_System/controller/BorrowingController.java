package lk.publicLibrary.lk.Library_Management_System.controller;

import lk.publicLibrary.lk.Library_Management_System.dto.BorrowingDto;
import lk.publicLibrary.lk.Library_Management_System.service.BorrowingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
}