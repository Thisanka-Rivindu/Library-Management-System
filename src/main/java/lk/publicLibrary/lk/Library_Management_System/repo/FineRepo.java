
package lk.publicLibrary.lk.Library_Management_System.repo;

import lk.publicLibrary.lk.Library_Management_System.entity.Fine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FineRepo extends JpaRepository<Fine, Integer> {

    Optional<Fine> findByBorrowing_Id(Integer borrowingId);

}
