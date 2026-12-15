# Test API bằng Postman

## Khởi động

Trong thư mục `KiemTraDauVao`, chạy:

```powershell
.\gradlew.bat bootRun --args='--spring.profiles.active=postman'
```

Ứng dụng dùng H2 trong bộ nhớ ở profile `postman`, không cần cài PostgreSQL. Dữ liệu sẽ được tạo lại mỗi lần khởi động. Base URL: `http://localhost:8080`.

## Tạo Company

`POST /companies`, Body → raw → JSON:

```json
{
  "name": "Acme Vietnam",
  "address": "Ho Chi Minh City",
  "website": "https://acme.example"
}
```

Ghi lại `id` trong phản hồi để dùng làm `companyId`.

## Tạo Job

`POST /jobs`, Body → raw → JSON:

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

## Tìm kiếm, lọc, phân trang và sắp xếp Job

`GET /jobs?keyword=backend&location=Ho%20Chi%20Minh&status=OPEN&page=0&size=10&sort=title,asc`

Các tham số đều tùy chọn. `status` nhận `OPEN` hoặc `CLOSED`; `sort` dùng cú pháp Spring Data như `sort=title,asc`.

## Nộp đơn

`POST /jobs/1/applications`, Body → raw → JSON:

```json
{
  "fullName": "Nguyen Van A",
  "email": "a@example.com",
  "cvUrl": "https://example.com/cv.pdf"
}
```

Gửi lại cùng email cho cùng Job để kiểm tra phản hồi `409`. Đổi trạng thái Job thành `CLOSED` bằng `PUT /jobs/1` rồi nộp đơn lại để kiểm tra `409`.

## Các request CRUD còn lại

Trong Postman, chọn method và nhập URL. Với `PUT`, chọn **Body → raw → JSON** và gửi lại đầy đủ body như lúc tạo.

| Method | URL | Kết quả |
| --- | --- | --- |
| GET | `http://localhost:8080/companies` | Danh sách Company có phân trang |
| GET | `http://localhost:8080/companies/1` | Chi tiết Company id 1 |
| PUT | `http://localhost:8080/companies/1` | Cập nhật Company id 1; body theo mẫu Company bên trên |
| DELETE | `http://localhost:8080/companies/1` | Xóa Company; trả `204` nếu thành công |
| GET | `http://localhost:8080/jobs/1` | Chi tiết Job id 1 |
| PUT | `http://localhost:8080/jobs/1` | Cập nhật Job id 1; body theo mẫu Job bên trên |
| DELETE | `http://localhost:8080/jobs/1` | Xóa Job; trả `204` nếu thành công |

### Ví dụ response lỗi

Các lỗi có cùng cấu trúc JSON. `fieldErrors` chỉ xuất hiện khi lỗi validation gắn với trường dữ liệu.

**400 Bad Request — thiếu tên Company**

Gửi `POST /companies` với Body:

```json
{
  "name": "",
  "address": "Ho Chi Minh City",
  "website": "https://acme.example"
}
```

HTTP status: `400 Bad Request`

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

**404 Not Found — id không tồn tại**

Gửi `GET http://localhost:8080/companies/999999`:

```json
{
  "timestamp": "2026-12-15T03:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Company not found with id: 999999",
  "path": "/companies/999999"
}
```

**409 Conflict — email đã nộp cho Job**

Gửi `POST http://localhost:8080/jobs/1/applications` hai lần với cùng email. Lần thứ hai trả:

```json
{
  "timestamp": "2026-12-15T03:00:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "Email already applied to this job",
  "path": "/jobs/1/applications"
}
```

Nếu Job ở trạng thái `CLOSED`, gửi đơn vào Job đó cũng trả `409 Conflict`, với `message` là `Cannot apply to a CLOSED job`.
