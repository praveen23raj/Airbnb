package com.airbnb.airbnb.controller;

import com.airbnb.airbnb.entity.Property;
import com.airbnb.airbnb.entity.PropertyUser;
import com.airbnb.airbnb.entity.Review;
import com.airbnb.airbnb.repository.PropertyRepository;
import com.airbnb.airbnb.repository.ReviewRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/reviews")
@CrossOrigin(origins = "http://localhost:4200")
public class ReviewController {

    private PropertyRepository propertyRepository;
    private ReviewRepository reviewRepository;

    public ReviewController(PropertyRepository propertyRepository, ReviewRepository reviewRepository) {
        this.propertyRepository = propertyRepository;
        this.reviewRepository = reviewRepository;
    }

    @PostMapping("{propertyId}")
    public ResponseEntity<String> addReview(
          @PathVariable long propertyId,
          @RequestBody Review review,
          @AuthenticationPrincipal PropertyUser user){

        Optional<Property> opProperty = propertyRepository.findById(propertyId);
        Property property = opProperty.get();

        Review r = reviewRepository.findReviewByUserIdAndPropertyId(property, user);
        if(r!=null){
            return  new ResponseEntity<>("You hav Already added review to this Property",HttpStatus.BAD_REQUEST);
        }
        review.setProperty(property);
        review.setPropertyUser(user);
        reviewRepository.save(review);
        return new ResponseEntity<>("Review Added Successfully", HttpStatus.CREATED);
  }

  @GetMapping("/userReview")
  public ResponseEntity<List<Review>> getPropertyByUser(@AuthenticationPrincipal PropertyUser user){
      List<Review> reviews = reviewRepository.findByPropertyUser(user);
      return new ResponseEntity<>(reviews,HttpStatus.OK);
  }


}
