# 🎲 Betflix - Gambling Awareness Application

> **Project Goal:** To create an interactive Android application that simulates common gambling games in a controlled environment to educate users—specifically teenagers and young adults—on the mechanics of probability, financial risk, and the predatory nature of the gambling industry.
## App Demo (Click to Expand)

<details>
<summary></summary>

![Quiz Demo](demos/quiz.gif)
![Home Demo](demos/home.png)
![Games Demo](demos/games.png)
![Wallet Demo](demos/wallet.png)
![Stats Demo](demos/dashboard.png)
![Profile Demo](demos/profile.png)
![Notifications Demo](demos/notifications.png)
![Slots Demo](demos/slots_ugly.png)

</details>



## Table of Contents
* [Problem Statement](#-problem-statement)
* [Key Features](#-key-features)
* [Tech Stack](#-tech-stack)
* [App Mechanics](#-app-mechanics)
* [Database Layer](#-database-layer)
* [Installation](#-installation)
* [Contributors](#-contributors)

---

## Problem Statement
Online gambling has reached peak popularity due to aggressive social media advertising. Teenagers and young adults are increasingly exposed to easy-access gambling outlets without understanding the underlying mechanics that lead to addiction.

**Betflix** addresses this by providing a safe simulation where "winning" and "losing" have no real-world financial impact, but the psychological triggers and financial consequences are realistically modeled to discourage real gambling. This is all coupled within an app that interactively educates users about the risks of gambling and the consequences of debt.

---

## Key Features

### Game Simulations
Users can play fully functional recreations of popular casino games using **fake currency**.
* **Slots:** Interactive slot machine simulation.
* **Roulette:** Full roulette wheel logic and betting.
* **Blackjack:** Classic card game implementation.

### Realistic Economy & Bankruptcy
Unlike fun casino games, Betflix simulates the **desperation** of gambling addiction.
* **Money Sources:** Users start with "Pocket Money" but may be forced to unlock desperate funding sources like "Family Loans," "Work Embezzlement," "Welfare," or "Credit Card" debt as they lose money .
* **Selling Belongings:** Users can be forced to liquidate assets, ranging from a "Gaming Console" to a "Wedding Ring" .
* **Bankruptcy Events:** Specific badges and notifications trigger when a user hits "Rock Bottom" or is "Deep in Debt".

### Education & Quizzes
* **Fact Awareness:** "Did you know?" popups provide real-world statistics about gambling addiction and student debt.
* **Interactive Quizzes:** Modules covering probability and risks. Users earn rewards for passing quizzes (scoring >70%).
* **Extensible Content:** Quizzes and facts are stored in `strings.xml`, allowing content to be easily edited and expanded dynamically into view.

### Analytics Dashboard
* **Visual Data:** Uses MPAndroidChart to display Line Charts (Balance History) and Pie Charts (Wins vs. Losses, Games Played) .
* **Tracking:** Tracks total wagered, time spent gambling, sessions played, and biggest losses .

### Gamification
* **Badges:** Achievements like "Chasing Funds," "Eviction Notice," and "Quiz Whiz" unlock based on user behavior.
* **Profile System:** Custom avatars (via DiceBear API), levels, and XP progression based on app interaction.

---

## Tech Stack

* **Language:** Java
* **Architecture:** Single Activity with Fragments (Navigation Component).
* **Database:** SQLite (Custom `SQLiteOpenHelper` implementation).
* **UI Components:** Material Design 3, XML, Custom View Animators.
* **Libraries:**
    * **Glide:** For profile image loading and caching.
    * **MPAndroidChart:** For dashboard analytics graphs.
    * **DiceBear API:** For procedural avatar generation.

---

## App Structure

The application is structured into modular Managers to handle business logic:

* **`WalletManager`**: Handles all financial transactions, debts, money sources, and belongings.
* **`TransactionManager`**: Logs every wager, win, loss, quiz outcome, and welfare collection for the analytics engine.
* **`BadgeManager`**: Monitors user state to unlock achievements/badges.
* **`QuizManager`**: Manages educational content, scoring, and rewards.
* **`ProfileManager`**: Handles user progression, XP, and avatar customization.
* **`NotificationsManager`**: Handles in-app notifications and temporary overlays.

---

## Database Layer

* **`BetflixDatabase`**: Handles creation, upgrading, and deletion of tables.
* **`Database Managers`**: Each manager handles a specific table and its contents.
    * **`TransactionsDatabase`**: Records of all user wallet activity.
    * **`NotificationsDatabase`**: Persistent storage for user notifications.
    * **`MoneySourcesDatabase`**: Tracks sources of income, balances, and limits.
    * **`BelongingsDatabase`**: Tracks current assets and sold belongings.
    * **`QuizzesDatabase`**: Stores quiz status, progress, and completion timestamps.
* **`SharedPreferences`**: Key-value persistent storage for lightweight data:
    * **Profile data** (Username, Avatar settings).
    * **Stats** (Total won, sessions played).
    * **Badge completion** status.
    * **User settings** (Notification preferences).
* **`Data Models`**: Objects that represent data entities:
    * They serve as classes for both persistent database storage and temporary runtime storage.
    * Examples: `Transaction`, `Quiz`, `Notification`, `MoneySource`.
* **`Loading Data`**:
    * Data is loaded asynchronously from the database into memory (Data Models) on a background thread during app startup.
* **`Saving Data`**:
    * When Data Models are modified (e.g., a user places a wager), changes are committed to the database asynchronously to ensure data persistence without blocking the UI.

---

## Contributors

|     Name      | Role / Contribution                                                                                                                                                                                                                               |
|:-------------:|:--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
|  **Basi A** | **Project Lead & Core Architecture**<br> Created project layout, database handlers, business logic managers, fragments & communication, phone + tablet UI layouts for pages/fragments, general UI/UX utilities and structures, and documentation. |
| **Daniel G** | **Roulette Game**<br>Implemented gameplay logic and phone view for Roulette.                                                                                                                                                                      |
|  **Shawn P** | **Slots Game**<br>Implemented gameplay logic and phone view for Slots.                                                                                                                                                                            |
|  **Awais Z** | **Blackjack Game**<br>Implemented gameplay logic and phone view for Blackjack.                                                                                                                                                                    |
| **Carine B** | **N/A**                                                                                                                                                                                                                                           |