package com.airbnb.airbnb.controller;

import com.airbnb.airbnb.dto.BookingDto;
import com.airbnb.airbnb.entity.Booking;
import com.airbnb.airbnb.entity.Property;
import com.airbnb.airbnb.entity.PropertyUser;
import com.airbnb.airbnb.repository.BookingRepository;
import com.airbnb.airbnb.repository.PropertyRepository;
import com.airbnb.airbnb.service.BucketService;
import com.airbnb.airbnb.service.PdfService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;


@RestController
@RequestMapping("/api/v1/booking")
@CrossOrigin(origins = "http://localhost:4200")
public class BookingController {

    private BookingRepository bookingRepository;
    private PropertyRepository propertyRepository;

    private PdfService pdfService;
    private BucketService bucketService;


    public BookingController(BookingRepository bookingRepository, PropertyRepository propertyRepository, PdfService pdfService, BucketService bucketService) {
        this.bookingRepository = bookingRepository;
        this.propertyRepository = propertyRepository;
        this.pdfService = pdfService;
        this.bucketService = bucketService;
    }


    public ResponseEntity<List<Booking>> getBookingById(   @AuthenticationPrincipal PropertyUser user){

    bookingRepository.findByUserId(user.getId());

        return null;
    }


    @PostMapping("/createBooking/{propertyId}")
    public ResponseEntity<?> createBooking(
            @RequestBody Booking booking,
            @AuthenticationPrincipal PropertyUser user,
            @PathVariable long propertyId
    ) throws IOException {
        booking.setPropertyUser(user);
        Property property = propertyRepository.findById(propertyId).get();

        int propertyPrice = property.getNightlyPrice();
        int totalNights = booking.getTotalNights();
        int totalPrice = propertyPrice * totalNights;

        booking.setTotalPrice(totalPrice);
        booking.setProperty(property);

        Booking createdBooking = bookingRepository.save(booking);

        BookingDto dto = new BookingDto();
        dto.setBookindId(createdBooking.getId());
        dto.setGuestName(createdBooking.getGuestName());
        dto.setPrice(propertyPrice);
        dto.setTotalPrice(totalPrice);

        boolean b = pdfService.generatePdf("D://feb//" + "booking-confirmation-id" + createdBooking.getId() + ".pdf", dto);
        if(b){
            MultipartFile file=convertToMultipartFile("D://feb//" + "booking-confirmation-id" + createdBooking.getId() + ".pdf");
//            String uploadedFileUrl = bucketService.uploadFile(file, "myairbnb23");
//            System.out.println(uploadedFileUrl);

        }else{
            return new ResponseEntity<>("Something went wrong",HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return new ResponseEntity<>(createdBooking, HttpStatus.CREATED);
    }


    private MultipartFile convertToMultipartFile(String filePath) throws IOException {
        File file = new File(filePath);
        byte[] fileContent = Files.readAllBytes(Paths.get(filePath));
        return new MultipartFile() {
            @Override
            public String getName() {
                return file.getName();
            }

            @Override
            public String getOriginalFilename() {
                return file.getName();
            }

            @Override
            public String getContentType() {
                // You may need to set the content type according to your file type
                return "application/octet-stream";
            }

            @Override
            public boolean isEmpty() {
                return fileContent == null || fileContent.length == 0;
            }

            @Override
            public long getSize() {
                return file.length();
            }

            @Override
            public byte[] getBytes() throws IOException {
                return fileContent;
            }

            @Override
            public InputStream getInputStream() throws IOException {
                return Files.newInputStream(Paths.get(filePath));
            }

            @Override
            public void transferTo(File dest) throws IOException, IllegalStateException {
                Files.copy(Paths.get(filePath), dest.toPath());
            }
        };
    }
}