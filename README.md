# Team Project

# Project Name
virtual-pet life simulation with personal finance management 
## Team Information
A great team
### Team Members
- Zhou Wai Hin Jacky
- Tang Yeh (Tom)
- Hyunwoo Nam
- Jackson Falk 
---

## Project Description
virtual-pet life simulation with personal finance management

### Domain
Domain: Personal Finance / Gamification / Virtual Pet Simulation
Our application combines personal finance management with a virtual pet simulation game. Users can track their income and expenses, set budget limits, and monitor their spending habits. By staying within their budgets, users can earn virtual coins to purchase items and take care of their pets. The goal is to make personal finance management more engaging and enjoyable through gamification.

---

## User Stories
### User Story 1
As a user, I want to have a pet to interact with, like feeding, playing, healing so that I could have joy with it
### User Story 2
As a user, I want to check the status of my pet, with hunger, happiness, health so that in case I need to feed,play or heal my pet
### User Story 3
As a user, I want to access virtual store so that I can buy stuffs with rewarded coins for my pet 
### User Story 4
As a user, I want to see my spending summary by category so that I can understand where my money goes and check how much money I have left before reaching my budget
### User Story 5
As a user, I want to get rewarded to buy foods and medicines to my pet
### User Story 6
As a user, I want my pet’s condition to change over time collasped, so feeling that the pet need me to take care of
### User Story 7
As a user, I want to name and customize my pet, such as its appearance or accessories so that it feel like I have a real my own pet

---
## Use Cases
### Use Case 1
	Record Transaction
### Use Case 2
	Set Budget and Balance
### Use Case 3
	View Budget Progress
### Use Case 4
	Earn Reward Coins
### Use Case 5
	Purchase Pet Items
### Use Case 6
	play, feed (food), heal (medicine) to Pet
### Use case 7
	Get Pet Pictures
### Use case 8
	Gamble with Coins
(Add additional use cases as needed.)
---
## Minimal Viable Product (MVP)
| Team Member | MVP Use Case |
|-------------|--------------|
| Hyunwoo Nam | Record Transaction |
| Jackson Falk | Set Budget and Balance|
| Hyunwoo Nam | View Budget Progress |
| Zhou Wai Hin Jacky | Earn Reward Coins |
| Tang Yeh (Tom) | Purchase Pet Items (if time allows) |
| Tang Yeh (Tom) | Interact with Pet |
| Zhou Wai Hin Jacky | Setting |
---
## Entities
### Entity 1
Pet
### Entity 2
Transaction
### Entity3
Budget
### Entity4
Wallet
### Entity5
Item
# (Add additional entities as needed.)

