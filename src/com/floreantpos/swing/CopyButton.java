/**
 * ************************************************************************
 * * The contents of this file are subject to the MRPL 1.2
 * * (the  "License"),  being   the  Mozilla   Public  License
 * * Version 1.1  with a permitted attribution clause; you may not  use this
 * * file except in compliance with the License. You  may  obtain  a copy of
 * * the License at http://www.floreantpos.org/license.html
 * * Software distributed under the License  is  distributed  on  an "AS IS"
 * * basis, WITHOUT WARRANTY OF ANY KIND, either express or implied. See the
 * * License for the specific  language  governing  rights  and  limitations
 * * under the License.
 * * The Original Code is FLOREANT POS.
 * * The Initial Developer of the Original Code is OROCUBE LLC
 * * All portions are Copyright (C) 2015 OROCUBE LLC
 * * All Rights Reserved.
 * ************************************************************************
 */
package com.floreantpos.swing;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.util.function.Supplier;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.Timer;

/** A small flat button that copies a text to the clipboard and shows "Copied" for a moment. */
public class CopyButton extends JButton {
	private static final Color GREEN = new Color(0x2E, 0x7D, 0x32);

	public CopyButton(final Supplier<String> text, int iconSize) {
		final Icon copy = new CopyIcon(iconSize);
		setIcon(copy);
		setToolTipText("Copy");
		setFocusable(false);
		setBorderPainted(false);
		setContentAreaFilled(false);
		setMargin(new Insets(0, 4, 0, 4));
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		addActionListener(e -> {
			String value = text.get();
			if (value == null || value.isEmpty()) {
				return;
			}
			Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(value), null);
			setIcon(null);
			setText("Copied");
			setForeground(GREEN);
			Timer t = new Timer(1500, ev -> {
				setText(null);
				setIcon(copy);
			});
			t.setRepeats(false);
			t.start();
		});
	}

	/** Two overlapping sheets, the usual copy symbol. */
	private static final class CopyIcon implements Icon {
		private final int size;

		CopyIcon(int size) {
			this.size = size;
		}

		public int getIconWidth() {
			return size;
		}

		public int getIconHeight() {
			return size;
		}

		public void paintIcon(Component c, Graphics g, int x, int y) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(c.isEnabled() ? new Color(0x44, 0x4C, 0x56) : Color.GRAY);
			float stroke = Math.max(1.2f, size / 12f);
			g2.setStroke(new BasicStroke(stroke));
			int s = (int) (size * 0.62);
			int arc = Math.max(2, size / 6);
			int o = size - s - 1;
			g2.drawRoundRect(x + 1, y + 1, s - 1, s - 1, arc, arc);
			g2.setColor(c.getBackground() == null ? Color.WHITE : c.getParent() == null ? Color.WHITE : c.getParent().getBackground());
			g2.fillRoundRect(x + o, y + o, s, s, arc, arc);
			g2.setColor(c.isEnabled() ? new Color(0x44, 0x4C, 0x56) : Color.GRAY);
			g2.drawRoundRect(x + o, y + o, s, s, arc, arc);
			g2.dispose();
		}
	}
}
