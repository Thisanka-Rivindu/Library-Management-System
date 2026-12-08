package lk.publicLibrary.lk.Library_Management_System.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.AnyDiscriminatorImplicitValues;
import org.springframework.context.annotation.Primary;

import java.time.LocalDate;
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor

public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)


    private  Integer id;
    private  String name;
    private  String email;
    private String phoneNumber;
    private  String address;
    private  boolean active;
    private LocalDate membershipDate;

}
