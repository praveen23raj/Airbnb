package com.airbnb.airbnb.service;

import com.airbnb.airbnb.dto.LoginDto;
import com.airbnb.airbnb.dto.PropertyUserDto;
import com.airbnb.airbnb.entity.PropertyUser;
import com.airbnb.airbnb.repository.PropertyUserRepository;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {
    private JWTService jwtService;
    private PropertyUserRepository userRepository;

    public UserService(JWTService jwtService, PropertyUserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;

    }
    public PropertyUser addUser(PropertyUserDto propertyUserDto){
        PropertyUser user=new PropertyUser();
        user.setFirstName(propertyUserDto.getFirstName());
        user.setLastName(propertyUserDto.getLastName());
        user.setEmail(propertyUserDto.getEmail());
        user.setUsername(propertyUserDto.getUsername());
        user.setPassword(BCrypt.hashpw(propertyUserDto.getPassword(),BCrypt.gensalt(10)));
        user.setUserRole(propertyUserDto.getUserRole());
        PropertyUser savedUser = userRepository.save(user);
        return savedUser;
    }

    public String verifyLogin(LoginDto loginDto) {
        Optional<PropertyUser> opUser = userRepository.findByUsername(loginDto.getUsername());
        if(opUser.isPresent()){
            PropertyUser propertyUser = opUser.get();
           if(  BCrypt.checkpw(loginDto.getPassword(),propertyUser.getPassword())){
               return jwtService.generateToken(propertyUser);
           }
        }
        return null;
    }
}
