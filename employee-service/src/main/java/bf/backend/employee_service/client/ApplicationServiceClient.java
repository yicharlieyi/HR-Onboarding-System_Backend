package bf.backend.employee_service.client;

import bf.backend.employee_service.config.FeignConfig;
import bf.backend.employee_service.dto.request.ApplicationDocumentMetadataRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;

@FeignClient(name = "application-service", configuration = FeignConfig.class)
public interface ApplicationServiceClient {
    @PostMapping("/application/documents")
    void createDocumentMetadata(@Valid @RequestBody ApplicationDocumentMetadataRequest request);
}