package com.dghs.healthcard.dto;

import java.util.ArrayList;
import java.util.List;

public class PatientEhrProfileDto {
    private VitalSignsDto latestVitals = new VitalSignsDto();
    private List<ChronicIllnessItem> chronicIllnesses = new ArrayList<>();
    private List<SurgicalHistoryItem> surgicalHistories = new ArrayList<>();
    private List<FamilyHistoryItem> familyHistories = new ArrayList<>();
    private LifestyleDto lifestyle = new LifestyleDto();
    private MaternalHealthDto maternalHealth = new MaternalHealthDto();
    private List<AllergyItem> allergies = new ArrayList<>();
    private List<CurrentMedicationItem> currentMedications = new ArrayList<>();
    private List<ImmunizationItem> immunizations = new ArrayList<>();
    private String updatedAt;

    public static class VitalSignsDto {
        private Double temperature;
        private String temperatureUnit = "°F";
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
    }

    public static class ChronicIllnessItem {
        private String conditionName;
        private boolean present;
        private String durationYears;

        public ChronicIllnessItem() {}
        public ChronicIllnessItem(String conditionName, boolean present, String durationYears) {
            this.conditionName = conditionName;
            this.present = present;
            this.durationYears = durationYears;
        }
        public String getConditionName() { return conditionName; }
        public void setConditionName(String conditionName) { this.conditionName = conditionName; }
        public boolean isPresent() { return present; }
        public void setPresent(boolean present) { this.present = present; }
        public String getDurationYears() { return durationYears; }
        public void setDurationYears(String durationYears) { this.durationYears = durationYears; }
    }

    public static class SurgicalHistoryItem {
        private String year;
        private String reasonOrProcedure;
        private String hospitalName;

        public SurgicalHistoryItem() {}
        public SurgicalHistoryItem(String year, String reasonOrProcedure, String hospitalName) {
            this.year = year;
            this.reasonOrProcedure = reasonOrProcedure;
            this.hospitalName = hospitalName;
        }
        public String getYear() { return year; }
        public void setYear(String year) { this.year = year; }
        public String getReasonOrProcedure() { return reasonOrProcedure; }
        public void setReasonOrProcedure(String reasonOrProcedure) { this.reasonOrProcedure = reasonOrProcedure; }
        public String getHospitalName() { return hospitalName; }
        public void setHospitalName(String hospitalName) { this.hospitalName = hospitalName; }
    }

    public static class FamilyHistoryItem {
        private String relation;
        private boolean diabetes;
        private boolean hypertension;
        private boolean heartDisease;
        private boolean cancer;
        private String others;

        public FamilyHistoryItem() {}
        public FamilyHistoryItem(String relation, boolean diabetes, boolean hypertension, boolean heartDisease, boolean cancer, String others) {
            this.relation = relation;
            this.diabetes = diabetes;
            this.hypertension = hypertension;
            this.heartDisease = heartDisease;
            this.cancer = cancer;
            this.others = others;
        }
        public String getRelation() { return relation; }
        public void setRelation(String relation) { this.relation = relation; }
        public boolean isDiabetes() { return diabetes; }
        public void setDiabetes(boolean diabetes) { this.diabetes = diabetes; }
        public boolean isHypertension() { return hypertension; }
        public void setHypertension(boolean hypertension) { this.hypertension = hypertension; }
        public boolean isHeartDisease() { return heartDisease; }
        public void setHeartDisease(boolean heartDisease) { this.heartDisease = heartDisease; }
        public boolean isCancer() { return cancer; }
        public void setCancer(boolean cancer) { this.cancer = cancer; }
        public String getOthers() { return others; }
        public void setOthers(String others) { this.others = others; }
    }

    public static class LifestyleDto {
        private String smokingStatus = "Never";
        private String betelLeafOrJorda = "No";
        private String physicalActivity = "Moderate";
        private String drinkingWaterSource = "Supply Water";
        private String sanitationType = "Hygienic Latrine";

        public String getSmokingStatus() { return smokingStatus; }
        public void setSmokingStatus(String smokingStatus) { this.smokingStatus = smokingStatus; }
        public String getBetelLeafOrJorda() { return betelLeafOrJorda; }
        public void setBetelLeafOrJorda(String betelLeafOrJorda) { this.betelLeafOrJorda = betelLeafOrJorda; }
        public String getPhysicalActivity() { return physicalActivity; }
        public void setPhysicalActivity(String physicalActivity) { this.physicalActivity = physicalActivity; }
        public String getDrinkingWaterSource() { return drinkingWaterSource; }
        public void setDrinkingWaterSource(String drinkingWaterSource) { this.drinkingWaterSource = drinkingWaterSource; }
        public String getSanitationType() { return sanitationType; }
        public void setSanitationType(String sanitationType) { this.sanitationType = sanitationType; }
    }

    public static class MaternalHealthDto {
        private String pregnantStatus = "Not Applicable";
        private Integer gestationalWeeks;
        private Integer childrenCount;
        private String lmpDate;
        private String familyPlanningMethod;

