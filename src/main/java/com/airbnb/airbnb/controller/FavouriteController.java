package com.airbnb.airbnb.controller;

import com.airbnb.airbnb.entity.Favourite;
import com.airbnb.airbnb.entity.Property;
import com.airbnb.airbnb.entity.PropertyUser;
import com.airbnb.airbnb.repository.FavouriteRepository;
import com.airbnb.airbnb.repository.PropertyRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/favourite")
@CrossOrigin(origins = "http://localhost:4200")
public class FavouriteController {

    private FavouriteRepository favouriteRepository;
    private PropertyRepository  propertyRepository;
    public FavouriteController(FavouriteRepository favouriteRepository,PropertyRepository  propertyRepository) {
        this.favouriteRepository = favouriteRepository;
        this.propertyRepository = propertyRepository;
    }
    @PostMapping
    public ResponseEntity<?> toggleFavourite(
            @RequestBody Favourite favourite,
            @AuthenticationPrincipal PropertyUser user) {

        Long propertyId = favourite.getProperty().getId();

        // Check if favorite already exists
        Optional<Favourite> existing =
                favouriteRepository.findByPropertyUserIdAndPropertyId(user.getId(), propertyId);

        // If user sends isFavourite = true → ADD
        if (favourite.getIsFavourite()) {

            // Already exists? Return existing (idempotent)
            if (existing.isPresent()) {
                return ResponseEntity.ok(existing.get());
            }

            // Fetch full property
            Property property = propertyRepository.findById(propertyId)
                    .orElseThrow(() -> new RuntimeException("Property not found"));

            Favourite newFav = new Favourite();
            newFav.setIsFavourite(true);
            newFav.setProperty(property);
            newFav.setPropertyUser(user);

            Favourite saved = favouriteRepository.save(newFav);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        }

        // If user sends isFavourite = false → REMOVE
        if (existing.isPresent()) {
            favouriteRepository.delete(existing.get());
            return ResponseEntity.ok("Favourite removed");
        }

        return ResponseEntity.ok("Nothing to remove");
    }





    @PutMapping("/update/{id}")
    public ResponseEntity<Favourite> updateFav(@PathVariable long id,@RequestBody Favourite favourite,
       @AuthenticationPrincipal PropertyUser user){
        favourite.setPropertyUser(user);
        Favourite fav = favouriteRepository.findById(id).get();
        fav.setIsFavourite(favourite.getIsFavourite());
        fav.setProperty(fav.getProperty());
        Favourite updateFav = favouriteRepository.save(fav);
        return new ResponseEntity<>(updateFav,HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<List<Favourite>> getAllFav(){
        List<Favourite> all = favouriteRepository.findAll();
        return new ResponseEntity<>(all,HttpStatus.OK);
    }


    @GetMapping("/usersFav")
    public ResponseEntity<List<Favourite>> getAllFavByUser(
            @AuthenticationPrincipal PropertyUser user) {

        List<Favourite> all = favouriteRepository.findByPropertyUser_Id(user.getId());
        return new ResponseEntity<>(all, HttpStatus.OK);
    }

}
