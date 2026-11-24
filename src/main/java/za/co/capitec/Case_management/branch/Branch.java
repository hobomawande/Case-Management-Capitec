package za.co.capitec.Case_management.branch;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;
import java.util.UUID;

@Entity
@Table(name = "branches")
@Getter
@Setter
@NoArgsConstructor
public class Branch {

    @Id
    @UuidGenerator
    private UUID id;

    @Column(nullable = false, length = 150)
    private String branchName;

    @Column(nullable = false)
    private String address;

    @Column(nullable = false, length = 30)
    private String branchCode;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 20)
    private String province;

    @Column(nullable = false, length = 20)
    private String postalCode;

    @Column(nullable = false)
    private boolean isActive = true;

}