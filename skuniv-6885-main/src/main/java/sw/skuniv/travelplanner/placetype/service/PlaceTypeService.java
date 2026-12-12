package sw.skuniv.travelplanner.placetype.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import sw.skuniv.travelplanner.placetype.dto.PlaceTypeRequest;
import sw.skuniv.travelplanner.placetype.dto.PlaceTypeResponse;
import sw.skuniv.travelplanner.placetype.entity.PlaceType;
import sw.skuniv.travelplanner.placetype.repository.PlaceTypeRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlaceTypeService {
    private final PlaceTypeRepository placeTypeRepository;

    @Transactional
    public PlaceTypeResponse createPlaceType(PlaceTypeRequest request) {
        validateRequest(request);
        if (placeTypeRepository.existsById(request.getTypeCode())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Place type already exists");
        }
        String normalizedName = request.getTypeName().trim();
        placeTypeRepository.findByTypeName(normalizedName)
                .ifPresent(existing -> { throw new ResponseStatusException(HttpStatus.CONFLICT, "Place type name already exists"); });
        PlaceType placeType = PlaceType.builder()
                .typeCode(request.getTypeCode())
                .typeName(normalizedName)
                .build();
        PlaceType saved = placeTypeRepository.save(placeType);
        return toResponse(saved);
    }

    public PlaceTypeResponse getPlaceType(Integer typeCode) {
        PlaceType placeType = placeTypeRepository.findById(typeCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Place type not found"));
        return toResponse(placeType);
    }

    public List<PlaceTypeResponse> getPlaceTypes() {
        return placeTypeRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public PlaceTypeResponse updatePlaceType(Integer typeCode, PlaceTypeRequest request) {
        validateName(request);
        PlaceType placeType = placeTypeRepository.findById(typeCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Place type not found"));
        String normalizedName = request.getTypeName().trim();
        placeTypeRepository.findByTypeName(normalizedName)
                .filter(found -> !found.getTypeCode().equals(typeCode))
                .ifPresent(found -> { throw new ResponseStatusException(HttpStatus.CONFLICT, "Place type name already exists"); });
        placeType.update(normalizedName);
        return toResponse(placeType);
    }

    @Transactional
    public void deletePlaceType(Integer typeCode) {
        if (!placeTypeRepository.existsById(typeCode)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Place type not found");
        }
        placeTypeRepository.deleteById(typeCode);
    }

    private void validateRequest(PlaceTypeRequest request) {
        if (request.getTypeCode() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Type code is required");
        }
        if (request.getTypeCode() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Type code must be positive");
        }
        if (!StringUtils.hasText(request.getTypeName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Type name is required");
        }
    }

    private void validateName(PlaceTypeRequest request) {
        if (!StringUtils.hasText(request.getTypeName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Type name is required");
        }
    }

    private PlaceTypeResponse toResponse(PlaceType placeType) {
        return PlaceTypeResponse.builder()
                .typeCode(placeType.getTypeCode())
                .typeName(placeType.getTypeName())
                .build();
    }
}