# LogFilter

Android(`adb logcat`)와 iOS(`idevicesyslog`) 로그를 실시간으로 받아 보거나, 저장된 로그 파일을 열어 필터로 걸러 보는 맥용 Java 프로그램입니다.

- 현재 버전: 3.0.1
- Java 8 이상에서 실행됩니다.

## 실행

| 방법 | 실행 | 받은 로그 저장 위치 | 설정 파일 위치 |
|---|---|---|---|
| 앱 | `LogFilter.app` 더블클릭 | 앱이 있는 폴더의 `LogFilter log/` (예: `~/Desktop/LogFilter log/`) | `~/Library/Application Support/LogFilter/` |
| jar 직접 | `java -jar LogFilter_3.0.1.jar` | jar 가 있는 폴더의 `log/` | 실행한 폴더 |

- 로그 저장 위치는 실행한 폴더가 아니라 jar 위치로 정해집니다. 폴더가 없으면 자동으로 만듭니다.
- 앱은 jar 를 `Contents/Resources/LogFilter.jar` 에 담고 있습니다. 로그를 앱 바깥에 두므로 앱을 통째로 바꿔도 로그는 남습니다.
- 앱 위치가 데스크톱·문서 폴더면 처음 저장할 때 macOS 가 폴더 접근 허용을 물을 수 있습니다. 허용해야 저장됩니다.
- 로그 파일 이름: `LogFilter_android_yyyyMMdd_HHmmss.txt`, `LogFilter_ios_yyyyMMdd_HHmmss.txt`. 받은 내용이 없으면(0바이트) 파일을 지웁니다.

## 기기 선택과 실시간 로그

- **기기 선택 상자**: 위쪽에서 Android / iOS 를 고르고, 아래 목록에서 기기를 고릅니다. `Refresh` 로 다시 찾습니다.
  - Android 는 기기에 설정된 이름(없으면 모델명), 에뮬레이터는 AVD 이름, iOS 는 기기 이름으로 보입니다.
  - 아이콘으로 폰·태블릿·워치·TV·차량과 무선 연결을 구분합니다. 연결됨은 초록, `offline`·`unauthorized` 등은 주황입니다.
  - 에뮬레이터는 `~/.android/avd` 설정을 읽어 종류와 API 레벨을 표시합니다.
- **기기를 고르지 않고 Run**: 연결된 기기가 하나면 그 기기로, 여러 대면 선택 상자를 엽니다.
- **툴바**: Run / Pause / Stop / Clear
- **Cmd (Android 전용)**: `LogFilterCmd.ini` 에 적힌 명령 중 하나로 받습니다. 기본은 `logcat -v threadtime`, `logcat -v time`, radio·events 버퍼, `logcat -c`(버퍼 비우기), `cat /proc/kmsg` 입니다.
- **adb / idevicesyslog 찾기**: 설정의 Path(여러 개면 `;` 로 구분)에 없으면 `ANDROID_HOME`, `~/Library/Android/sdk/platform-tools`, `/opt/homebrew/bin`, `/usr/local/bin`, `PATH` 순으로 찾습니다.
- **iOS 준비**: `idevicesyslog`(libimobiledevice)가 필요합니다. `install_libimobiledevice.sh` 참고. 네트워크로 연결된 iOS 기기도 지원합니다.
- **iOS 한글·이모지**: `idevicesyslog` 가 깨뜨려 보내는 글자를 화면에서는 원래 글자로 복원합니다. 필터도 복원된 글자 기준이라 한글로 거를 수 있습니다. 저장 파일에는 받은 그대로 기록됩니다.
- **실시간 따라가기**: 맨 아래에 있으면 새 로그를 따라갑니다. 위로 스크롤하거나 중간 줄을 누르면 멈추고, 아래 가운데의 `↓ Latest` 버튼을 누르면 다시 따라갑니다.
- 실시간으로 받을 때는 줄마다 받은 시각(밀리초)을 표시합니다.

## 로그 파일 열기

- **File → Open File...** (`Alt+O`), 툴바의 `Open`, 또는 창에 파일을 끌어다 놓기
- **File → 최근 파일**: 최근에 연 파일 10개
- **File → Open in New Window** (`Alt+N`): 새 창을 하나 더 엽니다.
- **File → Show in Finder**: 받은 로그 저장 폴더를 엽니다.

## 필터

`Filters` 버튼으로 접고 폅니다. 접혀 있으면 `Filters (2)` 처럼 걸려 있는 필터 수가 보입니다.

