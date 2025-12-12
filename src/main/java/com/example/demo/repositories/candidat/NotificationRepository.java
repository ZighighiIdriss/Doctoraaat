package com.example.demo.repositories.candidat;

import com.example.demo.models.Candidat.Notification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByCandidat_Id(Long candidatId);
}
