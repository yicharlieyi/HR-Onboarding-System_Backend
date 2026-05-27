package bf.backend.employee_service.dto.response;

public record HouseInfo(
        Long id,
        String address,
        Integer maxOccupant,
        Long landlordId,
        String landlordName,
        String landlordEmail,
        String landlordPhone
) {}
