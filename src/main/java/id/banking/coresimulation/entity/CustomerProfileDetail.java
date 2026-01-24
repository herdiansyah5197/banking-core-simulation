package id.banking.coresimulation.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "customer_profile_detail")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerProfileDetail {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "id")
        private Long id;

        @Column(name = "full_name", length = 100, nullable = false)
        private String name;

        @Column(name = "phone_number", length = 20, nullable = false, unique = true)
        private String phoneNumber;

        @Column(name = "address")
        private String address;

        @Column(name = "is_deleted")
        private Boolean isDeleted;

        @Column(name = "cif")
        private String cif;

        @Column(name = "customer_status")
        private String customerStatus;
}