| 칸 | 동작 |
|---|---|
| Find | 포함된 줄만 보이고, 찾은 글자를 강조 표시 |
| Remove | 포함된 줄을 숨김 |
| Tag / Tag remove | 태그로 보이기 / 숨기기 |
| Pid / Tid | 프로세스 / 스레드 번호로 보이기 |

- 칸마다 체크로 켜고 끌 수 있습니다.
- 한 칸 안에서 `|` 는 OR, `&` 는 AND 이고 `&` 가 먼저 묶입니다. 예: `MQTT&connect|Crash` → (MQTT 와 connect 둘 다 포함) 또는 (Crash 포함). `&` 글자 자체는 검색할 수 없습니다.
- 대소문자를 구분하지 않습니다.
- **레벨 필터**: Android 는 Verbose / Debug / Info / Warn / Error / Fatal 6개, iOS 는 Notice / Fault / Error 3개 버튼입니다. 버튼 색은 그 레벨의 글자색과 같습니다.
- 표의 태그 목록에서 태그를 골라 거를 수도 있습니다.

## 표 보기

- 컬럼 표시 여부와 너비를 바꿀 수 있습니다. Message 칸은 마우스를 올리면 전체 내용이 툴팁으로 보입니다.
- 레벨별 글자색은 `LogFilterColor.ini` 로 정합니다.
- 설정(`…` 버튼): Path, 글꼴과 크기(기본 Menlo 12), 인코딩, 컬럼 표시, Cmd, Goto(줄 번호로 이동)

## 북마크

- 줄을 더블클릭하거나 `Ctrl+F2` 로 표시/해제합니다. 줄 번호 앞에 파란 점이 찍히고 왼쪽 막대에 위치가 표시됩니다.
- `F2` 이전 북마크, `F3` 다음 북마크
- `Bookmarks (3)` 버튼으로 오른쪽 목록 패널을 엽니다. 항목을 누르면 그 줄로 이동하고, `×` 로 해제합니다. 위쪽에 이전 / 다음 / 전체 해제 버튼이 있습니다.
- 필터로 숨겨진 줄로는 이동하지 않고 상태줄에 알려 줍니다.
- 북마크는 저장되지 않습니다. Clear 하거나 다시 켜면 사라집니다.

## 단축키

| 키 | 동작 |
|---|---|
| `Alt+O` | 파일 열기 |
| `Alt+N` | 새 창 |
| `Ctrl+F` | Find 칸으로 이동 |
| `Ctrl+C` | 선택한 줄 복사 |
| `Home` / `End` | 첫 줄 / 마지막 줄 |
| `Ctrl+F2` | 북마크 표시/해제 |
| `F2` / `F3` | 이전 / 다음 북마크 |

## 설정 저장

종료할 때(Cmd+Q 포함) 저장하고 다음 실행 때 복원합니다.

- 필터 입력값과 칸별 체크, 레벨 체크(Android / iOS 따로)
- 컬럼 너비와 표시 여부
- 글꼴, 인코딩, Cmd 선택
- Filters / 설정 / Bookmarks 패널의 열림 상태

| 파일 | 내용 |
|---|---|
| `LogFilter.ini` | 위 설정 값 |
| `LogFilterCmd.ini` | Android Cmd 목록 |
| `LogFilterColor.ini` | 레벨별 글자색 |
| `RecentFile.ini` | 최근 파일 목록 |

## 빌드

`ClassTaster.java` 와 `IndicatorPanel.java` 는 EUC-KR, 나머지는 UTF-8 입니다. 임시 폴더에 UTF-8 로 바꾼 복사본을 만들어 컴파일하고, 앱 안의 jar 까지 교체합니다.

```bash
cd ~/Documents/LogFilter
V=3.0.1
T=$(mktemp -d) && mkdir -p $T/src $T/build
for f in src/*.java; do
  if iconv -f UTF-8 -t UTF-8 $f >/dev/null 2>&1; then cp $f $T/src/; else iconv -f EUC-KR -t UTF-8 $f > $T/src/$(basename $f); fi
done
printf 'Manifest-Version: 1.0\nMain-Class: LogFilterMain\nClass-Path: .\n' > $T/manifest.txt
javac --release 8 -encoding UTF-8 -nowarn -d $T/build $T/src/*.java \
  && jar cfm LogFilter_$V.jar $T/manifest.txt -C $T/build . \
  && cp LogFilter_$V.jar ~/Desktop/LogFilter.app/Contents/Resources/LogFilter.jar
```

- 버전을 올릴 때는 `src/LogFilterMain.java` 의 `VERSION` 과 `addDesc` 변경 이력, 앱의 `Contents/Info.plist`(`CFBundleShortVersionString`, `CFBundleVersion`)를 함께 바꿉니다.
