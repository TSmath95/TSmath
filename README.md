# TSmath — 수학 학원 관리 앱

Android 16(API 36) + Kotlin / Jetpack Compose, **삼성 One UI 8.0** 시스템 디자인에 맞춘 수학 학원 관리 앱입니다.

## 환경

- **minSdk**: 26  
- **compileSdk / targetSdk**: 36 (Android 16)  
- **Kotlin**: 2.0.21  
- **UI**: Jetpack Compose, Material 3, **One UI 8.0** 스타일 테마  

## 1단계

- 대시보드, 학생 관리, 수업 관리, 하단 네비게이션
- 데이터 모델: `Student`, `ClassInfo`

## 2단계

- **One UI 8.0** 가이드 반영 (포커스 블록, 뷰잉/인터랙션 영역)
- **관리자 학생 리스트**: FIFA 카드 선택처럼 세련된 카드 UI  
  - 학년별 그라데이션 테두리(골드/퍼플/테일/블루), 가로 스와이프 페이저, 현재 카드 강조
- **숙제 부여 시스템**  
  - 숙제 목록, FAB으로 새 숙제 부여  
  - 제목, 내용, 마감일, 대상 학생 선택  
  - **자동 쉼표**: 페이지/문항 입력란에 적용 (예: 1234567 → 1,234,567)
- **자동 쉼표 유틸** (`CommaFormat`)  
  - `formatWithComma(Int|Long)`, `parseCommaFormatted(String)`  
  - `CommaNumber` VisualTransformation — `OutlinedTextField`에 적용 시 입력 중 자동 쉼표 표시

## 실행 방법

1. Android Studio (Meerkat 2024.3.1 이상)에서 `TSmath` 폴더를 열기  
2. Gradle 동기화 후 실행 구성에서 앱 선택  
3. Android 16(API 36) + One UI 8.0 기기/에뮬레이터에서 실행  

## 프로젝트 구조

```
app/src/main/java/com/tsmath/app/
├── MainActivity.kt
├── TSmathApplication.kt
├── data/model/       # Student, ClassInfo, HomeworkAssignment
├── navigation/       # Screen, TSmathNavGraph
├── util/             # CommaFormat (자동 쉼표)
└── ui/
    ├── theme/        # One UI 8.0 Theme, Type, Shape
    ├── components/   # StudentCard (FIFA 스타일)
    ├── screen/       # Dashboard, Students, Homework, Classes
    └── MainScaffold.kt
```

## 다음 단계 제안 (3단계)

- Room 등 로컬 DB 연동
- 학생/수업 추가·수정·삭제
- 출결·일정
