package lk.publicLibrary.lk.Library_Management_System.repo;

import lk.publicLibrary.lk.Library_Management_System.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepo extends JpaRepository<Member,Integer> {

}
