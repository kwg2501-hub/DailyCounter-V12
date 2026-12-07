# Daily Counter 1.2

Java / Android SDK 35 / AGP 8.7.3 / Gradle 8.9 / JDK 17. Android 8.0(API 26) 이상. 외부 앱 라이브러리 없음.

## GitHub 웹에서 전체 프로젝트 적용
1. ZIP을 PC에 압축 해제한다. ZIP 파일 자체를 GitHub에 올리는 것이 아니다.
2. 기존 저장소 `main` 브랜치의 `app`, 루트 `build.gradle`, `settings.gradle`을 새 프로젝트 내용으로 교체한다. 기존 소스와 새 소스가 섞이지 않도록 특히 `app/src/main/java` 아래에 다른 패키지의 MainActivity/위젯 파일이 남아 있지 않은지 확인한다. 이전에 다른 구조를 많이 올렸다면 새 빈 저장소에서 시작하는 것도 가능하다.
3. GitHub Code → Add file → Upload files에서 압축을 푼 `app` 폴더 및 루트 Gradle 파일을 업로드한다. 숨김 폴더 `.github`가 누락되면 다음 단계에서 직접 추가한다.
4. `.github/workflows/build.yml`을 열어 이 ZIP의 동일 파일 내용으로 교체한다. 기존 파일이 없다면 Add file → Create new file에서 전체 경로 `.github/workflows/build.yml`을 입력하고 내용을 붙여넣는다. `.gitignore`, `README.md`도 함께 올릴 수 있다.
5. Actions → Build APK → Run workflow → main. main 브랜치 push로 이미 실행되었다면 해당 실행을 사용한다.
6. 성공한 실행의 Artifacts → DailyCounter-APK 다운로드. 다운로드 ZIP을 풀고 내부 `app-debug.apk`를 휴대폰에 옮겨 설치한다.

## 설치 관련
- 패키지명 `com.dailycounter.app`, versionCode 3, versionName 1.2. 기존 원본과 동일한 패키지명과 SQLite 구조를 사용한다.
- GitHub 빌드에서 APK 서명, zipalign, 패키지 정보를 확인한다. 서명 검증 통과는 기기 설치 성공을 보장하지 않는다.
- Actions 캐시로 같은 저장소의 디버그 서명키를 재사용한다. 캐시 삭제/만료, 새 저장소 또는 기존 APK와 다른 키일 경우 업데이트 설치가 거부될 수 있다. 캐시는 영구 키 보관 수단이 아니다. 장기 유지용 서명은 비공개 키와 안전한 별도 백업을 권장한다. 이 프로젝트는 개인 테스트용 debug APK이며 서명키는 ZIP에 포함하지 않았다.
- 이미 다른 서명으로 설치된 앱이 있으면 업데이트 설치가 안 될 수 있다. 기존 앱 제거는 로컬 기록을 지울 수 있으니 필요한 기록을 먼저 확보한다. 같은 증상이 계속되면 APK 설치 오류 코드(예: ADB install 출력)를 확인해야 한다.

## 동작
- 위젯: 검은색, 흰색 카운트, 전체 영역 클릭 +1, 작은 −1로 당일 마지막 기록 차감, 크기 변경 지원.
- 클릭 시간은 초 단위로 로컬 SQLite에 보존하고 화면에는 HH:mm만 표시.
- 월간 일평균 및 일 최저: 최종 카운트가 1회 이상인 날짜만 집계. 이전 달 데이터 제외.
- 기록: 24시간 세로 그래프, 화면 맞춤 및 좌우 스크롤 확대. 5회 간격 점선이 기본이며 매우 큰 값에서는 물리적 겹침 방지를 위해 5의 배수로 간격 확대. 좁은 화면에서는 시간 라벨 일부만 표시하지만 모든 막대는 유지.
- 상세 기록: 3열, 시간대별 세로 카드, 시간 오름차순, 흰색 클릭 시간 및 회색 +Nm. 당일 첫 기록은 —, 이후 이전 기록과의 실제 초 단위 차이를 분으로 내림. 시간대가 바뀌어도 이어서 계산.
- 자정 이후 클릭은 새 날짜에 기록. 위젯의 표시 갱신은 안드로이드 백그라운드 제한 때문에 늦어질 수 있고 클릭/앱 실행 시 현재 날짜를 기준으로 갱신한다.

## 로컬 빌드(선택)
Android SDK 35와 JDK 17, Gradle 8.9가 준비되어 있으면 프로젝트 루트에서 `gradle :app:assembleDebug`.
Gradle wrapper는 포함하지 않으며 Actions에서 Gradle을 준비한다.
