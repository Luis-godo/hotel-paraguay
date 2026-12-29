# Hotel Paraguay

[![build](https://github.com/Luis-godo/hotel-paraguay/actions/workflows/build.yml/badge.svg)](https://github.com/Luis-godo/hotel-paraguay/actions/workflows/build.yml)

Desktop hotel reservation system in Java 17, with Swing for the interface and JPA/Hibernate for storage. The interface is in Spanish.

*Sistema de reservas de hotel en Java, con Swing y JPA/Hibernate. Proyecto universitario.*

![Home screen with occupancy figures and a room map by floor](docs/inicio.png)

## What it does

- Shows free rooms, occupancy and monthly income, with a map of rooms by floor.
- Creates, edits, deletes and searches guests, and rejects duplicate document numbers.
- Books a free room with a date picker, a capacity check and a live price estimate.
- Handles check-out: it calculates the final amount from the actual departure date and frees the room.
- Lists reservations by date range and status.

![New reservation form with a price summary](docs/nueva-reserva.png)

## Run it

You need Java 17 or later and Maven. There is no database to install: by default the program uses an embedded H2 database with sample data.

```bash
mvn package
java -jar target/HotelParaguay.jar
```

To use MySQL, edit the `hotel.properties` file created on the first run: set `db.modo=mysql`, `mysql.usuario` and `mysql.clave`. Hibernate creates the tables, and the script is also in [`sql/hotel_paraguay.sql`](sql/hotel_paraguay.sql).

## Tests

```bash
mvn test
```

Seven JUnit 5 tests run the business rules against an in-memory H2 database: pricing, guest validation, duplicate documents, room capacity and the full reservation cycle.

## Structure

| Package | Contents |
|---|---|
| `modelo` | JPA entities and price calculation |
| `dao` | Generic DAO, plus one DAO per entity with JPQL queries |
| `controlador` | Business rules and validation |
| `vista` | Swing windows, panels and components |
| `config`, `util` | Settings, `EntityManagerFactory` and formatting |

## Context

University project at Universidad Autónoma de Asunción. It started from examples covered in class. All guests in the sample data are fictitious.
