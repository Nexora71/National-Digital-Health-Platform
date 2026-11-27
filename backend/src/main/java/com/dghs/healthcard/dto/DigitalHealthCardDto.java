package com.dghs.healthcard.dto;

import java.time.LocalDate;
import java.util.UUID;

public class DigitalHealthCardDto {
    private UUID patientId;
    private String healthId;
    private String fullName;
    private LocalDate dateOfBirth;
    private String gender;
    private String bloodGroup;
    private String nidMasked;
    private String emergencyContact;
    private String cardToken;
    private String qrCodeContent;
    private String status;

    // Extended Step 1 & Step 11 info for rich Health Card & Dashboard view
    private String phone;
    private String address;
    private String fatherName;
    private String motherName;
    private String spouseName;
    private String maritalStatus;
    private String email;
    private String occupation;
    private String educationLevel;
    private String religion;
    private String permanentAddress;
    private String villageOrMohalla;
    private String unionOrWard;
    private String upazilaOrThana;
    private String district;
    private String division;
    private String registrationNumber;
    private String dataEnteredBy;
    private String verifiedBy;
    private Boolean anonymizedResearchConsent;

    public DigitalHealthCardDto() {}

    public DigitalHealthCardDto(UUID patientId, String healthId, String fullName, LocalDate dateOfBirth,
                                String gender, String bloodGroup, String nidMasked, String emergencyContact,
                                String cardToken, String qrCodeContent, String status) {
        this.patientId = patientId;
        this.healthId = healthId;
        this.fullName = fullName;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.bloodGroup = bloodGroup;
        this.nidMasked = nidMasked;
        this.emergencyContact = emergencyContact;
        this.cardToken = cardToken;
        this.qrCodeContent = qrCodeContent;
        this.status = status;
    }

    public static DigitalHealthCardDtoBuilder builder() { return new DigitalHealthCardDtoBuilder(); }

    public static class DigitalHealthCardDtoBuilder {
        private UUID patientId;
        private String healthId;
        private String fullName;
        private LocalDate dateOfBirth;
        private String gender;
        private String bloodGroup;
        private String nidMasked;
        private String emergencyContact;
        private String cardToken;
        private String qrCodeContent;
        private String status;

        public DigitalHealthCardDtoBuilder patientId(UUID patientId) { this.patientId = patientId; return this; }
        public DigitalHealthCardDtoBuilder healthId(String healthId) { this.healthId = healthId; return this; }
        public DigitalHealthCardDtoBuilder fullName(String fullName) { this.fullName = fullName; return this; }
        public DigitalHealthCardDtoBuilder dateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; return this; }
        public DigitalHealthCardDtoBuilder gender(String gender) { this.gender = gender; return this; }
        public DigitalHealthCardDtoBuilder bloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; return this; }
        public DigitalHealthCardDtoBuilder nidMasked(String nidMasked) { this.nidMasked = nidMasked; return this; }
        public DigitalHealthCardDtoBuilder emergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; return this; }
        public DigitalHealthCardDtoBuilder cardToken(String cardToken) { this.cardToken = cardToken; return this; }
        public DigitalHealthCardDtoBuilder qrCodeContent(String qrCodeContent) { this.qrCodeContent = qrCodeContent; return this; }
        public DigitalHealthCardDtoBuilder status(String status) { this.status = status; return this; }
        public DigitalHealthCardDto build() {
            return new DigitalHealthCardDto(patientId, healthId, fullName, dateOfBirth, gender, bloodGroup, nidMasked, emergencyContact, cardToken, qrCodeContent, status);
        }
    }

    public UUID getPatientId() { return patientId; }
    public void setPatientId(UUID patientId) { this.patientId = patientId; }
    public String getHealthId() { return healthId; }
    public void setHealthId(String healthId) { this.healthId = healthId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }
    public String getNidMasked() { return nidMasked; }
    public void setNidMasked(String nidMasked) { this.nidMasked = nidMasked; }
    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }
    public String getCardToken() { return cardToken; }
    public void setCardToken(String cardToken) { this.cardToken = cardToken; }
    public String getQrCodeContent() { return qrCodeContent; }
    public void setQrCodeContent(String qrCodeContent) { this.qrCodeContent = qrCodeContent; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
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
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public String getDataEnteredBy() { return dataEnteredBy; }
    public void setDataEnteredBy(String dataEnteredBy) { this.dataEnteredBy = dataEnteredBy; }
    public String getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(String verifiedBy) { this.verifiedBy = verifiedBy; }
    public Boolean getAnonymizedResearchConsent() { return anonymizedResearchConsent; }
    public void setAnonymizedResearchConsent(Boolean anonymizedResearchConsent) { this.anonymizedResearchConsent = anonymizedResearchConsent; }
}
