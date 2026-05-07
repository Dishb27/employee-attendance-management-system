# Employee Attendance Management System
**Registration: OR24112085**

A full-featured Spring Boot REST API for managing employee attendance, leave, overtime, and HR reports.

---

## Tech Stack
| Layer | Technology |
|---|---|
| Backend | Spring Boot 3.2, Spring Security, Spring Data JPA |
| Auth | JWT (JJWT 0.11.5) |
| Database | MySQL 8.0 |
| Reports | Apache POI (Excel), OpenCSV |
| QR Code | Google ZXing |
| Build | Maven |
| Java | 17+ |

---

## Project Structure

```
attendance-system/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/attendance/
    │   │   ├── AttendanceSystemApplication.java   ← Entry point
    │   │   ├── config/
    │   │   │   ├── SecurityConfig.java            ← CORS, JWT filter chain
    │   │   │   └── DataInitializer.java           ← Seeds admin + defaults
    │   │   ├── controller/
    │   │   │   ├── AuthController.java            ← /api/auth/**
    │   │   │   ├── AttendanceController.java      ← /api/attendance/**
    │   │   │   ├── LeaveController.java           ← /api/leaves/**
    │   │   │   ├── OvertimeController.java        ← /api/overtime/**
    │   │   │   ├── EmployeeController.java        ← /api/employees/**
    │   │   │   ├── AdminController.java           ← /api/admin/**
    │   │   │   ├── DashboardController.java       ← /api/dashboard/**
    │   │   │   └── ReportController.java          ← /api/reports/**
    │   │   ├── dto/
    │   │   │   ├── ApiResponse.java               ← Generic wrapper
    │   │   │   ├── AuthDto.java
    │   │   │   ├── AttendanceDto.java
    │   │   │   ├── EmployeeDto.java
    │   │   │   ├── LeaveDto.java
    │   │   │   ├── OvertimeDto.java
    │   │   │   └── DashboardDto.java
    │   │   ├── entity/
    │   │   │   ├── User.java
    │   │   │   ├── Employee.java
    │   │   │   ├── Department.java
    │   │   │   ├── Shift.java
    │   │   │   ├── Attendance.java
    │   │   │   ├── Leave.java
    │   │   │   ├── LeaveType.java
    │   │   │   ├── Overtime.java
    │   │   │   └── Holiday.java
    │   │   ├── enums/
    │   │   │   ├── Role.java
    │   │   │   ├── AttendanceStatus.java
    │   │   │   ├── LeaveStatus.java
    │   │   │   ├── OvertimeStatus.java
    │   │   │   └── UserStatus.java
    │   │   ├── exception/
    │   │   │   ├── AppException.java
    │   │   │   └── GlobalExceptionHandler.java
    │   │   ├── repository/
    │   │   │   ├── UserRepository.java
    │   │   │   ├── EmployeeRepository.java
    │   │   │   ├── AttendanceRepository.java
    │   │   │   ├── LeaveRepository.java
    │   │   │   ├── LeaveTypeRepository.java
    │   │   │   ├── OvertimeRepository.java
    │   │   │   ├── ShiftRepository.java
    │   │   │   ├── DepartmentRepository.java
    │   │   │   └── HolidayRepository.java
    │   │   ├── security/
    │   │   │   ├── JwtUtils.java
    │   │   │   ├── JwtAuthenticationFilter.java
    │   │   │   └── UserDetailsServiceImpl.java
    │   │   ├── service/
    │   │   │   ├── AuthService.java
    │   │   │   ├── AttendanceService.java
    │   │   │   ├── EmployeeService.java
    │   │   │   ├── LeaveService.java
    │   │   │   ├── OvertimeService.java
    │   │   │   ├── EmailService.java
    │   │   │   └── impl/
    │   │   │       ├── AuthServiceImpl.java
    │   │   │       ├── AttendanceServiceImpl.java
    │   │   │       ├── EmployeeServiceImpl.java
    │   │   │       ├── LeaveServiceImpl.java
    │   │   │       ├── OvertimeServiceImpl.java
    │   │   │       ├── DashboardService.java
    │   │   │       └── ReportService.java
    │   │   └── util/
    │   │       ├── AttendanceScheduler.java       ← Auto-absent cron job
    │   │       └── QRCodeUtil.java
    │   └── resources/
    │       ├── application.properties
    │       └── schema.sql                         ← Reference SQL schema
    └── test/
        ├── java/com/attendance/
        │   └── AttendanceSystemApplicationTests.java
        └── resources/
            └── application-test.properties        ← H2 in-memory for tests
```

---

## Quick Start

### 1. Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.0

### 2. Configure Database
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/attendance_db?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

### 3. Build & Run
```bash
mvn clean install -DskipTests
mvn spring-boot:run
```

The app starts at `http://localhost:8080`.
On first run it auto-creates:
- 4 departments (Engineering, HR, Finance, Operations)
- 4 shifts (Morning, Evening, Night, Flexible)
- 4 leave types (Annual, Casual, Sick, Emergency)
- Default admin user → `admin / Admin@123`

---

## API Reference

### Authentication
| Method | URL | Description | Auth |
|--------|-----|-------------|------|
| POST | `/api/auth/login` | Login, get JWT | Public |
| POST | `/api/auth/register` | Register new user | Public |
| GET | `/api/auth/verify-email?token=` | Verify email | Public |
| POST | `/api/auth/forgot-password` | Request reset | Public |
| POST | `/api/auth/reset-password` | Reset password | Public |
| POST | `/api/auth/refresh-token` | Refresh JWT | Public |

