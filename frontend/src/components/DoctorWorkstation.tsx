import React, { useState, useEffect } from 'react';
import {
  Building2,
  Stethoscope,
  QrCode,
  Search,
  AlertTriangle,
  ShieldAlert,
  CheckCircle2,
  Plus,
  Trash2,
  FileCheck,
  Lock,
  Activity,
  ClipboardList,
  Receipt,
  CalendarClock,
  HeartPulse,
  ClipboardCheck
} from 'lucide-react';
import type {
  Hospital,
  Doctor,
  DigitalHealthCard,
  DuplicateCheckResponse,
  PatientEhrProfile
} from '../types';
import { api } from '../api';

interface DoctorWorkstationProps {
  hospitals: Hospital[];
  currentCard: DigitalHealthCard | null;
  ehrProfile?: PatientEhrProfile | null;
  onPatientLoaded: (card: DigitalHealthCard) => void;
  onRefreshTimeline: () => void;
  onOpenMriViewer?: () => void;
  onOpenClinicalIntake?: () => void;
}

const SYMPTOM_CHIPS = [
  'Fever (জ্বর)',
  'Cough (কাশি)',
  'Headache (মাথাব্যথা)',
  'Nausea/Vomiting (বমি)',
  'Diarrhea (ডায়রিয়া)',
  'Dyspnea (শ্বাসকষ্ট)',
  'Chest Pain (বুক ব্যথা)',
  'Body Ache (শরীর ব্যথা)',
  'Rash (চর্মরোগ)',
  'Weakness (দুর্বলতা)'
];

const FEE_TYPE_OPTIONS = [
  'Registration',
  'Consultation',
  'Lab/Test',
  'Medicine',
  'Bed Charge'
];

