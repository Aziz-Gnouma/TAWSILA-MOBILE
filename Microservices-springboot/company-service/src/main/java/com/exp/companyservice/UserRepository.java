package com.exp.companyservice;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    User findByNameAndPassword(String name, String password);
    User findByEmailAndPassword(String email, String password);
    List<User> findByRoleName(String roleName);
}
