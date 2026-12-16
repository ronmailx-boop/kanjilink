# Kanjilink: why no Pro purchases yet (12.12.2026)

Read-only check. Sources: Play bulk reports (`stats/installs/*_overview|country|language.csv`, `sales/salesreport_202612.zip`),
Android Publisher `oneTimeProducts/kanjilink_pro`, app code (`ui/Screens.kt`, `data/Study.kt`). Data up to 7.12.2026.

## Numbers
- 76 user installs since 25.11.2026 (54 since 1.12), 42 user uninstalls (about 55%), 41 active devices on 7.12.
- Pro purchases: 0 (no sales report for November; December has one sale, of Keyfit). Ron's test purchase was a license tester.
- Top countries: India 20, Germany 7, Indonesia 5, Japan 3, Spain 3. Device language: mostly English (en_GB 16, en_IN 14, en_US 8).

## Findings
1. **Users have not reached the paywall moment yet.** Free = N5 (79 kanji), default 5 new kanji a day, so the "You have met
   all 79 N5 kanji" card comes after about 16 days. Most installs are from the last 7-10 days. Zero sales is expected so far.
2. **The real leak is uninstalls (~55%), often on the install day.** No in-app analytics, so the cause is a guess. Likely ones:
   - Learners past N5 see N4-N1 locked in onboarding and have nothing to try for free.
   - The lock-screen wallpaper switch surprises people.
3. **Prices in some top countries are above the US price.** Play's automatic conversion includes local taxes:

   | Country | Price | About |
   |---|---|---|
   | US | $4.99 | $4.99 |
   | India | ₹550 | $6.5 |
   | Indonesia | IDR 91,000 | $5.6 |
   | Brazil | R$29.99 | $5 |
   | Germany, Spain, France, Portugal | €5.49 | $5.8 |
   | Israel | ₪16.90 | $4.6 |

## Recommendations (each needs Ron's approval)
1. **A free taste of every level:** the first 10 kanji of N4, N3, N2 and N1 free, then the paywall. Learners past N5 get
   something to use from day one, and see what Pro is like. App change and a new release.
2. **Lower prices where buying power is low:**
   - India ₹199-249
   - Indonesia IDR 39,000-49,000
   - Brazil R$14.99-19.99
   - Mexico and Latin America about 40% lower

   This is a Play price change with no new release. Keep US $4.99 and EUR €5.49.
3. **Measure without tracking:** the app promises no account and no tracking, so no analytics SDK. Read Play's
   uninstall and retention reports monthly, and re-check sales on 1.1.2027, when users who installed in early December
   reach the end of N5.
4. Then marketing (Buzz Builder): localized screenshots for es/pt/fr after 0.2.2 is live, community drafts, weekly plan.
