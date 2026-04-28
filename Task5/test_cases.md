# Задание 5. Набор интеграционных и end-to-end тестов

## Интеграционные тесты

| Название | Тип | Компоненты | Предусловия |
|---|---|---|---|
| `testCreatePayment_Success` | Интеграционный | Payment Orchestrator, Zeebe | Zeebe запущен, BPMN-процесс задеплоен |
| `testCreatePayment_InvalidAmount` | Интеграционный | Payment Orchestrator, Zeebe | Zeebe запущен, BPMN-процесс задеплоен |
| `testDebitFunds_Success` | Интеграционный | Payment Orchestrator, Zeebe | Процесс запущен, платеж в статусе `PENDING` |
| `testDebitFunds_InsufficientBalance` | Интеграционный | Payment Orchestrator, Zeebe | Процесс запущен, на счете клиента недостаточно средств |
| `testFraudCheck_Approve` | Интеграционный | Payment Orchestrator, FraudCheck Service, Zeebe | Средства списаны, `amount < 1000` |
| `testFraudCheck_Reject` | Интеграционный | Payment Orchestrator, FraudCheck Service, Zeebe | Средства списаны, `amount >= 5000` |
| `testFraudCheck_ManualReview` | Интеграционный | Payment Orchestrator, FraudCheck Service, Zeebe | Средства списаны, `1000 <= amount < 5000` |
| `testFraudCheck_ExternalProviderTimeout` | Интеграционный | Payment Orchestrator, FraudCheck Service, Zeebe | Средства списаны, внешний провайдер не отвечает |
| `testFraudCheck_ExternalProviderRetry` | Интеграционный | Payment Orchestrator, FraudCheck Service, Zeebe | Средства списаны, первый запрос к провайдеру завершился ошибкой |
| `testManualReview_OperatorApprove` | Интеграционный | Payment Orchestrator, Zeebe, Tasklist | Транзакция в статусе `MANUAL_REVIEW`, user task создана |
| `testManualReview_OperatorReject` | Интеграционный | Payment Orchestrator, Zeebe, Tasklist | Транзакция в статусе `MANUAL_REVIEW`, user task создана |
| `testManualReview_CutOffTimeout` | Интеграционный | Payment Orchestrator, Zeebe | Транзакция в статусе `MANUAL_REVIEW`, таймер 20 мин истек без решения оператора |
| `testTransferToCounterparty_Success` | Интеграционный | Payment Orchestrator, Zeebe | Антифрод-проверка пройдена (`APPROVE`), средства списаны |
| `testTransferToCounterparty_Retry` | Интеграционный | Payment Orchestrator, Zeebe | Первая попытка перевода завершилась временной ошибкой |
| `testRefundFunds_AfterReject` | Интеграционный | Payment Orchestrator, Zeebe | Антифрод вернул `REJECT`, средства были списаны |
| `testRefundFunds_Idempotency` | Интеграционный | Payment Orchestrator, Zeebe | Повторный вызов возврата для той же транзакции |
| `testCancelPayment_AfterRefund` | Интеграционный | Payment Orchestrator, Zeebe | Средства возвращены клиенту, платеж в статусе `REFUNDED` |
| `testNotifyCustomer_OnSuccess` | Интеграционный | Payment Orchestrator, Notification Service, Zeebe | Платеж успешно завершен (`COMPLETED`) |
| `testNotifyCustomer_OnReject` | Интеграционный | Payment Orchestrator, Notification Service, Zeebe | Платеж отклонен (`CANCELLED`) |
| `testNotifySecurity_OnFraudReject` | Интеграционный | Payment Orchestrator, Notification Service, Zeebe | Транзакция отклонена антифродом |
| `testParallelNotifications_OnReject` | Интеграционный | Payment Orchestrator, Notification Service, Zeebe | Платеж отклонен, запущены параллельные уведомления (Customer + Security) |
| `testProcessDeployment_BpmnValid` | Интеграционный | Payment Orchestrator, Zeebe | Zeebe запущен, BPMN-файл доступен |
| `testProcessVariables_Persistence` | Интеграционный | Payment Orchestrator, Zeebe | Процесс запущен с переменными `paymentId`, `amount`, `payerId`, `counterpartyId` |

## End-to-End тесты

