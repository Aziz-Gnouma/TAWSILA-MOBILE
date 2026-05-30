package com.exp.companyservice;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.stereotype.Repository;

@Repository
public interface CovoiturageRepository extends JpaRepository<Covoiturage, Long> {
    java.util.List<Covoiturage> findByDepartContainingIgnoreCaseAndDestinationContainingIgnoreCaseAndDate(
            String depart, String destination, String date);
    java.util.List<Covoiturage> findByDriver(Long driver);
}