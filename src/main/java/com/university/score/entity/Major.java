package com.university.score.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "major")
public class Major {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "major_name", nullable = false, unique = true, length = 100)
    private String majorName;

    @Column(name = "major_code", length = 20)
    private String majorCode;
}