### Attendance
| Method | URL | Description | Auth |
|--------|-----|-------------|------|
| POST | `/api/attendance/check-in` | Check in today | Employee |
| POST | `/api/attendance/check-out` | Check out today | Employee |
| GET | `/api/attendance/today` | Today's record | Employee |
| GET | `/api/attendance/my-history?from=&to=` | Own history | Employee |
| GET | `/api/attendance/my-stats?year=&month=` | Monthly stats | Employee |
| GET | `/api/attendance/daily?date=` | All staff on date | Admin/HR |
| GET | `/api/attendance/employee/{id}?from=&to=` | Employee records | Admin/HR |
| POST | `/api/attendance/correct` | Manual correction | Admin/HR |
| GET | `/api/attendance/daily-report?date=` | Daily summary | Admin/HR |

### Leave Management
| Method | URL | Description | Auth |
|--------|-----|-------------|------|
| POST | `/api/leaves/apply` | Apply for leave | Employee |
| GET | `/api/leaves/my-leaves` | My leave history | Employee |
| GET | `/api/leaves/my-balance` | Leave balances | Employee |
| PATCH | `/api/leaves/{id}/cancel` | Cancel leave | Employee |
| GET | `/api/leaves/pending` | Pending approvals | Admin/HR |
| PATCH | `/api/leaves/{id}/approve` | Approve/Reject | Admin/HR |
| GET | `/api/leaves/employee/{id}` | Employee leaves | Admin/HR |

### Overtime
| Method | URL | Description | Auth |
|--------|-----|-------------|------|
| POST | `/api/overtime/submit` | Submit OT request | Employee |
| GET | `/api/overtime/my-overtime` | My OT records | Employee |
| GET | `/api/overtime/pending` | Pending approvals | Admin/HR |
| PATCH | `/api/overtime/{id}/approve` | Approve/Reject | Admin/HR |

### Employee Management (Admin)
| Method | URL | Description | Auth |
|--------|-----|-------------|------|
| POST | `/api/employees` | Create employee | Admin/HR |
| GET | `/api/employees` | List all | Admin/HR |
| GET | `/api/employees/{id}` | Get by ID | Admin/HR |
| PUT | `/api/employees/{id}` | Update | Admin/HR |
| DELETE | `/api/employees/{id}` | Deactivate | Admin |
| GET | `/api/employees/search?q=` | Search | Admin/HR |
| GET | `/api/employees/me` | My profile | Employee |

### Admin Panel
| Method | URL | Description | Auth |
|--------|-----|-------------|------|
| GET/POST/PUT/DELETE | `/api/admin/departments` | Departments CRUD | Admin/HR |
| GET/POST/PUT | `/api/admin/shifts` | Shifts CRUD | Admin/HR |
| GET/POST/DELETE | `/api/admin/holidays` | Holidays CRUD | Admin/HR |
| GET/POST/PUT | `/api/admin/leave-types` | Leave types CRUD | Admin/HR |

### Dashboard
| Method | URL | Description | Auth |
|--------|-----|-------------|------|
| GET | `/api/dashboard/employee` | Employee dashboard | Employee |
| GET | `/api/dashboard/admin` | Admin dashboard | Admin/HR |

### Reports (Excel Download)
| Method | URL | Description | Auth |
|--------|-----|-------------|------|
| GET | `/api/reports/daily-attendance?date=` | Daily .xlsx | Admin/HR/Payroll |
| GET | `/api/reports/monthly-attendance?year=&month=` | Monthly .xlsx | Admin/HR/Payroll |
| GET | `/api/reports/leave-report?year=` | Leave .xlsx | Admin/HR/Payroll |
| GET | `/api/reports/overtime-report?year=&month=` | OT .xlsx | Admin/HR/Payroll |

---

## Sample Requests

### Login
```json
POST /api/auth/login
{
  "username": "admin",
  "password": "Admin@123"
}
```
Response: `{ "token": "eyJ...", "role": "ADMIN", ... }`

### Check In
```http
POST /api/attendance/check-in
Authorization: Bearer eyJ...
Content-Type: application/json
{}
```

### Apply Leave
```json
POST /api/leaves/apply
Authorization: Bearer eyJ...
{
  "leaveTypeId": 1,
  "fromDate": "2025-01-15",
  "toDate": "2025-01-17",
  "reason": "Family function"
}
```

### Approve Leave
```json
PATCH /api/leaves/5/approve
Authorization: Bearer eyJ...
{
  "status": "APPROVED",
  "remarks": "Approved. Please ensure handover."
}
```

---

## Roles & Permissions
| Feature | EMPLOYEE | HR | ADMIN | PAYROLL_OFFICER |
|---------|----------|----|-------|-----------------|
| Check In/Out | ✅ | ✅ | ✅ | ✅ |
| View own records | ✅ | ✅ | ✅ | ✅ |
| Apply Leave | ✅ | ✅ | ✅ | ✅ |
| Approve Leave | ❌ | ✅ | ✅ | ❌ |
| Manage Employees | ❌ | ✅ | ✅ | ❌ |
| Correct Attendance | ❌ | ✅ | ✅ | ❌ |
| Download Reports | ❌ | ✅ | ✅ | ✅ |
| System Config | ❌ | ✅ | ✅ | ❌ |
| Delete/Deactivate | ❌ | ❌ | ✅ | ❌ |

---

## Key Business Rules
1. **Check-in**: Only one check-in per employee per day; blocked on holidays.
2. **Late Detection**: Auto-detected if check-in is after `shift.startTime + gracePeriod`.
3. **Leave Balance**: System prevents applying leave when balance is insufficient.
4. **Auto Absent**: A scheduled job runs at 23:59 Mon-Fri to mark unchecked employees as ABSENT.
5. **Overtime Calculation**: Auto-calculated from `checkOut - shift.endTime`.
6. **Email Notifications**: Sent on leave/OT status changes (async, non-blocking).
