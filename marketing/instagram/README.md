# Kanjilink on Instagram (English)

Status: **account opened 3.12.2026**: https://www.instagram.com/kanjilink.app/ (via Vplus Browser; Ron typed the
confirmation code and password). Done: business account, category App Page (shown), name, bio, profile picture,
public email. 8 launch posts published 3.12.2026 via Vplus Browser (intro: https://www.instagram.com/kanjilink.app/p/DgfnSavjUXt/).
Open (Instagram app only): bio link, two-step verification, pin the intro post.

**Suspended 3.12.2026** about an hour after creation: the Reel (1080×1920 render of `video/promo-916` with the
YouTube audio) was refused twice ("could not share"), then Instagram asked for a phone number and a selfie (Ron did
them). Cause: 8 posts from the browser in ~20 minutes on a brand-new account. Rule since then (global CLAUDE.md,
`vplus-publishing` skill, Buzz Builder): at most 2–3 posts on a new account's first day, then ~1 a day; stop at the
first error. The Reel goes up at least one full day after the account is back. Images: `tools/make_instagram_posts.py`.

## Account
| Field | Value |
|---|---|
| Sign-up email (private) | `vplusstudio.app+kanjilink@gmail.com` (lands in the normal vplusstudio.app inbox) |
| Username | `kanjilink.app` (fallbacks: `kanjilink.japanese`, `kanjilink_app`) |
| Name | `Kanjilink · Learn Kanji` |
| Category | App Page (Hebrew menu: דף האפליקציה), Business account, show category on profile |
| Public contact email | `vplusstudio.app@gmail.com` |
| Profile picture | `profile.png` (the app icon) |
| Link title | `Get it on Google Play` |
| Link | `https://play.google.com/store/apps/details?id=app.vplusstudio.kanjilink&utm_source=instagram&utm_medium=social&utm_campaign=bio` |
| Second link (optional) | `Watch the 30-second demo` → `https://www.youtube.com/watch?v=T57MpnJ5s4Q` |

Bio (132 of 150 characters):
```
Learn a Japanese kanji every time you look at your phone 字
Lock screen · widget · notifications
JLPT N5 free · no ads, no account ⬇️
```

## Launch posts (all existing content: Play store page + YouTube)
Upload **from the bottom up**: post 9 first, post 1 last, so the intro shows first on the profile.
Images in `posts/` (1080×1350). For the Reel use the promo video file (`video/promo-916`, 9:16, 37 s).

### 9 · `posts/08.png`: quiet hours
```
No kanji at 3 a.m. 😴
Set quiet hours, choose how often a new kanji appears (every 1 to 6 hours) and how many new kanji a day (3 to 15).

Link in bio.
#kanji #learnjapanese #japanesestudy
```

### 8 · `posts/07.png`: JLPT N5 free, Pro
```
JLPT N5 (79 kanji) is free.
Kanjilink Pro unlocks N4, N3, N2 and N1, all 2,211 kanji, with one payment. No subscription.

Link in bio.
#JLPT #JLPTN5 #kanji #learnjapanese
```

### 7 · `posts/06.png`: widget
```
A kanji widget for your home screen.
Small: kanji, meaning and reading. Stretch it wide for the full meaning and both readings. Light and dark, following your phone.

Link in bio.
#kanji #androidwidget #learnjapanese #japaneselanguage
```

### 6 · `posts/05.png`: test yourself
```
Seen this one before? 国
Kanji you have already met come back without their meaning first, like a flashcard. Guess, then tap "Show meaning".
(Answer: country · コク koku · くに kuni)

#kanji #flashcards #spacedrepetition #japanesestudy
```

### 5 · `posts/04.png`: answer from the notification
```
Answer without opening the app.
"I know it" → the kanji comes back tomorrow, then in a few days, then weeks.
"Again" → you see it again in 10 minutes.
That's spaced repetition, built into a notification.

#spacedrepetition #kanji #learnjapanese
```

### 4 · `posts/03.png`: meaning and readings
```
学 · study, learning, science
On reading: ガク gaku
Kun reading: まな(ぶ) mana(bu)
Every kanji shows its meaning and both readings, with romaji, so you can start from zero.

#kanji #hiragana #katakana #learnjapanese #japanesebeginner
```

### 3 · `posts/02.png`: lock screen
```
Your lock screen, now a kanji teacher.
Kanjilink can set your lock-screen wallpaper to the current kanji, in three styles: Night, Paper or Indigo.

Link in bio.
#kanji #lockscreen #learnjapanese #japanese
```

### 2 · Reel: the promo video (37 s, from YouTube)
Cover: the first frame or `posts/01.png`. Share to feed: on.
```
What if every glance at your phone taught you a kanji? 📱→字
Kanjilink: one Japanese kanji on your lock screen, in a widget and in a gentle notification every few hours.
2,211 kanji from JLPT N5 to N1. No account. No ads.

Free on Google Play, link in bio.
#kanji #learnjapanese #JLPT #japanesestudy #nihongo
```

### 1 · `posts/01.png`: intro (upload last, pin it)
```
Hi! This is Kanjilink 👋
An Android app that teaches you Japanese kanji where you already look: your lock screen, a home-screen widget and a notification every few hours.

• 2,211 kanji, JLPT N5 to N1, easiest first
• Meaning + on/kun readings, with romaji
• Spaced repetition: "I know it" or "Again"
• JLPT N5 free · no account, no ads, no tracking

Free on Google Play, link in bio.
#kanji #learnjapanese #JLPT #nihongo #japaneselanguage #studyjapanese
```

## Notes
- Every claim above comes from the Play listing (`store/en-US/listing.json`) and the app; no invented numbers or reviews.
- Kanji data credit (KANJIDIC2, EDRDG, CC BY-SA 4.0) is in the app and on Play; Instagram posts show app screens only.
- Skip contact sync and suggested follows (they push Ron's Israeli contacts to an English account).
- Next: a weekly posting plan with Buzz Builder (`/weekly-plan kanjilink`), e.g. one "kanji of the day" post per week.
