package MSD.management_student_project.repository;

import MSD.management_student_project.entity.FacultyProfile;
import MSD.management_student_project.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FacultyProfileRepository extends JpaRepository<FacultyProfile, Long> {
    Optional<FacultyProfile> findByUser(User user);
}
