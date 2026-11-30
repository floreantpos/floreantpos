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

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;

import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JRootPane;
import javax.swing.RootPaneContainer;

/**
 * Covers a window with a strongly blurred, darkened picture of itself, so nothing on it can be read (for example
 * while a secret key is typed). {@link #install(Window)} puts it on, {@link #close()} takes it off.
 */
public final class BlurOverlay extends JComponent {
	private static final int SHRINK = 10; // blur strength: the picture is made this many times smaller first
	private static final Color TINT = new Color(255, 255, 255, 140); // light frost, not a dark curtain

	private final JLayeredPane layers;
	private final BufferedImage blurred;

	private BlurOverlay(JLayeredPane layers, BufferedImage blurred) {
		this.layers = layers;
		this.blurred = blurred;
		setOpaque(true);
		MouseAdapter swallow = new MouseAdapter() {
		};
		addMouseListener(swallow); // clicks do not reach the window underneath
		addMouseMotionListener(swallow);
	}

	/** @return the overlay now shown on the window, or null when the window cannot be covered */
	public static BlurOverlay install(Window window) {
		try {
			if (!(window instanceof RootPaneContainer) || !window.isShowing()) {
				return null;
			}
			JRootPane root = ((RootPaneContainer) window).getRootPane();
			int w = root.getWidth();
			int h = root.getHeight();
			if (w <= 0 || h <= 0) {
				return null;
			}
			BufferedImage shot = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
			Graphics2D g = shot.createGraphics();
			root.paint(g);
			g.dispose();

			BlurOverlay overlay = new BlurOverlay(root.getLayeredPane(), blur(shot));
			JLayeredPane layers = root.getLayeredPane();
			overlay.setBounds(0, 0, layers.getWidth(), layers.getHeight());
			layers.add(overlay, JLayeredPane.DRAG_LAYER);
			layers.repaint();
			return overlay;
		} catch (Exception e) {
			return null; // never stop the dialog from opening
		}
	}

	public void close() {
		layers.remove(this);
		layers.repaint();
	}

	/** @return a strongly blurred picture of the window (without the dark tint), or null */
	public static BufferedImage blurredSnapshot(Window window) {
		try {
			if (!(window instanceof RootPaneContainer) || !window.isShowing()) {
				return null;
			}
			JRootPane root = ((RootPaneContainer) window).getRootPane();
			if (root.getWidth() <= 0 || root.getHeight() <= 0) {
				return null;
			}
			BufferedImage shot = new BufferedImage(root.getWidth(), root.getHeight(), BufferedImage.TYPE_INT_RGB);
			Graphics2D g = shot.createGraphics();
			root.paint(g);
			g.dispose();
			return blur(shot, null);
		} catch (Exception e) {
			return null;
		}
	}

	private static BufferedImage blur(BufferedImage src) {
		return blur(src, TINT);
	}

	/** Shrink, soften and enlarge again: a strong blur that is quick even on full-screen windows. */
	private static BufferedImage blur(BufferedImage src, Color tint) {
		int sw = Math.max(1, src.getWidth() / SHRINK);
		int sh = Math.max(1, src.getHeight() / SHRINK);
		BufferedImage small = new BufferedImage(sw + 8, sh + 8, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = small.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		// a margin of edge colour so the blur does not darken the borders
		g.drawImage(src, 0, 0, sw + 8, sh + 8, null);
		g.drawImage(src, 4, 4, sw, sh, null);
		g.dispose();

		float[] k = new float[25];
		java.util.Arrays.fill(k, 1f / 25f);
		ConvolveOp op = new ConvolveOp(new Kernel(5, 5, k), ConvolveOp.EDGE_NO_OP, null);
		for (int i = 0; i < 3; i++) {
			small = op.filter(small, null);
		}

		BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);
		Graphics2D g2 = out.createGraphics();
		g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g2.drawImage(small, 0, 0, src.getWidth(), src.getHeight(), 4, 4, 4 + sw, 4 + sh, null);
		if (tint != null) {
			g2.setColor(tint);
			g2.fillRect(0, 0, out.getWidth(), out.getHeight());
		}
		g2.dispose();
		return out;
	}

	@Override
	protected void paintComponent(Graphics g) {
		g.drawImage(blurred, 0, 0, getWidth(), getHeight(), null);
	}
}
