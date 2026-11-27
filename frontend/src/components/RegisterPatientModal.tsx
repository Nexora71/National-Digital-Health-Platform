import React, { useState, useMemo } from 'react';
import { UserPlus, X, CheckCircle2, ChevronRight, ChevronLeft, ShieldCheck, MapPin, User } from 'lucide-react';
import { api } from '../api';
import type { DigitalHealthCard } from '../types';

interface RegisterPatientModalProps {
  isOpen: boolean;
  onClose: () => void;
  onRegistered: (newCard: DigitalHealthCard) => void;
}

const BD_DIVISIONS = ['Dhaka', 'Chattogram', 'Rajshahi', 'Khulna', 'Barishal', 'Sylhet', 'Rangpur', 'Mymensingh'];

export const RegisterPatientModal: React.FC<RegisterPatientModalProps> = ({
  isOpen,
  onClose,
  onRegistered,
}) => {
  const [step, setStep] = useState<1 | 2 | 3>(1);

  // Step 1A: Patient Identity & Family
  const [fullName, setFullName] = useState('');
  const [fatherName, setFatherName] = useState('');
  const [motherName, setMotherName] = useState('');
  const [spouseName, setSpouseName] = useState('');
  const [dateOfBirth, setDateOfBirth] = useState('1992-05-14');
  const [gender, setGender] = useState('Female');
  const [maritalStatus, setMaritalStatus] = useState('Married');
  const [nid, setNid] = useState('');
  const [bloodGroup, setBloodGroup] = useState('B+');
  const [occupation, setOccupation] = useState('');
  const [educationLevel, setEducationLevel] = useState('Graduate / Above');
  const [religion, setReligion] = useState('Islam');

  // Step 1B: Contact, BD Address & Emergency Contact
  const [phone, setPhone] = useState('');
  const [email, setEmail] = useState('');
  const [address, setAddress] = useState('');
  const [permanentAddress, setPermanentAddress] = useState('');
  const [sameAsPresent, setSameAsPresent] = useState(false);
  const [villageOrMohalla, setVillageOrMohalla] = useState('');
  const [unionOrWard, setUnionOrWard] = useState('');
  const [upazilaOrThana, setUpazilaOrThana] = useState('');
  const [district, setDistrict] = useState('Dhaka');
  const [division, setDivision] = useState('Dhaka');

  const [emergencyContactName, setEmergencyContactName] = useState('');
  const [emergencyContactRelation, setEmergencyContactRelation] = useState('Spouse');
  const [emergencyContactPhone, setEmergencyContactPhone] = useState('');
  const [emergencyContactAddress, setEmergencyContactAddress] = useState('');

  // Step 11: Consent, Privacy & Office Verification
  const [infoAccuracyConfirmed, setInfoAccuracyConfirmed] = useState(true);
  const [ehrStorageConsent, setEhrStorageConsent] = useState(true);
  const [clinicalAccessConsent, setClinicalAccessConsent] = useState(true);
  const [anonymizedResearchConsent, setAnonymizedResearchConsent] = useState(true);
  const [dataEnteredBy, setDataEnteredBy] = useState('EHR Registrar Desk');
  const [verifiedBy, setVerifiedBy] = useState('Duty Medical Officer');

  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const computedAge = useMemo(() => {
    if (!dateOfBirth) return null;
    const dob = new Date(dateOfBirth);
    const now = new Date();
    let years = now.getFullYear() - dob.getFullYear();
    let months = now.getMonth() - dob.getMonth();
    if (months < 0 || (months === 0 && now.getDate() < dob.getDate())) {
      years--;
      months += 12;
    }
    return { years: Math.max(0, years), months: Math.max(0, months) };
  }, [dateOfBirth]);

  if (!isOpen) return null;

  const handleNext = () => {
    setError(null);
    if (step === 1) {
      if (!fullName.trim() || !dateOfBirth) {
        setError('রোগীর পূর্ণ নাম এবং জন্ম তারিখ আবশ্যক (Full Name & Date of Birth required).');
        return;
      }
      setStep(2);
    } else if (step === 2) {
      if (!phone.trim()) {
        setError('মোবাইল নম্বর আবশ্যক (Mobile Phone is required).');
        return;
      }
      setStep(3);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!infoAccuracyConfirmed || !ehrStorageConsent || !clinicalAccessConsent) {
      setError('ইলেকট্রনিক স্বাস্থ্য রেকর্ড সংরক্ষণের জন্য প্রয়োজনীয় সম্মতি প্রদান করুন।');
      return;
    }
    setSubmitting(true);
    setError(null);
    try {
      const card = await api.registerPatient({
        fullName: fullName.trim(),
        dateOfBirth,
        gender,
        phone: phone.trim(),
        nid: nid.trim(),
        bloodGroup,
        address: address.trim() || [villageOrMohalla, upazilaOrThana, district].filter(Boolean).join(', '),
        fatherName: fatherName.trim(),
        motherName: motherName.trim(),
        spouseName: spouseName.trim(),
        maritalStatus,
        email: email.trim(),
        occupation: occupation.trim(),
        educationLevel,
        religion,
        permanentAddress: sameAsPresent ? address.trim() : permanentAddress.trim(),
        villageOrMohalla: villageOrMohalla.trim(),
        unionOrWard: unionOrWard.trim(),
        upazilaOrThana: upazilaOrThana.trim(),
        district: district.trim(),
        division,
        emergencyContactName: emergencyContactName.trim(),
        emergencyContactRelation,
        emergencyContactPhone: emergencyContactPhone.trim(),
        emergencyContactAddress: emergencyContactAddress.trim(),
        infoAccuracyConfirmed,
        ehrStorageConsent,
        clinicalAccessConsent,
        anonymizedResearchConsent,
        dataEnteredBy: dataEnteredBy.trim(),
        verifiedBy: verifiedBy.trim()
      });
      onRegistered(card);
      setStep(1);
      onClose();
    } catch (err: any) {
      setError(err?.response?.data?.message || 'Registration failed. Please check required fields.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="fixed inset-0 bg-slate-950/65 backdrop-blur-xs flex items-center justify-center p-4 z-50 overflow-y-auto">
      <div className="bg-white rounded-2xl max-w-2xl w-full shadow-2xl border border-slate-200 overflow-hidden my-6">
        {/* Modal Header */}
        <div className="px-6 py-4 bg-slate-900 text-white flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="w-9 h-9 rounded-xl bg-emerald-600 flex items-center justify-center">
              <UserPlus className="w-5 h-5 text-white" />
            </div>
            <div>
              <h3 className="font-bold text-sm sm:text-base">রোগী নিবন্ধন ও ডিজিটাল হেলথ কার্ড (Patient Registration)</h3>
              <p className="text-[11px] text-slate-300">DGHS National Digital Health Card & Longitudinal EHR Enrollment</p>
            </div>
          </div>
          <button onClick={onClose} className="text-slate-400 hover:text-white p-1.5 rounded-lg hover:bg-slate-800 transition">
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* 3-Step Progress Stepper */}
        <div className="px-6 py-3 bg-slate-50 border-b border-slate-200 grid grid-cols-3 gap-2 text-xs">
          {[
            { num: 1, label: '১. পরিচিতি ও পরিবার', sub: 'Demographics', icon: User },
            { num: 2, label: '২. ঠিকানা ও যোগাযোগ', sub: 'Address & Emergency', icon: MapPin },
            { num: 3, label: '৩. সম্মতি ও যাচাই', sub: 'Consent & UPID', icon: ShieldCheck }
          ].map((item) => {
            const Icon = item.icon;
            const active = step === item.num;
            const done = step > item.num;
            return (
              <button
                key={item.num}
                type="button"
                onClick={() => {
                  if (done) setStep(item.num as 1 | 2 | 3);
                }}
                className={`flex items-center gap-2 p-2 rounded-xl border text-left transition ${
                  active
                    ? 'bg-emerald-50 border-emerald-300 text-emerald-900 font-bold shadow-xs'
                    : done
                    ? 'bg-white border-emerald-200 text-emerald-700 cursor-pointer'
                    : 'bg-white/60 border-slate-200 text-slate-400 cursor-default'
                }`}
              >
                <div className={`w-6 h-6 rounded-lg flex items-center justify-center shrink-0 ${
                  active ? 'bg-emerald-600 text-white' : done ? 'bg-emerald-100 text-emerald-700' : 'bg-slate-100 text-slate-400'
                }`}>
                  <Icon className="w-3.5 h-3.5" />
                </div>
                <div className="min-w-0">
                  <div className="truncate leading-tight">{item.label}</div>
                  <div className="text-[10px] opacity-75 truncate">{item.sub}</div>
                </div>
              </button>
            );
          })}
        </div>

        <form onSubmit={handleSubmit} className="p-6 space-y-4 text-xs max-h-[70vh] overflow-y-auto">
          {error && (
            <div className="p-3 bg-red-50 text-red-700 text-xs font-semibold rounded-xl border border-red-200">
              {error}
            </div>
          )}

          {/* STEP 1: PATIENT IDENTITY & FAMILY */}
          {step === 1 && (
            <div className="space-y-4">
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div className="sm:col-span-2">
                  <label className="block font-semibold text-slate-700 mb-1">
                    রোগীর পূর্ণ নাম (Full Legal Name) *
                  </label>
                  <input
                    type="text"
                    required
                    value={fullName}
                    onChange={(e) => setFullName(e.target.value)}
                    placeholder="যেমন: ফাতেমা আক্তার / Fatima Akhter"
                    className="w-full bg-slate-50 border border-slate-300 rounded-xl px-3 py-2 text-slate-800 focus:ring-2 focus:ring-emerald-500"
                  />
                </div>

                <div>
                  <label className="block font-semibold text-slate-700 mb-1">পিতার নাম (Father's Name)</label>
                  <input
                    type="text"
                    value={fatherName}
                    onChange={(e) => setFatherName(e.target.value)}
                    placeholder="Father's full name"
                    className="w-full bg-slate-50 border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                  />
                </div>

                <div>
                  <label className="block font-semibold text-slate-700 mb-1">মাতার নাম (Mother's Name)</label>
                  <input
                    type="text"
                    value={motherName}
                    onChange={(e) => setMotherName(e.target.value)}
                    placeholder="Mother's full name"
                    className="w-full bg-slate-50 border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                  />
                </div>

                <div>
                  <label className="block font-semibold text-slate-700 mb-1">
                    জন্ম তারিখ (Date of Birth) *
                    {computedAge && (
                      <span className="ml-2 text-[10px] font-mono text-emerald-700 bg-emerald-50 px-1.5 py-0.5 rounded">
                        বয়স: {computedAge.years} বছর {computedAge.months} মাস
                      </span>
                    )}
                  </label>
                  <input
                    type="date"
                    required
                    value={dateOfBirth}
                    onChange={(e) => setDateOfBirth(e.target.value)}
                    className="w-full bg-slate-50 border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                  />
                </div>

                <div>
                  <label className="block font-semibold text-slate-700 mb-1">লিঙ্গ (Sex / Gender) *</label>
                  <select
                    value={gender}
                    onChange={(e) => setGender(e.target.value)}
                    className="w-full bg-slate-50 border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                  >
                    <option value="Male">পুরুষ (Male)</option>
                    <option value="Female">মহিলা (Female)</option>
                    <option value="Other">অন্যান্য (Other)</option>
                  </select>
                </div>

                <div>
                  <label className="block font-semibold text-slate-700 mb-1">বৈবাহিক অবস্থা (Marital Status)</label>
                  <select
                    value={maritalStatus}
                    onChange={(e) => setMaritalStatus(e.target.value)}
                    className="w-full bg-slate-50 border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                  >
                    <option value="Unmarried">অবিবাহিত (Unmarried)</option>
                    <option value="Married">বিবাহিত (Married)</option>
                    <option value="Widowed">বিধবা/বিপত্নীক (Widowed)</option>
                    <option value="Divorced">বিবাহবিচ্ছিন্ন (Divorced)</option>
                  </select>
                </div>

                <div>
                  <label className="block font-semibold text-slate-700 mb-1">স্বামী/স্ত্রীর নাম (Spouse Name)</label>
                  <input
                    type="text"
                    value={spouseName}
                    onChange={(e) => setSpouseName(e.target.value)}
                    placeholder="যদি বিবাহিত হন"
                    className="w-full bg-slate-50 border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                  />
                </div>

                <div>
                  <label className="block font-semibold text-slate-700 mb-1">জাতীয় পরিচয়পত্র / জন্মনিবন্ধন নং (NID / Birth Reg)</label>
                  <input
                    type="text"
                    value={nid}
                    onChange={(e) => setNid(e.target.value)}
                    placeholder="10 / 13 / 17 digit NID or Birth Reg"
                    className="w-full bg-slate-50 border border-slate-300 rounded-xl px-3 py-2 text-slate-800 font-mono"
                  />
                </div>

                <div>
                  <label className="block font-semibold text-slate-700 mb-1">রক্তের গ্রুপ (Blood Group)</label>
                  <select
                    value={bloodGroup}
                    onChange={(e) => setBloodGroup(e.target.value)}
                    className="w-full bg-slate-50 border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                  >
                    {['A+', 'A-', 'B+', 'B-', 'AB+', 'AB-', 'O+', 'O-', 'Unknown'].map(bg => (
                      <option key={bg} value={bg}>{bg === 'Unknown' ? 'জানি না (Unknown)' : bg}</option>
                    ))}
                  </select>
                </div>

                <div>
                  <label className="block font-semibold text-slate-700 mb-1">পেশা (Occupation)</label>
                  <input
                    type="text"
                    value={occupation}
                    onChange={(e) => setOccupation(e.target.value)}
                    placeholder="যেমন: শিক্ষক / গৃহিণী / শিক্ষার্থী"
                    className="w-full bg-slate-50 border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                  />
                </div>

                <div>
                  <label className="block font-semibold text-slate-700 mb-1">শিক্ষাগত যোগ্যতা (Education)</label>
                  <select
                    value={educationLevel}
                    onChange={(e) => setEducationLevel(e.target.value)}
                    className="w-full bg-slate-50 border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                  >
                    <option value="None">নিরক্ষর (None)</option>
                    <option value="Primary">প্রাথমিক (Primary)</option>
                    <option value="Secondary">মাধ্যমিক (Secondary)</option>
                    <option value="Higher Secondary">উচ্চ মাধ্যমিক (HSC)</option>
                    <option value="Graduate / Above">স্নাতক বা তদূর্ধ্ব (Graduate+)</option>
                  </select>
                </div>

                <div>
                  <label className="block font-semibold text-slate-700 mb-1">ধর্ম (Religion – ঐচ্ছিক)</label>
                  <input
                    type="text"
                    value={religion}
                    onChange={(e) => setReligion(e.target.value)}
                    placeholder="Optional"
                    className="w-full bg-slate-50 border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                  />
                </div>
              </div>
            </div>
          )}

          {/* STEP 2: CONTACT, ADDRESS & EMERGENCY CONTACT */}
          {step === 2 && (
            <div className="space-y-4">
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <div>
                  <label className="block font-semibold text-slate-700 mb-1">মোবাইল নম্বর (Mobile No.) *</label>
                  <input
                    type="text"
                    required
                    value={phone}
                    onChange={(e) => setPhone(e.target.value)}
                    placeholder="017xxxxxxxx"
                    className="w-full bg-slate-50 border border-slate-300 rounded-xl px-3 py-2 text-slate-800 font-mono"
                  />
                </div>
                <div>
                  <label className="block font-semibold text-slate-700 mb-1">ইমেইল (Email – ঐচ্ছিক)</label>
                  <input
                    type="email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    placeholder="patient@example.com"
                    className="w-full bg-slate-50 border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                  />
                </div>
              </div>

              <div className="p-3.5 bg-slate-50 rounded-xl border border-slate-200 space-y-3">
                <div className="font-bold text-slate-800 text-xs flex items-center gap-1.5">
                  <MapPin className="w-3.5 h-3.5 text-emerald-600" /> ঠিকানা (Bangladesh Address Hierarchy)
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                  <div className="sm:col-span-2">
                    <label className="block font-semibold text-slate-700 mb-1">বর্তমান ঠিকানা (Present Address)</label>
                    <input
                      type="text"
                      value={address}
                      onChange={(e) => setAddress(e.target.value)}
                      placeholder="বাড়ি নং, রোড নং, এলাকা"
                      className="w-full bg-white border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                    />
                  </div>
                  <div>
                    <label className="block font-semibold text-slate-700 mb-1">গ্রাম / মহল্লা (Village / Mohalla)</label>
                    <input
                      type="text"
                      value={villageOrMohalla}
                      onChange={(e) => setVillageOrMohalla(e.target.value)}
                      className="w-full bg-white border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                    />
                  </div>
                  <div>
                    <label className="block font-semibold text-slate-700 mb-1">ইউনিয়ন / ওয়ার্ড (Union / Ward)</label>
                    <input
                      type="text"
                      value={unionOrWard}
                      onChange={(e) => setUnionOrWard(e.target.value)}
                      className="w-full bg-white border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                    />
                  </div>
                  <div>
                    <label className="block font-semibold text-slate-700 mb-1">উপজেলা / থানা (Upazila / Thana)</label>
                    <input
                      type="text"
                      value={upazilaOrThana}
                      onChange={(e) => setUpazilaOrThana(e.target.value)}
                      className="w-full bg-white border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                    />
                  </div>
                  <div>
                    <label className="block font-semibold text-slate-700 mb-1">জেলা (District)</label>
                    <input
                      type="text"
                      value={district}
                      onChange={(e) => setDistrict(e.target.value)}
                      className="w-full bg-white border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                    />
                  </div>
                  <div>
                    <label className="block font-semibold text-slate-700 mb-1">বিভাগ (Division)</label>
                    <select
                      value={division}
                      onChange={(e) => setDivision(e.target.value)}
                      className="w-full bg-white border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                    >
                      {BD_DIVISIONS.map(d => <option key={d} value={d}>{d}</option>)}
                    </select>
                  </div>
                  <div>
                    <div className="flex items-center justify-between mb-1">
                      <label className="font-semibold text-slate-700">স্থায়ী ঠিকানা (Permanent Address)</label>
                      <label className="inline-flex items-center gap-1 text-[10px] text-emerald-700 cursor-pointer">
                        <input
                          type="checkbox"
                          checked={sameAsPresent}
                          onChange={(e) => setSameAsPresent(e.target.checked)}
                        />
                        বর্তমান ঠিকানার অনুরূপ
                      </label>
                    </div>
                    <input
                      type="text"
                      disabled={sameAsPresent}
                      value={sameAsPresent ? address : permanentAddress}
                      onChange={(e) => setPermanentAddress(e.target.value)}
                      placeholder="Permanent address"
                      className="w-full bg-white disabled:bg-slate-100 border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                    />
                  </div>
                </div>
              </div>

              <div className="p-3.5 bg-amber-50/70 rounded-xl border border-amber-200 space-y-3">
                <div className="font-bold text-amber-900 text-xs">জরুরি যোগাযোগ (Emergency Contact)</div>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                  <div>
                    <label className="block font-semibold text-slate-700 mb-1">নাম (Contact Name)</label>
                    <input
                      type="text"
                      value={emergencyContactName}
                      onChange={(e) => setEmergencyContactName(e.target.value)}
                      placeholder="Guardian / Next of kin"
                      className="w-full bg-white border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                    />
                  </div>
                  <div>
                    <label className="block font-semibold text-slate-700 mb-1">রোগীর সাথে সম্পর্ক (Relationship)</label>
                    <input
                      type="text"
                      value={emergencyContactRelation}
                      onChange={(e) => setEmergencyContactRelation(e.target.value)}
                      placeholder="Spouse / Father / Brother"
                      className="w-full bg-white border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                    />
                  </div>
                  <div>
                    <label className="block font-semibold text-slate-700 mb-1">মোবাইল নম্বর (Phone)</label>
                    <input
                      type="text"
                      value={emergencyContactPhone}
                      onChange={(e) => setEmergencyContactPhone(e.target.value)}
                      placeholder="018xxxxxxxx"
                      className="w-full bg-white border border-slate-300 rounded-xl px-3 py-2 text-slate-800 font-mono"
                    />
                  </div>
                  <div>
                    <label className="block font-semibold text-slate-700 mb-1">ঠিকানা (Address)</label>
                    <input
                      type="text"
                      value={emergencyContactAddress}
                      onChange={(e) => setEmergencyContactAddress(e.target.value)}
                      className="w-full bg-white border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                    />
                  </div>
                </div>
              </div>
            </div>
          )}

          {/* STEP 3: CONSENT & OFFICE VERIFICATION (STEP 11 OF FORM) */}
          {step === 3 && (
            <div className="space-y-4">
              <div className="p-4 bg-emerald-50/70 rounded-xl border border-emerald-200 space-y-2.5">
                <div className="font-bold text-emerald-900 text-xs flex items-center gap-1.5">
                  <ShieldCheck className="w-4 h-4 text-emerald-600" /> ধাপ ১১: সম্মতি ও গোপনীয়তা (Consent & Privacy)
                </div>

                {[
                  {
                    checked: infoAccuracyConfirmed,
                    onChange: setInfoAccuracyConfirmed,
                    text: 'আমি নিশ্চিত করছি যে উপরের তথ্য সঠিক। (I confirm the above information is accurate.)',
                    required: true
                  },
                  {
                    checked: ehrStorageConsent,
                    onChange: setEhrStorageConsent,
                    text: 'আমি আমার স্বাস্থ্য তথ্য ইলেকট্রনিক রেকর্ডে সংরক্ষণে সম্মতি দিচ্ছি। (I consent to storing my health records electronically.)',
                    required: true
                  },
                  {
                    checked: clinicalAccessConsent,
                    onChange: setClinicalAccessConsent,
                    text: 'আমি সম্মতি দিচ্ছি যে চিকিৎসার প্রয়োজনে অনুমোদিত স্বাস্থ্যকর্মীরা আমার তথ্য দেখতে পারবেন। (Authorized clinicians may view records for care.)',
                    required: true
                  },
                  {
                    checked: anonymizedResearchConsent,
                    onChange: setAnonymizedResearchConsent,
                    text: 'আমার পরিচয় গোপন রেখে তথ্য গবেষণা ও জনস্বাস্থ্য নজরদারিতে ব্যবহারে আমার সম্মতি আছে। (Optional anonymized public health surveillance.)',
                    required: false
                  }
                ].map((c, idx) => (
                  <label key={idx} className="flex items-start gap-2.5 p-2 bg-white rounded-lg border border-emerald-100 cursor-pointer hover:border-emerald-300 transition">
                    <input
                      type="checkbox"
                      checked={c.checked}
                      onChange={(e) => c.onChange(e.target.checked)}
                      className="mt-0.5 accent-emerald-600"
                    />
                    <span className="text-slate-700 leading-relaxed">
                      {c.text} {c.required && <span className="text-red-500 font-bold">*</span>}
                    </span>
                  </label>
                ))}
              </div>

              <div className="p-4 bg-slate-50 rounded-xl border border-slate-200 space-y-3">
                <div className="font-bold text-slate-700 text-xs">অফিস ব্যবহারের জন্য (For Office Use Only)</div>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                  <div>
                    <label className="block font-semibold text-slate-700 mb-1">তথ্য এন্ট্রিকারীর নাম (Data Entered By)</label>
                    <input
                      type="text"
                      value={dataEnteredBy}
                      onChange={(e) => setDataEnteredBy(e.target.value)}
                      className="w-full bg-white border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                    />
                  </div>
                  <div>
                    <label className="block font-semibold text-slate-700 mb-1">যাচাইকারীর নাম (Verified By)</label>
                    <input
                      type="text"
                      value={verifiedBy}
                      onChange={(e) => setVerifiedBy(e.target.value)}
                      className="w-full bg-white border border-slate-300 rounded-xl px-3 py-2 text-slate-800"
                    />
                  </div>
                </div>
                <p className="text-[11px] text-slate-500">
                  * সাবমিট করলে স্বয়ংক্রিয়ভাবে একটি ইউনিক পেশেন্ট আইডি (UPID / HID) এবং ডিজিটাল QR কোড জেনারেট হবে।
                </p>
              </div>
            </div>
          )}

          {/* Footer Navigation */}
          <div className="flex items-center justify-between pt-3 border-t border-slate-200">
            <div>
              {step > 1 ? (
                <button
                  type="button"
                  onClick={() => setStep((step - 1) as 1 | 2 | 3)}
                  className="px-4 py-2 font-semibold text-slate-600 hover:bg-slate-100 rounded-xl flex items-center gap-1"
                >
                  <ChevronLeft className="w-4 h-4" /> পূর্ববর্তী (Back)
                </button>
              ) : (
                <button
                  type="button"
                  onClick={onClose}
                  className="px-4 py-2 font-semibold text-slate-500 hover:bg-slate-100 rounded-xl"
                >
                  Cancel
                </button>
              )}
            </div>

            <div>
              {step < 3 ? (
                <button
                  type="button"
                  onClick={handleNext}
                  className="px-5 py-2 bg-slate-900 hover:bg-slate-800 text-white font-semibold rounded-xl transition flex items-center gap-1.5"
                >
                  পরবর্তী ধাপ (Next) <ChevronRight className="w-4 h-4" />
                </button>
              ) : (
                <button
                  type="submit"
                  disabled={submitting}
                  className="px-5 py-2 bg-emerald-600 hover:bg-emerald-700 disabled:bg-slate-300 text-white font-semibold rounded-xl transition shadow-xs flex items-center gap-1.5"
                >
                  <CheckCircle2 className="w-4 h-4" />
                  {submitting ? 'Registering...' : 'Generate UPID & Health Card'}
                </button>
              )}
            </div>
          </div>
        </form>
      </div>
    </div>
  );
};