export const DoctorWorkstation: React.FC<DoctorWorkstationProps> = ({
  hospitals,
  currentCard,
  ehrProfile,
  onPatientLoaded,
  onRefreshTimeline,
  onOpenMriViewer,
  onOpenClinicalIntake,
}) => {
  const [selectedHospitalId, setSelectedHospitalId] = useState<string>('');
  const [doctors, setDoctors] = useState<Doctor[]>([]);
  const [selectedDoctorId, setSelectedDoctorId] = useState<string>('');
  const [searchHealthId, setSearchHealthId] = useState('HID-2026-884219');
  const [searchToken, setSearchToken] = useState('HC-DEMO-RAHIM-2026-X88');
  const [searchMode, setSearchMode] = useState<'id' | 'qr'>('qr');
  const [searching, setSearching] = useState(false);
  const [searchError, setSearchError] = useState<string | null>(null);

  // Consent status
  const [hasConsent, setHasConsent] = useState<boolean | null>(null);
  const [checkingConsent, setCheckingConsent] = useState(false);
  const [breakGlassReason, setBreakGlassReason] = useState('');
  const [showBreakGlassModal, setShowBreakGlassModal] = useState(false);

  // Consultation sub-step tab
  const [consultTab, setConsultTab] = useState<'complaints_vitals' | 'cpoe_rx' | 'diagnosis' | 'disposition_billing'>('complaints_vitals');

  // Step 2: Present Complaints
  const [encounterType, setEncounterType] = useState('OPD');
  const [patientType, setPatientType] = useState('Follow-up');
  const [chiefComplaint, setChiefComplaint] = useState('');
  const [selectedSymptoms, setSelectedSymptoms] = useState<string[]>([]);
  const [complaintDuration, setComplaintDuration] = useState('');
  const [severity, setSeverity] = useState('Moderate');
  const [clinicalNotes, setClinicalNotes] = useState('');

  // Step 3: Encounter Vitals
  const [temperature, setTemperature] = useState<string>('');
  const [temperatureUnit, setTemperatureUnit] = useState<'F' | 'C'>('F');
  const [bpSystolic, setBpSystolic] = useState<string>('');
  const [bpDiastolic, setBpDiastolic] = useState<string>('');
  const [pulseRate, setPulseRate] = useState<string>('');
  const [respiratoryRate, setRespiratoryRate] = useState<string>('');
  const [spo2, setSpo2] = useState<string>('');
  const [weightKg, setWeightKg] = useState<string>('');
  const [heightCm, setHeightCm] = useState<string>('');
  const [bloodGlucoseMmol, setBloodGlucoseMmol] = useState<string>('');
  const [physicalExamNotes, setPhysicalExamNotes] = useState<string>('');

  // Step 7: Medications & Test Ordering (CPOE)
  const [medications, setMedications] = useState<{ medicationName: string; dosage: string; frequency: string; duration: string; instructions: string }[]>([
    { medicationName: 'Tab. Empagliflozin', dosage: '10mg', frequency: '1+0+0', duration: '30 days', instructions: 'Take in morning' }
  ]);
  const [selectedTestCode, setSelectedTestCode] = useState('HBA1C');
  const [duplicateAlert, setDuplicateAlert] = useState<DuplicateCheckResponse | null>(null);

  // Step 8: Diagnosis & Treatment
  const [provisionalDiagnosis, setProvisionalDiagnosis] = useState('');
  const [finalDiagnosis, setFinalDiagnosis] = useState('Type 2 Diabetes Mellitus follow-up');
  const [icd10Code, setIcd10Code] = useState('E11.9');
  const [treatmentProcedure, setTreatmentProcedure] = useState('');
  const [nursingCarePlan, setNursingCarePlan] = useState('');
  const [progressNote, setProgressNote] = useState('');
  const [advice, setAdvice] = useState('Maintain diabetic diet, daily 30-min walk, monitor fasting glucose.');

  // Step 9: Appointment, Referral & Discharge
  const [department, setDepartment] = useState('Medicine');
  const [patientDisposition, setPatientDisposition] = useState('OPD');
  const [followUpDate, setFollowUpDate] = useState('');
  const [referralTo, setReferralTo] = useState('');
  const [referralReason, setReferralReason] = useState('');
  const [dischargeDate, setDischargeDate] = useState('');
  const [dischargeSummary, setDischargeSummary] = useState('');

  // Step 10: Billing Record
  const [selectedFeeTypes, setSelectedFeeTypes] = useState<string[]>(['Consultation']);
  const [totalBillBdt, setTotalBillBdt] = useState<string>('500');
  const [paidAmountBdt, setPaidAmountBdt] = useState<string>('500');
  const [paymentMethod, setPaymentMethod] = useState('Cash');

  const [submittingEncounter, setSubmittingEncounter] = useState(false);
  const [submitSuccess, setSubmitSuccess] = useState(false);
  const [submitError, setSubmitError] = useState<string | null>(null);

  // Pre-select Hospital B (CMCH) by default for cross-hospital demo
  useEffect(() => {
    if (hospitals.length > 0 && !selectedHospitalId) {
      const hospB = hospitals.find(h => h.code.includes('CMCH')) || hospitals[1] || hospitals[0];
      setSelectedHospitalId(hospB.id);
    }
  }, [hospitals, selectedHospitalId]);

  // Load doctors for selected hospital
  useEffect(() => {
    if (selectedHospitalId) {
      api.getDoctorsByHospital(selectedHospitalId).then(docs => {
        setDoctors(docs);
        if (docs.length > 0) setSelectedDoctorId(docs[0].id);
      }).catch(console.error);
    }
  }, [selectedHospitalId]);

  // Check consent when patient or hospital changes
  useEffect(() => {
    if (currentCard && selectedHospitalId) {
      let activeFlag = true;
      setCheckingConsent(true);
      api.checkConsent(currentCard.patientId, selectedHospitalId)
        .then(active => {
          if (activeFlag) {
            setHasConsent(active);
            setCheckingConsent(false);
          }
        })
        .catch(() => {
          if (activeFlag) {
            setHasConsent(false);
            setCheckingConsent(false);
          }
        });
      return () => { activeFlag = false; };
    }
  }, [currentCard, selectedHospitalId]);

  // Check for duplicate test when testCode changes
  useEffect(() => {
    if (currentCard && selectedTestCode) {
      api.checkDuplicateTest(currentCard.patientId, selectedTestCode)
        .then(res => {
          if (res.duplicateDetected) {
            setDuplicateAlert(res);
          } else {
            setDuplicateAlert(null);
          }
        })
        .catch(console.error);
    } else {
      setDuplicateAlert(null);
    }
  }, [currentCard, selectedTestCode]);

  const handleSearchPatient = async () => {
    setSearching(true);
    setSearchError(null);
    try {
      let card: DigitalHealthCard;
      if (searchMode === 'id') {
        card = await api.getCardByHealthId(searchHealthId.trim());
      } else {
        card = await api.getCardByToken(searchToken.trim());
      }
      onPatientLoaded(card);
    } catch {
      setSearchError('Patient record or card token not found.');
    } finally {
      setSearching(false);
    }
  };

  const handleSimulateConsent = async () => {
    if (!currentCard || !selectedHospitalId) return;
    try {
      await api.grantConsent({
        patientId: currentCard.patientId,
        hospitalId: selectedHospitalId,
        durationHours: 4,
        purpose: 'Outpatient consultation'
      });
      setHasConsent(true);
      onRefreshTimeline();
    } catch (e) {
      console.error(e);
    }
  };

  const handleBreakGlassSubmit = async () => {
    if (!currentCard || !selectedHospitalId || !selectedDoctorId || !breakGlassReason.trim()) return;
    try {
      await api.breakGlass({
        patientId: currentCard.patientId,
        hospitalId: selectedHospitalId,
        doctorId: selectedDoctorId,
        reason: breakGlassReason.trim()
      });
      setShowBreakGlassModal(false);
      setHasConsent(true);
      onRefreshTimeline();
    } catch (e) {
      console.error(e);
    }
  };

  const prefillProfileVitals = () => {
    const v = ehrProfile?.latestVitals;
    if (!v) return;
    if (v.temperature !== undefined) setTemperature(String(v.temperature));
    if (v.temperatureUnit === 'C' || v.temperatureUnit === 'F') setTemperatureUnit(v.temperatureUnit);
    if (v.bloodPressureSystolic !== undefined) setBpSystolic(String(v.bloodPressureSystolic));
    if (v.bloodPressureDiastolic !== undefined) setBpDiastolic(String(v.bloodPressureDiastolic));
    if (v.pulseRate !== undefined) setPulseRate(String(v.pulseRate));
    if (v.respiratoryRate !== undefined) setRespiratoryRate(String(v.respiratoryRate));
    if (v.spo2 !== undefined) setSpo2(String(v.spo2));
    if (v.weightKg !== undefined) setWeightKg(String(v.weightKg));
    if (v.heightCm !== undefined) setHeightCm(String(v.heightCm));
    if (v.bloodGlucoseMmol !== undefined) setBloodGlucoseMmol(String(v.bloodGlucoseMmol));
    if (v.physicalExamNotes) setPhysicalExamNotes(v.physicalExamNotes);
  };

  const toggleSymptom = (sym: string) => {
    setSelectedSymptoms(prev =>
      prev.includes(sym) ? prev.filter(s => s !== sym) : [...prev, sym]
    );
  };

  const toggleFeeType = (fee: string) => {
    setSelectedFeeTypes(prev =>
      prev.includes(fee) ? prev.filter(f => f !== fee) : [...prev, fee]
    );
  };

  const parseNum = (val: string) => {
    const n = parseFloat(val);
    return Number.isFinite(n) ? n : undefined;
  };
  const parseIntVal = (val: string) => {
    const n = parseInt(val, 10);
    return Number.isFinite(n) ? n : undefined;
  };

  const liveBmi = (() => {
    const w = parseNum(weightKg);
    const h = parseNum(heightCm);
    if (!w || !h || h <= 0) return null;
    return Math.round((w / Math.pow(h / 100, 2)) * 10) / 10;
  })();

  const totalBillNum = parseNum(totalBillBdt) ?? 0;
  const paidNum = parseNum(paidAmountBdt) ?? 0;
  const dueNum = Math.max(0, totalBillNum - paidNum);

  const activeAllergies = ehrProfile?.allergies?.filter(a => a.hasAllergy) || [];
  const activeChronics = ehrProfile?.chronicIllnesses?.filter(c => c.present) || [];

  const handleAddEncounter = async () => {
    if (!currentCard || !selectedHospitalId || !selectedDoctorId) return;
    setSubmittingEncounter(true);
    setSubmitError(null);
    try {
      const conditionsPayload = finalDiagnosis.trim()
        ? [{
            code: icd10Code.trim() || undefined,
            description: finalDiagnosis.trim(),
            clinicalStatus: 'ACTIVE'
          }]
        : [];

      await api.createEncounter({
        patientId: currentCard.patientId,
        hospitalId: selectedHospitalId,
        doctorId: selectedDoctorId,
        encounterType,
        patientType,
        chiefComplaint,
        clinicalNotes,
        symptoms: selectedSymptoms.join(', '),
        complaintDuration: complaintDuration.trim() || undefined,
        severity,
        temperature: parseNum(temperature),
        temperatureUnit,
        bloodPressureSystolic: parseIntVal(bpSystolic),
        bloodPressureDiastolic: parseIntVal(bpDiastolic),
        pulseRate: parseIntVal(pulseRate),
        respiratoryRate: parseIntVal(respiratoryRate),
        spo2: parseIntVal(spo2),
        weightKg: parseNum(weightKg),
        heightCm: parseNum(heightCm),
        bloodGlucoseMmol: parseNum(bloodGlucoseMmol),
        physicalExamNotes: physicalExamNotes.trim() || undefined,
        provisionalDiagnosis: provisionalDiagnosis.trim() || undefined,
        finalDiagnosis: finalDiagnosis.trim() || undefined,
        icd10Code: icd10Code.trim() || undefined,
        treatmentProcedure: treatmentProcedure.trim() || undefined,
        nursingCarePlan: nursingCarePlan.trim() || undefined,
        progressNote: progressNote.trim() || undefined,
        advice: advice.trim() || undefined,
        department,
        followUpDate: followUpDate || undefined,
        referralTo: referralTo.trim() || undefined,
        referralReason: referralReason.trim() || undefined,
        patientDisposition,
        dischargeDate: dischargeDate || undefined,
        dischargeSummary: dischargeSummary.trim() || undefined,
        feeTypes: selectedFeeTypes.join(', '),
        totalBillBdt: parseNum(totalBillBdt),
        paidAmountBdt: parseNum(paidAmountBdt),
        paymentMethod,
        conditions: conditionsPayload,
        medications: medications.filter(m => m.medicationName.trim().length > 0),
        diagnosticReports: selectedTestCode && !duplicateAlert ? [{
          testCode: selectedTestCode,
          testName: selectedTestCode === 'HBA1C'
            ? 'HbA1c (Glycated Hemoglobin)'
            : selectedTestCode === 'MRI_BRAIN'
            ? 'MRI of Brain & Cranium (1.5T with Contrast)'
            : selectedTestCode === 'SERUM_CREATININE'
            ? 'Serum Creatinine & eGFR'
            : selectedTestCode,
          status: 'ORDERED',
          resultSummary: 'Order sent to laboratory'
        }] : []
      });

      setSubmitSuccess(true);
      onRefreshTimeline();
      setTimeout(() => setSubmitSuccess(false), 3500);
      setChiefComplaint('');
      setClinicalNotes('');
      setSelectedSymptoms([]);
    } catch (e: any) {
      setSubmitError(e?.response?.data?.message || 'Failed to save clinical encounter.');
    } finally {
      setSubmittingEncounter(false);
    }
  };

  return (
    <div className="space-y-5">
      {/* Provider & Facility Selector Banner */}
      <div className="bg-white p-4 sm:p-5 rounded-2xl shadow-xs border border-slate-200 grid grid-cols-1 md:grid-cols-2 gap-4">
        <div>
          <label className="block text-xs font-bold uppercase tracking-wider text-slate-500 mb-1.5 flex items-center gap-1.5">
            <Building2 className="w-4 h-4 text-emerald-600" /> Current Hospital / Facility
          </label>
          <select
            value={selectedHospitalId}
            onChange={(e) => setSelectedHospitalId(e.target.value)}
            className="w-full bg-slate-50 border border-slate-300 rounded-xl px-3.5 py-2.5 text-sm font-semibold text-slate-800 focus:ring-2 focus:ring-emerald-500 outline-hidden"
          >
            {hospitals.map(h => (
              <option key={h.id} value={h.id}>
                {h.name} ({h.district})
              </option>
            ))}
          </select>
        </div>

        <div>
          <label className="block text-xs font-bold uppercase tracking-wider text-slate-500 mb-1.5 flex items-center gap-1.5">
            <Stethoscope className="w-4 h-4 text-emerald-600" /> Attending Clinician
          </label>
          <select
            value={selectedDoctorId}
            onChange={(e) => setSelectedDoctorId(e.target.value)}
            className="w-full bg-slate-50 border border-slate-300 rounded-xl px-3.5 py-2.5 text-sm font-semibold text-slate-800 focus:ring-2 focus:ring-emerald-500 outline-hidden"
          >
            {doctors.map(d => (
              <option key={d.id} value={d.id}>
                {d.fullName} — {d.specialty} (BMDC: {d.bmdcRegNumber})
              </option>
            ))}
          </select>
        </div>
      </div>

      {/* Patient Lookup Bar */}
      <div className="bg-white p-4 sm:p-5 rounded-2xl shadow-xs border border-slate-200">
        <div className="flex flex-wrap items-center justify-between gap-3 mb-3">
          <div className="flex items-center gap-2">
            <QrCode className="w-5 h-5 text-emerald-600" />
            <h3 className="font-bold text-slate-900 text-sm">Patient QR Identification & Health ID Lookup</h3>
          </div>
          <div className="flex bg-slate-100 p-1 rounded-lg text-xs">
            <button
              onClick={() => setSearchMode('qr')}
              className={`px-3 py-1 rounded-md font-medium transition ${
                searchMode === 'qr' ? 'bg-white shadow-xs text-emerald-700 font-bold' : 'text-slate-600'
              }`}
            >
              Scan / Enter QR Token
            </button>
            <button
              onClick={() => setSearchMode('id')}
              className={`px-3 py-1 rounded-md font-medium transition ${
                searchMode === 'id' ? 'bg-white shadow-xs text-emerald-700 font-bold' : 'text-slate-600'
              }`}
            >
              Health ID (HID)
            </button>
          </div>
        </div>

        <div className="flex gap-2">
          {searchMode === 'qr' ? (
            <input
              type="text"
              value={searchToken}
              onChange={(e) => setSearchToken(e.target.value)}
              placeholder="e.g. HC-DEMO-RAHIM-2026-X88"
              className="flex-1 bg-slate-50 border border-slate-300 rounded-xl px-4 py-2.5 text-sm font-mono text-slate-800 focus:ring-2 focus:ring-emerald-500 outline-hidden"
            />
          ) : (
            <input
              type="text"
              value={searchHealthId}
              onChange={(e) => setSearchHealthId(e.target.value)}
              placeholder="e.g. HID-2026-884219"
              className="flex-1 bg-slate-50 border border-slate-300 rounded-xl px-4 py-2.5 text-sm font-mono text-slate-800 focus:ring-2 focus:ring-emerald-500 outline-hidden"
            />
          )}
          <button
            onClick={handleSearchPatient}
            disabled={searching}
            className="px-5 py-2.5 bg-emerald-600 hover:bg-emerald-700 disabled:bg-slate-300 text-white font-medium text-sm rounded-xl transition flex items-center gap-2 shadow-xs"
          >
            <Search className="w-4 h-4" /> {searching ? 'Searching...' : 'Lookup Patient'}
          </button>
        </div>

        {searchError && (
          <p className="text-xs text-red-600 mt-2 font-medium">{searchError}</p>
        )}
      </div>

      {/* Patient Profile, Allergy Alert Strip & Consent Banner */}
      {currentCard && (
        <div className="bg-white rounded-2xl shadow-xs border border-slate-200 overflow-hidden">
          <div className="p-5 border-b border-slate-100 flex flex-wrap items-center justify-between gap-4 bg-slate-50/80">
            <div className="flex items-center gap-3">
              <div className="w-11 h-11 rounded-full bg-emerald-600 text-white flex items-center justify-center font-bold text-base shadow-sm">
                {currentCard.fullName.charAt(0)}
              </div>
              <div>
                <div className="flex flex-wrap items-center gap-2">
                  <h3 className="font-bold text-slate-900 text-base">{currentCard.fullName}</h3>
                  <span className="font-mono text-xs font-semibold px-2 py-0.5 bg-emerald-100 text-emerald-800 rounded">
                    {currentCard.healthId}
                  </span>
                  <span className="text-xs font-bold px-2 py-0.5 bg-red-100 text-red-700 rounded">
                    {currentCard.bloodGroup}
                  </span>
                </div>
                <p className="text-xs text-slate-500 mt-0.5">
                  DOB: {currentCard.dateOfBirth} • Gender: {currentCard.gender} • Phone: {currentCard.phone || currentCard.emergencyContact} • NID: {currentCard.nidMasked}
                </p>
              </div>
            </div>

            <div className="flex items-center gap-2">
              {onOpenClinicalIntake && (
                <button
                  onClick={onOpenClinicalIntake}
                  className="px-3 py-1.5 bg-white hover:bg-slate-100 text-slate-700 border border-slate-300 rounded-xl text-xs font-semibold flex items-center gap-1.5 transition"
                >
                  <ClipboardCheck className="w-3.5 h-3.5 text-emerald-600" /> Clinical Intake (Steps 3–6)
                </button>
              )}
              {checkingConsent ? (
                <span className="text-xs text-slate-400">Verifying consent...</span>
              ) : hasConsent ? (
                <div className="flex items-center gap-1.5 px-3 py-1.5 bg-emerald-100 text-emerald-800 rounded-full text-xs font-semibold">
                  <CheckCircle2 className="w-4 h-4 text-emerald-600" /> Active Consent Granted
                </div>
              ) : (
                <div className="flex items-center gap-1.5 px-3 py-1.5 bg-amber-100 text-amber-800 rounded-full text-xs font-semibold">
                  <Lock className="w-4 h-4 text-amber-600" /> Consent Required
                </div>
              )}
            </div>
          </div>

          {/* Pinned Clinical Risk & Allergy Alert Strip */}
          {(activeAllergies.length > 0 || activeChronics.length > 0) && (
            <div className="px-5 py-3 bg-gradient-to-r from-red-50 via-amber-50 to-slate-50 border-b border-red-200/80 flex flex-wrap items-center justify-between gap-3">
              <div className="flex flex-wrap items-center gap-2 text-xs">
                {activeAllergies.length > 0 && (
                  <div className="inline-flex items-center gap-1.5 px-2.5 py-1 bg-red-100 border border-red-300 text-red-900 rounded-lg font-bold">
                    <AlertTriangle className="w-3.5 h-3.5 text-red-600" />
                    <span>Allergy Alert:</span>
                    <span className="font-semibold">
                      {activeAllergies.map(a => `${a.category}: ${a.substanceAndReaction}`).join(' | ')}
                    </span>
                  </div>
                )}
                {activeChronics.length > 0 && (
                  <div className="inline-flex items-center gap-1.5 px-2.5 py-1 bg-amber-100 border border-amber-300 text-amber-900 rounded-lg font-semibold">
                    <HeartPulse className="w-3.5 h-3.5 text-amber-700" />
                    <span>Chronic: {activeChronics.map(c => c.conditionName).join(', ')}</span>
                  </div>
                )}
              </div>
              {ehrProfile?.latestVitals?.bloodPressureSystolic && (
                <span className="text-[11px] font-mono font-semibold text-slate-600">
                  Last Vitals: BP {ehrProfile.latestVitals.bloodPressureSystolic}/{ehrProfile.latestVitals.bloodPressureDiastolic} mmHg
                  {ehrProfile.latestVitals.spo2 ? ` • SpO2 ${ehrProfile.latestVitals.spo2}%` : ''}
                  {ehrProfile.latestVitals.bmi ? ` • BMI ${ehrProfile.latestVitals.bmi}` : ''}
                </span>
              )}
            </div>
          )}

          {/* If Consent is NOT granted, show Consent Wall / Emergency Break-Glass */}
          {!hasConsent && (
            <div className="p-6 bg-amber-50/70 border-b border-amber-200 text-center space-y-4">
              <div className="w-12 h-12 bg-amber-100 text-amber-700 rounded-full flex items-center justify-center mx-auto shadow-xs">
                <Lock className="w-6 h-6" />
              </div>
              <div className="max-w-md mx-auto">
                <h4 className="font-bold text-slate-900 text-base">Record Sharing Access Not Yet Authorized</h4>
                <p className="text-xs text-slate-600 mt-1 leading-relaxed">
                  This patient is registered at another hospital. Under Bangladesh DGHS privacy standards, cross-hospital medical history requires either patient consent or clinical emergency break-glass.
                </p>
              </div>

              <div className="flex flex-wrap items-center justify-center gap-3">
                <button
                  onClick={handleSimulateConsent}
                  className="px-5 py-2.5 bg-emerald-600 hover:bg-emerald-700 text-white font-semibold text-xs rounded-xl transition shadow-xs flex items-center gap-2"
                >
                  <CheckCircle2 className="w-4 h-4" /> Simulate Patient Approving 4-Hour Access
                </button>
                <button
                  onClick={() => setShowBreakGlassModal(true)}
                  className="px-5 py-2.5 bg-red-600 hover:bg-red-700 text-white font-semibold text-xs rounded-xl transition shadow-xs flex items-center gap-2"
                >
                  <ShieldAlert className="w-4 h-4" /> Emergency Break-Glass Override
                </button>
              </div>
            </div>
          )}

          {/* Clinical Workstation when consent is active */}
          {hasConsent && (
            <div className="p-5 sm:p-6 space-y-5">
              {submitSuccess && (
                <div className="p-3.5 bg-emerald-50 border border-emerald-200 text-emerald-800 rounded-xl text-xs font-semibold flex items-center gap-2">
                  <CheckCircle2 className="w-4 h-4" /> New clinical encounter, vitals, diagnosis, prescription & billing successfully synced to National EHR!
                </div>
              )}
              {submitError && (
                <div className="p-3.5 bg-red-50 border border-red-200 text-red-800 rounded-xl text-xs font-semibold">
                  {submitError}
                </div>
              )}

              {/* Consultation Step Tabs (Steps 2, 3, 7, 8, 9, 10) */}
              <div className="flex flex-wrap gap-2 border-b border-slate-200 pb-3">
                {[
                  { id: 'complaints_vitals' as const, label: '1. Complaints & Vitals (Steps 2–3)', icon: Activity },
                  { id: 'cpoe_rx' as const, label: '2. Lab/MRI CPOE & Rx (Step 7)', icon: FileCheck },
                  { id: 'diagnosis' as const, label: '3. Diagnosis & Care Plan (Step 8)', icon: ClipboardList },
                  { id: 'disposition_billing' as const, label: '4. Follow-up & Billing (Steps 9–10)', icon: Receipt }
                ].map(t => {
                  const Icon = t.icon;
                  const active = consultTab === t.id;
                  return (
                    <button
                      key={t.id}
                      type="button"
                      onClick={() => setConsultTab(t.id)}
                      className={`px-3.5 py-2 rounded-xl text-xs font-semibold flex items-center gap-1.5 transition border ${
                        active
                          ? 'bg-emerald-600 text-white border-emerald-600 shadow-xs'
                          : 'bg-slate-50 text-slate-600 border-slate-200 hover:bg-slate-100'
                      }`}
                    >
                      <Icon className="w-3.5 h-3.5" />
                      {t.label}
                    </button>
                  );
                })}
              </div>

              {/* TAB 1: Complaints & Vitals (Steps 2 & 3) */}
              {consultTab === 'complaints_vitals' && (
                <div className="space-y-5">
                  {/* Step 2: Present Complaints */}
                  <div className="p-4 bg-slate-50 rounded-xl border border-slate-200 space-y-4">
                    <div className="flex flex-wrap items-center justify-between gap-2">
                      <h4 className="text-xs font-bold uppercase tracking-wider text-slate-700">
                        Step 2: Present Complaints (বর্তমান সমস্যা)
                      </h4>
                      <div className="flex flex-wrap items-center gap-2 text-xs">
                        <select
                          value={patientType}
                          onChange={(e) => setPatientType(e.target.value)}
                          className="bg-white border border-slate-300 rounded-lg px-2.5 py-1 text-xs font-semibold text-slate-700"
                        >
                          <option value="New">New (নতুন রোগী)</option>
                          <option value="Follow-up">Follow-up (ফলো-আপ)</option>
                          <option value="Emergency">Emergency (জরুরি)</option>
                        </select>
                        <select
                          value={encounterType}
                          onChange={(e) => setEncounterType(e.target.value)}
                          className="bg-white border border-slate-300 rounded-lg px-2.5 py-1 text-xs font-semibold text-slate-700"
                        >
                          <option value="OPD">OPD Visit</option>
                          <option value="IPD">IPD Admission</option>
                          <option value="EMERGENCY">Emergency</option>
                        </select>
                      </div>
                    </div>

                    <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                      <div className="md:col-span-2">
                        <label className="block text-xs font-semibold text-slate-700 mb-1">Chief Complaint (মূল সমস্যা)</label>
                        <input
                          type="text"
                          value={chiefComplaint}
                          onChange={(e) => setChiefComplaint(e.target.value)}
                          placeholder="e.g. Follow-up for blood glucose control, slight dizziness"
                          className="w-full bg-white border border-slate-300 rounded-xl px-3.5 py-2 text-sm text-slate-800 focus:ring-2 focus:ring-emerald-500 outline-hidden"
                        />
                      </div>
                      <div className="grid grid-cols-2 gap-2">
                        <div>
                          <label className="block text-xs font-semibold text-slate-700 mb-1">Duration</label>
                          <input
                            type="text"
                            value={complaintDuration}
                            onChange={(e) => setComplaintDuration(e.target.value)}
                            placeholder="e.g. 5 days"
                            className="w-full bg-white border border-slate-300 rounded-xl px-3 py-2 text-sm text-slate-800 outline-hidden"
                          />
                        </div>
                        <div>
                          <label className="block text-xs font-semibold text-slate-700 mb-1">Severity</label>
                          <select
                            value={severity}
                            onChange={(e) => setSeverity(e.target.value)}
                            className="w-full bg-white border border-slate-300 rounded-xl px-2.5 py-2 text-sm text-slate-800 outline-hidden"
                          >
                            <option value="Mild">Mild (হালকা)</option>
                            <option value="Moderate">Moderate (মাঝারি)</option>
                            <option value="Severe">Severe (তীব্র)</option>
                          </select>
                        </div>
                      </div>
                    </div>

                    <div>
                      <label className="block text-xs font-semibold text-slate-700 mb-1.5">Symptoms (উপসর্গসমূহ)</label>
                      <div className="flex flex-wrap gap-1.5">
                        {SYMPTOM_CHIPS.map(sym => {
                          const selected = selectedSymptoms.includes(sym);
                          return (
                            <button
                              key={sym}
                              type="button"
                              onClick={() => toggleSymptom(sym)}
                              className={`px-2.5 py-1 rounded-full text-[11px] font-medium border transition ${
                                selected
                                  ? 'bg-emerald-600 text-white border-emerald-600'
                                  : 'bg-white text-slate-700 border-slate-300 hover:border-emerald-400'
                              }`}
                            >
                              {sym}
                            </button>
                          );
                        })}
                      </div>
                    </div>
                  </div>

                  {/* Step 3: Vital Signs Quick Entry */}
                  <div className="p-4 bg-slate-50 rounded-xl border border-slate-200 space-y-3">
                    <div className="flex flex-wrap items-center justify-between gap-2">
                      <h4 className="text-xs font-bold uppercase tracking-wider text-slate-700">
                        Step 3: Vital Signs & Physical Exam (গুরুত্বপূর্ণ শারীরিক পরিমাপ)
                      </h4>
                      <div className="flex items-center gap-2">
                        {liveBmi && (
                          <span className="px-2.5 py-0.5 rounded-full text-[11px] font-bold bg-emerald-100 text-emerald-800">
                            BMI: {liveBmi} kg/m²
                          </span>
                        )}
                        {ehrProfile?.latestVitals && (
                          <button
                            type="button"
                            onClick={prefillProfileVitals}
                            className="text-xs font-semibold text-emerald-700 hover:text-emerald-800 underline"
                          >
                            Load Latest Profile Vitals
                          </button>
                        )}
                      </div>
                    </div>

                    <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 text-xs">
                      <div>
                        <label className="block text-slate-600 font-semibold mb-1">Temp</label>
                        <div className="flex gap-1">
                          <input
                            type="number"
                            step="0.1"
                            value={temperature}
                            onChange={(e) => setTemperature(e.target.value)}
                            placeholder="98.6"
                            className="w-full bg-white border border-slate-300 rounded-lg px-2.5 py-1.5 text-sm"
                          />
                          <select
                            value={temperatureUnit}
                            onChange={(e) => setTemperatureUnit(e.target.value as 'F' | 'C')}
                            className="bg-white border border-slate-300 rounded-lg px-1.5 text-xs font-bold"
                          >
                            <option value="F">°F</option>
                            <option value="C">°C</option>
                          </select>
                        </div>
                      </div>
                      <div>
                        <label className="block text-slate-600 font-semibold mb-1">BP (Systolic/Diastolic)</label>
                        <div className="flex items-center gap-1">
                          <input
                            type="number"
                            value={bpSystolic}
                            onChange={(e) => setBpSystolic(e.target.value)}
                            placeholder="120"
                            className="w-full bg-white border border-slate-300 rounded-lg px-2 py-1.5 text-sm"
                          />
                          <span className="text-slate-400 font-bold">/</span>
                          <input
                            type="number"
                            value={bpDiastolic}
                            onChange={(e) => setBpDiastolic(e.target.value)}
                            placeholder="80"
                            className="w-full bg-white border border-slate-300 rounded-lg px-2 py-1.5 text-sm"
                          />
                        </div>
                      </div>
                      <div>
                        <label className="block text-slate-600 font-semibold mb-1">Pulse (bpm)</label>
                        <input
                          type="number"
                          value={pulseRate}
                          onChange={(e) => setPulseRate(e.target.value)}
                          placeholder="76"
                          className="w-full bg-white border border-slate-300 rounded-lg px-2.5 py-1.5 text-sm"
                        />
                      </div>
                      <div>
                        <label className="block text-slate-600 font-semibold mb-1">SpO2 (%)</label>
                        <input
                          type="number"
                          value={spo2}
                          onChange={(e) => setSpo2(e.target.value)}
                          placeholder="98"
                          className="w-full bg-white border border-slate-300 rounded-lg px-2.5 py-1.5 text-sm"
                        />
                      </div>
                      <div>
                        <label className="block text-slate-600 font-semibold mb-1">Weight (kg)</label>
                        <input
                          type="number"
                          step="0.1"
                          value={weightKg}
                          onChange={(e) => setWeightKg(e.target.value)}
                          placeholder="68"
                          className="w-full bg-white border border-slate-300 rounded-lg px-2.5 py-1.5 text-sm"
                        />
                      </div>
                      <div>
                        <label className="block text-slate-600 font-semibold mb-1">Height (cm)</label>
                        <input
                          type="number"
                          step="0.1"
                          value={heightCm}
                          onChange={(e) => setHeightCm(e.target.value)}
                          placeholder="168"
                          className="w-full bg-white border border-slate-300 rounded-lg px-2.5 py-1.5 text-sm"
                        />
                      </div>
                      <div>
                        <label className="block text-slate-600 font-semibold mb-1">Resp. Rate (/min)</label>
                        <input
                          type="number"
                          value={respiratoryRate}
                          onChange={(e) => setRespiratoryRate(e.target.value)}
                          placeholder="16"
                          className="w-full bg-white border border-slate-300 rounded-lg px-2.5 py-1.5 text-sm"
                        />
                      </div>
                      <div>
                        <label className="block text-slate-600 font-semibold mb-1">Glucose (mmol/L)</label>
                        <input
                          type="number"
                          step="0.1"
                          value={bloodGlucoseMmol}
                          onChange={(e) => setBloodGlucoseMmol(e.target.value)}
                          placeholder="7.8"
                          className="w-full bg-white border border-slate-300 rounded-lg px-2.5 py-1.5 text-sm"
                        />
                      </div>
                    </div>

                    <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                      <div>
                        <label className="block text-xs font-semibold text-slate-700 mb-1">Physical Examination Findings</label>
                        <input
                          type="text"
                          value={physicalExamNotes}
                          onChange={(e) => setPhysicalExamNotes(e.target.value)}
                          placeholder="e.g. Heart S1+S2 normal, chest clear, no pedal edema"
                          className="w-full bg-white border border-slate-300 rounded-xl px-3 py-2 text-xs text-slate-800"
                        />
                      </div>
                      <div>
                        <label className="block text-xs font-semibold text-slate-700 mb-1">Doctor Clinical Notes</label>
                        <input
                          type="text"
                          value={clinicalNotes}
                          onChange={(e) => setClinicalNotes(e.target.value)}
                          placeholder="e.g. Glycemic target slightly above range; review medication"
                          className="w-full bg-white border border-slate-300 rounded-xl px-3 py-2 text-xs text-slate-800"
                        />
                      </div>
                    </div>
                  </div>
                </div>
              )}

              {/* TAB 2: CPOE & Medications (Step 7) */}
              {consultTab === 'cpoe_rx' && (
                <div className="space-y-5">
                  {/* Duplicate Test Warning Banner (Clinical Decision Support) */}
                  <div className="p-5 bg-slate-50 rounded-xl border border-slate-200 space-y-3">
                    <div className="flex items-center justify-between">
                      <label className="text-xs font-bold uppercase tracking-wider text-slate-700 flex items-center gap-1.5">
                        <FileCheck className="w-4 h-4 text-emerald-600" /> Order Diagnostic Lab / Radiology Test (CPOE)
                      </label>
                      <span className="text-[11px] font-semibold text-emerald-700 bg-emerald-50 px-2 py-0.5 rounded border border-emerald-200">
                        Live CDSS Active
                      </span>
                    </div>

                    <select
                      value={selectedTestCode}
                      onChange={(e) => setSelectedTestCode(e.target.value)}
                      className="w-full bg-white border border-slate-300 rounded-xl px-3.5 py-2.5 text-sm font-semibold text-slate-800 focus:ring-2 focus:ring-emerald-500 outline-hidden"
                    >
                      <option value="">-- None / Select Lab or Radiology Test to Order --</option>
                      <option value="HBA1C">HbA1c (Glycated Hemoglobin) - Clinical Pathology</option>
                      <option value="MRI_BRAIN">MRI of Brain & Cranium (1.5T with Contrast) - Radiology</option>
                      <option value="SERUM_CREATININE">Serum Creatinine & eGFR - Biochemistry</option>
                      <option value="CBC">Complete Blood Count (CBC with ESR)</option>
                      <option value="LIPID_PROFILE">Lipid Profile (Cholesterol, Triglycerides)</option>
                      <option value="CHEST_XRAY">Chest X-Ray P/A View - Digital Imaging</option>
                    </select>

                    {duplicateAlert && duplicateAlert.duplicateDetected && (
                      <div className="p-4 bg-amber-50 border-2 border-amber-400 rounded-xl flex items-start gap-3 shadow-xs">
                        <AlertTriangle className="w-5 h-5 text-amber-600 shrink-0 mt-0.5" />
                        <div className="space-y-1">
                          <h4 className="font-bold text-amber-900 text-xs uppercase tracking-wider flex items-center gap-2">
                            Potential Duplicate Test Detected!
                            <span className="text-[10px] px-2 py-0.5 bg-amber-200 text-amber-900 rounded font-bold">
                              {duplicateAlert.daysAgo} Days Ago
                            </span>
                          </h4>
                          <p className="text-xs text-amber-800 leading-relaxed">
                            {duplicateAlert.warningMessage}
                          </p>
                          <div className="flex flex-wrap items-center gap-3 pt-1 text-[11px] font-semibold text-amber-900">
                            {onOpenMriViewer && (selectedTestCode === 'MRI_BRAIN' || duplicateAlert.testCode === 'MRI_BRAIN') && (
                              <button
                                type="button"
                                onClick={onOpenMriViewer}
                                className="inline-flex items-center gap-1 px-3 py-1 bg-emerald-700 hover:bg-emerald-600 text-white rounded-lg font-bold text-xs transition shadow-xs"
                              >
                                Open Existing 1.5T MRI (PACS)
                              </button>
                            )}
                            <button
                              type="button"
                              onClick={() => setSelectedTestCode('')}
                              className="underline hover:text-amber-950"
                            >
                              Cancel Duplicate Order (Save Patient ৳8,500)
                            </button>
                          </div>
                        </div>
                      </div>
                    )}
                  </div>

                  {/* Prescriptions Section */}
                  <div className="p-5 bg-slate-50 rounded-xl border border-slate-200 space-y-3">
                    <div className="flex items-center justify-between">
                      <label className="text-xs font-bold uppercase tracking-wider text-slate-700">
                        Step 7: Prescribed Medication (Rx / ব্যবস্থাপত্র)
                      </label>
                      <button
                        type="button"
                        onClick={() => setMedications([...medications, { medicationName: '', dosage: '', frequency: '1+0+1', duration: '30 days', instructions: 'After meals' }])}
                        className="text-xs text-emerald-700 hover:text-emerald-800 font-semibold flex items-center gap-1"
                      >
                        <Plus className="w-3.5 h-3.5" /> Add Medicine
                      </button>
                    </div>

                    <div className="space-y-2">
                      {medications.map((m, idx) => (
                        <div key={idx} className="grid grid-cols-1 sm:grid-cols-12 gap-2 bg-white p-3 rounded-xl border border-slate-200 items-center">
                          <input
                            type="text"
                            placeholder="Drug name (e.g. Tab. Empagliflozin)"
                            value={m.medicationName}
                            onChange={(e) => {
                              const updated = [...medications];
                              updated[idx].medicationName = e.target.value;
                              setMedications(updated);
                            }}
                            className="sm:col-span-4 bg-slate-50 border border-slate-200 rounded-lg px-2.5 py-1.5 text-xs font-semibold"
                          />
                          <input
                            type="text"
                            placeholder="Dose (10mg)"
                            value={m.dosage}
                            onChange={(e) => {
                              const updated = [...medications];
                              updated[idx].dosage = e.target.value;
                              setMedications(updated);
                            }}
                            className="sm:col-span-2 bg-slate-50 border border-slate-200 rounded-lg px-2.5 py-1.5 text-xs"
                          />
                          <input
                            type="text"
                            placeholder="Freq (1+0+1)"
                            value={m.frequency}
                            onChange={(e) => {
                              const updated = [...medications];
                              updated[idx].frequency = e.target.value;
                              setMedications(updated);
                            }}
                            className="sm:col-span-2 bg-slate-50 border border-slate-200 rounded-lg px-2.5 py-1.5 text-xs"
                          />
                          <input
                            type="text"
                            placeholder="Duration"
                            value={m.duration}
                            onChange={(e) => {
                              const updated = [...medications];
                              updated[idx].duration = e.target.value;
                              setMedications(updated);
                            }}
                            className="sm:col-span-3 bg-slate-50 border border-slate-200 rounded-lg px-2.5 py-1.5 text-xs"
                          />
                          <button
                            type="button"
                            onClick={() => setMedications(medications.filter((_, i) => i !== idx))}
                            className="sm:col-span-1 text-slate-400 hover:text-red-600 flex justify-center"
                          >
                            <Trash2 className="w-4 h-4" />
                          </button>
                        </div>
                      ))}
                    </div>
                  </div>
                </div>
              )}

              {/* TAB 3: Diagnosis & Treatment Plan (Step 8) */}
              {consultTab === 'diagnosis' && (
                <div className="p-5 bg-slate-50 rounded-xl border border-slate-200 space-y-4">
                  <h4 className="text-xs font-bold uppercase tracking-wider text-slate-700">
                    Step 8: Diagnosis, Treatment & Clinical Care Plan (রোগ নির্ণয় ও চিকিৎসা)
                  </h4>

                  <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                    <div>
                      <label className="block text-xs font-semibold text-slate-700 mb-1">Provisional Diagnosis (প্রাথমিক ধারণা)</label>
                      <input
                        type="text"
                        value={provisionalDiagnosis}
                        onChange={(e) => setProvisionalDiagnosis(e.target.value)}
                        placeholder="e.g. Uncontrolled T2DM with mild neuropathy"
                        className="w-full bg-white border border-slate-300 rounded-xl px-3 py-2 text-xs text-slate-800"
                      />
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-slate-700 mb-1">Final Diagnosis (চূড়ান্ত রোগ নির্ণয়)</label>
                      <input
                        type="text"
                        value={finalDiagnosis}
                        onChange={(e) => setFinalDiagnosis(e.target.value)}
                        placeholder="e.g. Type 2 Diabetes Mellitus"
                        className="w-full bg-white border border-slate-300 rounded-xl px-3 py-2 text-xs text-slate-800"
                      />
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-slate-700 mb-1">ICD-10 Code</label>
                      <input
                        type="text"
                        value={icd10Code}
                        onChange={(e) => setIcd10Code(e.target.value)}
                        placeholder="e.g. E11.9"
                        className="w-full bg-white border border-slate-300 rounded-xl px-3 py-2 text-xs font-mono font-bold text-emerald-800"
                      />
                    </div>
                  </div>

                  <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div>
                      <label className="block text-xs font-semibold text-slate-700 mb-1">Treatment / Procedure Given (চিকিৎসা/অপারেশন)</label>
                      <textarea
                        rows={2}
                        value={treatmentProcedure}
                        onChange={(e) => setTreatmentProcedure(e.target.value)}
                        placeholder="e.g. Dose titration of oral hypoglycemics, lifestyle counseling"
                        className="w-full bg-white border border-slate-300 rounded-xl p-2.5 text-xs text-slate-800"
                      />
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-slate-700 mb-1">Patient Advice / Counseling (পরামর্শ)</label>
                      <textarea
                        rows={2}
                        value={advice}
                        onChange={(e) => setAdvice(e.target.value)}
                        placeholder="e.g. Low sugar diet, 30 min daily walk, avoid NSAIDs"
                        className="w-full bg-white border border-slate-300 rounded-xl p-2.5 text-xs text-slate-800"
                      />
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-slate-700 mb-1">Nursing Care Plan (নার্সিং কেয়ার)</label>
                      <input
                        type="text"
                        value={nursingCarePlan}
                        onChange={(e) => setNursingCarePlan(e.target.value)}
                        placeholder="e.g. 4-hourly BP & CBG monitoring (if IPD)"
                        className="w-full bg-white border border-slate-300 rounded-xl px-3 py-2 text-xs text-slate-800"
                      />
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-slate-700 mb-1">Doctor Progress Note</label>
                      <input
                        type="text"
                        value={progressNote}
                        onChange={(e) => setProgressNote(e.target.value)}
                        placeholder="e.g. Patient hemodynamically stable"
                        className="w-full bg-white border border-slate-300 rounded-xl px-3 py-2 text-xs text-slate-800"
                      />
                    </div>
                  </div>
                </div>
              )}

              {/* TAB 4: Disposition, Follow-up & Billing (Steps 9 & 10) */}
              {consultTab === 'disposition_billing' && (
                <div className="grid grid-cols-1 lg:grid-cols-2 gap-5">
                  {/* Step 9: Appointment, Referral & Discharge */}
                  <div className="p-5 bg-slate-50 rounded-xl border border-slate-200 space-y-3">
                    <h4 className="text-xs font-bold uppercase tracking-wider text-slate-700 flex items-center gap-1.5">
                      <CalendarClock className="w-4 h-4 text-emerald-600" /> Step 9: Follow-up, Referral & Disposition
                    </h4>
                    <div className="grid grid-cols-2 gap-3 text-xs">
                      <div>
                        <label className="block font-semibold text-slate-700 mb-1">Department</label>
                        <select
                          value={department}
                          onChange={(e) => setDepartment(e.target.value)}
                          className="w-full bg-white border border-slate-300 rounded-xl px-2.5 py-2 text-xs font-medium"
                        >
                          <option value="Medicine">Medicine</option>
                          <option value="Neurology">Neurology</option>
                          <option value="Cardiology">Cardiology</option>
                          <option value="Pediatrics">Pediatrics</option>
                          <option value="Gynae & Obs">Gynae & Obs</option>
                          <option value="Surgery">Surgery</option>
                          <option value="Other">Other</option>
                        </select>
                      </div>
                      <div>
                        <label className="block font-semibold text-slate-700 mb-1">Disposition</label>
                        <select
                          value={patientDisposition}
                          onChange={(e) => setPatientDisposition(e.target.value)}
                          className="w-full bg-white border border-slate-300 rounded-xl px-2.5 py-2 text-xs font-medium"
                        >
                          <option value="OPD">OPD (Outpatient)</option>
                          <option value="Admitted">Admitted (ভর্তি)</option>
                          <option value="Discharged">Discharged (ছাড়পত্র)</option>
                          <option value="Referred">Referred (রেফার)</option>
                        </select>
                      </div>
                      <div>
                        <label className="block font-semibold text-slate-700 mb-1">Next Follow-up Date</label>
                        <input
                          type="date"
                          value={followUpDate}
                          onChange={(e) => setFollowUpDate(e.target.value)}
                          className="w-full bg-white border border-slate-300 rounded-xl px-2.5 py-2 text-xs"
                        />
                      </div>
                      <div>
                        <label className="block font-semibold text-slate-700 mb-1">Discharge Date (if IPD)</label>
                        <input
                          type="date"
                          value={dischargeDate}
                          onChange={(e) => setDischargeDate(e.target.value)}
                          className="w-full bg-white border border-slate-300 rounded-xl px-2.5 py-2 text-xs"
                        />
                      </div>
                    </div>
                    <div className="grid grid-cols-2 gap-3 text-xs">
                      <div>
                        <label className="block font-semibold text-slate-700 mb-1">Referral To (রেফার্ড হাসপাতাল)</label>
                        <input
                          type="text"
                          value={referralTo}
                          onChange={(e) => setReferralTo(e.target.value)}
                          placeholder="e.g. BIRDEM / BSMMU"
                          className="w-full bg-white border border-slate-300 rounded-xl px-2.5 py-2 text-xs"
                        />
                      </div>
                      <div>
                        <label className="block font-semibold text-slate-700 mb-1">Referral Reason</label>
                        <input
                          type="text"
                          value={referralReason}
                          onChange={(e) => setReferralReason(e.target.value)}
                          placeholder="e.g. Specialist evaluation"
                          className="w-full bg-white border border-slate-300 rounded-xl px-2.5 py-2 text-xs"
                        />
                      </div>
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-slate-700 mb-1">Discharge Summary</label>
                      <input
                        type="text"
                        value={dischargeSummary}
                        onChange={(e) => setDischargeSummary(e.target.value)}
                        placeholder="Summary instructions at discharge"
                        className="w-full bg-white border border-slate-300 rounded-xl px-2.5 py-2 text-xs"
                      />
                    </div>
                  </div>

                  {/* Step 10: Billing Record */}
                  <div className="p-5 bg-slate-50 rounded-xl border border-slate-200 space-y-3">
                    <h4 className="text-xs font-bold uppercase tracking-wider text-slate-700 flex items-center gap-1.5">
                      <Receipt className="w-4 h-4 text-emerald-600" /> Step 10: Billing Record (বিলিং ও পেমেন্ট)
                    </h4>
                    <div>
                      <label className="block text-xs font-semibold text-slate-700 mb-1.5">Fee Types (ফি-এর ধরন)</label>
                      <div className="flex flex-wrap gap-1.5">
                        {FEE_TYPE_OPTIONS.map(fee => {
                          const checked = selectedFeeTypes.includes(fee);
                          return (
                            <button
                              key={fee}
                              type="button"
                              onClick={() => toggleFeeType(fee)}
                              className={`px-2.5 py-1 rounded-lg text-[11px] font-semibold border transition ${
                                checked
                                  ? 'bg-emerald-600 text-white border-emerald-600'
                                  : 'bg-white text-slate-700 border-slate-300'
                              }`}
                            >
                              {fee}
                            </button>
                          );
                        })}
                      </div>
                    </div>
                    <div className="grid grid-cols-3 gap-3 text-xs">
                      <div>
                        <label className="block font-semibold text-slate-700 mb-1">Total Bill (৳)</label>
                        <input
                          type="number"
                          value={totalBillBdt}
                          onChange={(e) => setTotalBillBdt(e.target.value)}
                          className="w-full bg-white border border-slate-300 rounded-xl px-2.5 py-2 text-xs font-bold"
                        />
                      </div>
                      <div>
                        <label className="block font-semibold text-slate-700 mb-1">Paid (৳)</label>
                        <input
                          type="number"
                          value={paidAmountBdt}
                          onChange={(e) => setPaidAmountBdt(e.target.value)}
                          className="w-full bg-white border border-slate-300 rounded-xl px-2.5 py-2 text-xs font-bold text-emerald-700"
                        />
                      </div>
                      <div>
                        <label className="block font-semibold text-slate-700 mb-1">Auto Due (৳)</label>
                        <div className={`w-full rounded-xl px-2.5 py-2 text-xs font-bold border ${
                          dueNum > 0 ? 'bg-amber-50 border-amber-300 text-amber-800' : 'bg-emerald-50 border-emerald-200 text-emerald-800'
                        }`}>
                          ৳{dueNum.toFixed(0)}
                        </div>
                      </div>
                    </div>
                    <div>
                      <label className="block text-xs font-semibold text-slate-700 mb-1">Payment Method (পেমেন্ট পদ্ধতি)</label>
                      <select
                        value={paymentMethod}
                        onChange={(e) => setPaymentMethod(e.target.value)}
                        className="w-full bg-white border border-slate-300 rounded-xl px-3 py-2 text-xs font-semibold"
                      >
                        <option value="Cash">Cash (নগদ)</option>
                        <option value="bKash/Nagad">bKash / Nagad (মোবাইল ব্যাংকিং)</option>
                        <option value="Card">Debit / Credit Card</option>
                        <option value="Health Insurance">Health Insurance (স্বাস্থ্য বীমা)</option>
                        <option value="Free">Free / Govt. Waiver (বিনামূল্যে)</option>
                      </select>
                    </div>
                  </div>
                </div>
              )}

              {/* Submit Encounter Footer */}
              <div className="pt-3 border-t border-slate-200 flex flex-wrap items-center justify-between gap-3">
                <div className="text-xs text-slate-500 flex flex-wrap items-center gap-2">
                  <span>Diagnosis: <strong className="text-slate-700">{finalDiagnosis || 'None'}</strong></span>
                  <span>•</span>
                  <span>Rx: <strong className="text-slate-700">{medications.filter(m => m.medicationName.trim()).length} items</strong></span>
                  <span>•</span>
                  <span>Bill: <strong className="text-emerald-700">৳{totalBillNum} ({paymentMethod})</strong></span>
                </div>
                <button
                  onClick={handleAddEncounter}
                  disabled={submittingEncounter}
                  className="px-6 py-2.5 bg-emerald-600 hover:bg-emerald-700 disabled:bg-slate-300 text-white font-semibold text-sm rounded-xl transition shadow-md flex items-center gap-2"
                >
                  <CheckCircle2 className="w-4 h-4" />
                  {submittingEncounter ? 'Saving Record...' : 'Complete Consultation & Sync Record'}
                </button>
              </div>
            </div>
          )}
        </div>
      )}

      {/* Break-Glass Emergency Access Modal */}
      {showBreakGlassModal && (
        <div className="fixed inset-0 bg-slate-900/60 backdrop-blur-xs flex items-center justify-center p-4 z-50 animate-fade-in">
          <div className="bg-white rounded-2xl max-w-lg w-full p-6 shadow-2xl border-2 border-red-500 space-y-4">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-full bg-red-100 text-red-600 flex items-center justify-center font-bold">
                <ShieldAlert className="w-6 h-6" />
              </div>
              <div>
                <h3 className="font-bold text-red-900 text-base">Break-Glass Emergency Access Override</h3>
                <p className="text-xs text-red-700">Strictly regulated exception under National Digital Health Policy</p>
              </div>
            </div>

            <p className="text-xs text-slate-600 leading-relaxed">
              Break-Glass bypasses patient consent for critical, life-threatening medical emergencies. Every access is logged permanently with your BMDC registration number and is subject to clinical governance review.
            </p>

            <div>
              <label className="block text-xs font-bold text-slate-700 mb-1">
                Mandatory Clinical Justification:
              </label>
              <textarea
                rows={3}
                value={breakGlassReason}
                onChange={(e) => setBreakGlassReason(e.target.value)}
                placeholder="e.g. Unconscious patient brought to Emergency with severe trauma, no attendant available. Immediate medical history required."
                className="w-full bg-slate-50 border border-slate-300 rounded-xl p-3 text-xs text-slate-800 focus:ring-2 focus:ring-red-500"
              />
            </div>

            <div className="flex justify-end gap-2 pt-2">
              <button
                onClick={() => setShowBreakGlassModal(false)}
                className="px-4 py-2 text-xs font-semibold text-slate-600 hover:bg-slate-100 rounded-xl"
              >
                Cancel
              </button>
              <button
                onClick={handleBreakGlassSubmit}
                disabled={!breakGlassReason.trim()}
                className="px-5 py-2 bg-red-600 hover:bg-red-700 disabled:bg-slate-300 text-white font-bold text-xs rounded-xl transition shadow-sm"
              >
                Authorize Emergency Override
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
