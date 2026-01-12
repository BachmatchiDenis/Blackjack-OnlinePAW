Place 52 card images in this directory.

Naming convention expected by the app:
- Use lowercase suit + '_' + rank, e.g. `spades_a.png`, `hearts_10.png`, `clubs_j.png`.
- Rank codes: `2-10`, `j`, `q`, `k`, `a`.
- Suit folders: `spades`, `hearts`, `clubs`, `diamonds`.

The server sends codes like `ACE_SPADES`; the UI automatically maps those to the filenames above.
Optional: add `back_light.png` to customize the fallback image.
