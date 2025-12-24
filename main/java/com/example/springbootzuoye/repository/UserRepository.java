package com.example.springbootzuoye.repository;

import com.example.springbootzuoye.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import javax.management.relation.Role;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByPhone(String phone);
    List<User> findByRole(User.UserRole role);
    List<User> findByRoleAndIsActive(User.UserRole role, Boolean isActive);
    
    @Query("SELECT u FROM User u WHERE u.realName LIKE %?1% OR u.username LIKE %?1%")
    List<User> findByNameContaining(String keyword);
    
    boolean existsByUsername(String username);
    boolean existsByPhone(String phone);

    // ✅ 新增这一行：根据角色查找用户
    List<User> findByRole(Role role);
}