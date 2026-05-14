# Acceptance Checklist

## 1. Assignment Publishing (Teacher)
- [ ] Can create assignment with Title, Rich Text Description, Subject, Deadline.
- [ ] Can upload attachments (PDF/ZIP/Images) > 5MB.
- [ ] System sends email notification to enrolled students upon publishing.
- [ ] Cannot publish without required fields.

## 2. Assignment Submission (Student)
- [ ] Student sees "Unsubmitted" status initially.
- [ ] Student can enter text and upload files.
- [ ] Student can re-submit before deadline (version count increases).
- [ ] Submission is blocked after deadline (Button disabled, API rejects).
- [ ] Status updates to "Submitted" immediately.

## 3. Grading & Review
- [ ] Teacher sees list of all students for the course.
- [ ] Teacher can filter by "Submitted" / "Unsubmitted".
- [ ] Teacher can download student attachments via secure link.
- [ ] Admin has full access to all assignments.

## 4. Security & Permissions
- [ ] Student cannot view assignments of courses they are not enrolled in.
- [ ] Student cannot see other students' submissions.
- [ ] Direct file URL access fails without valid signature/token.
- [ ] Deleted assignments are soft-deleted in DB.

## 5. Performance & UX
- [ ] Assignment list loads in < 500ms.
- [ ] File upload shows progress bar.
- [ ] File upload resumes after network interruption (simulated).
- [ ] 100 concurrent submissions do not crash the server.

## 6. Code Quality
- [ ] Unit tests pass with > 80% coverage.
- [ ] API Documentation (Swagger) is generated and accessible.
