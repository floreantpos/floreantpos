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
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

import javax.swing.AbstractButton;
import javax.swing.Icon;
import javax.swing.SwingConstants;

/**
 * Coloured icons for the payment types of the settle screen. Drawn, not images, so they stay sharp at every
 * screen size. Each type has its own colour so cashiers find the right button at a glance.
 */
public final class PaymentIcons {
	public static final Color CASH = new Color(0x2E, 0x7D, 0x32);
	public static final Color MULTI_CURRENCY = new Color(0x00, 0x83, 0x8F);
	public static final Color CREDIT = new Color(0x15, 0x65, 0xC0);
	public static final Color DEBIT = new Color(0x45, 0x27, 0xA0);
	public static final Color GIFT = new Color(0xC2, 0x18, 0x5B);
	public static final Color OTHER = new Color(0xE6, 0x51, 0x00);
	public static final Color CANCEL = new Color(0xC6, 0x28, 0x28);

	private PaymentIcons() {
	}

	/** Puts the icon above the text of a payment button. */
	public static void apply(AbstractButton button, Icon icon) {
		button.setIcon(icon);
		button.setVerticalTextPosition(SwingConstants.BOTTOM);
		button.setHorizontalTextPosition(SwingConstants.CENTER);
		button.setIconTextGap(Math.max(2, icon.getIconHeight() / 8));
	}

	/** A banknote. */
	public static Icon cash(int size) {
		return new Base(size, CASH) {
			void draw(Graphics2D g, float s) {
				note(g, s * 0.06f, s * 0.24f, s * 0.88f, s * 0.52f, s);
			}
		};
	}

	/** A banknote with a coin in front of it. */
	public static Icon multiCurrency(int size) {
		return new Base(size, MULTI_CURRENCY) {
			void draw(Graphics2D g, float s) {
				note(g, s * 0.02f, s * 0.14f, s * 0.80f, s * 0.46f, s);
				float d = s * 0.46f;
				float x = s * 0.50f, y = s * 0.48f;
				g.setColor(Color.WHITE);
				g.fill(new Ellipse2D.Float(x, y, d, d));
				g.setColor(color);
				g.draw(new Ellipse2D.Float(x, y, d, d));
				g.draw(new Ellipse2D.Float(x + d * 0.22f, y + d * 0.22f, d * 0.56f, d * 0.56f));
			}
		};
	}

	/** A credit card: stripe and chip. */
	public static Icon creditCard(int size) {
		return new Base(size, CREDIT) {
			void draw(Graphics2D g, float s) {
				RoundRectangle2D card = new RoundRectangle2D.Float(s * 0.06f, s * 0.20f, s * 0.88f, s * 0.60f, s * 0.12f, s * 0.12f);
				fill(g, card, light);
				g.setColor(color);
				g.fill(new java.awt.geom.Rectangle2D.Float(s * 0.06f, s * 0.32f, s * 0.88f, s * 0.12f));
				g.draw(card);
				g.draw(new java.awt.geom.Line2D.Float(s * 0.18f, s * 0.64f, s * 0.46f, s * 0.64f));
				g.draw(new java.awt.geom.Line2D.Float(s * 0.56f, s * 0.64f, s * 0.68f, s * 0.64f));
			}
		};
	}

	/** A bank card with a chip and a contactless sign. */
	public static Icon debitCard(int size) {
		return new Base(size, DEBIT) {
			void draw(Graphics2D g, float s) {
				RoundRectangle2D card = new RoundRectangle2D.Float(s * 0.06f, s * 0.20f, s * 0.88f, s * 0.60f, s * 0.12f, s * 0.12f);
				fill(g, card, light);
				g.setColor(color);
				g.draw(card);
				RoundRectangle2D chip = new RoundRectangle2D.Float(s * 0.18f, s * 0.36f, s * 0.20f, s * 0.16f, s * 0.05f, s * 0.05f);
				g.fill(chip);
				for (int i = 0; i < 3; i++) {
					float r = s * (0.08f + i * 0.07f);
					g.draw(new java.awt.geom.Arc2D.Float(s * 0.62f - r, s * 0.44f - r, 2 * r, 2 * r, -50, 100, java.awt.geom.Arc2D.OPEN));
				}
				g.draw(new java.awt.geom.Line2D.Float(s * 0.18f, s * 0.66f, s * 0.50f, s * 0.66f));
			}
		};
	}

