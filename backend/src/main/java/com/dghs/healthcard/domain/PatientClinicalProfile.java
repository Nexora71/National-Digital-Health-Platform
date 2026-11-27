package com.dghs.healthcard.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "patient_clinical_profiles")
public class PatientClinicalProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false, unique = true)
    private Patient patient;

    // JSON serialized structured EHR profile (Steps 3 baseline vitals, 4 medical/family/lifestyle/OBGYN history, 5 allergies & meds, 6 immunizations)
    @Column(columnDefinition = "TEXT")
    private String profileJson;

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    public PatientClinicalProfile() {}

    public PatientClinicalProfile(Patient patient, String profileJson) {
        this.patient = patient;
        this.profileJson = profileJson;
        this.updatedAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }
    public String getProfileJson() { return profileJson; }
    public void setProfileJson(String profileJson) { this.profileJson = profileJson; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
