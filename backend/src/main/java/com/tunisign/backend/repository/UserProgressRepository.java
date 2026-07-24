package com.tunisign.backend.repository;

import com.tunisign.backend.entity.UserProgress;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserProgressRepository extends JpaRepository<UserProgress, Long> {

    boolean existsByUserIdAndSignId(Long userId, Long signId);

    boolean existsByUserIdAndSignIdAndIdNot(Long userId, Long signId, Long id);
}
