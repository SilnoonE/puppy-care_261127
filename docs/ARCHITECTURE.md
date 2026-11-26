# 아키텍처 및 리소스 정규화 설계 (`ARCHITECTURE.md`)

## 1. 화면 구성 및 상태 흐름

```mermaid
stateDiagram-v2
    [*] --> StartActivity
    StartActivity --> DogSelectionDialog : 4견종 선택/해금
    StartActivity --> SettingsDialog : BGM / SFX / 알림 / 이름 / 언어
    StartActivity --> MainActivity : 게임 시작
    MainActivity --> AttendanceDialog : 일 1회 자동 / 7일 출석 버튼
    MainActivity --> WalkMiniGame : 산책(6초 인터랙티브)
    WalkMiniGame --> MainActivity : 보너스 정산
    MainActivity --> ShopActivity : 소모품 · 의상/액세서리
    MainActivity --> AchievementActivity : 100개 업적 · 보상 수령
```

## 2. 데이터 저장 구조 (SharedPreferences 분리 설계)

| 저장소 키 | 범위 | 보관 항목 |
| :--- | :--- | :--- |
| `GlobalPrefs` | 전체 견종 공용 | 선택된 견종, 공유 골드, 일일 미션 카운트/날짜, 7일 출석 스트릭, 해금된 견종(`unlocked_corgi`, `unlocked_bichon`), BGM/SFX/알림 설정, 앱 내 선택 언어 |
| `PetCarePrefs[_breed]` | 견종별 독립 | 배고픔/목마름/기분/체력 및 최대치, 레벨/경험치, 보유 아이템, 착용 의상, 강아지 이름, 플레이 시간 |
| `AchievementPrefs` | 전체 공용 | 100개 업적 진행도·수령 여부·알림 여부, 일일 돌봄 행동 기록(`daily_care_date`, `daily_care_actions_today`) |

## 3. 스프라이트 크기 일정화 파이프라인

리뉴얼 전에는 견종별 원본 해상도(`1024×1536` vs `1024×1024`)와 투명 여백 차이로 인해 자세가 바뀌거나 견종을 교체할 때 강아지 크기가 급격히 커졌다 작아지는 문제가 있었습니다.

- **해결 방식**:
  1. 모든 강아지·의상 투명 PNG의 실제 알파 바운딩 박스를 계산해 여백을 제거.
  2. `512×512` 정사각형 캔버스에 **공통 바닥 기준선(`baselineY = 474`)**으로 하단 정렬 배치.
  3. 자세별 체격 비율 보정:
     - 앉은 자세 / 의상 착용: 높이 `395px` (최대 너비 `415px`)
     - 뛰는 자세: 높이 `380px` (최대 너비 `430px`)
     - 엎드린 자세: 높이 `290px` (최대 너비 `400px`)
  4. 런타임에서는 `scaleX/Y = 1.0f`를 유지하고 3dp 미세 수직 흔들림(`translationY`)만 적용해 러그 위 착지감을 일정하게 유지.
