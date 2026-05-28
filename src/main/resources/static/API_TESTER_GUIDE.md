# Screening PreCheck 相容 API 測試工具 - 使用指南

## 概述

Screening PreCheck 相容 API 測試工具是一個內置的網頁界面，允許你快速測試 Screening 模塊中的 9 個 PreCheck 相容 REST 端點，無需使用 Postman 或其他工具。

這些端點用於**維持與原有 PreCheck 服務的向後兼容性**，同時支持 DDD 架構和 Java 25 環境。

## 訪問方式

應用啟動後，在瀏覽器中訪問：

```
http://localhost:8080/api-tester.html
```

> 注意：根據你的 Spring Boot 配置，端口可能不同。預設為 8080。

## 功能特性

### 1. 端點選擇（Endpoint Selection）
- **位置**：左側面板頂部的下拉菜單
- **功能**：選擇要測試的 REST 端點
- **包括 9 個端點**：
  - `/api/v1/prechecks/entry-check/compat` - Entry Check 相容端點
  - `/api/v1/prechecks/exit-check/compat` - Exit Check 相容端點
  - `/api/v1/prechecks/accurate-match/compat` - Accurate Match 相容端點
  - `/api/v1/prechecks/acc-match-out/compat` - Acc Match Out 相容端點
  - `/api/v1/prechecks/fz-match-out/compat` - Fz Match Out 相容端點
  - `/api/v1/prechecks/fuzzy-match/compat` - Fuzzy Match 相容端點
  - `/api/v1/prechecks/txn-nia-check/compat` - Txn NIA Check ���容端點
  - `/api/v1/prechecks/pre-check/compat` - Pre Check 相容��點
  - `/api/v1/prechecks/pre-fuzzy-match/compat` - Pre Fuzzy Match 相容端點

### 2. 端點信息（Endpoint Information）
- **自動顯示**：選擇端點後自動更新
- **顯示內容**：
  - HTTP 方法（POST）
  - 完整 API 路徑
  - 端點說明和特殊參數說明

### 3. 請求體編輯（Request Body）
- **格式**：JSON 格式
- **功能**：
  - 自動填充範本數據
  - 可自由修改所有參數
  - 支持多行編輯
- **驗證**：自動檢查 JSON 語法

### 4. 操作按鈕

#### 📤 ���送請求 (Send Request)
- 驗證 JSON 格式
- 發送 HTTP POST 請求
- 顯示實時狀態（發送中/成功/失敗）
- 在右側面板即時顯示響應

#### 🗑️ 清除表單 (Clear Form)
- 清空所有輸入
- 清除響應結果
- 重置界面

#### 📋 複製 Request (Copy Request)
- 將當前 Request Body 複製到剪貼板
- 便于分享或保存

### 5. 響應顯示（Response Display）
- **右側面板**：實時顯示響應結果
- **格式**：
  - HTTP 狀態碼和說明
  - 格式化的 JSON 響應
  - 著色語法高亮
- **複製響應**：一鍵複製響應內容

## 使用流程

### 步驟 1：選擇端點
在左側下拉菜單選擇要測試的 API 端點。

### 步驟 2：選擇目標伺服器
- **本地（開��）**: `http://localhost:8080` - 用於本機開發測試
- **正式（生產）**: `http://168.203.20.244:8080` - 用於生產環境測試

### 步驟 3：修改請求參數（可選）
- 工具已預填充範本數據
- 根據需要修改參數值
- 確保 JSON 格式正確

### 步驟 4：發送請求
點擊「發送請求」按鈕，工具會：
1. 驗證 JSON 語法
2. 發送 HTTP POST 請求
3. 實時顯示請求狀態
4. 在右側面板顯示響應

### 步驟 5：查看結果
- 響應狀態碼顯示在最上方
- 完整的 JSON 響應顯示在下方
- 可點擊「複製響應」按鈕保存結果

## 參數說明

### gender（性別）
- `0` = M（男性）
- `1` = F（女性）
- `2` = X（其他）

### passengerType（旅客類型）
- `1` = FL（日本人）
- `2` = FM（台灣人）
- `3` = DDU（入國審査）
- `4` = DDT（再入国許可）

