# Mealwise — Student Meal Planner with Weather-Based Suggestions

BCS 403 Group 9. This README is a map of the system. When a lecturer asks “where does this happen?”, start here, then open the file named in that section.

The app is a JavaFX desktop program. Screens are FXML. Java controllers react to button clicks. Services apply the rules. Repositories talk to MySQL with JDBC.

---

## 1. How to run it

1. Start MySQL. The database name is `mealwise_db`.
2. Open this folder in IntelliJ: `Mealwise`.
3. Check the MySQL username and password in  
   `src/main/java/com/group9/mealwise/utils/DatabaseConfig.java`.
4. Run `Launcher` or `HelloApplication`.
5. Sign in, or register a new student.

If meal photos fail to save, run this once in MySQL Workbench:

`sql/add_meal_image.sql`

That adds `image_path` to `meal_logs`.

---

## 2. MVC in this project

| Layer | What it does | Where to look |
| --- | --- | --- |
| View | Layout, labels, buttons | `src/main/resources/com/group9/mealwise/fxml/` |
| Style | Colours, sidebar, tables | `src/main/resources/com/group9/mealwise/css/` |
| Controller | Button clicks and screen updates | `src/main/java/com/group9/mealwise/controllers/` |
| Model | One Java object for one database row | `src/main/java/com/group9/mealwise/models/` |
| Service | Rules, such as login checks and hot/cold meals | `src/main/java/com/group9/mealwise/services/` |
| Repository | SQL `INSERT` / `SELECT` | `src/main/java/com/group9/mealwise/repositories/` |

FXML `fx:controller` links a screen to a controller.  
FXML `fx:id` lets the controller find a Label or Button.  
FXML `onAction="#handleSaveMeal"` calls that method when the button is clicked.

---

## 3. Start here when you open the project

| Question | Open this file |
| --- | --- |
| Where does the app start? | `HelloApplication.java` and `Launcher.java` |
| Which JavaFX / MySQL libraries are used? | `pom.xml` and `module-info.java` |
| How does the app connect to MySQL? | `utils/DatabaseConfig.java` |
| How do pages change without opening a new window? | `controllers/SceneNavigator.java` |
| Where is the logged-in student stored while using the app? | `controllers/WorkspaceController.java` (`currentUser`) |

`HelloApplication` loads `login-view.fxml` first. After login, `SceneNavigator` swaps the same window to the dashboard and later pages.

---

## 4. Login and register

| What happens | Files |
| --- | --- |
| Login screen layout | `fxml/login-view.fxml`, `css/login.css` |
| Register screen layout | `fxml/register-view.fxml`, `css/register.css` |
| Login button and password show/hide | `controllers/LoginController.java` |
| Register button and validation | `controllers/RegisterController.java` |
| Email checks, password length, hashing | `services/AuthService.java` |
| `SELECT` / `INSERT` on `users` | `repositories/UserRepository.java` |
| Password hash and verify | `utils/PasswordUtil.java` |
| Student object | `models/User.java` |

Flow:

1. Student types email and password.
2. `LoginController` calls `AuthService.login`.
3. `UserRepository` finds the row in `users`.
4. `PasswordUtil.verifyPassword` compares the typed password with `password_hash`.
5. If it matches, the dashboard opens with that `User`.

Passwords are never stored as plain text. The `users` table keeps `password_hash`.

---

## 5. Shared sidebar, refresh, and sign out

Open `controllers/WorkspaceController.java`.

Every page after login extends this class, so they share:

- student name, initials, and city
- sidebar navigation
- top-bar **Refresh**
- **Sign out** warning modal

| Action | Method |
| --- | --- |
| Overview | `openOverview()` |
| Weekly planner | `openWeeklyPlanner()` |
| Log a meal | `openLogMeal()` |
| Weather suggestions | `openWeatherSuggestions()` |
| Meal history | `openMealHistory()` |
| Refresh | `handleRefresh()` then each page’s `onRefresh()` |
| Sign out | `handleSignOut()` shows a modal first |

