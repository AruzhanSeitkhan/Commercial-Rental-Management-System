package com.diploma.diploma_backend.property;

import com.diploma.diploma_backend.common.exception.ApiException;
import com.diploma.diploma_backend.property.dto.PropertyRequest;
import com.diploma.diploma_backend.property.dto.PropertyResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PropertyService {

    private final PropertyRepository propertyRepository;

    @Transactional(readOnly = true)
    public List<PropertyResponse> search(String search, String location, PropertyType propertyType) {
        String normalizedSearch = normalize(search);
        String normalizedLocation = normalize(location);
        return propertyRepository.search(normalizedSearch, normalizedLocation, propertyType)
                .stream()
                .map(PropertyResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public PropertyResponse findById(Long id) {
        return PropertyResponse.from(getProperty(id));
    }

    @Transactional
    public PropertyResponse create(PropertyRequest req) {
        Property property = Property.builder()
                .name(req.name().trim())
                .address(req.address().trim())
                .location(req.location().trim())
                .propertyType(req.propertyType())
                .build();
        return PropertyResponse.from(propertyRepository.save(property));
    }

    @Transactional
    public PropertyResponse update(Long id, PropertyRequest req) {
        Property property = getProperty(id);
        property.setName(req.name().trim());
        property.setAddress(req.address().trim());
        property.setLocation(req.location().trim());
        property.setPropertyType(req.propertyType());
        return PropertyResponse.from(propertyRepository.save(property));
    }

    private Property getProperty(Long id) {
        return propertyRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Property not found"));
    }

    private String normalize(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
