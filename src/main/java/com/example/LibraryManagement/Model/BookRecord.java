package com.example.LibraryManagement.Model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime borrowTime;

    private LocalDateTime expiryTime;

    private LocalDateTime returnTime;

    @ManyToOne
    private User user;

    @ManyToOne
    private Book book;
}
