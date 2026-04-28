package com.formflow.service;

import com.formflow.entity.Department;
import com.formflow.entity.Role;
import com.formflow.entity.User;
import com.formflow.enums.RoleType;
import com.formflow.repository.DepartmentRepository;
import com.formflow.repository.RoleRepository;
import com.formflow.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User create(User user, Set<Long> roleIds, Long departmentId, String rawPassword) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        
        if (user.getEmail() != null && userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("邮箱已被使用");
        }

        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setIsActive(true);
        
        if (departmentId != null) {
            Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new RuntimeException("部门不存在"));
            user.setDepartment(department);
        }
        
        Set<Role> roles = new HashSet<>();
        if (roleIds != null && !roleIds.isEmpty()) {
            for (Long roleId : roleIds) {
                roleRepository.findById(roleId).ifPresent(roles::add);
            }
        }
        
        if (roles.isEmpty()) {
            Role defaultRole = roleRepository.findByRoleType(RoleType.USER)
                .orElseThrow(() -> new RuntimeException("默认角色不存在"));
            roles.add(defaultRole);
        }
        
        user.setRoles(roles);
        
        return userRepository.save(user);
    }

    public User update(Long id, User userDto, Set<Long> roleIds, Long departmentId) {
        User existing = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        if (userDto.getRealName() != null) {
            existing.setRealName(userDto.getRealName());
        }
        
        if (userDto.getEmail() != null) {
            if (!userDto.getEmail().equals(existing.getEmail()) && 
                userRepository.existsByEmail(userDto.getEmail())) {
                throw new RuntimeException("邮箱已被使用");
            }
            existing.setEmail(userDto.getEmail());
        }
        
        if (userDto.getPhone() != null) {
            existing.setPhone(userDto.getPhone());
        }
        
        if (departmentId != null) {
            Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new RuntimeException("部门不存在"));
            existing.setDepartment(department);
        } else if (departmentId != null) {
            existing.setDepartment(null);
        }
        
        if (roleIds != null) {
            Set<Role> roles = new HashSet<>();
            for (Long roleId : roleIds) {
                roleRepository.findById(roleId).ifPresent(roles::add);
            }
            if (!roles.isEmpty()) {
                existing.setRoles(roles);
            }
        }
        
        return userRepository.save(existing);
    }

    public void delete(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        user.setIsDeleted(true);
        user.setIsActive(false);
        userRepository.save(user);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findByIdWithRoles(id);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsernameWithRoles(username);
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public Page<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    public Page<User> findAll(String keyword, String role, Pageable pageable) {
        String roleType = null;
        if (role != null && !role.isEmpty()) {
            roleType = role.replace("ROLE_", "");
        }
        
        boolean hasKeyword = keyword != null && !keyword.isEmpty();
        boolean hasRole = roleType != null && !roleType.isEmpty();
        
        if (hasKeyword && hasRole) {
            return userRepository.findByKeywordAndRoleType(keyword, roleType, pageable);
        } else if (hasKeyword) {
            return userRepository.findByKeyword(keyword, pageable);
        } else if (hasRole) {
            return userRepository.findByRoleType(roleType, pageable);
        } else {
            return userRepository.findAll(pageable);
        }
    }

    public List<User> findByDepartmentId(Long departmentId) {
        return userRepository.findByDepartmentId(departmentId);
    }

    public List<User> findAllApprovers() {
        return userRepository.findAllApprovers();
    }

    public User resetPassword(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        user.setPassword(passwordEncoder.encode("123456"));
        
        return userRepository.save(user);
    }

    public User changePassword(Long id, String oldPassword, String newPassword) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("原密码不正确");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        
        return userRepository.save(user);
    }

    public User enable(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        user.setIsActive(true);
        
        return userRepository.save(user);
    }

    public User disable(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        user.setIsActive(false);
        
        return userRepository.save(user);
    }
}
