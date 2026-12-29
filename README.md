# 초간단 퍼센트 계산기 (Simple Percentage Calculator)

입력하는 즉시 결과가 나오는 가장 간단한 퍼센트 계산기 — Android 앱 `com.jootaanim.percentcalc` v1.0.1

- 패키지명: `com.jootaanim.percentcalc`
- 버전: `1.0.1` (`versionCode 2`)
- 앱 이름(10개 언어): 초간단 퍼센트 계산기 · Simple Percentage Calculator · シンプルパーセント計算機 · 簡易百分比計算機 · Calculadora de Porcentajes · Calculadora de Porcentagem · Einfacher Prozentrechner · Calculateur de Pourcentage · Kalkulator Persen Sederhana · Máy tính Phần trăm Đơn giản
- 개인정보처리방침: https://jootaanim.github.io/percent-calc/privacy-policy.html
- 문의 페이지: https://jootaanim.github.io/percent-calc/contact.html
- 문의: 운영자 psdus · psdus0331@gmail.com

## 주요 기능

- **6가지 계산 모드** (가로 칩으로 즉시 전환, 입력 즉시 실시간 자동 계산)
  1. **할인·세일** — 원가 × 할인% → 최종 가격·절약액, `추가 할인` 옵션 토글(연속 할인)
  2. **비율(%)** — A는 B의 몇 %? 시각적 프로그레스 바 포함
  3. **증감률** — A → B 몇 % 상승/하락? 상승·하락 컬러 배지와 차이 금액
  4. **X의 Y%** — 기준값의 퍼센트 금액과 +A%·-A% 결과 동시 표시
  5. **역산·원가** — 부가세 포함(공급가 + 부가세) / 할인 후(원래 가격 + 할인액) 역산
  6. **본전 수익률** — -X% 손실 시 원금 회복에 필요한 +% (미니 안내 + 예시 칩)
- **편의 기능**: 타이핑 즉시 실시간 계산, 소수점 자릿수 0/1/2/4, 천 단위 콤마 자동 포맷, 빠른 `%` 프리셋 칩(5/10/15/20/30/50%), 결과 원탭 복사(스낵바 피드백), 기록에 저장(최대 100건, 기기 내 저장, 개별/전체 삭제, 다시 불러오기), 계산식 표시
- **하단 3탭**: 계산 / 기록 / 더보기(언어 전환 · 테마 라이트/다크/시스템 · 문의하기 · 앱 정보 · 개인정보처리방침)
- **광고 제거 인앱 결제(v1.0.1)**: 더보기 화면의 `광고 제거` 카드에서 Google Play 1회성 비소모성 상품 `remove_ads`(기본 표시가 ₩2,900, Play 연결 시 실시간 가격) 구매 · `구매 복원` · 구매 후 `광고 제거 완료 ✓` 배지와 함께 하단 배너 즉시 숨김(높이 0) · 재시작·오프라인에서도 유지 · 환불 시 광고 재표시
- **헤더 ⓘ(i) 버튼**: 어디서나 `문의하기 · 앱 정보` 화면 열림 — 운영자 `psdus`, 이메일 `psdus0331@gmail.com`(열기·복사), 전용 `contact.html`·`privacy-policy.html` 링크
- **비겹침 3단 구조**: 루트 세로 `LinearLayout` — 본문 `weight=1` / AdMob 배너 슬롯 / 하단 탭바. 배너 로드 전·실패·`GONE`이어도 본문·버튼과 겹치지 않음
- **10개 언어**: ko, en(기본), ja, zh-TW, es, pt-BR, de, fr, id, vi (+ 그 외 언어는 영어 폴백)
- **라이트 · 다크 모드** 모두 높은 대비와 가독성

## AdMob

- 계정: `psdus0331@gmail.com` (게시자 ID `pub-4656291081553950`)
- 앱: **Simple Percentage Calculator** (Android, 스토어 미등록 상태로 생성, 내부 ID `1866732814`)
- 앱 ID: `ca-app-pub-4656291081553950~1866732814` → 릴리스 매니페스트의 `APPLICATION_ID`
- 배너 광고 단위 `banner_main`: `ca-app-pub-4656291081553950/7344301104` → `admob_banner_unit_id`(릴리스)
- 디버그 빌드는 Google 공식 테스트 앱 ID(`ca-app-pub-3940256099942544~3347511713`)와 테스트 배너 ID(`ca-app-pub-3940256099942544/6300978111`, `app/src/debug/res/values/strings.xml`)를 사용한다.

