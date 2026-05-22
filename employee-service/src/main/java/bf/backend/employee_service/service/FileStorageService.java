package bf.backend.employee_service.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    // TODO: implement S3 upload in next prompt
    String uploadFile(MultipartFile file, String keyPrefix);
}
