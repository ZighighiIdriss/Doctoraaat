package com.example.demo.repositories.professeur;

import com.example.demo.models.professeur.Commission;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommissionRepository extends JpaRepository<Commission, Long> {
}
