package com.dghs.healthcard.service;

import com.dghs.healthcard.domain.HealthIdentifier;
import com.dghs.healthcard.domain.Patient;
import com.dghs.healthcard.domain.PatientClinicalProfile;
import com.dghs.healthcard.dto.DigitalHealthCardDto;
import com.dghs.healthcard.dto.PatientEhrProfileDto;
import com.dghs.healthcard.dto.PatientRegistrationRequest;
import com.dghs.healthcard.repository.HealthIdentifierRepository;
import com.dghs.healthcard.repository.PatientClinicalProfileRepository;
import com.dghs.healthcard.repository.PatientRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

@Service
public class PatientService {
    private final PatientRepository patientRepository;
    private final HealthIdentifierRepository healthIdentifierRepository;
    private final PatientClinicalProfileRepository clinicalProfileRepository;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    public PatientService(PatientRepository patientRepository,
                          HealthIdentifierRepository healthIdentifierRepository,
                          PatientClinicalProfileRepository clinicalProfileRepository,
                          AuditService auditService,
                          ObjectMapper objectMapper) {
        this.patientRepository = patientRepository;
        this.healthIdentifierRepository = healthIdentifierRepository;
        this.clinicalProfileRepository = clinicalProfileRepository;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public DigitalHealthCardDto registerPatient(PatientRegistrationRequest request) {
        String maskedNid = maskNid(request.getNid());

        String composedEmergency = request.getEmergencyContact();
        if ((composedEmergency == null || composedEmergency.isBlank()) && request.getEmergencyContactName() != null) {
            composedEmergency = String.format("%s (%s: %s)",
                    request.getEmergencyContactPhone() != null ? request.getEmergencyContactPhone() : "",
                    request.getEmergencyContactRelation() != null ? request.getEmergencyContactRelation() : "Relative",
                    request.getEmergencyContactName()).trim();
        }

        String composedAddress = request.getAddress();
        if ((composedAddress == null || composedAddress.isBlank()) && request.getDistrict() != null) {
            composedAddress = String.join(", ",
                    java.util.stream.Stream.of(request.getVillageOrMohalla(), request.getUpazilaOrThana(), request.getDistrict(), request.getDivision())
                            .filter(s -> s != null && !s.isBlank())
                            .toList());
        }

        Patient patient = Patient.builder()
                .fullName(request.getFullName())
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .phone(request.getPhone())
                .nidMasked(maskedNid)
                .bloodGroup(request.getBloodGroup())
                .emergencyContact(composedEmergency)
                .address(composedAddress)
                .createdAt(LocalDateTime.now())
                .build();

        patient.setFatherName(request.getFatherName());
        patient.setMotherName(request.getMotherName());
        patient.setSpouseName(request.getSpouseName());
        patient.setMaritalStatus(request.getMaritalStatus());
        patient.setEmail(request.getEmail());
        patient.setOccupation(request.getOccupation());
        patient.setEducationLevel(request.getEducationLevel());
        patient.setReligion(request.getReligion());
        patient.setPermanentAddress(request.getPermanentAddress());
        patient.setVillageOrMohalla(request.getVillageOrMohalla());
        patient.setUnionOrWard(request.getUnionOrWard());
        patient.setUpazilaOrThana(request.getUpazilaOrThana());
        patient.setDistrict(request.getDistrict());
        patient.setDivision(request.getDivision());
        patient.setEmergencyContactName(request.getEmergencyContactName());
        patient.setEmergencyContactRelation(request.getEmergencyContactRelation());
        patient.setEmergencyContactPhone(request.getEmergencyContactPhone());
        patient.setEmergencyContactAddress(request.getEmergencyContactAddress());
        patient.setInfoAccuracyConfirmed(request.getInfoAccuracyConfirmed() != null ? request.getInfoAccuracyConfirmed() : true);
        patient.setEhrStorageConsent(request.getEhrStorageConsent() != null ? request.getEhrStorageConsent() : true);
        patient.setClinicalAccessConsent(request.getClinicalAccessConsent() != null ? request.getClinicalAccessConsent() : true);
        patient.setAnonymizedResearchConsent(request.getAnonymizedResearchConsent() != null ? request.getAnonymizedResearchConsent() : false);
        patient.setDataEnteredBy(request.getDataEnteredBy());
        patient.setVerifiedBy(request.getVerifiedBy());

        String regNo = request.getRegistrationNumber();
        if (regNo == null || regNo.isBlank()) {
            regNo = "REG-2026-" + (10000 + new Random().nextInt(90000));
        }
        patient.setRegistrationNumber(regNo);

        patient = patientRepository.save(patient);

        String healthId = generateUniqueHealthId();
        String cardToken = "HC-" + UUID.randomUUID().toString();

        HealthIdentifier identifier = HealthIdentifier.builder()
                .patient(patient)
                .identifierValue(healthId)
                .cardToken(cardToken)
                .status("ACTIVE")
                .issuedAt(LocalDateTime.now())
                .build();

        healthIdentifierRepository.save(identifier);

        // Initialize empty default EHR profile for new patient
        saveClinicalProfileInternal(patient, createDefaultProfile());

        auditService.logAccess(
                patient.getId(),
                "REGISTRAR",
                request.getDataEnteredBy() != null && !request.getDataEnteredBy().isBlank() ? request.getDataEnteredBy() : "DGHS Registration Desk",
                null,
                "PATIENT_REGISTRATION",
                "Registered patient and issued National Digital Health Card (" + healthId + ")"
        );

        return mapToCardDto(patient, identifier);
    }

    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    public List<DigitalHealthCardDto> getAllCards() {
        return healthIdentifierRepository.findAll().stream()
                .map(ident -> mapToCardDto(ident.getPatient(), ident))
                .toList();
    }

    public Optional<DigitalHealthCardDto> getCardByPatientId(UUID patientId) {
        return healthIdentifierRepository.findByPatientId(patientId)
                .map(ident -> mapToCardDto(ident.getPatient(), ident));
    }

    public Optional<DigitalHealthCardDto> getCardByToken(String cardToken) {
        return healthIdentifierRepository.findByCardToken(cardToken)
                .map(ident -> mapToCardDto(ident.getPatient(), ident));
    }

    public Optional<DigitalHealthCardDto> getCardByHealthId(String healthId) {
        return healthIdentifierRepository.findByIdentifierValue(healthId)
                .map(ident -> mapToCardDto(ident.getPatient(), ident));
    }

    public PatientEhrProfileDto getPatientProfile(UUID patientId) {
        patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found: " + patientId));

        return clinicalProfileRepository.findByPatientId(patientId)
                .map(entity -> {
                    try {
                        PatientEhrProfileDto dto = objectMapper.readValue(entity.getProfileJson(), PatientEhrProfileDto.class);
                        dto.setUpdatedAt(entity.getUpdatedAt().toString());
                        return dto;
                    } catch (Exception e) {
                        return createDefaultProfile();
                    }
                })
                .orElseGet(this::createDefaultProfile);
    }

    @Transactional
    public PatientEhrProfileDto updatePatientProfile(UUID patientId, PatientEhrProfileDto profileDto, String actorName) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found: " + patientId));

        // Auto-calculate BMI if weight & height provided
        if (profileDto.getLatestVitals() != null
                && profileDto.getLatestVitals().getWeightKg() != null
                && profileDto.getLatestVitals().getHeightCm() != null
                && profileDto.getLatestVitals().getHeightCm() > 0) {
            double hMeters = profileDto.getLatestVitals().getHeightCm() / 100.0;
            double bmi = Math.round((profileDto.getLatestVitals().getWeightKg() / (hMeters * hMeters)) * 10.0) / 10.0;
            profileDto.getLatestVitals().setBmi(bmi);
        }

        PatientClinicalProfile saved = saveClinicalProfileInternal(patient, profileDto);
        profileDto.setUpdatedAt(saved.getUpdatedAt().toString());

        auditService.logAccess(
                patientId,
                "CLINICIAN",
                actorName != null && !actorName.isBlank() ? actorName : "Clinical Intake Officer",
                null,
                "UPDATE_EHR_PROFILE",
                "Updated patient vitals, medical history, allergies, and immunization records"
        );

        return profileDto;
    }

