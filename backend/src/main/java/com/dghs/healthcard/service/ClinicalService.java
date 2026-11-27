package com.dghs.healthcard.service;

import com.dghs.healthcard.domain.*;
import com.dghs.healthcard.dto.EncounterCreateRequest;
import com.dghs.healthcard.dto.MedicalTimelineDto;
import com.dghs.healthcard.dto.PatientEhrProfileDto;
import com.dghs.healthcard.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ClinicalService {
    private final EncounterRepository encounterRepository;
    private final ConditionRepository conditionRepository;
    private final MedicationRepository medicationRepository;
    private final DiagnosticReportRepository diagnosticReportRepository;
    private final PatientRepository patientRepository;
    private final HospitalRepository hospitalRepository;
    private final DoctorRepository doctorRepository;
    private final AuditService auditService;
    private final PatientService patientService;

    public ClinicalService(EncounterRepository encounterRepository, ConditionRepository conditionRepository,
                           MedicationRepository medicationRepository, DiagnosticReportRepository diagnosticReportRepository,
                           PatientRepository patientRepository, HospitalRepository hospitalRepository,
                           DoctorRepository doctorRepository, AuditService auditService,
                           PatientService patientService) {
        this.encounterRepository = encounterRepository;
        this.conditionRepository = conditionRepository;
        this.medicationRepository = medicationRepository;
        this.diagnosticReportRepository = diagnosticReportRepository;
        this.patientRepository = patientRepository;
        this.hospitalRepository = hospitalRepository;
        this.doctorRepository = doctorRepository;
        this.auditService = auditService;
        this.patientService = patientService;
    }

    @Transactional
    public MedicalTimelineDto createEncounter(EncounterCreateRequest request) {
        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new IllegalArgumentException("Patient not found: " + request.getPatientId()));
        Hospital hospital = hospitalRepository.findById(request.getHospitalId())
                .orElseThrow(() -> new IllegalArgumentException("Hospital not found: " + request.getHospitalId()));
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found: " + request.getDoctorId()));

        Encounter encounter = Encounter.builder()
                .patient(patient)
                .hospital(hospital)
                .doctor(doctor)
                .encounterType(request.getEncounterType() != null ? request.getEncounterType() : "OPD")
                .visitDate(LocalDateTime.now())
                .chiefComplaint(request.getChiefComplaint())
                .clinicalNotes(request.getClinicalNotes())
                .build();

        // Step 2: Present Complaints
        encounter.setSymptoms(request.getSymptoms());
        encounter.setComplaintDuration(request.getComplaintDuration());
        encounter.setSeverity(request.getSeverity());
        encounter.setPatientType(request.getPatientType());

        // Step 3: Vital Signs & Physical Assessment
        encounter.setTemperature(request.getTemperature());
        encounter.setTemperatureUnit(request.getTemperatureUnit() != null ? request.getTemperatureUnit() : "°F");
        encounter.setBloodPressureSystolic(request.getBloodPressureSystolic());
        encounter.setBloodPressureDiastolic(request.getBloodPressureDiastolic());
        encounter.setPulseRate(request.getPulseRate());
        encounter.setRespiratoryRate(request.getRespiratoryRate());
        encounter.setSpo2(request.getSpo2());
        encounter.setWeightKg(request.getWeightKg());
        encounter.setHeightCm(request.getHeightCm());
        if (request.getWeightKg() != null && request.getHeightCm() != null && request.getHeightCm() > 0) {
            double hMeters = request.getHeightCm() / 100.0;
            encounter.setBmi(Math.round((request.getWeightKg() / (hMeters * hMeters)) * 10.0) / 10.0);
        }
        encounter.setBloodGlucoseMmol(request.getBloodGlucoseMmol());
        encounter.setPhysicalExamNotes(request.getPhysicalExamNotes());

        // Step 8: Diagnosis & Treatment
        encounter.setProvisionalDiagnosis(request.getProvisionalDiagnosis());
        encounter.setFinalDiagnosis(request.getFinalDiagnosis());
        encounter.setIcd10Code(request.getIcd10Code());
        encounter.setTreatmentProcedure(request.getTreatmentProcedure());
        encounter.setNursingCarePlan(request.getNursingCarePlan());
        encounter.setProgressNote(request.getProgressNote());
        encounter.setAdvice(request.getAdvice());

        // Step 9: Appointment, Referral & Discharge
        encounter.setDepartment(request.getDepartment());
        encounter.setFollowUpDate(request.getFollowUpDate());
        encounter.setReferralTo(request.getReferralTo());
        encounter.setReferralReason(request.getReferralReason());
        encounter.setPatientDisposition(request.getPatientDisposition());
        encounter.setDischargeDate(request.getDischargeDate());
        encounter.setDischargeSummary(request.getDischargeSummary());

        // Step 10: Billing Record
        encounter.setFeeTypes(request.getFeeTypes());
        encounter.setTotalBillBdt(request.getTotalBillBdt());
        encounter.setPaidAmountBdt(request.getPaidAmountBdt());
        if (request.getTotalBillBdt() != null) {
            double paid = request.getPaidAmountBdt() != null ? request.getPaidAmountBdt() : 0.0;
            encounter.setDueAmountBdt(Math.max(0.0, request.getTotalBillBdt() - paid));
        }
        encounter.setPaymentMethod(request.getPaymentMethod());

        encounter = encounterRepository.save(encounter);

        // Sync latest vitals to PatientClinicalProfile if recorded
        if (hasAnyVitals(encounter)) {
            PatientEhrProfileDto.VitalSignsDto v = new PatientEhrProfileDto.VitalSignsDto();
            v.setTemperature(encounter.getTemperature());
            v.setTemperatureUnit(encounter.getTemperatureUnit());
            v.setBloodPressureSystolic(encounter.getBloodPressureSystolic());
            v.setBloodPressureDiastolic(encounter.getBloodPressureDiastolic());
            v.setPulseRate(encounter.getPulseRate());
            v.setRespiratoryRate(encounter.getRespiratoryRate());
            v.setSpo2(encounter.getSpo2());
            v.setWeightKg(encounter.getWeightKg());
            v.setHeightCm(encounter.getHeightCm());
            v.setBmi(encounter.getBmi());
            v.setBloodGlucoseMmol(encounter.getBloodGlucoseMmol());
            v.setPhysicalExamNotes(encounter.getPhysicalExamNotes());
            patientService.syncVitalsFromEncounter(patient, v);
        }

        List<MedicalTimelineDto.ConditionDto> conditionDtos = new ArrayList<>();
        if (request.getConditions() != null) {
            for (EncounterCreateRequest.ConditionInput c : request.getConditions()) {
                ConditionRecord cond = ConditionRecord.builder()
                        .encounter(encounter)
                        .clinicalStatus(c.getClinicalStatus() != null ? c.getClinicalStatus() : "active")
                        .code(c.getCode())
                        .description(c.getDescription())
                        .notes(c.getNotes())
                        .recordedAt(LocalDateTime.now())
                        .build();
                cond = conditionRepository.save(cond);
                conditionDtos.add(new MedicalTimelineDto.ConditionDto(
                        cond.getId(), cond.getCode(), cond.getDescription(), cond.getClinicalStatus(), cond.getNotes()));
            }
        }

        List<MedicalTimelineDto.MedicationDto> medDtos = new ArrayList<>();
        if (request.getMedications() != null) {
            for (EncounterCreateRequest.MedicationInput m : request.getMedications()) {
                MedicationRecord med = MedicationRecord.builder()
                        .encounter(encounter)
                        .medicationName(m.getMedicationName())
                        .dosage(m.getDosage())
                        .frequency(m.getFrequency())
                        .duration(m.getDuration())
                        .instructions(m.getInstructions())
                        .prescribedAt(LocalDateTime.now())
                        .build();
                med = medicationRepository.save(med);
                medDtos.add(new MedicalTimelineDto.MedicationDto(
                        med.getId(), med.getMedicationName(), med.getDosage(), med.getFrequency(), med.getDuration(), med.getInstructions()));
            }
        }

        List<MedicalTimelineDto.DiagnosticReportDto> reportDtos = new ArrayList<>();
        if (request.getDiagnosticReports() != null) {
            for (EncounterCreateRequest.DiagnosticReportInput r : request.getDiagnosticReports()) {
                DiagnosticReportRecord report = DiagnosticReportRecord.builder()
                        .encounter(encounter)
                        .testCode(r.getTestCode())
                        .testName(r.getTestName())
                        .status(r.getStatus() != null ? r.getStatus() : "FINAL")
                        .issuedDate(LocalDateTime.now())
                        .resultSummary(r.getResultSummary())
                        .clinicalNotes(r.getClinicalNotes())
                        .build();
                report = diagnosticReportRepository.save(report);
                reportDtos.add(new MedicalTimelineDto.DiagnosticReportDto(
                        report.getId(), report.getTestCode(), report.getTestName(), report.getStatus(),
                        report.getIssuedDate(), report.getResultSummary(), report.getFileUrl(), report.getClinicalNotes()));
            }
        }

        auditService.logAccess(
                patient.getId(),
                "DOCTOR",
                doctor.getFullName(),
                hospital.getId(),
                "CREATE_ENCOUNTER",
                "Created new clinical encounter at " + hospital.getName()
        );

        return mapEncounterToDto(encounter, conditionDtos, medDtos, reportDtos);
    }

    public List<MedicalTimelineDto> getPatientTimeline(UUID patientId) {
        List<Encounter> encounters = encounterRepository.findByPatientIdOrderByVisitDateDesc(patientId);
        List<MedicalTimelineDto> timeline = new ArrayList<>();

        for (Encounter encounter : encounters) {
            List<ConditionRecord> conditions = conditionRepository.findByEncounterId(encounter.getId());
            List<MedicationRecord> medications = medicationRepository.findByEncounterId(encounter.getId());
            List<DiagnosticReportRecord> reports = diagnosticReportRepository.findByEncounterId(encounter.getId());

            timeline.add(mapEncounterToDto(
                    encounter,
                    conditions.stream().map(c -> new MedicalTimelineDto.ConditionDto(
                            c.getId(), c.getCode(), c.getDescription(), c.getClinicalStatus(), c.getNotes())).collect(Collectors.toList()),
                    medications.stream().map(m -> new MedicalTimelineDto.MedicationDto(
                            m.getId(), m.getMedicationName(), m.getDosage(), m.getFrequency(), m.getDuration(), m.getInstructions())).collect(Collectors.toList()),
                    reports.stream().map(r -> new MedicalTimelineDto.DiagnosticReportDto(
                            r.getId(), r.getTestCode(), r.getTestName(), r.getStatus(), r.getIssuedDate(), r.getResultSummary(), r.getFileUrl(), r.getClinicalNotes())).collect(Collectors.toList())
            ));
        }

        return timeline;
    }

    private boolean hasAnyVitals(Encounter e) {
        return e.getTemperature() != null || e.getBloodPressureSystolic() != null
                || e.getPulseRate() != null || e.getSpo2() != null || e.getWeightKg() != null;
    }

    private MedicalTimelineDto mapEncounterToDto(Encounter encounter,
                                                 List<MedicalTimelineDto.ConditionDto> conditions,
                                                 List<MedicalTimelineDto.MedicationDto> medications,
                                                 List<MedicalTimelineDto.DiagnosticReportDto> reports) {
        MedicalTimelineDto dto = MedicalTimelineDto.builder()
                .encounterId(encounter.getId())
                .visitDate(encounter.getVisitDate())
                .encounterType(encounter.getEncounterType())
                .hospitalCode(encounter.getHospital().getCode())
                .hospitalName(encounter.getHospital().getName())
                .hospitalDistrict(encounter.getHospital().getDistrict())
                .doctorName(encounter.getDoctor().getFullName())
                .doctorSpecialty(encounter.getDoctor().getSpecialty())
                .chiefComplaint(encounter.getChiefComplaint())
                .clinicalNotes(encounter.getClinicalNotes())
                .conditions(conditions)
                .medications(medications)
                .diagnosticReports(reports)
                .build();

        dto.setSymptoms(encounter.getSymptoms());
        dto.setComplaintDuration(encounter.getComplaintDuration());
        dto.setSeverity(encounter.getSeverity());
        dto.setPatientType(encounter.getPatientType());
        dto.setTemperature(encounter.getTemperature());
        dto.setTemperatureUnit(encounter.getTemperatureUnit());
        dto.setBloodPressureSystolic(encounter.getBloodPressureSystolic());
        dto.setBloodPressureDiastolic(encounter.getBloodPressureDiastolic());
        dto.setPulseRate(encounter.getPulseRate());
        dto.setRespiratoryRate(encounter.getRespiratoryRate());
        dto.setSpo2(encounter.getSpo2());
        dto.setWeightKg(encounter.getWeightKg());
        dto.setHeightCm(encounter.getHeightCm());
        dto.setBmi(encounter.getBmi());
        dto.setBloodGlucoseMmol(encounter.getBloodGlucoseMmol());
        dto.setPhysicalExamNotes(encounter.getPhysicalExamNotes());
        dto.setProvisionalDiagnosis(encounter.getProvisionalDiagnosis());
        dto.setFinalDiagnosis(encounter.getFinalDiagnosis());
        dto.setIcd10Code(encounter.getIcd10Code());
        dto.setTreatmentProcedure(encounter.getTreatmentProcedure());
        dto.setNursingCarePlan(encounter.getNursingCarePlan());
        dto.setProgressNote(encounter.getProgressNote());
        dto.setAdvice(encounter.getAdvice());
        dto.setDepartment(encounter.getDepartment());
        dto.setFollowUpDate(encounter.getFollowUpDate());
        dto.setReferralTo(encounter.getReferralTo());
        dto.setReferralReason(encounter.getReferralReason());
        dto.setPatientDisposition(encounter.getPatientDisposition());
        dto.setDischargeDate(encounter.getDischargeDate());
        dto.setDischargeSummary(encounter.getDischargeSummary());
        dto.setFeeTypes(encounter.getFeeTypes());
        dto.setTotalBillBdt(encounter.getTotalBillBdt());
        dto.setPaidAmountBdt(encounter.getPaidAmountBdt());
        dto.setDueAmountBdt(encounter.getDueAmountBdt());
        dto.setPaymentMethod(encounter.getPaymentMethod());

        return dto;
    }
}
