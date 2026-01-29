# Task 開發指引（給 AI 的精準規範）

> 目的：協助 AI 依據既有 Task 設計準則，快速、穩定地建立新 Task，產出一致且可維護的程式碼。

---

## 目錄

- 核心觀念
- 檔名、套件與路由規範
- 類別骨架（程式碼片段）
- 方法語意與實作準則
- 設計範式（以 MFXHM001_010 為範例心智模型）
- 資料物件（RQ/RS/BO）約定
- 例外與日誌
- 效能與可維護性
- 安全與相依
- 開發檢查清單（Checklist）
- 測試建議
- 常見錯誤
- 命名與風格補充
- 延伸模板：幣別清單抽取（程式碼片段）
- 結語

---

## 核心觀念

- **基底類別**: `ChannelBaseTask<RQ, RS>`（強制）：覆寫 `validate()`、`handle()`、`getRqDataType()`、`getRsDataType()`。
- **路由與中控**: 以 `@TaskController(path, tagName, description)` 宣告 Task 的對外路由、識別與說明。
- **單一職責**: Task 只負責「組合前端需要的資料」與「流程協作」，不寫商業邏輯；商業邏輯放在 `service`/`port`。
- **依賴注入**: 以建構子注入 `final` 欄位（Lombok `@RequiredArgsConstructor`）。
- **錯誤模型**: 僅拋出 `ActionException`；驗證錯誤寫入 `errorFieldMap` 或拋出例外。
- **資料最小化**: `RS` 僅輸出前端必要欄位；格式化顯示欄位與原始數值分離（例如：金額字串 vs `BigDecimal`）。

---

## 檔名、套件與路由規範

- **檔名**: `{{TXNCODE}}_{{STEP}}.java`，例如：`MFXHM001_010.java`。
- **套件**: `com.cathaybk.cubeapp.channel.{channel}.txn.{domain}.{txcode}.{subpath}.task`
  - 範例：`com.cathaybk.cubeapp.channel.tf.txn.mfx.mfxhm001.task`
- **路由**: `@TaskController(path = "/{TXNCODE}/{STEP}", tagName = "{TXNCODE}_{STEP}", description = "...")`
  - 範例：`/MFXHM001/010`、`tagName = "MFXHM001_010"`

---

## 類別骨架（程式碼片段）

```java
@Slf4j
@RequiredArgsConstructor
@TaskController(path = "/TXNCODE/STEP", tagName = "TXNCODE_STEP", description = "功能描述")
public class TXNCODE_STEP extends ChannelBaseTask<TXNCODE_STEP_Rq, TXNCODE_STEP_Rs> {

    // 以建構子注入的 service/port，皆為 final
    private final SomeDomainService someDomainService;
    private final SomePort somePort;
    private final UserService userService;

    @Override
    public void validate(TXNCODE_STEP_Rq rq, Map<String, String> errorFieldMap) throws ActionException {
        // 1) 基礎必填檢核 -> errorFieldMap.put("field", "message");
        // 2) 規範性/商業規則 -> 不通過可直接 throw new ActionException("...")
        // 3) 不進行 IO 或外部呼叫（驗證階段純粹且可快速）
    }

    @Override
    public TXNCODE_STEP_Rs handle(TXNCODE_STEP_Rq rq) throws ActionException {
        // 1) 依需求處理 session/快取重整（例如：旗標型 rq.isRefreshXxx()）
        // 2) 呼叫 service/port 取得資料集合
        // 3) 聚合與轉換為前端所需結構（最小必要資料）
        // 4) 數字/金額：保留 BigDecimal + 顯示字串兩種欄位
        // 5) 排序、去重、彙總等放在 utils/service，Task 僅協作
        // 6) 例外狀況 -> throw new ActionException("...")

        TXNCODE_STEP_Rs rs = new TXNCODE_STEP_Rs();
        // rs.set... 組裝回應
        return rs;
    }

    @Override
    public Class<TXNCODE_STEP_Rq> getRqDataType() { return TXNCODE_STEP_Rq.class; }
    @Override
    public Class<TXNCODE_STEP_Rs> getRsDataType() { return TXNCODE_STEP_Rs.class; }
}
```

---

## 方法語意與實作準則

### validate(rq, errorFieldMap)

- 僅做同步、純計算的檢核，不呼叫外部系統。
- 典型檢核：必填、格式、互斥欄位、範圍、狀態切換合法性。
- 錯誤處理：
  - 可收集多個欄位錯誤放入 `errorFieldMap`，交由框架統一回傳。
  - 嚴重錯誤直接 `throw new ActionException("...")`。

### handle(rq)

- 以 `service`/`port` 進行資料取得與編排；Task 層不寫業務規則。
- 只回傳前端需要的欄位；避免洩漏內部 `BO/Entity`。
- 針對金額：
  - 原始數值：`BigDecimal`（用於運算、彙總）
  - 顯示字串：`ConvertUtils.bigDecimal2Str(value, value.scale())`
- 排序/彙總：使用共用 `utils` 或 `IBUtils.sort(objList, "sortField", asc)`。
- 早返回（early return）以簡化分支，例如偵測到已開戶即返回。

---

## 設計範式（以 MFXHM001_010 為範例心智模型）

