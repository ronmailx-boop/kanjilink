# Kanjilink: בדיקת ASO (1.12.2026)

מוצר: Kanjilink: Kanji Lock Screen (`app.vplusstudio.kanjilink`), ב-Production מ-25.11.2026, דף חנות רק ב-en-US.
**שום דבר לא שונה ב-Play.** מחכה לאישור של Ron על ה-diff בסעיף 4.

## 1. המצב היום (נתונים)
| מקור | נתון |
|---|---|
| Play bulk reports, נובמבר 2026 | 8 התקנות, 3 הסרות; 10 מבקרים בדף החנות, 5 התקינו (50%). כל התנועה ביום אחד: 25.11 |
| התקנות לפי מדינה | DE 2, IN 2, JP 1, CL 1, SA 1, ID 1 |
| מקור תנועה | Google מסווג הכול כ-"Other" (מעט מדי נתונים כדי לפרק לפי מילות חיפוש) |
| ביקורות | אין (ה-API החזיר רשימה ריקה) |
| דף חנות | כותרת 28/30, תיאור קצר 79/80, תיאור מלא 1,805/4,000, 6 צילומי מסך, feature graphic, סרטון פרומו |

## 2. דירוג בחיפוש ב-Play (US, ‏en_US, בדיקה ידנית מהשרת, 1.12.2026)
| חיפוש | מקום של Kanjilink |
|---|---|
| kanji lock screen | **1** |
| kanji wallpaper | 29 (מתוך 29 תוצאות שנטענו) |
| kanji widget | לא ב-20 הראשונים |
| kanji / learn kanji / jlpt kanji / daily kanji / kanji flashcards / kanji notification / japanese widget / learn japanese lock screen | לא ב-15–30 הראשונים |

המסקנה: את הביטוי "kanji lock screen" אנחנו כבר מחזיקים, אבל כמעט כל שאר החיפושים לא מגיעים אלינו.
אין לי נתוני נפח חיפוש (ל-Play אין כלי ציבורי לזה), לכן ההמלצות מבוססות על מי מדורג ועל איך הוא מנסח, ולא על מספרים.

## 3. מתחרים (דפי Play, ‏1.12.2026)
| אפליקציה | התקנות | דירוג | הטקסט שלהם |
|---|---|---|---|
| Kanji Widget (`com.nilevia.kanjiwidget`) | 5K+ | 4.9 | "A home-screen widget that teaches you kanji, hiragana & katakana" |
| ロック画面漢字 (`com.joymemory.kanji`, לקהל יפני) | 100K+ | 4.7 | לימוד קאנג'י ופתגמים במסך הנעילה, עם פרסומות |
| Japanese Study Kanji JLPT (`com.starnestkanjinew`) | 100K+ | 4.1 (4.4K) | — |
| Ringotan: Learn Japanese Kanji | 50K+ | 4.9 (1.39K) | כתיבת קאנג'י |
| I Love Kanji: Learn Kanji Fast | 100+ | — | "Kanji on your lock screen. JLPT N5 to N1. Hiragana & katakana too." |
| Japanese Lock Screen: JLPT N5 | 100+ | — | "JLPT N5–N2 vocabulary & Hiragana quizzes on your lock screen" |

- בחיפוש "kanji widget" המתחרה הישיר הוא Kanji Widget, עם 5K+ התקנות. המילה "widget" מופיעה גם בכותרת שלו וגם בתיאור הקצר.
- בחיפושים הכלליים (kanji, learn kanji) שולטות אפליקציות גדולות וותיקות. עם 10+ התקנות לא סביר שנגיע לשם בקרוב, ולכן כדאי לכוון לביטויים ארוכים וממוקדים: widget, ‏wallpaper, ‏lock screen.
- תלונות בביקורות 1–3 כוכבים: בדפים שנבדקו מצאתי רק ביקורת אחת (2 כוכבים, ‏Japanese Study Kanji JLPT), שמתלוננת על שיחות לא טבעיות. זה לא רלוונטי לנו. לא מצאתי תלונות שחוזרות על עצמן.

## 4. ההצעה (diff מול הדף הנוכחי)
ההחלטה: **הכותרת נשארת**, כי היא נותנת לנו מקום 1 ב-"kanji lock screen". את המילים widget, ‏wallpaper, ‏JLPT, ‏SRS ו-flashcard מכניסים לתיאור הקצר ולתיאור המלא, בלי להמציא אף פיצ'ר.
קובץ מלא: `store/en-US/listing.proposed.json` (כותרת 28, תיאור קצר 74, תיאור מלא 1,930 תווים).

