package com.airbnb.airbnb.repository;

import com.airbnb.airbnb.entity.Property;
import com.airbnb.airbnb.entity.PropertyUser;
import com.airbnb.airbnb.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    @Query("select r from Review r where r.property=:property and r.propertyUser=:user")
    Review findReviewByUserIdAndPropertyId(@Param("property") Property property, @Param("user")PropertyUser user);


    List<Review> findByPropertyUser(PropertyUser user);
}