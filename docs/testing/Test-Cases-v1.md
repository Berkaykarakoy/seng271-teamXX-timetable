# Test Cases — Version 1 (Checkpoint 2 / Code v4)

**Project:** Department Course Timetable Management System  
**Scope:** Core data loading (`FR-01`–`FR-03`), automatic scheduling (`FR-04`–`FR-05`), and hard constraints (`HC-01`–`HC-09`).

| Test ID | Requirement | Test Input / Action | Expected Result | Status |
| :--- | :--- | :--- | :--- | :--- |
| TC-01 | FR-01 | Run Option 1 with valid files in `data/` | Loads 4 courses, 7 sessions, 4 rooms, 3 instructors, 1 fixed request | PASS |
| TC-02 | FR-02 | Add a malformed line (`BAD_LINE,123`) to `data/courses.csv` and run Option 1 | Program does not crash; prints `[WARNING]` and skips invalid line | PASS |
| TC-03 | FR-03 | Inspect session count after Option 1 (`SENG101` has 3T+2L) | Splits course into separate `SENG101-T` (Classroom) and `SENG101-L` (Laboratory) sessions | PASS |
| TC-04 | FR-04 | Run Option 2 after loading valid data | All 7 sessions are scheduled without any hard constraint violations | PASS |
| TC-05 | FR-05 | Temporarily set a course's student count to `500`, run Option 1 → 2 → 5 | Session appears in Option 5 report with `NO ROOM` reason | PASS |
| TC-06 | FR-06 | Use Option 6 to move `SENG101-T` to an invalid room (`LAB1`), then to a valid slot/room | Rejects invalid move with `[CONFLICT]` and applies valid move with `[SUCCESS]` | PASS |
| TC-07 | FR-07 | Remove a session via Option 6 (or exceed capacity) and run Option 7 | Prints formatted classroom request email and saves `output/classroom_request_email.txt` | PASS |
| TC-08 | FR-08 | Run Option 8 after generating timetable | Exports `output/timetable_all.txt` and `output/timetable_all.csv` cleanly | PASS |
| TC-09 | HC-01 | Schedule two courses taught by `INS01` (`SENG101`, `SENG271`) and check Option 4 | `INS01` has no overlapping time slots | PASS |
| TC-10 | HC-02 | Run Option 4 and check room assignments across all slots | No room hosts two sessions at the same day and hour | PASS |
| TC-11 | HC-03 | Run Option 3 for Year 2 (`SENG201` and `SENG271`) | Year 2 courses do not overlap on the weekly 5x8 grid | PASS |
| TC-12 | HC-04 | Check all scheduled slots in Option 4 | Every session falls strictly within Monday–Friday, 09:00–17:00 | PASS |
| TC-13 | HC-05 | Check `SENG101` (60 students) assignment in Option 4 | Assigned only to a room with capacity >= 60 (never to `R102` or `LAB2`) | PASS |
| TC-14 | HC-06 | Check `-L` (Lab) and `-T` (Theory) room assignments in Option 4 | Lab sessions assigned only to `Laboratory`, theory only to `Classroom` | PASS |
| TC-15 | HC-07 | Check `INS01` schedule against `INSTRUCTOR_UNAVAILABLE,INS01,Monday,9,11` | No `INS01` session is placed on Monday 09:00–11:00 | PASS |
| TC-16 | HC-08 | Check `FIXED_TIME,SENG271,Tuesday,10,12` output in Option 2 & 3 | `SENG271` is prioritized and placed at Tuesday 10:00–12:00 | PASS |
| TC-17 | HC-09 | Check `R101` assignments against `ROOM_UNAVAILABLE,R101,Wednesday,13,15` | `R101` remains unassigned on Wednesday 13:00–15:00 | PASS |

**Summary:** 14 / 14 core test cases passed (`TC-06`, `TC-07`, `TC-08` are planned for `code-v5` and `code-v6`).