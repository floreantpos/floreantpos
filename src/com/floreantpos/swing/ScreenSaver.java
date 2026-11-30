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
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;
import java.util.Calendar;

import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.Timer;

import com.floreantpos.IconFactory;

/**
 * Shown when the POS logs off by itself: the screen behind is blurred and frosted (nothing can be read), and the
 * Floreant POS logo with a minimal clock drifts slowly across it. A tap, click or key press closes it.
 */
public final class ScreenSaver extends JDialog {
	private static final Color FROST = new Color(255, 255, 255, 105);
	private static final Color CARD = new Color(255, 255, 255, 215);
	private static final Color INK = new Color(0x1F, 0x29, 0x33);
	private static final Color MUTED = new Color(0x6B, 0x72, 0x7C);
	private static final Color SECOND_HAND = new Color(0xE6, 0x51, 0x00);

	private final BufferedImage background;
	private final Image logo;
	private final int clockSize;
	private final Timer animation;
	private float x, y;
	private float dx = 1.2f, dy = 0.9f;

	private ScreenSaver(Window owner) {
		super(owner, ModalityType.APPLICATION_MODAL);
		setUndecorated(true);
		background = BlurOverlay.blurredSnapshot(owner);
		ImageIcon icon = IconFactory.getIcon("/ui_icons/", "header-logo-orig.png"); //$NON-NLS-1$ //$NON-NLS-2$
		logo = icon == null || icon.getIconWidth() <= 0 ? null : withoutWhite(icon.getImage());
		clockSize = PosUIManager.getSize(150);

		final JComponent canvas = new JComponent() {
			@Override
			protected void paintComponent(Graphics g) {
				paintSaver((Graphics2D) g, getWidth(), getHeight());
			}
		};
		canvas.setOpaque(true);
		setContentPane(canvas);

		MouseAdapter wake = new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				dispose();
			}
		};
		canvas.addMouseListener(wake);
		addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				dispose();
			}
		});

		Rectangle bounds = owner.getBounds();
		if (owner instanceof javax.swing.RootPaneContainer) {
			javax.swing.JRootPane root = ((javax.swing.RootPaneContainer) owner).getRootPane();
			java.awt.Point p = root.getLocationOnScreen();
			bounds = new Rectangle(p.x, p.y, root.getWidth(), root.getHeight());
		}
		setBounds(bounds);
		x = bounds.width * 0.3f;
		y = bounds.height * 0.25f;

		animation = new Timer(33, e -> {
			move();
			canvas.repaint();
		});
	}

	/** Shows the screen saver over the window and waits until it is touched. */
	public static void showOver(Window owner) {
		if (owner == null || !owner.isShowing()) {
			return;
		}
		ScreenSaver saver = new ScreenSaver(owner);
		saver.animation.start();
		try {
			saver.setVisible(true); // modal: returns when touched
		} finally {
			saver.animation.stop();
		}
	}

	@Override
	public void dispose() {
		animation.stop();
		super.dispose();
	}

	private int pad() {
		return PosUIManager.getSize(30);
	}

	/** Width of the card holding clock, logo and hint. */
	private int groupWidth() {
		return Math.max(logo == null ? 0 : logoWidth(), clockSize) + 2 * pad();
	}

	private int groupHeight() {
		return clockSize + PosUIManager.getSize(18) + (logo == null ? 0 : logoHeight()) + PosUIManager.getSize(34) + 2 * pad();
	}

	private int logoWidth() {
		return Math.min(logo.getWidth(null), PosUIManager.getSize(400));
	}

	private int logoHeight() {
		return logo.getHeight(null) * logoWidth() / logo.getWidth(null);
	}

	/** The logo with its white background made transparent, so it sits cleanly on the frosted card. */
	private static Image withoutWhite(Image src) {
		int w = src.getWidth(null);
		int h = src.getHeight(null);
		BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = out.createGraphics();
		g.drawImage(src, 0, 0, null);
		g.dispose();
		for (int py = 0; py < h; py++) {
			for (int px = 0; px < w; px++) {
				int argb = out.getRGB(px, py);
				int r = (argb >> 16) & 0xFF, gr = (argb >> 8) & 0xFF, b = argb & 0xFF;
				int min = Math.min(r, Math.min(gr, b));
				if (min > 200) { // white and near-white: fade out, softly at the edges
					int alpha = Math.max(0, (255 - min) * 255 / 55) * ((argb >>> 24) & 0xFF) / 255;
					out.setRGB(px, py, (alpha << 24) | (argb & 0xFFFFFF));
				}
			}
		}
		return out;
	}

	/** Moves the logo and clock, bouncing off the edges. */
	private void move() {
		int maxX = Math.max(0, getWidth() - groupWidth());
		int maxY = Math.max(0, getHeight() - groupHeight());
		x += dx;
		y += dy;
		if (x <= 0 || x >= maxX) {
			dx = -dx;
			x = Math.max(0, Math.min(x, maxX));
		}
		if (y <= 0 || y >= maxY) {
			dy = -dy;
			y = Math.max(0, Math.min(y, maxY));
		}
	}

	private void paintSaver(Graphics2D g, int w, int h) {
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		if (background != null) {
			g.drawImage(background, 0, 0, w, h, null);
		}
		else {
			g.setColor(new Color(0xE9, 0xEC, 0xEF));
			g.fillRect(0, 0, w, h);
		}
		g.setColor(FROST);
		g.fillRect(0, 0, w, h);

		int cardX = Math.round(x);
		int cardY = Math.round(y);
		int arc = PosUIManager.getSize(28);
		for (int i = 1; i <= 6; i++) { // soft shadow
			g.setColor(new Color(0, 0, 0, 7));
			g.fillRoundRect(cardX - i + 2, cardY - i + 6, groupWidth() + 2 * i - 4, groupHeight() + 2 * i - 4, arc + i, arc + i);
		}
		g.setColor(CARD);
		g.fillRoundRect(cardX, cardY, groupWidth(), groupHeight(), arc, arc);

		int gw = groupWidth() - 2 * pad();
		int left = cardX + pad();
		int top = cardY + pad();
		paintClock(g, left + (gw - clockSize) / 2, top, clockSize);

		int ly = top + clockSize + PosUIManager.getSize(18);
		if (logo != null) {
			g.drawImage(logo, left + (gw - logoWidth()) / 2, ly, logoWidth(), logoHeight(), null);
			ly += logoHeight();
		}
		String hint = "Tap anywhere to continue"; //$NON-NLS-1$
		g.setFont(getFont() == null ? new Font(Font.SANS_SERIF, Font.PLAIN, 14) : getFont().deriveFont(Font.PLAIN, (float) PosUIManager.getFontSize(14)));
		FontMetrics fm = g.getFontMetrics();
		g.setColor(MUTED);
		g.drawString(hint, left + (gw - fm.stringWidth(hint)) / 2, ly + PosUIManager.getSize(14) + fm.getAscent());
	}

	/** A plain clock face: ring, hour, minute and a sweeping second hand, no numbers. */
	private void paintClock(Graphics2D g, int left, int top, int size) {
		float r = size / 2f;
		float cx = left + r;
		float cy = top + r;
		g.setColor(new Color(255, 255, 255, 170));
		g.fill(new Ellipse2D.Float(left, top, size, size));
		g.setColor(new Color(0x1F, 0x29, 0x33, 60));
		g.setStroke(new BasicStroke(Math.max(1.5f, size / 75f)));
		g.draw(new Ellipse2D.Float(left, top, size, size));

		Calendar now = Calendar.getInstance();
		double seconds = now.get(Calendar.SECOND) + now.get(Calendar.MILLISECOND) / 1000.0;
		double minutes = now.get(Calendar.MINUTE) + seconds / 60.0;
		double hours = now.get(Calendar.HOUR) + minutes / 60.0;

		hand(g, cx, cy, hours / 12.0, r * 0.50f, Math.max(3f, size / 28f), INK);
		hand(g, cx, cy, minutes / 60.0, r * 0.76f, Math.max(2f, size / 45f), INK);
		hand(g, cx, cy, seconds / 60.0, r * 0.84f, Math.max(1f, size / 110f), SECOND_HAND);
		float dot = Math.max(5f, size / 22f);
		g.setColor(SECOND_HAND);
		g.fill(new Ellipse2D.Float(cx - dot / 2, cy - dot / 2, dot, dot));
	}

	private static void hand(Graphics2D g, float cx, float cy, double turn, float length, float width, Color color) {
		double a = turn * 2 * Math.PI;
		g.setColor(color);
		g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(new Line2D.Float(cx, cy, (float) (cx + Math.sin(a) * length), (float) (cy - Math.cos(a) * length)));
	}
}
