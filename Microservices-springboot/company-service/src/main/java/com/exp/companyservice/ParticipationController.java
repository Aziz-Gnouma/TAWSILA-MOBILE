package com.exp.companyservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
public class ParticipationController {

    @Autowired
    private ParticipationRepository participationRepository;

    // POST /participation?clientID=&carpoolingID=&etat=
    @PostMapping("/participation")
    public ResponseEntity<Map<String, Object>> createParticipation(
            @RequestParam Long clientID,
            @RequestParam Long carpoolingID,
            @RequestParam(defaultValue = "1") int etat) {

        Participation participation = new Participation(clientID, carpoolingID, etat);
        Participation saved = participationRepository.save(participation);
        return ResponseEntity.ok(toMap(saved));
    }

    // GET /participations/{userId} — client's reservations
    @GetMapping("/participations/{userId}")
    public List<Map<String, Object>> getByClient(@PathVariable Long userId) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Participation p : participationRepository.findByClientID(userId)) {
            result.add(toMap(p));
        }
        return result;
    }

    // GET /participationDriver/{covoiturageId} — driver sees who booked their trip
    @GetMapping("/participationDriver/{covoiturageId}")
    public List<Map<String, Object>> getByCarpooling(@PathVariable Long covoiturageId) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Participation p : participationRepository.findByCarpoolingID(covoiturageId)) {
            result.add(toMap(p));
        }
        return result;
    }

    // PUT /participationDriver/{id}?etat=2 — driver accepts
    @PutMapping("/participationDriver/{id}")
    public ResponseEntity<Map<String, Object>> updateEtat(
            @PathVariable Long id,
            @RequestParam int etat) {
        return participationRepository.findById(id).map(p -> {
            p.setEtat(etat);
            participationRepository.save(p);
            return ResponseEntity.ok(toMap(p));
        }).orElse(ResponseEntity.notFound().build());
    }

    // DELETE /participation/{id} — driver rejects / client cancels
    @DeleteMapping("/participation/{id}")
    public ResponseEntity<Void> deleteParticipation(@PathVariable Long id) {
        participationRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    // GET /p/participants/cov/{covoiturageId} — admin sees participants
    @GetMapping("/p/participants/cov/{covoiturageId}")
    public List<Map<String, Object>> getParticipantsForCovoiturage(@PathVariable Long covoiturageId) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Participation p : participationRepository.findByCarpoolingID(covoiturageId)) {
            result.add(toMap(p));
        }
        return result;
    }

    // Stub for email sending (called from ReservationDriverAdapter)
    @PostMapping("/driver/SendEmail")
    public ResponseEntity<String> sendEmail(
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String nameClient,
            @RequestParam(required = false) Long idCovoiturage) {
        return ResponseEntity.ok("Email sent");
    }

    private Map<String, Object> toMap(Participation p) {
        Map<String, Object> map = new HashMap<>();
        map.put("participationID", String.valueOf(p.getId()));
        map.put("clientID", p.getClientID());
        map.put("carpoolingID", p.getCarpoolingID());
        map.put("etat", p.getEtat());
        return map;
    }
}
