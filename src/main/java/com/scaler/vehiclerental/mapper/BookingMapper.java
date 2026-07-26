package com.scaler.vehiclerental.mapper;

import com.scaler.vehiclerental.dto.BookingResponseDTO;
import com.scaler.vehiclerental.entity.Booking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BookingMapper {

    @Mapping(source = "customer.id", target = "customerId")
    @Mapping(source = "vehicle.id", target = "vehicleId")
    BookingResponseDTO toResponseDTO(Booking booking);
}
