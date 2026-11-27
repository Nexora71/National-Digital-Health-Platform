package com.dghs.healthcard.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class MedicalTimelineDto {
    private UUID encounterId;
    private LocalDateTime visitDate;
    private String encounterType;
    private String hospitalCode;
    private String hospitalName;
    private String hospitalDistrict;
    private String doctorName;
    private String doctorSpecialty;
    private String chiefComplaint;
    private String clinicalNotes;

    // Extended EHR fields (Steps 2, 3, 8, 9, 10)
    private String symptoms;
    private String complaintDuration;
    private String severity;
    private String patientType;

    private Double temperature;
    private String temperatureUnit;
    private Integer bloodPressureSystolic;
    private Integer bloodPressureDiastolic;
    private Integer pulseRate;
    private Integer respiratoryRate;
    private Integer spo2;
    private Double weightKg;
    private Double heightCm;
    private Double bmi;
    private Double bloodGlucoseMmol;
    private String physicalExamNotes;

    private String provisionalDiagnosis;
    private String finalDiagnosis;
    private String icd10Code;
    private String treatmentProcedure;
    private String nursingCarePlan;
    private String progressNote;
    private String advice;

    private String department;
    private LocalDate followUpDate;
    private String referralTo;
    private String referralReason;
    private String patientDisposition;
    private LocalDate dischargeDate;
    private String dischargeSummary;

    private String feeTypes;
    private Double totalBillBdt;
    private Double paidAmountBdt;
    private Double dueAmountBdt;
    private String paymentMethod;

    private List<ConditionDto> conditions;
    private List<MedicationDto> medications;
    private List<DiagnosticReportDto> diagnosticReports;

    public MedicalTimelineDto() {}

    public MedicalTimelineDto(UUID encounterId, LocalDateTime visitDate, String encounterType, String hospitalCode,
                              String hospitalName, String hospitalDistrict, String doctorName, String doctorSpecialty,
                              String chiefComplaint, String clinicalNotes, List<ConditionDto> conditions,
                              List<MedicationDto> medications, List<DiagnosticReportDto> diagnosticReports) {
        this.encounterId = encounterId;
        this.visitDate = visitDate;
        this.encounterType = encounterType;
        this.hospitalCode = hospitalCode;
        this.hospitalName = hospitalName;
        this.hospitalDistrict = hospitalDistrict;
        this.doctorName = doctorName;
        this.doctorSpecialty = doctorSpecialty;
        this.chiefComplaint = chiefComplaint;
        this.clinicalNotes = clinicalNotes;
        this.conditions = conditions;
        this.medications = medications;
        this.diagnosticReports = diagnosticReports;
    }

    public static MedicalTimelineDtoBuilder builder() { return new MedicalTimelineDtoBuilder(); }

    public static class MedicalTimelineDtoBuilder {
        private UUID encounterId;
        private LocalDateTime visitDate;
        private String encounterType;
        private String hospitalCode;
        private String hospitalName;
        private String hospitalDistrict;
        private String doctorName;
        private String doctorSpecialty;
        private String chiefComplaint;
        private String clinicalNotes;
        private List<ConditionDto> conditions;
        private List<MedicationDto> medications;
        private List<DiagnosticReportDto> diagnosticReports;

        public MedicalTimelineDtoBuilder encounterId(UUID encounterId) { this.encounterId = encounterId; return this; }
        public MedicalTimelineDtoBuilder visitDate(LocalDateTime visitDate) { this.visitDate = visitDate; return this; }
        public MedicalTimelineDtoBuilder encounterType(String encounterType) { this.encounterType = encounterType; return this; }
        public MedicalTimelineDtoBuilder hospitalCode(String hospitalCode) { this.hospitalCode = hospitalCode; return this; }
        public MedicalTimelineDtoBuilder hospitalName(String hospitalName) { this.hospitalName = hospitalName; return this; }
        public MedicalTimelineDtoBuilder hospitalDistrict(String hospitalDistrict) { this.hospitalDistrict = hospitalDistrict; return this; }
        public MedicalTimelineDtoBuilder doctorName(String doctorName) { this.doctorName = doctorName; return this; }
        public MedicalTimelineDtoBuilder doctorSpecialty(String doctorSpecialty) { this.doctorSpecialty = doctorSpecialty; return this; }
        public MedicalTimelineDtoBuilder chiefComplaint(String chiefComplaint) { this.chiefComplaint = chiefComplaint; return this; }
        public MedicalTimelineDtoBuilder clinicalNotes(String clinicalNotes) { this.clinicalNotes = clinicalNotes; return this; }
        public MedicalTimelineDtoBuilder conditions(List<ConditionDto> conditions) { this.conditions = conditions; return this; }
        public MedicalTimelineDtoBuilder medications(List<MedicationDto> medications) { this.medications = medications; return this; }
        public MedicalTimelineDtoBuilder diagnosticReports(List<DiagnosticReportDto> diagnosticReports) { this.diagnosticReports = diagnosticReports; return this; }
        public MedicalTimelineDto build() {
            return new MedicalTimelineDto(encounterId, visitDate, encounterType, hospitalCode, hospitalName, hospitalDistrict, doctorName, doctorSpecialty, chiefComplaint, clinicalNotes, conditions, medications, diagnosticReports);
        }
    }

    public static class ConditionDto {
        private UUID id;
        private String code;
        private String description;
        private String clinicalStatus;
        private String notes;

        public ConditionDto() {}
        public ConditionDto(UUID id, String code, String description, String clinicalStatus, String notes) {
            this.id = id;
            this.code = code;
            this.description = description;
            this.clinicalStatus = clinicalStatus;
            this.notes = notes;
        }
        public UUID getId() { return id; }
        public void setId(UUID id) { this.id = id; }
        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getClinicalStatus() { return clinicalStatus; }
        public void setClinicalStatus(String clinicalStatus) { this.clinicalStatus = clinicalStatus; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }

    public static class MedicationDto {
        private UUID id;
        private String medicationName;
        private String dosage;
        private String frequency;
        private String duration;
        private String instructions;

        public MedicationDto() {}
        public MedicationDto(UUID id, String medicationName, String dosage, String frequency, String duration, String instructions) {
            this.id = id;
            this.medicationName = medicationName;
            this.dosage = dosage;
            this.frequency = frequency;
            this.duration = duration;
            this.instructions = instructions;
        }
        public UUID getId() { return id; }
        public void setId(UUID id) { this.id = id; }
        public String getMedicationName() { return medicationName; }
        public void setMedicationName(String medicationName) { this.medicationName = medicationName; }
        public String getDosage() { return dosage; }
        public void setDosage(String dosage) { this.dosage = dosage; }
        public String getFrequency() { return frequency; }
        public void setFrequency(String frequency) { this.frequency = frequency; }
        public String getDuration() { return duration; }
        public void setDuration(String duration) { this.duration = duration; }
        public String getInstructions() { return instructions; }
        public void setInstructions(String instructions) { this.instructions = instructions; }
    }

    public static class DiagnosticReportDto {
        private UUID id;
        private String testCode;
        private String testName;
        private String status;
        private LocalDateTime issuedDate;
        private String resultSummary;
        private String fileUrl;
        private String clinicalNotes;

        public DiagnosticReportDto() {}
        public DiagnosticReportDto(UUID id, String testCode, String testName, String status, LocalDateTime issuedDate, String resultSummary, String fileUrl, String clinicalNotes) {
            this.id = id;
            this.testCode = testCode;
            this.testName = testName;
            this.status = status;
            this.issuedDate = issuedDate;
            this.resultSummary = resultSummary;
            this.fileUrl = fileUrl;
            this.clinicalNotes = clinicalNotes;
        }
        public UUID getId() { return id; }
        public void setId(UUID id) { this.id = id; }
        public String getTestCode() { return testCode; }
        public void setTestCode(String testCode) { this.testCode = testCode; }
        public String getTestName() { return testName; }
        public void setTestName(String testName) { this.testName = testName; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public LocalDateTime getIssuedDate() { return issuedDate; }
        public void setIssuedDate(LocalDateTime issuedDate) { this.issuedDate = issuedDate; }
        public String getResultSummary() { return resultSummary; }
        public void setResultSummary(String resultSummary) { this.resultSummary = resultSummary; }
        public String getFileUrl() { return fileUrl; }
        public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
        public String getClinicalNotes() { return clinicalNotes; }
        public void setClinicalNotes(String clinicalNotes) { this.clinicalNotes = clinicalNotes; }
    }

    public UUID getEncounterId() { return encounterId; }
    public void setEncounterId(UUID encounterId) { this.encounterId = encounterId; }
    public LocalDateTime getVisitDate() { return visitDate; }
    public void setVisitDate(LocalDateTime visitDate) { this.visitDate = visitDate; }
    public String getEncounterType() { return encounterType; }
    public void setEncounterType(String encounterType) { this.encounterType = encounterType; }
    public String getHospitalCode() { return hospitalCode; }
    public void setHospitalCode(String hospitalCode) { this.hospitalCode = hospitalCode; }
    public String getHospitalName() { return hospitalName; }
    public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }
    public String getHospitalDistrict() { return hospitalDistrict; }
    public void setHospitalDistrict(String hospitalDistrict) { this.hospitalDistrict = hospitalDistrict; }
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    public String getDoctorSpecialty() { return doctorSpecialty; }
    public void setDoctorSpecialty(String doctorSpecialty) { this.doctorSpecialty = doctorSpecialty; }
    public String getChiefComplaint() { return chiefComplaint; }
    public void setChiefComplaint(String chiefComplaint) { this.chiefComplaint = chiefComplaint; }
    public String getClinicalNotes() { return clinicalNotes; }
    public void setClinicalNotes(String clinicalNotes) { this.clinicalNotes = clinicalNotes; }
    public String getSymptoms() { return symptoms; }
    public void setSymptoms(String symptoms) { this.symptoms = symptoms; }
    public String getComplaintDuration() { return complaintDuration; }
    public void setComplaintDuration(String complaintDuration) { this.complaintDuration = complaintDuration; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    public String getPatientType() { return patientType; }
    public void setPatientType(String patientType) { this.patientType = patientType; }
    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }
    public String getTemperatureUnit() { return temperatureUnit; }
    public void setTemperatureUnit(String temperatureUnit) { this.temperatureUnit = temperatureUnit; }
    public Integer getBloodPressureSystolic() { return bloodPressureSystolic; }
    public void setBloodPressureSystolic(Integer bloodPressureSystolic) { this.bloodPressureSystolic = bloodPressureSystolic; }
    public Integer getBloodPressureDiastolic() { return bloodPressureDiastolic; }
    public void setBloodPressureDiastolic(Integer bloodPressureDiastolic) { this.bloodPressureDiastolic = bloodPressureDiastolic; }
    public Integer getPulseRate() { return pulseRate; }
    public void setPulseRate(Integer pulseRate) { this.pulseRate = pulseRate; }
    public Integer getRespiratoryRate() { return respiratoryRate; }
    public void setRespiratoryRate(Integer respiratoryRate) { this.respiratoryRate = respiratoryRate; }
    public Integer getSpo2() { return spo2; }
    public void setSpo2(Integer spo2) { this.spo2 = spo2; }
    public Double getWeightKg() { return weightKg; }
    public void setWeightKg(Double weightKg) { this.weightKg = weightKg; }
    public Double getHeightCm() { return heightCm; }
    public void setHeightCm(Double heightCm) { this.heightCm = heightCm; }
    public Double getBmi() { return bmi; }
    public void setBmi(Double bmi) { this.bmi = bmi; }
    public Double getBloodGlucoseMmol() { return bloodGlucoseMmol; }
    public void setBloodGlucoseMmol(Double bloodGlucoseMmol) { this.bloodGlucoseMmol = bloodGlucoseMmol; }
    public String getPhysicalExamNotes() { return physicalExamNotes; }
    public void setPhysicalExamNotes(String physicalExamNotes) { this.physicalExamNotes = physicalExamNotes; }
    public String getProvisionalDiagnosis() { return provisionalDiagnosis; }
    public void setProvisionalDiagnosis(String provisionalDiagnosis) { this.provisionalDiagnosis = provisionalDiagnosis; }
    public String getFinalDiagnosis() { return finalDiagnosis; }
    public void setFinalDiagnosis(String finalDiagnosis) { this.finalDiagnosis = finalDiagnosis; }
    public String getIcd10Code() { return icd10Code; }
    public void setIcd10Code(String icd10Code) { this.icd10Code = icd10Code; }
    public String getTreatmentProcedure() { return treatmentProcedure; }
    public void setTreatmentProcedure(String treatmentProcedure) { this.treatmentProcedure = treatmentProcedure; }
    public String getNursingCarePlan() { return nursingCarePlan; }
    public void setNursingCarePlan(String nursingCarePlan) { this.nursingCarePlan = nursingCarePlan; }
    public String getProgressNote() { return progressNote; }
    public void setProgressNote(String progressNote) { this.progressNote = progressNote; }
    public String getAdvice() { return advice; }
    public void setAdvice(String advice) { this.advice = advice; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public LocalDate getFollowUpDate() { return followUpDate; }
    public void setFollowUpDate(LocalDate followUpDate) { this.followUpDate = followUpDate; }
    public String getReferralTo() { return referralTo; }
    public void setReferralTo(String referralTo) { this.referralTo = referralTo; }
    public String getReferralReason() { return referralReason; }
    public void setReferralReason(String referralReason) { this.referralReason = referralReason; }
    public String getPatientDisposition() { return patientDisposition; }
    public void setPatientDisposition(String patientDisposition) { this.patientDisposition = patientDisposition; }
    public LocalDate getDischargeDate() { return dischargeDate; }
    public void setDischargeDate(LocalDate dischargeDate) { this.dischargeDate = dischargeDate; }
    public String getDischargeSummary() { return dischargeSummary; }
    public void setDischargeSummary(String dischargeSummary) { this.dischargeSummary = dischargeSummary; }
    public String getFeeTypes() { return feeTypes; }
    public void setFeeTypes(String feeTypes) { this.feeTypes = feeTypes; }
    public Double getTotalBillBdt() { return totalBillBdt; }
    public void setTotalBillBdt(Double totalBillBdt) { this.totalBillBdt = totalBillBdt; }
    public Double getPaidAmountBdt() { return paidAmountBdt; }
    public void setPaidAmountBdt(Double paidAmountBdt) { this.paidAmountBdt = paidAmountBdt; }
    public Double getDueAmountBdt() { return dueAmountBdt; }
    public void setDueAmountBdt(Double dueAmountBdt) { this.dueAmountBdt = dueAmountBdt; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public List<ConditionDto> getConditions() { return conditions; }
    public void setConditions(List<ConditionDto> conditions) { this.conditions = conditions; }
    public List<MedicationDto> getMedications() { return medications; }
    public void setMedications(List<MedicationDto> medications) { this.medications = medications; }
    public List<DiagnosticReportDto> getDiagnosticReports() { return diagnosticReports; }
    public void setDiagnosticReports(List<DiagnosticReportDto> diagnosticReports) { this.diagnosticReports = diagnosticReports; }
}
