
package lk.publicLibrary.lk.Library_Management_System.dto;

import lk.publicLibrary.lk.Library_Management_System.entity.FineStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FineDto {

    private Integer id;

    private Integer borrowingId;

    private Integer overdueDays;

    private BigDecimal dailyFineRate;

    private BigDecimal fineAmount;

    private FineStatus status;

    private LocalDateTime generatedAt;

    private LocalDateTime paidAt;
}
