package com.airbnb.airbnb.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/countries")
@CrossOrigin(origins = "http://localhost:4200")
public class CountryController {
    @PostMapping("/addCountry")
    public String addCountry(){
        return "done";
    }
}
