package com.exammanagement.onlineexam.repository;

import com.exammanagement.onlineexam.entity.Role;
import com.exammanagement.onlineexam.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    List<User> findByRoleInAndFirstNameContainingIgnoreCaseAndLastNameContainingIgnoreCase(
            Collection<Role> roles,
            String firstName,
            String lastName
    );
}
