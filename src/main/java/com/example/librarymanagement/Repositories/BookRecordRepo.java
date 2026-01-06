package com.example.librarymanagement.Repositories;

import com.example.librarymanagement.Model.BookRecord;
import com.example.librarymanagement.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookRecordRepo extends JpaRepository<BookRecord, Long> {
    List<BookRecord> findByUserAndReturnTimeIsNull(User user);

    List<BookRecord> findByReturnTimeIsNull();
}