### immigrationType（移民類型）
- `1` = 入國
- `5` = 出國

### nationality（國籍）
- `TWN` = 台灣（會自動轉換為 ROC）
- `ROC` = 中華民國
- 其他國家代碼...

## 範本數據

每個端點都包含預設的範本數據，包括：
- 真實的航班信息格式
- 有效的日期格式（YYYYMMDDHHMMSS）
- 正確的參數類型和範圍

你可以基於這些範本進行修改和測試。

## DDD 架構說明

### API 層 → 應用層 → 基礎設施層

端點內部流程：
1. **REST 適配器** (`PrecheckCompatController`) - 接收 HTTP 請求
2. **應用服務** (`PrecheckCompatApplicationService`) - 編排業務邏輯
3. **出站埠** (`LegacyWsPort`) - 抽象化遺留 SOAP 服務調用
4. **基礎設施適配器** (`LegacyWsAxisGateway`) - 實現 SOAP 呼叫

### 向後兼容性

所有 9 個端點保持與原有 PreCheck 服務的完全相容：
- 請求/響應格式不變
- 錯誤代碼（PC400/PC404/PC500）保持相同
- 字段驗證規則保持相同

## 常見問題

### Q1: JSON 格式錯誤提示
**症狀**：看到「JSON 格式錯誤」提示

**解決**：
- 檢查是否有多餘的逗號
- 確保所有引號正確配對
- 使用編輯器的 JSON 驗證功能

### Q2: 跨域請求錯誤
**症狀**：看到 CORS 相關錯誤

**解決**：
- 確認應用已啟動
- 檢查訪問的是正確的 localhost 地址
- 應用已配置 CORS 支持

### Q3: 無法連接到端點
**症狀**：看到「請求錯誤：連接失敗」

**解決**：
- 確認 Screening 應用已正常啟動
- 檢查網絡連接
- 確認沒有防火牆阻止

### Q4: 端點針對遺留 SOAP 服務超時
**症狀**：請求長時間無響應

**解決**：
- 檢查 NIA ��留 SOAP 服務是否可達
- 確認網絡連接到 `legacy.ws.base-url` 的值
- 查看應用日誌確認 SOAP 呼叫錯誤

## 日誌記錄

所有請求和響應都會被記錄到應用日誌：
- 位置：`eventLogger`
- 日誌格式：`precheck.[endpoint-name].compat.req` 和 `.resp`
- 包含所有關鍵參數便于審計和調試

## 技術詳情

### 文件結構
```
src/main/resources/static/
├── api-tester.html              (HTML 頁面)
├── api-tester.js                (JavaScript 邏輯)
└── API_TESTER_GUIDE.md          (本使用指南)

src/main/java/com/mitac/screening/precheck/
├── interfaces/rest/
│   ├── PrecheckCompatController.java
│   └── ApiExceptionHandler.java
├── application/
│   ├── port/in/PrecheckCompatUseCase.java
│   ├── port/out/LegacyWsPort.java
│   └── service/PrecheckCompatApplicationService.java
└── infrastructure/
    └── legacyws/LegacyWsAxisGateway.java

src/main/resources/
└── application.properties        (legacy.ws.* 配置)
```

### 支持的瀏覽器
- Chrome 90+
- Firefox 88+
- Safari 14+
- Edge 90+

### Java 版本
- 最低版本：Java 21
- 推薦版本：Java 25

## 技巧和最佳實踐

1. **保存常用請求**：複製請求 JSON 到文本編輯器保存
2. **批量測試**：逐一測試不同的端點組合
3. **調試日誌**：查看應用日誌確認請求被正確接收
4. **監控性能**：觀察響應時間了解端點性能
5. **範本複用**：修改一個範本後保存，用于後續測試

## 未來計劃（Phase 2）

- **Kafka 集成**：訂閱 `apnr.passenger.versioned.iapi` 主題，發布至 `apnr.screening.completed.iapi`
- **事件流處理**：使用 DDD 領域事件與 Kafka 結合
- **幂等性設計**：確保重複消息被正確處理

---

**版本**：1.0.0  
**最後更新**：2026-05-26  
**模塊**：screening (Java 25 + Spring Boot 3.x + DDD + Kafka Phase 2計劃)
