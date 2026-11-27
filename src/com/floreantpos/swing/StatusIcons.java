package com.floreantpos.swing;

import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.Icon;

/** Small line icons for the status bar. They take the label's text colour (white in training mode). */
public final class StatusIcons {
	private StatusIcons() {
	}

	/** A monitor on a stand. */
	public static Icon terminal(int size) {
		return new Base(size) {
			@Override
			void draw(Graphics2D g, int s) {
				int w = s - 2, h = s * 62 / 100;
				g.drawRoundRect(1, 1, w - 1, h, 3, 3);
				int cx = s / 2;
				g.drawLine(cx, h + 2, cx, s - 3);
				g.drawLine(cx - s / 4, s - 2, cx + s / 4, s - 2);
			}
		};
	}

	/** A person: head and shoulders. */
	public static Icon user(int size) {
		return new Base(size) {
			@Override
			void draw(Graphics2D g, int s) {
				int head = s * 42 / 100;
				g.drawOval((s - head) / 2, 1, head, head);
				g.drawArc(2, s * 55 / 100, s - 4, s * 80 / 100, 0, 180);
			}
		};
	}

	private abstract static class Base implements Icon {
		private final int size;

		Base(int size) {
			this.size = size;
		}

		abstract void draw(Graphics2D g, int s);

		@Override
		public void paintIcon(Component c, Graphics g, int x, int y) {
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2.setColor(c.getForeground());
			g2.setStroke(new BasicStroke(Math.max(1.4f, size / 11f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g2.translate(x, y);
			draw(g2, size);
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
}
