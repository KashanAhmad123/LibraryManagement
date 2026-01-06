package com.example.LibraryManagement.Repositories;

import com.example.LibraryManagement.Model.BookRecord;
import com.example.LibraryManagement.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookRecordRepo extends JpaRepository<BookRecord, Long> {
    List<BookRecord> findByUserAndReturnTimeIsNull(User user);

    List<BookRecord> findByReturnTimeIsNull();
}
