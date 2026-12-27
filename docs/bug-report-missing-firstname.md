# Баг репорт

**ID:** BUG-001

**Github Issue:** [#6](https://github.com/silius124/restful-booker-api-tests/issues/6)

**Название:** При POST запросе на создание букинга без обязательного поля firstname(судя по поведению) возвращает 500 вместо 4xx.

**Дата и окружение:** 23.12.2026, RestAssured, Windows 11, "https://restful-booker.herokuapp.com", Content-type: application/json; Accept: application/json

**Шаги:** 
   1. создать тело запроса
    ```
       {
      "lastname": "User",
      "totalprice": 111,
      "depositpaid": true,
      "bookingdates": {
        "checkin": "2027-01-01",
        "checkout": "2027-01-05"
      },
      "additionalneeds": "Breakfast"
      }
    ```
   2. Отправить его в POST /booking.

**Ожидаемый ответ:** должно вернуть 4xx так как отправляются неверные данные значит ошибка клиента например 400.

**Фактический ответ:** 500 Internal Server Error, Воспроизводится 3/3

**Приложение:**
```
   HTTP/1.1 500 Internal Server Error
content-length: 21
content-type: text/plain; charset=utf-8
date: Wed, 23 Dec 2026 14:32:08 GMT

Internal Server Error
Request method: POST
Request URI:    https://restful-booker.herokuapp.com/booking

Headers:                Accept=application/json
                                Content-Type=application/json

Body:
{
    "lastname": "User",
    "totalprice": 111,
    "depositpaid": true,
    "bookingdates": {
        "checkin": "2027-01-01",
        "checkout": "2027-01-05"
    },
    "additionalneeds": "Breakfast"
}

HTTP/1.1 500 Internal Server Error
content-length: 21
content-type: text/plain; charset=utf-8
date: Wed, 23 Dec 2026 14:32:08 GMT

Internal Server Error
```

**Severity:** Minor, так как не мешает пользоваться сервисом и при правильном использовании все работает правильно.

**Priority:** Low, никак не мешает бизнесу.