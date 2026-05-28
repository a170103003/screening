# screening 詳細導覽（RESTful / Kafka / DDD 視角）

> 這份文件的目標不是只告訴你「這個模組有什麼」，而是要讓你在**不熟 DDD、也還沒把全部程式碼打開**的情況下，仍然能快速理解 `screening` 的整體設計、執行路徑、資料流、責任切分、重要設定與除錯方法。  
> 讀完這份文件，你應該已經接近「讀過整個模組的核心程式碼」。

---

## 目錄

1. [先講結論：`screening` 到底在做什麼？](#先講結論screening-到底在做什麼)
2. [模組地圖：哪些是 RESTful？哪些是 Kafka？](#模組地圖哪些是-restful哪些是-kafka)
3. [RESTful 與 Kafka 的核心差異](#restful-與-kafka-的核心差異)
4. [如果你不熟 DDD，先用這個方式理解](#如果你不熟-ddd先用這個方式理解)
5. [整體封包結構與責任分工](#整體封包結構與責任分工)
6. [RESTful 路線完整導覽](#restful-路線完整導覽)
7. [Kafka 路線完整導覽](#kafka-路線完整導覽)
8. [Kafka 入境流程：一步一步發生什麼事](#kafka-入境流程一步一步發生什麼事)
9. [Kafka 出境流程：一步一步發生什麼事](#kafka-出境流程一步一步發生什麼事)
10. [Kafka 每個 class 在做什麼](#kafka-每個-class-在做什麼)
11. [Kafka 會寫哪些資料表](#kafka-會寫哪些資料表)
12. [輸入 / 輸出 JSON 長什麼樣子](#輸入--輸出-json-長什麼樣子)
13. [Topic、message key、設定值重點](#topicmessage-key設定值重點)
14. [目前 log 能看什麼、怎麼查問題](#目前-log-能看什麼怎麼查問題)
15. [Kafka 測試網頁怎麼用](#kafka-測試網頁怎麼用)
16. [常見誤解與重要提醒](#常見誤解與重要提醒)
17. [建議閱讀順序](#建議閱讀順序)
18. [交易式寫入（2026-05 新增）](#交易式寫入2026-05-新增)

---

## 先講結論：`screening` 到底在做什麼？

`screening` 目前其實有 **兩條主要路線**：

### 1) RESTful 相容路線
- 對外提供 `/api/v1/prechecks/*/compat` API。
- 主要用途是：**把舊 PreCheck / NIA SOAP 能力包成 REST API**。
- 這條路線的特徵是：
  - 呼叫者送 HTTP request
  - `screening` 立刻同步呼叫 legacy SOAP
  - 直接把 response 回傳給呼叫者
  - **不負責 Kafka topic 編排，也不負責大量資料表落地**

### 2) Kafka 業務編排路線
- 消費 inbound topic：`apnr.passenger.versioned.iapi`
- 處理完成後送 outbound topic：`apnr.screening.complete.iapi`
- 主要用途是：**把一筆乘客事件跑完整個 screening 流程，並把過程結果落地到多個 APP 既有資料表**。
- 這條路線的特徵是：
  - 呼叫者不是 HTTP client，而是 Kafka producer
  - `screening` 收到事件後，會進行業務編排（orchestration）
  - 會依入境 / 出境走不同服務
  - 會寫入多張資料表
  - 最後再送出一筆 `ScreeningCompletedEvent`

一句話總結：

> **RESTful 路線是「把舊功能包成 API」；Kafka 路線是「把一筆乘客事件跑成完整業務流程」。**

---

## 模組地圖：哪些是 RESTful？哪些是 Kafka？

`src/main/java/com/mitac/screening` 下可分成三塊：

### A. 啟動層
- `com.mitac.screening.ScreeningApplication`
- `com.mitac.screening.ServletInitializer`

### B. RESTful / PreCheck 相容層
- `com.mitac.screening.precheck.*`

### C. Kafka 業務流層
- `com.mitac.screening.kafka.*`

可用下面的方式記：

```text
screening
├─ precheck  -> 對外 REST API + DDD/Port/Adapter 結構
└─ kafka     -> 事件驅動的 screening 業務編排
```

---

## RESTful 與 Kafka 的核心差異

| 面向 | RESTful 路線 | Kafka 路線 |
|---|---|---|
| 入口 | HTTP POST | Kafka consumer |
| 入口 class | `PrecheckCompatController` | `PassengerEventListener` |
| 請求模型 | `*CompatRequest` | `PassengerVersionedEvent` |
| 回傳方式 | 直接同步回 HTTP response | 非同步送 `ScreeningCompletedEvent` 到 Kafka |
| 是否編排完整 screening 流程 | 否 | 是 |
| 是否寫大量資料表 | 否（核心是 SOAP 相容轉發） | 是 |
| 是否有入/出境完整業務分支 | 僅提供單點 API | 有完整 entry / exit orchestrator |
| DDD 使用程度 | 明顯（controller -> use case -> port -> adapter） | 部分使用（orchestrator 直接協調多 service） |
| 呼叫 legacy SOAP | 有 | 有，透過 `PrecheckCompatUseCase` |
| 回應時間觀點 | 使用者同步等待 | 事件非同步處理 |

### 最重要的概念差異

#### RESTful 像這樣：
```text
Client -> POST /api/v1/prechecks/entry-check/compat
       -> Controller
       -> UseCase
       -> Legacy SOAP Gateway
       -> SOAP response
       -> 直接回 Client
```

#### Kafka 像這樣：
```text
Producer -> topic(apnr.passenger.versioned.iapi)
         -> PassengerEventListener
         -> ScreeningOrchestrator
         -> 呼叫多個 precheck/accurate-match/DB persistence service
         -> 建立 ScreeningCompletedEvent
         -> topic(apnr.screening.complete.iapi)
```

所以：
- **RESTful 比較像 API façade**
- **Kafka 比較像業務流程引擎**

---

## 如果你不熟 DDD，先用這個方式理解

很多人一看到 `application.port.in / port.out / infrastructure / interfaces` 會卡住。  
其實你可以先不要把它想得太抽象，直接把它翻成下面這個白話版本：

| DDD 名詞 | 白話理解 |
|---|---|
| `interfaces.rest` | 對外 API 入口 |
| `application.port.in` | 系統承諾提供的功能清單 |
| `application.service` | 真正的用例協調者 |
| `application.port.out` | 對外部世界的需求介面 |
| `infrastructure.*` | 真正去呼叫外部系統的地方 |

以本模組為例：

### RESTful 路線白話版
```text
Controller 說：我收到 HTTP 請求了
UseCase 說：這功能由我定義與協調
LegacyWsPort 說：我只定義「要怎麼跟外部 SOAP 溝通」
LegacyWsAxisGateway 說：我來真的呼叫 Axis/SOAP
```

### Kafka 路線白話版
Kafka 這邊沒有完全照 DDD 分成很細，而是採用比較務實的做法：
- `PassengerEventListener` = Kafka 入口
- `ScreeningOrchestrator` = 總指揮
- 各 `*PersistenceService` = 落地寫表的執行單位
- `PrecheckCompatUseCase` = 內部借用 REST 那套用例能力，去打 legacy SOAP

你可以把 Kafka 部分想成：

```text
收到事件 -> 總指揮決定走哪條分支 -> 呼叫 SOAP -> 寫表 -> 發完成事件
```

這樣理解就足夠了。

---

## 整體封包結構與責任分工

### 啟動與掃描
- `ScreeningApplication`
  - `@SpringBootApplication`
  - `@ComponentScan(basePackages = {"com.mitac.screening", "com.mitac.PreCheck"})`
  - 代表除了 `screening` 自己的 bean，也會掃進 `com.mitac.PreCheck` 內的 legacy 相容元件

### RESTful 路線
- `precheck.interfaces.rest`
  - REST Controller / exception handler
- `precheck.application.port.in`
  - 對內 use-case interface
- `precheck.application.service`
  - 實作 use-case
- `precheck.application.port.out`
  - 定義如何呼叫 legacy WS
- `precheck.infrastructure.legacyws`
  - 真正的 Axis gateway

### Kafka 路線
- `kafka.config`
  - Kafka consumer / producer bean 設定
- `kafka.event`
  - inbound / outbound topic 的 payload model
- `kafka.listener`
  - Kafka consumer 入口
- `kafka.service`
  - orchestration、DB persistence、測試輔助
- `kafka.producer`
  - Kafka producer
- `kafka.controller`
  - Kafka 測試網頁的 REST backend
- `kafka.util`
  - 小型 mapping utility

---

## RESTful 路線完整導覽

### 1. 入口：`PrecheckCompatController`
檔案：`src/main/java/com/mitac/screening/precheck/interfaces/rest/PrecheckCompatController.java`

它提供以下 endpoint：

- `POST /api/v1/prechecks/entry-check/compat`
- `POST /api/v1/prechecks/exit-check/compat`
- `POST /api/v1/prechecks/accurate-match/compat`
- `POST /api/v1/prechecks/acc-match-out/compat`
- `POST /api/v1/prechecks/fz-match-out/compat`
- `POST /api/v1/prechecks/fuzzy-match/compat`
- `POST /api/v1/prechecks/txn-nia-check/compat`
- `POST /api/v1/prechecks/pre-check/compat`
- `POST /api/v1/prechecks/pre-fuzzy-match/compat`

#### Controller 做的事很單純
- 接 request
- 少量 event log
- 轉交給 `PrecheckCompatUseCase`
- 把結果包成 `ResponseEntity.ok(...)`

#### 它**不做**的事
- 不做 Kafka 編排
- 不做多資料表 persistence
- 不做白名單 / 黑名單業務整理
- 不做完成事件回送 Kafka

### 2. Use case：`PrecheckCompatUseCase`
這是一個 interface。  
你可以把它當成「RESTful 對內承諾的功能清單」。

它定義了：
- entryCheck
- exitCheck
- accurateMatch
- accMatchOut
- fzMatchOut
- fuzzyMatch
- txnNiaCheck
- preCheck
- preFuzzyMatch

### 3. Application Service：`PrecheckCompatApplicationService`
這一層幾乎是 pass-through：
- 實作 `PrecheckCompatUseCase`
- 內部把工作轉給 `LegacyWsPort`

重點是**這裡在 DDD 上扮演「應用服務」**，即使現在邏輯不重，仍保留未來擴充位置。

### 4. Outbound Port：`LegacyWsPort`
這是一個 interface，用來抽象：

> 「我要怎麼跟 legacy SOAP 溝通？」

它讓 application service 不直接綁死 Axis 實作。

### 5. Infrastructure Adapter：`LegacyWsAxisGateway`
這是實際的 SOAP adapter。

它內部依賴：
- `EntryCheckCompatService`
- `WebApisCompatService`

這兩個 class 位於 `com.mitac.PreCheck` 下面，是從舊相容服務搬來的核心。

#### RESTful 路線的執行本質
```text
HTTP request
-> PrecheckCompatController
-> PrecheckCompatApplicationService
-> LegacyWsAxisGateway
-> EntryCheckCompatService / WebApisCompatService
-> legacy SOAP
-> response
```

### 6. 例外處理：`ApiExceptionHandler`
統一處理：
- `MethodArgumentNotValidException`
- `ConstraintViolationException`
- `NoResourceFoundException`
- 一般 `Exception`

回傳 `PC400 / PC404 / PC500` 類型的錯誤 JSON。

---

## Kafka 路線完整導覽

Kafka 路線是本模組最重要、也最容易讓人迷路的地方。  
你可以先記下面這個總圖：

```text
apnr.passenger.versioned.iapi
    ↓
PassengerEventListener
    ↓
ScreeningOrchestrator
    ├─ precheckCompatUseCase.entryCheck / exitCheck
    ├─ precheckCompatUseCase.accurateMatch / accMatchOut / fzMatchOut
    ├─ ScreeningPersistenceTransactionService (@Transactional)
    │   ├─ AppLogPersistenceService
    │   ├─ AppLogRequestPersistenceService
    │   ├─ AppInspectLogHistoryPersistenceService
    │   ├─ AppSuspecterPersistenceService
    │   ├─ AppPersonInOutRecordUpdateService
    │   ├─ AppWsResultPersistenceService
    │   ├─ AppInspectHistoryPersistenceService
    │   └─ AppMultiCitizenPersistenceService (entry only)
    └─ PermitListStatusService
    ↓
ScreeningCompletedEvent
    ↓
apnr.screening.complete.iapi
```

### 這條路線的精髓
Kafka 這條路線不是只做「呼叫一個 SOAP 再回傳結果」，而是：

1. 收到乘客事件
2. 驗證必要欄位
3. 判斷入境 / 出境
4. 呼叫對應的 legacy screening service
5. 落地多張 APP 資料表
6. 組出 completion event
7. 發送到下一個 Kafka topic

所以它是**一條完整的事件編排鏈**。

---

## Kafka 入境流程：一步一步發生什麼事

以下對應核心檔案：`kafka/service/ScreeningOrchestrator.java`

### Step 0：事件進來
`PassengerEventListener.listenBatch(...)`
- 使用 batch listener
- 一批拿到多筆 `PassengerVersionedEvent`
- 每筆呼叫 `processSingleEvent(event)`

### Step 1：基本驗證
`PassengerEventListener.validateEvent(event)` 會檢查：
- `flightNo`
- `flightDate`
- `mainDocNo`
- `nationality`
- `passengerEnName`
- `dateOfBirth`

缺任一個就丟 `IllegalArgumentException`，該筆不進入編排。

### Step 2：開啟 SQL capture（測試網頁用）
`SqlAuditService.startCapture()`
- 如果你是用 Kafka 測試網頁送資料，後面每個 persistence service 的 SQL 都會被記錄下來
- 最後會存到 `KafkaTestResultStore`

### Step 3：進入 orchestrator
`ScreeningOrchestrator.orchestrateScreening(event)`
- 先把 inbound event 轉成 `EntryCheckCompatRequest`
- 依 `immigrationType` 判斷是 entry 還是 exit
- 入境走 `orchestrateEntry(...)`

### Step 4：呼叫 entryCheck
在 `orchestrateEntry(...)` 中：
- 先記錄 `entryCheckStart`
- 呼叫 `precheckCompatUseCase.entryCheck(gateRequest)`
- 再記錄 `entryCheckEnd`
- 從回傳值拿 `txn`
- 如果沒有 `txn` 直接視為流程失敗

### Step 5：呼叫 accurateMatch
接著做：
- `precheckCompatUseCase.accurateMatch(toAccurateMatchRequest(event, txn))`

### Step 6：進入交易式寫入（同一個 transaction boundary）
入境在拿到 `entryCheck` 與 `accurateMatch` 結果後，才呼叫：

- `ScreeningPersistenceTransactionService.persistEntryFlow(...)`

這個方法是 `@Transactional(transactionManager = "screeningPersistenceTxManager")`，
目標是「同一筆乘客事件的寫入要嘛全成功、要嘛全回滾」。

在同一個 transaction 內，會依序做：
- `AppLogPersistenceService`（寫 `AppLog`）
- `AppLogRequestPersistenceService`（EntryCheck + AccurateMatch）
- `AppInspectLogHistoryPersistenceService`（EntryCheck + Accurate）
- `AppSuspecterPersistenceService`（含 restrain/黑名單相關邏輯）
- `AppPersonInOutRecordUpdateService`
- `AppWsResultPersistenceService`
- `AppInspectHistoryPersistenceService`（含 white list 與 entry inspect 時間欄位）
- `AppMultiCitizenPersistenceService`（entry only）

`AppMultiCitizen` 的做法維持：
1. 先把該 `recordReference` 舊資料 soft-delete (`DeleteYN='Y'`)
2. 再 insert 新的 multi-citizen 資料

### Step 7：建立 `ScreeningCompletedEvent`
最後 `completed(...)` 會組出 outbound event：
- 航班資訊
- 主證號
- `immigrationType`
- `status=COMPLETED`
- `txn`
- `entryOrExitResponse`
- `accurateMatchResponse`
- `completedAt`
- `whiteListHit / whiteListSerialNo`
- `blackListHit / blackListSerialNo`

### Step 8：發送到完成 topic
`ScreeningEventProducer.publishScreeningResult(screeningResult)`
- topic: `apnr.screening.complete.iapi`

---

## Kafka 出境流程：一步一步發生什麼事

出境也是從 `PassengerEventListener` 進來，但進 `ScreeningOrchestrator.orchestrateExit(...)`。

### 與入境最大的不同
入境與出境最大差別在這裡：

| 項目 | 入境 | 出境 |
|---|---|---|
| gate check | `entryCheck` | `exitCheck` |
| 第二段比對 | `accurateMatch` | `accMatchOut` + `fzMatchOut` |
| multi-citizen | 有 | 無 |
| white list 查詢 | 有 | 無（固定 none） |
| black list | 視狀況查 | 仍可能查黑名單 |
| inspect start/end1 | 有 | 無 |

### 出境實際步驟
1. `exitCheck`
2. 呼叫 `accMatchOut`
3. 呼叫 `fzMatchOut`
4. 呼叫 `ScreeningPersistenceTransactionService.persistExitFlow(...)`（交易式寫入）
5. 寫 `AppLog`
6. 寫 `AppLogRequest`（ExitCheck / accMatchOut / fzMatchOut）
7. 寫 `AppInspectLogHistory`（DepartureCheck / AccurateOut / AccurateOutFz）
8. `AppSuspecterPersistenceService`
   - 可寫黑名單命中
   - 可寫 outbound restrain
9. 更新 `AppPersonInOutRecord`
10. 寫 `AppWsResult`
11. 寫 `AppInspectHistory`
12. 建立 `ScreeningCompletedEvent`
13. 發送到 `apnr.screening.complete.iapi`

### 出境 completion event 的重點
出境時：
- `accurateMatchResponse = null`
- `accMatchOutResponse != null`
- `fzMatchOutResponse != null`
- `whiteListHit = false`
- `whiteListSerialNo = null`
- `blackListHit` / `blackListSerialNo` 目前由 `PermitListStatusService` 決定，但其邏輯對 `entryFlow=false` 直接回傳 `none()`，因此目前 outbound event 中固定為未命中

> 注意：這表示「DB 內部的黑名單落地」和「completion event 上的 blackListHit 欄位」目前不是完全同一條邏輯來源。  
> DB 端黑名單寫入由 `AppSuspecterPersistenceService` / `isBlackOrWhite` 控制；outbound event 端則由 `PermitListStatusService.resolveListHitStatus(event, entryFlow)` 控制，且目前只在 entry flow 查詢。

這是目前實作上很值得知道的一個細節。

---

## Kafka 每個 class 在做什麼

這一節是讓你不必一個一個點檔案，也能知道 class 責任。

### `kafka/config/KafkaConfig`
責任：Kafka bean 設定。

提供：
- `ConsumerFactory<String, PassengerVersionedEvent>`
- `ConcurrentKafkaListenerContainerFactory`（單筆）
- `batchFactory`（批次）
- `ProducerFactory<String, ScreeningCompletedEvent>`
- `KafkaTemplate<String, ScreeningCompletedEvent>`
- `stringKafkaTemplate`（測試頁面發 raw JSON 用）

重點：
- consumer 是 batch mode
- producer 預設 topic 指向 `kafka.topic.screening-completed-event`

### `kafka/event/PassengerVersionedEvent`
責任：inbound topic payload model。

關鍵欄位包括：
- `flightNo`
- `flightDate`
- `mainDocNo`
- `mainDocType`
- `mainDocExpiryDate`
- `nationality`
- `passengerEnName`
- `passengerChnName`
- `gender`
- `dateOfBirth`
- `passengerType`
- `immigrationType`
- `departAirport`
- `arriveAirport`
- `portNo`
- `systemType`
- `terminalId`
- `terminalIp`
- `terminalTime`
- `userId`
- `pnrRecord`
- `recordReference`

### `kafka/event/ScreeningCompletedEvent`
責任：outbound topic payload model。

關鍵欄位包括：
- `eventId`
- `flightNo`
- `flightDate`
- `mainDocNo`
- `immigrationType`
- `status`
- `txn`
- `entryOrExitResponse`
- `accurateMatchResponse`
- `accMatchOutResponse`
- `fzMatchOutResponse`
- `errorMessage`
- `whiteListHit`
- `whiteListSerialNo`
- `blackListHit`
- `blackListSerialNo`
- `completedAt`

### `kafka/listener/PassengerEventListener`
責任：Kafka consumer 入口。

做的事：
- 接 batch 訊息
- 逐筆驗證
- 呼叫 orchestrator
- 存測試結果（給 `KafkaTestResultStore`）
- 發 completion event

### `kafka/producer/ScreeningEventProducer`
責任：把 `ScreeningCompletedEvent` 發到 outbound topic。

特色：
- `message key = flightNo_flightDate_mainDocNo`
- 有同步方法與 async callback 版本
- 成功 / 失敗都有 log

### `kafka/service/ScreeningOrchestrator`
責任：Kafka 流程總指揮。

你可以把它當成整個 Kafka 路線最重要的檔案。  
它決定：
- 入境還是出境
- 呼叫哪些 compat service
- 何時進入交易式寫入
- 何時建立 outbound event

### `kafka/service/ScreeningPersistenceTransactionService`
責任：把 entry/exit 寫入流程包成單一 transaction boundary。

重點：
- `persistEntryFlow(...)` / `persistExitFlow(...)` 都是 `@Transactional`
- 任何一個寫入步驟拋出例外，整段寫入會 rollback
- log 會印 `[TX-PERSIST] ENTRY/EXIT begin` 與 `commit-ready`

### `kafka/config/ScreeningPersistenceTransactionConfig`
責任：提供交易用 `DataSource` 與 `screeningPersistenceTxManager`。

重點：
- `screeningPersistenceDataSource`
- `screeningPersistenceTxManager` (`DataSourceTransactionManager`)

### `kafka/service/ScreeningPersistenceException`
責任：統一標記 persistence 失敗，讓 transaction rollback。

### `AppLogPersistenceService`
責任：gate check 後寫 `AppLog`。

### `AppLogRequestPersistenceService`
責任：把 WS request / response、service URL、className 之類的資訊寫到 `AppLogRequest`。

### `AppInspectLogHistoryPersistenceService`
責任：寫 `AppInspectLogHistory`，偏向「每一步呼叫的稽核歷程」。

### `AppSuspecterPersistenceService`
責任：寫 `AppSuspecter`。

包含兩類資料：
1. 黑名單命中
2. restrain 命中（entry accurate restrain / outbound restrain）

它是目前 Kafka 路線裡最接近 Oneway suspecter 寫法的地方之一。

### `AppWsResultPersistenceService`
責任：寫 `AppWsResult`，把 gate response + 旅客欄位整理進去。

### `AppInspectHistoryPersistenceService`
責任：寫 `AppInspectHistory`，整合 inspect 觀點的核心落地結果。

這支 service 同時也負責：
- 判斷 suspect 與 inspect message id
- white list lookup（entry）
- white list 命中時寫 `AppPassengerPermitRecord`

### `AppMultiCitizenPersistenceService`
責任：入境 multi-citizen 命中時寫 `AppMultiCitizen`。

### `AppPassengerPermitRecordPersistenceService`
責任：黑 / 白名單命中時寫 `AppPassengerPermitRecord`。

### `AppPersonInOutRecordUpdateService`
責任：拿到 txn 後，更新既有 `AppPersonInOutRecord`。

### `PermitListStatusService`
責任：為 outbound event 查詢 white/black list 命中狀態。

注意：
- 它和 `AppInspectHistoryPersistenceService` / `AppSuspecterPersistenceService` 裡面的名單邏輯用途不同
- 它主要服務 **`ScreeningCompletedEvent` 的欄位填值**
- 目前 `entryFlow=false` 直接回 `none()`，所以出境 event 不顯示黑白名單命中

### `SqlAuditService`
責任：讓 Kafka 測試頁能收集 SQL。
- 用 `ThreadLocal<List<String>>` 收集當前執行緒的 SQL 字串
- 每個 persistence service 在 `executeUpdate()` 前可呼叫它

### `KafkaTestResultStore`
責任：讓 Kafka 測試頁可以用 `recordReference` 查到：
- `ScreeningCompletedEvent`
- 執行過的 SQL 清單

### `KafkaTestController`
責任：Kafka 測試網頁後端 API。
- `POST /api/kafka-test/send`
- `GET /api/kafka-test/result/{recordReference}`

---

## Kafka 會寫哪些資料表

依目前程式碼，Kafka 路線主要會涉及下列表：

| 資料表 | 主要 service | 說明 |
|---|---|---|
| `AppLog` | `AppLogPersistenceService` | gate check 後的主 log |
| `AppLogRequest` | `AppLogRequestPersistenceService` | 每次 WS request/response 稽核 |
| `AppInspectLogHistory` | `AppInspectLogHistoryPersistenceService` | inspect 類型歷程 |
| `AppSuspecter` | `AppSuspecterPersistenceService` | restrain / 黑名單命中 |
| `AppWsResult` | `AppWsResultPersistenceService` | gate response 結果整理 |
| `AppInspectHistory` | `AppInspectHistoryPersistenceService` | inspect 主歷史 |
| `AppMultiCitizen` | `AppMultiCitizenPersistenceService` | 多重國籍（entry only） |
| `AppPassengerPermitRecord` | `AppPassengerPermitRecordPersistenceService` | 黑白名單命中紀錄 |
| `AppPersonInOutRecord` | `AppPersonInOutRecordUpdateService` | 更新 txn / DocNumber / UpdateDate |

### 額外被查詢但不是主要 insert 目標的表
- `ApsFlightScheduleMaintain`
- `AppItinerary`
- `AppPassengerPermit`
- `code`
- `AppModifyInspectHistory`

這些通常用來：
- 補 flight schedule time
- 補 itinerary id
- 查 black/white permit 命中
- 國碼轉換
- 調整 inspect return value

---

## 輸入 / 輸出 JSON 長什麼樣子

## 1. Kafka inbound：`PassengerVersionedEvent`
來源 topic：`apnr.passenger.versioned.iapi`

範例：

```json
{
  "flightNo": "CI123",
  "flightDate": "20260527",
  "mainDocNo": "A12345678",
  "mainDocType": "P",
  "mainDocExpiryDate": "20301231",
  "nationality": "TWN",
  "passengerEnName": "WANG/XIAOMING",
  "passengerChnName": "王小明",
  "gender": "M",
  "dateOfBirth": "19900101",
  "passengerType": "ADT",
  "immigrationType": "1",
  "departAirport": "TPE",
  "arriveAirport": "NRT",
  "portNo": "1",
  "systemType": "USYS",
  "terminalId": "1",
  "terminalIp": "192.168.1.1",
  "terminalTime": "202605270800",
  "userId": "AGENT01",
  "pnrRecord": "",
  "recordReference": "RR123456"
}
```

## 2. Kafka outbound：`ScreeningCompletedEvent`
送往 topic：`apnr.screening.complete.iapi`

入境典型範例：

```json
{
  "eventId": "uuid",
  "flightNo": "CI123",
  "flightDate": "20260527",
  "mainDocNo": "A12345678",
  "immigrationType": "1",
  "status": "COMPLETED",
  "txn": "TXN-001",
  "entryOrExitResponse": { "rcode": "0000", "result": "00", "txn": "TXN-001" },
  "accurateMatchResponse": { "rcode": "0000", "result": "00", "txn": "TXN-001", "restrains": [], "multiCitizens": [] },
  "accMatchOutResponse": null,
  "fzMatchOutResponse": null,
  "whiteListHit": false,
  "whiteListSerialNo": null,
  "blackListHit": false,
  "blackListSerialNo": null,
  "errorMessage": null,
  "completedAt": "2026-05-27T10:00:00"
}
```

出境典型範例：

```json
{
  "eventId": "uuid",
  "flightNo": "BR289",
  "flightDate": "20260527",
  "mainDocNo": "P123456789",
  "immigrationType": "2",
  "status": "COMPLETED",
  "txn": "TXN-002",
  "entryOrExitResponse": { "rcode": "0000", "result": "00", "txn": "TXN-002" },
  "accurateMatchResponse": null,
  "accMatchOutResponse": { "rcode": "0000", "result": "00", "txn": "TXN-002", "restrains": [] },
  "fzMatchOutResponse": { "rcode": "0000", "result": "00", "txn": "TXN-002", "restrains": [] },
  "whiteListHit": false,
  "whiteListSerialNo": null,
  "blackListHit": false,
  "blackListSerialNo": null,
  "errorMessage": null,
  "completedAt": "2026-05-27T10:00:00"
}
```

失敗時：
- `status = FAILED`
- `errorMessage` 會有值
- 其他 response 欄位可能為 `null`

---

## Topic、message key、設定值重點

設定檔：`src/main/resources/application.properties`

### 目前 topic 設定
```properties
kafka.topic.passenger-versioned-event=apnr.passenger.versioned.iapi
kafka.topic.screening-completed-event=apnr.screening.complete.iapi
```

> 注意：目前實際設定是 **`versioned`**，不是 `apnr.passenger.version.iapi`。  
> 如果你外部系統送的是 `apnr.passenger.version.iapi`，那需要調整 property 或 producer 端 topic，否則 `screening` 不會收到。

### Kafka consumer 特性
```properties
spring.kafka.listener.type=batch
spring.kafka.listener.concurrency=3
spring.kafka.consumer.auto-offset-reset=earliest
```

代表：
- listener 是 batch mode
- 同時可有 3 個 consumer thread/container
- 新 group 會從 earliest 開始吃

### outbound message key
在 `ScreeningEventProducer.generateMessageKey(...)`：

```text
flightNo + '_' + flightDate + '_' + mainDocNo
```

用途：
- 讓同一旅客/航班主線的訊息更容易保持分區內順序

### JDBC persistence 開關
```properties
screening.persistence.app-log.enabled=true
screening.persistence.app-log-request.enabled=true
screening.persistence.app-suspecter.enabled=true
screening.persistence.app-multi-citizen.enabled=true
screening.persistence.app-passenger-permit-record.enabled=true
screening.persistence.app-person-in-out-record-update.enabled=true
screening.persistence.app-ws-result.enabled=true
screening.persistence.app-inspect-history.enabled=true
screening.persistence.app-inspect-log-history.enabled=true
screening.persistence.jdbc.url=
screening.persistence.jdbc.username=
screening.persistence.jdbc.password=
screening.persistence.jdbc.driver-class-name=
```

重點：
- 各 service 都有獨立 enable flag
- 但 JDBC URL/帳號密碼是共用的
- transaction manager 也使用同一組 `screening.persistence.jdbc.*` 參數
- 若 JDBC URL 空白，寫入流程通常會在建立連線時失敗並由交易層回滾

---

## 目前 log 能看什麼、怎麼查問題

這是實務上非常重要的一段。

### Kafka 入口 log
`PassengerEventListener`
- 收到 batch 數量
- 每筆 event 的基本識別資訊
- 發布結果成功 / 失敗
- 驗證失敗 / 例外

### Orchestrator log
`ScreeningOrchestrator`
目前已補過較完整的流程 log，可看到：
- ENTRY / EXIT flow start
- `entryCheck` / `exitCheck` 結果
- `accurateMatch` / `accMatchOut` / `fzMatchOut` 結果
- rcode 非 `0000` 的 warning
- flow complete
- 最外層 orchestration error

### Transaction log（新增）
`ScreeningPersistenceTransactionService`
- `[TX-PERSIST] ENTRY begin / EXIT begin`
- `[TX-PERSIST] ... commit-ready`
- 搭配 persistence error，可快速判斷是否在同一筆交易內中斷

### Persistence log
每支 persistence service 目前都有：
- JDBC URL 空白的 skip warn
- 找不到 key row（如 FlightId / InOutRecordId）的 skip warn
- `affected != 1` 的 warn
- 成功 insert/update 的 info/debug
- SQL 失敗的 error

### 名單相關 log
目前也能看到：
- white list hit
- black list hit
- permit-list match / no match

### Producer log
`ScreeningEventProducer`
- 成功 publish 會印 topic / partition / offset / eventId
- 失敗會有 error

### 實務查問題建議順序

#### Case 1：根本沒處理到
先查：
1. Kafka topic 名稱是否正確
2. consumer group 是否有吃到資料
3. `PassengerEventListener` 是否有 `Processing iapi passenger event...`

#### Case 2：有收到，但流程失敗
查：
1. `ScreeningOrchestrator` 的 error log
2. 是否出現 `entry/exit-check did not return txn`
3. legacy SOAP 回傳的 `rcode` / `result`

#### Case 3：完成了，但資料表沒寫
查：
1. `screening.persistence.jdbc.url` 是否有設定
2. 各 persistence enabled flag 是否為 `true`
3. 是否有 `Skip ... because InOutRecordId/FlightId not found`
4. 是否有 SQL exception

#### Case 4：completion event 沒送出去
查：
1. `ScreeningEventProducer` error
2. Kafka broker 連線
3. outbound topic 名稱

---

## Kafka 測試網頁怎麼用

目前模組內已增加一個 Kafka 測試頁：

- 靜態頁面：`src/main/resources/static/kafka-test.html`
- 後端 API：`kafka/controller/KafkaTestController.java`

### 目的
讓你可以不用額外寫 producer，就直接：
1. 在網頁貼一筆 `PassengerVersionedEvent` JSON
2. 發送到 inbound topic
3. 等流程完成
4. 在頁面上看到：
   - `ScreeningCompletedEvent`
   - 實際執行過的 `INSERT / UPDATE SQL`

### 後端 API
- `POST /api/kafka-test/send`
- `GET /api/kafka-test/result/{recordReference}`

### 結果來源
- `SqlAuditService` 收集 SQL
- `KafkaTestResultStore` 依 `recordReference` 暫存結果

### 限制
- SQL 只有在 JDBC 有啟用且 DB 可連時才會出現
- `recordReference` 必須有值，否則頁面無法回查
- 結果目前存在記憶體，TTL 約 5 分鐘

---

## 常見誤解與重要提醒

### 1. RESTful 和 Kafka 不是兩個互不相關的模組
不是。  
Kafka 內部其實直接重用 `PrecheckCompatUseCase` 去打 legacy screening service。

也就是說：
- RESTful 是對外暴露 compat service
- Kafka 是對內重用 compat service 當流程中的一站

### 2. Kafka 不是完整照 DDD 分層
是的。  
RESTful 的 `precheck` package 比較明顯是 DDD/Hexagonal 的切法；Kafka package 比較偏「務實 orchestrator + persistence services」。

所以不要硬套所有 DDD 名詞。  
看 Kafka 時，最有效的方法是直接用「總指揮 + 各執行單位」理解。

### 3. `ScreeningCompletedEvent` 的黑白名單欄位，不等於所有內部名單落地結果
這點很重要。  
event 上的欄位是 `PermitListStatusService` 算的；DB 內部黑白名單落地可能由別支 service 觸發。

### 4. topic 名稱要看 `application.properties`
不要只看需求文件口語描述。  
目前實作上 inbound 是：
- `apnr.passenger.versioned.iapi`

不是：
- `apnr.passenger.version.iapi`

### 5. 沒有 DLQ / retry orchestration policy 的完整業務保障
目前 `PassengerEventListener` 在 exception 時主要是 log，程式碼內有註解 `Could publish to DLQ here if configured`。  
代表目前這部分還不是完整的失敗重試設計。

### 6. Batch listener 不代表一批一起交易成功/失敗
雖然 listener 是 batch 模式，但 `processSingleEvent(event)` 是逐筆處理。  
所以實際觀念應該還是「每筆乘客事件各自跑一條流程」。

### 7. 交易邊界是「單筆事件內的多表寫入」，不是整批 Kafka 訊息
目前是每一筆 `PassengerVersionedEvent` 進入一次 `@Transactional` 寫入。  
不會把同一批次中的多筆乘客合併成一個跨事件交易。

---

## 建議閱讀順序

如果你接下來真的要進程式碼，建議照這個順序：

### 第一輪：先抓總體
1. `README.md`
2. `application.properties`
3. `ScreeningApplication.java`
4. 本文件

### 第二輪：看 RESTful 骨架
1. `PrecheckCompatController`
2. `PrecheckCompatUseCase`
3. `PrecheckCompatApplicationService`
4. `LegacyWsPort`
5. `LegacyWsAxisGateway`
6. `ApiExceptionHandler`

### 第三輪：看 Kafka 主線
1. `PassengerVersionedEvent`
2. `ScreeningCompletedEvent`
3. `PassengerEventListener`
4. `ScreeningOrchestrator`
5. `ScreeningPersistenceTransactionService`
6. `ScreeningEventProducer`
7. `KafkaConfig`

### 第四輪：看落地寫表
1. `AppLogPersistenceService`
2. `AppLogRequestPersistenceService`
3. `AppInspectLogHistoryPersistenceService`
4. `AppWsResultPersistenceService`
5. `AppInspectHistoryPersistenceService`
6. `AppSuspecterPersistenceService`
7. `AppPassengerPermitRecordPersistenceService`
8. `AppPersonInOutRecordUpdateService`
9. `AppMultiCitizenPersistenceService`
10. `PermitListStatusService`

### 第四點五輪：看交易設定與測試
1. `ScreeningPersistenceTransactionConfig`
2. `ScreeningPersistenceException`
3. `ScreeningPersistenceTransactionServiceTest`

---

## 交易式寫入（2026-05 新增）

這次調整的核心目標是：

> **同一筆乘客事件，如果中間任何一張表寫失敗，就不要留下部分成功資料。**

### 主要設計
- `ScreeningOrchestrator` 不再直接逐支呼叫所有 persistence service
- 改由 `ScreeningPersistenceTransactionService` 統一包 entry/exit 寫入
- 使用 `@Transactional(rollbackFor = Exception.class)`
- 各 persistence service 在 DB 例外時拋 `ScreeningPersistenceException`

### 實作重點
- 使用 `ScreeningPersistenceTransactionConfig` 提供 `screeningPersistenceTxManager`
- 寫入 service 改成使用 transaction-aware 連線（同一筆交易可共享）
- 保留原本 SQL audit 與既有寫表邏輯，主要是把交易邊界拉高到流程層

### 測試
- `ScreeningPersistenceTransactionServiceTest`
  - 驗證其中一個寫入步驟失敗時，後續步驟不再執行（rollback 模板）
- `ScreeningOrchestratorFlowTest`
  - 驗證 orchestrator 改為委派交易 service

### 第五輪：看測試 / 輔助
1. `KafkaTestController`
2. `SqlAuditService`
3. `KafkaTestResultStore`
4. `static/kafka-test.html`

---

## 最後的總結

如果只記三句話，請記這三句：

1. **RESTful 路線是對外 API façade；Kafka 路線是完整業務編排。**
2. **Kafka 的真正核心在 `PassengerEventListener -> ScreeningOrchestrator -> 多個 persistence service -> ScreeningEventProducer`。**
3. **要懂 Kafka，不必先懂所有 DDD 名詞；先把它看成「收到事件後，由總指揮串起 SOAP 呼叫、資料表落地與完成事件回送」就夠了。**

如果你後續還要更進一步，我最建議下一步是做這三件事：
- 先用 `kafka-test.html` 實跑一筆入境與一筆出境
- 對照 `ScreeningCompletedEvent` 與 SQL 清單看差異
- 再回頭打開 `ScreeningOrchestrator.java`，你會突然變得很好讀