If the student clicks **Stay signed in**, nothing else happens.  
If they click **Sign out**, `SceneNavigator.openLogin` returns to the login screen.

---

## 6. Dashboard / Overview

| What you see | Files |
| --- | --- |
| Layout | `fxml/dashboard-view.fxml`, `css/dashboard.css` |
| Greeting, stats, today’s meals, weather card | `controllers/DashboardController.java` |
| Today’s meals and counts | `services/MealService.java` |
| SQL for those meals | `repositories/MealLogRepository.java` |

On open, the dashboard:

1. Shows the student name and today’s date.
2. Loads today’s breakfast, lunch, and dinner from `meal_logs`.
3. Shows only the breakfast, lunch, or dinner cards that were actually saved. If today has no meals, an empty state is shown instead.
4. Loads the last saved weather, then fetches live weather.

Refresh reloads the meals and fetches weather again.

---

## 7. Log a meal, including photos

| What happens | Files |
| --- | --- |
| Form layout | `fxml/log-meal-view.fxml`, `css/log-meal.css` |
| Save button, meal type, photo picker | `controllers/LogMealController.java` |
| Copy the photo onto this computer | `utils/MealImageStore.java` |
| Save rules | `services/MealService.java` |
| `INSERT` into `meal_logs` | `repositories/MealLogRepository.java` |

### How to add a photo

1. Open **Log a meal**.
2. Fill in the meal.
3. Click **Choose photo** and pick a PNG, JPG, JPEG, or GIF.
4. Click **Save meal**. The button shows **Saving...** until MySQL finishes.
5. After a successful save, the form clears so the next meal can be entered.

What the code does:

1. `FileChooser` opens the Windows file window.
2. The form shows a preview.
3. On save, `MealImageStore.saveCopy` copies the file to  
   `C:\Users\<your Windows name>\Mealwise\meal-images\`.
4. MySQL stores only the file path in `meal_logs.image_path`.
5. The dashboard shows that photo on today’s meal card.
6. Meal history shows **Yes** in the Photo column.
7. `LogMealController.clearForm()` empties the name, notes, photo, and resets Lunch / Planned.

The photo is optional. A meal can still be saved with no picture.

### Status words

The form says **Logged**.  
The database enum is `Planned`, `Completed`, or `Skipped`.  
`MealService.toDatabaseStatus` stores Logged as `Completed`.  
History and the dashboard show Completed as Logged again.

If status is **Planned**, the meal is also written to `weekly_plans` and `meal_plan_items`.

---

## 8. Weekly planner

| What happens | Files |
| --- | --- |
| Table layout | `fxml/weekly-planner-view.fxml`, `css/pages.css` |
| Load week, Previous, Next, Today | `controllers/WeeklyPlannerController.java` |
| Build Monday–Sunday rows | `services/MealService.java` `loadWeek()` |
| Read plans | `repositories/WeeklyPlanRepository.java` |

The assignment asks for a `TableView`. That table is `weekTable`.

Each row is one day. Columns are weather, breakfast, lunch, and dinner.  
An empty slot shows `—`.

The week always starts on Monday. `MealService.weekStart()` calculates that date.

---

## 9. Weather API and meal suggestions

The weather API is **Open-Meteo**. It needs no API key.

The HTTP call lives in one place: `services/WeatherService.java`.  
Screens do not call Open-Meteo themselves. They call `weatherService.refreshWeather(currentUser)`.

| What happens | Files |
| --- | --- |
| Suggestions page | `fxml/weather-suggestions-view.fxml` |
| Show live weather and the hot/cold rule | `controllers/WeatherSuggestionsController.java` |
| Call Open-Meteo, apply hot/cold rule | `services/WeatherService.java` |
| Save weather | `repositories/WeatherRecordRepository.java` |
| Weather object | `models/WeatherRecord.java` |
| Suggestion object | `models/MealSuggestion.java` |
| Allow HTTP and JSON | `module-info.java` (`java.net.http`, `com.google.gson`) |

### Where the API is called

| Screen | Method that starts the fetch | What the screen does with the result |
| --- | --- | --- |
| Dashboard | `DashboardController.fetchLiveWeather()` | Shows temperature, condition, humidity, wind, and the hot/cold suggestion text |
| Log a meal | `LogMealController.fetchLiveWeather()` | Fills the weather note and today’s meal ideas |
| Weather suggestions | `WeatherSuggestionsController.fetchLiveWeather()` | Highlights hot or cool and shows the light-meal or warm-meal rule |
| Weekly planner | `WeeklyPlannerController.refreshWeatherQuietly()` | Saves weather, then reloads the week table |
| Meal history | Does not call the API | Reads weather already stored on each meal log |

Refresh on those weather pages calls the same fetch again.

Each of those controllers starts a background `Task`. Inside `call()` it runs:

`weatherService.refreshWeather(currentUser)`

`Task.setOnSucceeded` then updates the labels on the JavaFX thread, so the window does not freeze.

### What `refreshWeather` does

Open `WeatherService.refreshWeather` and follow these methods:

1. `cleanCity` — uses the student’s city, for example Accra.
2. `geocode` — calls  
   `https://geocoding-api.open-meteo.com/v1/search?name=Accra&count=1&language=en&format=json&countryCode=GH`  
   and reads latitude and longitude from the JSON. If the city is not found, Accra coordinates are used.