        public String getPregnantStatus() { return pregnantStatus; }
        public void setPregnantStatus(String pregnantStatus) { this.pregnantStatus = pregnantStatus; }
        public Integer getGestationalWeeks() { return gestationalWeeks; }
        public void setGestationalWeeks(Integer gestationalWeeks) { this.gestationalWeeks = gestationalWeeks; }
        public Integer getChildrenCount() { return childrenCount; }
        public void setChildrenCount(Integer childrenCount) { this.childrenCount = childrenCount; }
        public String getLmpDate() { return lmpDate; }
        public void setLmpDate(String lmpDate) { this.lmpDate = lmpDate; }
        public String getFamilyPlanningMethod() { return familyPlanningMethod; }
        public void setFamilyPlanningMethod(String familyPlanningMethod) { this.familyPlanningMethod = familyPlanningMethod; }
    }

    public static class AllergyItem {
        private String category; // Drug, Food, Environmental
        private boolean hasAllergy;
        private String substanceAndReaction;

        public AllergyItem() {}
        public AllergyItem(String category, boolean hasAllergy, String substanceAndReaction) {
            this.category = category;
            this.hasAllergy = hasAllergy;
            this.substanceAndReaction = substanceAndReaction;
        }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public boolean isHasAllergy() { return hasAllergy; }
        public void setHasAllergy(boolean hasAllergy) { this.hasAllergy = hasAllergy; }
        public String getSubstanceAndReaction() { return substanceAndReaction; }
        public void setSubstanceAndReaction(String substanceAndReaction) { this.substanceAndReaction = substanceAndReaction; }
    }

    public static class CurrentMedicationItem {
        private String medicationName;
        private String dosage;
        private String frequencyPerDay;
        private String duration;
        private String prescribedBy; // Doctor / Self

        public CurrentMedicationItem() {}
        public CurrentMedicationItem(String medicationName, String dosage, String frequencyPerDay, String duration, String prescribedBy) {
            this.medicationName = medicationName;
            this.dosage = dosage;
            this.frequencyPerDay = frequencyPerDay;
            this.duration = duration;
            this.prescribedBy = prescribedBy;
        }
        public String getMedicationName() { return medicationName; }
        public void setMedicationName(String medicationName) { this.medicationName = medicationName; }
        public String getDosage() { return dosage; }
        public void setDosage(String dosage) { this.dosage = dosage; }
        public String getFrequencyPerDay() { return frequencyPerDay; }
        public void setFrequencyPerDay(String frequencyPerDay) { this.frequencyPerDay = frequencyPerDay; }
        public String getDuration() { return duration; }
        public void setDuration(String duration) { this.duration = duration; }
        public String getPrescribedBy() { return prescribedBy; }
        public void setPrescribedBy(String prescribedBy) { this.prescribedBy = prescribedBy; }
    }

    public static class ImmunizationItem {
        private String vaccineName;
        private boolean taken;
        private String dateOrYear;
        private Integer doseCount;

        public ImmunizationItem() {}
        public ImmunizationItem(String vaccineName, boolean taken, String dateOrYear, Integer doseCount) {
            this.vaccineName = vaccineName;
            this.taken = taken;
            this.dateOrYear = dateOrYear;
            this.doseCount = doseCount;
        }
        public String getVaccineName() { return vaccineName; }
        public void setVaccineName(String vaccineName) { this.vaccineName = vaccineName; }
        public boolean isTaken() { return taken; }
        public void setTaken(boolean taken) { this.taken = taken; }
        public String getDateOrYear() { return dateOrYear; }
        public void setDateOrYear(String dateOrYear) { this.dateOrYear = dateOrYear; }
        public Integer getDoseCount() { return doseCount; }
        public void setDoseCount(Integer doseCount) { this.doseCount = doseCount; }
    }

    public VitalSignsDto getLatestVitals() { return latestVitals; }
    public void setLatestVitals(VitalSignsDto latestVitals) { this.latestVitals = latestVitals; }
    public List<ChronicIllnessItem> getChronicIllnesses() { return chronicIllnesses; }
    public void setChronicIllnesses(List<ChronicIllnessItem> chronicIllnesses) { this.chronicIllnesses = chronicIllnesses; }
    public List<SurgicalHistoryItem> getSurgicalHistories() { return surgicalHistories; }
    public void setSurgicalHistories(List<SurgicalHistoryItem> surgicalHistories) { this.surgicalHistories = surgicalHistories; }
    public List<FamilyHistoryItem> getFamilyHistories() { return familyHistories; }
    public void setFamilyHistories(List<FamilyHistoryItem> familyHistories) { this.familyHistories = familyHistories; }
    public LifestyleDto getLifestyle() { return lifestyle; }
    public void setLifestyle(LifestyleDto lifestyle) { this.lifestyle = lifestyle; }
    public MaternalHealthDto getMaternalHealth() { return maternalHealth; }
    public void setMaternalHealth(MaternalHealthDto maternalHealth) { this.maternalHealth = maternalHealth; }
    public List<AllergyItem> getAllergies() { return allergies; }
    public void setAllergies(List<AllergyItem> allergies) { this.allergies = allergies; }
    public List<CurrentMedicationItem> getCurrentMedications() { return currentMedications; }
    public void setCurrentMedications(List<CurrentMedicationItem> currentMedications) { this.currentMedications = currentMedications; }
    public List<ImmunizationItem> getImmunizations() { return immunizations; }
    public void setImmunizations(List<ImmunizationItem> immunizations) { this.immunizations = immunizations; }
    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
