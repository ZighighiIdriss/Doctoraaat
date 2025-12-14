package com.example.demo.repositories.professeur;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.models.professeur.Commission;

public interface CommissionRepository extends JpaRepository<Commission, Long> {
	java.util.List<Commission> findByLaboratoire_Id(Long laboId);
}
