# Баг репорт

**ID:** BUG-003

**Github Issue:** [#12](https://github.com/silius124/restful-booker-api-tests/issues/12)

**Название:** При PUT/PATCH запросе на изменение бронирования с невалидным или несуществующим id возвращает 405 Method Not Allowed вместо 404.

**Дата и окружение:** 28.12.2026, RestAssured, Windows 11, "https://restful-booker.herokuapp.com", Content-type:
application/json; Accept: application/json, Cookie: token=[token]

**Шаги:**

1. Авторизоваться через `POST /auth` с правильными логином и паролем взятым из документации.
2. Сформировать тело запроса. Например
   ```json
   {
    "firstname": "PATCH"
   }
   ```

3. Отправить запрос `PUT/PATCH /booking/:id` с составленным телом для PATCH или телом со всеми полями для PUT с несуществующим ID.

**Ожидаемый ответ:** Должно вернуть 404, так как ресурса с таким ID не существует, значит ошибка клиента.

**Фактический ответ:** 405 Method Not Allowed
Воспроизводится 3/3

**Приложение:**

```
   HTTP/1.1 405 Method Not Allowed
content-length: 18
content-type: text/plain; charset=utf-8
date: Mon, 28 Dec 2026 09:50:21 GMT

Method Not Allowed
Request method:	PATCH
Request URI:	https://restful-booker.herokuapp.com/booking/-1

Headers:		Accept=application/json
				Content-Type=application/json
Cookies:		token=[token]
Body:
{
    "firstname": "PATCH"
}

HTTP/1.1 405 Method Not Allowed
```

**Severity:** Minor, не мешает системе работать, но затрудняет работу разработчикам.

**Priority:** Low, не влияет на работу системы.
