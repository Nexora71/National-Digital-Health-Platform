package com.dghs.healthcard.config;

import com.dghs.healthcard.domain.*;
import com.dghs.healthcard.dto.PatientEhrProfileDto;
import com.dghs.healthcard.repository.*;
import com.dghs.healthcard.service.PatientService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final HospitalRepository hospitalRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final HealthIdentifierRepository healthIdentifierRepository;
    private final EncounterRepository encounterRepository;
    private final ConditionRepository conditionRepository;
    private final MedicationRepository medicationRepository;
    private final DiagnosticReportRepository diagnosticReportRepository;
    private final AccessLogRepository accessLogRepository;
    private final PatientService patientService;

    public DataInitializer(HospitalRepository hospitalRepository, DoctorRepository doctorRepository,
                           PatientRepository patientRepository, HealthIdentifierRepository healthIdentifierRepository,
                           EncounterRepository encounterRepository, ConditionRepository conditionRepository,
                           MedicationRepository medicationRepository, DiagnosticReportRepository diagnosticReportRepository,
                           AccessLogRepository accessLogRepository, PatientService patientService) {
        this.hospitalRepository = hospitalRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.healthIdentifierRepository = healthIdentifierRepository;
        this.encounterRepository = encounterRepository;
        this.conditionRepository = conditionRepository;
        this.medicationRepository = medicationRepository;
        this.diagnosticReportRepository = diagnosticReportRepository;
        this.accessLogRepository = accessLogRepository;
        this.patientService = patientService;
    }

    @Override
    public void run(String... args) {
        if (hospitalRepository.count() > 0) {
            log.info("Database already seeded with demo data.");
            return;
        }

        log.info("Seeding National Digital Health Card demo data...");

        // 1. Seed Participating Hospitals
        Hospital dmch = hospitalRepository.save(Hospital.builder()
                .code("DMCH-01")
                .name("Dhaka Medical College Hospital (Hospital A)")
                .facilityType("Tertiary Government Hospital")
                .district("Dhaka")
                .build());

        Hospital cmch = hospitalRepository.save(Hospital.builder()
                .code("CMCH-02")
                .name("Chittagong Medical College Hospital (Hospital B)")
                .facilityType("Tertiary Government Hospital")
                .district("Chittagong")
                .build());

        hospitalRepository.save(Hospital.builder()
                .code("BSH-03")
                .name("Bangabandhu Sheikh Mujib Medical University (BSMMU)")
                .facilityType("Specialized University Hospital")
                .district("Dhaka")
                .build());

        // 2. Seed Doctors
        Doctor drAnisur = doctorRepository.save(Doctor.builder()
                .hospital(dmch)
                .bmdcRegNumber("A-54912")
                .fullName("Prof. Dr. Anisur Rahman")
                .specialty("Internal Medicine & Cardiology")
                .email("dr.anisur@dmch.gov.bd")
                .build());

        doctorRepository.save(Doctor.builder()
                .hospital(cmch)
                .bmdcRegNumber("A-68201")
                .fullName("Dr. Fahmida Sultana")
                .specialty("General Medicine & Diabetology")
                .email("dr.fahmida@cmch.gov.bd")
                .build());

        // 3. Seed Synthetic Patient (Rahim Uddin) with Step 1 & Step 11 EHR Demographics
        Patient rahim = Patient.builder()
                .fullName("Rahim Uddin")
                .dateOfBirth(LocalDate.of(1985, 6, 15))
                .gender("Male")
                .phone("01711-234567")
                .nidMasked("***-***-5421")
                .bloodGroup("O+")
                .emergencyContact("01819-876543 (Wife: Salma Begum)")
                .address("Sector 4, Uttara, Dhaka")
                .createdAt(LocalDateTime.now().minusDays(10))
                .build();

        rahim.setFatherName("Md. Abdul Karim");
        rahim.setMotherName("Mrs. Rasheda Begum");
        rahim.setSpouseName("Salma Begum");
        rahim.setMaritalStatus("Married");
        rahim.setEmail("rahim.uddin@example.com");
        rahim.setOccupation("Government School Teacher");
        rahim.setEducationLevel("Graduate / Above");
        rahim.setReligion("Islam");
        rahim.setPermanentAddress("House 18, Village: Shibpur, Narsingdi");
        rahim.setVillageOrMohalla("Sector 4, Road 12");
        rahim.setUnionOrWard("Ward 01");
        rahim.setUpazilaOrThana("Uttara East");
        rahim.setDistrict("Dhaka");
        rahim.setDivision("Dhaka");
        rahim.setEmergencyContactName("Salma Begum");
        rahim.setEmergencyContactRelation("Spouse (Wife)");
        rahim.setEmergencyContactPhone("01819-876543");
        rahim.setEmergencyContactAddress("Sector 4, Uttara, Dhaka");
        rahim.setInfoAccuracyConfirmed(true);
        rahim.setEhrStorageConsent(true);
        rahim.setClinicalAccessConsent(true);
        rahim.setAnonymizedResearchConsent(true);
        rahim.setDataEnteredBy("Md. Tariqul Islam (EHR Registrar)");
        rahim.setVerifiedBy("Dr. Anisur Rahman");
        rahim.setRegistrationNumber("REG-2026-88421");
        rahim = patientRepository.save(rahim);

        // 4. Seed Digital Health Card & Identifier
        String cardToken = "HC-DEMO-RAHIM-2026-X88";
        healthIdentifierRepository.save(HealthIdentifier.builder()
                .patient(rahim)
                .identifierValue("HID-2026-884219")
                .cardToken(cardToken)
                .status("ACTIVE")
                .issuedAt(LocalDateTime.now().minusDays(10))
                .build());

        // 4b. Seed Longitudinal Clinical Profile (Steps 3-6)
        PatientEhrProfileDto profile = patientService.createDefaultProfile();
        PatientEhrProfileDto.VitalSignsDto vitals = new PatientEhrProfileDto.VitalSignsDto();
        vitals.setTemperature(98.6);
        vitals.setTemperatureUnit("°F");
        vitals.setBloodPressureSystolic(145);
        vitals.setBloodPressureDiastolic(92);
        vitals.setPulseRate(78);
        vitals.setRespiratoryRate(18);
        vitals.setSpo2(98);
        vitals.setWeightKg(74.0);
        vitals.setHeightCm(170.0);
        vitals.setBmi(25.6);
        vitals.setBloodGlucoseMmol(8.9);
        vitals.setPhysicalExamNotes("Mild pedal edema absent; normal heart sounds S1+S2, lungs clear bilaterally.");
        profile.setLatestVitals(vitals);

        profile.setChronicIllnesses(List.of(
                new PatientEhrProfileDto.ChronicIllnessItem("ডায়াবেটিস (Diabetes)", true, "5"),
                new PatientEhrProfileDto.ChronicIllnessItem("উচ্চ রক্তচাপ (Hypertension)", true, "3"),
                new PatientEhrProfileDto.ChronicIllnessItem("হৃদরোগ (Heart Disease)", false, ""),
                new PatientEhrProfileDto.ChronicIllnessItem("হাঁপানি / শ্বাসতন্ত্রের রোগ (Asthma / COPD)", false, ""),
                new PatientEhrProfileDto.ChronicIllnessItem("কিডনি রোগ (Kidney Disease)", false, ""),
                new PatientEhrProfileDto.ChronicIllnessItem("লিভার রোগ (Liver Disease)", false, ""),
                new PatientEhrProfileDto.ChronicIllnessItem("যক্ষ্মা (Tuberculosis)", false, ""),
                new PatientEhrProfileDto.ChronicIllnessItem("স্ট্রোক (Stroke)", false, ""),
                new PatientEhrProfileDto.ChronicIllnessItem("ক্যান্সার (Cancer)", false, ""),
                new PatientEhrProfileDto.ChronicIllnessItem("থাইরয়েড রোগ (Thyroid)", false, ""),
                new PatientEhrProfileDto.ChronicIllnessItem("মানসিক স্বাস্থ্য সমস্যা (Mental Health)", false, ""),
                new PatientEhrProfileDto.ChronicIllnessItem("ডেঙ্গু / ম্যালেরিয়া (Prior Dengue/Malaria)", true, "2")
        ));
        profile.setSurgicalHistories(List.of(
                new PatientEhrProfileDto.SurgicalHistoryItem("2019", "Appendectomy (Laparoscopic)", "Dhaka Medical College Hospital")
        ));
        profile.setFamilyHistories(List.of(
                new PatientEhrProfileDto.FamilyHistoryItem("পিতা (Father)", true, true, false, false, ""),
                new PatientEhrProfileDto.FamilyHistoryItem("মাতা (Mother)", true, false, false, false, ""),
                new PatientEhrProfileDto.FamilyHistoryItem("ভাই/বোন (Siblings)", false, false, false, false, ""),
                new PatientEhrProfileDto.FamilyHistoryItem("সন্তান (Children)", false, false, false, false, "")
        ));
        PatientEhrProfileDto.LifestyleDto lifestyle = new PatientEhrProfileDto.LifestyleDto();
        lifestyle.setSmokingStatus("Former");
        lifestyle.setBetelLeafOrJorda("No");
        lifestyle.setPhysicalActivity("Moderate");
        lifestyle.setDrinkingWaterSource("Filter / Bottled");
        lifestyle.setSanitationType("Hygienic Latrine");
        profile.setLifestyle(lifestyle);

        profile.setAllergies(List.of(
                new PatientEhrProfileDto.AllergyItem("ওষুধে অ্যালার্জি (Drug Allergy)", true, "Penicillin / Beta-lactams (Urticarial rash)"),
                new PatientEhrProfileDto.AllergyItem("খাবারে অ্যালার্জি (Food Allergy)", false, ""),
                new PatientEhrProfileDto.AllergyItem("ধুলা/পরাগ/অন্যান্য (Dust/Pollen/Other)", true, "Seasonal dust (Mild rhinitis)")
        ));
        profile.setCurrentMedications(List.of(
                new PatientEhrProfileDto.CurrentMedicationItem("Tab. Metformin HCl", "500mg", "2 times/day (1+0+1)", "Ongoing (3 months)", "Doctor"),
                new PatientEhrProfileDto.CurrentMedicationItem("Tab. Amlodipine", "5mg", "1 time/day (0+0+1)", "Ongoing (3 months)", "Doctor")
        ));
        profile.setImmunizations(List.of(
                new PatientEhrProfileDto.ImmunizationItem("BCG", true, "1985", 1),
                new PatientEhrProfileDto.ImmunizationItem("পোলিও (Polio / OPV)", true, "1986", 3),
                new PatientEhrProfileDto.ImmunizationItem("টিটেনাস (TT/Td)", true, "2018", 2),
                new PatientEhrProfileDto.ImmunizationItem("হেপাটাইটিস বি (Hepatitis B)", true, "2015", 3),
                new PatientEhrProfileDto.ImmunizationItem("কোভিড-১৯ (COVID-19)", true, "2022", 3)
        ));
        patientService.updatePatientProfile(rahim.getId(), profile, "Prof. Dr. Anisur Rahman");

        // 5. Seed Historical Encounter at Hospital A (DMCH) - 5 days ago
        Encounter encDmch = Encounter.builder()
                .patient(rahim)
                .hospital(dmch)
                .doctor(drAnisur)
                .encounterType("OPD")
                .visitDate(LocalDateTime.now().minusDays(5))
                .chiefComplaint("Polyuria, fatigue, and occasional chest discomfort on exertion")
                .clinicalNotes("Patient presented with 2-month history of uncontrolled blood glucose. Fasting blood sugar elevated. Recommended lifestyle modification and dual oral antidiabetic therapy.")
                .build();
        encDmch.setSymptoms("Fatigue, Headache, Chest Discomfort");
        encDmch.setComplaintDuration("2 weeks");
        encDmch.setSeverity("Moderate");
        encDmch.setPatientType("Follow-up");
        encDmch.setTemperature(98.6);
        encDmch.setTemperatureUnit("°F");
        encDmch.setBloodPressureSystolic(145);
        encDmch.setBloodPressureDiastolic(92);
        encDmch.setPulseRate(78);
        encDmch.setRespiratoryRate(18);
        encDmch.setSpo2(98);
        encDmch.setWeightKg(74.0);
        encDmch.setHeightCm(170.0);
        encDmch.setBmi(25.6);
        encDmch.setBloodGlucoseMmol(8.9);
        encDmch.setProvisionalDiagnosis("Uncontrolled Type 2 Diabetes Mellitus with Hypertension");
        encDmch.setFinalDiagnosis("Type 2 Diabetes Mellitus (E11.9) & Essential Hypertension (I10)");
        encDmch.setIcd10Code("E11.9, I10");
        encDmch.setAdvice("Low-sugar & low-salt diet, 30 min daily brisk walking, annual retinal screening.");
        encDmch.setDepartment("Medicine");
        encDmch.setFollowUpDate(LocalDate.now().plusDays(25));
        encDmch.setPatientDisposition("OPD");
        encDmch.setFeeTypes("Registration, Consultation, Lab/Test");
        encDmch.setTotalBillBdt(1250.0);
        encDmch.setPaidAmountBdt(1250.0);
        encDmch.setDueAmountBdt(0.0);
        encDmch.setPaymentMethod("bKash/Nagad");
        encDmch = encounterRepository.save(encDmch);

        conditionRepository.save(ConditionRecord.builder()
                .encounter(encDmch)
                .clinicalStatus("active")
                .code("E11.9")
                .description("Type 2 Diabetes Mellitus without complications")
                .notes("Diagnosed during outpatient screening")
                .recordedAt(LocalDateTime.now().minusDays(5))
                .build());

        conditionRepository.save(ConditionRecord.builder()
                .encounter(encDmch)
                .clinicalStatus("active")
                .code("I10")
                .description("Essential (Primary) Hypertension")
                .notes("BP: 145/92 mmHg")
                .recordedAt(LocalDateTime.now().minusDays(5))
                .build());

        medicationRepository.save(MedicationRecord.builder()
                .encounter(encDmch)
                .medicationName("Tab. Metformin HCl")
                .dosage("500mg")
                .frequency("1+0+1")
                .duration("30 days")
                .instructions("Take with or after main meals")
                .prescribedAt(LocalDateTime.now().minusDays(5))
                .build());

        medicationRepository.save(MedicationRecord.builder()
                .encounter(encDmch)
                .medicationName("Tab. Amlodipine")
                .dosage("5mg")
                .frequency("0+0+1")
                .duration("30 days")
                .instructions("Take at bedtime daily")
                .prescribedAt(LocalDateTime.now().minusDays(5))
                .build());

        diagnosticReportRepository.save(DiagnosticReportRecord.builder()
                .encounter(encDmch)
                .testCode("HBA1C")
                .testName("HbA1c (Glycated Hemoglobin)")
                .status("FINAL")
                .issuedDate(LocalDateTime.now().minusDays(5))
                .resultSummary("7.4% (Standard Reference: < 6.5% Normal)")
                .clinicalNotes("Indicates moderately poor glycemic control over previous 3 months")
                .build());

        diagnosticReportRepository.save(DiagnosticReportRecord.builder()
                .encounter(encDmch)
                .testCode("SERUM_CREATININE")
                .testName("Serum Creatinine & eGFR")
                .status("FINAL")
                .issuedDate(LocalDateTime.now().minusDays(5))
                .resultSummary("Creatinine: 1.05 mg/dL, eGFR: 88 mL/min/1.73m² (Normal renal clearance)")
                .clinicalNotes("Renal parameters within acceptable baseline before metformin therapy")
                .build());

        diagnosticReportRepository.save(DiagnosticReportRecord.builder()
                .encounter(encDmch)
                .testCode("MRI_BRAIN")
                .testName("MRI of Brain & Cranium (1.5T with Contrast)")
                .status("FINAL")
                .issuedDate(LocalDateTime.now().minusDays(5))
                .resultSummary("Normal cerebral parenchyma. No acute intracranial hemorrhage, mass effect, or territorial infarction. Ventricular size normal for age. PACS Series #MR-2026-9041.")
                .fileUrl("https://pacs.dmch.gov.bd/studies/mri-brain-2026-9041")
                .clinicalNotes("Siemens Magnetom 1.5T; T1/T2 FLAIR, DWI and MRA sequences reviewed. Validated in National SHR under IOM Non-Redundant Result Management standards.")
                .build());

        // 6. Log Initial Audit Record
        accessLogRepository.save(AccessLog.builder()
                .patient(rahim)
                .actorType("DOCTOR")
                .actorName("Prof. Dr. Anisur Rahman")
                .hospital(dmch)
                .action("CREATE_ENCOUNTER")
                .justification("Initial registration and OPD diagnostic workup")
                .accessedAt(LocalDateTime.now().minusDays(5))
                .build());

        log.info("Demo data seeding completed! Rahim Uddin Health ID: HID-2026-884219, Token: {}", cardToken);
    }
}
