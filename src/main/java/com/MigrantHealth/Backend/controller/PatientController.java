package com.MigrantHealth.Backend.controller;

import ca.uhn.fhir.rest.client.api.IGenericClient;
import org.hl7.fhir.r4.model.HumanName;
import org.hl7.fhir.r4.model.Identifier;
import org.hl7.fhir.r4.model.Patient;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final IGenericClient fhirClient;

    public PatientController(IGenericClient fhirClient) {
        this.fhirClient = fhirClient;
    }

    @PostMapping("/create")
    public String createPatient(@RequestParam String name, @RequestParam String phone) {
        Patient patient = new Patient();

        // Add name
        patient.addName(new HumanName().setFamily(name).addGiven(name));

        // Add phone as telecom
        patient.addTelecom().setValue(phone).setSystem(org.hl7.fhir.r4.model.ContactPoint.ContactPointSystem.PHONE);

        // Add identifier (e.g. WorkerID / local system ID)
        patient.addIdentifier(new Identifier()
                .setSystem("http://migranthealth.com/workerid")
                .setValue(phone));

        // Save patient to FHIR server
        var outcome = fhirClient.create()
                .resource(patient)
                .execute();

        return "Created Patient with ID: " + outcome.getId().getValue();
    }

    @GetMapping("/{id}")
    public Patient getPatient(@PathVariable String id) {
        return fhirClient.read()
                .resource(Patient.class)
                .withId(id)
                .execute();
    }
}
