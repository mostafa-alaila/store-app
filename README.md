# Store

An Android shopping app in Java with its own PHP and MySQL backend. It is a training project: orders are saved, but no payment is taken.

## Screenshots

| Products | Product details | Cart |
| --- | --- | --- |
| <img src="docs/products.png" width="240" alt="Product grid with search and favorites"> | <img src="docs/product.png" width="240" alt="Product detail sheet with price and add to cart"> | <img src="docs/cart.png" width="240" alt="Cart with quantities and total"> |

## Features

- Sign up, sign in, edit profile, delete account
- Product grid with search, pull to refresh and a product detail sheet
- Favorites and a cart, saved on the device for each user
- Orders priced by the server and saved in a transaction
- Loading, empty and error states with a retry button
- Light and dark theme

## Built with

| Part | Tools |
| --- | --- |
| App | Java 11, Material Components, RecyclerView, Retrofit, Gson, Glide |
| Server | PHP 7.4+, PDO, MySQL or MariaDB |
| Tests | JUnit |

## Security

- Passwords are hashed with bcrypt and never stored on the device.
- Signing in returns a random token. The database keeps only its SHA-256 hash, and it expires after 30 days.
- The server finds the user from the token, so nobody can edit or delete another account by changing an ID.
- All queries use prepared statements.
- The app sends only product IDs and quantities. The server looks up the prices.

## Run it

1. Copy `server/store_api` into XAMPP's `htdocs` folder.
2. Start Apache and MySQL, then import `server/database.sql` in phpMyAdmin. It creates a database called `store_app`.
3. Open <http://localhost/store_api/API.php>. You should see six products as JSON.
4. Open this folder in Android Studio and run the app on an emulator.

To use a real phone on the same Wi-Fi, set `STORE_BASE_URL` in `gradle.properties` to your computer's IP address, for example `http://192.168.1.10/store_api/`.

The database settings can be changed with the `DB_HOST`, `DB_NAME`, `DB_USER` and `DB_PASS` environment variables. Plain HTTP is for local development only. A public server needs HTTPS.

## Project layout

```
app/src/main/java/com/example/store/
  activities/   sign in, sign up, main screen with the drawer
  fragments/    products, product details, cart, profile, settings
  adapter/      product grid and cart list
  apis/         Retrofit interface, client and shared error handling
  cart/         cart rules, with no Android code so they are easy to test
  data/         session, cart and favorites on the device
server/         PHP API, database and sample product images
```

## Limits

There is no payment, admin panel or order history screen yet. Products are added in phpMyAdmin.
