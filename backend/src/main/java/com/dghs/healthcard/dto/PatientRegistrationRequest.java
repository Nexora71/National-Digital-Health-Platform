package com.dghs.healthcard.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class PatientRegistrationRequest {
    @NotBlank(message = "Full name is required")
    private String fullName;

    @NotNull(message = "Date of birth is required")
    private LocalDate dateOfBirth;

    @NotBlank(message = "Gender is required")
    private String gender;

    @NotBlank(message = "Phone number is required")
    private String phone;

    private String nid;
    private String bloodGroup;
    private String emergencyContact;
    private String address;

    // Step 1: Extended Demographics
    private String fatherName;
    private String motherName;
    private String spouseName;
    private String maritalStatus;
    private String email;
    private String occupation;
    private String educationLevel;
    private String religion;

    // Step 1: Bangladesh Address Hierarchy
    private String permanentAddress;
    private String villageOrMohalla;
    private String unionOrWard;
    private String upazilaOrThana;
    private String district;
    private String division;

    // Step 1: Structured Emergency Contact
    private String emergencyContactName;
    private String emergencyContactRelation;
    private String emergencyContactPhone;
    private String emergencyContactAddress;

    // Step 11: Consent, Privacy & Office Verification
    private Boolean infoAccuracyConfirmed;
    private Boolean ehrStorageConsent;
    private Boolean clinicalAccessConsent;
    private Boolean anonymizedResearchConsent;
    private String dataEnteredBy;
    private String verifiedBy;
    private String registrationNumber;

    public PatientRegistrationRequest() {}

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getNid() { return nid; }
    public void setNid(String nid) { this.nid = nid; }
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
}
