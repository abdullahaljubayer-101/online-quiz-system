# 📝 Online Quiz System

<p>
  <img alt="Java 21+" src="https://img.shields.io/badge/Java-21+-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white">
  <img alt="JavaFX" src="https://img.shields.io/badge/desktop_app-JavaFX-4A3FB0?style=for-the-badge">
  <img alt="License: MIT" src="https://img.shields.io/badge/license-MIT-3FB950?style=for-the-badge">
</p>

A desktop app for short quizzes. A teacher writes 10 questions, and a student answers them in 10 minutes and sees the mark right away.

I built the first version in 2022 to learn JavaFX, and later fixed its bugs and gave it a cleaner design.

### 🔗 [Try the live demo](https://online-quiz-javafx.vercel.app)

It runs in your browser, nothing to install. It works best on a computer, and the first start can take up to a minute. The free demo starts fresh after 5 to 10 minutes.

## 📸 Screenshots

| Taking the quiz | Seeing the result |
| --- | --- |
| ![Student screen with questions, a timer and a submit button](screenshots/quiz.png) | ![Result with right answers in green and a wrong one in red](screenshots/result.png) |

![Teacher screen with a question, four options and the right one selected](screenshots/teacher.png)

## ✨ What it does

**👩‍🏫 Teacher**

- Write 10 questions with 4 options each, and select the right one
- Open the saved quiz again and change it

**🧑‍🎓 Student**

- Answer the questions while a 10 minute timer counts down
- Get a warning if some questions are not answered
- See the mark, with right answers in green and wrong ones in red
- When the time is up, the quiz is submitted by itself

## 🚀 Run it on your computer

You need [Java 21 or newer](https://adoptium.net). Everything else is downloaded the first time.

```bash
git clone https://github.com/abdullahaljubayer-101/online-quiz-system.git
cd online-quiz-system
./mvnw javafx:run
```

On Windows, use `mvnw.cmd javafx:run` for the last line.

A sample quiz is included. It is saved in `data/quiz.txt`.

## 📂 What's inside

```text
online-quiz-system/
├── src/main/
│   ├── java/quiz/
│   │   ├── Main.java      # starts the app
│   │   ├── ui/            # what happens on each screen
│   │   ├── store/         # reads and writes the quiz file
│   │   └── model/         # a question
│   └── resources/quiz/    # how the screens look
├── data/                  # the saved quiz
├── web/                   # puts the same app on a web page
└── screenshots/
```

## 🧠 What I practiced

- Building screens with JavaFX and FXML, and moving between them
- Making a countdown timer
- Checking what the user typed before saving it

The live demo runs the real app on a small server and shows it in the browser with [noVNC](https://novnc.com).

## 📄 License

[MIT](LICENSE). You are free to use, change and share this code.

---

Made by **Abdullah Al Jubayer** · [GitHub](https://github.com/abdullahaljubayer-101) · [Portfolio](https://abdullahaljubayer.com)
