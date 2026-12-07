# Fritz2 Client Template

Template ứng dụng web client hiện đại xây dựng trên **Fritz2 (`1.0-RC21`)** với **Kotlin/JS (IR)**, **Tailwind CSS v4**, **Gradle Wrapper (`9.7.1`)**, và hệ sinh thái kiểm soát chất lượng mã nguồn **TypeScript strict + ESLint + ktlint + Prettier + Husky v9 + Commitlint**.

## Phiên bản đã cài đặt

| Thành phần                                                | Phiên bản                       | Vai trò                                                       |
| --------------------------------------------------------- | ------------------------------- | ------------------------------------------------------------- |
| `dev.fritz2:core`                                         | `1.0-RC21`                      | Reactive Flow stores, Validation DSL, HTML DSL                |
| Kotlin Multiplatform (`js {}` IR)                         | `2.5.0`                         | Trình biên dịch Kotlin/JS IR                                  |
| `kotlinx-serialization-json`                              | `1.13.0`                        | Serialize / deserialize JSON an toàn kiểu                     |
| `kotlinx-coroutines-core`                                 | `1.11.0`                        | Reactive `Flow` & quản lý coroutine                           |
| Gradle Wrapper                                            | `9.7.1`                         | Build tool & Version Catalog (`libs.versions.toml`)           |
| `org.jlleitschuh.gradle.ktlint` / `ktlint-cli`            | `14.2.0` / `1.8.0`              | Kiểm tra & format chuẩn code Kotlin                           |
| `tailwindcss` / `@tailwindcss/cli`                        | `4.3.5`                         | Utility-first CSS v4 (`@import "tailwindcss";`)               |
| `typescript`                                              | `6.0.3`                         | Kiểm tra kiểu strict cho cấu hình Node/TS (`env.ts`, `cn.ts`) |
| `zod`                                                     | `4.6.7`                         | Validate biến môi trường runtime/build                        |
| `clsx` / `tailwind-merge` / `lucide-static`               | `2.1.1` / `3.7.3` / `1.88.0`    | Tiện ích class CSS & icon                                     |
| `eslint` / `typescript-eslint` / `eslint-config-prettier` | `10.16.0` / `8.74.0` / `10.1.9` | ESLint Flat Config (`eslint.config.mjs`)                      |
| `prettier` / `prettier-plugin-tailwindcss`                | `3.10.2` / `0.8.1`              | Format code & tự động sắp xếp class Tailwind                  |
| `husky` / `lint-staged` / `@commitlint/cli`               | `9.1.7` / `17.7.0` / `21.3.0`   | Git hooks & chuẩn hóa Conventional Commits                    |

## Yêu cầu hệ thống

- **Node.js**: `22+` (khuyên dùng theo `.nvmrc`, đã kiểm thử trên Node `v26.13.1` / npm `11.20.0`)
- **JDK**: `21+` LTS (script `scripts/gradle.mjs` tự động tìm `JAVA_HOME` JDK 21+ ngay cả khi `PATH` mặc định trỏ về JDK 8)

## Bắt đầu nhanh (Quick Start)

```bash
# 1. Cài đặt dependencies Node & kích hoạt Husky hooks
npm install

# 2. Tạo file .env từ mẫu (mặc định chạy ở cổng 5000)
cp .env.example .env

# 3. Khởi chạy dev server tại http://localhost:5000
npm run dev
```

Ghi đè cổng tạm thời khi cần:

```bash
# Linux / macOS
PORT=5001 npm run dev

# Windows PowerShell
$env:PORT='5001'; npm.cmd run dev
```

## Cấu hình biến môi trường (`.env`)

Các biến môi trường được validate bằng Zod tại `src/config/env.ts` và `scripts/env.mjs`, đồng thời tự động truyền vào Fritz2 qua `webpack.config.d/config.js` và `src/jsMain/kotlin/config/Env.kt`.

| Biến                | Mặc định                    | Mô tả                                                                                   |
| ------------------- | --------------------------- | --------------------------------------------------------------------------------------- |
| `PORT`              | `5000`                      | Cổng dev/preview server (ưu tiên `process.env.PORT > .env PORT > 5000`, bind `0.0.0.0`) |
| `VITE_APP_URL`      | `http://localhost:5000`     | URL công khai của ứng dụng client                                                       |
| `VITE_API_BASE_URL` | `http://localhost:8000/api` | Base URL cho API backend                                                                |

## Cấu trúc thư mục

```text
fritz2_template/
├── .github/
│   └── pull_request_template.md
├── .husky/
│   ├── commit-msg
│   └── pre-commit
├── .vscode/
│   ├── extensions.json
│   └── settings.json
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── scripts/
│   ├── build.mjs
│   ├── dev.mjs
│   ├── env.mjs
│   ├── format.mjs
│   ├── gradle.mjs
│   ├── lint.mjs
│   └── preview.mjs
├── src/
│   ├── config/
│   │   └── env.ts
│   ├── utils/
│   │   └── cn.ts
│   └── jsMain/
│       ├── css/
│       │   └── input.css
│       ├── kotlin/
│       │   ├── Main.kt
│       │   ├── components/ui/
│       │   │   ├── Badge.kt
│       │   │   ├── Button.kt
│       │   │   ├── Card.kt
│       │   │   └── FieldError.kt
│       │   ├── config/
│       │   │   └── Env.kt
│       │   ├── features/example/
│       │   │   ├── api/TaskApiClient.kt
│       │   │   ├── components/TaskBoardPage.kt
│       │   │   ├── schemas/TaskValidation.kt
│       │   │   ├── stores/TaskBoardStore.kt
│       │   │   └── types/TaskModels.kt
│       │   └── utils/
│       │       └── Cn.kt
│       └── resources/
│           └── index.html
├── webpack.config.d/
│   └── config.js
├── AGENTS.md
├── CLAUDE.md
├── build.gradle.kts
├── commitlint.config.mjs
├── eslint.config.mjs
├── gradle.properties
├── package.json
├── settings.gradle.kts
└── tsconfig.json
```

## Các lệnh `npm` chính

| Lệnh                 | Mô tả                                                                        |
| -------------------- | ---------------------------------------------------------------------------- |
| `npm run dev`        | Biên dịch Tailwind CSS v4 (watch) + chạy Fritz2 dev server (`0.0.0.0:$PORT`) |
| `npm run build`      | Biên dịch CSS minify + Webpack production bundle và xuất ra `dist/`          |
| `npm run preview`    | Phục vụ tĩnh thư mục `dist/` trên `0.0.0.0:$PORT`                            |
| `npm run type-check` | Chạy TypeScript compiler (`tsc --noEmit`)                                    |
| `npm run lint`       | Chạy ESLint (`eslint .`) và Kotlin linter (`ktlintCheck`)                    |
| `npm run format`     | Format toàn bộ mã nguồn bằng Prettier và `ktlintFormat`                      |

## Conventional Commits

Dự án bắt buộc chuẩn commit theo `@commitlint/config-conventional`:

- `feat: thêm bộ lọc trạng thái công việc`
- `fix: sửa validation email trong TaskValidation`
- `chore: cập nhật cấu hình Gradle Version Catalog`
- `docs: bổ sung hướng dẫn chạy môi trường local`
