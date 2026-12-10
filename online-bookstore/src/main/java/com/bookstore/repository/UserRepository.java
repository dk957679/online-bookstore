
package com.bookstore.repository;

import com.bookstore.entity.AppUser;
import com.bookstore.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository
        extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByEmailIgnoreCase(String email);

    Optional<AppUser> findByEmailIgnoreCaseOrMobileNumber(
            String email,
            String mobileNumber
    );

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByMobileNumber(String mobileNumber);

    List<AppUser> findAllByRole(UserRole role);
    long countByRole(UserRole role);

}
