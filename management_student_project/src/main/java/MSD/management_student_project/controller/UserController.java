package MSD.management_student_project.controller;

import MSD.management_student_project.dto.UserProfileDto;
import MSD.management_student_project.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(
        origins = "http://localhost:5173",
        allowedHeaders = "*",
        methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE, RequestMethod.OPTIONS},
        allowCredentials = "true"
)
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * Get user by email
     * Path: /api/users/email/{email}
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<?> getByEmail(@PathVariable String email) {
        try {
            return userService.getByEmail(email)
                    .map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Update user by email
     * Path: /api/users/email/{email}
     */
    @PutMapping("/email/{email}")
    public ResponseEntity<?> updateByEmail(@PathVariable String email, @RequestBody UserProfileDto dto) {
        try {
            UserProfileDto saved = userService.updateByEmail(email, dto);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Get current user profile (using token from AuthContext)
     * Path: /api/users/profile
     */
    @GetMapping("/profile")
    public ResponseEntity<?> getCurrentProfile() {
        try {
            // Implementation: Extract email from JWT token in the request
            // This requires authentication filter setup
            return ResponseEntity.ok("Profile endpoint");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Update current user profile (using token from AuthContext)
     * Path: /api/users/profile
     */
    @PutMapping("/profile")
    public ResponseEntity<?> updateCurrentProfile(@RequestBody UserProfileDto dto) {
        try {
            // Implementation: Extract email from JWT token in the request
            return ResponseEntity.ok(dto);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}