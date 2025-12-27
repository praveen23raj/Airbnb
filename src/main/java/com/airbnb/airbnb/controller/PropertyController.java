package com.airbnb.airbnb.controller;

import com.airbnb.airbnb.dto.PropertyDto;
import com.airbnb.airbnb.entity.Country;
import com.airbnb.airbnb.entity.Location;
import com.airbnb.airbnb.entity.Property;
import com.airbnb.airbnb.repository.CountryRepository;
import com.airbnb.airbnb.repository.LocationRepository;
import com.airbnb.airbnb.repository.PropertyRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/properties")
@CrossOrigin(origins = "http://localhost:4200")
public class PropertyController {

    private final PropertyRepository propertyRepository;

    private final CountryRepository countryRepository;
    private final LocationRepository locationRepository;

    public PropertyController(PropertyRepository propertyRepository,CountryRepository countryRepository,
                              LocationRepository locationRepository) {
        this.propertyRepository = propertyRepository;
        this.countryRepository = countryRepository;
        this.locationRepository = locationRepository;
    }

    @GetMapping("{locationName}")
    public ResponseEntity<List<Property>> findProperty(@PathVariable String locationName){
        List<Property> properties = propertyRepository.findPropertyBylocation(locationName);
        return new ResponseEntity<>(properties, HttpStatus.OK);
    }

    @GetMapping("/allProperty")
    public ResponseEntity<List<Property>> findAllProperty(){
        List<Property> allProperties = propertyRepository.findAll();
        return new ResponseEntity<>(allProperties,HttpStatus.OK);
    }

    @GetMapping("/propertyById/{id}")
    public ResponseEntity<Property> findAllPropertyId(@PathVariable Long id){

        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No Property found with id " + id));


        return new ResponseEntity<>(property,HttpStatus.OK);
    }

    @PostMapping("/addProperty")
    public ResponseEntity<Property> addProperty(@RequestBody PropertyDto property){
        Property prop=new Property();
        prop.setPropertyName(property.getPropertyName());
        prop.setBathrooms(property.getBathrooms());
        prop.setBedrooms(property.getBedrooms());
        prop.setGuests(property.getGuests());
        prop.setCountry(property.getCountry());
        prop.setLocation(property.getLocation());
        prop.setNightlyPrice(property.getNightlyPrice());
        Property save = propertyRepository.save(prop);
        return new ResponseEntity<>(save,HttpStatus.CREATED);
    }

    @PatchMapping("/update/{propertyId}")
    public ResponseEntity<Property> updateProperty(
            @PathVariable Integer propertyId,
            @RequestBody PropertyDto dto) {

        Property property = propertyRepository.findById(Long.valueOf(propertyId))
                .orElseThrow(() -> new RuntimeException("Property not found with given id"));

        if (dto.getPropertyName() != null) {
            property.setPropertyName(dto.getPropertyName());
        }

        if (dto.getBedrooms() != null) {
            property.setBedrooms(dto.getBedrooms());
        }

        if (dto.getBathrooms() != null) {
            property.setBathrooms(dto.getBathrooms());
        }

        if (dto.getGuests() != null) {
            property.setGuests(dto.getGuests());
        }

        if (dto.getNightlyPrice() != null) {
            property.setNightlyPrice(dto.getNightlyPrice());
        }

        if (dto.getCountry() != null && dto.getCountry().getId() != null) {
            Country country = countryRepository.findById(dto.getCountry().getId())
                    .orElseThrow(() -> new RuntimeException("Country not found"));
            property.setCountry(country);
        }

        if (dto.getLocation() != null && dto.getLocation().getId() != null) {
            Location location = locationRepository.findById(dto.getLocation().getId())
                    .orElseThrow(() -> new RuntimeException("Location not found"));
            property.setLocation(location);
        }

        propertyRepository.save(property);
        return ResponseEntity.ok(property);
    }


}
