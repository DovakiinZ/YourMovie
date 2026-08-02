# Backend — SQLite Data Layer

This app has **no remote server**. Its back-end is a local **SQLite** database on the
device, managed by the `DatabaseHelper` class.

## Files in this folder

| File | What it contains |
|------|------------------|
| [`SQLite_Documentation.md`](SQLite_Documentation.md) | Full documentation: schema, lifecycle, every CRUD operation with code + SQL, data flow, and design notes |
| [`schema.sql`](schema.sql) | The raw SQL — `CREATE TABLE` plus a reference query for each operation |

## Quick facts

- **Engine:** SQLite (built into Android)
- **Access class:** `DatabaseHelper extends SQLiteOpenHelper`
  (`app/src/main/java/com/example/moviecollectionmanager/DatabaseHelper.java`)
- **Database file:** `movies.db` — created automatically on the device at
  `/data/data/com.example.moviecollectionmanager/databases/movies.db`
- **Table:** `movies` (id, title, genre, year, rating, description, poster_url, favorite)
- **Operations implemented:** Insert · Delete · Search · Select All (+ favorites,
  select-one, update-favorite)

See [`SQLite_Documentation.md`](SQLite_Documentation.md) for the complete write-up.
