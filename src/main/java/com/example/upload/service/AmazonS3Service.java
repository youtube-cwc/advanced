package com.example.upload.service;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.ObjectMetadata;
import java.io.IOException;
import java.util.UUID;

@Service
public class AmazonS3Service {

    @Autowired
    private AmazonS3 amazonS3;

    public String uploadFile(MultipartFile file) throws IOException {
        String bucketName = "test-codewithchai";
        String fileName = UUID.randomUUID().toString() + "-" + file.getOriginalFilename();
        amazonS3.putObject(bucketName, fileName, file.getInputStream(), new ObjectMetadata());
        return amazonS3.getUrl(bucketName, fileName).toString();
    }
}

