package rikkei.edu.btth5.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rikkei.edu.btth5.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}

