package com.example.upload.service;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.S3Object;
import com.example.upload.model.Customer;
import com.example.upload.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

@Service
public class CustomerService {

    @Autowired
    private AmazonS3Service amazonS3Service;

    @Autowired
    private AmazonS3 amazonS3;

    @Autowired
    private CustomerRepository customerRepository;

    public String uploadImage(MultipartFile file) throws IOException {
        return amazonS3Service.uploadFile(file);
    }

    public void saveCustomer(String name, String email, String imageUrl) {
        Customer customer = new Customer();
        customer.setName(name);
        customer.setEmail(email);
        customer.setImageUrl(imageUrl);
        customerRepository.save(customer);
    }

    public String getImageUrlById(Long customerId) {
        Customer customer = customerRepository.findById(customerId).orElse(null);
        if (customer != null) {
            return customer.getImageUrl();
        }
        return null;
    }

    public byte[] getImageBytesFromS3(String imageUrl) throws IOException {
        // Extract bucket name and key from the S3 URL
        String[] parts = imageUrl.replace("https://", "").split("/");
//        String bucketName = parts[0];
        String bucketName="test-codewithchai";
//        String key = String.join("/", parts[1]);
        String key = URLDecoder.decode(parts[1], StandardCharsets.UTF_8);
        // Get the object from S3
        S3Object s3Object = amazonS3.getObject(bucketName, key);
        try (InputStream inputStream = s3Object.getObjectContent()) {
            // Read the input stream and write to ByteArrayOutputStream
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            return outputStream.toByteArray();
        }
    }
}
