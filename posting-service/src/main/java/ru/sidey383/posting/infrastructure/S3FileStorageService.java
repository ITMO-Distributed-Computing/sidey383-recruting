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
    private final software.amazon.awssdk.services.s3.presigner.S3Presigner presigner;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;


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
        return presigner.presignGetObject(builder -> builder
                .signatureDuration(java.time.Duration.ofMinutes(5))
                .getObjectRequest(request -> request.bucket(bucketName).key(fileId))).url().toString();
    }

    public void delete(String fileId) {
        s3Client.deleteObject(DeleteObjectRequest.builder()
                .bucket(bucketName).key(fileId).build());
    }
}
