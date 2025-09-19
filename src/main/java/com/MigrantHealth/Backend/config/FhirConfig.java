package com.MigrantHealth.Backend.config;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.rest.client.api.IGenericClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FhirConfig {
    @Bean
    public FhirContext fhirContext() {
        return FhirContext.forR4();
    }
    @Bean
    public IGenericClient fhirClient() {
        FhirContext ctx = FhirContext.forR4();
        return ctx.newRestfulGenericClient("http://localhost:8082/fhir");
    }
}
