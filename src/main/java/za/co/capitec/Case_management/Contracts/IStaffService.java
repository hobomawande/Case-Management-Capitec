package za.co.capitec.Case_management.Contracts;

import za.co.capitec.Case_management.dto.request.RegisterStaffRequest;
import za.co.capitec.Case_management.dto.response.StaffResponse;
import za.co.capitec.Case_management.Staff.StaffRole;
import za.co.capitec.Case_management.Staff.StaffUser;

import java.util.List;
import java.util.UUID;

public interface IStaffService {
    StaffResponse createStaff(RegisterStaffRequest request);
    List<StaffResponse> getAllStaff();
    StaffResponse getStaffById(UUID id);
    StaffResponse updateStaffRole(UUID id, StaffRole role);
    StaffResponse updateStaffStatus( UUID id, boolean enabled);
    StaffResponse toResponse(StaffUser staff);
}