    @Transactional
    public void syncVitalsFromEncounter(Patient patient, PatientEhrProfileDto.VitalSignsDto vitals) {
        if (vitals == null) return;
        PatientEhrProfileDto profile = getPatientProfile(patient.getId());
        profile.setLatestVitals(vitals);
        saveClinicalProfileInternal(patient, profile);
    }

    private PatientClinicalProfile saveClinicalProfileInternal(Patient patient, PatientEhrProfileDto profileDto) {
        try {
            String json = objectMapper.writeValueAsString(profileDto);
            PatientClinicalProfile entity = clinicalProfileRepository.findByPatientId(patient.getId())
                    .orElseGet(() -> new PatientClinicalProfile(patient, json));
            entity.setProfileJson(json);
            entity.setUpdatedAt(LocalDateTime.now());
            return clinicalProfileRepository.save(entity);
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize patient EHR profile", e);
        }
    }

    public PatientEhrProfileDto createDefaultProfile() {
        PatientEhrProfileDto dto = new PatientEhrProfileDto();
        dto.setChronicIllnesses(List.of(
                new PatientEhrProfileDto.ChronicIllnessItem("ডায়াবেটিস (Diabetes)", false, ""),
                new PatientEhrProfileDto.ChronicIllnessItem("উচ্চ রক্তচাপ (Hypertension)", false, ""),
                new PatientEhrProfileDto.ChronicIllnessItem("হৃদরোগ (Heart Disease)", false, ""),
                new PatientEhrProfileDto.ChronicIllnessItem("হাঁপানি / শ্বাসতন্ত্রের রোগ (Asthma / COPD)", false, ""),
                new PatientEhrProfileDto.ChronicIllnessItem("কিডনি রোগ (Kidney Disease)", false, ""),
                new PatientEhrProfileDto.ChronicIllnessItem("লিভার রোগ (Liver Disease)", false, ""),
                new PatientEhrProfileDto.ChronicIllnessItem("যক্ষ্মা (Tuberculosis)", false, ""),
                new PatientEhrProfileDto.ChronicIllnessItem("স্ট্রোক (Stroke)", false, ""),
                new PatientEhrProfileDto.ChronicIllnessItem("ক্যান্সার (Cancer)", false, ""),
                new PatientEhrProfileDto.ChronicIllnessItem("থাইরয়েড রোগ (Thyroid)", false, ""),
                new PatientEhrProfileDto.ChronicIllnessItem("মানসিক স্বাস্থ্য সমস্যা (Mental Health)", false, ""),
                new PatientEhrProfileDto.ChronicIllnessItem("ডেঙ্গু / ম্যালেরিয়া (Prior Dengue/Malaria)", false, "")
        ));
        dto.setFamilyHistories(List.of(
                new PatientEhrProfileDto.FamilyHistoryItem("পিতা (Father)", false, false, false, false, ""),
                new PatientEhrProfileDto.FamilyHistoryItem("মাতা (Mother)", false, false, false, false, ""),
                new PatientEhrProfileDto.FamilyHistoryItem("ভাই/বোন (Siblings)", false, false, false, false, ""),
                new PatientEhrProfileDto.FamilyHistoryItem("সন্তান (Children)", false, false, false, false, "")
        ));
        dto.setAllergies(List.of(
                new PatientEhrProfileDto.AllergyItem("ওষুধে অ্যালার্জি (Drug Allergy)", false, ""),
                new PatientEhrProfileDto.AllergyItem("খাবারে অ্যালার্জি (Food Allergy)", false, ""),
                new PatientEhrProfileDto.AllergyItem("ধুলা/পরাগ/অন্যান্য (Dust/Pollen/Other)", false, "")
        ));
        dto.setImmunizations(List.of(
                new PatientEhrProfileDto.ImmunizationItem("BCG", false, "", 1),
                new PatientEhrProfileDto.ImmunizationItem("পোলিও (Polio / OPV)", false, "", 3),
                new PatientEhrProfileDto.ImmunizationItem("পেন্টাভ্যালেন্ট (DPT-HepB-Hib)", false, "", 3),
                new PatientEhrProfileDto.ImmunizationItem("PCV (নিউমোকক্কাল)", false, "", 3),
                new PatientEhrProfileDto.ImmunizationItem("হাম-রুবেলা (MR)", false, "", 2),
                new PatientEhrProfileDto.ImmunizationItem("টিটেনাস (TT/Td)", false, "", 2),
                new PatientEhrProfileDto.ImmunizationItem("হেপাটাইটিস বি (Hepatitis B)", false, "", 3),
                new PatientEhrProfileDto.ImmunizationItem("কোভিড-১৯ (COVID-19)", false, "", 2)
        ));
        return dto;
    }

