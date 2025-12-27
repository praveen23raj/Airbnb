package com.airbnb.airbnb.repository;

import com.airbnb.airbnb.entity.Property;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PropertyRepository extends JpaRepository<Property, Long> {
//    @Query("select p from Property p JOIN Location l on p.location=l.id JOIN Country c on p.country=c.id where l.locationName=:locationName or c.countryName=:locationName")
//    List<Property> findPropertyBylocation(@Param("locationName") String locationName);

//    @Query("select p from Property p " +
//            "JOIN Location l on p.location=l.id " +
//            "JOIN Country c on p.country=c.id " +
//            "where l.locationName like %:locationName% or c.countryName like %:locationName%")
@Query("select p from Property p " +
        "JOIN Location l on p.location=l.id " +
        "JOIN Country c on p.country=c.id " +
        "where LOWER(l.locationName) like LOWER(concat('%', :locationName, '%')) " +
        "or LOWER(c.countryName) like LOWER(concat('%', :locationName, '%'))")

List<Property> findPropertyBylocation(@Param("locationName") String locationName);

}