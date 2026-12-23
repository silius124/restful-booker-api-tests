# Автотесты для API Restful-Booker

# Стэк
-  Java
- JUnit 5
- Rest Assured
- Maven


| метод  | URL                                              | статус                    | что проверил                                                                            |
|--------|--------------------------------------------------|---------------------------|-----------------------------------------------------------------------------------------|
| GET    | https://restful-booker.herokuapp.com/booking     | 200 OK                    | возвращается список id букингов                                                         |
| GET    | https://restful-booker.herokuapp.com/booking/:id | 200 OK                    | возвращается букинг по id                                                               |
| POST   | https://restful-booker.herokuapp.com/booking     | 500 INTERNAL SERVER ERROR | проверил создания букинга без обязательного поля firstname. Вернул 500 ошибку сервера   |
| POST   | https://restful-booker.herokuapp.com/booking/    | 500 INTERNAL SERVER ERROR | проверил создания букинга без обязательного поля firstname. Вернул 500 ошибку сервера   |
| POST   | https://restful-booker.herokuapp.com/booking/    | 200 OK                    | создание букинга                                                                        |
| POST   | https://restful-booker.herokuapp.com/booking     | 200 OK                    | создание букинга                                                                        |
| PUT    | https://restful-booker.herokuapp.com/booking/:id | 200 OK                    | Измненение букинга по id с token                                                        |
| DELETE | https://restful-booker.herokuapp.com/booking/:id | 201 CREATED               | удаление букинга                                                                        |
| GET    | https://restful-booker.herokuapp.com/ping        | 201 CREATED               | сервис работает. 201 странный код.                                                      |
| POST   | https://restful-booker.herokuapp.com/auth        | 200 OK                    | получен токен                                                                           |
| GET    | https://restful-booker.herokuapp.com/booking/:id | 404 NOT FOUND             | попытка получить пользователя по невалидному (-1) и по не существующему(322) Id         |