- **Session 重整**: 若 `rq.isRefreshAccountInfo()`，呼叫 `fxService.clearUserFxAccountSession()`。
- **資料來源分層**: 透過 `FxHomepageService` 組成 `AccountInfo` 清單（而非直接在 Task 處理明細）。
- **彙總邏輯**: 使用 `FxHomepageUtils.calculateTotalAmtAsTwd(accountInfos)` 計算活存/定存台幣總額，並加總為 `totAmtAsTWD`。
- **格式化輸出**: `rs.setDisplayTotAmtAsTWD(ConvertUtils.bigDecimal2Str(totAmtAsTWD, totAmtAsTWD.scale()))`。
- **排序與字典**: 以 `IBUtils.sort(..., "sortTotAmtAsTWD", true)` 排序，
  再抽取 `ccyCode` 唯一清單，呼叫 `fxService.setCcyCodeList(ccyList)`。
- **狀態短路**: 若已有外幣活存帳號（`fxService.getFxOriCurrentAccounts()` 非空），直接回傳 `ODAStatus.OPENED`。
- **資格檢核**: 無帳號時，先 `openFxAccountValidationEngine.canOpenFxAccount()`。
  - 若可開：查詢 `AccountPort.queryDigitalAccountTempInfo(uid, birthdayISO)` 取得申請狀態，
    轉為 `ODAStatus`，必要時補 `openDateTime`、`progressContent`。
  - 否則：`ODAStatus.CAN_NOT_OPEN`。

---

## 資料物件（RQ/RS/BO）約定

- **命名**: `{{TXNCODE}}_{{STEP}}_Rq` 與 `{{TXNCODE}}_{{STEP}}_Rs`。
- **輸出最小化**: 僅含前端畫面需要欄位，避免回傳整個 `BO`。
- **顯示欄位**: 對應的顯示字串獨立欄位（例如金額），避免在前端重複格式化。
- **清單欄位順序**: 由 Task 統一排序，前端不再排序。

---

## 例外與日誌

- **例外**: 僅 `ActionException`；外部呼叫例外統一轉為 `ActionException`。
- **日誌**:
  - `log.debug` 用於計數與流程追蹤（避免敏感資訊）。
  - 不輸出身分證、帳號全碼、生日等敏感欄位。

---

## 效能與可維護性

- 避免 N+1 呼叫：將批次資料處理放在 `service`/`port`。
- `BigDecimal` 運算：維持 scale 一致，顯示與運算分離。
- Stream 操作：先 `map` 再 `distinct`，避免不必要的中間集合。
- 公用工具：重用 `FxHomepageUtils`、`IBUtils` 等，勿重造輪子。

---

## 安全與相依

- 使用 `UserService` 取得 `uid`、生日等必要資訊；不要信任 `RQ` 帶入的身分。
- Session/快取操作（例如 `fxService`）必須受控於旗標或情境條件。
- 與外部系統互動透過 `port`（例如 `AccountPort`），避免直接耦合。

---

## 開發檢查清單（Checklist）

- 類別與路由
  - [ ] 檔名、套件、`@TaskController` 皆符合規範
  - [ ] 使用 `@RequiredArgsConstructor` + `final` 依賴
- 驗證
  - [ ] `validate()` 僅做純檢核，不進行 IO
  - [ ] 重要錯誤以 `ActionException` 結束流程
- 處理流程
  - [ ] 需重整時清快取/Session
  - [ ] 透過 `service/port` 取得資料，不在 Task 層寫業務
  - [ ] 彙總/排序/格式化責任清楚
- 輸出
  - [ ] `RS` 僅含必要欄位
  - [ ] 金額同時提供 `BigDecimal` 與顯示字串
  - [ ] 清單順序固定（Task 端排序）
- 例外/日誌
  - [ ] 不洩漏敏感資訊
  - [ ] 例外轉為 `ActionException`

---

## 測試建議

- 單元測試情境
  - [ ] `isRefresh...` 旗標為真時，會呼叫清快取
  - [ ] 有帳戶時直接回傳 OPENED（早返回）
  - [ ] 無帳戶但可開戶流程：status 映射、進度資訊正確
  - [ ] 無帳戶且不可開戶：回傳 `CAN_NOT_OPEN`
  - [ ] 金額彙總與顯示字串一致
  - [ ] 幣別清單為去重且順序固定

---

## 常見錯誤

- 在 `validate()` 進行外部呼叫（違反純檢核）。
- 於 Task 層實作業務規則，導致重複與難以測試。
- 金額僅提供顯示字串，缺少原始 `BigDecimal`。
- 未排序或多處重複排序邏輯。
- 回傳 `BO/Entity` 原樣至前端（資料洩漏）。

---

## 命名與風格補充

- 旗標命名：`isRefreshXxx`、`needXxx`、`enableXxx`。
- 彙總欄位：`totAmtAsTWD`、`displayTotAmtAsTWD`（原始 vs 顯示）。
- 狀態枚舉：以 `Enum` 與轉換器方法（例如 `ODAStatus.convert...`）集中處理。

---

## 延伸模板：幣別清單抽取（程式碼片段）

```java
private List<String> getCcyCodeList(List<AccountInfo> acctInfos) {
    if (CollectionUtils.isEmpty(acctInfos)) return null; // 或回傳 Collections.emptyList()
    return acctInfos.stream()
        .flatMap(ai -> ai.getCurrInfos().stream())
        .map(CurrSummary::getCcyCode)
        .distinct()
        .collect(Collectors.toList());
}
```

---

## 結語

遵循上述規範可確保 Task 一致性與可維護性。AI 生成新 Task 時，務必套用「類別骨架 + 檢查清單 + 測試建議」，並將彙總/排序/狀態轉換交由共用 `service/utils` 處理，Task 僅負責協作與輸出最小必要資訊。
