package com.dghs.healthcard.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "encounters")
public class Encounter {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "hospital_id", nullable = false)
    private Hospital hospital;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(nullable = false, length = 50)
    private String encounterType = "OPD";

    @Column(nullable = false)
    private LocalDateTime visitDate = LocalDateTime.now();

    @Column(length = 255)
    private String chiefComplaint;

    @Column(columnDefinition = "TEXT")
    private String clinicalNotes;

    // Step 2: Present Complaints
    @Column(length = 500)
    private String symptoms;

    @Column(length = 80)
    private String complaintDuration;

    @Column(length = 40)
    private String severity;

    @Column(length = 40)
    private String patientType;

    // Step 3: Vital Signs & Physical Assessment
    private Double temperature;
    @Column(length = 10)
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
    @Column(columnDefinition = "TEXT")
    private String physicalExamNotes;

    // Step 8: Diagnosis & Treatment
    @Column(length = 255)
    private String provisionalDiagnosis;
    @Column(length = 255)
    private String finalDiagnosis;
    @Column(length = 40)
    private String icd10Code;
    @Column(columnDefinition = "TEXT")
    private String treatmentProcedure;
    @Column(columnDefinition = "TEXT")
    private String nursingCarePlan;
    @Column(columnDefinition = "TEXT")
    private String progressNote;
    @Column(columnDefinition = "TEXT")
    private String advice;

    // Step 9: Appointment, Referral & Discharge
    @Column(length = 80)
    private String department;
    private LocalDate followUpDate;
    @Column(length = 150)
    private String referralTo;
    @Column(length = 255)
    private String referralReason;
    @Column(length = 40)
    private String patientDisposition;
    private LocalDate dischargeDate;
    @Column(columnDefinition = "TEXT")
    private String dischargeSummary;

    // Step 10: Billing Record
    @Column(length = 200)
    private String feeTypes;
    private Double totalBillBdt;
    private Double paidAmountBdt;
    private Double dueAmountBdt;
    @Column(length = 50)
    private String paymentMethod;

    public Encounter() {}

    public Encounter(UUID id, Patient patient, Hospital hospital, Doctor doctor, String encounterType,
                     LocalDateTime visitDate, String chiefComplaint, String clinicalNotes) {
        this.id = id;
        this.patient = patient;
        this.hospital = hospital;
        this.doctor = doctor;
        this.encounterType = encounterType != null ? encounterType : "OPD";
        this.visitDate = visitDate != null ? visitDate : LocalDateTime.now();
        this.chiefComplaint = chiefComplaint;
        this.clinicalNotes = clinicalNotes;
    }

    public static EncounterBuilder builder() { return new EncounterBuilder(); }

    public static class EncounterBuilder {
        private UUID id;
        private Patient patient;
        private Hospital hospital;
        private Doctor doctor;
        private String encounterType = "OPD";
        private LocalDateTime visitDate = LocalDateTime.now();
        private String chiefComplaint;
        private String clinicalNotes;

        public EncounterBuilder id(UUID id) { this.id = id; return this; }
        public EncounterBuilder patient(Patient patient) { this.patient = patient; return this; }
        public EncounterBuilder hospital(Hospital hospital) { this.hospital = hospital; return this; }
        public EncounterBuilder doctor(Doctor doctor) { this.doctor = doctor; return this; }
        public EncounterBuilder encounterType(String encounterType) { this.encounterType = encounterType; return this; }
        public EncounterBuilder visitDate(LocalDateTime visitDate) { this.visitDate = visitDate; return this; }
        public EncounterBuilder chiefComplaint(String chiefComplaint) { this.chiefComplaint = chiefComplaint; return this; }
        public EncounterBuilder clinicalNotes(String clinicalNotes) { this.clinicalNotes = clinicalNotes; return this; }
        public Encounter build() { return new Encounter(id, patient, hospital, doctor, encounterType, visitDate, chiefComplaint, clinicalNotes); }
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }
    public Hospital getHospital() { return hospital; }
    public void setHospital(Hospital hospital) { this.hospital = hospital; }
    public Doctor getDoctor() { return doctor; }
    public void setDoctor(Doctor doctor) { this.doctor = doctor; }
    public String getEncounterType() { return encounterType; }
    public void setEncounterType(String encounterType) { this.encounterType = encounterType; }
    public LocalDateTime getVisitDate() { return visitDate; }
    public void setVisitDate(LocalDateTime visitDate) { this.visitDate = visitDate; }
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
}
