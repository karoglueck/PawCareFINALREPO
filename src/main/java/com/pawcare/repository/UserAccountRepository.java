package com.pawcare.repository;

import com.pawcare.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    /** The account with this username, or null if there is none. */
    UserAccount findByUsername(String username);

    boolean existsByUsername(String username);
}