    public DigitalHealthCardDto mapToCardDto(Patient patient, HealthIdentifier identifier) {
        DigitalHealthCardDto dto = DigitalHealthCardDto.builder()
                .patientId(patient.getId())
                .healthId(identifier.getIdentifierValue())
                .fullName(patient.getFullName())
                .dateOfBirth(patient.getDateOfBirth())
                .gender(patient.getGender())
                .bloodGroup(patient.getBloodGroup())
                .nidMasked(patient.getNidMasked())
                .emergencyContact(patient.getEmergencyContact())
                .cardToken(identifier.getCardToken())
                .qrCodeContent("dghs-healthcard://verify?token=" + identifier.getCardToken())
                .status(identifier.getStatus())
                .build();

        dto.setPhone(patient.getPhone());
        dto.setAddress(patient.getAddress());
        dto.setFatherName(patient.getFatherName());
        dto.setMotherName(patient.getMotherName());
        dto.setSpouseName(patient.getSpouseName());
        dto.setMaritalStatus(patient.getMaritalStatus());
        dto.setEmail(patient.getEmail());
        dto.setOccupation(patient.getOccupation());
        dto.setEducationLevel(patient.getEducationLevel());
        dto.setReligion(patient.getReligion());
        dto.setPermanentAddress(patient.getPermanentAddress());
        dto.setVillageOrMohalla(patient.getVillageOrMohalla());
        dto.setUnionOrWard(patient.getUnionOrWard());
        dto.setUpazilaOrThana(patient.getUpazilaOrThana());
        dto.setDistrict(patient.getDistrict());
        dto.setDivision(patient.getDivision());
        dto.setRegistrationNumber(patient.getRegistrationNumber());
        dto.setDataEnteredBy(patient.getDataEnteredBy());
        dto.setVerifiedBy(patient.getVerifiedBy());
        dto.setAnonymizedResearchConsent(patient.getAnonymizedResearchConsent());

        return dto;
    }

    private String generateUniqueHealthId() {
        Random random = new Random();
        int num = 100000 + random.nextInt(900000);
        return "HID-2026-" + num;
    }

    private String maskNid(String nid) {
        if (nid == null || nid.trim().isEmpty()) {
            return "N/A";
        }
        String clean = nid.trim();
        if (clean.length() <= 4) {
            return "***-" + clean;
        }
        return "***-***-" + clean.substring(clean.length() - 4);
    }
}
