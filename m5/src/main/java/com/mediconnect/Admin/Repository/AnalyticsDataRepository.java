//package com.mediconnect.Admin.Repository;
//
//import jakarta.persistence.criteria.Join;
//import jakarta.persistence.criteria.Predicate;
//import org.springframework.data.jpa.domain.Specification;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
//import org.springframework.stereotype.Repository;
//
//import java.time.LocalDate;
//import java.util.ArrayList;
//import java.util.List;
//
//@Repository
//public interface AnalyticsDataRepository extends JpaRepository<Appointment, Long>, JpaSpecificationExecutor<Appointment> {
//
//    /**
//     * Builds a dynamic SQL query based on the user's selected filters.
//     */
//    static Specification<Appointment> getAnalyticsSpec(String period, String patientType, String department) {
//        return (root, query, cb) -> {
//            List<Predicate> predicates = new ArrayList<>();
//            LocalDate now = LocalDate.now();
//
//            // 1. DATE RANGE FILTER
//            LocalDate startDate;
//            // Default to 12 months if null
//            String selectedPeriod = (period != null) ? period : "12m";
//
//            switch (selectedPeriod) {
//                case "1m" -> startDate = now.minusMonths(1);
//                case "3m" -> startDate = now.minusMonths(3);
//                case "6m" -> startDate = now.minusMonths(6);
//                default -> startDate = now.minusMonths(12);
//            }
//            predicates.add(cb.between(root.get("appointmentDate"), startDate, now));
//
//            // 2. DEPARTMENT FILTER (Joins with Doctor entity)
//            if (department != null && !department.equalsIgnoreCase("all")) {
//                Join<Appointment, Doctor> doctorJoin = root.join("doctor");
//                predicates.add(cb.equal(doctorJoin.get("specialization"), department));
//            }
//
//            // 3. PATIENT TYPE FILTER (Example: Checking Visit Nature)
//            if (patientType != null && !patientType.equalsIgnoreCase("all")) {
//
//                // A. Create a Subquery to find Patient IDs in EhrRecord
//                var subquery = query.subquery(Long.class);
//                var ehrRoot = subquery.from(EhrRecord.class);
//
//                // Select the Patient ID from the EhrRecord
//                subquery.select(ehrRoot.get("patient").get("id"));
//
//                // B. Check the Status
//                // Use the Enum 'PatientStatus' if available, otherwise string
//                if (patientType.equalsIgnoreCase("in")) {
//                    // Find patients with 'INPATIENT' status
//                    subquery.where(cb.equal(ehrRoot.get("patientStatus"), PatientStatus.INPATIENT));
//                } else if (patientType.equalsIgnoreCase("out")) {
//                    // Find patients with 'DISCHARGED' (or OUTPATIENT) status
//                    subquery.where(cb.equal(ehrRoot.get("patientStatus"), PatientStatus.DISCHARGED));
//                }
//
//                // C. Apply the filter to the Main Query
//                // "Select Appointments where the Patient ID is in the list of IDs found above"
//                predicates.add(root.get("patient").get("id").in(subquery));
//            }
//
//            return cb.and(predicates.toArray(new Predicate[0]));
//        };
//    }
//}
