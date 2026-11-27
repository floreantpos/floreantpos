package com.floreantpos.swing;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.AbstractButton;
import javax.swing.ButtonModel;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 * Raised, slightly rounded button in the style of the menu item cards: soft drop shadow, light top-to-bottom shading,
 * hover lift, and a pressed state that darkens and sinks the face by one pixel. Toggle buttons look pressed while
 * selected.
 */
public class RaisedRoundButtonUI extends BasicButtonUI {
	private static final int ARC = 12;
	private static final Color FACE_TOP = new Color(0xFFFFFF);
	private static final Color FACE_BOTTOM = new Color(0xEEF1F4);
	private static final Color EDGE = new Color(0xCFD6DE);

	@Override
	public void installUI(JComponent c) {
		super.installUI(c);
		AbstractButton b = (AbstractButton) c;
		b.setOpaque(false);
		b.setContentAreaFilled(false);
		b.setBorderPainted(false);
		b.setFocusPainted(false);
		b.setRolloverEnabled(true);
	}

	@Override
	public void paint(Graphics g, JComponent c) {
		AbstractButton b = (AbstractButton) c;
		ButtonModel model = b.getModel();
		boolean down = (model.isArmed() && model.isPressed()) || model.isSelected();
		boolean hover = model.isRollover() && !down;

		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		int w = c.getWidth() - 3;
		int h = c.getHeight() - 4;

		// Drop shadow (smaller while pressed, so the button looks pushed in).
		int lift = down ? 1 : 3;
		g2.setColor(new Color(0, 0, 0, 22));
		g2.fillRoundRect(1, lift, w + 1, h + 1, ARC + 2, ARC + 2);
		g2.setColor(new Color(0, 0, 0, 12));
		g2.fillRoundRect(0, lift - 1, w + 2, h + 2, ARC + 2, ARC + 2);

		int y = down ? 2 : 0;
		Color top = down ? new Color(0xE2E7EC) : hover ? Color.WHITE : FACE_TOP;
		Color bottom = down ? new Color(0xD6DCE3) : hover ? new Color(0xF5F7F9) : FACE_BOTTOM;
		g2.setPaint(new GradientPaint(0, y, top, 0, y + h, bottom));
		g2.fillRoundRect(0, y, w, h, ARC, ARC);
		g2.setColor(down ? new Color(0xB9C2CC) : EDGE);
		g2.drawRoundRect(0, y, w - 1, h - 1, ARC, ARC);
		g2.dispose();

		// Icon and text, moved down with the face while pressed.
		Graphics2D content = (Graphics2D) g.create();
		if (down) {
			content.translate(0, 2);
		}
		content.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		super.paint(content, c);
		content.dispose();
	}

	@Override
	protected void paintButtonPressed(Graphics g, AbstractButton b) {
		// drawn in paint()
	}
}
