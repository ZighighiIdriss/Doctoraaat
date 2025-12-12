package com.example.demo.controllers.candidat;

import com.example.demo.models.Candidat.Notification;
import com.example.demo.models.Candidat.Candidat;
import com.example.demo.models.professeur.Commission;
import com.example.demo.models.professeur.Sujet;
import com.example.demo.repositories.candidat.NotificationRepository;
import com.example.demo.repositories.candidat.CandidatRepository;
import com.example.demo.repositories.professeur.CommissionRepository;
import com.example.demo.repositories.professeur.SujetRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/candidats")
public class NotificationController {
    private final NotificationRepository notificationRepository;
    private final CandidatRepository candidatRepository;
    private final CommissionRepository commissionRepository;
    private final SujetRepository sujetRepository;

    public NotificationController(NotificationRepository notificationRepository, CandidatRepository candidatRepository, CommissionRepository commissionRepository, SujetRepository sujetRepository) {
        this.notificationRepository = notificationRepository;
        this.candidatRepository = candidatRepository;
        this.commissionRepository = commissionRepository;
        this.sujetRepository = sujetRepository;
    }

    public static class NotificationRequest {
        public String type;
        public Long commissionId;
        public Long sujetId;
    }

    @PostMapping("/{candidatId}/notifications")
    public ResponseEntity<?> addNotification(@PathVariable Long candidatId, @RequestBody NotificationRequest req) {
        Optional<Candidat> cOpt = candidatRepository.findById(candidatId);
        if (cOpt.isEmpty()) return ResponseEntity.notFound().build();

        Notification n = new Notification();
        n.setCandidat(cOpt.get());
        n.setType(req.type);

        if (req.commissionId != null) {
            Optional<Commission> comOpt = commissionRepository.findById(req.commissionId);
            comOpt.ifPresent(n::setCommission);
        }
        if (req.sujetId != null) {
            Optional<Sujet> sOpt = sujetRepository.findById(req.sujetId);
            sOpt.ifPresent(n::setSujet);
        }

        Notification saved = notificationRepository.save(n);
        return ResponseEntity.ok(saved);
    }

    @GetMapping("/{candidatId}/notifications")
    public ResponseEntity<List<Notification>> listNotifications(@PathVariable Long candidatId) {
        return ResponseEntity.ok(notificationRepository.findByCandidat_Id(candidatId));
    }
}
