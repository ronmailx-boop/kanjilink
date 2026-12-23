# Kanjilink: Project State

## Current Focus
**Stopped at (21.12.2026):** fix for the Play review of 15.12 (3/5, "Jue Viole Grace", realme C21-Y, Android 11, app 0.2.2 (54):
"same character 日 for 3 days, changing settings changed nothing"). Branch `fix/kanji-rotation-stuck`, versionName **0.3.2**
(versionCode comes from the CI run number). Merged and on Internal testing (draft), see below.
- Cause: the kanji changed **only** when the WorkManager `RotationWorker` ran. realme/OPPO (ColorOS) battery saving stops
  background work for apps that are not whitelisted, so the worker never ran; opening the app or the widget only re-read
  `currentKanji` (日 = first N5 kanji), and Settings changes (interval, words per day, notifications) only rescheduled the worker
  with a full initial delay, so nothing visible changed. Also: after a backup restore the prefs come back but the worker does not
  (it was scheduled only at onboarding).
- [x] `Prefs.currentSince` + `Study.rotateIfDue()` / `msUntilRotation()`: rotation by elapsed time since the kanji was picked
  (0 = old install: rotates at the first check, so stuck users move on right after updating).
- [x] Catch-up when the app opens (`MainActivity.refresh`), and in the widget (`updatePeriodMillis` 0 -> 30 min; `onUpdate`
  rotates when due and posts the notification). Worker uses `rotateIfDue` with 20 min slack (no double rotation).
- [x] Worker scheduled (KEEP) at every app start; first run = time left until the next rotation.
- [x] Settings: changing interval / words per day / turning notifications on applies at once (rotates if due, shows the notification).
- [x] Test `StudyTest.rotatesByElapsedTimeWithoutTheWorker`.
- [x] 23.12.2026 Ron approved: merged together with branch `rating-prompt` (Google Play In-App Review,
  `com.google.android.play:review:2.0.2`, `RatingPrompt.kt`: asked once after 7 "I know it" answers; Google decides if the
  sheet shows) and the kanji.json refresh (KANJIDIC2 2026-350) into one release 0.3.2.
- [x] 23.12.2026: merged (PR #34, squash 0987da1). CI run 85 built the signed AAB; **0.3.2 (85) uploaded to Internal testing
  as a draft** with `store/release-notes-0.3.2.md` (5 languages). Verified with `play_check.py`: internal = 0.3.2 (85) draft,
  production = 0.3.1 (71).
- [ ] Ron: Internal testing -> Edit release -> Save and publish; check on the phone (kanji changes after the interval, also
  with the app closed; the widget catches up); then promote to Production; then reply to the review (draft below).
  Draft reply: "Thank you for reporting this, and sorry for the trouble! You found a real bug: on some phones (realme, OPPO
  and others) battery saving stopped the kanji from changing, and settings changes didn't apply right away. Version 0.3.2
  fixes both: the kanji now changes on time and catches up as soon as you open the app or look at the widget. It will reach
  Google Play soon. If anything still looks wrong, please write to us. We'd love to hear from you."

**Stopped at (12.12.2026, night):** 0.3.1 (71) **approved and live in Production**. New English "what's new" video (9:16,
51 s: example words, Listen with the Japanese voice, tap one word, every level free to try), project `video/promo-031/`,
**public on YouTube**: https://www.youtube.com/watch?v=metPCklKF4g (Ron approved), added to the playlist PLc3dU03OCBh8.
The Play en-US store video stays T57MpnJ5s4Q (Ron: no need to change).
Next: ES/PT/FR versions of the new video (if Ron wants); marketing for 0.3.1.

**Stopped at (12.12.2026, evening):** 0.3.1 (71) **sent to Production review** in Vplus Browser (promoted from Internal
testing, 100% rollout, release notes 5/5 languages, replaces 0.2.2 (54); Ron confirmed on the phone). 0.2.2 was approved and
published on 11.12. Managed publishing is off, so 0.3.1 goes live automatically when Google approves (usually up to 7 days).
Next: check the review result (Publishing overview / `play_check.py`), then marketing for the new features.

