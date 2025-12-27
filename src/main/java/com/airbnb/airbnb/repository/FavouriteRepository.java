package com.airbnb.airbnb.repository;

import com.airbnb.airbnb.entity.Favourite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavouriteRepository extends JpaRepository<Favourite, Long> {
    Optional<Favourite> findByPropertyUserIdAndPropertyId(Long id, Long propertyId);

    List<Favourite> findByPropertyUser_Id(Long userId);


}