3. `fetchCurrentWeather` — calls  
   `https://api.open-meteo.com/v1/forecast?latitude=...&longitude=...&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m&timezone=auto`
4. `getJson` — sends the HTTP GET with `java.net.http.HttpClient` and parses the body with Gson.
5. `conditionFromCode` — turns the weather code into text such as Clear sky or Rainy.
6. `weatherRecordRepository.save` — inserts the reading into `weather_records`.

### How the result is used

- `isHot` is true when temperature is **26°C or hotter**.
- Hot weather → the page suggests a light meal.
- Below 26°C → the page suggests a warm meal.
- `suggestionHeading` and `suggestionDescription` build the dashboard and log-meal weather text.
- When a meal is saved, `MealService.saveMeal` stores the latest `weather_id` on `meal_logs`.
- Weather suggestions does not invent breakfast, lunch, or dinner names. The student logs the meal they actually eat.

To prove the API ran, open MySQL Workbench and run:

```sql
SELECT * FROM weather_records ORDER BY fetched_at DESC;
```

---

## 10. Meal history

| What happens | Files |
| --- | --- |
| Table layout | `fxml/meal-history-view.fxml` |
| Load, search, filter | `controllers/MealHistoryController.java` |
| Build table rows | `services/MealService.java` `loadHistory()` |
| One table row | `models/HistoryRow.java` |

History reads `meal_logs` for the signed-in student only.  
Search and the meal-type box filter the table on screen.

To change a meal:

1. Open **Meal history**.
2. Click the row.
3. Click **Edit**, or double-click the row. The log meal form opens with the saved values. **Save changes** updates `meal_logs`.
4. Click **Remove** to delete it. A warning appears first. The meal is also cleared from the weekly planner if that slot has no other planned meal.

`MealHistoryController` → `MealService.updateMeal` / `deleteMeal` → `MealLogRepository`.

If a meal was saved after weather was fetched, the Weather column shows the temperature and condition. Older meals with no `weather_id` show `Not recorded`.

---

## 11. Database tables

Database: `mealwise_db`

