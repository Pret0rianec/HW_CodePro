package ru.hogwarts.school.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import ru.hogwarts.school.model.Avatar;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.AvatarRepository;
import ru.hogwarts.school.repository.StudentRepository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

import static java.nio.file.StandardOpenOption.CREATE_NEW;

@Service
public class AvatarService {

    private final static Logger logger = LoggerFactory.getLogger(AvatarService.class);
    @Value("${avatars.dir.path}")
    private String avatarsDir;

    private final AvatarRepository avatarRepository;
    private final StudentRepository studentRepository;

    public AvatarService(AvatarRepository avatarRepository, StudentRepository studentRepository) {
        this.avatarRepository = avatarRepository;
        this.studentRepository = studentRepository;
    }

    public void uploadAvatar(Long studentId, MultipartFile file) throws IOException {
        logger.info("Was invoked method for upload Avatar for student with id = {}", studentId);
        if (file.isEmpty()) {
            logger.warn("Uploaded avatar file for student with id = {} is empty", studentId);
        }
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> {
                    logger.error("There is no student with id = {}", studentId);
                    return new IllegalArgumentException("Студент с id " + studentId + " не найден");
                });
        Path filePath = Path.of(avatarsDir,
                studentId + "." + getExtension(Objects.requireNonNull(file.getOriginalFilename())));
        logger.debug("Prepared file path for saving avatar: {}", filePath);
        Files.createDirectories(filePath.getParent());
        Files.deleteIfExists(filePath);
        {
            logger.debug("Existing avatar file at {} was deleted before saving new one", filePath);
        }
        try (InputStream is = file.getInputStream();
             OutputStream os = Files.newOutputStream(filePath, CREATE_NEW);
             BufferedInputStream bis = new BufferedInputStream(is, 1024);
             BufferedOutputStream bos = new BufferedOutputStream(os, 1024)) {
            bis.transferTo(bos);
        }
        Avatar avatar = avatarRepository.findByStudentId(studentId).orElse(new Avatar());
        avatar.setStudent(student);
        avatar.setFilePath(filePath.toString());
        avatar.setFileSize(file.getSize());
        avatar.setMediaType(file.getContentType());
        avatar.setData(file.getBytes());
        logger.debug("Saving avatar metadata to database for student id = {}, size = {} bytes", studentId, file.getSize());
        avatarRepository.save(avatar);
    }

    public Avatar findAvatar(Long studentId) {
        logger.info("Was invoked method for find Avatar by student id = {}", studentId);
        return avatarRepository.findByStudentId(studentId)
                .orElseThrow(() -> {
                    logger.error("There is no avatar for student with id = {}", studentId);
                    return new IllegalArgumentException("Аватар для студента с id " + studentId + " не найден");
                });
    }

    private String getExtension(String fileName) {
        logger.info("Was invoked method for get Extension");
        logger.debug("Extracting extension from file name: {}", fileName);
        if (!fileName.contains(".")) {
            logger.warn("File name '{}' does not contain an extension dot", fileName);
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }

    public List<Avatar> getAllAvatars(int page, int size) {
        logger.info("Was invoked method for get all avatars (page = {}, size = {})", page, size);
        if (page < 1 || size <= 0) {
            logger.warn("Invalid pagination parameters requested: page = {}, size = {}", page, size);
        }
        PageRequest pageRequest = PageRequest.of(page - 1, size);
        return avatarRepository.findAll(pageRequest).getContent();
    }
}
