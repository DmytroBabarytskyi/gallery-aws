package ua.nure.cs.gallery.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.nure.cs.gallery.model.Image;
import ua.nure.cs.gallery.model.User;
import java.util.List;

public interface ImageRepository extends JpaRepository<Image, Long> {
    // Цей метод знаходить всі картинки конкретного юзера
    List<Image> findByUser(User user);
}
