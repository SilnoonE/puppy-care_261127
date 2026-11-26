# 공개 범위 및 보안/익명화 기준 (`PUBLIC_SCOPE.md`)

이 저장소는 실제 앱의 아키텍처 개선과 리뉴얼 기록을 공유하기 위한 **약 60% 선별 공개본**입니다.

## 공개 항목 (~60%)
- **문서 및 업데이트 기록**: `README.md`, `updates/YYYY-MM-DD.md`, `docs/ARCHITECTURE.md`, 리뉴얼 소개 이미지
- **핵심 도메인 로직 (`src-public/kotlin/com/example/puppycare/`)**:
  - `PetHelper.kt` (4견종 상태·해금·레벨업·의상 티어·Edge-to-Edge)
  - `AchievementManager.kt` (100개 업적, 일일·누적 복합 평가 및 마스터 집계)
  - `AttendanceManager.kt` (7일 연속 출석 스트릭 보상)
  - `SoundManager.kt` (`SoundPool` 효과음 + `AudioFocus` BGM 제어)
  - `LanguageManager.kt` (시스템 로케일 존중 + 앱 내 언어 전환)
  - `OutlineTextView.kt` (다국어 나무 간판 타이틀 커스텀 뷰)
  - `ReminderScheduler.kt` (선택형 로컬 돌봄 알림 예약)
- **대표 UI 레이아웃·드로어블 (`src-public/res/`)**: 시작 화면, 4견종 선택, 7일 출석, 게이지·배지·액세서리 XML

## 비공개·제외 항목 (~40%)
- **광고 및 수익화 연동부**: 실제 AdMob App ID / 배너·보상형 광고 단위 ID, UMP 동의 구현부, `MainActivity` 및 `ShopActivity` 전체 수익화 결합 코드
- **배포 및 서명 정보**: 서명 키스토어, 비밀번호, `AndroidManifest.xml` 실제 패키지명/메타데이터, 스토어 URL 및 개발자 계정 식별자
- **상용 바이너리 에셋**: 원본 고해상도 일러스트, 오디오 파일(`raw/*`), 전체 다국어 번역 테이블 원문

## 익명화 처리 기준
- 공개 샘플 코드의 패키지명은 모두 예제 식별자 `com.example.puppycare`로 치환되었습니다.
- 실제 스토어 링크, 개인 계정 정보, 광고 ID, 서명 관련 문자열이 포함되지 않도록 자동 검사를 거쳤습니다.
