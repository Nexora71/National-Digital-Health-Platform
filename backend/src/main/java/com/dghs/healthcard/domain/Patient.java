package com.dghs.healthcard.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "patients")
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String fullName;

    @Column(nullable = false)
    private LocalDate dateOfBirth;

    @Column(nullable = false, length = 20)
    private String gender;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(length = 50)
    private String nidMasked;

    @Column(length = 10)
    private String bloodGroup;

    @Column(length = 150)
    private String emergencyContact;

    @Column(length = 255)
    private String address;

    // Step 1: Extended Demographics (Patient Registration & EHR Form)
    @Column(length = 150)
    private String fatherName;

    @Column(length = 150)
    private String motherName;

    @Column(length = 150)
    private String spouseName;

    @Column(length = 40)
    private String maritalStatus;

    @Column(length = 120)
    private String email;

    @Column(length = 100)
    private String occupation;

    @Column(length = 80)
    private String educationLevel;

    @Column(length = 50)
    private String religion;

    // Step 1: Bangladesh Address Hierarchy
    @Column(length = 255)
    private String permanentAddress;

    @Column(length = 120)
    private String villageOrMohalla;

    @Column(length = 120)
    private String unionOrWard;

    @Column(length = 120)
    private String upazilaOrThana;

    @Column(length = 100)
    private String district;

    @Column(length = 100)
    private String division;

    // Step 1: Structured Emergency Contact
    @Column(length = 150)
    private String emergencyContactName;

    @Column(length = 80)
    private String emergencyContactRelation;

    @Column(length = 30)
    private String emergencyContactPhone;

    @Column(length = 255)
    private String emergencyContactAddress;

    // Step 11: Consent, Privacy & Office Verification
    private Boolean infoAccuracyConfirmed = true;
    private Boolean ehrStorageConsent = true;
    private Boolean clinicalAccessConsent = true;
    private Boolean anonymizedResearchConsent = false;

    @Column(length = 120)
    private String dataEnteredBy;

    @Column(length = 120)
    private String verifiedBy;

    @Column(length = 60)
    private String registrationNumber;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Patient() {}

    public Patient(UUID id, String fullName, LocalDate dateOfBirth, String gender, String phone,
                   String nidMasked, String bloodGroup, String emergencyContact, String address, LocalDateTime createdAt) {
        this.id = id;
        this.fullName = fullName;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.phone = phone;
        this.nidMasked = nidMasked;
        this.bloodGroup = bloodGroup;
        this.emergencyContact = emergencyContact;
        this.address = address;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    public static PatientBuilder builder() { return new PatientBuilder(); }

    public static class PatientBuilder {
        private UUID id;
        private String fullName;
        private LocalDate dateOfBirth;
        private String gender;
        private String phone;
        private String nidMasked;
        private String bloodGroup;
        private String emergencyContact;
        private String address;
        private LocalDateTime createdAt = LocalDateTime.now();

        public PatientBuilder id(UUID id) { this.id = id; return this; }
        public PatientBuilder fullName(String fullName) { this.fullName = fullName; return this; }
        public PatientBuilder dateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; return this; }
        public PatientBuilder gender(String gender) { this.gender = gender; return this; }
        public PatientBuilder phone(String phone) { this.phone = phone; return this; }
        public PatientBuilder nidMasked(String nidMasked) { this.nidMasked = nidMasked; return this; }
        public PatientBuilder bloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; return this; }
        public PatientBuilder emergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; return this; }
        public PatientBuilder address(String address) { this.address = address; return this; }
        public PatientBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Patient build() {
            return new Patient(id, fullName, dateOfBirth, gender, phone, nidMasked, bloodGroup, emergencyContact, address, createdAt);
        }
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getNidMasked() { return nidMasked; }
    public void setNidMasked(String nidMasked) { this.nidMasked = nidMasked; }
    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }
    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getFatherName() { return fatherName; }
    public void setFatherName(String fatherName) { this.fatherName = fatherName; }
    public String getMotherName() { return motherName; }
    public void setMotherName(String motherName) { this.motherName = motherName; }
    public String getSpouseName() { return spouseName; }
    public void setSpouseName(String spouseName) { this.spouseName = spouseName; }
    public String getMaritalStatus() { return maritalStatus; }
    public void setMaritalStatus(String maritalStatus) { this.maritalStatus = maritalStatus; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getOccupation() { return occupation; }
    public void setOccupation(String occupation) { this.occupation = occupation; }
    public String getEducationLevel() { return educationLevel; }
    public void setEducationLevel(String educationLevel) { this.educationLevel = educationLevel; }
    public String getReligion() { return religion; }
    public void setReligion(String religion) { this.religion = religion; }
    public String getPermanentAddress() { return permanentAddress; }
    public void setPermanentAddress(String permanentAddress) { this.permanentAddress = permanentAddress; }
    public String getVillageOrMohalla() { return villageOrMohalla; }
    public void setVillageOrMohalla(String villageOrMohalla) { this.villageOrMohalla = villageOrMohalla; }
    public String getUnionOrWard() { return unionOrWard; }
    public void setUnionOrWard(String unionOrWard) { this.unionOrWard = unionOrWard; }
    public String getUpazilaOrThana() { return upazilaOrThana; }
    public void setUpazilaOrThana(String upazilaOrThana) { this.upazilaOrThana = upazilaOrThana; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getDivision() { return division; }
    public void setDivision(String division) { this.division = division; }
    public String getEmergencyContactName() { return emergencyContactName; }
    public void setEmergencyContactName(String emergencyContactName) { this.emergencyContactName = emergencyContactName; }
    public String getEmergencyContactRelation() { return emergencyContactRelation; }
    public void setEmergencyContactRelation(String emergencyContactRelation) { this.emergencyContactRelation = emergencyContactRelation; }
    public String getEmergencyContactPhone() { return emergencyContactPhone; }
    public void setEmergencyContactPhone(String emergencyContactPhone) { this.emergencyContactPhone = emergencyContactPhone; }
    public String getEmergencyContactAddress() { return emergencyContactAddress; }
    public void setEmergencyContactAddress(String emergencyContactAddress) { this.emergencyContactAddress = emergencyContactAddress; }
    public Boolean getInfoAccuracyConfirmed() { return infoAccuracyConfirmed; }
    public void setInfoAccuracyConfirmed(Boolean infoAccuracyConfirmed) { this.infoAccuracyConfirmed = infoAccuracyConfirmed; }
    public Boolean getEhrStorageConsent() { return ehrStorageConsent; }
    public void setEhrStorageConsent(Boolean ehrStorageConsent) { this.ehrStorageConsent = ehrStorageConsent; }
    public Boolean getClinicalAccessConsent() { return clinicalAccessConsent; }
    public void setClinicalAccessConsent(Boolean clinicalAccessConsent) { this.clinicalAccessConsent = clinicalAccessConsent; }
    public Boolean getAnonymizedResearchConsent() { return anonymizedResearchConsent; }
    public void setAnonymizedResearchConsent(Boolean anonymizedResearchConsent) { this.anonymizedResearchConsent = anonymizedResearchConsent; }
    public String getDataEnteredBy() { return dataEnteredBy; }
    public void setDataEnteredBy(String dataEnteredBy) { this.dataEnteredBy = dataEnteredBy; }
    public String getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(String verifiedBy) { this.verifiedBy = verifiedBy; }
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
