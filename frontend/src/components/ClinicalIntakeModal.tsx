import React, { useState, useEffect } from 'react';
import {
  Activity,
  X,
  CheckCircle2,
  HeartPulse,
  AlertTriangle,
  Syringe,
  Plus,
  Trash2,
  ClipboardCheck
} from 'lucide-react';
import { api } from '../api';
import type { DigitalHealthCard, PatientEhrProfile } from '../types';

interface ClinicalIntakeModalProps {
  isOpen: boolean;
  onClose: () => void;
  card: DigitalHealthCard | null;
  profile: PatientEhrProfile | null;
  onProfileSaved: (updated: PatientEhrProfile) => void;
}

export const ClinicalIntakeModal: React.FC<ClinicalIntakeModalProps> = ({
  isOpen,
  onClose,
  card,
  profile,
  onProfileSaved,
}) => {
  const [activeTab, setActiveTab] = useState<'vitals' | 'history' | 'allergy_vaccine'>('vitals');
  const [form, setForm] = useState<PatientEhrProfile | null>(null);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (profile && isOpen) {
      setForm(JSON.parse(JSON.stringify(profile)));
    }
  }, [profile, isOpen]);

  if (!isOpen || !card || !form) return null;

  // Live auto-BMI calculation
  const calcBmi = (w?: number, h?: number) => {
    if (!w || !h || h <= 0) return undefined;
    const hm = h / 100;
    return Math.round((w / (hm * hm)) * 10) / 10;
  };

  const liveBmi = calcBmi(form.latestVitals.weightKg, form.latestVitals.heightCm) ?? form.latestVitals.bmi;

  const getBmiLabel = (bmi?: number) => {
    if (!bmi) return null;
    if (bmi < 18.5) return { text: 'Underweight', cls: 'bg-amber-100 text-amber-800' };
    if (bmi <= 24.9) return { text: 'Normal (18.5–24.9)', cls: 'bg-emerald-100 text-emerald-800' };
    if (bmi <= 29.9) return { text: 'Overweight', cls: 'bg-amber-100 text-amber-800' };
    return { text: 'Obese', cls: 'bg-red-100 text-red-800' };
  };

  const handleSave = async () => {
    setSaving(true);
    setError(null);
    try {
      const payload: PatientEhrProfile = {
        ...form,
        latestVitals: {
          ...form.latestVitals,
          bmi: liveBmi,
        },
      };
      const updated = await api.updatePatientProfile(card.patientId, payload, 'Triage / Clinical Intake Nurse');
      onProfileSaved(updated);
      onClose();
    } catch (e: any) {
      setError(e?.response?.data?.message || 'Failed to save clinical intake.');
    } finally {
      setSaving(false);
    }
  };

  const bmiBadge = getBmiLabel(liveBmi);

  return (
    <div className="fixed inset-0 bg-slate-950/65 backdrop-blur-xs flex items-center justify-center p-4 z-50 overflow-y-auto">
      <div className="bg-white rounded-2xl max-w-4xl w-full shadow-2xl border border-slate-200 overflow-hidden my-4">
        {/* Header */}
        <div className="px-6 py-4 bg-slate-900 text-white flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="w-9 h-9 rounded-xl bg-emerald-600 flex items-center justify-center">
              <ClipboardCheck className="w-5 h-5 text-white" />
            </div>
            <div>
              <h3 className="font-bold text-sm sm:text-base">
                ক্লিনিক্যাল ইনটেক ও ভাইটাল অ্যাসেসমেন্ট (Steps 3–6 EHR Intake)
              </h3>
              <p className="text-[11px] text-slate-300">
                Patient: <strong className="text-emerald-300">{card.fullName}</strong> ({card.healthId}) • {card.gender} • Blood {card.bloodGroup}
              </p>
            </div>
          </div>
          <button onClick={onClose} className="text-slate-400 hover:text-white p-1.5 rounded-lg hover:bg-slate-800 transition">
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Sub-Navigation Tabs */}
        <div className="px-6 py-2.5 bg-slate-50 border-b border-slate-200 flex flex-wrap gap-2 text-xs">
          {[
            { id: 'vitals', label: 'ধাপ ৩: ভাইটাল সাইন ও BMI', icon: HeartPulse },
            { id: 'history', label: 'ধাপ ৪: চিকিৎসার ও পারিবারিক ইতিহাস', icon: Activity },
            { id: 'allergy_vaccine', label: 'ধাপ ৫ ও ৬: অ্যালার্জি, ওষুধ ও টিকা', icon: Syringe }
          ].map((t) => {
            const Icon = t.icon;
            const active = activeTab === t.id;
            return (
              <button
                key={t.id}
                type="button"
                onClick={() => setActiveTab(t.id as any)}
                className={`px-3.5 py-2 rounded-xl font-semibold flex items-center gap-2 transition ${
                  active
                    ? 'bg-emerald-600 text-white shadow-xs'
                    : 'bg-white text-slate-600 border border-slate-200 hover:bg-slate-100'
                }`}
              >
                <Icon className="w-4 h-4" />
                {t.label}
              </button>
            );
          })}
        </div>

        {/* Tab Content */}
        <div className="p-6 max-h-[68vh] overflow-y-auto space-y-5 text-xs">
          {error && (
            <div className="p-3 bg-red-50 border border-red-200 text-red-700 rounded-xl font-semibold">
              {error}
            </div>
          )}

          {/* TAB 1: STEP 3 VITALS & PHYSICAL ASSESSMENT */}
          {activeTab === 'vitals' && (
            <div className="space-y-4">
              <div className="grid grid-cols-2 sm:grid-cols-3 gap-3">
                <div className="p-3 bg-slate-50 rounded-xl border border-slate-200">
                  <div className="flex justify-between items-center mb-1">
                    <label className="font-bold text-slate-700">তাপমাত্রা (Temp)</label>
                    <span className="text-[10px] text-slate-500">97–99 °F</span>
                  </div>
                  <div className="flex gap-1.5">
                    <input
                      type="number"
                      step="0.1"
                      value={form.latestVitals.temperature ?? ''}
                      onChange={(e) => setForm({ ...form, latestVitals: { ...form.latestVitals, temperature: e.target.value ? Number(e.target.value) : undefined } })}
                      placeholder="98.6"
                      className="w-full bg-white border border-slate-300 rounded-lg px-2.5 py-1.5 font-mono"
                    />
                    <select
                      value={form.latestVitals.temperatureUnit || '°F'}
                      onChange={(e) => setForm({ ...form, latestVitals: { ...form.latestVitals, temperatureUnit: e.target.value } })}
                      className="bg-white border border-slate-300 rounded-lg px-2 py-1.5"
                    >
                      <option value="°F">°F</option>
                      <option value="°C">°C</option>
                    </select>
                  </div>
                </div>

                <div className="p-3 bg-slate-50 rounded-xl border border-slate-200">
                  <div className="flex justify-between items-center mb-1">
                    <label className="font-bold text-slate-700">রক্তচাপ (BP mmHg)</label>
                    <span className="text-[10px] text-slate-500">120/80</span>
                  </div>
                  <div className="flex items-center gap-1.5">
                    <input
                      type="number"
                      value={form.latestVitals.bloodPressureSystolic ?? ''}
                      onChange={(e) => setForm({ ...form, latestVitals: { ...form.latestVitals, bloodPressureSystolic: e.target.value ? Number(e.target.value) : undefined } })}
                      placeholder="120"
                      className="w-full bg-white border border-slate-300 rounded-lg px-2.5 py-1.5 font-mono"
                    />
                    <span className="font-bold text-slate-400">/</span>
                    <input
                      type="number"
                      value={form.latestVitals.bloodPressureDiastolic ?? ''}
                      onChange={(e) => setForm({ ...form, latestVitals: { ...form.latestVitals, bloodPressureDiastolic: e.target.value ? Number(e.target.value) : undefined } })}
                      placeholder="80"
                      className="w-full bg-white border border-slate-300 rounded-lg px-2.5 py-1.5 font-mono"
                    />
                  </div>
                </div>

                <div className="p-3 bg-slate-50 rounded-xl border border-slate-200">
                  <div className="flex justify-between items-center mb-1">
                    <label className="font-bold text-slate-700">নাড়ির স্পন্দন (Pulse)</label>
                    <span className="text-[10px] text-slate-500">60–100 /min</span>
                  </div>
                  <input
                    type="number"
                    value={form.latestVitals.pulseRate ?? ''}
                    onChange={(e) => setForm({ ...form, latestVitals: { ...form.latestVitals, pulseRate: e.target.value ? Number(e.target.value) : undefined } })}
                    placeholder="76"
                    className="w-full bg-white border border-slate-300 rounded-lg px-2.5 py-1.5 font-mono"
                  />
                </div>

                <div className="p-3 bg-slate-50 rounded-xl border border-slate-200">
                  <div className="flex justify-between items-center mb-1">
                    <label className="font-bold text-slate-700">শ্বাসের হার (Resp. Rate)</label>
                    <span className="text-[10px] text-slate-500">12–20 /min</span>
                  </div>
                  <input
                    type="number"
                    value={form.latestVitals.respiratoryRate ?? ''}
                    onChange={(e) => setForm({ ...form, latestVitals: { ...form.latestVitals, respiratoryRate: e.target.value ? Number(e.target.value) : undefined } })}
                    placeholder="16"
                    className="w-full bg-white border border-slate-300 rounded-lg px-2.5 py-1.5 font-mono"
                  />
                </div>

                <div className="p-3 bg-slate-50 rounded-xl border border-slate-200">
                  <div className="flex justify-between items-center mb-1">
                    <label className="font-bold text-slate-700">অক্সিজেন (SpO₂ %)</label>
                    <span className="text-[10px] text-slate-500">≥ 95%</span>
                  </div>
                  <input
                    type="number"
                    value={form.latestVitals.spo2 ?? ''}
                    onChange={(e) => setForm({ ...form, latestVitals: { ...form.latestVitals, spo2: e.target.value ? Number(e.target.value) : undefined } })}
                    placeholder="98"
                    className="w-full bg-white border border-slate-300 rounded-lg px-2.5 py-1.5 font-mono"
                  />
                </div>

                <div className="p-3 bg-slate-50 rounded-xl border border-slate-200">
                  <div className="flex justify-between items-center mb-1">
                    <label className="font-bold text-slate-700">রক্তে শর্করা (Glucose)</label>
                    <span className="text-[10px] text-slate-500">mmol/L</span>
                  </div>
                  <input
                    type="number"
                    step="0.1"
                    value={form.latestVitals.bloodGlucoseMmol ?? ''}
                    onChange={(e) => setForm({ ...form, latestVitals: { ...form.latestVitals, bloodGlucoseMmol: e.target.value ? Number(e.target.value) : undefined } })}
                    placeholder="6.8"
                    className="w-full bg-white border border-slate-300 rounded-lg px-2.5 py-1.5 font-mono"
                  />
                </div>

                <div className="p-3 bg-slate-50 rounded-xl border border-slate-200">
                  <label className="block font-bold text-slate-700 mb-1">ওজন (Weight - কেজি/kg)</label>
                  <input
                    type="number"
                    step="0.1"
                    value={form.latestVitals.weightKg ?? ''}
                    onChange={(e) => setForm({ ...form, latestVitals: { ...form.latestVitals, weightKg: e.target.value ? Number(e.target.value) : undefined } })}
                    placeholder="70"
                    className="w-full bg-white border border-slate-300 rounded-lg px-2.5 py-1.5 font-mono"
                  />
                </div>

                <div className="p-3 bg-slate-50 rounded-xl border border-slate-200">
                  <label className="block font-bold text-slate-700 mb-1">উচ্চতা (Height - সেমি/cm)</label>
                  <input
                    type="number"
                    step="0.1"
                    value={form.latestVitals.heightCm ?? ''}
                    onChange={(e) => setForm({ ...form, latestVitals: { ...form.latestVitals, heightCm: e.target.value ? Number(e.target.value) : undefined } })}
                    placeholder="170"
                    className="w-full bg-white border border-slate-300 rounded-lg px-2.5 py-1.5 font-mono"
                  />
                </div>

                <div className="p-3 bg-emerald-50/70 rounded-xl border border-emerald-200 flex flex-col justify-center">
                  <span className="font-bold text-emerald-900">বিএমআই (Auto-BMI)</span>
                  <div className="flex items-center gap-2 mt-1">
                    <span className="text-lg font-extrabold font-mono text-slate-900">{liveBmi ?? '—'}</span>
                    {bmiBadge && (
                      <span className={`text-[10px] font-bold px-2 py-0.5 rounded-full ${bmiBadge.cls}`}>
                        {bmiBadge.text}
                      </span>
                    )}
                  </div>
                </div>
              </div>

              <div>
                <label className="block font-bold text-slate-700 mb-1">শারীরিক পরীক্ষার পর্যবেক্ষণ (Physical Examination Notes)</label>
                <textarea
                  rows={3}
                  value={form.latestVitals.physicalExamNotes ?? ''}
                  onChange={(e) => setForm({ ...form, latestVitals: { ...form.latestVitals, physicalExamNotes: e.target.value } })}
                  placeholder="General appearance, anemia/jaundice/cyanosis, chest/CVS findings..."
                  className="w-full bg-slate-50 border border-slate-300 rounded-xl px-3 py-2"
                />
              </div>
            </div>
          )}

          {/* TAB 2: STEP 4 MEDICAL, SURGICAL, FAMILY, LIFESTYLE & MATERNAL HISTORY */}
          {activeTab === 'history' && (
            <div className="space-y-6">
              {/* 4A: Chronic Illness Matrix */}
              <div>
                <h4 className="font-bold text-slate-900 mb-2">ক) পূর্বের ও চলমান রোগ (Past & Chronic Illness)</h4>
                <div className="border border-slate-200 rounded-xl overflow-hidden">
                  <table className="w-full text-left">
                    <thead className="bg-slate-50 border-b border-slate-200 text-slate-700">
                      <tr>
                        <th className="p-2.5">রোগ (Condition)</th>
                        <th className="p-2.5 w-24 text-center">আছে?</th>
                        <th className="p-2.5 w-36">কত বছর ধরে (Years)</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-100">
                      {form.chronicIllnesses.map((item, idx) => (
                        <tr key={idx} className={item.present ? 'bg-amber-50/40' : ''}>
                          <td className="p-2.5 font-medium text-slate-800">{item.conditionName}</td>
                          <td className="p-2.5 text-center">
                            <input
                              type="checkbox"
                              checked={item.present}
                              onChange={(e) => {
                                const updated = [...form.chronicIllnesses];
                                updated[idx] = { ...item, present: e.target.checked };
                                setForm({ ...form, chronicIllnesses: updated });
                              }}
                              className="accent-emerald-600 w-4 h-4"
                            />
                          </td>
                          <td className="p-2">
                            <input
                              type="text"
                              disabled={!item.present}
                              value={item.durationYears}
                              onChange={(e) => {
                                const updated = [...form.chronicIllnesses];
                                updated[idx] = { ...item, durationYears: e.target.value };
                                setForm({ ...form, chronicIllnesses: updated });
                              }}
                              placeholder={item.present ? 'যেমন: ৩ বছর' : '—'}
                              className="w-full bg-white disabled:bg-slate-100 border border-slate-200 rounded-lg px-2 py-1"
                            />
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>

              {/* 4B: Surgical & Hospitalization History */}
              <div>
                <div className="flex items-center justify-between mb-2">
                  <h4 className="font-bold text-slate-900">খ) অস্ত্রোপচার ও হাসপাতালে ভর্তির ইতিহাস (Surgical History)</h4>
                  <button
                    type="button"
                    onClick={() => setForm({
                      ...form,
                      surgicalHistories: [...form.surgicalHistories, { year: '', reasonOrProcedure: '', hospitalName: '' }]
                    })}
                    className="text-emerald-700 font-semibold flex items-center gap-1 hover:underline"
                  >
                    <Plus className="w-3.5 h-3.5" /> Add Row
                  </button>
                </div>
                {form.surgicalHistories.length === 0 ? (
                  <p className="text-slate-400 italic">কোনো পূর্বের অস্ত্রোপচার যোগ করা হয়নি।</p>
                ) : (
                  <div className="space-y-2">
                    {form.surgicalHistories.map((s, idx) => (
                      <div key={idx} className="grid grid-cols-12 gap-2 items-center">
                        <input
                          type="text"
                          value={s.year}
                          onChange={(e) => {
                            const updated = [...form.surgicalHistories];
                            updated[idx] = { ...s, year: e.target.value };
                            setForm({ ...form, surgicalHistories: updated });
                          }}
                          placeholder="বছর (Year)"
                          className="col-span-2 bg-slate-50 border border-slate-200 rounded-lg px-2.5 py-1.5"
                        />
                        <input
                          type="text"
                          value={s.reasonOrProcedure}
                          onChange={(e) => {
                            const updated = [...form.surgicalHistories];
                            updated[idx] = { ...s, reasonOrProcedure: e.target.value };
                            setForm({ ...form, surgicalHistories: updated });
                          }}
                          placeholder="অস্ত্রোপচার / ভর্তির কারণ"
                          className="col-span-5 bg-slate-50 border border-slate-200 rounded-lg px-2.5 py-1.5"
                        />
                        <input
                          type="text"
                          value={s.hospitalName}
                          onChange={(e) => {
                            const updated = [...form.surgicalHistories];
                            updated[idx] = { ...s, hospitalName: e.target.value };
                            setForm({ ...form, surgicalHistories: updated });
                          }}
                          placeholder="হাসপাতালের নাম"
                          className="col-span-4 bg-slate-50 border border-slate-200 rounded-lg px-2.5 py-1.5"
                        />
                        <button
                          type="button"
                          onClick={() => setForm({ ...form, surgicalHistories: form.surgicalHistories.filter((_, i) => i !== idx) })}
                          className="col-span-1 text-red-500 hover:text-red-700 flex justify-center"
                        >
                          <Trash2 className="w-4 h-4" />
                        </button>
                      </div>
                    ))}
                  </div>
                )}
              </div>

              {/* 4C: Family History Matrix */}
              <div>
                <h4 className="font-bold text-slate-900 mb-2">গ) পারিবারিক ইতিহাস (Family History)</h4>
                <div className="border border-slate-200 rounded-xl overflow-x-auto">
                  <table className="w-full text-left">
                    <thead className="bg-slate-50 border-b border-slate-200">
                      <tr>
                        <th className="p-2.5">পরিবারের সদস্য</th>
                        <th className="p-2.5 text-center">ডায়াবেটিস</th>
                        <th className="p-2.5 text-center">উচ্চ রক্তচাপ</th>
                        <th className="p-2.5 text-center">হৃদরোগ</th>
                        <th className="p-2.5 text-center">ক্যান্সার</th>
                        <th className="p-2.5">অন্যান্য</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-100">
                      {form.familyHistories.map((f, idx) => (
                        <tr key={idx}>
                          <td className="p-2.5 font-semibold text-slate-800">{f.relation}</td>
                          {(['diabetes', 'hypertension', 'heartDisease', 'cancer'] as const).map((field) => (
                            <td key={field} className="p-2.5 text-center">
                              <input
                                type="checkbox"
                                checked={f[field]}
                                onChange={(e) => {
                                  const updated = [...form.familyHistories];
                                  updated[idx] = { ...f, [field]: e.target.checked };
                                  setForm({ ...form, familyHistories: updated });
                                }}
                                className="accent-emerald-600 w-4 h-4"
                              />
                            </td>
                          ))}
                          <td className="p-2">
                            <input
                              type="text"
                              value={f.others}
                              onChange={(e) => {
                                const updated = [...form.familyHistories];
                                updated[idx] = { ...f, others: e.target.value };
                                setForm({ ...form, familyHistories: updated });
                              }}
                              placeholder="অন্যান্য"
                              className="w-full bg-slate-50 border border-slate-200 rounded-lg px-2 py-1"
                            />
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>

              {/* 4D: Lifestyle */}
              <div className="p-4 bg-slate-50 rounded-xl border border-slate-200 space-y-3">
                <h4 className="font-bold text-slate-900">ঘ) জীবনযাত্রা (Lifestyle Factors)</h4>
                <div className="grid grid-cols-2 sm:grid-cols-3 gap-3">
                  <div>
                    <label className="block font-semibold text-slate-700 mb-1">ধূমপান/তামাক (Smoking)</label>
                    <select
                      value={form.lifestyle.smokingStatus}
                      onChange={(e) => setForm({ ...form, lifestyle: { ...form.lifestyle, smokingStatus: e.target.value } })}
                      className="w-full bg-white border border-slate-300 rounded-lg px-2.5 py-1.5"
                    >
                      <option value="Never">করি না (Never)</option>
                      <option value="Current">করি (Current)</option>
                      <option value="Former">আগে করতাম (Former)</option>
                    </select>
                  </div>
                  <div>
                    <label className="block font-semibold text-slate-700 mb-1">জর্দা/সুপারি/পান</label>
                    <select
                      value={form.lifestyle.betelLeafOrJorda}
                      onChange={(e) => setForm({ ...form, lifestyle: { ...form.lifestyle, betelLeafOrJorda: e.target.value } })}
                      className="w-full bg-white border border-slate-300 rounded-lg px-2.5 py-1.5"
                    >
                      <option value="No">খাই না (No)</option>
                      <option value="Yes">খাই (Yes)</option>
                    </select>
                  </div>
                  <div>
                    <label className="block font-semibold text-slate-700 mb-1">শারীরিক পরিশ্রম</label>
                    <select
                      value={form.lifestyle.physicalActivity}
                      onChange={(e) => setForm({ ...form, lifestyle: { ...form.lifestyle, physicalActivity: e.target.value } })}
                      className="w-full bg-white border border-slate-300 rounded-lg px-2.5 py-1.5"
                    >
                      <option value="Low">কম (Low)</option>
                      <option value="Moderate">মাঝারি (Moderate)</option>
                      <option value="High">বেশি (High)</option>
                    </select>
                  </div>
                  <div>
                    <label className="block font-semibold text-slate-700 mb-1">বিশুদ্ধ পানির উৎস</label>
                    <select
                      value={form.lifestyle.drinkingWaterSource}
                      onChange={(e) => setForm({ ...form, lifestyle: { ...form.lifestyle, drinkingWaterSource: e.target.value } })}
                      className="w-full bg-white border border-slate-300 rounded-lg px-2.5 py-1.5"
                    >
                      <option value="Tubewell">টিউবওয়েল (Tubewell)</option>
                      <option value="Supply Water">সরবরাহের পানি (Supply)</option>
                      <option value="Filter / Bottled">ফিল্টার/বোতল</option>
                      <option value="Other">অন্যান্য</option>
                    </select>
                  </div>
                  <div>
                    <label className="block font-semibold text-slate-700 mb-1">স্যানিটেশন (Sanitation)</label>
                    <select
                      value={form.lifestyle.sanitationType}
                      onChange={(e) => setForm({ ...form, lifestyle: { ...form.lifestyle, sanitationType: e.target.value } })}
                      className="w-full bg-white border border-slate-300 rounded-lg px-2.5 py-1.5"
                    >
                      <option value="Hygienic Latrine">স্বাস্থ্যসম্মত ল্যাট্রিন</option>
                      <option value="Unhygienic">অস্বাস্থ্যকর</option>
                    </select>
                  </div>
                </div>
              </div>

              {/* 4E: Women's / Maternal Health (shown for Female patients) */}
              {card.gender?.toLowerCase() === 'female' && (
                <div className="p-4 bg-rose-50/60 rounded-xl border border-rose-200 space-y-3">
                  <h4 className="font-bold text-rose-900">ঙ) নারী রোগীদের জন্য (Maternal & OB/GYN History)</h4>
                  <div className="grid grid-cols-2 sm:grid-cols-3 gap-3">
                    <div>
                      <label className="block font-semibold text-slate-700 mb-1">গর্ভবতী কি? (Pregnant?)</label>
                      <select
                        value={form.maternalHealth.pregnantStatus}
                        onChange={(e) => setForm({ ...form, maternalHealth: { ...form.maternalHealth, pregnantStatus: e.target.value } })}
                        className="w-full bg-white border border-rose-200 rounded-lg px-2.5 py-1.5"
                      >
                        <option value="No">না (No)</option>
                        <option value="Yes">হ্যাঁ (Yes)</option>
                        <option value="Unknown">জানি না (Unknown)</option>
                      </select>
                    </div>
                    <div>
                      <label className="block font-semibold text-slate-700 mb-1">গর্ভকাল (সপ্তাহ/Weeks)</label>
                      <input
                        type="number"
                        value={form.maternalHealth.gestationalWeeks ?? ''}
                        onChange={(e) => setForm({ ...form, maternalHealth: { ...form.maternalHealth, gestationalWeeks: e.target.value ? Number(e.target.value) : undefined } })}
                        className="w-full bg-white border border-rose-200 rounded-lg px-2.5 py-1.5"
                      />
                    </div>
                    <div>
                      <label className="block font-semibold text-slate-700 mb-1">সন্তান সংখ্যা (Children)</label>
                      <input
                        type="number"
                        value={form.maternalHealth.childrenCount ?? ''}
                        onChange={(e) => setForm({ ...form, maternalHealth: { ...form.maternalHealth, childrenCount: e.target.value ? Number(e.target.value) : undefined } })}
                        className="w-full bg-white border border-rose-200 rounded-lg px-2.5 py-1.5"
                      />
                    </div>
                    <div>
                      <label className="block font-semibold text-slate-700 mb-1">শেষ মাসিকের তারিখ (LMP)</label>
                      <input
                        type="date"
                        value={form.maternalHealth.lmpDate ?? ''}
                        onChange={(e) => setForm({ ...form, maternalHealth: { ...form.maternalHealth, lmpDate: e.target.value } })}
                        className="w-full bg-white border border-rose-200 rounded-lg px-2.5 py-1.5"
                      />
                    </div>
                    <div className="sm:col-span-2">
                      <label className="block font-semibold text-slate-700 mb-1">পরিবার পরিকল্পনা পদ্ধতি (Family Planning)</label>
                      <input
                        type="text"
                        value={form.maternalHealth.familyPlanningMethod ?? ''}
                        onChange={(e) => setForm({ ...form, maternalHealth: { ...form.maternalHealth, familyPlanningMethod: e.target.value } })}
                        className="w-full bg-white border border-rose-200 rounded-lg px-2.5 py-1.5"
                      />
                    </div>
                  </div>
                </div>
              )}
            </div>
          )}

          {/* TAB 3: STEPS 5 & 6 ALLERGIES, CURRENT MEDS & IMMUNIZATIONS */}
          {activeTab === 'allergy_vaccine' && (
            <div className="space-y-6">
              {/* Step 5A: Allergies */}
              <div>
                <h4 className="font-bold text-slate-900 mb-2 flex items-center gap-1.5">
                  <AlertTriangle className="w-4 h-4 text-red-600" /> ধাপ ৫ক: অ্যালার্জি (Allergies)
                </h4>
                <div className="space-y-2">
                  {form.allergies.map((a, idx) => (
                    <div key={idx} className={`p-3 rounded-xl border grid grid-cols-12 gap-3 items-center ${a.hasAllergy ? 'bg-red-50/60 border-red-200' : 'bg-slate-50 border-slate-200'}`}>
                      <div className="col-span-12 sm:col-span-4 font-semibold text-slate-800">{a.category}</div>
                      <label className="col-span-4 sm:col-span-2 flex items-center gap-1.5 cursor-pointer">
                        <input
                          type="checkbox"
                          checked={a.hasAllergy}
                          onChange={(e) => {
                            const updated = [...form.allergies];
                            updated[idx] = { ...a, hasAllergy: e.target.checked };
                            setForm({ ...form, allergies: updated });
                          }}
                          className="accent-red-600 w-4 h-4"
                        />
                        <span className={a.hasAllergy ? 'text-red-700 font-bold' : 'text-slate-600'}>হ্যাঁ (Yes)</span>
                      </label>
                      <input
                        type="text"
                        disabled={!a.hasAllergy}
                        value={a.substanceAndReaction}
                        onChange={(e) => {
                          const updated = [...form.allergies];
                          updated[idx] = { ...a, substanceAndReaction: e.target.value };
                          setForm({ ...form, allergies: updated });
                        }}
                        placeholder={a.hasAllergy ? 'কীসে অ্যালার্জি / প্রতিক্রিয়া (e.g. Penicillin - rash)' : 'কোনো অ্যালার্জি নেই'}
                        className="col-span-8 sm:col-span-6 bg-white disabled:bg-slate-100 border border-slate-200 rounded-lg px-3 py-1.5"
                      />
                    </div>
                  ))}
                </div>
              </div>

              {/* Step 5B: Current Medications */}
              <div>
                <div className="flex items-center justify-between mb-2">
                  <h4 className="font-bold text-slate-900">ধাপ ৫খ: বর্তমানে সেবনরত ওষুধ (Current Medications)</h4>
                  <button
                    type="button"
                    onClick={() => setForm({
                      ...form,
                      currentMedications: [...form.currentMedications, { medicationName: '', dosage: '', frequencyPerDay: '', duration: '', prescribedBy: 'Doctor' }]
                    })}
                    className="text-emerald-700 font-semibold flex items-center gap-1 hover:underline"
                  >
                    <Plus className="w-3.5 h-3.5" /> Add Medication
                  </button>
                </div>
                <div className="space-y-2">
                  {form.currentMedications.map((m, idx) => (
                    <div key={idx} className="grid grid-cols-12 gap-2 items-center">
                      <input
                        type="text"
                        value={m.medicationName}
                        onChange={(e) => {
                          const updated = [...form.currentMedications];
                          updated[idx] = { ...m, medicationName: e.target.value };
                          setForm({ ...form, currentMedications: updated });
                        }}
                        placeholder="ওষুধের নাম"
                        className="col-span-4 bg-slate-50 border border-slate-200 rounded-lg px-2.5 py-1.5"
                      />
                      <input
                        type="text"
                        value={m.dosage}
                        onChange={(e) => {
                          const updated = [...form.currentMedications];
                          updated[idx] = { ...m, dosage: e.target.value };
                          setForm({ ...form, currentMedications: updated });
                        }}
                        placeholder="ডোজ (500mg)"
                        className="col-span-2 bg-slate-50 border border-slate-200 rounded-lg px-2.5 py-1.5"
                      />
                      <input
                        type="text"
                        value={m.frequencyPerDay}
                        onChange={(e) => {
                          const updated = [...form.currentMedications];
                          updated[idx] = { ...m, frequencyPerDay: e.target.value };
                          setForm({ ...form, currentMedications: updated });
                        }}
                        placeholder="কতবার/দিন"
                        className="col-span-2 bg-slate-50 border border-slate-200 rounded-lg px-2.5 py-1.5"
                      />
                      <input
                        type="text"
                        value={m.duration}
                        onChange={(e) => {
                          const updated = [...form.currentMedications];
                          updated[idx] = { ...m, duration: e.target.value };
                          setForm({ ...form, currentMedications: updated });
                        }}
                        placeholder="কতদিন ধরে"
                        className="col-span-2 bg-slate-50 border border-slate-200 rounded-lg px-2.5 py-1.5"
                      />
                      <select
                        value={m.prescribedBy}
                        onChange={(e) => {
                          const updated = [...form.currentMedications];
                          updated[idx] = { ...m, prescribedBy: e.target.value };
                          setForm({ ...form, currentMedications: updated });
                        }}
                        className="col-span-1 bg-slate-50 border border-slate-200 rounded-lg px-1 py-1.5"
                      >
                        <option value="Doctor">Dr</option>
                        <option value="Self">Self</option>
                      </select>
                      <button
                        type="button"
                        onClick={() => setForm({ ...form, currentMedications: form.currentMedications.filter((_, i) => i !== idx) })}
                        className="col-span-1 text-red-500 hover:text-red-700 flex justify-center"
                      >
                        <Trash2 className="w-4 h-4" />
                      </button>
                    </div>
                  ))}
                </div>
              </div>

              {/* Step 6: Immunization History */}
              <div>
                <h4 className="font-bold text-slate-900 mb-2">ধাপ ৬: টিকা / ইমিউনাইজেশন রেকর্ড (EPI Immunization History)</h4>
                <div className="border border-slate-200 rounded-xl overflow-hidden">
                  <table className="w-full text-left">
                    <thead className="bg-slate-50 border-b border-slate-200">
                      <tr>
                        <th className="p-2.5">টিকা (Vaccine)</th>
                        <th className="p-2.5 text-center w-24">নেওয়া হয়েছে</th>
                        <th className="p-2.5 w-32">তারিখ / বছর</th>
                        <th className="p-2.5 w-24">ডোজ সংখ্যা</th>
                      </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-100">
                      {form.immunizations.map((imm, idx) => (
                        <tr key={idx} className={imm.taken ? 'bg-emerald-50/40' : ''}>
                          <td className="p-2.5 font-medium text-slate-800">{imm.vaccineName}</td>
                          <td className="p-2.5 text-center">
                            <input
                              type="checkbox"
                              checked={imm.taken}
                              onChange={(e) => {
                                const updated = [...form.immunizations];
                                updated[idx] = { ...imm, taken: e.target.checked };
                                setForm({ ...form, immunizations: updated });
                              }}
                              className="accent-emerald-600 w-4 h-4"
                            />
                          </td>
                          <td className="p-2">
                            <input
                              type="text"
                              disabled={!imm.taken}
                              value={imm.dateOrYear}
                              onChange={(e) => {
                                const updated = [...form.immunizations];
                                updated[idx] = { ...imm, dateOrYear: e.target.value };
                                setForm({ ...form, immunizations: updated });
                              }}
                              placeholder={imm.taken ? 'YYYY / Date' : '—'}
                              className="w-full bg-white disabled:bg-slate-100 border border-slate-200 rounded-lg px-2 py-1"
                            />
                          </td>
                          <td className="p-2">
                            <input
                              type="number"
                              disabled={!imm.taken}
                              value={imm.doseCount ?? ''}
                              onChange={(e) => {
                                const updated = [...form.immunizations];
                                updated[idx] = { ...imm, doseCount: e.target.value ? Number(e.target.value) : undefined };
                                setForm({ ...form, immunizations: updated });
                              }}
                              className="w-full bg-white disabled:bg-slate-100 border border-slate-200 rounded-lg px-2 py-1"
                            />
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
          )}
        </div>

        {/* Modal Footer */}
        <div className="px-6 py-3.5 bg-slate-50 border-t border-slate-200 flex items-center justify-between">
          <span className="text-[11px] text-slate-500">
            Saves directly to longitudinal EHR & HL7 FHIR R4 Bundle
          </span>
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={onClose}
              className="px-4 py-2 text-xs font-semibold text-slate-600 hover:bg-slate-200/70 rounded-xl"
            >
              Cancel
            </button>
            <button
              type="button"
              onClick={handleSave}
              disabled={saving}
              className="px-5 py-2 bg-emerald-600 hover:bg-emerald-700 disabled:bg-slate-300 text-white text-xs font-semibold rounded-xl transition flex items-center gap-1.5 shadow-xs"
            >
              <CheckCircle2 className="w-4 h-4" />
              {saving ? 'Saving...' : 'Save Clinical Profile'}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
