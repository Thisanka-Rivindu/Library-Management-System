package lk.publicLibrary.lk.Library_Management_System.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookDto {
    private Integer id;
    private String title;
    private String isbn;
    private String author;
    private int quantity;
    private int availableCopies;
    private String description;
    private String publisher;
    private Integer publishedYear;
}
