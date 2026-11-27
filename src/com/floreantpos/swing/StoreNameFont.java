package com.floreantpos.swing;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.io.InputStream;

import javax.swing.JLabel;

import com.floreantpos.PosLog;

/**
 * The handwritten store-name font (fl-store-name, a fork of "Shadows Into Light", SIL OFL 1.1; see
 * com/floreantpos/fonts/README.txt). It only has A-Z, a-z, space, apostrophe and hyphen, so other characters in a
 * name (digits, &, dots...) are shown in the normal UI font and the letters stay handwritten.
 */
public final class StoreNameFont {
	private static final String RESOURCE = "/com/floreantpos/fonts/fl-store-name.ttf"; //$NON-NLS-1$
	private static Font base;
	private static boolean loaded;

	private StoreNameFont() {
	}

	/** The font at the given size, or null when it could not be loaded. */
	public static synchronized Font get(float size) {
		if (!loaded) {
			loaded = true;
			try (InputStream in = StoreNameFont.class.getResourceAsStream(RESOURCE)) {
				if (in != null) {
					base = Font.createFont(Font.TRUETYPE_FONT, in);
					GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(base);
				}
			} catch (Exception e) {
				PosLog.error(StoreNameFont.class, e);
			}
		}
		return base == null ? null : base.deriveFont(size);
	}

	/**
	 * Shows the name in the store-name font. Characters the font lacks are rendered in the fallback font; when the font
	 * cannot be loaded the whole name uses the fallback.
	 */
	public static void apply(JLabel label, String name, float size, Font fallback) {
		String text = name == null ? "" : name; //$NON-NLS-1$
		Font font = get(size);
		if (font == null) {
			label.setFont(fallback);
			label.setText(text);
			return;
		}
		label.setFont(font);
		if (font.canDisplayUpTo(text) == -1) {
			label.setText(text);
			return;
		}
		// Mixed: handwritten letters, everything else in the fallback family.
		StringBuilder html = new StringBuilder("<html><nobr>"); //$NON-NLS-1$
		boolean inFallback = false;
		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);
			boolean supported = font.canDisplay(c);
			if (!supported && !inFallback) {
				html.append("<span style='font-family:").append(fallback.getFamily()).append(";font-weight:bold'>"); //$NON-NLS-1$ //$NON-NLS-2$
				inFallback = true;
			}
			else if (supported && inFallback) {
				html.append("</span>"); //$NON-NLS-1$
				inFallback = false;
			}
			switch (c) {
				case '<':
					html.append("&lt;"); //$NON-NLS-1$
					break;
				case '>':
					html.append("&gt;"); //$NON-NLS-1$
					break;
				case '&':
					html.append("&amp;"); //$NON-NLS-1$
					break;
				default:
					html.append(c);
			}
		}
		if (inFallback) {
			html.append("</span>"); //$NON-NLS-1$
		}
		html.append("</nobr></html>"); //$NON-NLS-1$
		label.setText(html.toString());
	}
}
