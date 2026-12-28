# Баг репорт

**ID:** BUG-002

**Github Issue:** [#11](https://github.com/silius124/restful-booker-api-tests/issues/11)

**Название:** При PUT/PATCH запросе на изменение бронирования с невалидными входными данными возвращает 200 вместо 4xx.

**Дата и окружение:** 27.12.2026, RestAssured, Windows 11, "https://restful-booker.herokuapp.com", Content-type:
application/json; Accept: application/json, Cookie: token=[token]

**Шаги:**

1. Авторизоваться через `POST /auth` с правильными логином и паролем взятым из документации.
2. Сформировать тело запроса. Например
   ```json
   {
    "firstname": 12
   }
   ```

3. Отправить запрос `PUT/PATCH /booking/:id` с составленным телом для PATCH или телом со всеми полями для PUT.

**Ожидаемый ответ:** Должно вернуть 400, так как отправляются неверные данные значит ошибка клиента.

**Фактический ответ:**

| Поле         | Отправили                                  | Что сохранилось                            | Код статуса |
|--------------|--------------------------------------------|--------------------------------------------|-------------|
| firstname    | 12                                         | 12                                         | 200         |
| totalprice   | "wrong"                                    | null                                       | 200         |
| depositpaid  | 0                                          | false                                      | 200         |
| bookingdates | checkin="2027-02-02",checkout="2027-01-01" | checkin="2027-02-02",checkout="2027-01-01" | 200         |

Воспроизводится 3/3

**Приложение:**

```
 HTTP/1.1 200 OK
content-length: 164
content-type: application/json; charset=utf-8
date: Mon, 28 Dec 2026 10:53:27 GMT

{
    "firstname": 12,
    "lastname": "User",
    "totalprice": 111,
    "depositpaid": true,
    "bookingdates": {
        "checkin": "2027-01-01",
        "checkout": "2027-01-05"
    },
    "additionalneeds": "Breakfast"
}
Request method:	PATCH
Request URI:	https://restful-booker.herokuapp.com/booking/1362
Headers:		Accept=application/json
				Content-Type=application/json
Cookies:		token=[token]

Body:
{
    "firstname": 12
}

HTTP/1.1 200 OK
content-length: 164
content-type: application/json; charset=utf-8
date: Mon, 28 Dec 2026 10:53:27 GMT

{
    "firstname": 12,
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

**Severity:** Major, так как пользователь может ввести неправильные данные(например даты) что повлечет ошибки при
дальнейшей работе с сервисом.

**Priority:** Medium, может повлечь некорректное бронирование.