	/** A gift box with a ribbon. */
	public static Icon gift(int size) {
		return new Base(size, GIFT) {
			void draw(Graphics2D g, float s) {
				RoundRectangle2D box = new RoundRectangle2D.Float(s * 0.14f, s * 0.42f, s * 0.72f, s * 0.48f, s * 0.06f, s * 0.06f);
				RoundRectangle2D lid = new RoundRectangle2D.Float(s * 0.08f, s * 0.28f, s * 0.84f, s * 0.16f, s * 0.06f, s * 0.06f);
				fill(g, box, light);
				fill(g, lid, light);
				g.setColor(color);
				g.draw(box);
				g.draw(lid);
				g.fill(new java.awt.geom.Rectangle2D.Float(s * 0.45f, s * 0.28f, s * 0.10f, s * 0.62f));
				g.draw(new Ellipse2D.Float(s * 0.24f, s * 0.08f, s * 0.24f, s * 0.20f));
				g.draw(new Ellipse2D.Float(s * 0.52f, s * 0.08f, s * 0.24f, s * 0.20f));
			}
		};
	}

	/** A wallet. */
	public static Icon other(int size) {
		return new Base(size, OTHER) {
			void draw(Graphics2D g, float s) {
				RoundRectangle2D wallet = new RoundRectangle2D.Float(s * 0.08f, s * 0.24f, s * 0.84f, s * 0.60f, s * 0.14f, s * 0.14f);
				fill(g, wallet, light);
				g.setColor(color);
				g.draw(wallet);
				g.draw(new java.awt.geom.Line2D.Float(s * 0.16f, s * 0.24f, s * 0.66f, s * 0.10f));
				g.draw(new java.awt.geom.Line2D.Float(s * 0.66f, s * 0.10f, s * 0.72f, s * 0.24f));
				RoundRectangle2D pocket = new RoundRectangle2D.Float(s * 0.58f, s * 0.44f, s * 0.34f, s * 0.20f, s * 0.08f, s * 0.08f);
				g.setColor(Color.WHITE);
				g.fill(pocket);
				g.setColor(color);
				g.draw(pocket);
				g.fill(new Ellipse2D.Float(s * 0.68f, s * 0.50f, s * 0.08f, s * 0.08f));
			}
		};
	}

	/** A circle with a cross. */
	public static Icon cancel(int size) {
		return new Base(size, CANCEL) {
			void draw(Graphics2D g, float s) {
				Ellipse2D circle = new Ellipse2D.Float(s * 0.12f, s * 0.12f, s * 0.76f, s * 0.76f);
				fill(g, circle, light);
				g.setColor(color);
				g.draw(circle);
				g.draw(new java.awt.geom.Line2D.Float(s * 0.36f, s * 0.36f, s * 0.64f, s * 0.64f));
				g.draw(new java.awt.geom.Line2D.Float(s * 0.64f, s * 0.36f, s * 0.36f, s * 0.64f));
			}
		};
	}

	private abstract static class Base implements Icon {
		private final int size;
		final Color color;
		final Color light;

		Base(int size, Color color) {
			this.size = size;
			this.color = color;
			this.light = new Color(color.getRed(), color.getGreen(), color.getBlue(), 40);
		}

		abstract void draw(Graphics2D g, float s);

		/** Banknote: light fill, outline, a circle in the middle and two corner dots. */
		void note(Graphics2D g, float x, float y, float w, float h, float s) {
			RoundRectangle2D note = new RoundRectangle2D.Float(x, y, w, h, s * 0.08f, s * 0.08f);
			fill(g, note, light);
			g.setColor(color);
			g.draw(note);
			float d = h * 0.52f;
			g.draw(new Ellipse2D.Float(x + (w - d) / 2, y + (h - d) / 2, d, d));
			float dot = s * 0.06f;
			g.fill(new Ellipse2D.Float(x + w * 0.12f, y + h / 2 - dot / 2, dot, dot));
			g.fill(new Ellipse2D.Float(x + w * 0.88f - dot, y + h / 2 - dot / 2, dot, dot));
		}

		void fill(Graphics2D g, java.awt.Shape shape, Color c) {
			g.setColor(c);
			g.fill(shape);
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
			g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
			if (!c.isEnabled()) {
				g2.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, 0.35f));
			}
			g2.translate(x, y);
			g2.setStroke(new BasicStroke(Math.max(1.5f, size / 16f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			draw(g2, size);
			g2.dispose();
		}
	}
}
