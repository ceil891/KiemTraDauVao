package com.explam.kiemtradauvao.repository;

import com.explam.kiemtradauvao.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {

    boolean existsByCompanyId(Long companyId);
}
