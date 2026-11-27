# Puppy Care — Android 강아지 키우기 앱 리뉴얼 기록 (`2026-11-27`)

![Platform](https://img.shields.io/badge/Platform-Android%20(API%2024~36)-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Kotlin%20%2F%20XML-7F52FF?logo=kotlin&logoColor=white)
![Release](https://img.shields.io/badge/Renewal-2026--11--27-FF9800)
![Public Scope](https://img.shields.io/badge/Public%20Code-~60%25%20Sanitized-4CAF50)

**Puppy Care**는 반려견을 돌보고, 산책 미니게임과 의상 꾸미기, 7일 출석, 100개 업적을 즐기는 **Android(Kotlin/XML) 강아지 키우기 앱**입니다.  
이 저장소는 **2026-11-27 대규모 리뉴얼 전후의 구조 변화, 핵심 개선 설계, 익명화된 약 60% 공개 코드 및 날짜별 업데이트 기록**을 누적 관리하기 위해 구성되었습니다.

> **공개 범위 안내**: 상용 운영 정보(광고 ID, 서명 키스토어, 실제 스토어 링크, 수익화/결제 결합 코드 등 약 40%)는 제외하고, 아키텍처·상태 관리·UI/UX·업적·오디오·알림·다국어 핵심 모듈(약 60%)을 익명화(`com.example.puppycare`)하여 공개합니다. 자세한 기준은 [docs/PUBLIC_SCOPE.md](docs/PUBLIC_SCOPE.md)를 참고하세요.

---

## 리뉴얼 한눈에 보기 (Before vs After)

| 영역 | 리뉴얼 전 (Before) | 리뉴얼 후 (After · `2026-11-27`) |
| :--- | :--- | :--- |
| **견종 & 육성** | 푸들·시바 2종, 크기·화풍 불일치 및 상태별 크기 흔들림 | **4종 확장**(푸들·시바·**웰시코기·비숑 프리제**), 골드/업적 해금, 512px 바닥 기준선 정규화로 크기 고정 |
| **인터랙션** | 정적 이미지, 3.5초 대기형 산책 오버레이 | **탭 쓰다듬기(하트 파티클·짖기 효과음·기분 상승)** + **6초 인터랙티브 산책 미니게임**(코인·간식·발자국 터치) |
| **리텐션 & 경제** | 단발성 일일 접속 보상, 후반 의상 가격 장벽 | **7일 연속 출석 보상 팝업**, 행동 보상 상향 및 상점·의상 가격 곡선 전면 리밸런싱 |
| **업적 시스템** | 복합 업적 8개 미연동, 최종 업적(100/100) 순환 모순, 레벨업 스탯 누락 | **100개 업적 전체 정상 동작**, 일일·누적 복합 평가기 구현, 공용 `PetHelper.grantExp()`로 스탯·업적 동기화 |
| **사운드 & 알림** | BGM+효과음 단일 토글, 견종별 설정 분리 버그, 알림 없음 | **6종 SFX (`SoundPool`) + AudioFocus BGM**, **BGM/효과음 개별 ON·OFF**, **선택형 로컬 돌봄 리마인더 알림** |
| **글로벌 다국어** | 초기 한국어 강제, 타이틀 이미지 한글 고정, 상점 하드코딩·일어 오타 | **시스템 언어 자동 인식 + 국기/지구본 언어 스위처**, 클린 나무 간판 + `OutlineTextView` 다국어 타이틀, 4개국어 100% 정합 |
| **플랫폼 & 용량** | `targetSdk 36` Edge-to-Edge 미대응, 중복 레이아웃, AAB **37.41 MB** | **전 화면 Edge-to-Edge + 세로 고정**, 단일 메인 레이아웃 통합, R8·에셋 최적화로 **16.07 MB (57% 경량화)** |

---

## 시각적 화면 프리뷰

<p align="center">
  <img src="docs/images/01_care_and_pet.png" width="185" alt="메인 돌봄 및 쓰다듬기" />
  <img src="docs/images/02_four_breeds.png" width="185" alt="4견종 입양 선택" />
  <img src="docs/images/03_interactive_walk.png" width="185" alt="6초 인터랙티브 산책 미니게임" />
  <img src="docs/images/04_outfits_and_shop.png" width="185" alt="의상 및 특별 버프 상점" />
  <img src="docs/images/05_missions_and_rewards.png" width="185" alt="7일 출석 및 100개 업적" />
</p>

---

## 리뉴얼 전후 아키텍처 변화

### Before (초기 구조 — 분산된 상태와 중복 레이아웃)
```mermaid
flowchart TD
    SA1["StartActivity\n(PlayTime 타이머, 하드코딩 문자열)"] --> MA1["MainActivity\n(activity_main + activity_main_shiba 중복)"]
    MA1 --> SH1["ShopActivity\n(하드코딩 텍스트, getIdentifier)"]
    MA1 --> AC1["AchievementActivity\n(레벨업 스탯 누락, 복합 업적 미호출)"]
    MA1 --> SP1["SharedPreferences 직접 분산 접근\n(견종별 사운드 설정 충돌)"]
```

### After (2026-11-27 리뉴얼 — 역할 분리 및 공용 매니저 계층화)
```mermaid
flowchart TD
    SA["StartActivity\n(4견종 입양, 국기 언어 스위처, BGM/SFX/알림 설정)"] --> MA["MainActivity\n(단일 레이아웃, 쓰다듬기, 6초 산책 미니게임, 7일 출석)"]
    MA --> SH["ShopActivity\n(4견종 의상/액세서리, 리밸런싱 상점)"]
    MA --> AC["AchievementActivity\n(100개 업적 + 복합/마스터 자동 평가)"]

    subgraph Core["공용 도메인 매니저 계층 (src-public 공개)"]
        PH["PetHelper\n(4견종 상태·레벨업·의상 티어·Edge-to-Edge)"]
        AM["AchievementManager\n(일일/누적 복합 업적 + 마스터 동기화)"]
        AT["AttendanceManager\n(7일 연속 출석 스트릭)"]
        SM["SoundManager\n(SoundPool 6종 SFX + AudioFocus BGM)"]
        LM["LanguageManager\n(시스템 로케일 연동 4개국어)"]
        RS["ReminderScheduler\n(선택 동의 로컬 돌봄 알림)"]
    end

    SA & MA & SH & AC --> Core
```

---

## 저장소 구성

```text
puppy-care_261127/
├── README.md                              # 프로젝트 개요, 전후 비교, 아키텍처 다이어그램
├── updates/                               # 날짜별 업데이트 기록 (추후 업데이트 시 누적)
│   └── 2026-11-27.md                      # 2026-11-27 리뉴얼 상세 리포트 및 검증 결과
├── docs/
│   ├── ARCHITECTURE.md                    # 상세 구조 설계, 에셋 정규화 파이프라인, 데이터 스키마
│   ├── PUBLIC_SCOPE.md                    # 약 60% 공개 코드 범위 및 익명화·보안 처리 기준
│   └── images/                            # 리뉴얼 화면 소개 이미지 5종
└── src-public/                            # 익명화된 핵심 소스 공개본 (~60%, com.example.puppycare)
    ├── kotlin/com/example/puppycare/
    │   ├── PetHelper.kt                   # 4견종/의상 티어/레벨업/Edge-to-Edge 공용 헬퍼
    │   ├── AchievementManager.kt          # 일일·누적 복합 업적 및 마스터 업적 평가기
    │   ├── AttendanceManager.kt           # 7일 연속 출석 보상 로직
    │   ├── SoundManager.kt                # SoundPool SFX + AudioFocus BGM 분리 제어
    │   ├── LanguageManager.kt             # 시스템 로케일 + 앱 내 언어 전환 매니저
    │   ├── OutlineTextView.kt             # 나무 간판용 다국어 외곽선 타이틀 커스텀 뷰
    │   └── ReminderScheduler.kt           # 선택형 로컬 돌봄 리마인더 예약기
    └── res/
        ├── layout/
        │   ├── activity_start.xml         # 클린 간판 + 다국어 타이틀 + 언어 스위처
        │   ├── dialog_dog_selection.xml   # 2×2 4견종 선택/해금 다이얼로그
        │   └── dialog_attendance.xml      # 7일 출석 팝업 레이아웃
        └── drawable/
            ├── progress_stamina.xml       # 통일된 체력 게이지 드로어블
            ├── bg_gold_pill.xml           # 고대비 골드 배지 스타일
            └── acc_tier_5.xml             # 신규 견종용 벡터 액세서리 샘플
```

---

## 날짜별 업데이트 로그

향후 기능 개선 및 리뉴얼이 진행될 때마다 `updates/YYYY-MM-DD.md` 형식으로 기록을 누적합니다.

| 날짜 | 버전 | 주요 내용 | 상세 문서 |
| :--- | :--- | :--- | :--- |
| **2026-11-27** | `Renewal v10.0` | 4견종 확장, 7일 출석, 6초 산책 미니게임, 6종 SFX·BGM 분리, 로컬 알림, 100개 업적 복구, 4개국어 완비, 57% 용량 경량화 | [updates/2026-11-27.md](updates/2026-11-27.md) |
| **2026-11-27** | `Hotfix v10.1` | AGP 9.0 R8 Full Mode `WorkDatabase` 크래시 수정 (`proguard-rules.pro` Keep 규칙 & 생명주기 안전화) | [updates/2026-11-27.md#4-핫픽스-기록--v101-versioncode-11--릴리즈-r8-크래시-해결](updates/2026-11-27.md) |
| **2026-11-27** | `UX Update v10.2` | **강아지 꾹 눌러 자유 위치 이동 (4견종 공통·정규화 저장)** + **하단 돌봄 패널 접기/펼치기** + 말풍선·하트 자동 추적 | [updates/2026-11-27.md#5-ux-고도화-기록--v102-versioncode-12--강아지-자유-위치-이동--하단-패널-최소화](updates/2026-11-27.md) |

---

## 최신 UX 업데이트 전·후 비교 (`v10.2`)

<p align="center">
  <img src="docs/images/before_after_v10_2.png" width="100%" alt="v10.2 강아지 자유 이동 및 하단 패널 접기 전후 비교" />
</p>
