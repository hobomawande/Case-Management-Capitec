package za.co.capitec.Case_management.Contracts;

import za.co.capitec.Case_management.Staff.StaffUser;

public interface IJwtService {
    String generateToken(StaffUser staff);
}
