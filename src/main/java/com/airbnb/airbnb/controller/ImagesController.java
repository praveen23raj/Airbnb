package com.airbnb.airbnb.controller;

import com.airbnb.airbnb.entity.Images;
import com.airbnb.airbnb.entity.Property;
import com.airbnb.airbnb.entity.PropertyUser;
import com.airbnb.airbnb.repository.ImagesRepository;
import com.airbnb.airbnb.repository.PropertyRepository;
import com.airbnb.airbnb.service.BucketService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/images")
@CrossOrigin(origins = "http://localhost:4200")
public class ImagesController {

    private ImagesRepository imagesRepository;
    private PropertyRepository propertyRepository;
    private BucketService bucketService;

    public ImagesController(ImagesRepository imagesRepository, PropertyRepository propertyRepository, BucketService bucketService) {
        this.imagesRepository = imagesRepository;
        this.propertyRepository = propertyRepository;
        this.bucketService = bucketService;
    }


    @PostMapping(path = "/upload/file/{bucketName}/property/{propertyId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Images> uploadFile(@RequestParam MultipartFile file,
                                             @PathVariable String bucketName,
                                             @PathVariable long propertyId,
                                             @AuthenticationPrincipal PropertyUser user
                                             ) {
        String imageUrl = bucketService.uploadFile(file, bucketName);
        Property property = propertyRepository.findById(propertyId).get();

        Images img=new Images();

        img.setImageUrl(imageUrl);
        img.setProperty(property);
        img.setPropertyUser(user);

        Images savedImage = imagesRepository.save(img);


        return new ResponseEntity<>(savedImage, HttpStatus.OK);
    }
}
