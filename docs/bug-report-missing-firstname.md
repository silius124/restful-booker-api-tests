# Баг репорт

**ID:** BUG-001

**Github Issue:** [#1](https://github.com/silius124/restful-booker-api-tests/issues/6)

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
etag: W/"15-/6VXivhc2MKdLfIkLcUE47K6aH0"
nel: {"report_to":"heroku-nel","response_headers":["Via"],"max_age":3600,"success_fraction":0.01,"failure_fraction":0.1}
report-to: {"group":"heroku-nel","endpoints":[{"url":"https://nel.heroku.com/reports?s=IqxHPIjWwFucxGO0k%2B5MePFKh2yHfvqzJX0JeWyfyQ0%3D\u0026sid=c46efe9b-d3d2-4a0c-8c76-bfafa16c5add\u0026ts=1798036328"}],"max_age":3600}
reporting-endpoints: heroku-nel="https://nel.heroku.com/reports?s=IqxHPIjWwFucxGO0k%2B5MePFKh2yHfvqzJX0JeWyfyQ0%3D&sid=c46efe9b-d3d2-4a0c-8c76-bfafa16c5add&ts=1798036328"
server: Heroku
via: 1.1 heroku-router
x-powered-by: Express

Internal Server Error
Request method: POST
Request URI:    https://restful-booker.herokuapp.com/booking
Proxy:                  <none>
Request params: <none>
Query params:   <none>
Form params:    <none>
Path params:    <none>
Headers:                Accept=application/json
                                Content-Type=application/json
Cookies:                <none>
Multiparts:             <none>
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
etag: W/"15-/6VXivhc2MKdLfIkLcUE47K6aH0"
nel: {"report_to":"heroku-nel","response_headers":["Via"],"max_age":3600,"success_fraction":0.01,"failure_fraction":0.1}
report-to: {"group":"heroku-nel","endpoints":[{"url":"https://nel.heroku.com/reports?s=IqxHPIjWwFucxGO0k%2B5MePFKh2yHfvqzJX0JeWyfyQ0%3D\u0026sid=c46efe9b-d3d2-4a0c-8c76-bfafa16c5add\u0026ts=1798036328"}],"max_age":3600}
reporting-endpoints: heroku-nel="https://nel.heroku.com/reports?s=IqxHPIjWwFucxGO0k%2B5MePFKh2yHfvqzJX0JeWyfyQ0%3D&sid=c46efe9b-d3d2-4a0c-8c76-bfafa16c5add&ts=1798036328"
server: Heroku
via: 1.1 heroku-router
x-powered-by: Express

Internal Server Error
```

**Severity:** Minor, так как не мешает пользоваться сервисом и при правильном использовании все работает правильно.

**Priority:** Low, никак не мешает бизнесу.