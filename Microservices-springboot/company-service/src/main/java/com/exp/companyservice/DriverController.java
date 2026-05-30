package com.exp.companyservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/driver")
public class DriverController {

    @Autowired
    private CovoiturageRepository covoiturageRepository;

    @GetMapping("/covoiturages")
    public List<Covoiturage> getAllCovoiturages() {
        return covoiturageRepository.findAll();
    }

    @PostMapping("/covoiturages")
    public Covoiturage createCovoiturage(@RequestBody Covoiturage covoiturage) {
        return covoiturageRepository.save(covoiturage);
    }

    @GetMapping("/covoiturages/{id}")
    public ResponseEntity<Covoiturage> getById(@PathVariable Long id) {
        return covoiturageRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/covoiturages/{id}")
    public ResponseEntity<Map<String, Boolean>> deleteCovoiturage(@PathVariable Long id) {
        covoiturageRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("deleted", true));
    }

    // GET /driver/covsddd/?depart=...&destination=...&date=...
    @GetMapping("/covsddd/")
    public List<Covoiturage> getFilteredCovoiturages(
            @RequestParam(defaultValue = "") String depart,
            @RequestParam(defaultValue = "") String destination,
            @RequestParam(defaultValue = "") String date) {
        if (depart.isEmpty() && destination.isEmpty() && date.isEmpty()) {
            return covoiturageRepository.findAll();
        }
        return covoiturageRepository
                .findByDepartContainingIgnoreCaseAndDestinationContainingIgnoreCaseAndDate(
                        depart, destination, date);
    }

    // GET /driver/covoituragesDriver/{userid}
    @GetMapping("/covoituragesDriver/{userid}")
    public List<Covoiturage> getCovoituragesByDriver(@PathVariable Long userid) {
        return covoiturageRepository.findByDriver(userid);
    }
}
