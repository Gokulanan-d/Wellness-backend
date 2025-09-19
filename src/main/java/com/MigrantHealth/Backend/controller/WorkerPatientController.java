package com.MigrantHealth.Backend.controller;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import com.MigrantHealth.Backend.model.Worker;
import com.MigrantHealth.Backend.repository.WorkerRepository;
import org.hl7.fhir.r4.model.Patient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/workers")
public class WorkerPatientController {

    @Autowired
    private WorkerRepository workerRepository;

    private final IGenericClient fhirClient;

    public WorkerPatientController() {
        // Connect to your running FHIR server (HAPI)
        FhirContext ctx = FhirContext.forR4();
        this.fhirClient = ctx.newRestfulGenericClient("http://localhost:8082/fhir");
    }

    @GetMapping("/{id}/details")
    public Map<String, Object> getWorkerWithPatient(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        // 1. Get Worker from DB
        Worker worker = workerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Worker not found"));
        response.put("worker", worker);

        // 2. Fetch Patient by ABHA ID (stored in worker)
        Patient patient = fhirClient
                .search()
                .forResource(Patient.class)
                .where(Patient.IDENTIFIER.exactly().code(worker.getAbhaId()))
                .returnBundle(org.hl7.fhir.r4.model.Bundle.class)
                .execute()
                .getEntry()
                .stream()
                .findFirst()
                .map(e -> (Patient) e.getResource())
                .orElse(null);

        response.put("patient", patient);

        return response;
    }
}