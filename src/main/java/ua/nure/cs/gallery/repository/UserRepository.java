package ua.nure.cs.gallery.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.nure.cs.gallery.model.User;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}
