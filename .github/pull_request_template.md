## Mô tả thay đổi

- [ ] Mô tả ngắn gọn mục đích và phạm vi thay đổi.

## Loại thay đổi

- [ ] `feat`: Tính năng mới
- [ ] `fix`: Sửa lỗi
- [ ] `refactor`: Tái cấu trúc mã nguồn
- [ ] `chore` / `build` / `docs`: Cập nhật cấu hình, dependency hoặc tài liệu

## Kiểm tra trước khi gửi PR

- [ ] `npm run type-check` đạt 100% (TypeScript strict)
- [ ] `npm run lint` đạt 100% (ESLint + `ktlintCheck`)
- [ ] `npm run build` đóng gói thành công vào `dist/`
- [ ] Không chứa biến môi trường nhạy cảm trong `.env` được commit
- [ ] Tuân thủ Conventional Commits và kiến trúc trong `AGENTS.md`
