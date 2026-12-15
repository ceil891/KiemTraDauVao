package com.explam.kiemtradauvao.repository;

import com.explam.kiemtradauvao.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByJobIdAndEmailIgnoreCase(Long jobId, String email);

    boolean existsByJobId(Long jobId);
}
