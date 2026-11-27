package com.floreantpos.swing;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.Icon;

/** A painted check mark: does not depend on the font having ✓ / ✔ (Segoe UI and Dialog often show a box). */
public class CheckMarkIcon implements Icon {
	private final int size;
	private final Color color;

	public CheckMarkIcon(int size, Color color) {
		this.size = size;
		this.color = color;
	}

	@Override
	public void paintIcon(Component c, Graphics g, int x, int y) {
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(color != null ? color : c.getForeground());
		g2.setStroke(new BasicStroke(Math.max(1.6f, size / 6f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		int[] xs = { x + size * 2 / 10, x + size * 42 / 100, x + size * 85 / 100 };
		int[] ys = { y + size * 52 / 100, y + size * 75 / 100, y + size * 25 / 100 };
		g2.drawPolyline(xs, ys, 3);
		g2.dispose();
	}

	@Override
	public int getIconWidth() {
		return size;
	}

	@Override
	public int getIconHeight() {
		return size;
	}
}
