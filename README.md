# WICTeam9 – UCSD Dorm Flu Tracker
Women in Computing Team 9 project :)))

A website where UCSD students can anonymously report flu symptoms and see where reports are concentrated on a campus map. Reports expire automatically after 5 days.

- **Frontend:** HTML, CSS, JavaScript, MapLibre (`index.html`, `script.js`, `style.css`)
- **Backend:** Java, Spring Boot, Maven (`backend/` folder)
- **Database:** Firebase Firestore

---

## Setup

### 1. Running the website (frontend)

1. Open the `WICTeam9` folder in VS Code (**File → Open Folder**).
2. Install the **Live Server** extension (Extensions panel → search "Live Server").
3. Open `index.html` and click **Go Live** in the bottom-right corner of VS Code.
4. The site opens in your browser (usually at `http://127.0.0.1:5500/index.html`).

### 2. Installing Java (backend)

The backend needs **Java 27** (set in `backend/pom.xml`).

1. Go to [adoptium.net](https://adoptium.net) and download **Temurin JDK 27** for macOS.
   - Apple Silicon Macs (M1/M2/M3...): choose **aarch64**
   - Older Intel Macs: choose **x64**
2. Run the `.pkg` installer.
3. Check it worked. Open a new terminal and run:
   ```bash
   java -version
   ```
   It should mention **27**.

### 3. Setting up the Firebase key

The backend connects to Firebase using a private **key file** (a `.json` file).

> ⚠️ **Never put the key file inside the project folder and never commit it to GitHub.** Anyone with this file can read or delete our database.

You only need this if you're running the **backend** on your own computer.

1. **Get access to the Firebase project:** ask Riya to add your Google account as an **Editor**, then accept the invite email.
2. **Generate your own key:**
   - Go to [console.firebase.google.com](https://console.firebase.google.com) and open our project.
   - Click the **gear icon ⚙️** next to "Project Overview" → **Project settings** → **Service accounts** tab.
   - Under **Firebase Admin SDK**, click **Generate new private key** → **Generate key**.
   - A `.json` file downloads to your Downloads folder. **Only click Generate once.** Each click makes a new key.
   - Don't open, screenshot, or share the file.
3. **Move the key out of Downloads** into a folder **outside** the project:
   ```bash
   mkdir -p ~/secrets
   ```
   Find the key's file name:
   ```bash
   ls ~/Downloads/*adminsdk*.json
   ```
   Move and rename it (replace `PASTE-FILENAME-HERE` with the name from above):
   ```bash
   mv ~/Downloads/PASTE-FILENAME-HERE.json ~/secrets/wicteam9-firebase-key.json
   ```
4. **Tell your computer where the key is** by adding the `GOOGLE_APPLICATION_CREDENTIALS` environment variable to your terminal settings:
   ```bash
   echo 'export GOOGLE_APPLICATION_CREDENTIALS="$HOME/secrets/wicteam9-firebase-key.json"' >> ~/.zshrc
   ```
5. **Quit and reopen** VS Code (Cmd + Q) and any terminals so they pick up the change.
6. Check it worked:
   ```bash
   echo $GOOGLE_APPLICATION_CREDENTIALS
   ```
   It should print the path to your key file.

Without this step, the backend will fail to start.

**If a key is ever leaked** (pushed to GitHub, posted in a chat, etc.), delete it in the Firebase console under **Project settings → Service accounts → Manage service account permissions → Keys**, then generate a new one.

### 4. Running the backend

In a terminal (in VS Code: **Terminal → New Terminal**):

```bash
cd backend
./mvnw spring-boot:run
```

The first run downloads Maven and the project's libraries, so it can take a few minutes. The backend runs at `http://localhost:8080`. Press **Control + C** to stop it.

### 5. Letting the website talk to the backend (CORS)

Browsers block a website from calling a backend at a different address unless the backend allows it. This is called **CORS**.

The allowed website addresses are listed in `backend/src/main/resources/application.properties`:

```
flutracker.cors.allowed-origins=http://127.0.0.1:5500,http://localhost:5500
```

- These are the Live Server addresses, so local testing already works.
- **When the website is put online** (for example on GitHub Pages), add its address to this line, separated by a comma. Otherwise the live site won't be able to reach the backend.
- If the browser console shows an error mentioning **"CORS"**, the website's address is probably missing from this list.

---

## Team Git workflow

1. Work on **your own branch**, never directly on `main`.
2. Before starting, **Fetch origin** in GitHub Desktop, then **Branch → Update from main**.
3. Commit small changes with clear messages, then **Push origin**.
4. Open a **pull request** into `main` so Riya (Build Master) can review and merge it.
5. Never commit the Firebase key, `backend/target/`, or `.DS_Store` files (`.gitignore` blocks these).
