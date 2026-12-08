package lk.publicLibrary.lk.Library_Management_System.repo;

import lk.publicLibrary.lk.Library_Management_System.entity.Borrowing;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BorrowingRepo  extends JpaRepository<Borrowing,Integer > {
}
