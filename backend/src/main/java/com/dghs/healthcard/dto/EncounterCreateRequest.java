package com.dghs.healthcard.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class EncounterCreateRequest {
    @NotNull(message = "Patient ID is required")
    private UUID patientId;

    @NotNull(message = "Hospital ID is required")
    private UUID hospitalId;

    @NotNull(message = "Doctor ID is required")
    private UUID doctorId;

    private String encounterType;
    private String chiefComplaint;
    private String clinicalNotes;

    // Step 2: Present Complaints
    private String symptoms;
    private String complaintDuration;
    private String severity;
    private String patientType;

    // Step 3: Vital Signs
    private Double temperature;
    private String temperatureUnit;
    private Integer bloodPressureSystolic;
    private Integer bloodPressureDiastolic;
    private Integer pulseRate;
    private Integer respiratoryRate;
    private Integer spo2;
    private Double weightKg;
    private Double heightCm;
    private Double bloodGlucoseMmol;
    private String physicalExamNotes;

    // Step 8: Diagnosis & Treatment
    private String provisionalDiagnosis;
    private String finalDiagnosis;
    private String icd10Code;
    private String treatmentProcedure;
    private String nursingCarePlan;
    private String progressNote;
    private String advice;

    // Step 9: Appointment, Referral & Discharge
    private String department;
    private LocalDate followUpDate;
    private String referralTo;
    private String referralReason;
    private String patientDisposition;
    private LocalDate dischargeDate;
    private String dischargeSummary;

    // Step 10: Billing Record
    private String feeTypes;
    private Double totalBillBdt;
    private Double paidAmountBdt;
    private String paymentMethod;

    private List<ConditionInput> conditions;
    private List<MedicationInput> medications;
    private List<DiagnosticReportInput> diagnosticReports;

    public EncounterCreateRequest() {}

    public static class ConditionInput {
        private String code;
        private String description;
        private String clinicalStatus;
        private String notes;

        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getClinicalStatus() { return clinicalStatus; }
        public void setClinicalStatus(String clinicalStatus) { this.clinicalStatus = clinicalStatus; }
        public String getNotes() { return notes; }
        public void setNotes(String notes) { this.notes = notes; }
    }

    public static class MedicationInput {
        private String medicationName;
        private String dosage;
        private String frequency;
        private String duration;
        private String instructions;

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

    public static class DiagnosticReportInput {
        private String testCode;
        private String testName;
        private String status;
        private String resultSummary;
        private String clinicalNotes;

        public String getTestCode() { return testCode; }
        public void setTestCode(String testCode) { this.testCode = testCode; }
        public String getTestName() { return testName; }
        public void setTestName(String testName) { this.testName = testName; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getResultSummary() { return resultSummary; }
        public void setResultSummary(String resultSummary) { this.resultSummary = resultSummary; }
        public String getClinicalNotes() { return clinicalNotes; }
        public void setClinicalNotes(String clinicalNotes) { this.clinicalNotes = clinicalNotes; }
    }

    public UUID getPatientId() { return patientId; }
    public void setPatientId(UUID patientId) { this.patientId = patientId; }
    public UUID getHospitalId() { return hospitalId; }
    public void setHospitalId(UUID hospitalId) { this.hospitalId = hospitalId; }
    public UUID getDoctorId() { return doctorId; }
    public void setDoctorId(UUID doctorId) { this.doctorId = doctorId; }
    public String getEncounterType() { return encounterType; }
    public void setEncounterType(String encounterType) { this.encounterType = encounterType; }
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
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public List<ConditionInput> getConditions() { return conditions; }
    public void setConditions(List<ConditionInput> conditions) { this.conditions = conditions; }
    public List<MedicationInput> getMedications() { return medications; }
    public void setMedications(List<MedicationInput> medications) { this.medications = medications; }
    public List<DiagnosticReportInput> getDiagnosticReports() { return diagnosticReports; }
    public void setDiagnosticReports(List<DiagnosticReportInput> diagnosticReports) { this.diagnosticReports = diagnosticReports; }
}
