package com.dghs.healthcard.service;

import com.dghs.healthcard.domain.*;
import com.dghs.healthcard.dto.PatientEhrProfileDto;
import com.dghs.healthcard.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class FhirService {
    private final PatientRepository patientRepository;
    private final HealthIdentifierRepository healthIdentifierRepository;
    private final EncounterRepository encounterRepository;
    private final ConditionRepository conditionRepository;
    private final MedicationRepository medicationRepository;
    private final DiagnosticReportRepository diagnosticReportRepository;
    private final PatientService patientService;

    private final ObjectMapper objectMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

    public FhirService(PatientRepository patientRepository, HealthIdentifierRepository healthIdentifierRepository,
                       EncounterRepository encounterRepository, ConditionRepository conditionRepository,
                       MedicationRepository medicationRepository, DiagnosticReportRepository diagnosticReportRepository,
                       PatientService patientService) {
        this.patientRepository = patientRepository;
        this.healthIdentifierRepository = healthIdentifierRepository;
        this.encounterRepository = encounterRepository;
        this.conditionRepository = conditionRepository;
        this.medicationRepository = medicationRepository;
        this.diagnosticReportRepository = diagnosticReportRepository;
        this.patientService = patientService;
    }

    public String getPatientAsFhirJson(UUID patientId) {
        try {
            Patient p = patientRepository.findById(patientId)
                    .orElseThrow(() -> new IllegalArgumentException("Patient not found"));
            HealthIdentifier hid = healthIdentifierRepository.findByPatientId(patientId).orElse(null);

            Map<String, Object> fhirPatient = buildPatientResource(p, hid);
            return objectMapper.writeValueAsString(fhirPatient);
        } catch (Exception e) {
            throw new RuntimeException("Error serializing FHIR Patient", e);
        }
    }

    public String getPatientBundleAsFhirJson(UUID patientId) {
        try {
            Patient p = patientRepository.findById(patientId)
                    .orElseThrow(() -> new IllegalArgumentException("Patient not found"));
            HealthIdentifier hid = healthIdentifierRepository.findByPatientId(patientId).orElse(null);

            Map<String, Object> bundle = new LinkedHashMap<>();
            bundle.put("resourceType", "Bundle");
            bundle.put("id", UUID.randomUUID().toString());
            bundle.put("meta", Map.of("lastUpdated", java.time.Instant.now().toString()));
            bundle.put("type", "document");

            List<Map<String, Object>> entries = new ArrayList<>();

            entries.add(wrapEntry(buildPatientResource(p, hid)));

            // Emit longitudinal AllergyIntolerance, Immunization & Vital Signs Observation resources
            PatientEhrProfileDto profile = patientService.getPatientProfile(patientId);
            if (profile.getAllergies() != null) {
                for (PatientEhrProfileDto.AllergyItem allergy : profile.getAllergies()) {
                    if (allergy.isHasAllergy()) {
                        entries.add(wrapEntry(buildAllergyResource(allergy, p)));
                    }
                }
            }
            if (profile.getImmunizations() != null) {
                for (PatientEhrProfileDto.ImmunizationItem imm : profile.getImmunizations()) {
                    if (imm.isTaken()) {
                        entries.add(wrapEntry(buildImmunizationResource(imm, p)));
                    }
                }
            }
            if (profile.getLatestVitals() != null) {
                entries.addAll(buildVitalObservations(profile.getLatestVitals(), p).stream().map(this::wrapEntry).toList());
            }

            List<Encounter> encounters = encounterRepository.findByPatientIdOrderByVisitDateDesc(patientId);
            for (Encounter enc : encounters) {
                entries.add(wrapEntry(buildEncounterResource(enc, p)));

                List<ConditionRecord> conditions = conditionRepository.findByEncounterId(enc.getId());
                for (ConditionRecord cond : conditions) {
                    entries.add(wrapEntry(buildConditionResource(cond, p)));
                }

                List<MedicationRecord> medications = medicationRepository.findByEncounterId(enc.getId());
                for (MedicationRecord med : medications) {
                    entries.add(wrapEntry(buildMedicationResource(med, p)));
                }

                List<DiagnosticReportRecord> reports = diagnosticReportRepository.findByEncounterId(enc.getId());
                for (DiagnosticReportRecord rep : reports) {
                    entries.add(wrapEntry(buildDiagnosticReportResource(rep, p)));
                }
            }

            bundle.put("total", entries.size());
            bundle.put("entry", entries);

            return objectMapper.writeValueAsString(bundle);
        } catch (Exception e) {
            throw new RuntimeException("Error generating FHIR Bundle", e);
        }
    }

    private Map<String, Object> wrapEntry(Map<String, Object> resource) {
        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("fullUrl", "urn:uuid:" + resource.get("id"));
        entry.put("resource", resource);
        return entry;
    }

    private Map<String, Object> buildPatientResource(Patient p, HealthIdentifier hid) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("resourceType", "Patient");
        map.put("id", p.getId().toString());

        List<Map<String, String>> identifiers = new ArrayList<>();
        if (hid != null) {
            identifiers.add(Map.of(
                    "system", "https://dghs.gov.bd/fhir/identifier/health-id",
                    "value", hid.getIdentifierValue(),
                    "use", "official"
            ));
        }
        if (p.getNidMasked() != null) {
            identifiers.add(Map.of(
                    "system", "https://nidw.gov.bd/fhir/identifier/nid-masked",
                    "value", p.getNidMasked()
            ));
        }
        map.put("identifier", identifiers);

        map.put("name", List.of(Map.of(
                "use", "official",
                "text", p.getFullName()
        )));

        if (p.getGender() != null) {
            map.put("gender", p.getGender().toLowerCase());
        }
        if (p.getDateOfBirth() != null) {
            map.put("birthDate", p.getDateOfBirth().toString());
        }
        if (p.getPhone() != null) {
            List<Map<String, String>> telecom = new ArrayList<>();
            telecom.add(Map.of("system", "phone", "value", p.getPhone()));
            if (p.getEmail() != null && !p.getEmail().isBlank()) {
                telecom.add(Map.of("system", "email", "value", p.getEmail()));
            }
            map.put("telecom", telecom);
        }
        if (p.getAddress() != null) {
            Map<String, Object> addr = new LinkedHashMap<>();
            addr.put("text", p.getAddress());
            if (p.getDistrict() != null) addr.put("district", p.getDistrict());
            if (p.getDivision() != null) addr.put("state", p.getDivision());
            addr.put("country", "BD");
            map.put("address", List.of(addr));
        }

        return map;
    }

    private Map<String, Object> buildAllergyResource(PatientEhrProfileDto.AllergyItem allergy, Patient p) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("resourceType", "AllergyIntolerance");
        map.put("id", UUID.randomUUID().toString());
        map.put("clinicalStatus", Map.of(
                "coding", List.of(Map.of("system", "http://terminology.hl7.org/CodeSystem/allergyintolerance-clinical", "code", "active"))
        ));
        map.put("code", Map.of("text", allergy.getCategory() + ": " + allergy.getSubstanceAndReaction()));
        map.put("patient", Map.of("reference", "Patient/" + p.getId()));
        return map;
    }

    private Map<String, Object> buildImmunizationResource(PatientEhrProfileDto.ImmunizationItem imm, Patient p) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("resourceType", "Immunization");
        map.put("id", UUID.randomUUID().toString());
        map.put("status", "completed");
        map.put("vaccineCode", Map.of("text", imm.getVaccineName()));
        map.put("patient", Map.of("reference", "Patient/" + p.getId()));
        if (imm.getDateOrYear() != null && !imm.getDateOrYear().isBlank()) {
            map.put("occurrenceString", imm.getDateOrYear());
        }
        return map;
    }

    private List<Map<String, Object>> buildVitalObservations(PatientEhrProfileDto.VitalSignsDto v, Patient p) {
        List<Map<String, Object>> obs = new ArrayList<>();
        if (v.getBloodPressureSystolic() != null && v.getBloodPressureDiastolic() != null) {
            obs.add(vitalObs("85354-9", "Blood pressure panel",
                    v.getBloodPressureSystolic() + "/" + v.getBloodPressureDiastolic() + " mmHg", p));
        }
        if (v.getTemperature() != null) {
            obs.add(vitalObs("8310-5", "Body temperature",
                    v.getTemperature() + " " + (v.getTemperatureUnit() != null ? v.getTemperatureUnit() : "°F"), p));
        }
        if (v.getPulseRate() != null) {
            obs.add(vitalObs("8867-4", "Heart rate", v.getPulseRate() + " /min", p));
        }
        if (v.getSpo2() != null) {
            obs.add(vitalObs("2708-6", "Oxygen saturation in Arterial blood", v.getSpo2() + " %", p));
        }
        if (v.getBmi() != null) {
            obs.add(vitalObs("39156-5", "Body mass index (BMI)", v.getBmi() + " kg/m2", p));
        }
        return obs;
    }

    private Map<String, Object> vitalObs(String loincCode, String display, String valueText, Patient p) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("resourceType", "Observation");
        map.put("id", UUID.randomUUID().toString());
        map.put("status", "final");
        map.put("category", List.of(Map.of(
                "coding", List.of(Map.of("system", "http://terminology.hl7.org/CodeSystem/observation-category", "code", "vital-signs"))
        )));
        map.put("code", Map.of(
                "coding", List.of(Map.of("system", "http://loinc.org", "code", loincCode, "display", display)),
                "text", display
        ));
        map.put("subject", Map.of("reference", "Patient/" + p.getId()));
        map.put("valueString", valueText);
        return map;
    }

    private Map<String, Object> buildEncounterResource(Encounter enc, Patient p) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("resourceType", "Encounter");
        map.put("id", enc.getId().toString());
        map.put("status", "finished");
        map.put("class", Map.of(
                "system", "http://terminology.hl7.org/CodeSystem/v3-ActCode",
                "code", "AMB",
                "display", "Ambulatory Outpatient"
        ));
        map.put("subject", Map.of("reference", "Patient/" + p.getId(), "display", p.getFullName()));
        map.put("serviceProvider", Map.of("display", enc.getHospital().getName()));
        map.put("participant", List.of(Map.of(
                "individual", Map.of("display", enc.getDoctor().getFullName() + " (" + enc.getDoctor().getSpecialty() + ")")
        )));
        map.put("period", Map.of("start", enc.getVisitDate().toString()));
        return map;
    }

    private Map<String, Object> buildConditionResource(ConditionRecord cond, Patient p) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("resourceType", "Condition");
        map.put("id", cond.getId().toString());
        map.put("clinicalStatus", Map.of(
                "coding", List.of(Map.of(
                        "system", "http://terminology.hl7.org/CodeSystem/condition-clinical",
                        "code", cond.getClinicalStatus() != null ? cond.getClinicalStatus() : "active"
                ))
        ));
        map.put("code", Map.of(
                "coding", List.of(Map.of(
                        "system", "http://hl7.org/fhir/sid/icd-10",
                        "code", cond.getCode() != null ? cond.getCode() : "R69"
                )),
                "text", cond.getDescription()
        ));
        map.put("subject", Map.of("reference", "Patient/" + p.getId()));
        return map;
    }

    private Map<String, Object> buildMedicationResource(MedicationRecord med, Patient p) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("resourceType", "MedicationRequest");
        map.put("id", med.getId().toString());
        map.put("status", "active");
        map.put("intent", "order");
        map.put("subject", Map.of("reference", "Patient/" + p.getId()));
        map.put("medicationCodeableConcept", Map.of(
                "text", med.getMedicationName() + " " + (med.getDosage() != null ? med.getDosage() : "")
        ));
        map.put("dosageInstruction", List.of(Map.of(
                "text", String.format("%s for %s (%s)",
                        med.getFrequency() != null ? med.getFrequency() : "As directed",
                        med.getDuration() != null ? med.getDuration() : "Ongoing",
                        med.getInstructions() != null ? med.getInstructions() : "Take with water")
        )));
        return map;
    }

    private Map<String, Object> buildDiagnosticReportResource(DiagnosticReportRecord rep, Patient p) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("resourceType", "DiagnosticReport");
        map.put("id", rep.getId().toString());
        map.put("status", rep.getStatus() != null ? rep.getStatus().toLowerCase() : "final");
        map.put("code", Map.of(
                "coding", List.of(Map.of("system", "https://dghs.gov.bd/fhir/codes/tests", "code", rep.getTestCode())),
                "text", rep.getTestName()
        ));
        map.put("subject", Map.of("reference", "Patient/" + p.getId()));
        map.put("effectiveDateTime", rep.getIssuedDate().toString());
        map.put("conclusion", rep.getResultSummary());
        return map;
    }
}