---
## API Usage
**API Name:** Google OAuth\
**Documentation:** [Google OAuth](https://developers.google.com/identity/siwg)\
**How it is used in the program:** We will have this as an alternate sign-in option

**API Name:** Dog Api\
**Documentation:** [Dog API](https://dog.ceo/dog-api/)\
**How it is used in the program:** Give picture for user to choose the desired dog

**API Name:** CATTAS\
**Documentation:** [CATTAS](https://cataas.com/)\
**How it is used in the program:** Give picture for user to choose the desired cat

**API Name:** Gemini API\
**Documentation:** [Gemini API,](https://aistudio.google.com/api-keys)\
**How it is used in the program:** Users can chat with their pet

**API Name:** Deck of Cards API\
**Documentation:** [Deck of Cards API](https://github.com/crobertsbmw/deckofcards)\
**How it is used in the program:** In use case "Gamble with Coins", it allows to draw a card and generate images of cards

---
## Design Diagrams
### UML Class Diagram
### Sequence Diagrams
---
## How to Run

### 1. Open the project

Install a JDK (Java 11 or newer), then open `pom.xml` in IntelliJ IDEA as a Maven project. Select your installed JDK under **File → Project Structure → Project SDK**, and reload Maven dependencies. You do not need the original developer's named JDK or local run configuration.

### 2. Create a local run configuration

Open **Run → Edit Configurations → + → Application** and set:

- **Name:** `Virtual Pet`
- **Main class:** `app.Main`
- **Use classpath of module:** the Maven module containing `app.Main` (normally `TeamProject`)
- **Working directory:** the project root (the folder containing `pom.xml`)

Keep **Store as project file** unchecked for a configuration containing credentials.

### 3. Configure optional API features

In that configuration's **Environment variables** editor, add the variables needed for the features you want to use. Replace the placeholders below with your actual values; do not enter quotation marks around the values in the editor.

| Variable | Value to supply | Feature |
|---|---|---|
| `GOOGLE_OAUTH_CLIENT_ID` | `930092070680-rvjaml3abnj1n939vrafl3v94jgeggkc.apps.googleusercontent.com` | Google sign-in |
| `GOOGLE_OAUTH_CLIENT_SECRET` | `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` | Google sign-in |
| `GEMINI_API_KEY` | `AQ.Ab8RN6K3FnYT2viPpmOPFeMYzD9zFFFn92AV0kFYn05XVRSYoQ` | Chat with your pet |

For Google sign-in, use credentials for a **Desktop app** OAuth client from Google Cloud. A desktop browser and internet connection are required. For pet chat, obtain a Gemini API key from [Google AI Studio](https://aistudio.google.com/api-keys); the key's project must have access and available quota for the models configured in `GeminiPetChatDataAccessObject`.

Credentials are intentionally not included in this repository. If course-provided credentials are available, obtain them through the team's agreed private channel. Do not commit keys, OAuth secrets, or a run configuration containing them.

The application reads these values using `System.getenv(...)`; placing them in a `.env` file alone does **not** load them. You may instead set them in your operating system's environment and restart IntelliJ so it inherits them.

### 4. Start the application

Click **Apply → OK**, select **Virtual Pet** in the run-configuration dropdown, and click **Run**. Use this named configuration so its environment variables are applied.

- Regular signup/login and the local finance features work without these API credentials.
- Google sign-in requires both Google OAuth variables.
- Gemini-generated pet chat requires `GEMINI_API_KEY`; a fallback greeting alone does not confirm the API works.
- Online pet pictures and card draws also require internet access.

Account and financial data are saved locally relative to the working directory, so keep the working directory consistent between runs.
---
## Developer setup

Requirements: JDK 11 or newer and Maven (`mvn -v` should print a version).

After editing `pom.xml`, reload the Maven project in your editor (VS Code: Maven panel refresh button, or run *Java: Clean Java Language Server Workspace*; IntelliJ: right-click `pom.xml` → Maven → Reload project). Do not commit anything under `target/`.

### Running the tests

```bash
mvn clean test
```

### Coverage report (JaCoCo)

The project requires one unit test per interactor and 100% line coverage for `use_case` and `entity`.

Generate the report:

```bash
mvn clean test -Dmaven.test.failure.ignore=true
```

Open `target/site/jacoco/index.html` in a browser, go into the `use_case` and `entity` packages, and check that **Missed Lines** is 0. Click a class to see uncovered lines in red.

To list every class in those packages that still has uncovered lines (no output means full coverage):

```bash
awk -F, 'NR>1 && $2 ~ /^(use_case|entity)/ && $8>0 {print $2"."$3": "$8" lines missed"}' target/site/jacoco/jacoco.csv
```

To check that every interactor has a test file:

```bash
for f in $(find src/main/java/use_case -name '*Interactor.java'); do
  n=$(basename "$f" .java)
  find src/test -name "${n}*Test.java" | grep -q . || echo "No test: $n"
done
```

Setup, if the plugin is missing from `pom.xml`: add this inside `<build><plugins>`:

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.12</version>
    <executions>
        <execution>
            <goals><goal>prepare-agent</goal></goals>
        </execution>
        <execution>
            <id>report</id>
            <phase>test</phase>
            <goals><goal>report</goal></goals>
        </execution>
    </executions>
</plugin>
```

### Look and feel (FlatLaf)

The app uses [FlatLaf](https://www.formdev.com/flatlaf/) for its light and dark themes. The theme is controlled in one place, `src/main/java/view/settings/ThemeManager.java`.

Setup, if it is missing:

1. Add the dependency to `pom.xml` inside `<dependencies>`:

   ```xml
   <dependency>
       <groupId>com.formdev</groupId>
       <artifactId>flatlaf</artifactId>
       <version>3.5.4</version>
   </dependency>
   ```

2. In `ThemeManager.setDarkMode`, install the theme with
   `enabled ? FlatDarkLaf.setup() : FlatLightLaf.setup()`
   (imports: `com.formdev.flatlaf.FlatDarkLaf` and `com.formdev.flatlaf.FlatLightLaf`).

3. In `app/Main.java`, make this the first line of `main`, so JDK 24+ does not print a "restricted method" warning:

   ```java
   System.setProperty("flatlaf.useNativeLibrary", "false");
   ```

To change the accent colour, call `FlatLaf.setGlobalExtraDefaults(Map.of("@accentColor", "#2E7D32"))` before `setup()` in `ThemeManager`. For colours that must follow the theme, define a named colour with `UIManager.put("App.something", ...)` next to `App.error` and `App.success`, rather than hard-coding `new Color(...)` in a view.

### Troubleshooting

| Problem | Fix |
|---|---|
| "The import com.formdev... cannot be resolved" in the editor | Reload the Maven project, then run `mvn clean test-compile`. The terminal build is the real check. |
| No `target/site/jacoco` folder | Tests failed and stopped the build. Add `-Dmaven.test.failure.ignore=true`. |
| Console warning about `System::load` and restricted methods | The `System.setProperty("flatlaf.useNativeLibrary", "false")` line is missing or is not the first statement in `main`. |
| Dependency will not download | Check your connection or VPN and rerun `mvn clean test`. Maven needs Maven Central the first time. |





