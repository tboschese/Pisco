# Illustration brief: Pisco sticker set

You are producing five illustration stickers for "Pisco", a personal Android app that trades reading time for
screen time on distracting apps. Use your image generation tool. Do not write app code.

## The character
Pisco is NOT an animal and has no body, face outline, mouth, arms or legs. Pisco is just a pair of tall
capsule-shaped eyes standing side by side: two vertical lime-green pills (#D3FF32) with a thick dark-ink outline
(#170D39), each with a white oval and a large dark-ink pupil with a tiny white highlight. See
`refs/pisco-identity.png` (logo on indigo) and the eyes inside the three app screenshots in `refs/`.
Emotion comes only from eyelids (lime lids with a dark lid line), pupil direction and props around the eyes.
Keep the two capsules the same size, upright, close together, always clearly recognizable.

## Style
- Flat, bold, modern vector-like illustration. Thick, even dark-ink outlines. Rounded friendly shapes.
- No gradients that look 3D, no photo realism, no texture noise, no drop shadows beyond one flat offset shadow.
- Strict palette: lime #D3FF32, dark ink #170D39, deep indigo #291C38, purple #694096, lilac #E1C7FF,
  peach #FFD1AB, warm cream #FFF4DF, white. No other hues.
- Absolutely no text, letters, numbers, logos or UI screenshots inside the images. A "z z z" for sleep is the
  only allowed glyph.
- Each sticker is one centered composition with generous padding (subject fills about 80% of the canvas),
  readable at 160 px tall on a phone.
- Transparent background (real alpha channel). Nothing rectangular behind the subject.

## The five stickers (1024x1024 PNG each, transparent background)
1. `out/pisco_read.png`, shown on a warm cream background (#FFF4DF). Pisco peeking happily over the top edge
   of a big open book (purple cover, cream pages), with two or three small lime and lilac sparkles. Mood:
   curious, inviting. Used on the first-run screen under "how it works".
2. `out/pisco_search.png`, shown on cream. Pisco looking through a big magnifying glass (one eye enlarged
   behind the lens) at a small cluster of four rounded app tiles in lilac, peach, lime and purple, each tile
   with a simple abstract glyph (play triangle, heart, book, chat bubble). Mood: detective, playful. Used on
   the "I found your apps" screen.
3. `out/pisco_key.png`, shown on cream. Pisco next to a large rounded toggle switch turned ON (lime track,
   white knob) and a small shield with a check mark, as if proudly guarding it. Mood: trustworthy, calm. Used
   on the permissions setup screen.
4. `out/pisco_party.png`, shown on cream. Pisco with joyful squinting "smiling" eyes (lower lids raised),
   surrounded by confetti, sparkles and one big check mark badge in lime. Mood: celebration. Used when setup
   is complete.
5. `out/pisco_sleep.png`, shown on a DARK indigo night background (#241831), so it must read well on dark:
   use lilac, cream and lime for props and keep dark-ink outlines thick with a thin lilac outer rim if needed
   for contrast. Pisco with heavy half-closed eyelids, resting on a soft lilac crescent moon, wearing a small
   peach nightcap, with "z z z" drifting up and a few cream and lime stars. Mood: sleepy, cozy, a gentle
   "time is up, rest". Used on the full-screen pause shown when the daily balance runs out.

## Deliverables and checks
- Save exactly those five files under `out/`. Keep any rejected drafts out of `out/`.
- After generating, verify each file with a short script: it is 1024x1024 (or square, at least 1024), has an
  alpha channel, and the four corner pixels are fully transparent. If the generator returns an opaque
  background, remove it cleanly (no halo, keep the dark outline intact) and re-verify. Regenerate a sticker if
  the character is off-model (extra face parts, mouth, limbs, wrong colors, text present).
- Write `out/REPORT.md` with one line per file: what it shows, alpha check result, and anything you were not
  able to get right.
