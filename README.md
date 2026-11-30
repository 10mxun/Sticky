# Desktop Sticky

Java 21과 JavaFX로 만든 바탕화면 스티키 노트 애플리케이션입니다.

## 실행

PowerShell에서 프로젝트 폴더로 이동한 후 `./gradlew.bat run`을 실행합니다.

노트와 할 일 데이터는 Windows의 `%APPDATA%/DesktopSticky/notes.json`에 저장되며, 앱을 다시 실행하면 복원됩니다.

## 현재 구현

- 여러 노트 생성 및 삭제
- 할 일 추가, 완료 체크, 삭제, 완료 항목 정리
- 노트 색상 순환 변경
- Always-on-top 설정
- 노트 숨기기 및 다시 표시
- JSON 자동 저장과 백업 복구
