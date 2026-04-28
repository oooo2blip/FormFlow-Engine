package com.formflow.controller;

import com.formflow.dto.ApiResponse;
import com.formflow.dto.UserDTO;
import com.formflow.entity.Role;
import com.formflow.entity.User;
import com.formflow.enums.RoleType;
import com.formflow.repository.RoleRepository;
import com.formflow.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private RoleRepository roleRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserDTO>>> getAllUsers() {
        List<User> users = userService.findAll();
        List<UserDTO> userDTOs = users.stream()
            .map(UserDTO::fromEntity)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(userDTOs));
    }

    @GetMapping("/page")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUsersPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<User> userPage = userService.findAll(keyword, role, pageable);
        
        List<UserDTO> userDTOs = userPage.getContent().stream()
            .map(UserDTO::fromEntity)
            .collect(Collectors.toList());
        
        Map<String, Object> result = new HashMap<>();
        result.put("content", userDTOs);
        result.put("totalElements", userPage.getTotalElements());
        result.put("totalPages", userPage.getTotalPages());
        result.put("currentPage", userPage.getNumber());
        result.put("pageSize", userPage.getSize());
        
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserDTO>> getUserById(@PathVariable Long id) {
        return userService.findById(id)
            .map(user -> ResponseEntity.ok(ApiResponse.success(UserDTO.fromEntity(user))))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<ApiResponse<UserDTO>> getUserByUsername(@PathVariable String username) {
        return userService.findByUsername(username)
            .map(user -> ResponseEntity.ok(ApiResponse.success(UserDTO.fromEntity(user))))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<ApiResponse<List<UserDTO>>> getUsersByDepartment(@PathVariable Long departmentId) {
        List<User> users = userService.findByDepartmentId(departmentId);
        List<UserDTO> userDTOs = users.stream()
            .map(UserDTO::fromEntity)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(userDTOs));
    }

    @GetMapping("/approvers")
    public ResponseEntity<ApiResponse<List<UserDTO>>> getApprovers() {
        List<User> users = userService.findAllApprovers();
        List<UserDTO> userDTOs = users.stream()
            .map(UserDTO::fromEntity)
            .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(userDTOs));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserDTO>> createUser(@RequestBody UserCreateRequest request) {
        try {
            User user = new User();
            user.setUsername(request.getUsername());
            user.setRealName(request.getRealName());
            user.setEmail(request.getEmail());
            user.setPhone(request.getPhone());
            
            Set<Long> roleIds = convertRoleStringsToIds(request.getRoles());
            
            User created = userService.create(user, roleIds, request.getDepartmentId(), request.getPassword());
            return ResponseEntity.ok(ApiResponse.success(UserDTO.fromEntity(created)));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserDTO>> updateUser(@PathVariable Long id, @RequestBody UserUpdateRequest request) {
        try {
            User userDto = new User();
            userDto.setRealName(request.getRealName());
            userDto.setEmail(request.getEmail());
            userDto.setPhone(request.getPhone());
            
            Set<Long> roleIds = convertRoleStringsToIds(request.getRoles());
            
            User updated = userService.update(id, userDto, roleIds, request.getDepartmentId());
            return ResponseEntity.ok(ApiResponse.success(UserDTO.fromEntity(updated)));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        try {
            userService.delete(id);
            return ResponseEntity.ok(ApiResponse.success(null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{id}/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@PathVariable Long id) {
        try {
            userService.resetPassword(id);
            return ResponseEntity.ok(ApiResponse.success(null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{id}/enable")
    public ResponseEntity<ApiResponse<UserDTO>> enableUser(@PathVariable Long id) {
        try {
            User user = userService.enable(id);
            return ResponseEntity.ok(ApiResponse.success(UserDTO.fromEntity(user)));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/{id}/disable")
    public ResponseEntity<ApiResponse<UserDTO>> disableUser(@PathVariable Long id) {
        try {
            User user = userService.disable(id);
            return ResponseEntity.ok(ApiResponse.success(UserDTO.fromEntity(user)));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    private Set<Long> convertRoleStringsToIds(List<String> roleStrings) {
        if (roleStrings == null || roleStrings.isEmpty()) {
            return null;
        }
        
        Set<Long> roleIds = new HashSet<>();
        for (String roleStr : roleStrings) {
            String roleTypeStr = roleStr.replace("ROLE_", "");
            try {
                RoleType roleType = RoleType.valueOf(roleTypeStr);
                roleRepository.findByRoleType(roleType).ifPresent(role -> roleIds.add(role.getId()));
            } catch (IllegalArgumentException e) {
            }
        }
        return roleIds.isEmpty() ? null : roleIds;
    }

    public static class UserCreateRequest {
        private String username;
        private String password;
        private String realName;
        private String email;
        private String phone;
        private Long departmentId;
        private List<String> roles;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getRealName() { return realName; }
        public void setRealName(String realName) { this.realName = realName; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public Long getDepartmentId() { return departmentId; }
        public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
        public List<String> getRoles() { return roles; }
        public void setRoles(List<String> roles) { this.roles = roles; }
    }

    public static class UserUpdateRequest {
        private String realName;
        private String email;
        private String phone;
        private Long departmentId;
        private List<String> roles;

        public String getRealName() { return realName; }
        public void setRealName(String realName) { this.realName = realName; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }
        public Long getDepartmentId() { return departmentId; }
        public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
        public List<String> getRoles() { return roles; }
        public void setRoles(List<String> roles) { this.roles = roles; }
    }
}