| Название | Тип | Компоненты | Предусловия |
|---|---|---|---|
| `testE2E_HappyPath_Approve` | E2E | Payment Orchestrator, FraudCheck Service, Notification Service, Zeebe, Elasticsearch | Все сервисы запущены, `amount < 1000`. Ожидаемый путь: `NEW -> DEBITING -> DEBITED -> FRAUD_CHECK -> TRANSFERRING -> COMPLETED`. Клиент получает уведомление об успехе |
| `testE2E_FraudReject_FullCompensation` | E2E | Payment Orchestrator, FraudCheck Service, Notification Service, Zeebe, Elasticsearch | Все сервисы запущены, `amount >= 5000`. Ожидаемый путь: `NEW -> DEBITING -> DEBITED -> FRAUD_CHECK -> REFUNDING -> REFUNDED -> CANCELLED`. Клиент и служба безопасности получают уведомления |
| `testE2E_ManualReview_Approve` | E2E | Payment Orchestrator, FraudCheck Service, Notification Service, Zeebe, Tasklist, Elasticsearch | Все сервисы запущены, `1000 <= amount < 5000`. Оператор принимает решение `APPROVE` через Tasklist. Ожидаемый путь: `NEW -> ... -> MANUAL_REVIEW -> TRANSFERRING -> COMPLETED` |
| `testE2E_ManualReview_Reject` | E2E | Payment Orchestrator, FraudCheck Service, Notification Service, Zeebe, Tasklist, Elasticsearch | Все сервисы запущены, `1000 <= amount < 5000`. Оператор принимает решение `REJECT` через Tasklist. Ожидаемый путь: `NEW -> ... -> MANUAL_REVIEW -> REFUNDING -> REFUNDED -> CANCELLED` |
| `testE2E_ManualReview_CutOffTimeout` | E2E | Payment Orchestrator, FraudCheck Service, Notification Service, Zeebe, Elasticsearch | Все сервисы запущены, `1000 <= amount < 5000`. Оператор не принимает решение в течение 20 минут. Ожидаемый путь: `NEW -> ... -> MANUAL_REVIEW -> TRANSFERRING -> COMPLETED` (auto-approve по таймауту) |
| `testE2E_DebitFailure_NoCompensation` | E2E | Payment Orchestrator, Zeebe, Elasticsearch | Все сервисы запущены, на счете клиента недостаточно средств. Ожидаемый путь: `NEW -> DEBITING -> FAILED`. Компенсация не требуется, клиент уведомлен |
| `testE2E_TransferRetry_EventualSuccess` | E2E | Payment Orchestrator, FraudCheck Service, Notification Service, Zeebe, Elasticsearch | Все сервисы запущены, сервис перевода временно недоступен. Ожидается retry и успешное завершение |
| `testE2E_NotificationFailure_ProcessCompletes` | E2E | Payment Orchestrator, FraudCheck Service, Notification Service, Zeebe, Elasticsearch | Все сервисы запущены, Notification Service временно недоступен. Процесс должен завершиться после retry уведомления |
| `testE2E_ConcurrentPayments` | E2E | Payment Orchestrator, FraudCheck Service, Notification Service, Zeebe, Elasticsearch | Все сервисы запущены. Одновременно запускаются 10 платежей с разными суммами. Все процессы должны корректно завершиться без взаимного влияния |
| `testE2E_MoneyConsistency_NoFundsLost` | E2E | Payment Orchestrator, FraudCheck Service, Zeebe, Elasticsearch | Все сервисы запущены. После завершения любого сценария (успех/отказ) проверяется, что средства не зависли: либо переведены контрагенту, либо возвращены клиенту |
| `testE2E_ProcessRecovery_AfterOrchestratorRestart` | E2E | Payment Orchestrator, Zeebe, Elasticsearch | Процесс запущен и находится в промежуточном состоянии. Payment Orchestrator перезапускается. Процесс должен продолжиться с того же шага |
| `testE2E_Idempotency_DuplicatePaymentRequest` | E2E | Payment Orchestrator, Zeebe, Elasticsearch | Все сервисы запущены. Повторный запрос на создание платежа с тем же `paymentId`. Не должен создаваться дублирующий процесс |
| `testE2E_SLA_TransactionUnder5Seconds` | E2E | Payment Orchestrator, FraudCheck Service, Notification Service, Zeebe, Elasticsearch | Все сервисы запущены, `amount < 1000` (APPROVE путь). Полный цикл от создания до `COMPLETED` должен занять менее 5 секунд (SLA 90%) |
