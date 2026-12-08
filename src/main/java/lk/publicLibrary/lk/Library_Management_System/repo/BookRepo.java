package lk.publicLibrary.lk.Library_Management_System.repo;

import lk.publicLibrary.lk.Library_Management_System.entity.Book;
import org.hibernate.boot.model.convert.spi.JpaAttributeConverterCreationContext;
import org.springframework.data.jpa.repository.JpaRepository;

import static org.hibernate.boot.model.NamedEntityGraphDefinition.Source.JPA;

public interface BookRepo extends JpaRepository<Book,Integer> {
}
