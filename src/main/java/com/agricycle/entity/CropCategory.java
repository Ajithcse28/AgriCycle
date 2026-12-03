package com.agricycle.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "crop_categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CropCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;
}
