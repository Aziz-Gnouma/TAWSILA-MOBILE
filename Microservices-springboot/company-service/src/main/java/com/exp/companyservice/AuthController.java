package com.exp.companyservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@RestController
public class AuthController {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleRepository roleRepository;

    @PostMapping("/auth/token")
    public ResponseEntity<Map<String, Object>> getToken(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        User user = userRepository.findByNameAndPassword(username, password);
        if (user == null) {
            user = userRepository.findByEmailAndPassword(username, password);
        }
        if (user == null) {
            return ResponseEntity.status(401).build();
        }
        if (!user.isActive()) {
            return ResponseEntity.status(403).body(Map.of("error", "Compte désactivé par l'administrateur"));
        }

        Map<String, Object> role = new HashMap<>();
        role.put("name", user.getRole().getName());

        Map<String, Object> response = new HashMap<>();
        response.put("token", UUID.randomUUID().toString());
        response.put("userId", user.getId());
        response.put("role", role);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/auth/register")
    public ResponseEntity<String> register(@RequestBody Map<String, Object> body) {
        String name = (String) body.get("name");
        String email = (String) body.get("email");
        String password = (String) body.get("password");
        String roleName = body.get("roleName") != null ? (String) body.get("roleName") : "CLIENT";

        Role role = roleRepository.findByName(roleName);
        if (role == null) role = roleRepository.findByName("CLIENT");

        User user = new User(name, email, password, role);
        userRepository.save(user);
        return ResponseEntity.ok("User registered successfully");
    }

    @GetMapping("/auth/{id}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable Long id) {
        return userRepository.findById(id).map(user -> {
            Map<String, Object> result = new HashMap<>();
            result.put("id", user.getId());
            result.put("name", user.getName());
            result.put("email", user.getEmail());
            result.put("password", user.getPassword());
            result.put("profileImage", user.getProfileImage());
            result.put("roleName", user.getRole().getName());
            return ResponseEntity.ok(result);
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/auth/{id}")
    public ResponseEntity<String> updateUser(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return userRepository.findById(id).map(user -> {
            if (body.get("name") != null) user.setName((String) body.get("name"));
            if (body.get("email") != null) user.setEmail((String) body.get("email"));
            if (body.get("password") != null) user.setPassword((String) body.get("password"));
            userRepository.save(user);
            return ResponseEntity.ok("User updated");
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/auth/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        if (!userRepository.existsById(id)) return ResponseEntity.notFound().build();
        userRepository.deleteById(id);
        return ResponseEntity.ok("User deleted");
    }

    @GetMapping("/auth/drivers")
    public List<Map<String, Object>> getDrivers() {
        return toClientDTOList(userRepository.findByRoleName("DRIVER"));
    }

    @GetMapping("/auth/clients")
    public List<Map<String, Object>> getClients() {
        return toClientDTOList(userRepository.findByRoleName("CLIENT"));
    }

    @PutMapping("/auth/{id}/toggle-active")
    public ResponseEntity<Map<String, Object>> toggleActive(@PathVariable Long id) {
        return userRepository.findById(id).map(user -> {
            user.setActive(!user.isActive());
            userRepository.save(user);
            Map<String, Object> result = new HashMap<>();
            result.put("id", user.getId());
            result.put("active", user.isActive());
            return ResponseEntity.ok(result);
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/auth/validate")
    public ResponseEntity<String> validateToken(@RequestParam String token) {
        return ResponseEntity.ok("valid");
    }

    @GetMapping("/auth/admin")
    public ResponseEntity<String> adminEndpoint() {
        return ResponseEntity.ok("admin");
    }

    @PostMapping("/auth/upload_image/{id}")
    public ResponseEntity<String> uploadImage(@PathVariable Long id,
                                               @RequestParam("file") MultipartFile file) {
        return userRepository.findById(id).map(user -> {
            try {
                String base64 = Base64.getEncoder().encodeToString(file.getBytes());
                user.setProfileImage(base64);
                userRepository.save(user);
                return ResponseEntity.ok("Image uploaded");
            } catch (Exception e) {
                return ResponseEntity.internalServerError().body("Upload failed: " + e.getMessage());
            }
        }).orElse(ResponseEntity.notFound().build());
    }

    private List<Map<String, Object>> toClientDTOList(List<User> users) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (User u : users) {
            Map<String, Object> dto = new HashMap<>();
            dto.put("id", u.getId());
            dto.put("name", u.getName());
            dto.put("email", u.getEmail());
            dto.put("password", u.getPassword());
            dto.put("profileImage", u.getProfileImage());
            dto.put("roleName", u.getRole().getName());
            dto.put("active", u.isActive());
            result.add(dto);
        }
        return result;
    }
}
