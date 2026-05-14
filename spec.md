# Assignment Management Module Specification

## 1. Overview
This module introduces a comprehensive Assignment Management System to the Campus Information Platform. It enables teachers to publish assignments with rich content and attachments, students to submit work (files/text) before deadlines, and provides grading/review capabilities. It also includes notification systems (Email/System) and advanced file handling (OSS-like storage, chunked uploads).

## 2. Domain Model & Database Schema

### 2.1 New Entities

#### 2.1.1 Course (New)
To support "enrolled students" notifications, we must formalize the concept of a Course.
*   `id`: Long (PK)
*   `name`: String (Course Name)
*   `code`: String (Unique Course Code)
*   `teacherId`: Long (FK to User)
*   `description`: Text

#### 2.1.2 CourseEnrollment (New)
*   `id`: Long (PK)
*   `courseId`: Long (FK)
*   `studentId`: Long (FK)
*   `enrolledAt`: DateTime

#### 2.1.3 Assignment
*   `id`: Long (PK)
*   `title`: String (Required)
*   `description`: LongText (Rich Text)
*   `courseId`: Long (FK)
*   `deadline`: DateTime (Precise to minute)
*   `status`: Enum (PUBLISHED, DRAFT, ARCHIVED)
*   `createdBy`: Long (Teacher ID)
*   `createdAt`: DateTime
*   `updatedAt`: DateTime
*   `deleted`: Boolean (Soft delete)

#### 2.1.4 AssignmentSubmission
*   `id`: Long (PK)
*   `assignmentId`: Long (FK)
*   `studentId`: Long (FK)
*   `content`: LongText (Rich text answer)
*   `submittedAt`: DateTime
*   `status`: Enum (SUBMITTED, GRADED, LATE)
*   `version`: Integer (For history tracking)
*   `deleted`: Boolean

#### 2.1.5 AssignmentFile (Attachments)
*   `id`: Long (PK)
*   `entityId`: Long (AssignmentID or SubmissionID)
*   `entityType`: Enum (ASSIGNMENT, SUBMISSION)
*   `fileName`: String
*   `fileUrl`: String (Stored path/key)
*   `fileSize`: Long
*   `fileType`: String
*   `uploadTime`: DateTime

### 2.2 Security & Permissions
*   **RBAC**:
    *   `TEACHER/ADMIN`: Can create/edit/delete Assignments. Can view all Submissions.
    *   `STUDENT`: Can view Assignments for enrolled courses. Can create/edit own Submissions.
*   **Data Scope**:
    *   Students can only see assignments for courses they are enrolled in.
*   **File Security**:
    *   Files stored in a non-public directory (simulated Private OSS).
    *   Access via `/api/files/secure/{id}?token=...` (Temporary signed URL).

## 3. Architecture Changes

### 3.1 Backend (Spring Boot)
*   **Modules**:
    *   `CourseService`: Manage courses and enrollments.
    *   `AssignmentService`: Core logic for publishing and lifecycle.
    *   `SubmissionService`: Handle student submissions, versioning, and locking.
    *   `FileStorageService`: Interface for file operations. Implementation will simulate "Private OSS" using local storage with access token validation.
    *   `NotificationService`: Enhanced to support Email (via `JavaMailSender`) and scheduled reminders.
*   **Scheduled Tasks**:
    *   Job to check upcoming deadlines (24h/1h) and send alerts.
    *   Job to notify teachers of "Deadline Reached".

### 3.2 Frontend (Vue.js)
*   **Views**:
    *   `AssignmentList`: Filterable list (Subject, Status).
    *   `AssignmentEditor`: For Teachers (Rich text + File upload).
    *   `AssignmentDetail`: For Students (View + Submit interface).
    *   `SubmissionReview`: For Teachers (List of students + Grading/Preview).
*   **Components**:
    *   `ChunkedUploader`: Custom component for large file uploads with progress and resume capability.
    *   `RichTextEditor`: Integration (e.g., Quill or WangEditor).

## 4. API Design (Key Endpoints)

*   `POST /api/assignments`: Create assignment (Teacher).
*   `GET /api/assignments`: List assignments (Role-based filter).
*   `GET /api/assignments/{id}`: Get details.
*   `POST /api/assignments/{id}/submit`: Submit work (Student).
*   `GET /api/assignments/{id}/submissions`: List all submissions (Teacher).
*   `POST /api/files/init-upload`: Start chunked upload.
*   `POST /api/files/upload-chunk`: Upload a part.
*   `POST /api/files/finish-upload`: Merge chunks.
*   `GET /api/files/download/{id}`: Secure download.

## 5. Performance & Reliability
*   **Load Testing**: Verify 100 concurrent submissions.
*   **Resiliency**: File upload resume support.
*   **Logging**: Detailed operation logs for all assignment actions.

