package com.scaler.vehiclerental.mapper;

import com.scaler.vehiclerental.dto.VehicleRequestDTO;
import com.scaler.vehiclerental.dto.VehicleResponseDTO;
import com.scaler.vehiclerental.entity.Vehicle;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface VehicleMapper {

    VehicleMapper INSTANCE = Mappers.getMapper(VehicleMapper.class);

    VehicleResponseDTO toResponseDTO(Vehicle vehicle);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    Vehicle toEntity(VehicleRequestDTO vehicleRequestDTO);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    void updateEntityFromDTO(VehicleRequestDTO dto, @MappingTarget Vehicle entity);
}
