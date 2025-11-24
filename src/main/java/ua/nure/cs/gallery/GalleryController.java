package ua.nure.cs.gallery;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import ua.nure.cs.gallery.model.Image;
import ua.nure.cs.gallery.model.User;
import ua.nure.cs.gallery.repository.ImageRepository;
import ua.nure.cs.gallery.repository.UserRepository;

import java.io.IOException;
import java.util.List;

@Controller
public class GalleryController {

    private final S3Client s3Client;
    private final ImageRepository imageRepo;
    private final UserRepository userRepo;
    private final String bucketName = "student-test-bucket-db-2025"; // Ваш бакет
    private final String bucketUrl = "https://" + bucketName + ".s3.eu-central-1.amazonaws.com/";

    public GalleryController(S3Client s3Client, ImageRepository imageRepo, UserRepository userRepo) {
        this.s3Client = s3Client;
        this.imageRepo = imageRepo;
        this.userRepo = userRepo;
    }

    @GetMapping("/")
    public String viewGallery(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        // 1. Знаходимо поточного користувача в БД
        User user = userRepo.findByUsername(userDetails.getUsername()).orElseThrow();

        // 2. Шукаємо ТІЛЬКИ картинки цього користувача (безпека!)
        List<Image> myImages = imageRepo.findByUser(user);

        model.addAttribute("images", myImages);
        model.addAttribute("username", user.getUsername());
        return "index";
    }

    @GetMapping("/upload")
    public String uploadForm() { return "upload"; }

    @PostMapping("/upload")
    public String handleUpload(@RequestParam("file") MultipartFile file,
                               @RequestParam("category") String category,
                               @AuthenticationPrincipal UserDetails userDetails) throws IOException {

        // 1. Знаходимо користувача
        User user = userRepo.findByUsername(userDetails.getUsername()).orElseThrow();

        // 2. Завантажуємо в S3 (фізично)
        String key = category + "/" + file.getOriginalFilename(); // Наприклад: landscapes/photo.jpg
        s3Client.putObject(PutObjectRequest.builder().bucket(bucketName).key(key).build(),
                RequestBody.fromInputStream(file.getInputStream(), file.getSize()));

        // 3. Зберігаємо запис в БД (метадані)
        Image image = new Image();
        image.setS3Key(key);
        image.setUrl(bucketUrl + key);
        image.setDescription(category); // Використовуємо категорію як опис
        image.setUser(user); // Прив'язуємо до власника!

        imageRepo.save(image);

        return "redirect:/";
    }
}