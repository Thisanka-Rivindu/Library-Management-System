package lk.publicLibrary.lk.Library_Management_System.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MemberDto {

    private  Integer id;
    private  String name;
    private  String email;
    private String phoneNumber;
    private  String address;
    private  boolean active;
    private LocalDate membershipDate;

}
