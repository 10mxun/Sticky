# Sticky

Java 21과 JavaFX로 만든 메모 스티커형 할 일 관리 데스크톱 앱입니다.

## 다운로드

1. [Sticky GitHub 저장소](https://github.com/10mxun/Sticky)에 접속합니다.
2. **Code** 버튼을 누릅니다.
3. **Download ZIP**을 선택합니다.
4. 다운로드한 ZIP 파일의 압축을 원하는 위치에 풉니다.

현재 배포 파일은 Java 프로젝트 소스 패키지입니다. 실행하려면 Java 21이 필요합니다.

## 사전 준비

- Windows 10 또는 11
- Java 21 이상

Java 설치 여부는 PowerShell에서 확인할 수 있습니다.

```powershell
java -version
```

Java가 설치되어 있지 않다면 Eclipse Temurin 또는 Oracle JDK 21을 설치한 뒤 다시 확인하세요.

## 실행 방법

1. 압축을 푼 `Sticky` 폴더를 엽니다.
2. 폴더 빈 공간에서 마우스 오른쪽 버튼을 누릅니다.
3. **터미널에서 열기** 또는 **PowerShell에서 열기**를 선택합니다.
4. 아래 명령을 실행합니다.

```powershell
.\gradlew.bat run
```

잠시 후 `Daily Todos` 메모 창이 나타납니다.

## 사용 방법

### 할 일 추가

상단 입력창에 할 일을 입력하고 **Enter**를 누릅니다. 입력한 할 일이 목록에 추가됩니다.

### 완료 처리

할 일을 클릭하면 완료 상태가 전환됩니다. 완료된 항목은 체크 표시와 취소선으로 표시됩니다.

### 할 일 이름 수정

수정하려는 할 일 이름을 더블클릭합니다. 입력창이 나타나면 내용을 수정한 뒤:

- `Enter`: 저장
- `Esc`: 취소

### 할 일 삭제

할 일 오른쪽의 `×` 버튼을 누릅니다.

### 완료 항목 정리

상단의 `✓` 버튼을 누르면 완료된 할 일이 한 번에 삭제됩니다.

### 메모 색상 변경

하단 오른쪽의 색상 버튼을 누르면 메모 색상이 순서대로 변경됩니다.

### 창 이동

상단 바의 빈 영역을 마우스로 누른 채 드래그하면 창을 이동할 수 있습니다.

### 창 제어

- 빨간 버튼: 앱 종료
- 노란 버튼: 창 최소화

## 데이터 저장 위치

할 일 데이터는 브라우저 저장소와 로컬 JSON 저장 구조를 사용합니다. 앱을 다시 실행하면 저장된 할 일을 복원합니다.

## 개발자용 명령

프로젝트 빌드:

```powershell
.\gradlew.bat build
```

테스트 실행:

```powershell
.\gradlew.bat test
```

실행 가능한 배포 ZIP 생성:

```powershell
.\gradlew.bat distZip
```

생성된 파일은 `build\distributions` 폴더에서 확인할 수 있습니다.

## 기술 스택

- Java 21
- JavaFX
- Gradle
- Jackson
- HTML/CSS/JavaScript 기반 WebView UI

## 라이선스

개인 학습 및 사용을 위한 프로젝트입니다.
