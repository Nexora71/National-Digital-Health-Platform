package com.dghs.healthcard.repository;

import com.dghs.healthcard.domain.PatientClinicalProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PatientClinicalProfileRepository extends JpaRepository<PatientClinicalProfile, UUID> {
    Optional<PatientClinicalProfile> findByPatientId(UUID patientId);
}
