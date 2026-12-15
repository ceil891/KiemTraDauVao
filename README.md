# Recruitment API

REST API tuyển dụng xây dựng bằng Java 17, Spring Boot, Spring Data JPA và PostgreSQL. API quản lý công ty, tin tuyển dụng và hồ sơ ứng tuyển.

## Yêu cầu

- JDK 17 trở lên
- PostgreSQL 14 trở lên (hoặc dùng profile Postman với H2)

## Chạy với PostgreSQL

1. Tạo database:

   ```sql
   CREATE DATABASE recruitment_db;
   ```

2. Tạo schema bằng script [db/schema.sql](db/schema.sql). Ví dụ với `psql`:

   ```powershell
   psql -U postgres -d recruitment_db -f db/schema.sql
   ```

3. Đặt thông tin kết nối qua biến môi trường. Mật khẩu không lưu trong repo:

   ```powershell
   $env:DB_URL = "jdbc:postgresql://localhost:5432/recruitment_db"
   $env:DB_USERNAME = "postgres"
   $env:DB_PASSWORD = "your-local-password"
   ```

4. Chạy ứng dụng:

   ```powershell
   .\gradlew.bat bootRun
   ```

Hibernate dùng `ddl-auto=validate`: ứng dụng kiểm tra schema đã tạo, không tự sửa bảng.

## Chạy nhanh để thử bằng Postman

Không cần PostgreSQL. Profile `postman` dùng H2 trong bộ nhớ; dữ liệu bị xóa khi ứng dụng dừng:

```powershell
.\gradlew.bat bootRun --args='--spring.profiles.active=postman'
```

Base URL: `http://localhost:8080`. Chi tiết các request CRUD và ví dụ lỗi có trong [POSTMAN.md](POSTMAN.md).

## API

Các body dùng `Content-Type: application/json`.

| Method | Endpoint | Mô tả |
| --- | --- | --- |
| POST | `/companies` | Tạo company |
| GET | `/companies?page=0&size=20` | Danh sách company |
| GET | `/companies/{id}` | Lấy company |
| PUT | `/companies/{id}` | Cập nhật company |
| DELETE | `/companies/{id}` | Xóa company nếu chưa có job |
| POST | `/jobs` | Tạo job |
| GET | `/jobs?keyword=java&location=Hanoi&status=OPEN&page=0&size=10&sort=title,asc` | Tìm/lọc và phân trang job; mọi tham số lọc đều tùy chọn |
| GET | `/jobs/{id}` | Lấy job |
| PUT | `/jobs/{id}` | Cập nhật job |
| DELETE | `/jobs/{id}` | Xóa job nếu chưa có đơn ứng tuyển |
| POST | `/jobs/{id}/applications` | Nộp hồ sơ cho job đang mở |

`status` nhận `OPEN` hoặc `CLOSED`; `sort` theo cú pháp Spring Data, ví dụ `sort=title,asc`.

### Tạo company

`POST /companies`

```json
{
  "name": "Acme Vietnam",
  "address": "Ho Chi Minh City",
  "website": "https://acme.example"
}
```

### Tạo job

`POST /jobs` (`companyId` là ID company đã tạo):

```json
{
  "title": "Backend Engineer",
  "description": "Build Java services",
  "salaryMin": 1500,
  "salaryMax": 3000,
  "location": "Ho Chi Minh City",
  "status": "OPEN",
  "companyId": 1
}
```

### Nộp hồ sơ

`POST /jobs/1/applications`

```json
{
  "fullName": "Nguyen Van A",
  "email": "a@example.com",
  "cvUrl": "https://example.com/cv.pdf"
}
```

Email chỉ được nộp một lần cho mỗi job. Job `CLOSED` từ chối hồ sơ.

## Lỗi

Lỗi trả JSON thống nhất. HTTP `400` cho dữ liệu đầu vào sai, `404` khi không tìm thấy tài nguyên, `409` cho xung đột (ví dụ email trùng hoặc job đóng).

```json
{
  "timestamp": "2026-12-15T03:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/companies",
  "fieldErrors": {
    "name": "Company name is required"
  }
}
```

## Test

```powershell
.\gradlew.bat test
```

Unit test service nằm trong `src/test/java/com/explam/kiemtradauvao/service`.
