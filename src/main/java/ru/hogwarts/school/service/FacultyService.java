package ru.hogwarts.school.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.repository.FacultyRepository;

import java.util.*;

@Service
public class FacultyService {
    private final static Logger logger = LoggerFactory.getLogger(FacultyService.class);

    private final FacultyRepository facultyRepository;

    public FacultyService(FacultyRepository facultyRepository) {this.facultyRepository = facultyRepository;}

    public Faculty addFaculty(Faculty faculty) {
        logger.info("Was invoked method for add Faculty");
        if (faculty == null) {
            logger.warn("The faculty cannot be null");
        }
        return facultyRepository.save(faculty);
    }

    public Faculty getByIdFaculty(Long id) {
        logger.info("Was invoked method for get By Id Faculty");

        return facultyRepository.findById(id).orElseGet(()->{
            logger.error("There is no faculty with id = {}", id);
            return null;
        });
    }

    public List<Faculty> getAllFaculty() {
        logger.info("Was invoked method for get All Faculty");
        return facultyRepository.findAll();
    }

    public Faculty updateFacul(Long id, Faculty updateFaculty) {
        logger.info("Was invoked method for update Facul with id = {}", id);
        if (!facultyRepository.existsById(id)) {
            logger.error("Cannot update: faculty with id = {} not found", id);
            return null;
        }
        updateFaculty.setId(id);
        logger.debug("Updating faculty data: {}", updateFaculty);
        return facultyRepository.save(updateFaculty);
    }

    public boolean removeByIdFaculty(Long id) {
        logger.info("Was invoked method for remove faculty with id = {}", id);
        if (facultyRepository.existsById(id)) {
            facultyRepository.deleteById(id);
            logger.debug("Faculty with id = {} was successfully deleted", id);
            return true;
        }
        logger.warn("Attempted to delete non-existent faculty with id = {}", id);
        return false;
    }

    public List<Faculty> filterByColor(String color) {
        logger.info("Was invoked method for filter by color = {}", color);
        return facultyRepository.findByColor(color);
    }

    public Collection<Faculty> findByNameOrColor(String param) {
        logger.info("Was invoked method for find By Name Or Color = {}", param);
        return facultyRepository.findByNameIgnoreCaseOrColorIgnoreCase(param, param);
    }

    public String getLongFacultyName() {
        return facultyRepository.findAll().stream()
                .map(Faculty::getName)
                .filter(Objects::nonNull)
                .max(Comparator.comparingInt(String::length))
                .orElse("NO Faculty");
    }
}
