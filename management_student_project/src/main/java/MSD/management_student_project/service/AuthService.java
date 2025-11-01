package MSD.management_student_project.service;

import MSD.management_student_project.dto.LoginRequest;
import MSD.management_student_project.dto.LoginResponse;
import MSD.management_student_project.dto.RegisterRequest;
import MSD.management_student_project.dto.StudentRegisterRequest;
import MSD.management_student_project.dto.FacultyRegisterRequest;
import MSD.management_student_project.entity.User;
import MSD.management_student_project.entity.StudentProfile;
import MSD.management_student_project.entity.FacultyProfile;
import MSD.management_student_project.repository.UserRepository;
import MSD.management_student_project.repository.StudentProfileRepository;
import MSD.management_student_project.repository.FacultyProfileRepository;
import MSD.management_student_project.securityLayer.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final StudentProfileRepository studentProfileRepository;
    private final FacultyProfileRepository facultyProfileRepository;

    public User register(RegisterRequest request) {
        // Debug: verify binding actually received the extended fields (do NOT log password)
        log.info("RegisterRequest received: email={}, userType={}, dept={}, studentId={}, year={}, section={}, batch={}, employeeId={}, designation={}",
                request.getEmail(),
                request.getUserType(),
                request.getDepartment(),
                request.getStudentId(),
                request.getYear(),
                request.getSection(),
                request.getBatch(),
                request.getEmployeeId(),
                request.getDesignation());

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalStateException("Email already in use.");
        }
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setUserType(request.getUserType() != null ? request.getUserType() : "student");

        // Save base user first
        User saved = userRepository.save(user);

        // Create profile based on userType
        if ("student".equalsIgnoreCase(saved.getUserType())) {
            StudentProfile sp = new StudentProfile();
            sp.setUser(saved);
            sp.setDepartment(request.getDepartment());
            sp.setStudentId(request.getStudentId());
            sp.setYear(request.getYear());
            sp.setSection(request.getSection());
            sp.setBatch(request.getBatch());
            studentProfileRepository.save(sp);
        } else if ("faculty".equalsIgnoreCase(saved.getUserType())) {
            FacultyProfile fp = new FacultyProfile();
            fp.setUser(saved);
            fp.setDepartment(request.getDepartment());
            fp.setEmployeeId(request.getEmployeeId());
            fp.setDesignation(request.getDesignation());
            facultyProfileRepository.save(fp);
        }

        return saved;
    }

    // New dedicated registration methods
    public User registerStudent(StudentRegisterRequest req) {
        log.info("StudentRegisterRequest received: email={}, dept={}, studentId={}, year={}, section={}, batch={}",
                req.getEmail(), req.getDepartment(), req.getStudentId(), req.getYear(), req.getSection(), req.getBatch());

        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new IllegalStateException("Email already in use.");
        }

        User u = new User();
        u.setFirstName(req.getFirstName());
        u.setLastName(req.getLastName());
        u.setEmail(req.getEmail());
        u.setPassword(passwordEncoder.encode(req.getPassword()));
        u.setUserType("student");
        u.setRole("ROLE_STUDENT");  

        User saved = userRepository.save(u);

        StudentProfile sp = new StudentProfile();
        sp.setUser(saved);
        sp.setDepartment(req.getDepartment());
        sp.setStudentId(req.getStudentId());
        sp.setYear(req.getYear());
        sp.setSection(req.getSection());
        sp.setBatch(req.getBatch());
        studentProfileRepository.save(sp);

        return saved;
    }


    public User registerFaculty(FacultyRegisterRequest req) {
        log.info("FacultyRegisterRequest received: email={}, dept={}, employeeId={}, designation={}",
                req.getEmail(), req.getDepartment(), req.getEmployeeId(), req.getDesignation());

        if (userRepository.findByEmail(req.getEmail()).isPresent()) {
            throw new IllegalStateException("Email already in use.");
        }

        User u = new User();
        u.setFirstName(req.getFirstName());
        u.setLastName(req.getLastName());
        u.setEmail(req.getEmail());
        u.setPassword(passwordEncoder.encode(req.getPassword()));
        u.setUserType("faculty");
        u.setRole("ROLE_FACULTY");  

        User saved = userRepository.save(u);

        FacultyProfile fp = new FacultyProfile();
        fp.setUser(saved);
        fp.setDepartment(req.getDepartment());
        fp.setEmployeeId(req.getEmployeeId());
        fp.setDesignation(req.getDesignation());
        facultyProfileRepository.save(fp);

        return saved;
    }


    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalStateException("User not found after authentication"));

        String role = user.getRole() != null ? user.getRole() : ("ROLE_" + user.getUserType().toUpperCase());
        List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority(role));
        String jwtToken = jwtUtil.generateToken(
                new org.springframework.security.core.userdetails.User(
                        user.getEmail(),
                        user.getPassword(),
                        authorities
                )
        );

        // Do not expose password
        user.setPassword(null);
        // Include token on the user object for clients that expect user.token
        user.setToken(jwtToken);

        MSD.management_student_project.dto.UserDTO userDto = MSD.management_student_project.dto.UserDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .userType(user.getUserType())
                .role(user.getRole())
                .build();

        return MSD.management_student_project.dto.LoginResponse.builder()
                .token(jwtToken)
                .user(userDto)
                .build();
    }
}
