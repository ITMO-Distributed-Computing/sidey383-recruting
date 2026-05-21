package ru.sidey383.posting.infrastructure;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class S3FileStorageService {

    private final S3Client s3Client;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    @Value("${aws.s3.endpoint-url:}")
    private String endpointUrl;

    public String upload(MultipartFile file) {
        String key = UUID.randomUUID().toString();
        try {
            s3Client.putObject(
                    PutObjectRequest.builder()
                            .bucket(bucketName).key(key)
                            .contentType(file.getContentType())
                            .contentLength(file.getSize()).build(),
                    RequestBody.fromBytes(file.getBytes()));
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file to storage", e);
        }
        return key;
    }

    public String getDownloadUrl(String fileId) {
        if (endpointUrl != null && !endpointUrl.isBlank()) {
            return endpointUrl + "/" + bucketName + "/" + fileId;
        }
        return "https://" + bucketName + ".s3.amazonaws.com/" + fileId;
    }

    public void delete(String fileId) {
        s3Client.deleteObject(DeleteObjectRequest.builder()
                .bucket(bucketName).key(fileId).build());
    }
}
