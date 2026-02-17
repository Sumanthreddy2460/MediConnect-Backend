package com.mediconnect.Admin.Repository;

import com.mediconnect.Admin.Models.ReportSchema;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReportRepository extends JpaRepository<ReportSchema, String> {

}