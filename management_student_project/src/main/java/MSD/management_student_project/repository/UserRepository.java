package MSD.management_student_project.repository;

import MSD.management_student_project.entity.User;
import MSD.management_student_project.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByStudentId(String studentId);
    List<User> findByUserType(String userType);
    List<User> findByUserTypeAndBatchAndYearAndSection(
        String userType,
        String batch,
        String year,
        String section
    );
}