## 개인정보 · 권한

- 계산 기록·설정은 기기 내부 `SharedPreferences`(`percent_calc_prefs`)에만 저장하고 서버로 전송하지 않는다. 회원가입·로그인·계정 없음.
- 광고 제거 구매 여부·구매 토큰은 기기 내부 `SharedPreferences`(`billing_prefs`)에만 저장한다. 결제·영수증·환불은 Google Play가 처리한다.
- 권한: `INTERNET`, `ACCESS_NETWORK_STATE`, `com.google.android.gms.permission.AD_ID` (광고 전용), `com.android.vending.BILLING` (인앱 결제 라이브러리)
- 하단에 Google AdMob 배너 광고 표시(광고 제거 구매 시 숨김).

## 프로젝트 구조

```
app/src/main/java/com/jootaanim/percentcalc/
  PercentLogic.kt   — 6가지 계산 로직(순수 함수) · 숫자 파싱/표시 형식
  CalcStore.kt      — 기록(최대 100건, JSON) · 언어 · 테마 · 소수점 설정 저장
  MainActivity.kt   — 3단 루트 레이아웃 · 탭 · 상태 · 복사/저장 · 링크 · AdMob 배너 · 인앱 결제 연동
  CalcScreen.kt     — 계산 화면(모드 칩 · 입력 카드 · 결과 카드 · 프리셋 · 소수점)
  HistoryScreen.kt  — 기록 화면(다시 불러오기 · 개별/전체 삭제)
  MoreScreen.kt     — 더보기(언어 · 테마 · 광고 제거 · 문의하기 · 앱 정보 화면)
  AdFreeStore.kt    — 광고 제거(remove_ads) 구매 상태 캐시(SharedPreferences `billing_prefs`)
  BillingManager.kt — Google Play Billing 8.3.0 연결 · 상품 조회 · 구매/복원 · 승인 · 환불 반영
  Ui.kt / AppConstants.kt — 공통 UI 헬퍼 · 상수
app/src/main/res/values*/strings.xml — 10개 언어 문자열 (tools/gen_strings.py 로 생성)
app/src/test/java/com/jootaanim/percentcalc/ — 단위·Robolectric API 35 테스트
docs/               — GitHub Pages (index.html · contact.html · privacy-policy.html)
tools/              — 문자열·아이콘·스토어 문구 생성 스크립트
```

## 빌드·테스트

```bash
. /workspace/tools/env.sh
cd /workspace/tmp/percent-calc

# 단위·Robolectric 테스트 (debug / release)
./gradlew testDebugUnitTest testReleaseUnitTest --no-daemon --offline --max-workers=1 \
  -Dorg.gradle.jvmargs='-Xmx1024m -Dfile.encoding=UTF-8'

# 서명 릴리스 빌드 (키 파일·비밀번호는 저장소에 커밋하지 않는다)
RELEASE_SIGNING_PROPERTIES=/workspace/downloads/percent-calc-keystore/keystore.properties \
  ./gradlew assembleRelease bundleRelease --no-daemon --offline --max-workers=1 \
  -Dorg.gradle.jvmargs='-Xmx1024m -Dfile.encoding=UTF-8'
```

- 서명 키: `/workspace/downloads/percent-calc-keystore/percent-calc-upload.jks` (v1+v2+v3, alias `percent-calc-upload`).
  지문·빌드 방법은 같은 폴더의 `README.txt` 참조. 키 파일과 비밀번호는 Git에 커밋하지 않는다.
- CI: GitHub Actions `.github/workflows/android.yml` — `testDebugUnitTest testReleaseUnitTest` → `assembleDebug` → `assembleRelease bundleRelease`
- 스크린샷: `ScreenshotRenderTest` 가 Robolectric API 35(360×640dp, xxhdpi)에서 1080×1920 PNG(`01_discount` · `02_change_percent` · `03_reverse_vat` · `04_history` · v1.0.1 `remove_ads` · `ad_removed`)를 렌더한다(광고 없음).
- 스토어 문구: `python3 tools/playstore_listings_10lang.py` → `downloads/percent-calc-store-v1.0.0/playstore_listings_10lang.json/.md`

## 문서

- 소개 페이지: https://jootaanim.github.io/percent-calc/
- 문의 페이지: https://jootaanim.github.io/percent-calc/contact.html
- 개인정보처리방침: https://jootaanim.github.io/percent-calc/privacy-policy.html
