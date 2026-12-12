# Kanjilink promo video (EN, 9:16)

- Project: `promo-916/` (HyperFrames 0.9.26, 1080x1920, 37.5 s). Real app screens from `store/en-US/phoneScreenshots` (cropped to the card).
- Voice: ElevenLabs "Laurel - Warm, Kind & Confident" (`hGVeHdJEcfHv6D6RUSiY`), model eleven_v4, take 2 of 2.
- Music: ElevenLabs Sound Effects v3, 30 s loop (koto + electric piano lo-fi), take 2 of 3, ducked under the voice.
- Mix: `assets/soundtrack.mp3` (not in git) = voice + music, loudnorm -16 LUFS.
- Render: `cd promo-916 && npx --yes hyperframes@0.9.26 render -q delivery -o ../out/promo.mp4`
- YouTube metadata: `promo-916/meta.json`. YouTube: https://www.youtube.com/watch?v=T57MpnJ5s4Q (public, 27.11.2026; also on the Play en-US store page)

## Script
You look at your phone all day. What if every glance taught you a kanji? Meet Kanjilink. One Japanese kanji, right on
your lock screen, in a home-screen widget, and in a gentle notification every few hours. You see its meaning and both
readings, with romaji, so you can start from zero. Tap "I know it", and it comes back tomorrow. Tap "Again", and you'll
see it in ten minutes. Over two thousand kanji, from JLPT N5 to N1. No account. No ads. Just learning, every time you
look. Kanjilink. Free on Google Play.

# Localized versions (ES / PT-BR / FR, 9:16, 11.12.2026)

Playlist (EN, ES, PT, FR): https://www.youtube.com/playlist?list=PLc3dU03OCBh8

Same design and length as the English video (1080x1920, 37.5 s). Audio from the ElevenLabs flow
"Kanjilink promo ES/PT/FR 9:16" (`WUVs9Qp11O1GGqWiu3gb`). Music for all three: Sound Effects v3, 30 s lo-fi koto loop
(session `pn5fLdbKKMeB9fsv6TO4`, generation `PhBYkcSUUATPC4EydB0b`).

How to build (from the repo root):
1. `python3 video/make_localized.py video/promo-916 es pt fr`: copies the EN project, swaps the on-screen text and
   moves scenes/animations to each narration's word timestamps (`TIMING` in the script).
2. App screens in each language: `./gradlew testDebugUnitTest --tests '*VideoScreensTest'` (or take the `screenshots`
   artifact of the "Android build" workflow), then `python3 tools/make_video_screens.py es pt fr` (screen1 lock screen,
   screen2 app home, screen4 widgets). es/pt render the home on a 10% larger screen so the answer buttons stay visible.
3. `bash video/mix.sh VOICE.mp3 MUSIC.mp3 video/promo-916-LANG/assets/soundtrack.mp3` (voice at 0 s, music ducked, -16 LUFS).
4. `cd video/promo-916-LANG && npx --yes hyperframes@0.9.26 render -q delivery -o ../out/promo-LANG-raw.mp4`, then
   loudnorm to `../out/promo-LANG.mp4`. Metadata: `promo-916-LANG/meta.json`.

## Spanish (`promo-916-es/`)
- Voice: "Renata - Dynamic & Professional" (`vTh15aXpXCElYDOJnJK0`), eleven_v4, generation `Odibtn0PxBC8JFMfSLsr` (33.9 s).
- YouTube: https://www.youtube.com/watch?v=4PfIOhCuHRI (public). Play store video for es-419 and es-ES.
- Script: Miras tu teléfono todo el día. ¿Y si cada mirada te enseñara un kanji? Conoce Kanjilink. Un kanji japonés en
  tu pantalla de bloqueo, en un widget y en una notificación suave cada pocas horas. Ves su significado y sus dos
  lecturas, con romaji, para empezar desde cero. Toca "Ya lo sé", y vuelve mañana. Toca "Otra vez", y lo verás en diez
  minutos. Más de dos mil kanji, del JLPT N5 al N1. Sin cuenta. Sin anuncios. Solo aprender, cada vez que miras.
  Kanjilink. Gratis en Google Play.

