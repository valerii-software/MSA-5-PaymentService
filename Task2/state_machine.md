# Задание 2. State Machine — Таблица переходов

## Состояния платежа

| Состояние | Описание |
|---|---|
| `NEW` | Платеж создан, данные зафиксированы |
| `DEBITING` | Выполняется списание средств со счета клиента |
| `DEBITED` | Средства успешно списаны |
| `FRAUD_CHECK` | Транзакция отправлена на антифрод-проверку |
| `MANUAL_REVIEW` | Транзакция направлена на ручную проверку оператором |
| `TRANSFERRING` | Выполняется перевод средств контрагенту |
| `COMPLETED` | Платеж успешно завершен, контрагент получил средства |
| `REFUNDING` | Выполняется возврат средств клиенту |
| `REFUNDED` | Средства возвращены клиенту |
| `CANCELLED` | Платеж отменен |
| `FAILED` | Платеж завершился ошибкой (сбой на этапе списания) |

## Таблица переходов

| Исходное состояние | Переходное состояние | Событие |
|---|---|---|
| `NEW` | `DEBITING` | Платеж создан, инициировано списание средств |
| `DEBITING` | `DEBITED` | Средства успешно списаны со счета клиента |
| `DEBITING` | `FAILED` | Ошибка при списании (недостаточно средств, технический сбой) |
| `DEBITED` | `FRAUD_CHECK` | Списание подтверждено, транзакция отправлена на антифрод-проверку |
| `FRAUD_CHECK` | `TRANSFERRING` | Антифрод вернул разрешение (`APPROVE`) |
| `FRAUD_CHECK` | `REFUNDING` | Антифрод вернул запрет (`REJECT`) |
| `FRAUD_CHECK` | `MANUAL_REVIEW` | Антифрод вернул направление на ручную проверку (`MANUAL_REVIEW`) |
| `MANUAL_REVIEW` | `TRANSFERRING` | Оператор подтвердил транзакцию (`APPROVE`) |
| `MANUAL_REVIEW` | `REFUNDING` | Оператор отклонил транзакцию (`REJECT`) |
| `MANUAL_REVIEW` | `TRANSFERRING` | Истек cut-off-time (20 мин) — транзакция разрешена по умолчанию |
| `TRANSFERRING` | `COMPLETED` | Средства успешно переведены контрагенту |
| `REFUNDING` | `REFUNDED` | Средства успешно возвращены клиенту |
| `REFUNDED` | `CANCELLED` | Платеж отменен после возврата средств |

## Диаграмма переходов

Диаграмма состояний в формате C4: [payment_state_machine.puml](payment_state_machine.puml)

## Сценарии переходов

### 1. Успешный платеж
`NEW` -> `DEBITING` -> `DEBITED` -> `FRAUD_CHECK` -> `TRANSFERRING` -> `COMPLETED`

### 2. Отказ антифрода
`NEW` -> `DEBITING` -> `DEBITED` -> `FRAUD_CHECK` -> `REFUNDING` -> `REFUNDED` -> `CANCELLED`

### 3. Ручная проверка -> одобрение
`NEW` -> `DEBITING` -> `DEBITED` -> `FRAUD_CHECK` -> `MANUAL_REVIEW` -> `TRANSFERRING` -> `COMPLETED`

### 4. Ручная проверка -> отклонение
`NEW` -> `DEBITING` -> `DEBITED` -> `FRAUD_CHECK` -> `MANUAL_REVIEW` -> `REFUNDING` -> `REFUNDED` -> `CANCELLED`

### 5. Ручная проверка -> таймаут (cut-off-time)
`NEW` -> `DEBITING` -> `DEBITED` -> `FRAUD_CHECK` -> `MANUAL_REVIEW` -> `TRANSFERRING` -> `COMPLETED`

### 6. Ошибка списания
`NEW` -> `DEBITING` -> `FAILED`
