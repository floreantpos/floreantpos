fl-store-name.ttf
=================

Font used to show the restaurant (store) name on screen.

It is a Modified Version of "Shadows Into Light"
  Copyright (c) 2010, Kimberly Geswein (kimberlygeswein.com)
  https://fonts.google.com/specimen/Shadows+Into+Light
  Source: https://github.com/google/fonts/tree/main/ofl/shadowsintolight

licensed under the SIL Open Font License, Version 1.1 (see OFL.txt in this folder).
The modified font is released under the same license.

Changes from the original:
  * renamed to "fl-store-name"
  * glyphs limited to A-Z, a-z, space, apostrophe (' and U+2019) and hyphen (- and U+2010)
  * outlines thickened (each glyph stroked 40/1024 em and merged with the original)

Rebuild with: python tools/fonts/make_fl_store_name.py ShadowsIntoLight.ttf src/com/floreantpos/fonts 40
(requires fonttools and skia-pathops)
