package com.example.upload.controller;

import com.example.upload.service.CustomerService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @PostMapping("/upload")
    public ResponseEntity<String> uploadImage(@RequestParam("file") MultipartFile file,
                                              @RequestParam("name") String name,
                                              @RequestParam("email") String email) {
        try {
            String imageUrl = customerService.uploadImage(file);
            customerService.saveCustomer(name, email, imageUrl);
            return ResponseEntity.ok("File uploaded successfully");
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to upload file");
        }
    }


    @GetMapping("/image/{customerId}")
    public ResponseEntity<ByteArrayResource> getImage(@PathVariable Long customerId) {
        System.out.println("hehe");
        String imageUrl = customerService.getImageUrlById(customerId);
        if (imageUrl != null) {
            try {
                // Make a request to AWS S3 to get the image bytes
                byte[] imageBytes = getImageBytesFromS3(imageUrl);
                if (imageBytes != null) {
                    ByteArrayResource resource = new ByteArrayResource(imageBytes);
                    return ResponseEntity.ok()
                            .contentType(MediaType.IMAGE_JPEG)
                            .body(resource);
                }
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
        }
        return ResponseEntity.notFound().build();
    }

    // Method to retrieve image bytes from AWS S3 (to be implemented)
    private byte[] getImageBytesFromS3(String imageUrl) throws IOException {

        return customerService.getImageBytesFromS3(imageUrl);
    }
}

