"""
Builds fl-store-name.ttf: a renamed, subset and emboldened fork of "Shadows Into Light"
by Kimberly Geswein (SIL Open Font License 1.1), used for the restaurant name on screen.

    python tools/fonts/make_fl_store_name.py <ShadowsIntoLight.ttf> <out-dir> [stroke-units]

Source: https://github.com/google/fonts/tree/main/ofl/shadowsintolight
Changes from the original (allowed by OFL 1.1, section 3 / 4):
  * renamed to "fl-store-name" (no Reserved Font Name is used)
  * glyphs limited to A-Z, a-z, space, apostrophes (' and U+2019) and hyphen (- and U+2010)
  * outlines thickened by stroking each glyph and merging it with the original outline
Requires: fonttools, skia-pathops.
"""
import sys

import pathops
from fontTools import subset
from fontTools.pens.cu2quPen import Cu2QuPen
from fontTools.pens.transformPen import TransformPen
from fontTools.pens.ttGlyphPen import TTGlyphPen
from fontTools.ttLib import TTFont

FAMILY = "fl-store-name"
CHARS = [ord(" "), 0x27, 0x2019, 0x2D, 0x2010] + list(range(ord("A"), ord("Z") + 1)) + list(range(ord("a"), ord("z") + 1))


def subset_font(src):
    options = subset.Options()
    options.layout_features = ["*"]  # keep kerning
    options.name_IDs = ["*"]
    options.notdef_outline = True
    options.glyph_names = True
    font = TTFont(src)
    sub = subset.Subsetter(options)
    sub.populate(unicodes=CHARS)
    sub.subset(font)
    return font


def embolden(font, stroke):
    glyf = font["glyf"]
    hmtx = font["hmtx"]
    gs = font.getGlyphSet()
    half = stroke / 2.0
    for name in font.getGlyphOrder():
        g = glyf[name]
        if g.isComposite() or g.numberOfContours == 0:
            if name in hmtx.metrics:
                adv, lsb = hmtx.metrics[name]
                hmtx.metrics[name] = (int(round(adv + stroke)), lsb)
            continue
        path = pathops.Path()
        gs[name].draw(path.getPen())
        stroked = pathops.Path()
        gs[name].draw(stroked.getPen())
        stroked.stroke(stroke, pathops.LineCap.ROUND_CAP, pathops.LineJoin.ROUND_JOIN, 4)
        stroked.convertConicsToQuads()
        merged = pathops.op(path, stroked, pathops.PathOp.UNION, fix_winding=True)
        pen = TTGlyphPen(None)
        # shift right by half the stroke so the thicker glyph keeps its left side bearing
        merged.draw(Cu2QuPen(TransformPen(pen, (1, 0, 0, 1, half, 0)), 1.0, reverse_direction=False))
        new = pen.glyph()
        new.recalcBounds(glyf)
        glyf[name] = new
        adv, _ = hmtx.metrics[name]
        hmtx.metrics[name] = (int(round(adv + stroke)), getattr(new, "xMin", 0))


def rename(font):
    name = font["name"]
    copyright = name.getDebugName(0) or "Copyright (c) 2010, Kimberly Geswein (kimberlygeswein.com)"
    version = name.getDebugName(5) or "Version 1.0"
    note = ("Modified Version of \"Shadows Into Light\" by Kimberly Geswein: renamed, subset to A-Z/a-z, "
            "apostrophe and hyphen, and emboldened, for Floreant POS.")
    values = {
        0: copyright + " Modifications (c) Floreant POS contributors.",
        1: FAMILY,
        2: "Regular",
        3: FAMILY + "-Regular;" + version,
        4: FAMILY,
        5: version + "; fl-store-name fork",
        6: FAMILY,
        10: note,
        13: "This Font Software is licensed under the SIL Open Font License, Version 1.1.",
        14: "https://openfontlicense.org",
    }
    for rec in list(name.names):
        if rec.nameID in (1, 2, 3, 4, 6, 16, 17, 21, 22):
            name.removeNames(nameID=rec.nameID)
    for nid, val in values.items():
        name.setName(val, nid, 3, 1, 0x409)
        name.setName(val, nid, 1, 0, 0)


def main():
    src, out_dir = sys.argv[1], sys.argv[2]
    stroke = float(sys.argv[3]) if len(sys.argv) > 3 else 40.0
    font = subset_font(src)
    embolden(font, stroke)
    rename(font)
    out = out_dir.rstrip("/\\") + "/fl-store-name.ttf"
    font.save(out)
    print("wrote", out, "upem", font["head"].unitsPerEm, "glyphs", len(font.getGlyphOrder()))


if __name__ == "__main__":
    main()
