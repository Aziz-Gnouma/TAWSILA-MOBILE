package com.exp.companyservice;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ParticipationRepository extends JpaRepository<Participation, Long> {
    List<Participation> findByClientID(Long clientID);
    List<Participation> findByCarpoolingID(Long carpoolingID);
}
