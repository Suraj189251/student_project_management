package MSD.management_student_project.controller;


import MSD.management_student_project.dto.LoginRequest;
import MSD.management_student_project.dto.RegisterRequest;
import MSD.management_student_project.dto.LoginResponse;
import MSD.management_student_project.dto.StudentRegisterRequest;
import MSD.management_student_project.dto.FacultyRegisterRequest;
import MSD.management_student_project.entity.User;
import MSD.management_student_project.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost:3000",
        allowedHeaders = "*",
        allowCredentials = "true")
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    // POST /api/auth/login
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> authenticateUser(@RequestBody LoginRequest loginRequest) {
        LoginResponse response = authService.login(loginRequest);
        return ResponseEntity.ok(response);
    }

    // POST /api/auth/register
    @PostMapping("/register")
    public ResponseEntity<User> registerUser(@RequestBody RegisterRequest registerRequest) {
        User created = authService.register(registerRequest);
        // Avoid returning password
        created.setPassword(null);
        return ResponseEntity.ok(created);
    }

    // POST /api/auth/register/student
    @PostMapping("/register/student")
    public ResponseEntity<User> registerStudent(@RequestBody StudentRegisterRequest request) {
        User created = authService.registerStudent(request);
        created.setPassword(null);
        return ResponseEntity.ok(created);
    }

    // POST /api/auth/register/faculty
    @PostMapping("/register/faculty")
    public ResponseEntity<User> registerFaculty(@RequestBody FacultyRegisterRequest request) {
        User created = authService.registerFaculty(request);
        created.setPassword(null);
        return ResponseEntity.ok(created);
    }
}

