package com.tunisign.backend.repository;

import com.tunisign.backend.entity.Sign;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SignRepository extends JpaRepository<Sign, Long> {

    boolean existsByModelLabel(String modelLabel);

    boolean existsByModelLabelAndIdNot(String modelLabel, Long id);
}