```diff
### title
(no change)
### shortDescription
--- current
+++ proposed
@@ -1 +1 @@
-Learn Japanese kanji on your lock screen, in a widget and gentle notifications.
+Kanji widget & lock screen wallpaper: learn Japanese kanji, JLPT N5 to N1.
### fullDescription
--- current
+++ proposed
@@ -1 +1 @@
-Learn kanji every time you look at your phone.
+Learn Japanese kanji every time you look at your phone.
@@ -3 +3 @@
-Kanjilink puts one Japanese kanji where you already look: on your lock screen, in a home-screen widget and in a gentle notification every few hours. Each kanji shows its meaning and its on and kun readings, with romaji, so you can start from zero.
+Kanjilink puts one kanji where you already look: as your lock-screen wallpaper, in a kanji widget on your home screen and in a gentle notification every few hours. Each kanji shows its meaning and its on and kun readings, with romaji, so you can start learning kanji from zero.
@@ -5 +5 @@
-SPACED REPETITION THAT STAYS OUT OF YOUR WAY
+SPACED REPETITION (SRS) THAT STAYS OUT OF YOUR WAY
@@ -8 +8 @@
-• Kanji you have seen before appear without their meaning first, so you can test yourself before you reveal it.
+• Kanji you have seen before appear without their meaning first, like a flashcard, so you can test yourself before you reveal it.
@@ -11 +11 @@
-ON YOUR LOCK SCREEN
+KANJI LOCK SCREEN WALLPAPER
@@ -16,2 +16,2 @@
-WIDGETS
-• A small widget with the kanji, meaning and reading.
+KANJI WIDGET
+• A small home-screen widget with the kanji, meaning and reading.
@@ -21 +21 @@
-JLPT N5 TO N1
+JLPT N5, N4, N3, N2 AND N1
@@ -30,0 +31,2 @@
+The app is in English.
+
```

אפשרות לשלב הבא (לא עכשיו): אם אחרי 4 שבועות "kanji widget" עדיין לא בעשרים הראשונים, לנסות את הכותרת
`Kanjilink: Kanji Widget & JLPT` (30 תווים). הסיכון: נאבד את מקום 1 ב-"kanji lock screen".

## 5. צילומי מסך
יש 6 צילומים: מסך נעילה, כרטיס, בחן את עצמך, ווידג'טים, הגדרות, Pro. הם נקיים, ולכל אחד כותרת ברורה. הצעות:
1. **צילום 5 (הגדרות)** הוא החלש ביותר. כדאי להחליף אותו בצילום של **התראה עם הכפתורים "Again" / "I know it"**, שהיא פיצ'ר ייחודי. את ההגדרות אפשר להעביר לסוף.
2. **צילום 4 (ווידג'טים):** להראות את הווידג'ט על מסך בית אמיתי עם אייקונים, ולא על רקע כהה ריק. כך רואים מיד שזה ווידג'ט.
3. **צילום 1 (מסך נעילה):** כדאי לשים אותו במסגרת טלפון, כדי שיהיה ברור שזה מסך הנעילה האמיתי.
4. לשקול להוסיף את המילים "Kanji widget" ו-"Lock screen wallpaper" לכותרות שעל הצילומים. הטקסט על התמונה לא נכנס לחיפוש, אבל הוא עוזר להמרה.
המקור לצילומים: `tools/make_store_assets.py`. אפשר להכין גרסה חדשה אחרי אישור.

## 6. טיוטות תגובה לביקורות (עדיין אין ביקורות; תבניות באנגלית, Ron מגיב בעצמו)
- **באג / מסך נעילה לא מתחלף:** "Thanks for telling us. Some phones (for example with a custom lock screen) block apps from changing the lock-screen wallpaper. Could you write to vplusstudio.app@gmail.com with your phone model? We'd like to fix it."
- **מבקשים סדר כתיבה / מילים לדוגמה:** "Thank you! Stroke order and example words are on our list for a next version. We'll mention it in the release notes when it's there."
- **על המחיר:** "JLPT N5 stays free. Pro is one payment for N4–N1, with no subscription and no ads. Thanks for trying Kanjilink!"
- **ביקורת חיובית:** "Thank you, glad Kanjilink helps! 頑張って!"

## 7. צעדים הבאים מוצעים
1. Ron מאשר את ה-diff, ואז מעדכנים את en-US ב-Play דרך ה-API (dry run, ואחר כך `--commit`).
2. צילום מסך חדש של ההתראה, והחלפה של צילום 5.
3. בדיקת הדירוג שוב ב-1.1.2027 (אותם חיפושים), והשוואה לנתוני דצמבר.
4. דף חנות מתורגם (ES/PT/DE/FR) רק אחרי שהמשמעויות באפליקציה יתורגמו. עד אז, כדי לא להטעות, התיאור אומר "The app is in English".

מקורות: Play Developer API ו-bulk reports (חשבון Vplus Studio); דפי Google Play של האפליקציות שבטבלה ושל תוצאות החיפוש
(`play.google.com/store/search?q=...&c=apps&hl=en_US&gl=US`), נבדקו ב-1.12.2026; ‏[AppGoblin](https://appgoblin.info/apps/com.joymemory.kanji).
