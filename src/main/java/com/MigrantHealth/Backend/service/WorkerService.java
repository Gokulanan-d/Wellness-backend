package com.MigrantHealth.Backend.service;

import ca.uhn.fhir.rest.api.MethodOutcome;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import com.MigrantHealth.Backend.model.Worker;
import com.MigrantHealth.Backend.repository.WorkerRepository;
import org.hl7.fhir.r4.model.ContactPoint;
import org.hl7.fhir.r4.model.Patient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
public class WorkerService {
    private final WorkerRepository repo;
    private final IGenericClient fhirClient;
    public WorkerService(WorkerRepository repo,IGenericClient fhirClient) {
        this.repo = repo;
        this.fhirClient = fhirClient;
    }

    public Worker register(Worker w) {
        Worker savedWorker = repo.save(w);

        // Optional: create corresponding FHIR Patient
        Patient patient = new Patient();
        patient.addName().setFamily(w.getName());
        patient.addTelecom().setSystem(ContactPoint.ContactPointSystem.PHONE).setValue(w.getPhone());

        MethodOutcome outcome = fhirClient.create().resource(patient).execute();
        savedWorker.setAbhaId(outcome.getId().getIdPart()); // store FHIR ID

        return savedWorker;
    }

    public Worker getProfile(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Worker not found"));
    }
    public Optional<Worker> findByPhone(String phone) {
        return repo.findByPhone(phone);
    }

    public Worker save(Worker worker) {
        return repo.save(worker);
    }
}
