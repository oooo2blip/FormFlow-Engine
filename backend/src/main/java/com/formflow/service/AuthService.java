package com.formflow.service;

import com.formflow.dto.JwtResponse;
import com.formflow.dto.LoginRequest;
import com.formflow.dto.RegisterRequest;
import com.formflow.entity.Department;
import com.formflow.entity.Role;
import com.formflow.entity.User;
import com.formflow.enums.RoleType;
import com.formflow.repository.DepartmentRepository;
import com.formflow.repository.RoleRepository;
import com.formflow.repository.UserRepository;
import com.formflow.security.JwtUtils;
import com.formflow.security.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private JwtUtils jwtUtils;

    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);
        
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();    
        List<String> roles = userDetails.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.toList());

        return JwtResponse.builder()
            .token(jwt)
            .id(userDetails.getId())
            .username(userDetails.getUsername())
            .realName(userDetails.getRealName())
            .email(userDetails.getEmail())
            .phone(userDetails.getPhone())
            .departmentId(userDetails.getDepartmentId())
            .departmentName(userDetails.getDepartmentName())
            .roles(roles)
            .build();
    }

    public void registerUser(RegisterRequest registerRequest) {
        if (userRepository.existsByUsername(registerRequest.getUsername())) {
            throw new RuntimeException("Error: Username is already taken!");
        }

        if (registerRequest.getEmail() != null && userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new RuntimeException("Error: Email is already in use!");
        }

        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(encoder.encode(registerRequest.getPassword()));
        user.setRealName(registerRequest.getRealName());
        user.setEmail(registerRequest.getEmail());
        user.setPhone(registerRequest.getPhone());

        if (registerRequest.getDepartmentId() != null) {
            Department department = departmentRepository.findById(registerRequest.getDepartmentId())
                .orElseThrow(() -> new RuntimeException("Error: Department not found."));
            user.setDepartment(department);
        }

        Set<Role> roles = new HashSet<>();
        
        Role userRole = roleRepository.findByRoleType(RoleType.USER)
            .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
        roles.add(userRole);

        user.setRoles(roles);
        userRepository.save(user);
    }

    public void initRoles() {
        for (RoleType roleType : RoleType.values()) {
            if (!roleRepository.existsByRoleType(roleType)) {
                Role role = new Role();
                role.setRoleType(roleType);
                role.setName(getRoleName(roleType));
                role.setDescription(getRoleDescription(roleType));
                roleRepository.save(role);
            }
        }
    }

    private String getRoleName(RoleType roleType) {
        return switch (roleType) {
            case ADMIN -> "系统管理员";
            case APPROVER -> "审批人";
            case USER -> "普通用户";
        };
    }

    private String getRoleDescription(RoleType roleType) {
        return switch (roleType) {
            case ADMIN -> "拥有系统所有管理权限";
            case APPROVER -> "拥有审批任务权限";
            case USER -> "拥有基本用户权限";
        };
    }
}