| Table | What it stores | Java file |
| --- | --- | --- |
| `users` | Student account | `User.java`, `UserRepository.java` |
| `meal_logs` | Saved meals, status, optional photo path | `MealLog.java`, `MealLogRepository.java` |
| `weekly_plans` | One plan per student per week | `WeeklyPlanRepository.java` |
| `meal_plan_items` | Breakfast / lunch / dinner inside a plan | `MealPlanItem.java` |
| `weather_records` | Each weather fetch | `WeatherRecord.java` |
| `meal_suggestions` | Hot/cold meal ideas | `MealSuggestion.java` |

Useful Workbench checks:

```sql
USE mealwise_db;
SELECT * FROM users;
SELECT * FROM meal_logs;
SELECT * FROM weather_records ORDER BY fetched_at DESC;
SELECT * FROM meal_suggestions ORDER BY created_at DESC;
SELECT * FROM weekly_plans;
SELECT * FROM meal_plan_items;
```

---

## 12. File map

```
Mealwise/
  pom.xml                          Maven libraries and JavaFX plugin
  README.md                        This guide
  sql/add_meal_image.sql           Adds image_path if the table is old
  src/main/java/module-info.java   Java modules the app is allowed to use
  src/main/java/com/group9/mealwise/
    HelloApplication.java          Opens the login window
    Launcher.java                  IntelliJ start class
    controllers/                   Screen logic
    models/                        Java objects
    services/                      Rules
    repositories/                  SQL
    utils/DatabaseConfig.java      JDBC connection
    utils/PasswordUtil.java        Password hashing
    utils/MealImageStore.java      Meal photo copy
  src/main/resources/com/group9/mealwise/
    fxml/                          Screens
    css/                           Design
    images/food/                   Default food pictures
```

---

## 13. If a lecturer asks…

**How does login work?**  
`LoginController` → `AuthService` → `UserRepository` → `PasswordUtil`.

**Where is the meal saved?**  
`LogMealController.handleSaveMeal` → `MealService.saveMeal` → `MealLogRepository.save` → table `meal_logs`.

**How do I edit or remove a meal?**  
Meal history. Select the row, then **Edit** or **Remove**. See `MealHistoryController` and `MealService.updateMeal` / `deleteMeal`.

**Where is the photo saved?**  
The file goes to `MealImageStore`. The path goes to `meal_logs.image_path`.

**Where is the weather API called?**  
Only in `WeatherService`. `geocode` finds the city coordinates. `fetchCurrentWeather` asks Open-Meteo for the current weather. Dashboard, Log a meal, Weather suggestions, and Weekly planner all call `refreshWeather`.

**How is weather fetched?**  
`WeatherService.refreshWeather` calls Open-Meteo, then saves `weather_records`. Gson reads the JSON. The screens then apply the hot/cold rule.

**Why does the UI say Logged but MySQL says Completed?**  
See `MealService.toDatabaseStatus` and `MealLog.displayStatus`.

**Why is there a TableView?**  
Group 9 requires the weekly plan in a table. See `weekly-planner-view.fxml` and `WeeklyPlannerController`.

**What does Refresh do?**  
`WorkspaceController.handleRefresh` calls the current page’s `onRefresh()`. Weather pages fetch Open-Meteo again.

**What does Sign out do?**  
It opens a warning modal first. Confirming returns to `login-view.fxml`.

**Why is JDBC using PreparedStatement?**  
Values are bound with `?` instead of being glued into the SQL string. See any repository class.

---

## 14. Study order

1. `HelloApplication.java` — start of the app  
2. `login-view.fxml` and `LoginController.java` — first screen  
3. `AuthService.java` and `UserRepository.java` — login SQL  
4. `WorkspaceController.java` and `SceneNavigator.java` — moving between pages  
5. `LogMealController.java` and `MealService.java` — saving a meal and photo  
6. `WeatherService.java` — API call, JSON, and hot/cold rule. Then open section 9 of this README and match each method.  
7. `WeeklyPlannerController.java` — TableView  
8. `MealHistoryController.java` — reading saved meals  
9. `DatabaseConfig.java` — MySQL connection  

Read the comments in those files. They explain why each step exists, not only what the line does.