## Portuguese, Brazil (`promo-916-pt/`)
- Voice: "Mayla - Engaging, Versatile, Smooth" (`NS7yU4WmAouJsg84X3Mg`), eleven_v4, generation `xLrgyt5XxJgvaFZOyDno` (35.4 s).
- YouTube: https://www.youtube.com/watch?v=SiT_a8TEf6Q (public). Play store video for pt-BR.
- Script: Você olha para o celular o dia todo. E se cada olhada te ensinasse um kanji? Conheça o Kanjilink. Um kanji
  japonês na tela de bloqueio, em um widget e em uma notificação discreta a cada poucas horas. Você vê o significado e
  as duas leituras, com romaji, para começar do zero. Toque em "Já sei", e ele volta amanhã. Toque em "De novo", e ele
  volta em dez minutos. Mais de dois mil kanji, do JLPT N5 ao N1. Sem conta. Sem anúncios. Só aprender, toda vez que
  você olha. Kanjilink. Grátis no Google Play.

## French (`promo-916-fr/`)
- Voice: "Camille - Radiant and Persuasive" (`hDH6b8TXNUAEmwSgWIz5`), eleven_v4, generation `ZaGry3SvMZ7MC7XzRExc` (33.8 s).
- YouTube: https://www.youtube.com/watch?v=zw3EgU3m8ow (public). Play store video for fr-FR.
- Script: Vous regardez votre téléphone toute la journée. Et si chaque coup d'œil vous apprenait un kanji ? Voici
  Kanjilink. Un kanji japonais sur votre écran de verrouillage, dans un widget, et dans une notification discrète toutes
  les quelques heures. Vous voyez son sens et ses deux lectures, avec le romaji, pour partir de zéro. Touchez « Je le
  sais », et il revient demain. Touchez « Encore », et vous le revoyez dans dix minutes. Plus de deux mille kanji, du
  JLPT N5 au N1. Pas de compte. Pas de pub. Juste apprendre, à chaque regard. Kanjilink. Gratuit sur Google Play.

# What's new in 0.3.1 (EN, 9:16, 12.12.2026)

- Project: `promo-031/` (1080x1920, 51 s). Screens: `lock`, `widget`, `home` from the CI `screenshots` artifact
  (run #71); `listen` and `examples` cropped from Ron's phone (0.3.1, dark theme), since CI screens have no TTS button.
- Voice: Laurel (`hGVeHdJEcfHv6D6RUSiY`), eleven_v4, flow "Kanjilink 0.3.1 what's new EN 9:16" (`q844c4nYQrLpgDtHQU01`),
  take 1 `yZLARuTMBdWjfIBpZjgv` (42.9 s; take 2 said "Kanji-dink"). Music: the same 30 s koto loop (`PhBYkcSUUATPC4EydB0b`).
- Japanese demo audio: Google Cloud TTS `ja-JP-Standard-A`, rate 0.85, like the app (Listen on 日: ニチ ジツ ひ び with
  450 ms gaps, then まいにち). The voice track is cut at 24.88 s (+4.0 s for Listen) and 27.40 s (+1.8 s for まいにち).
- Render: `cd promo-031 && npx --yes hyperframes@0.9.26 render -q delivery -o ../out/promo-031-raw.mp4`, then loudnorm.
- Script: You look at your phone all day. What if every glance taught you a kanji? Meet Kanjilink. One Japanese kanji on
  your lock screen, in a widget, and in a gentle notification every few hours, with its meaning and readings in romaji.
  And now there's more. Real example words, like mainichi: every day. Tap Listen, and hear the readings in Japanese, slow
  and clear, even offline. Or tap one word to hear just that. Tap "I know it", and it comes back later. Tap "Again", and
  you'll see it soon. Over two thousand kanji, from JLPT N5 to N1, and now you can try every level for free. No account.
  No ads. Kanjilink. Free on Google Play.
- YouTube: https://www.youtube.com/watch?v=metPCklKF4g (public, 12.12.2026, Ron approved; in playlist PLc3dU03OCBh8; not the store video, by Ron's choice)
