# Implementation Tasks

## Phase 1: Foundation & Database
- [ ] **DB Migration**: Create tables for `course`, `course_enrollment`, `assignment`, `assignment_submission`, `assignment_file`.
- [ ] **Entity Creation**: Create JPA Entities for the new tables.
- [ ] **Repository Layer**: Create Repositories with necessary query methods.

## Phase 2: Core Backend Services
- [ ] **File Service**: Implement `FileStorageService` with "Mock OSS" (Local storage + Signed URL generation) and Chunked Upload logic.
- [ ] **Course Service**: Implement basic CRUD for Courses and Enrollment logic (to allow testing assignment distribution).
- [ ] **Assignment Service**: Implement creation, editing, and publishing logic.
- [ ] **Submission Service**: Implement submission logic, version control, and deadline locking.
- [ ] **Notification Service**: Add Email integration (`spring-boot-starter-mail`) and Scheduled Tasks (24h/1h reminders).

## Phase 3: API Layer
- [ ] **Assignment Controller**: Endpoints for CRUD and list views.
- [ ] **Submission Controller**: Endpoints for submitting and grading.
- [ ] **File Controller**: Endpoints for chunked upload and secure download.
- [ ] **Security Config**: Update Security filter chain to protect new endpoints.

## Phase 4: Frontend Implementation
- [ ] **Course Mgmt (Minimal)**: Simple UI to create courses and enroll students (for setup).
- [ ] **Assignment List View**: Student/Teacher specific views with filters.
- [ ] **Assignment Editor**: Teacher form with Rich Text and Attachment support.
- [ ] **Submission Interface**: Student form with File Upload (Chunked) and Text area.
- [ ] **Grading View**: Teacher dashboard to view submissions.

## Phase 5: Testing & Optimization
- [ ] **Unit Tests**: Cover Services (Assignment, Submission, File).
- [ ] **Integration Tests**: Verify permission logic.
- [ ] **Load Test**: Simulate 100 concurrent submissions.
