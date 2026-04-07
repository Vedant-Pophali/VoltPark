package com.voltpark.inventory.entity;

import com.voltpark.common.model.BaseEntity;
import com.voltpark.identity.entity.VehicleClass;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.util.UUID;

@Entity
@Table(name = "parking_slots")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLDelete(sql = "UPDATE parking_slots SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
public class ParkingSlot extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "slot_label", nullable = false, unique = true)
    private String slotLabel;

    @Enumerated(EnumType.STRING)
    @Column(name = "allowed_class", nullable = false)
    private VehicleClass allowedClass;

    @Column(name = "is_ev_ready", nullable = false)
    private boolean isEvReady;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SlotStatus status;
}
