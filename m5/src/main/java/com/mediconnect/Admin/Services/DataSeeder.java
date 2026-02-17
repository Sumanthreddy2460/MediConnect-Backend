//package com.mediconnect.Admin.Services;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Random;
//
//@Component
//public class DataSeeder implements CommandLineRunner {
//
//    @Autowired private PatientRepository patientRepository;
//    @Autowired private AppointmentRepository appointmentRepository;
//    @Autowired private DoctorRepository doctorRepository;
//    @Autowired private EhrRecordRepository ehrRepository;
//    @Autowired private UserRepository userRepository;
//
//    @Override
//    public void run(String... args) throws Exception {
//
//        if (appointmentRepository.count() > 10) {
//            System.out.println("✅ Data exists. Skipping Seeder.");
//            return;
//        }
//
//        System.out.println("🚀 Initializing Dashboard Seeder...");
//        Random random = new Random();
//
//        // ======================================================
//        // GROUP A: JANE DOE (Single User + Dependents)
//        // ======================================================
//        String janeEmail = "jane.doe@mediconnect.com";
//        Users janeUser = userRepository.findByEmail(janeEmail).orElse(null);
//
//        // 1. Create User (AUTH ONLY)
//        if (janeUser == null) {
//            janeUser = new Users();
//            janeUser.setEmail(janeEmail);
//            janeUser.setPassword("password123");
//            janeUser.setRole(Role.PATIENT);
//            janeUser = userRepository.save(janeUser);
//        }
//
//        // 2. Create Primary Patient Profile
//        // We create a final copy to use inside the lambda below if needed,
//        // though strictly strictly finding by User object doesn't require ID if JPA handles it.
//        // But for safety with ID filtering:
//        Users finalJaneUser = janeUser;
//
//        if (patientRepository.findByUserAndIsPrimaryTrue(finalJaneUser).isEmpty()) {
//            Patient p = new Patient();
//            p.setFullName("Jane Doe");
//            p.setGender(Gender.FEMALE);
//            p.setDob(LocalDate.of(1990, 5, 20));
//            p.setPhone("9876543210");
//            p.setInsurancePolicy("JANE-SELF-001");
//            p.setUser(finalJaneUser);
//            p.setPrimary(true);
//            patientRepository.save(p);
//        }
//
//        // 3. Add Dependents (Father)
//        // --- FIX: Use finalJaneUser in the filter lambda ---
//        List<Patient> janeGroup = patientRepository.findAll().stream()
//                .filter(p -> p.getUser().getId().equals(finalJaneUser.getId())).toList();
//
//        if (janeGroup.size() < 2) {
//            Patient dad = new Patient();
//            dad.setFullName("Jane's Father");
//            dad.setGender(Gender.MALE);
//            dad.setDob(LocalDate.of(1960, 1, 1));
//            dad.setPhone("1111111111");
//            dad.setInsurancePolicy("JANE-DAD-001");
//            dad.setUser(finalJaneUser);
//            dad.setPrimary(false);
//            patientRepository.save(dad);
//
//            // Refresh list
//            janeGroup = patientRepository.findAll().stream()
//                    .filter(p -> p.getUser().getId().equals(finalJaneUser.getId())).toList();
//        }
//
//        // ======================================================
//        // GROUP B: DUMMY FAMILY (Multi-Patient User)
//        // ======================================================
//        String familyEmail = "dummy.family@mediconnect.com";
//        Users familyUser = userRepository.findByEmail(familyEmail).orElse(null);
//
//        // 1. Create User
//        if (familyUser == null) {
//            familyUser = new Users();
//            familyUser.setEmail(familyEmail);
//            familyUser.setPassword("password123");
//            familyUser.setRole(Role.PATIENT);
//            familyUser = userRepository.save(familyUser);
//        }
//
//        // --- FIX: Create Final Copy for Lambda ---
//        Users finalFamilyUser = familyUser;
//
//        // 2. Create Patient Profiles
//        List<Patient> familyGroup = patientRepository.findAll().stream()
//                .filter(p -> p.getUser().getId().equals(finalFamilyUser.getId())).toList();
//
//        if (familyGroup.isEmpty()) {
//            // Dad (Primary)
//            Patient dad = new Patient();
//            dad.setFullName("John Family (Dad)");
//            dad.setGender(Gender.MALE);
//            dad.setDob(LocalDate.of(1980, 1, 1));
//            dad.setPhone("1234567890");
//            dad.setInsurancePolicy("FAM-DAD-001");
//            dad.setUser(finalFamilyUser);
//            dad.setPrimary(true);
//            patientRepository.save(dad);
//
//            // Mom (Dependent)
//            Patient mom = new Patient();
//            mom.setFullName("Jane Family (Mom)");
//            mom.setGender(Gender.FEMALE);
//            mom.setDob(LocalDate.of(1982, 1, 1));
//            mom.setPhone("1234567890");
//            mom.setInsurancePolicy("FAM-MOM-001");
//            mom.setUser(finalFamilyUser);
//            mom.setPrimary(false);
//            patientRepository.save(mom);
//
//            // Kid (Dependent)
//            Patient kid = new Patient();
//            kid.setFullName("Timmy Family (Kid)");
//            kid.setGender(Gender.MALE);
//            kid.setDob(LocalDate.of(2015, 1, 1));
//            kid.setPhone("1234567890");
//            kid.setInsurancePolicy("FAM-KID-001");
//            kid.setUser(finalFamilyUser);
//            kid.setPrimary(false);
//            patientRepository.save(kid);
//
//            // Refresh List
//            familyGroup = patientRepository.findAll().stream()
//                    .filter(p -> p.getUser().getId().equals(finalFamilyUser.getId())).toList();
//        }
//
//
//        // ======================================================
//        // STEP 3: ENSURE DOCTORS EXIST
//        // ======================================================
//        if (doctorRepository.count() < 3) {
//            Doctor d = new Doctor(); d.setFullName("Dr. House"); d.setSpecialization("General");
//            doctorRepository.save(d);
//        }
//        List<Doctor> doctors = doctorRepository.findAll();
//
//
//        // ======================================================
//        // STEP 4: GENERATE 60 APPOINTMENTS
//        // ======================================================
//        System.out.println("... Generating 60 Appointments");
//
//        for (int i = 0; i < 60; i++) {
//
//            Users bookingUser;
//            Patient patientForAppointment;
//
//            if (random.nextBoolean() && !janeGroup.isEmpty()) {
//                bookingUser = finalJaneUser; // Use the final variable here too (good practice)
//                patientForAppointment = janeGroup.get(random.nextInt(janeGroup.size()));
//            } else if (!familyGroup.isEmpty()) {
//                bookingUser = finalFamilyUser;
//                patientForAppointment = familyGroup.get(random.nextInt(familyGroup.size()));
//            } else {
//                continue;
//            }
//
//            Doctor doctor = doctors.get(random.nextInt(doctors.size()));
//            int daysAgo = random.nextInt(365);
//            LocalDateTime apptTime = LocalDateTime.now().minusDays(daysAgo);
//
//            // --- Appointment ---
//            Appointment appt = new Appointment();
//            appt.setPatient(patientForAppointment);
//            appt.setDoctor(doctor);
//            appt.setBookedBy(bookingUser);
//
//            appt.setAppointmentDate(apptTime.toLocalDate());
//            appt.setCreatedAt(apptTime);
//            appt.setTimeSlot("10:00 AM");
//            appt.setStatus(AppointmentStatus.COMPLETED);
//
//            appt.setMode(random.nextInt(100) < 60 ? AppointmentMode.IN_PERSON : AppointmentMode.VIRTUAL);
//            appt.setVisitNature(random.nextInt(100) < 20 ? VisitNature.FOLLOW_UP : VisitNature.INITIAL);
//
//            appointmentRepository.save(appt);
//
//            // --- EHR ---
//            EhrRecord record = new EhrRecord();
//            record.setPatient(patientForAppointment);
//            record.setDoctor(doctor);
//            record.setCreatedAt(apptTime);
//            record.setEhrRecordType(EhrRecordType.DIAGNOSIS);
//            record.setDescription("{\"diagnosisName\": \"Clinical Diagnosis " + i + "\"}");
//
//            record.setOutcome(random.nextInt(100) < 80 ? TreatmentOutcome.RECOVERED : TreatmentOutcome.ON_TREATMENT);
//            record.setPatientStatus(random.nextInt(100) < 30 ? PatientStatus.INPATIENT : PatientStatus.DISCHARGED);
//
//            ehrRepository.save(record);
//        }
//
//        System.out.println("✅ Success! Seeder finished.");
//    }
//}