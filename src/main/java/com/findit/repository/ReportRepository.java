package com.findit.repository;
import com.findit.model.Report;
import org.springframework.data.mongodb.repository.MongoRepository;
public interface ReportRepository extends MongoRepository<Report, Long> {}
