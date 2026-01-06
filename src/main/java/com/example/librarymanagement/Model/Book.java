package com.example.librarymanagement.Model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String author;
    @Builder.Default
    private boolean available = true;
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ExpiryType expiryType = ExpiryType.NONE;
    @Builder.Default
    private int borrowDurationHours = 0;
}