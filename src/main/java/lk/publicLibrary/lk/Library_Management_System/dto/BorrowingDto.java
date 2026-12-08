package lk.publicLibrary.lk.Library_Management_System.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BorrowingDto {


        private Integer id;

        private Integer memberId;

        private Integer bookId;

        private LocalDate borrowDate;

        private LocalDate dueDate;

        private LocalDate returnDate;

}
