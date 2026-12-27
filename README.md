# Автотесты для API Restful-Booker

---

## Стек

- Java
- JUnit 5
- AssertJ
- Jackson
- dotenv-java
- Rest Assured
- Maven

---

| метод  | URL                                              | статус                    | что проверил                                                                            |
|--------|--------------------------------------------------|---------------------------|-----------------------------------------------------------------------------------------|
| GET    | https://restful-booker.herokuapp.com/booking     | 200 OK                    | возвращается список id бронирований                                                     |
| GET    | https://restful-booker.herokuapp.com/booking/:id | 200 OK                    | возвращается бронирование по id                                                         |
| POST   | https://restful-booker.herokuapp.com/booking     | 500 INTERNAL SERVER ERROR | создание бронирования без обязательного поля firstname. Вернул 500 ошибку сервера       |
| POST   | https://restful-booker.herokuapp.com/booking     | 200 OK                    | создание бронирования                                                                   |
| PUT    | https://restful-booker.herokuapp.com/booking/:id | 200 OK                    | изменение бронирования по id с token                                                    |
| DELETE | https://restful-booker.herokuapp.com/booking/:id | 201 CREATED               | удаление бронирования                                                                   |
| GET    | https://restful-booker.herokuapp.com/ping        | 201 CREATED               | сервис работает. 201 странный код.                                                      |
| POST   | https://restful-booker.herokuapp.com/auth        | 200 OK                    | получен токен                                                                           |
| GET    | https://restful-booker.herokuapp.com/booking/:id | 404 NOT FOUND             | попытка получить бронирования по невалидному (-1) и по несуществующему(0, 999999999) Id |

---

## Структура проекта

```
src/test/java/io/github/silius124/booker/
├── config/Config.java
├── api/Specs.java
├── api/BookingClient.java
├── data/TestData.java
├── model/ (Booking, BookingDates, CreateBookingResponse)
└── BookingApiTest.java
```

---

## Как запустить

- Нужна Java 21+
- Нужен интернет
- Создайте .env файл на основе .env.example
- Запустите команду в терминале `mvn clean test`

---

## Known issues

Учебный сервис содержит дефекты намеренно. Найденные при тестировании:

| № | Описание                                                                                                                      | Тест                                                                                                                        | Подробности                                        | Комментарии                                                                         |
---|-------------------------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------|----------------------------------------------------|-------------------------------------------------------------------------------------
 1 | `Post /booking` без firstname возвращает 500 вместо 4xx. [#6](https://github.com/silius124/restful-booker-api-tests/issues/6) | [createdBookingWithoutFirstnameReturnsClientError](src/test/java/io/github/silius124/booker/BookingApiTest.java) (отключен) | [баг-репорт](docs/bug-report-missing-firstname.md) |
 2 | `Post /auth` с неправильными логином или паролем возвращает 200 вместо 4xx. [#9](https://github.com/silius124/restful-booker-api-tests/issues/9)                                            | [getTokenAuthWithWrongPasswordOrUsernameNotReturnToken](src/test/java/io/github/silius124/booker/BookingApiTest.java)       | -                                                  | Вместо токена возвращает причину ошибки но код статуса 200 вместо 4xx(например 401) |