**Stopped at (12.12.2026, later):** 0.3.1 merged (PR #28) and versionCode 71 uploaded to **Internal testing as a draft**
(replaced the 0.3.0 (69) draft), then **rolled out to internal testers** on Ron's request (status completed, verified).
0.3.1 = clearer Listen, from a pronunciation check (below).
- [x] Speech rate 0.85; 150 ms silence before speaking (Google TTS test: first consonant clipped, ka heard as ga);
  450 ms pause between readings (`Speaker.speakAll`); tap one reading on the card to hear only it. Test `listenParts`.
- [x] Release notes `store/release-notes-0.3.1.md` (cover 0.3.0 too: 0.3.0 never reached users). versionName 0.3.1.
- Pronunciation check (free, scratchpad only): 200 items (102 readings, 98 example words) spoken by TTS, transcribed by
  Whisper turbo. Open JTalk 158/200 after a second pass; Google Cloud TTS ja-JP-Standard-A 151/200 (words 84/98,
  readings 67/102; 602 chars, within the free tier). No wrong kana found: misses are homophones (湖畔 -> ごはん) and
  single morae said alone (ミ -> "2"), plus the clipped first consonant fixed above.
Done since: Ron checked 0.3.1 on his phone (screenshots OK); 0.2.2 approved; 0.3.1 sent to Production review (above).

**0.3.0 (12.12.2026):** merged (PR #27): free taste of every level (all N5 + first 10 of N4-N1), up to 3 JMdict example
words per kanji (card, notification, wide widget), Listen with Android TTS, JMdict attribution. versionCode 69 uploaded
to Internal testing as a **draft** (Ron declined rolling it out by API). Reports: `marketing/reports/2026-12-12-*`.

**Stopped at (11.12.2026, end of day):** ES/PT/FR promo videos done and merged (PR #25): public on YouTube
(ES 4PfIOhCuHRI, PT SiT_a8TEf6Q, FR zw3EgU3m8ow), playlist PLc3dU03OCBh8 (EN+ES+PT+FR), and set as the store video on
Play es-419, es-ES, pt-BR, fr-FR (verified). Nothing open from this task.
Next tomorrow: check Google's review of 0.2.2 (below); then marketing in the new languages (e.g. store screenshots
per language, or posts with the new videos).

**Earlier the same day:** 0.2.2 (versionCode 54) sent to **Production review** (prepared in Vplus Browser, Ron pressed
Save + "Send for review"; 100% rollout, replaces 0.1.0 (3); summary notes `store/release-notes-54-production.md`; managed
publishing off = goes live automatically when approved). Verified: `play_check.py` production = 54, internal = 54.
Next: wait for Google's review e-mail, then check that Production users get 0.2.2 (`play_check.py` + Play page).
Earlier (23.11.2026): v3 (0.1.0) went to Production review and is live.

**Next steps:**
1. Wait for Google's review e-mail. If rejected: read the reason and fix (app access uses the review code; the code is
   only in Play Console's App access form and in Ron's file `kanjilink-review-code.txt`).
2. [x] Native debug symbols: tried in 0.2.0, nothing to upload (only a stripped androidx lib). Warning can be ignored.
3. After launch: marketing with Buzz Builder (store listing translations ES/PT/FR/DE, posts).
   - [x] ASO review 1.12.2026: `marketing/reports/2026-12-01-kanjilink-aso.md`; new en-US short + full description approved by Ron and committed to Play 1.12.2026 (`store/en-US/listing.json`). New 7 screenshots (phone frame, notification with Again/I know it, home-screen widget; settings moved last) generated with `tools/make_store_assets.py`, uploaded to Play en-US 1.12.2026 after Ron's approval (verified identical). Next: re-check search ranks on 1.1.2027 (see the ASO report).
   - [x] English promo video 9:16 (27.11.2026): https://www.youtube.com/watch?v=T57MpnJ5s4Q (public),
     on the Play en-US store page. Project `video/promo-916/`, details in `video/README.md`.
   - [x] Promo videos ES / PT-BR / FR 9:16 (11.12.2026, Ron approved public + Play): app screens and on-screen text in each
     language (`video/make_localized.py`, `tools/make_video_screens.py`, `VideoScreensTest`), ElevenLabs voices Renata / Mayla / Camille.
     ES https://www.youtube.com/watch?v=4PfIOhCuHRI (Play es-419 + es-ES), PT https://www.youtube.com/watch?v=SiT_a8TEf6Q (Play pt-BR),
     FR https://www.youtube.com/watch?v=zw3EgU3m8ow (Play fr-FR); all public. Playlist "Kanjilink – Learn Japanese Kanji"
     (EN, ES, PT, FR; titles localized en/es/pt/fr): https://www.youtube.com/playlist?list=PLc3dU03OCBh8. Verified with `play_check.py`.
   - [x] Instagram (English) prepared 3.12.2026: `marketing/instagram/README.md` (account details, bio, 9 launch posts with captions, images from `tools/make_instagram_posts.py`). Account @kanjilink.app opened 3.12.2026 (https://www.instagram.com/kanjilink.app/, sign-up vplusstudio.app+kanjilink@gmail.com, business / App Page, bio + picture). 8 launch posts published 3.12.2026. [ ] Ron in the Instagram app: bio link, 2FA, pin the intro post, Reel (promo video).
   - [x] Translations ES/PT/FR (branch `translations-es-pt-fr`, 11.12.2026, Ron chose these three): app text in
     `values-es`, `values-pt`, `values-fr`; kanji meanings from KANJIDIC2 (`m_es`/`m_fr`/`m_pt` in kanji.json, rebuilt by the
     "Kanji data" workflow; English fallback where KANJIDIC2 has none); store listings `store/{es-419,es-ES,pt-BR,fr-FR}/listing.json`
     (button and style names match the app text). Merged to main 11.12.2026 with Ron's yes; nothing in Play yet. The release AAB and
     the 4 listings go to Play only after Ron's separate yes. Per-app language picker on Android 13+ (generateLocaleConfig).
     **In Play 11.12.2026 (Ron approved):** versionCode 34 (0.1.0) is a **draft on Internal testing** with release notes
     en-US/es-419/es-ES/pt-BR/fr-FR (`store/release-notes-34.md`); new listings es-419, es-ES, pt-BR, fr-FR (text only,
     graphics fall back to en-US). Verified with `play_check.py`. Meanings coverage: es 2211/2211, fr 1992, pt 1929 (rest English).
     No in-app language menu: the app follows the phone language; Android 13+ Settings > Apps > Kanjilink > Language.
     [x] 11.12.2026: rolled out to internal testers (Play Console via Vplus Browser, Ron approved); `play_check.py`:
     internal = 34 completed. Only warning: no native debug symbols (see step 2). Publishing overview: nothing pending.
     Ron's phone test of 34: es/fr OK; pt showed English UI text (Play installed only the phone's language split);
     stat labels were cut ("day str…", "días se…", "jour d'a…").
   - [x] 0.2.0 (versionCode 41, PR #17, 11.12.2026): language split off (`bundle.language.enableSplit = false`), in-app
     Settings > Language (phone / en / es / fr / pt; Android 13+ = system per-app language, older = prefs + `AppLanguage.wrap`),
     stat labels wrap to 2 lines, es/pt "Un/Um kanji nuevo/novo cada", fr "Heures de silence", `LocalizedScreenshotTest`.
     `ndk.debugSymbolLevel` is set but no symbols are produced: the only native lib is androidx `libandroidx.graphics.path.so`
     (shipped stripped), so Play's symbols warning stays; ignore it.
     In Play 11.12.2026 (Ron approved): 41 **rolled out on Internal testing** via the API (release notes
     `store/release-notes-41.md`), verified with `play_check.py`. Tester link: https://play.google.com/apps/internaltest/4700108984090628208
     [x] Ron checked 41 on the phone: Portuguese works; large-font layout issues in es/fr/pt -> fixed in 0.2.1.
   - [x] 0.2.1 (versionCode 49, PR #19, 11.12.2026): `FitText` (custom Layout + TextMeasurer, shrinks to 60% so words never
     break; centered) for stat labels and answer-button labels; answer buttons equal height, 24dp corners; pt lock_toggle
     wording; large-font screenshot tests (`lang-*-home-large-font.png`, fontScale 1.5). In Play 11.12.2026 (Ron approved):
     49 **rolled out on Internal testing** (notes `store/release-notes-49.md`), verified: internal = 49 completed,
     production = 3 unchanged.
     [x] Ron checked 49 on the phone (11.12.2026), large font in en/es/fr/pt: all OK.
   - [x] 0.2.2 (versionCode 54, PR #21, 11.12.2026): quiet-hours From/To labels share the width of the wider label, so
     the two hour pickers line up (were off in English); large-font Settings screenshot tests
     (`lang-*-settings-large-font.png`). In Play 11.12.2026 (Ron approved): 54 **rolled out on Internal testing**
     (notes `store/release-notes-54.md`), verified: internal = 54 completed, production = 3 unchanged.
     [x] Ron updated from Play and checked: hours line up (11.12.2026).
     [x] 54 promoted to **Production** (11.12.2026): Claude prepared it in Ron's Vplus Browser, Ron pressed Save and
     "Send for review". Full rollout (100%), replaces 3 (0.1.0). Production notes = summary of everything since 0.1.0
     (languages, Settings > Language, large-font fixes), en-US/es-419/es-ES/fr-FR/pt-BR. Verified via API:
     production = 54 completed; Publishing overview = "changes in review", managed publishing off (goes live when approved).
     [ ] Wait for Google's review of 54; then check that production users get 0.2.2.
4. Later features: stroke order (KanjiVG), example words (JMdict).

**How releases work:** push to `main` → GitHub Actions "Android build" builds a signed AAB (`kanjilink-release-aab`
artifact, versionCode = run number). Upload to Internal testing with the `vplus-publishing` skill
(`play_upload.py`, draft) after Ron approves; Ron promotes to Production in Play Console.

## Decisions
- Revert point for the v0.2 design polish: PR #5 (squash commit 08b0e0e). "Restore the previous design" = revert it.
- Name **Kanjilink**, package `app.vplusstudio.kanjilink` (permanent once created in Play).
- Native Kotlin + Jetpack Compose (lock-screen wallpaper, widget and scheduled notifications need native).
- No server, no account; progress in `filesDir/cards.json` + SharedPreferences.
- English UI first. Markets: US/UK/CA/AU, then FR/ES/PT (meanings partly in KANJIDIC2), then DE.
- Data: KANJIDIC2 (EDRDG, CC BY-SA 4.0) + Waller JLPT levels via kanji-data (MIT). No WaniKani content.
- Basis: verified $6.9K MRR iOS app (TrustMRR `japanese-education-app`), see agents repo report 2026-11-22.

## MVP v0.1
- [x] Data builder `tools/build_kanji_data.py` → 2,211 kanji N5–N1, romaji, okurigana as まな(ぶ)
- [x] Spaced repetition (light SM-2), daily new-kanji limit, streak
- [x] Rotation every 1–6 h (WorkManager): next kanji → notification, lock-screen wallpaper, widget
- [x] Notification with "Again" / "I know it" actions; quiet hours; Android 13 permission request
- [x] Lock-screen wallpaper, 3 themes (Night, Paper, Indigo), Japanese glyph locale
- [x] Home-screen widget (RemoteViews, glyph drawn as bitmap)
- [x] Screens: onboarding, home, review session, settings, sources & licences (EDRDG duty)
- [x] Tests: 5 logic + 3 screenshot (Robolectric), all green; release AAB builds with R8
- [x] GitHub Actions: tests + debug APK + screenshots; signed AAB when secrets exist

## Store release (v1.0)
- [x] Upload key created (PKCS12, alias kanjilink-upload, SHA-256 12:29:A3:…:96:64); sent to Ron as a file, not in git
- [x] Play Billing 8.3.0: one-time `kanjilink_pro`; free = N5 path; Pro = N4–N1; paywall, upgrade card, restore
- [x] Website `site/` for kanjilink.vplusstudio.app (privacy, terms, accessibility) + `wrangler.jsonc` + deploy workflow
- [x] Hebrew legal docs in `docs/legal/` (privacy, terms, cookies, accessibility); contact vplusstudio.app@gmail.com
- [x] CI artifacts: debug APK 14 days (not on PRs), release AAB 30 days, screenshots only on failure (7 days)
- [x] Store listing en-US (`store/en-US/listing.json`), icon 512, feature graphic, 6 screenshots (`tools/make_store_assets.py`)
- [x] Signed release AAB builds locally (fixed lint: androidx.fragment 1.8.8)
- [x] Secrets added; site live at https://kanjilink.vplusstudio.app (Cloudflare Worker "kanjilink", 23.11.2026)
- [x] App created in Play Console (app.vplusstudio.kanjilink); versionCode 2 (0.1.0) rolled out to Internal testing by Ron
- [x] Via API (approved 23.11.2026): en-US listing text, icon, feature graphic, 6 screenshots (verified identical);
      contact email vplusstudio.app@gmail.com, website https://vplusstudio.app;
      one-time product `kanjilink_pro` ACTIVE, $4.99 with Google's regional conversion (regions version 2026/01)
- [x] versionCode 3 (review code) rolled out to Internal testing; test purchase of Pro worked on Ron's phone (23.11.2026)
- [x] Ron filled the App content forms (app access with review code, content rating, target audience 13+, ads,
      data safety, privacy, business status + terms URL) – the API cannot read them; check the Dashboard
- [x] Ron: promote to Production when ready (API has no Production permission): 54 sent for review 11.12.2026

## Next
- [x] First test on Ron's phone: works (2026-11-23)
- [x] Fix: chip rows wrap (large font); UI forced LTR on RTL phones; one-line page titles
- [x] Answer buttons show the next review time; toast after answering; self-test (hidden meaning) for seen kanji
- [x] Fixes: "1 stroke", one-line stat labels, "xxx radical (no. N)" meanings removed from data
- [x] Large-font fixes: captions "in 10 min" / "in 1 day" wrap instead of being cut, stat label "N5",
      each reading (kana + romaji) kept together, aligned On/Kun column
- [x] Design polish (v0.2, same look): 字 icon from the real Noto Serif JP glyph; bundled Noto Serif JP for all
      kanji; app mark in headers; stats panel with level progress bar; card/panel styling; settings icon;
      settings in grouped panels; review progress bar; widget redesign (light/dark, small 2x2 + wide layout)
- [x] Kanji style setting: Sans (Noto Sans JP, default, closest to handwriting) / Serif (Noto Serif JP, book style);
      applies to app, widget and lock screen. The app mark and launcher icon stay serif.
- [ ] More device checks (Samsung/Xiaomi lock screen, widget)
- [ ] Pro unlock via Play Billing (decide: one-time vs subscription; suggested free = N5)
- [ ] Upload key + repo secrets (ANDROID_KEYSTORE_BASE64, ANDROID_KEYSTORE_PASSWORD, ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD)
- [ ] Create the app in Play Console, first manual AAB upload to Internal testing
- [ ] Privacy policy (English for Play + `docs/legal/` per CLAUDE.md), store listing, screenshots
- [ ] Trademark check for "Kanjilink" (USPTO, EUIPO)
- [ ] Stroke order (KanjiVG, CC BY-SA 3.0) and example words (JMdict) – v0.2
- [x] Translate meanings/UI: FR, ES, PT (merged 11.12.2026; Play upload waits for Ron's yes)

## Notes
- Local tests: Robolectric's runtime jar is fetched by Gradle (`copyRobolectricJars`). In the Claude cloud
  Maven Central may answer 429; download the jar from Google's mirror into `app/build/robolectric-jars/`
  and run with `-x copyRobolectricJars`.
