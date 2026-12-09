package lk.publicLibrary.lk.Library_Management_System.service.impl;

import lk.publicLibrary.lk.Library_Management_System.dto.BorrowingDto;
import lk.publicLibrary.lk.Library_Management_System.entity.Book;
import lk.publicLibrary.lk.Library_Management_System.entity.Borrowing;
import lk.publicLibrary.lk.Library_Management_System.repo.BookRepo;
import lk.publicLibrary.lk.Library_Management_System.repo.BorrowingRepo;
import lk.publicLibrary.lk.Library_Management_System.repo.MemberRepo;
import lk.publicLibrary.lk.Library_Management_System.service.BorrowingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lk.publicLibrary.lk.Library_Management_System.entity.Member;
import lk.publicLibrary.lk.Library_Management_System.exceptions.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class BorrowingServiceImpl implements BorrowingService {
    private final BorrowingRepo borrowingRepo;
    private final MemberRepo memberRepo;
    private final BookRepo bookRepo;
@Autowired
    public BorrowingServiceImpl(
            BorrowingRepo borrowingRepo,
            MemberRepo memberRepo,
            BookRepo bookRepo) {

        this.borrowingRepo = borrowingRepo;
        this.memberRepo = memberRepo;
        this.bookRepo = bookRepo;
    }
    @Override
    @Transactional
    public BorrowingDto saveBorrowing(BorrowingDto borrowingDto) {
        // step 1 retreive the member using member id
        Member member = memberRepo.findById(borrowingDto.getMemberId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Member not found with ID: " + borrowingDto.getMemberId()
                        ));

        // step 2 check memeber is active memeber

        if (!member.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Inactive members cannot borrow books"
            );
        }

        // step 3 retrevie the requsted book using book id

        Book book = bookRepo.findById( borrowingDto.getBookId() )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Book not found with ID: " + borrowingDto.getBookId()
                        ));
        // step 4 check requsted book has enougf available copies to borrow
        if (book.getAvailableCopies() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No copies are currently available to borrow."
            );
        }
        // step 4 create borrowing object and pass values
        Borrowing borrowing = new Borrowing();
        borrowing.setMember(member);
        borrowing.setBook(book);

        // step 5 assign borrowing dates and due dateds

        borrowing.setBorrowDate( borrowingDto.getBorrowDate() );

        borrowing.setDueDate( borrowingDto.getDueDate());

        // step 5 update avalable quantity

        book.setAvailableCopies(book.getAvailableCopies() - 1);

        // Step 6: Save the updated Book
        bookRepo.save(book);

// Step 7: Save the new Borrowing record
        Borrowing savedBorrowing = borrowingRepo.save(borrowing);
// convert borrowing entity to dto

        return new BorrowingDto(
                savedBorrowing.getId(),
                savedBorrowing.getMember().getId(),
                savedBorrowing.getBook().getId(),
                savedBorrowing.getBorrowDate(),
                savedBorrowing.getDueDate(),
                savedBorrowing.getReturnDate()
        );


    }

    @Override
    @Transactional
    public BorrowingDto returnBook(Integer borrowingId) {
        Borrowing borrowing = borrowingRepo.findById(borrowingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Borrowing not found with ID: " + borrowingId
                        ));

        if (borrowing.getReturnDate() != null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This book has already been returned."
            );
        }

        borrowing.setReturnDate(LocalDate.now());

        Book book = borrowing.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepo.save(book);

        Borrowing savedBorrowing = borrowingRepo.save(borrowing);
        return new BorrowingDto(
                savedBorrowing.getId(),
                savedBorrowing.getMember().getId(),
                savedBorrowing.getBook().getId(),
                savedBorrowing.getBorrowDate(),
                savedBorrowing.getDueDate(),
                savedBorrowing.getReturnDate()
        );
    }


    @Override
    public List<BorrowingDto> getAllBorrowings() {

        // Step 1: Retrieve all Borrowing entities from the database
        List<Borrowing> borrowings = borrowingRepo.findAll();

        // Step 2: Create an empty list to store BorrowingDto objects
        List<BorrowingDto> borrowingDtos = new ArrayList<>();

        // Step 3: Convert each Borrowing entity into a DTO
        for (Borrowing borrowing : borrowings) {

            BorrowingDto borrowingDto = new BorrowingDto(
                    borrowing.getId(),
                    borrowing.getMember().getId(),
                    borrowing.getBook().getId(),
                    borrowing.getBorrowDate(),
                    borrowing.getDueDate(),
                    borrowing.getReturnDate()
            );

            // Step 4: Add the DTO to our list
            borrowingDtos.add(borrowingDto);
        }

        // Step 5: Return the complete DTO list
        return borrowingDtos;
    }



    @Override
    public BorrowingDto getBorrowingById(Integer id) {

        // Step 1: Retrieve the Borrowing entity using its ID
        Borrowing borrowing = borrowingRepo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Borrowing not found with ID: " + id
                        ));

        // Step 2: Convert Borrowing entity into DTO
        return new BorrowingDto(
                borrowing.getId(),
                borrowing.getMember().getId(),
                borrowing.getBook().getId(),
                borrowing.getBorrowDate(),
                borrowing.getDueDate(),
                borrowing.getReturnDate()
        );
    }


}
