# QuizQuest

QuizQuest is an Android quiz app built with Kotlin and Jetpack Compose. It includes
Math, IT, and Science quizzes and a history of completed attempts.

## Online question source

Choose **Easy**, **Medium**, or **Hard** and **3**, **5**, or **10** questions
on the topics screen. QuizQuest requests multiple-choice questions from [Open Trivia Database](https://opentdb.com/). The API requires an internet
connection and does not require an API key. Open Trivia Database asks clients to
wait at least five seconds between requests from the same IP address.

Question content returned by Open Trivia Database is licensed under
[CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/).
QuizQuest decodes question text and shuffles the answer order before display.

## Theme setting

Use **Dark theme** on the topic selection screen to switch between the QuizQuest
light and dark color schemes. The app follows the device theme until you make a
selection. After that, Preferences DataStore keeps your choice for the next launch.

To check it on a device, select dark mode, close the app completely, and reopen it.
Repeat with light mode. The **Dark theme** switch should reflect the saved choice,
and the quiz, results, and history should use the same colors as the topics screen.

## Saved quiz history

QuizQuest writes each completed attempt to an on-device Room database. Open
**History** to see the newest attempts first. Add or change a note with
**Edit note**. Use **Delete** and confirm to remove the attempt and its note.

To verify persistence, finish two quizzes, edit a note on one attempt, and delete
the other. Close the app completely and reopen it. History should still show the
remaining attempt and its note. The earlier in-memory history from Week 12 is
available only within the original app session.


## Statistics

Open **History → Statistics** to see your attempt count, overall accuracy, best
score, and accuracy for each topic. Overall accuracy divides all correct answers
by all questions, so longer quizzes contribute more. The statistics refresh when
a saved attempt is added or deleted.

## Project structure

QuizQuest uses Kotlin, Jetpack Compose, and Navigation Compose for the interface.
ViewModels expose state to Compose with StateFlow. Retrofit and Kotlin
Serialization retrieve and parse online questions. Room stores attempts and
notes, and Preferences DataStore saves the selected theme.

Week 14 contributions are organized in four areas:

- Alan — CSV file writer and quiz configuration controls.
- Nurzhan — quiz configuration, retry, progress, and navigation.
- Ayaulym — statistics, screen presentation, and documentation.
- Gauhar — history filters, sorting, and the export interaction.

## Filter and export history

Use the topic chips to filter the history. Choose **Newest first** or
**Highest score** to change the order. Highest score compares percentages, so
attempts with different numbers of questions can be compared.

Choose **Export History**, then select a destination and filename in Android's
system file picker. The UTF-8 CSV includes all saved attempts and their notes.
Filters and sorting affect the display only. Export uses locally saved results
and can be used without a network connection.
