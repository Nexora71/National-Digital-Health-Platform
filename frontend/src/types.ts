export interface DigitalHealthCard {
  patientId: string;
  healthId: string;
  fullName: string;
  dateOfBirth: string;
  gender: string;
  bloodGroup: string;
  nidMasked: string;
  emergencyContact: string;
  cardToken: string;
  qrCodeContent: string;
  status: string;

  // Extended Step 1 & Step 11 fields
  phone?: string;
  address?: string;
  fatherName?: string;
  motherName?: string;
  spouseName?: string;
  maritalStatus?: string;
  email?: string;
  occupation?: string;
  educationLevel?: string;
  religion?: string;
  permanentAddress?: string;
  villageOrMohalla?: string;
  unionOrWard?: string;
  upazilaOrThana?: string;
  district?: string;
  division?: string;
  registrationNumber?: string;
  dataEnteredBy?: string;
  verifiedBy?: string;
  anonymizedResearchConsent?: boolean;
}

export interface VitalSigns {
  temperature?: number;
  temperatureUnit?: string;
  bloodPressureSystolic?: number;
  bloodPressureDiastolic?: number;
  pulseRate?: number;
  respiratoryRate?: number;
  spo2?: number;
  weightKg?: number;
  heightCm?: number;
  bmi?: number;
  bloodGlucoseMmol?: number;
  physicalExamNotes?: string;
}

export interface ChronicIllnessItem {
  conditionName: string;
  present: boolean;
  durationYears: string;
}

export interface SurgicalHistoryItem {
  year: string;
  reasonOrProcedure: string;
  hospitalName: string;
}

export interface FamilyHistoryItem {
  relation: string;
  diabetes: boolean;
  hypertension: boolean;
  heartDisease: boolean;
  cancer: boolean;
  others: string;
}

export interface LifestyleInfo {
  smokingStatus: string;
  betelLeafOrJorda: string;
  physicalActivity: string;
  drinkingWaterSource: string;
  sanitationType: string;
}

export interface MaternalHealthInfo {
  pregnantStatus: string;
  gestationalWeeks?: number;
  childrenCount?: number;
  lmpDate?: string;
  familyPlanningMethod?: string;
}

export interface AllergyItem {
  category: string;
  hasAllergy: boolean;
  substanceAndReaction: string;
}

export interface CurrentMedicationItem {
  medicationName: string;
  dosage: string;
  frequencyPerDay: string;
  duration: string;
  prescribedBy: string;
}

export interface ImmunizationItem {
  vaccineName: string;
  taken: boolean;
  dateOrYear: string;
  doseCount?: number;
}

export interface PatientEhrProfile {
  latestVitals: VitalSigns;
  chronicIllnesses: ChronicIllnessItem[];
  surgicalHistories: SurgicalHistoryItem[];
  familyHistories: FamilyHistoryItem[];
  lifestyle: LifestyleInfo;
  maternalHealth: MaternalHealthInfo;
  allergies: AllergyItem[];
  currentMedications: CurrentMedicationItem[];
  immunizations: ImmunizationItem[];
  updatedAt?: string;
}

export interface Condition {
  id?: string;
  code?: string;
  description: string;
  clinicalStatus?: string;
  notes?: string;
}

export interface Medication {
  id?: string;
  medicationName: string;
  dosage: string;
  frequency: string;
  duration: string;
  instructions: string;
}

export interface DiagnosticReport {
  id?: string;
  testCode: string;
  testName: string;
  status?: string;
  issuedDate?: string;
  resultSummary: string;
  fileUrl?: string;
  clinicalNotes?: string;
}

export interface MedicalTimelineItem {
  encounterId: string;
  visitDate: string;
  encounterType: string;
  hospitalCode: string;
  hospitalName: string;
  hospitalDistrict: string;
  doctorName: string;
  doctorSpecialty: string;
  chiefComplaint: string;
  clinicalNotes: string;

  // Extended Step 2, 3, 8, 9, 10 fields
  symptoms?: string;
  complaintDuration?: string;
  severity?: string;
  patientType?: string;
  temperature?: number;
  temperatureUnit?: string;
  bloodPressureSystolic?: number;
  bloodPressureDiastolic?: number;
  pulseRate?: number;
  respiratoryRate?: number;
  spo2?: number;
  weightKg?: number;
  heightCm?: number;
  bmi?: number;
  bloodGlucoseMmol?: number;
  physicalExamNotes?: string;
  provisionalDiagnosis?: string;
  finalDiagnosis?: string;
  icd10Code?: string;
  treatmentProcedure?: string;
  nursingCarePlan?: string;
  progressNote?: string;
  advice?: string;
  department?: string;
  followUpDate?: string;
  referralTo?: string;
  referralReason?: string;
  patientDisposition?: string;
  dischargeDate?: string;
  dischargeSummary?: string;
  feeTypes?: string;
  totalBillBdt?: number;
  paidAmountBdt?: number;
  dueAmountBdt?: number;
  paymentMethod?: string;

  conditions: Condition[];
  medications: Medication[];
  diagnosticReports: DiagnosticReport[];
}

export interface Hospital {
  id: string;
  code: string;
  name: string;
  facilityType: string;
  district: string;
}

export interface Doctor {
  id: string;
  hospital?: Hospital;
  bmdcRegNumber: string;
  fullName: string;
  specialty: string;
  email: string;
}

export interface ConsentRecord {
  id: string;
  patientId: string;
  hospital?: Hospital;
  doctor?: Doctor;
  scope: string;
  validFrom: string;
  validUntil: string;
  status: string;
  purpose: string;
}

export interface DuplicateCheckResponse {
  duplicateDetected: boolean;
  testCode?: string;
  testName?: string;
  warningMessage?: string;
  previousTestDate?: string;
  previousHospitalName?: string;
  previousDoctorName?: string;
  previousResultSummary?: string;
  daysAgo?: number;
}

export interface AccessLog {
  id: string;
  actorType: string;
  actorName: string;
  hospital?: Hospital;
  action: string;
  justification: string;
  accessedAt: string;
}

export interface MriStudy {
  accessionNumber: string;
  modality: 'MR' | 'CT' | 'CR';
  studyDescription: string;
  bodyPart: string;
  fieldStrength: string;
  contrastUsed: boolean;
  contrastAgent?: string;
  totalSlices: number;
  sliceThickness: string;
  performingHospital: string;
  radiologistName: string;
  impression: string;
  findings: string[];
  recommendation: string;
  dicomUid: string;
}

export interface CdssAlert {
  id: string;
  type: 'DUPLICATE_ORDER' | 'DRUG_INTERACTION' | 'ALLERGY_ALERT' | 'CLINICAL_REMINDER';
  severity: 'HIGH' | 'MEDIUM' | 'INFO';
  title: string;
  message: string;
  recommendation: string;
  sourceGuideline?: string;
}

export interface CpoeOrder {
  id: string;
  category: 'MEDICATION' | 'LABORATORY' | 'IMAGING_MRI' | 'PROCEDURE';
  itemName: string;
  details: string;
  urgency: 'ROUTINE' | 'URGENT' | 'STAT';
  orderedBy: string;
  status: 'ORDERED' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';
  cdssChecked: boolean;
  orderedAt: string;
}
